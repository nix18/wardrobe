package io.github.nix18.wardrobe.ui.tryon

import dagger.hilt.android.qualifiers.ApplicationContext
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.ai.image.TryOnAiService
import io.github.nix18.wardrobe.core.domain.TryOnResolver
import io.github.nix18.wardrobe.core.model.AiTask
import io.github.nix18.wardrobe.core.model.BodyProfile
import io.github.nix18.wardrobe.core.model.Garment
import io.github.nix18.wardrobe.core.model.GarmentSummary
import io.github.nix18.wardrobe.core.model.GarmentType
import io.github.nix18.wardrobe.core.model.NormalizedRect
import io.github.nix18.wardrobe.core.model.LookOverride
import io.github.nix18.wardrobe.core.model.ModelLook
import io.github.nix18.wardrobe.core.model.Outfit
import io.github.nix18.wardrobe.core.model.BackgroundTemplate
import io.github.nix18.wardrobe.data.background.BackgroundRepository
import io.github.nix18.wardrobe.data.background.BackgroundGenerator
import io.github.nix18.wardrobe.data.background.BackgroundJob
import io.github.nix18.wardrobe.core.model.PoseGuide
import io.github.nix18.wardrobe.core.model.PoseSkeleton
import io.github.nix18.wardrobe.core.model.TryOnSlot
import io.github.nix18.wardrobe.core.model.TryOnView
import io.github.nix18.wardrobe.core.model.WornGarment
import io.github.nix18.wardrobe.data.ai.AiStylistUiState
import io.github.nix18.wardrobe.data.ai.OutfitStylistCoordinator
import io.github.nix18.wardrobe.data.ai.StylistDeckPiece
import io.github.nix18.wardrobe.data.ai.toStylistDeckPieces
import io.github.nix18.wardrobe.data.pose.PoseDetector
import io.github.nix18.wardrobe.data.pose.PoseRepository
import io.github.nix18.wardrobe.data.repo.AiProviderRepository
import io.github.nix18.wardrobe.data.repo.BodyProfileRepository
import io.github.nix18.wardrobe.data.repo.GarmentRepository
import io.github.nix18.wardrobe.data.repo.OutfitRepository
import io.github.nix18.wardrobe.data.repo.TaxonomyRepository
import io.github.nix18.wardrobe.data.repo.TaxonomySnapshot
import io.github.nix18.wardrobe.data.settings.SettingsRepository
import io.github.nix18.wardrobe.data.tasks.ImageTaskRunner
import io.github.nix18.wardrobe.data.tryon.ModelImageGenerator
import io.github.nix18.wardrobe.data.tryon.ModelJob
import io.github.nix18.wardrobe.data.tryon.TryOnGenerator
import io.github.nix18.wardrobe.data.tryon.TryOnJob
import io.github.nix18.wardrobe.ui.navigation.TryOnRoute
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

/** 从照片生成动作模板的过程 */
sealed interface PoseCreation {
    data object Detecting : PoseCreation

    data class Ready(
        val photo: Bitmap,
        /** 叠加在照片上的骨骼（坐标相对照片） */
        val onPhoto: PoseSkeleton,
        /** 居中到 3:4 画布后的动作模板 */
        val skeleton: PoseSkeleton,
        val name: String = "",
        val description: String = "",
        val saving: Boolean = false,
        val mirrored: Boolean = false,
    ) : PoseCreation

    data class Failed(val message: String) : PoseCreation
}

/**
 * 可以试穿的衣物。照片里有几类衣物（用户选了多个试穿类别）时，每一类各是一件：[id] 是选择用的键（见 [WornGarment.key]），
 * [garmentId] 是衣物本身，[type] 是穿的哪一类；整件穿上时 [type] 为 null、[id] 就是衣物 id
 */
data class WearableGarment(
    val id: String,
    val name: String,
    val thumbName: String?,
    val slot: TryOnSlot,
    val garmentId: String = id,
    val type: GarmentType? = null,
    val partId: String? = null,
    val bbox: NormalizedRect? = null,
    val sourceName: String = "",
) {
    val worn: WornGarment get() = WornGarment(garmentId, type, partId)
}

data class TryOnUiState(
    val loading: Boolean = true,
    val models: List<BodyProfile> = emptyList(),
    val selectedModelId: String? = null,
    val modelJobs: Map<String, ModelJob> = emptyMap(),
    val garments: List<WearableGarment> = emptyList(),
    val deckPieces: List<StylistDeckPiece> = emptyList(),
    val taxonomy: TaxonomySnapshot = TaxonomySnapshot(emptyList()),
    val hasChatProvider: Boolean = false,
    /** 每个位置选中的衣物 id：同一位置可以叠穿多件，按点选顺序由内到外 */
    val selection: Map<TryOnSlot, List<String>> = emptyMap(),
    val slot: TryOnSlot = TryOnSlot.TOP,
    val views: Set<TryOnView> = TryOnView.entries.toSet(),
    val note: String = "",
    /** 这次试穿对模特外观（妆容、表情等）的临时调整，不修改模特 */
    val look: LookOverride = LookOverride(),
    /** 几个视角并排画在一张图里一起生成（设置项） */
    val together: Boolean = false,
    /** 试穿用的图像服务支持组图：选了不止一个视角时总是一起生成 */
    val imageSets: Boolean = false,
    /** 排队中、进行中与失败的试穿任务 */
    val jobs: List<TryOnJob> = emptyList(),
    /** 最近一次全部成功的试穿任务 */
    val lastSucceeded: TryOnJob? = null,
    /** 生图队列中等待的任务 id（试穿与模特形象共用） */
    val waiting: List<String> = emptyList(),
    val history: List<Outfit> = emptyList(),
    val historyQuery: String = "",
    val historyPage: Int = 0,
    val hasImageProvider: Boolean = true,
    /** 服务商列表已读出（读出前 [hasImageProvider] 只是默认值，没有图像服务时列表顶部随后会插入提示卡片） */
    val providersLoaded: Boolean = false,
    /** 可选的动作：内置 + 用户模板 */
    val poses: List<PoseGuide> = emptyList(),
    /** 选择的动作；null 为默认（保持模特底图的姿势） */
    val poseId: String? = null,
    val backgroundId: String? = null,
    val backgrounds: List<BackgroundTemplate> = emptyList(),
    val backgroundJobs: List<BackgroundJob> = emptyList(),
    val maxReferences: Int = 10,
    val poseCreation: PoseCreation? = null,
) {
    val background: BackgroundTemplate? get() = backgrounds.firstOrNull { it.id == backgroundId }
    val pose: PoseGuide? get() = poses.firstOrNull { it.id == poseId }

    /** 页面数据都已读出：之后列表上方不会再因为数据陆续到达而插入卡片 */
    val ready: Boolean get() = !loading && providersLoaded

    val model: BodyProfile?
        get() = models.firstOrNull { it.id == selectedModelId }
            ?: models.firstOrNull { it.isDefault }
            ?: models.firstOrNull()

    /** 按穿着层次排序（内层在前），也是参考图的顺序：先按位置，同一位置内按点选顺序 */
    val worn: List<WearableGarment>
        get() = SLOTS.flatMap { slot -> selection[slot].orEmpty().mapNotNull { id -> garments.firstOrNull { it.id == id } } }

    /** 选中的几个视角会一起生成（组图，或并排画在一张图里） */
    val generatesTogether: Boolean get() = views.size >= 2 && (imageSets || together)

    /** [id] 在其位置里的层次（1 起，由内到外）；未选中为 0 */
    fun layerOf(slot: TryOnSlot, id: String): Int = selection[slot].orEmpty().indexOf(id) + 1

    fun garmentsFor(slot: TryOnSlot): List<WearableGarment> = garments.filter { it.slot == slot }

    /** 试穿页显示的任务：最近提交的一个 */
    val job: TryOnJob? get() = (jobs + listOfNotNull(lastSucceeded)).maxByOrNull { it.createdAt }

    /** [job] 的排队位置（1 起），不在排队时为 null */
    val jobPosition: Int? get() = job?.let { j -> waiting.indexOf(j.id).takeIf { it >= 0 }?.plus(1) }

    /** 除 [job] 外的其他生图任务（试穿与模特形象，含失败的） */
    val otherImageTasks: Int get() = jobs.count { it.id != job?.id } + modelJobs.size + backgroundJobs.size

    val requiredReferences: Int
        get() = 2 + (if (pose != null) 1 else 0) + (if (backgroundId != null) 1 else 0)

    val exceedsReferenceLimit: Boolean
        get() = hasImageProvider && maxReferences < requiredReferences

    val canGenerate: Boolean
        get() = hasImageProvider && model?.frontImage != null && worn.isNotEmpty() && views.isNotEmpty() && !exceedsReferenceLimit

    /** 将调用图像模型的次数：分别生成时每个视角一次，并排画在一张图里时一次；组图按张数计费，等同于每个视角一次 */
    val imageCalls: Int get() = if (generatesTogether && !imageSets) 1 else views.size

    /**
     * 依次进行的轮数，用于估算耗时：分别生成时各视角并行，同一服务默认同时发出 2 个请求；
     * 一起生成只有一个请求，但要画出几个视角，按两轮估算
     */
    val rounds: Int get() = if (generatesTogether) 2 else (views.size + 1) / 2

    /** 按关键词检索试穿记录（匹配穿搭标题、穿法备注、所穿单品名、模特名、动作/背景名与日期） */
    fun filterHistory(): List<Outfit> {
        val q = historyQuery.trim()
        if (q.isEmpty()) return history
        val tokens = q.lowercase(Locale.ROOT).split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (tokens.isEmpty()) return history
        val modelNames = models.associate { it.id to it.name }
        val poseNames = poses.associate { it.id to it.name }
        val bgNames = backgrounds.associate { it.id to it.name }
        val byKey = garments.associateBy { it.id }
        val byGarmentId = garments.groupBy { it.garmentId }
        val dateFmt = SimpleDateFormat("yyyy-MM-dd MM-dd", Locale.US)

        return history.filter { outfit ->
            val wornNames = buildList {
                outfit.worn.forEach { w ->
                    w.snapshot?.name?.takeIf { it.isNotBlank() }?.let(::add)
                    byKey[w.key]?.let {
                        add(it.name)
                        if (it.sourceName.isNotBlank()) add(it.sourceName)
                    }
                    byGarmentId[w.garmentId].orEmpty().forEach { g ->
                        if (w.partId == null || w.partId == g.partId) {
                            add(g.name)
                            if (g.sourceName.isNotBlank()) add(g.sourceName)
                        }
                    }
                }
            }
            val haystack = buildString {
                append(outfit.name).append(' ')
                append(outfit.note).append(' ')
                outfit.bodyProfileId?.let { modelNames[it] }?.let { append(it).append(' ') }
                outfit.poseId?.let { poseNames[it] }?.let { append(it).append(' ') }
                outfit.backgroundId?.let { bgNames[it] }?.let { append(it).append(' ') }
                wornNames.forEach { append(it).append(' ') }
                append(dateFmt.format(Date(outfit.createdAt)))
            }.lowercase(Locale.ROOT)
            tokens.all { haystack.contains(it) }
        }
    }

    companion object {
        /** 选择栏中位置的顺序，同时也是由内到外的穿着层次 */
        val SLOTS = listOf(
            TryOnSlot.TOP, TryOnSlot.BOTTOM, TryOnSlot.DRESS, TryOnSlot.OUTER,
            TryOnSlot.SHOES, TryOnSlot.HAT, TryOnSlot.ACCESSORY,
        )

        /** 一次最多试穿的件数：参考图再多，模型也难以兼顾每件的细节 */
        const val MAX_WORN = 8

        /** 试穿记录每页展示条数（3 行 × 2 列），避免长列表刷屏卡顿 */
        const val HISTORY_PAGE_SIZE = 6
    }
}

/** 试穿任务成功发出时的即时动态反馈事件（驱动“Biu~”飞星动效与顶部快捷进度胶囊） */
data class TryOnDispatchedEvent(
    val jobId: String,
    val title: String,
    val viewCount: Int,
    val queued: Boolean,
)

@HiltViewModel
class TryOnViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    savedStateHandle: SavedStateHandle,
    bodies: BodyProfileRepository,
    private val outfits: OutfitRepository,
    private val garmentRepository: GarmentRepository,
    taxonomyRepository: TaxonomyRepository,
    providers: AiProviderRepository,
    private val generator: TryOnGenerator,
    modelGenerator: ModelImageGenerator,
    private val poseRepository: PoseRepository,
    private val backgroundRepository: BackgroundRepository,
    private val backgroundGenerator: BackgroundGenerator,
    private val poseDetector: PoseDetector,
    private val runner: ImageTaskRunner,
    private val requests: TryOnRequests,
    private val settings: SettingsRepository,
    private val stylistCoordinator: OutfitStylistCoordinator,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<TryOnRoute>()
    /** 等衣物列表加载后要预选的衣物（[WornGarment.type] 为空时穿上这张照片的所有类别） */
    private var pendingGarments: List<WornGarment> = listOfNotNull(route.garmentId?.let { WornGarment(it, partId = route.partId) })

    private val _state = MutableStateFlow(TryOnUiState())
    val state: StateFlow<TryOnUiState> = _state.asStateFlow()

    /** 其他页面要求滚到试穿记录 */
    val showHistory: StateFlow<Boolean> = requests.showHistory

    fun historyShown() = requests.consume()

    /** 一次性提示（字符串资源 id） */
    private val _messages = Channel<Int>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    /** 试穿任务已送入后台队列/试衣镜的即时发射反馈事件 */
    private val _dispatched = Channel<TryOnDispatchedEvent>(Channel.BUFFERED)
    val dispatched = _dispatched.receiveAsFlow()

    init {
        viewModelScope.launch { backgroundRepository.templates.collect { list ->
            _state.update { it.copy(backgrounds = list) }
        } }
        viewModelScope.launch { backgroundGenerator.jobs.collect { list -> _state.update { it.copy(backgroundJobs = list) } } }
        viewModelScope.launch { backgroundGenerator.created.collect { id ->
            if (id != null) { _state.update { it.copy(backgroundId = id) }; backgroundGenerator.consumeCreated(id) }
        } }
        viewModelScope.launch { bodies.profiles.collect { list -> _state.update { it.copy(models = list) } } }
        viewModelScope.launch { modelGenerator.jobs.collect { jobs -> _state.update { it.copy(modelJobs = jobs) } } }
        viewModelScope.launch { generator.jobs.collect { jobs -> _state.update { it.copy(jobs = jobs) } } }
        viewModelScope.launch { generator.lastSucceeded.collect { job -> _state.update { it.copy(lastSucceeded = job) } } }
        viewModelScope.launch { runner.waiting.collect { ids -> _state.update { it.copy(waiting = ids) } } }
        viewModelScope.launch {
            outfits.outfits.collect { list ->
                _state.update { s ->
                    val next = s.copy(history = list)
                    val maxPage = ((next.filterHistory().size + TryOnUiState.HISTORY_PAGE_SIZE - 1) / TryOnUiState.HISTORY_PAGE_SIZE)
                        .coerceAtLeast(1) - 1
                    next.copy(historyPage = s.historyPage.coerceIn(0, maxPage))
                }
            }
        }
        viewModelScope.launch {
            poseRepository.guides.collect { list ->
                // 选中的模板被删除（包括在其他设备上删除）时回到默认
                _state.update { s -> s.copy(poses = list, poseId = s.poseId?.takeIf { id -> list.any { it.id == id } }) }
            }
        }
        viewModelScope.launch {
            providers.providers.collect { list ->
                _state.update {
                    it.copy(
                        hasImageProvider = list.any { p -> p.apiFormat.generatesImages },
                        hasChatProvider = list.any { p -> !p.apiFormat.generatesImages },
                        providersLoaded = true,
                    )
                }
            }
        }
        viewModelScope.launch {
            // 试穿用哪个服务取决于服务列表与“按任务指定服务”的设置
            combine(providers.providers, settings.settings) { _, s -> s }.collect { s ->
                val provider = providers.resolveFor(AiTask.TRY_ON)
                val imageSets = provider?.let(TryOnAiService::supportsImageSets) ?: false
                _state.update { it.copy(together = s.tryOnTogether, imageSets = imageSets,
                    maxReferences = provider?.let(TryOnAiService::maxInputImages) ?: 10) }
            }
        }
        viewModelScope.launch {
            combine(garmentRepository.summaries, taxonomyRepository.snapshot) { _, taxonomy -> taxonomy }
                .mapLatest { taxonomy ->
                    val all = garmentRepository.getAll()
                    Triple(
                        taxonomy,
                        all.flatMap { it.toWearables(taxonomy) },
                        all.flatMap { it.toStylistDeckPieces(taxonomy) },
                    )
                }
                .collect { (taxonomy, garments, deckPieces) ->
                    _state.update { s ->
                        // 衣物被删除或改成不可试穿时，同步移除选择
                        val ids = garments.associateBy { it.id }
                        val selection = s.selection
                            .mapValues { (slot, list) -> list.filter { id -> ids[id]?.slot == slot } }
                            .filterValues { it.isNotEmpty() }
                        s.copy(
                            loading = false,
                            garments = garments,
                            deckPieces = deckPieces,
                            taxonomy = taxonomy,
                            selection = selection,
                        )
                    }
                    applyPendingGarments()
                }
        }
        route.outfitId?.let { id -> viewModelScope.launch { prefillFrom(id) } }
        viewModelScope.launch {
            requests.prefillGarments.collect { items ->
                if (items.isNotEmpty()) {
                    pendingGarments = items.take(TryOnUiState.MAX_WORN)
                    _state.update { it.copy(selection = emptyMap()) }
                    applyPendingGarments()
                    requests.consumePrefill()
                }
            }
        }
    }

    fun selectModel(id: String) = _state.update { it.copy(selectedModelId = id) }

    fun selectSlot(slot: TryOnSlot) = _state.update { it.copy(slot = slot) }

    fun toggleView(view: TryOnView) = _state.update {
        it.copy(views = if (view in it.views) it.views - view else it.views + view)
    }

    fun setNote(note: String) = _state.update { it.copy(note = note.take(200)) }

    fun setHistoryQuery(query: String) = _state.update {
        it.copy(historyQuery = query.take(80), historyPage = 0)
    }

    fun setHistoryPage(page: Int) = _state.update { s ->
        val maxPage = ((s.filterHistory().size + TryOnUiState.HISTORY_PAGE_SIZE - 1) / TryOnUiState.HISTORY_PAGE_SIZE)
            .coerceAtLeast(1) - 1
        s.copy(historyPage = page.coerceIn(0, maxPage))
    }

    fun setLook(look: LookOverride) = _state.update { it.copy(look = look) }

    fun setTogether(enabled: Boolean) {
        _state.update { it.copy(together = enabled) }
        viewModelScope.launch { settings.setTryOnTogether(enabled) }
    }

    /** 选择动作；null 为默认 */
    fun selectBackground(id: String?) = _state.update { it.copy(backgroundId = id) }
    fun createBackground(uri: Uri, name: String, extract: Boolean) = backgroundGenerator.start(uri, name, extract)
    fun renameBackground(id: String, name: String) { viewModelScope.launch { backgroundRepository.rename(id, name) } }
    fun deleteBackground(id: String) { viewModelScope.launch {
        backgroundRepository.delete(id)
        _state.update { if (it.backgroundId == id) it.copy(backgroundId = null) else it }
    } }
    fun cancelBackground(id: String) = backgroundGenerator.cancel(id)
    fun retryBackground(id: String) = backgroundGenerator.retry(id)

    fun selectPose(id: String?) = _state.update { it.copy(poseId = id) }

    /** 从照片识别动作（本机离线识别），识别完成后由用户命名保存 */
    fun createPoseFrom(uri: Uri) {
        _state.update { it.copy(poseCreation = PoseCreation.Detecting) }
        viewModelScope.launch {
            val result = try {
                val d = poseDetector.detect(uri)
                PoseCreation.Ready(d.photo, d.onPhoto, d.skeleton)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                PoseCreation.Failed(e.message ?: e.javaClass.simpleName)
            }
            _state.update { if (it.poseCreation == PoseCreation.Detecting) it.copy(poseCreation = result) else it }
        }
    }

    fun editPoseDraft(name: String, description: String) = _state.update { s ->
        val ready = s.poseCreation as? PoseCreation.Ready ?: return@update s
        s.copy(poseCreation = ready.copy(name = name.take(20), description = description.take(80)))
    }

    /** 左右翻转识别出的动作（照片骨骼一起翻转，保持与照片对应关系一目了然） */
    fun mirrorPoseDraft() = _state.update { s ->
        val ready = s.poseCreation as? PoseCreation.Ready ?: return@update s
        s.copy(poseCreation = ready.copy(skeleton = ready.skeleton.mirrored(), mirrored = !ready.mirrored))
    }

    fun mirrorPose(id: String) {
        viewModelScope.launch { poseRepository.mirror(id) }
    }

    fun savePoseDraft() {
        val ready = _state.value.poseCreation as? PoseCreation.Ready ?: return
        if (ready.saving) return
        _state.update { it.copy(poseCreation = ready.copy(saving = true)) }
        viewModelScope.launch {
            val template = try {
                poseRepository.create(ready.name, ready.description, ready.skeleton, ready.photo, ready.mirrored)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(poseCreation = PoseCreation.Failed(e.message ?: context.getString(R.string.pose_save_failed))) }
                return@launch
            }
            _state.update { it.copy(poseCreation = null, poseId = template.id) }
            _messages.trySend(R.string.pose_saved)
        }
    }

    fun dismissPoseCreation() = _state.update { it.copy(poseCreation = null) }

    fun updatePose(id: String, name: String, description: String) {
        viewModelScope.launch { poseRepository.update(id, name, description) }
    }

    fun deletePose(id: String) {
        _state.update { if (it.poseId == id) it.copy(poseId = null) else it }
        viewModelScope.launch { poseRepository.delete(id) }
    }

    /** 选中 / 取消：同一位置可以选多件叠穿（按点选顺序由内到外），同一件再点一次即取消 */
    fun toggle(garment: WearableGarment) {
        val s = _state.value
        when {
            garment.id in s.selection[garment.slot].orEmpty() -> _state.update { it.copy(selection = it.selection.without(garment)) }
            s.worn.size >= TryOnUiState.MAX_WORN -> _messages.trySend(R.string.tryon_too_many)
            else -> wear(garment)
        }
    }

    fun moveLayer(garment: WearableGarment, direction: Int) = _state.update { s ->
        val list = s.selection[garment.slot].orEmpty().toMutableList()
        val from = list.indexOf(garment.id)
        val to = from + direction
        if (from < 0 || to !in list.indices) s else {
            list.add(to, list.removeAt(from))
            s.copy(selection = s.selection + (garment.slot to list))
        }
    }

    fun takeOff(slot: TryOnSlot) = _state.update { it.copy(selection = it.selection - slot) }

    fun takeOffAll() = _state.update { it.copy(selection = emptyMap()) }

    /** AI 穿搭灵感师共享状态与试穿页直接套用 */
    val stylistState: StateFlow<AiStylistUiState> = stylistCoordinator.state

    fun setStylistWish(wish: String) = stylistCoordinator.setWish(wish)

    fun selectStylistProposal(index: Int) = stylistCoordinator.selectProposal(index)

    fun toggleStylistGarment(id: String) = stylistCoordinator.toggleChecked(id)

    fun selectAllStylistGarments() = stylistCoordinator.selectAllInActiveProposal()

    fun togglePinStylistGarment(id: String) = stylistCoordinator.togglePinned(id)

    fun generateAiOutfits(wishOverride: String? = null, languageTag: String = "zh-CN") {
        viewModelScope.launch {
            stylistCoordinator.generate(wishOverride = wishOverride, languageTag = languageTag)
        }
    }

    /** 将用户在灵感搭配中勾选的衣服组合（保留逐件 WornGarment 身份）一键换到模特身上 */
    fun applyInspiredGarments(items: List<WornGarment>) {
        if (items.isEmpty()) return
        pendingGarments = items.take(TryOnUiState.MAX_WORN)
        _state.update { it.copy(selection = emptyMap()) }
        applyPendingGarments()
        _messages.trySend(R.string.v2_tryon_outfit_applied)
    }

    fun generate() {
        val s = _state.value
        val model = s.model
        val problem = when {
            model == null || model.frontImage == null -> R.string.tryon_need_model_image
            s.worn.isEmpty() -> R.string.tryon_need_garment
            s.views.isEmpty() -> R.string.tryon_need_view
            else -> null
        }
        if (problem != null || model == null) {
            _messages.trySend(problem ?: R.string.tryon_need_model_image)
            return
        }
        val worn = s.worn.map { it.worn }
        val note = s.note.trim()
        // 与模特相同的项等于跟随模特
        val look = s.look.relativeTo(model.look)
        // 连点或重复提交：相同的试穿还在排队或生成中
        val duplicate = s.jobs.any {
            (it.queued || it.running) && it.modelId == model.id && it.worn.map { w -> w.key } == worn.map { w -> w.key } &&
                it.views.keys == s.views && it.note == note && it.poseId == s.pose?.id && it.backgroundId == s.backgroundId && it.look == look && it.together == s.together
        }
        if (duplicate) {
            _messages.trySend(R.string.tryon_busy)
            return
        }
        val busy = runner.current.value != null || runner.waiting.value.isNotEmpty()
        val title = s.worn.joinToString(" + ") { it.name }
        val jobId = generator.start(model.id, worn, s.views, note, s.pose?.id, title, look, s.together, s.backgroundId) ?: return
        _dispatched.trySend(
            TryOnDispatchedEvent(
                jobId = jobId,
                title = title,
                viewCount = s.views.size,
                queued = busy,
            ),
        )
    }

    fun cancelJob(jobId: String) = generator.cancel(jobId)

    /** 重试失败的视角（结果写入同一条试穿记录） */
    fun retryFailedViews(jobId: String) {
        generator.retryFailed(jobId)
    }

    fun dismissJob(jobId: String) = generator.dismiss(jobId)

    /** 穿上一件：加在该位置的最外层。连衣裙也可以和上装、下装叠穿（如衬衫外搭背带裙），不再互相替换 */
    private fun wear(garment: WearableGarment) = _state.update { s ->
        val list = s.selection[garment.slot].orEmpty()
        if (garment.id in list) s else s.copy(selection = s.selection + (garment.slot to list + garment.id), slot = garment.slot)
    }

    private fun LookOverride.relativeTo(base: ModelLook) = LookOverride(
        makeup = makeup?.takeIf { it != base.makeup },
        retouch = retouch?.takeIf { it != base.retouch },
        expression = expression?.takeIf { it != base.expression },
        style = style?.takeIf { it != base.style },
    )

    private fun Map<TryOnSlot, List<String>>.without(garment: WearableGarment): Map<TryOnSlot, List<String>> {
        val rest = this[garment.slot].orEmpty() - garment.id
        return if (rest.isEmpty()) this - garment.slot else this + (garment.slot to rest)
    }

    /** “重新试穿”：恢复记录中的模特、衣物与补充要求 */
    private suspend fun prefillFrom(outfitId: String) {
        val outfit = outfits.get(outfitId) ?: return
        _state.update { it.copy(selectedModelId = outfit.bodyProfileId ?: it.selectedModelId, note = outfit.note, poseId = outfit.poseId, backgroundId = outfit.backgroundId) }
        pendingGarments = outfit.worn
        applyPendingGarments()
    }

    private fun applyPendingGarments() {
        val s = _state.value
        if (s.loading || pendingGarments.isEmpty()) return
        if (pendingGarments.any { w -> w.partId != null && s.garments.none { it.garmentId == w.garmentId && it.partId == w.partId } }) {
            _messages.trySend(R.string.tryon_selection_changed)
        }
        pendingGarments.flatMap { w -> s.garments.filter { it.garmentId == w.garmentId && (if (w.partId != null) it.partId == w.partId else w.type == null || it.type == w.type) } }.forEach(::wear)
        pendingGarments = emptyList()
    }

    /** 同照片同类别的各件衣物也使用独立 key 与取图范围。 */
    private fun Garment.toWearables(taxonomy: TaxonomySnapshot): List<WearableGarment> =
        TryOnResolver.resolveParts(tryOn, taxonomy.garmentTypesOf(categoryIds), tags).mapNotNull { part ->
            val source = imageFor(part) ?: return@mapNotNull null
            WearableGarment(
                id = WornGarment(id, part.type, part.id).key,
                name = part.name.ifBlank { displayName },
                thumbName = source.fileName,
                slot = part.type.slot,
                garmentId = id,
                type = part.type,
                partId = part.id,
                bbox = part.bbox,
                sourceName = displayName,
            )
        }
}
