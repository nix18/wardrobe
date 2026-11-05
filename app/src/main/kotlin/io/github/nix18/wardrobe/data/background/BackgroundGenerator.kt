package io.github.nix18.wardrobe.data.background

import android.net.Uri
import io.github.nix18.wardrobe.core.model.AiTask
import io.github.nix18.wardrobe.core.model.Ids
import io.github.nix18.wardrobe.core.model.TryOnView
import io.github.nix18.wardrobe.data.ai.AiService
import io.github.nix18.wardrobe.data.image.ImageStore
import io.github.nix18.wardrobe.data.tasks.ImageTaskRunner
import io.github.nix18.wardrobe.data.tryon.StepState
import io.github.nix18.wardrobe.data.tryon.ViewsProgress
import io.github.nix18.wardrobe.data.tryon.toUserMessage
import io.github.nix18.wardrobe.di.ApplicationScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

data class BackgroundJob(
    val id: String,
    val name: String,
    val sourceImage: String? = null,
    val extract: Boolean = true,
    val queued: Boolean = true,
    override val error: String? = null,
    override val views: Map<TryOnView, StepState> = mapOf(TryOnView.FRONT to StepState.Pending),
) : ViewsProgress

/** 创建时一次提取，之后所有试穿复用空场景。与模特/试穿共用队列、前台保活、取消和重试。 */
@Singleton
class BackgroundGenerator @Inject constructor(
    @param:ApplicationScope private val scope: CoroutineScope,
    private val ai: AiService,
    private val images: ImageStore,
    private val backgrounds: BackgroundRepository,
    private val runner: ImageTaskRunner,
) {
    private val _jobs = MutableStateFlow<List<BackgroundJob>>(emptyList())
    val jobs = _jobs.asStateFlow()
    private val _created = MutableStateFlow<String?>(null)
    val created = _created.asStateFlow()
    private val running = ConcurrentHashMap<String, Job>()
    private val sources = ConcurrentHashMap<String, Uri>()

    fun start(uri: Uri, name: String, extract: Boolean): String {
        val job = BackgroundJob(Ids.newId(), name.trim().take(30).ifBlank { "我的背景" }, extract = extract)
        sources[job.id] = uri
        _jobs.update { it + job }
        launch(job)
        return job.id
    }
    fun consumeCreated(id: String) { _created.compareAndSet(id, null) }
    fun retry(id: String) {
        if (running[id]?.isActive == true) return
        val job = _jobs.value.firstOrNull { it.id == id } ?: return
        val next = job.copy(queued = true, error = null, views = mapOf(TryOnView.FRONT to StepState.Pending))
        update(next)
        launch(next)
    }
    fun cancel(id: String) {
        running[id]?.cancel()
        val old = _jobs.value.firstOrNull { it.id == id }
        _jobs.update { list -> list.filterNot { it.id == id } }
        sources.remove(id)
        if (running[id] == null) scope.launch { images.deleteWithThumbs(listOfNotNull(old?.sourceImage)) }
    }
    fun dismiss(id: String) { if (running[id]?.isActive != true) cancel(id) }
    private fun update(job: BackgroundJob) = _jobs.update { list -> list.map { if (it.id == job.id) job else it } }

    private fun launch(initial: BackgroundJob) {
        val task = scope.launch(start = CoroutineStart.LAZY) {
            var source = initial.sourceImage
            var generated: String? = null
            var committed = false
            try {
                val prepare: suspend () -> Unit = {
                    source = source ?: images.import(requireNotNull(sources[initial.id])).fileName
                    update(initial.copy(sourceImage = source, queued = false, views = mapOf(TryOnView.FRONT to StepState.Running)))
                    val file = if (initial.extract) {
                        val service = ai.tryOnService()
                        val result = service.extractBackground(ai.providerFor(AiTask.TRY_ON), images.readForAi(requireNotNull(source), 1280))
                        images.saveGenerated(result.bytes).also { generated = it }
                    } else requireNotNull(source)
                    currentCoroutineContext().ensureActive()
                    // 保存完成后所有权转交模板；取消不应删掉已经提交的文件。
                    withContext(NonCancellable) {
                        val template = backgrounds.create(initial.name, file, source.takeIf { initial.extract })
                        committed = true
                        _jobs.update { list -> list.filterNot { it.id == initial.id } }
                        _created.value = template.id
                        sources.remove(initial.id)
                    }
                }
                val onStart = { update(initial.copy(queued = false, views = mapOf(TryOnView.FRONT to StepState.Running))) }
                if (initial.extract) runner.run(initial.id, onStart, prepare)
                else {
                    // 直接保存空场景只做本地 IO，不触发生图的通知权限和前台服务。
                    onStart()
                    prepare()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                update(initial.copy(sourceImage = source, queued = false, error = e.toUserMessage(),
                    views = mapOf(TryOnView.FRONT to StepState.Failed(e.toUserMessage()))))
            } finally {
                running.remove(initial.id)
                if (!committed) withContext(NonCancellable) {
                    images.deleteWithThumbs(listOfNotNull(generated))
                    if (_jobs.value.none { it.id == initial.id }) images.deleteWithThumbs(listOfNotNull(source))
                }
            }
        }
        running[initial.id] = task
        task.start()
    }
}
