package com.example.seriestrack.ui.detail

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.seriestrack.R
import com.example.seriestrack.data.model.Countdown
import com.example.seriestrack.data.model.Episode
import com.example.seriestrack.data.model.ShowDetails
import com.example.seriestrack.ui.components.ErrorView
import com.example.seriestrack.ui.components.LoadingView
import com.example.seriestrack.ui.components.PreviewData
import com.example.seriestrack.ui.components.statusColor
import com.example.seriestrack.ui.components.statusLabel
import com.example.seriestrack.ui.theme.SeriesTrackTheme
import com.example.seriestrack.ui.util.formatAirDate
import com.example.seriestrack.ui.util.formatAirDay
import com.example.seriestrack.ui.util.formatDate
import com.example.seriestrack.ui.util.formatRating
import com.example.seriestrack.ui.util.imageUrl

// Sur grand écran, onBack vaut null et il n'y a pas de bouton retour
@Composable
fun ShowDetailScreen(
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    viewModel: ShowDetailViewModel = viewModel(factory = ShowDetailViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ShowDetailContent(
        uiState = uiState,
        onBack = onBack,
        onRetry = viewModel::retry,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowDetailContent(
    uiState: ShowDetailUiState,
    onBack: (() -> Unit)?,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = (uiState as? ShowDetailUiState.Success)?.show?.name.orEmpty(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                            )
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        AnimatedContent(
            targetState = uiState,
            contentKey = { it::class },
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            modifier = Modifier.padding(innerPadding),
            label = "showDetailState",
        ) { state ->
            when (state) {
                ShowDetailUiState.Loading -> LoadingView()
                is ShowDetailUiState.Error -> ErrorView(kind = state.kind, onRetry = onRetry)
                is ShowDetailUiState.Success -> ShowDetailBody(
                    show = state.show,
                    episodesBySeason = state.episodesBySeason,
                )
            }
        }
    }
}

@Composable
private fun ShowDetailBody(
    show: ShowDetails,
    episodesBySeason: Map<Int, List<Episode>>,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 32.dp),
    ) {
        item(key = "header") { Header(show) }

        val genres = show.genres.orEmpty()
        if (genres.isNotEmpty()) {
            item(key = "genres") { Genres(genres) }
        }

        if (!show.description.isNullOrBlank()) {
            item(key = "description") { Description(show.description) }
        }

        show.countdown?.let { countdown ->
            item(key = "countdown") { NextEpisodeCard(countdown) }
        }

        val pictures = show.pictures.orEmpty()
        if (pictures.isNotEmpty()) {
            item(key = "gallery") { Gallery(pictures) }
        }

        episodes(episodesBySeason)
    }
}

@Composable
private fun Header(show: ShowDetails, modifier: Modifier = Modifier) {
    val placeholder = ColorPainter(MaterialTheme.colorScheme.surfaceContainerHighest)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(imageUrl(show.imagePath ?: show.imageThumbnailPath))
                .crossfade(true)
                .build(),
            contentDescription = stringResource(R.string.cd_show_poster, show.name.orEmpty()),
            placeholder = placeholder,
            error = placeholder,
            fallback = placeholder,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .width(132.dp)
                .aspectRatio(2f / 3f)
                .clip(MaterialTheme.shapes.medium),
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = show.name ?: stringResource(R.string.unknown_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            val parts = listOfNotNull(show.network, show.country).filter { it.isNotBlank() }
            val status = statusLabel(show.status)
            val accent = statusColor(show.status)
            if (parts.isNotEmpty() || status != null) {
                Text(
                    text = buildAnnotatedString {
                        append(parts.joinToString(" · "))
                        if (status != null) {
                            if (parts.isNotEmpty()) append(" · ")
                            withStyle(SpanStyle(color = accent, fontWeight = FontWeight.Medium)) {
                                append(status)
                            }
                        }
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            val start = formatDate(show.startDate) ?: stringResource(R.string.unknown_value)
            // Pas de date de fin : série en cours ou date inconnue
            val end = formatDate(show.endDate) ?: stringResource(
                if (show.status.equals("Running", ignoreCase = true)) {
                    R.string.date_ongoing
                } else {
                    R.string.date_unknown
                },
            )
            InfoLine(Icons.Outlined.CalendarMonth, stringResource(R.string.detail_dates, start, end))

            show.runtime?.takeIf { it > 0 }?.let { minutes ->
                InfoLine(Icons.Outlined.Schedule, stringResource(R.string.detail_runtime, minutes))
            }

            val rating = formatRating(show.rating)
            val ratingText = if (rating != null) {
                val votes = show.ratingCount ?: 0
                stringResource(R.string.detail_rating, rating) + " · " +
                    pluralStringResource(R.plurals.detail_votes, votes, votes)
            } else {
                stringResource(R.string.detail_no_rating)
            }
            InfoLine(Icons.Outlined.Star, ratingText)
        }
    }
}

@Composable
private fun InfoLine(icon: ImageVector, text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Text(text = text, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 8.dp),
    )
}

@Composable
private fun Genres(genres: List<String>, modifier: Modifier = Modifier) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        itemsIndexed(genres, key = { index, genre -> "$index-$genre" }) { _, genre ->
            SuggestionChip(onClick = {}, label = { Text(genre) })
        }
    }
}

@Composable
private fun Description(html: String, modifier: Modifier = Modifier) {
    // Supprime les balises HTML de la description
    val text = remember(html) { AnnotatedString.fromHtml(html.trim()) }
    var expanded by rememberSaveable { mutableStateOf(false) }
    var overflows by remember { mutableStateOf(false) }
    Column(modifier = modifier) {
        SectionTitle(stringResource(R.string.detail_synopsis))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = if (expanded) Int.MAX_VALUE else 5,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { layout -> if (!expanded) overflows = layout.hasVisualOverflow },
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .animateContentSize(),
        )
        // Bouton affiché seulement si le texte est coupé
        if (overflows || expanded) {
            TextButton(
                onClick = { expanded = !expanded },
                modifier = Modifier.padding(horizontal = 4.dp),
            ) {
                Text(stringResource(if (expanded) R.string.read_less else R.string.read_more))
            }
        }
    }
}

@Composable
private fun NextEpisodeCard(countdown: Countdown, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(R.string.detail_next_episode),
                style = MaterialTheme.typography.labelLarge,
            )
            Text(
                text = stringResource(
                    R.string.episode_code,
                    countdown.season ?: 0,
                    countdown.episode ?: 0,
                ) + (countdown.name?.let { " · $it" } ?: ""),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            formatAirDate(countdown.airDate)?.let { date ->
                Text(
                    text = stringResource(R.string.detail_air_date, date),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun Gallery(pictures: List<String>, modifier: Modifier = Modifier) {
    val placeholder = ColorPainter(MaterialTheme.colorScheme.surfaceContainerHighest)
    Column(modifier = modifier) {
        SectionTitle(stringResource(R.string.detail_gallery))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            itemsIndexed(pictures, key = { index, url -> "$index-$url" }) { _, url ->
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(imageUrl(url))
                        .crossfade(true)
                        .build(),
                    contentDescription = stringResource(R.string.cd_gallery_picture),
                    placeholder = placeholder,
                    error = placeholder,
                    fallback = placeholder,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .height(120.dp)
                        .aspectRatio(275f / 180f)
                        .clip(RoundedCornerShape(12.dp)),
                )
            }
        }
    }
}

// Épisodes avec un stickyHeader par saison
private fun LazyListScope.episodes(episodesBySeason: Map<Int, List<Episode>>) {
    item(key = "episodes-title") {
        SectionTitle(stringResource(R.string.detail_episodes))
    }
    if (episodesBySeason.isEmpty()) {
        item(key = "no-episodes") {
            Text(
                text = stringResource(R.string.detail_no_episodes),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
        return
    }
    episodesBySeason.forEach { (season, episodes) ->
        stickyHeader(key = "season-$season") {
            SeasonHeader(season = season, count = episodes.size)
        }
        itemsIndexed(
            items = episodes,
            key = { index, episode -> "s$season-e${episode.episode}-$index" },
        ) { index, episode ->
            EpisodeRow(episode)
            if (index < episodes.lastIndex) {
                HorizontalDivider(modifier = Modifier.padding(start = 64.dp, end = 16.dp))
            }
        }
    }
}

@Composable
private fun SeasonHeader(season: Int, count: Int, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (season > 0) {
                    stringResource(R.string.season_title, season)
                } else {
                    stringResource(R.string.season_special)
                },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = pluralStringResource(R.plurals.episode_count, count, count),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun EpisodeRow(episode: Episode, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = (episode.episode ?: 0).toString(),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.width(32.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = episode.name?.takeIf { it.isNotBlank() }
                    ?: stringResource(R.string.episode_untitled),
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            formatAirDay(episode.airDate)?.let { date ->
                Text(
                    text = date,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Preview(name = "Fiche détaillée", showBackground = true, widthDp = 380, heightDp = 1400)
@Composable
private fun ShowDetailPreview() {
    SeriesTrackTheme {
        ShowDetailContent(
            uiState = ShowDetailUiState.Success(PreviewData.details, PreviewData.episodesBySeason),
            onBack = {},
            onRetry = {},
        )
    }
}
