package io.github.nix18.wardrobe.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.nix18.wardrobe.core.ai.AiException
import io.github.nix18.wardrobe.core.domain.SearchQuery
import io.github.nix18.wardrobe.core.domain.TagVocabulary
import io.github.nix18.wardrobe.core.model.GarmentTags
import io.github.nix18.wardrobe.core.model.TagDimension
import io.github.nix18.wardrobe.core.model.TaxonomyKind
import io.github.nix18.wardrobe.data.ai.AiService
import io.github.nix18.wardrobe.data.repo.AiProviderRepository
import io.github.nix18.wardrobe.data.repo.GarmentRepository
import io.github.nix18.wardrobe.data.repo.TaxonomyRepository
import io.github.nix18.wardrobe.data.repo.TaxonomySnapshot
import io.github.nix18.wardrobe.data.search.SearchResult
import io.github.nix18.wardrobe.data.search.SearchService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchUiState(
    val text: String = "",
    val tags: GarmentTags = GarmentTags(),
    val categoryIds: Set<String> = emptySet(),
    val styleIds: Set<String> = emptySet(),
    val locationIds: Set<String> = emptySet(),
    val favoritesOnly: Boolean = false,
    val aiConfigured: Boolean = false,
    val interpreting: Boolean = false,
    val searching: Boolean = false,
    val searched: Boolean = false,
    val results: List<SearchResult> = emptyList(),
    val vocabulary: Map<TagDimension, List<TagVocabulary.Term>> = emptyMap(),
    val taxonomy: TaxonomySnapshot = TaxonomySnapshot(emptyList()),
    val message: String? = null,
) {
    val hasCriteria: Boolean
        get() = text.isNotBlank() || !tags.isEmpty() || categoryIds.isNotEmpty() || styleIds.isNotEmpty() ||
            locationIds.isNotEmpty() || favoritesOnly
}

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val search: SearchService,
    private val ai: AiService,
    garments: GarmentRepository,
    taxonomy: TaxonomyRepository,
    providers: AiProviderRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(SearchUiState())
    val state: StateFlow<SearchUiState> = _state.asStateFlow()
    private var searchJob: Job? = null
    private var interpretationJob: Job? = null

    init {
        viewModelScope.launch { taxonomy.snapshot.collect { s -> _state.update { it.copy(taxonomy = s) } } }
        viewModelScope.launch { garments.allTags.collect { all -> _state.update { it.copy(vocabulary = TagVocabulary.build(all)) } } }
        viewModelScope.launch { providers.providers.collect { list -> _state.update { it.copy(aiConfigured = list.any { p -> !p.apiFormat.generatesImages }) } } }
    }

    fun setText(value: String) {
        interpretationJob?.cancel()
        _state.update { it.copy(text = value, interpreting = false) }
        runSearch(debounceMs = 350)
    }

    fun toggleTag(dimension: TagDimension, value: String) {
        interpretationJob?.cancel()
        _state.update { s ->
            val current = s.tags[dimension]
            s.copy(interpreting = false, tags = s.tags.with(dimension, if (value in current) current - value else current + value))
        }
        runSearch()
    }

    fun toggleCategory(id: String) = updateAndSearch { it.copy(categoryIds = it.categoryIds.toggle(id)) }

    fun toggleStyle(id: String) = updateAndSearch { it.copy(styleIds = it.styleIds.toggle(id)) }

    fun toggleLocation(id: String) = updateAndSearch { it.copy(locationIds = it.locationIds.toggle(id)) }

    fun toggleFavorites() = updateAndSearch { it.copy(favoritesOnly = !it.favoritesOnly) }

    fun clear() {
        searchJob?.cancel()
        interpretationJob?.cancel()
        _state.update {
            it.copy(
                text = "", tags = GarmentTags(), categoryIds = emptySet(), styleIds = emptySet(), locationIds = emptySet(),
                favoritesOnly = false, results = emptyList(), searched = false, searching = false, interpreting = false,
            )
        }
    }

    fun consumeMessage() = _state.update { it.copy(message = null) }

    /** 用 AI 把自然语言拆解为标签与筛选条件 */
    fun interpretWithAi() {
        val text = _state.value.text.trim()
        if (text.isEmpty()) return
        interpretationJob?.cancel()
        interpretationJob = viewModelScope.launch {
            _state.update { it.copy(interpreting = true) }
            try {
                val q = ai.parseQuery(text)
                ensureActive()
                if (_state.value.text.trim() != text) return@launch
                _state.update { s ->
                    val category = s.taxonomy.findByName(TaxonomyKind.CATEGORY, q.category)?.id
                    val styles = q.styles.mapNotNull { s.taxonomy.findByName(TaxonomyKind.STYLE, it)?.id }
                    s.copy(
                        interpreting = false,
                        text = q.keywords.joinToString(" "),
                        tags = s.tags.mergedWith(q.tags),
                        categoryIds = s.categoryIds + listOfNotNull(category),
                        styleIds = s.styleIds + styles,
                        message = "已理解为：" + describe(q.tags, category?.let { s.taxonomy.name(it) }, styles.mapNotNull { s.taxonomy.name(it) }),
                    )
                }
                runSearch()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = (e as? AiException)?.userMessage ?: e.message ?: "解析失败"
                _state.update { it.copy(interpreting = false, message = msg) }
            }
        }
    }

    private fun describe(tags: GarmentTags, category: String?, styles: List<String>): String {
        val parts = buildList {
            category?.let { add(it) }
            addAll(styles)
            addAll(tags.allValues())
        }
        return if (parts.isEmpty()) "（无明确条件）" else parts.joinToString("、")
    }

    private fun updateAndSearch(transform: (SearchUiState) -> SearchUiState) {
        interpretationJob?.cancel()
        _state.update { transform(it).copy(interpreting = false) }
        runSearch()
    }

    private fun runSearch(debounceMs: Long = 0) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            if (debounceMs > 0) delay(debounceMs)
            val s = _state.value
            if (!s.hasCriteria) {
                _state.update { it.copy(results = emptyList(), searched = false, searching = false) }
                return@launch
            }
            _state.update { it.copy(searching = true) }
            val query = SearchQuery(
                text = s.text,
                tags = s.tags,
                categoryIds = s.categoryIds,
                styleIds = s.styleIds,
                locationIds = s.locationIds,
                favoritesOnly = s.favoritesOnly,
            )
            val results = try { search.search(query) } catch (e: CancellationException) { throw e
            } catch (e: Exception) {
                _state.update { it.copy(searching = false, message = e.message ?: "搜索失败，请重试") }
                return@launch
            }
            ensureActive()
            _state.update { it.copy(results = results, searched = true, searching = false) }
        }
    }

    private fun Set<String>.toggle(id: String) = if (id in this) this - id else this + id
}
