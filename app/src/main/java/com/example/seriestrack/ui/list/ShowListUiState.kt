package com.example.seriestrack.ui.list

import com.example.seriestrack.data.model.TvShow
import com.example.seriestrack.ui.components.ErrorKind

sealed interface ShowListUiState {

    data object Loading : ShowListUiState

    // Liste cumulée des pages chargées, query vide pour les séries populaires
    data class Success(
        val shows: List<TvShow>,
        val query: String,
        val isLoadingMore: Boolean = false,
        val loadMoreError: ErrorKind? = null,
        val endReached: Boolean = false,
        val isRefreshing: Boolean = false,
    ) : ShowListUiState {
        val isSearch: Boolean get() = query.isNotEmpty()
    }

    data class Error(val kind: ErrorKind) : ShowListUiState
}
