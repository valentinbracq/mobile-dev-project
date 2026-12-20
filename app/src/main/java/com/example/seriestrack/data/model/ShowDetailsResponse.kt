package com.example.seriestrack.data.model

// Contient null si la série n'existe pas (voir ShowDetailsResponseDeserializer)
data class ShowDetailsResponse(
    val tvShow: ShowDetails?,
)
