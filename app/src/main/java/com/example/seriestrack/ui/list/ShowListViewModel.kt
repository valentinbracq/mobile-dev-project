package com.example.seriestrack.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.seriestrack.data.model.ShowListResponse
import com.example.seriestrack.data.repository.ShowRepository
import com.example.seriestrack.ui.components.toErrorKind
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Gère la recherche et la pagination de la liste
// Un seul chargement à la fois, une nouvelle recherche repart de la page 1
class ShowListViewModel(
    private val repository: ShowRepository,
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _uiState = MutableStateFlow<ShowListUiState>(ShowListUiState.Loading)
    val uiState: StateFlow<ShowListUiState> = _uiState.asStateFlow()

    // Recherche affichée, vide pour les séries populaires
    private var activeQuery = ""
    private var currentPage = 0
    private var totalPages = 0

    private var loadJob: Job? = null
    private var debounceJob: Job? = null

    init {
        loadFirstPage()
    }

    // Recherche lancée après une pause dans la saisie (debounce)
    fun onQueryChange(text: String) {
        _query.value = text
        debounceJob?.cancel()
        debounceJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            submitQuery(text)
        }
    }

    fun onSearch() {
        debounceJob?.cancel()
        submitQuery(_query.value)
    }

    fun onClearQuery() {
        debounceJob?.cancel()
        _query.value = ""
        submitQuery("")
    }

    fun retry() = loadFirstPage()

    // Recharge la page 1 en gardant la liste affichée
    fun refresh() = loadFirstPage(keepContent = true)

    fun loadNextPage() {
        val state = _uiState.value as? ShowListUiState.Success ?: return
        if (loadJob?.isActive == true || state.endReached) return

        _uiState.value = state.copy(isLoadingMore = true, loadMoreError = null)
        val nextPage = currentPage + 1
        loadJob = viewModelScope.launch {
            fetch(activeQuery, nextPage)
                .onSuccess { response ->
                    currentPage = nextPage
                    totalPages = response.pages ?: currentPage
                    _uiState.update { current ->
                        val previous = (current as? ShowListUiState.Success)?.shows.orEmpty()
                        state.copy(
                            // Une série peut apparaître sur deux pages, les clés doivent être uniques
                            shows = (previous + response.tvShows.orEmpty()).distinctBy { it.id },
                            isLoadingMore = false,
                            endReached = currentPage >= totalPages,
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { current ->
                        (current as? ShowListUiState.Success)
                            ?.copy(isLoadingMore = false, loadMoreError = error.toErrorKind())
                            ?: current
                    }
                }
        }
    }

    private fun submitQuery(text: String) {
        val newQuery = text.trim()
        if (newQuery == activeQuery && _uiState.value !is ShowListUiState.Error) return
        activeQuery = newQuery
        loadFirstPage()
    }

    private fun loadFirstPage(keepContent: Boolean = false) {
        loadJob?.cancel()
        val previous = _uiState.value as? ShowListUiState.Success
        _uiState.value = if (keepContent && previous != null) {
            previous.copy(isRefreshing = true, loadMoreError = null)
        } else {
            ShowListUiState.Loading
        }

        val query = activeQuery
        loadJob = viewModelScope.launch {
            fetch(query, page = 1)
                .onSuccess { response ->
                    currentPage = 1
                    totalPages = response.pages ?: 1
                    _uiState.value = ShowListUiState.Success(
                        shows = response.tvShows.orEmpty().distinctBy { it.id },
                        query = query,
                        endReached = currentPage >= totalPages,
                    )
                }
                .onFailure { error ->
                    _uiState.value = ShowListUiState.Error(error.toErrorKind())
                }
        }
    }

    private suspend fun fetch(query: String, page: Int): Result<ShowListResponse> =
        if (query.isEmpty()) {
            repository.getPopular(page)
        } else {
            repository.search(query, page)
        }

    companion object {
        const val SEARCH_DEBOUNCE_MS = 600L

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { ShowListViewModel(ShowRepository()) }
        }
    }
}
