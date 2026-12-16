package io.github.nix18.wardrobe.ui.garment

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.nix18.wardrobe.core.ai.AiException
import io.github.nix18.wardrobe.core.domain.DedupeProgress
import io.github.nix18.wardrobe.core.domain.TagVocabulary
import io.github.nix18.wardrobe.core.model.ComparisonVerdict
import io.github.nix18.wardrobe.core.model.GarmentAnalysis
import io.github.nix18.wardrobe.core.model.GarmentType
import io.github.nix18.wardrobe.core.model.Ids
import io.github.nix18.wardrobe.core.model.TryOnPart
import io.github.nix18.wardrobe.core.model.TagDimension
import io.github.nix18.wardrobe.data.ai.AiService
import io.github.nix18.wardrobe.data.dedupe.DuplicateCheckService
import io.github.nix18.wardrobe.data.image.ImageStore
import io.github.nix18.wardrobe.data.image.importErrorMessage
import io.github.nix18.wardrobe.data.repo.AnalysisMerger
import io.github.nix18.wardrobe.data.repo.DraftImage
import io.github.nix18.wardrobe.data.repo.GarmentDraft
import io.github.nix18.wardrobe.data.repo.GarmentRepository
import io.github.nix18.wardrobe.data.repo.TaxonomyRepository
import io.github.nix18.wardrobe.data.repo.TaxonomySnapshot
import io.github.nix18.wardrobe.data.settings.SettingsRepository
import io.github.nix18.wardrobe.ui.navigation.GarmentEditRoute
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface AnalysisUiState {
    data object Idle : AnalysisUiState
    data object Running : AnalysisUiState
    data class Done(val model: String?) : AnalysisUiState
    data class Failed(val message: String) : AnalysisUiState
}

/** 查重候选（编辑页展示） */
data class DuplicateCandidateUi(
    val garmentId: String,
    val name: String,
    val thumbName: String?,
    val tagScore: Float,
    val imageScore: Float?,
    val verdict: ComparisonVerdict? = null,
    val error: String? = null,
)

sealed interface DuplicateHint {
    data object None : DuplicateHint
    data class Checking(val message: String) : DuplicateHint
    /** [verified] 为 true 表示已经过 AI 成对比对 */
    data class Candidates(val items: List<DuplicateCandidateUi>, val verified: Boolean) : DuplicateHint
    data class Failed(val message: String) : DuplicateHint
}

data class GarmentEditUiState(
    val loading: Boolean = true,
    val isNew: Boolean = true,
    val draft: GarmentDraft = GarmentDraft(),
    val taxonomy: TaxonomySnapshot = TaxonomySnapshot(emptyList()),
    val vocabulary: Map<TagDimension, List<TagVocabulary.Term>> = emptyMap(),
    val importing: Boolean = false,
    val analysis: AnalysisUiState = AnalysisUiState.Idle,
    val aiConfigured: Boolean = false,
    val duplicate: DuplicateHint = DuplicateHint.None,
    val saving: Boolean = false,
    val dirty: Boolean = false,
    val message: String? = null,
)

sealed interface GarmentEditEvent {
    data class Saved(val id: String) : GarmentEditEvent
    data object Discarded : GarmentEditEvent
}

@HiltViewModel
class GarmentEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val garments: GarmentRepository,
    private val taxonomy: TaxonomyRepository,
    private val imageStore: ImageStore,
    private val ai: AiService,
    private val dedupe: DuplicateCheckService,
    private val settings: SettingsRepository,
    private val handoff: DraftHandoff,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<GarmentEditRoute>()

    private val _state = MutableStateFlow(GarmentEditUiState(isNew = route.id == null))
    val state: StateFlow<GarmentEditUiState> = _state.asStateFlow()

    private val _events = Channel<GarmentEditEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    /** 最近一次识别结果（查重使用） */
    private var lastAnalysis: GarmentAnalysis? = null
    private var analysisJob: Job? = null
    private var dedupeJob: Job? = null

    init {
        viewModelScope.launch {
            val snapshot = taxonomy.current()
            val aiConfigured = ai.isConfigured()
            val vocabulary = TagVocabulary.build(garments.allTags.first())
            val draft = route.id?.let { id -> garments.get(id)?.let { GarmentDraft.from(it) } } ?: GarmentDraft()
            _state.update {
                it.copy(loading = false, draft = draft, taxonomy = snapshot, vocabulary = vocabulary, aiConfigured = aiConfigured)
            }
            launch { taxonomy.snapshot.collect { s -> _state.update { it.copy(taxonomy = s) } } }

            if (route.imageUris.isNotEmpty()) importImages(route.imageUris.map(Uri::parse))

            val handed = route.handoffKey?.let { handoff.take(it) }
            when {
                handed != null -> applyAnalysis(handed, overwrite = true)
                route.id == null && aiConfigured && settings.current().autoAnalyze &&
                    _state.value.draft.images.isNotEmpty() -> analyze(overwrite = false)
            }
        }
    }

    // ------------------------------------------------------------------ 图片

    fun addImages(uris: List<Uri>) {
        viewModelScope.launch {
            val hadImages = _state.value.draft.images.isNotEmpty()
            importImages(uris)
            // 新建时第一次加图后自动识别
            if (!hadImages && _state.value.isNew && _state.value.aiConfigured && settings.current().autoAnalyze &&
                _state.value.analysis == AnalysisUiState.Idle
            ) {
                analyze(overwrite = false)
            }
        }
    }

    private suspend fun importImages(uris: List<Uri>) {
        _state.update { it.copy(importing = true) }
        val failures = mutableListOf<String>()
        val imported = uris.mapNotNull { uri ->
            runCatching { imageStore.import(uri) }.onFailure { failures += it.importErrorMessage() }.getOrNull()
        }
        _state.update {
            it.copy(
                importing = false,
                dirty = it.dirty || imported.isNotEmpty(),
                draft = it.draft.copy(images = it.draft.images + imported.map { stored -> DraftImage.New(stored) }),
                message = if (failures.isNotEmpty()) {
                    "有 ${failures.size} 张图片读取失败：${failures.distinct().joinToString("；")}"
                } else {
                    it.message
                },
            )
        }
    }

    fun removeImage(key: String) = editDraft { d -> d.copy(images = d.images.filterNot { it.key == key }) }

    fun makeCover(key: String) = editDraft { d ->
        val image = d.images.firstOrNull { it.key == key } ?: return@editDraft d
        d.copy(images = listOf(image) + d.images.filterNot { it.key == key },
            tryOn = d.tryOn.copy(detected = d.tryOn.identifiedParts.map { it.copy(imageId = it.imageId ?: d.images.firstOrNull()?.key) }))
    }

    // ------------------------------------------------------------------ 字段编辑

    private fun editDraft(transform: (GarmentDraft) -> GarmentDraft) =
        _state.update { it.copy(draft = transform(it.draft), dirty = true) }

    fun setName(value: String) = editDraft { it.copy(name = value) }

    fun setNotes(value: String) = editDraft { it.copy(notes = value) }

    fun setBrand(value: String) = editDraft { it.copy(brand = value) }

    fun setSize(value: String) = editDraft { it.copy(size = value) }

    fun setPrice(value: String) = editDraft { it.copy(price = value.trim().toDoubleOrNull()) }

    fun setLocation(id: String?) = editDraft { d -> d.copy(locationId = if (d.locationId == id) null else id) }

    fun toggleStyle(id: String) = editDraft { d ->
        d.copy(styleIds = if (id in d.styleIds) d.styleIds - id else d.styleIds + id)
    }

    /** 一级快捷分类胶囊：同步更新单品试穿版型并置 enabled = wearable，确保无 AI 手动录衣也能直接进晾衣绳、摇一套和魔法试衣镜 */
    fun setQuickCategory(categoryId: String) = editDraft { draft ->
        val snapshot = _state.value.taxonomy
        val catalog = snapshot.catalog
        val garmentType = catalog.type(categoryId)
        val currentParts = draft.partsForEditing(snapshot)
        val coverId = draft.images.firstOrNull()?.key
        val first = (currentParts.firstOrNull() ?: TryOnPart(garmentType, id = Ids.newId(), imageId = coverId))
            .copy(
                categoryId = categoryId,
                type = garmentType,
                enabled = garmentType.wearable,
                imageId = coverId,
            )
        val rest = if (currentParts.size > 1) currentParts.drop(1) else emptyList()
        draft.copy(
            categoryIds = listOf(categoryId),
            tryOn = draft.tryOn.copy(
                type = GarmentType.AUTO,
                parts = emptyList(),
                detected = listOf(catalog.classify(first, listOf(categoryId))) + rest,
                partsEdited = true,
            ),
        )
    }

    fun toggleFavorite() = editDraft { it.copy(favorite = !it.favorite) }

    fun addTag(dimension: TagDimension, value: String) = editDraft { d ->
        val v = value.trim()
        if (v.isEmpty()) d else d.copy(tags = d.tags.with(dimension, d.tags[dimension] + v))
    }

    fun removeTag(dimension: TagDimension, value: String) = editDraft { d ->
        d.copy(tags = d.tags.with(dimension, d.tags[dimension] - value))
    }

    fun setDescription(value: String) = editDraft { d -> d.copy(tags = d.tags.copy(description = value)) }

    private fun editParts(transform: (List<TryOnPart>) -> List<TryOnPart>) = editDraft { draft ->
        val parts = transform(draft.partsForEditing(_state.value.taxonomy))
        draft.copy(tryOn = draft.tryOn.copy(type = GarmentType.AUTO, parts = emptyList(), detected = parts, partsEdited = true))
    }

    fun savePart(part: TryOnPart) = editParts { list ->
        val classified = _state.value.taxonomy.catalog.classify(part)
        if (list.any { it.id == part.id }) list.map { if (it.id == part.id) classified else it } else list + classified
    }

    fun removePart(id: String) = editParts { list -> list.filterNot { it.id == id } }

    fun movePart(id: String, direction: Int) = editParts { list ->
        val from = list.indexOfFirst { it.id == id }
        val neighbors = list.indices.filter { list[it].type.slot == list.getOrNull(from)?.type?.slot }
        val to = neighbors.getOrNull(neighbors.indexOf(from) + direction)
        if (from < 0 || to == null) list else list.toMutableList().apply { add(to, removeAt(from)) }
    }

    fun consumeMessage() = _state.update { it.copy(message = null) }

    // ------------------------------------------------------------------ AI 识别

    fun analyze(overwrite: Boolean) {
        val cover = _state.value.draft.images.firstOrNull() ?: run {
            _state.update { it.copy(message = "请先添加照片") }
            return
        }
        analysisJob?.cancel()
        analysisJob = viewModelScope.launch {
            _state.update { it.copy(analysis = AnalysisUiState.Running) }
            try {
                val analysis = ai.analyzeFile(cover.fileName)
                check(_state.value.draft.images.any { it.key == cover.key }) { "识别来源照片已移除，请重新识别当前照片" }
                applyAnalysis(analysis, overwrite, cover.key)
            } catch (e: CancellationException) {
                throw e
            } catch (e: AiException) {
                _state.update { it.copy(analysis = AnalysisUiState.Failed(e.userMessage)) }
            } catch (e: Exception) {
                _state.update { it.copy(analysis = AnalysisUiState.Failed(e.message ?: e.javaClass.simpleName)) }
            }
        }
    }

    private suspend fun applyAnalysis(analysis: GarmentAnalysis, overwrite: Boolean, sourceImageId: String? = _state.value.draft.images.firstOrNull()?.key) {
        lastAnalysis = analysis
        _state.update {
            it.copy(
                draft = AnalysisMerger.apply(it.draft, analysis, it.taxonomy, overwrite, sourceImageId),
                analysis = AnalysisUiState.Done(analysis.model),
                dirty = true,
            )
        }
        if (_state.value.isNew && settings.current().checkDuplicateOnAdd) quickDuplicateCheck(analysis)
    }

    // ------------------------------------------------------------------ 查重

    /** 本地向量快速匹配（不调用 AI） */
    private suspend fun quickDuplicateCheck(analysis: GarmentAnalysis) {
        val candidates = runCatching { dedupe.quickCandidates(analysis, excludeId = _state.value.draft.id) }.getOrElse {
            _state.update { s -> s.copy(duplicate = DuplicateHint.Failed(it.message ?: "查重失败")) }
            return
        }
        if (candidates.isEmpty()) {
            _state.update { it.copy(duplicate = DuplicateHint.None) }
            return
        }
        val byId = garments.getMany(candidates.map { it.garmentId }).associateBy { it.id }
        val items = candidates.mapNotNull { c ->
            val g = byId[c.garmentId] ?: return@mapNotNull null
            DuplicateCandidateUi(g.id, g.displayName, g.coverImage?.thumbName, c.tagScore, c.imageScore)
        }
        _state.update { it.copy(duplicate = if (items.isEmpty()) DuplicateHint.None else DuplicateHint.Candidates(items, verified = false)) }
    }

    /** 用 AI 对候选逐一成对比对 */
    fun verifyDuplicates() {
        val analysis = lastAnalysis ?: return
        val cover = _state.value.draft.images.firstOrNull()
        dedupeJob?.cancel()
        dedupeJob = viewModelScope.launch {
            val results = linkedMapOf<String, DuplicateCandidateUi>()
            try {
                dedupe.checkAnalysis(
                    analysis = analysis,
                    imageFile = cover?.fileName,
                    signature = (cover as? DraftImage.New)?.stored?.signature
                        ?: (cover as? DraftImage.Existing)?.image?.signature,
                    excludeId = _state.value.draft.id,
                ).collect { progress ->
                    when (progress) {
                        is DedupeProgress.CandidatesFound -> {
                            val byId = garments.getMany(progress.candidates.map { it.garmentId }).associateBy { it.id }
                            progress.candidates.forEach { c ->
                                val g = byId[c.garmentId] ?: return@forEach
                                results[g.id] = DuplicateCandidateUi(g.id, g.displayName, g.coverImage?.thumbName, c.tagScore, c.imageScore)
                            }
                            _state.update { it.copy(duplicate = DuplicateHint.Checking("找到 ${results.size} 个候选，开始 AI 比对…")) }
                        }
                        is DedupeProgress.Comparing -> _state.update {
                            it.copy(duplicate = DuplicateHint.Checking("AI 比对中 ${progress.index + 1}/${progress.total}…"))
                        }
                        is DedupeProgress.Compared -> {
                            val id = progress.result.candidate.garmentId
                            results[id]?.let { results[id] = it.copy(verdict = progress.result.verdict, error = progress.result.error) }
                        }
                        is DedupeProgress.Finished -> _state.update {
                            it.copy(
                                duplicate = if (results.isEmpty()) DuplicateHint.None
                                else DuplicateHint.Candidates(
                                    results.values.sortedByDescending { c -> (if (c.verdict?.same == true) 1 else 0) * 10 + c.tagScore },
                                    verified = true,
                                ),
                            )
                        }
                        else -> _state.update { it.copy(duplicate = DuplicateHint.Checking("正在匹配…")) }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val message = (e as? AiException)?.userMessage ?: e.message ?: "查重失败"
                _state.update { it.copy(duplicate = DuplicateHint.Failed(message)) }
            }
        }
    }

    fun dismissDuplicates() = _state.update { it.copy(duplicate = DuplicateHint.None) }

    // ------------------------------------------------------------------ 保存 / 放弃

    fun save() {
        val current = _state.value
        if (current.saving) return
        if (current.draft.images.isEmpty() && current.draft.name.isBlank()) {
            _state.update { it.copy(message = "请至少添加一张照片或填写名称") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(saving = true) }
            runCatching { garments.save(current.draft) }
                .onSuccess { saved ->
                    _state.update { it.copy(saving = false, dirty = false) }
                    _events.send(GarmentEditEvent.Saved(saved.id))
                }
                .onFailure { e -> _state.update { it.copy(saving = false, message = "保存失败：${e.message}") } }
        }
    }

    /** 放弃编辑：删除本次新导入但未保存的图片 */
    fun discard() {
        viewModelScope.launch {
            val newImages = _state.value.draft.images.filterIsInstance<DraftImage.New>()
            imageStore.delete(newImages.flatMap { listOf(it.fileName, it.thumbName) })
            _events.send(GarmentEditEvent.Discarded)
        }
    }
}
