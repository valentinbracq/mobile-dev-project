package com.example.seriestrack.ui.detail

import com.example.seriestrack.data.model.Episode
import com.example.seriestrack.data.model.ShowDetails
import com.example.seriestrack.ui.components.ErrorKind

sealed interface ShowDetailUiState {

    data object Loading : ShowDetailUiState

    // Épisodes déjà triés et regroupés par saison
    data class Success(
        val show: ShowDetails,
        val episodesBySeason: Map<Int, List<Episode>>,
    ) : ShowDetailUiState

    data class Error(val kind: ErrorKind) : ShowDetailUiState
}
