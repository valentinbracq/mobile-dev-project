package com.example.seriestrack.data.repository

import com.example.seriestrack.data.model.ShowDetails
import com.example.seriestrack.data.model.ShowListResponse
import com.example.seriestrack.data.remote.EpisodateApi
import com.example.seriestrack.data.remote.RetrofitInstance
import kotlin.coroutines.cancellation.CancellationException

class ShowNotFoundException(permalink: String) :
    Exception("Aucune série ne correspond à « $permalink »")

// Accès à l'API EpisoDate, chaque appel renvoie un Result
class ShowRepository(
    private val api: EpisodateApi = RetrofitInstance.api,
) {

    suspend fun getPopular(page: Int): Result<ShowListResponse> =
        safeCall { api.getPopular(page).withoutInvalidShows() }

    suspend fun search(query: String, page: Int): Result<ShowListResponse> =
        safeCall { api.search(query, page).withoutInvalidShows() }

    suspend fun getDetails(permalink: String): Result<ShowDetails> =
        safeCall { api.getDetails(permalink).tvShow ?: throw ShowNotFoundException(permalink) }

    // Sans permalink, impossible d'ouvrir la fiche
    private fun ShowListResponse.withoutInvalidShows(): ShowListResponse =
        copy(tvShows = tvShows.orEmpty().filter { !it.permalink.isNullOrBlank() })

    // CancellationException est relancée pour ne pas bloquer l'annulation des coroutines
    private suspend fun <T> safeCall(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
}
