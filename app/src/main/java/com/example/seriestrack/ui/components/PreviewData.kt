package com.example.seriestrack.ui.components

import com.example.seriestrack.data.model.Countdown
import com.example.seriestrack.data.model.Episode
import com.example.seriestrack.data.model.ShowDetails
import com.example.seriestrack.data.model.TvShow

// Données fictives pour les previews
internal object PreviewData {

    val show = TvShow(
        id = 35624,
        name = "The Flash",
        permalink = "the-flash",
        startDate = "2014-10-07",
        endDate = null,
        country = "US",
        network = "The CW",
        status = "Running",
        imageThumbnailPath = null,
    )

    val shows = listOf(
        show,
        show.copy(id = 23455, name = "Game of Thrones", permalink = "game-of-thrones", network = "HBO", status = "Ended"),
        show.copy(id = 43467, name = "Stranger Things", permalink = "stranger-things", network = "Netflix"),
        show.copy(id = 29560, name = "Arrow", permalink = "arrow", status = "Ended"),
    )

    private val episodes = listOf(
        Episode(1, 1, "Pilot", "2014-10-08 00:00:00"),
        Episode(1, 2, "Fastest Man Alive", "2014-10-15 00:00:00"),
        Episode(1, 3, "Things You Can't Outrun", "2014-10-22 00:00:00"),
        Episode(2, 1, "The Man Who Saved Central City", "2015-10-07 00:00:00"),
        Episode(2, 2, "Flash of Two Worlds", "2015-10-14 00:00:00"),
    )

    val details = ShowDetails(
        id = 35624,
        name = "The Flash",
        permalink = "the-flash",
        url = null,
        description = "<b>The Flash</b> suit Barry Allen, un expert de la police scientifique " +
            "qui obtient une vitesse surhumaine après l'explosion d'un accélérateur de particules.",
        descriptionSource = null,
        startDate = "2014-10-07",
        endDate = null,
        country = "US",
        status = "Running",
        runtime = 60,
        network = "The CW",
        youtubeLink = null,
        imagePath = null,
        imageThumbnailPath = null,
        rating = "9.3241",
        ratingCount = 1200,
        countdown = Countdown(3, 1, "Flashpoint", "2027-01-09 20:00:00"),
        genres = listOf("Drama", "Action", "Science-Fiction"),
        pictures = listOf("a", "b", "c"),
        episodes = episodes,
    )

    val episodesBySeason: Map<Int, List<Episode>> = episodes.groupBy { it.season ?: 0 }
}
