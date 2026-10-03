package io.github.nix18.wardrobe.ui.search

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.nix18.wardrobe.core.ai.AiException
import io.github.nix18.wardrobe.core.domain.DedupeProgress
import io.github.nix18.wardrobe.core.model.GarmentAnalysis
import io.github.nix18.wardrobe.data.dedupe.DuplicateCheckService
import io.github.nix18.wardrobe.data.repo.AiProviderRepository
import io.github.nix18.wardrobe.data.repo.GarmentRepository
import io.github.nix18.wardrobe.ui.garment.DraftHandoff
import io.github.nix18.wardrobe.ui.garment.DuplicateCandidateUi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class StepStatus { WAITING, RUNNING, DONE, FAILED }

data class DedupeStep(val title: String, val status: StepStatus = StepStatus.WAITING, val detail: String? = null)

data class DuplicateCheckUiState(
    val imageUri: Uri? = null,
    val running: Boolean = false,
    val steps: List<DedupeStep> = initialSteps(),
    val analysis: GarmentAnalysis? = null,
    val candidates: List<DuplicateCandidateUi> = emptyList(),
    val finished: Boolean = false,
    val error: String? = null,
    val aiConfigured: Boolean = false,
) {
    val duplicates: List<DuplicateCandidateUi> get() = candidates.filter { it.verdict?.same == true }

    companion object {
        fun initialSteps() = listOf(DedupeStep("识别标签"), DedupeStep("向量匹配"), DedupeStep("AI 成对比对"))
    }
}

@HiltViewModel
class DuplicateCheckViewModel @Inject constructor(
    private val dedupe: DuplicateCheckService,
    private val garments: GarmentRepository,
    private val handoff: DraftHandoff,
    providers: AiProviderRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(DuplicateCheckUiState())
    val state: StateFlow<DuplicateCheckUiState> = _state.asStateFlow()
    private var job: Job? = null

    init {
        viewModelScope.launch { providers.providers.collect { list -> _state.update { it.copy(aiConfigured = list.any { p -> !p.apiFormat.generatesImages }) } } }
    }

    fun check(uri: Uri) {
        job?.cancel()
        _state.update { DuplicateCheckUiState(imageUri = uri, running = true, aiConfigured = it.aiConfigured) }
        job = viewModelScope.launch {
            val results = linkedMapOf<String, DuplicateCandidateUi>()
            try {
                dedupe.checkImage(uri).collect { progress -> onProgress(progress, results) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val message = (e as? AiException)?.userMessage ?: e.message ?: e.javaClass.simpleName
                _state.update { s ->
                    s.copy(
                        running = false,
                        error = message,
                        steps = s.steps.map { if (it.status == StepStatus.RUNNING) it.copy(status = StepStatus.FAILED) else it },
                    )
                }
            }
        }
    }

    private suspend fun onProgress(progress: DedupeProgress, results: LinkedHashMap<String, DuplicateCandidateUi>) {
        when (progress) {
            DedupeProgress.Analyzing -> step(0, StepStatus.RUNNING)
            is DedupeProgress.Analyzed -> {
                _state.update { it.copy(analysis = progress.analysis) }
                step(0, StepStatus.DONE, progress.analysis.name.ifBlank { null })
            }
            DedupeProgress.Searching -> step(1, StepStatus.RUNNING)
            is DedupeProgress.CandidatesFound -> {
                val byId = garments.getMany(progress.candidates.map { it.garmentId }).associateBy { it.id }
                progress.candidates.forEach { c ->
                    val g = byId[c.garmentId] ?: return@forEach
                    results[g.id] = DuplicateCandidateUi(g.id, g.displayName, g.coverImage?.thumbName, c.tagScore, c.imageScore)
                }
                _state.update { it.copy(candidates = results.values.toList()) }
                step(1, StepStatus.DONE, if (results.isEmpty()) "没有相似的衣物" else "找到 ${results.size} 个候选")
                if (results.isNotEmpty()) step(2, StepStatus.RUNNING)
            }
            is DedupeProgress.Comparing -> step(2, StepStatus.RUNNING, "${progress.index + 1} / ${progress.total}")
            is DedupeProgress.Compared -> {
                val id = progress.result.candidate.garmentId
                results[id]?.let { results[id] = it.copy(verdict = progress.result.verdict, error = progress.result.error) }
                _state.update { it.copy(candidates = results.values.toList()) }
            }
            is DedupeProgress.Finished -> {
                val sorted = results.values.sortedWith(
                    compareByDescending<DuplicateCandidateUi> { it.verdict?.same == true }
                        .thenByDescending { it.verdict?.confidence ?: 0f }
                        .thenByDescending { it.tagScore },
                )
                val compared = progress.report.verdicts.size
                _state.update { s ->
                    s.copy(
                        running = false,
                        finished = true,
                        candidates = sorted,
                        steps = s.steps.mapIndexed { i, step ->
                            when {
                                i == 2 && results.isEmpty() -> step.copy(status = StepStatus.DONE, detail = "无需比对")
                                i == 2 -> step.copy(status = StepStatus.DONE, detail = "已比对 $compared 个")
                                else -> step
                            }
                        },
                    )
                }
            }
        }
    }

    private fun step(index: Int, status: StepStatus, detail: String? = null) = _state.update { s ->
        s.copy(steps = s.steps.mapIndexed { i, step -> if (i == index) step.copy(status = status, detail = detail ?: step.detail) else step })
    }

    fun reset() {
        job?.cancel()
        _state.update { DuplicateCheckUiState(aiConfigured = it.aiConfigured) }
    }

    /** 把识别结果交给新建页 */
    fun handoffAnalysis(): String? = _state.value.analysis?.let { handoff.put(it) }
}
