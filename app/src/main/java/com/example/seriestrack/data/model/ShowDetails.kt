package com.example.seriestrack.data.model

import com.google.gson.annotations.SerializedName

// Fiche complète renvoyée par show-details (dates en GMT)
data class ShowDetails(
    val id: Int,
    val name: String?,
    val permalink: String?,
    val url: String?,
    // Peut contenir des balises HTML
    val description: String?,
    @SerializedName("description_source") val descriptionSource: String?,
    @SerializedName("start_date") val startDate: String?,
    @SerializedName("end_date") val endDate: String?,
    val country: String?,
    val status: String?,
    // En minutes
    val runtime: Int?,
    val network: String?,
    @SerializedName("youtube_link") val youtubeLink: String?,
    @SerializedName("image_path") val imagePath: String?,
    @SerializedName("image_thumbnail_path") val imageThumbnailPath: String?,
    // L'API renvoie soit du texte ("9.1052"), soit un nombre (0)
    val rating: String?,
    @SerializedName("rating_count") val ratingCount: Int?,
    // Prochain épisode, null s'il n'y en a pas
    val countdown: Countdown?,
    val genres: List<String>?,
    val pictures: List<String>?,
    val episodes: List<Episode>?,
)

// Date de diffusion au format yyyy-MM-dd HH:mm:ss (GMT)
data class Episode(
    val season: Int?,
    val episode: Int?,
    val name: String?,
    @SerializedName("air_date") val airDate: String?,
)

data class Countdown(
    val season: Int?,
    val episode: Int?,
    val name: String?,
    @SerializedName("air_date") val airDate: String?,
)
