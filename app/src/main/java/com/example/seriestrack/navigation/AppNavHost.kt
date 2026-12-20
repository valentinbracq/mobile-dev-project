package com.example.seriestrack.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import android.os.Bundle
import androidx.lifecycle.DEFAULT_ARGS_KEY
import androidx.lifecycle.HasDefaultViewModelProviderFactory
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.MutableCreationExtras
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.seriestrack.R
import com.example.seriestrack.ui.detail.ShowDetailScreen
import com.example.seriestrack.ui.detail.ShowDetailViewModel
import com.example.seriestrack.ui.list.ShowListScreen

// Largeur minimale pour afficher la liste et la fiche côte à côte
private val TWO_PANE_MIN_WIDTH = 720.dp

private const val TRANSITION_MS = 300

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = ShowList,
        modifier = modifier,
        enterTransition = {
            slideIntoContainer(SlideDirection.Start, tween(TRANSITION_MS)) + fadeIn(tween(TRANSITION_MS))
        },
        exitTransition = { fadeOut(tween(TRANSITION_MS)) },
        popEnterTransition = { fadeIn(tween(TRANSITION_MS)) },
        popExitTransition = {
            slideOutOfContainer(SlideDirection.End, tween(TRANSITION_MS)) + fadeOut(tween(TRANSITION_MS))
        },
    ) {
        composable<ShowList> {
            BoxWithConstraints {
                if (maxWidth >= TWO_PANE_MIN_WIDTH) {
                    ListDetailLayout()
                } else {
                    ShowListScreen(
                        onShowClick = { permalink ->
                            // Évite d'ouvrir deux fois la fiche sur un double clic
                            navController.navigate(ShowDetail(permalink)) { launchSingleTop = true }
                        },
                    )
                }
            }
        }
        composable<ShowDetail> {
            ShowDetailScreen(onBack = { navController.navigateUp() })
        }
    }
}

// Grand écran : liste à gauche, fiche à droite
@Composable
private fun ListDetailLayout(modifier: Modifier = Modifier) {
    var selected by rememberSaveable { mutableStateOf<String?>(null) }

    // Le bouton retour ferme d'abord la fiche
    BackHandler(enabled = selected != null) { selected = null }

    Row(modifier = modifier.fillMaxSize()) {
        ShowListScreen(
            onShowClick = { selected = it },
            selectedPermalink = selected,
            modifier = Modifier.weight(0.45f),
        )
        VerticalDivider()
        Crossfade(
            targetState = selected,
            modifier = Modifier
                .weight(0.55f)
                .fillMaxHeight(),
            label = "detailPane",
        ) { permalink ->
            if (permalink == null) {
                EmptyDetailPane()
            } else {
                ShowDetailScreen(
                    onBack = null,
                    viewModel = viewModel(
                        key = "detail-$permalink",
                        factory = ShowDetailViewModel.Factory,
                        extras = detailExtras(permalink),
                    ),
                )
            }
        }
    }
}

// Passe le permalink comme argument de route, lu ensuite par toRoute<ShowDetail>()
@Composable
private fun detailExtras(permalink: String): CreationExtras {
    val owner = checkNotNull(LocalViewModelStoreOwner.current)
    val defaults = (owner as? HasDefaultViewModelProviderFactory)?.defaultViewModelCreationExtras
        ?: CreationExtras.Empty
    return MutableCreationExtras(defaults).apply {
        set(DEFAULT_ARGS_KEY, Bundle().apply { putString("permalink", permalink) })
    }
}

@Composable
private fun EmptyDetailPane(modifier: Modifier = Modifier) {
    Surface(modifier = modifier.fillMaxSize()) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(32.dp)) {
            Text(
                text = stringResource(R.string.select_show_hint),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
