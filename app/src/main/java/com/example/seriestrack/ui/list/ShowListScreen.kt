package com.example.seriestrack.ui.list

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.seriestrack.R
import com.example.seriestrack.ui.components.EmptyView
import com.example.seriestrack.ui.components.ErrorKind
import com.example.seriestrack.ui.components.ErrorView
import com.example.seriestrack.ui.components.LoadingView
import com.example.seriestrack.ui.components.PreviewData
import com.example.seriestrack.ui.theme.SeriesTrackTheme

// Nombre de cartes avant la fin de la grille pour charger la page suivante
private const val LOAD_MORE_THRESHOLD = 6

@Composable
fun ShowListScreen(
    onShowClick: (permalink: String) -> Unit,
    modifier: Modifier = Modifier,
    selectedPermalink: String? = null,
    viewModel: ShowListViewModel = viewModel(factory = ShowListViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()

    ShowListContent(
        uiState = uiState,
        query = query,
        onQueryChange = viewModel::onQueryChange,
        onSearch = viewModel::onSearch,
        onClearQuery = viewModel::onClearQuery,
        onRetry = viewModel::retry,
        onRefresh = viewModel::refresh,
        onLoadMore = viewModel::loadNextPage,
        onShowClick = onShowClick,
        selectedPermalink = selectedPermalink,
        modifier = modifier,
    )
}

// Sans ViewModel, pour les previews
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowListContent(
    uiState: ShowListUiState,
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClearQuery: () -> Unit,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onShowClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    selectedPermalink: String? = null,
) {
    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text(stringResource(R.string.app_name)) }) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                // Le contenu reste visible au-dessus du clavier
                .consumeWindowInsets(innerPadding)
                .imePadding()
                .fillMaxSize(),
        ) {
            SearchField(
                query = query,
                onQueryChange = onQueryChange,
                onSearch = onSearch,
                onClear = onClearQuery,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )

            PullToRefreshBox(
                isRefreshing = (uiState as? ShowListUiState.Success)?.isRefreshing == true,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize(),
            ) {
                AnimatedContent(
                    targetState = uiState,
                    contentKey = { it::class },
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "showListState",
                ) { state ->
                    when (state) {
                        ShowListUiState.Loading -> LoadingView()
                        is ShowListUiState.Error -> ErrorView(kind = state.kind, onRetry = onRetry)
                        is ShowListUiState.Success -> {
                            // Pendant l'animation, state peut être une valeur précédente
                            val current = uiState as? ShowListUiState.Success ?: state
                            if (current.shows.isEmpty()) {
                                EmptyResults(isSearch = current.isSearch, query = current.query)
                            } else {
                                // Une grille par recherche pour repartir en haut de liste
                                key(current.query) {
                                    ShowGrid(
                                        state = current,
                                        onShowClick = onShowClick,
                                        onLoadMore = onLoadMore,
                                        selectedPermalink = selectedPermalink,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        placeholder = { Text(stringResource(R.string.search_placeholder)) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            AnimatedVisibility(
                visible = query.isNotEmpty(),
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut(),
            ) {
                IconButton(onClick = onClear) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_clear_search))
                }
            }
        },
        singleLine = true,
        shape = MaterialTheme.shapes.extraLarge,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(
            onSearch = {
                onSearch()
                keyboardController?.hide()
                focusManager.clearFocus()
            },
        ),
    )
}

@Composable
private fun ShowGrid(
    state: ShowListUiState.Success,
    onShowClick: (String) -> Unit,
    onLoadMore: () -> Unit,
    selectedPermalink: String?,
    modifier: Modifier = Modifier,
    gridState: LazyGridState = rememberLazyGridState(),
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 108.dp),
        state = gridState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(items = state.shows, key = { it.id }) { show ->
            ShowCard(
                show = show,
                onClick = { show.permalink?.let(onShowClick) },
                selected = show.permalink == selectedPermalink,
                modifier = Modifier.animateItem(),
            )
        }
        item(key = "footer", span = { GridItemSpan(maxLineSpan) }) {
            GridFooter(state = state, onRetry = onLoadMore)
        }
    }

    val nearEnd by remember(gridState) {
        derivedStateOf {
            val layout = gridState.layoutInfo
            val lastVisible = layout.visibleItemsInfo.lastOrNull()?.index ?: -1
            layout.totalItemsCount > 0 && lastVisible >= layout.totalItemsCount - 1 - LOAD_MORE_THRESHOLD
        }
    }
    // Charge la page suivante quand on approche de la fin de la grille
    LaunchedEffect(nearEnd, state.shows.size, state.isLoadingMore) {
        if (nearEnd && !state.isLoadingMore && !state.endReached && state.loadMoreError == null) {
            onLoadMore()
        }
    }

    // Ferme le clavier quand on fait défiler la grille
    val focusManager = LocalFocusManager.current
    LaunchedEffect(gridState.isScrollInProgress) {
        if (gridState.isScrollInProgress) focusManager.clearFocus()
    }
}

@Composable
private fun GridFooter(
    state: ShowListUiState.Success,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        when {
            state.isLoadingMore -> Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 3.dp)
                Text(stringResource(R.string.loading_more), style = MaterialTheme.typography.bodyMedium)
            }

            state.loadMoreError != null -> Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(state.loadMoreError.messageRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
                OutlinedButton(onClick = onRetry) { Text(stringResource(R.string.retry)) }
            }

            state.endReached -> Text(
                text = stringResource(R.string.end_of_list),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun EmptyResults(isSearch: Boolean, query: String, modifier: Modifier = Modifier) {
    if (isSearch) {
        EmptyView(
            title = stringResource(R.string.no_results_title),
            message = stringResource(R.string.no_results_message, query),
            modifier = modifier,
        )
    } else {
        EmptyView(
            title = stringResource(R.string.no_shows_title),
            message = stringResource(R.string.no_shows_message),
            modifier = modifier,
        )
    }
}

@Preview(name = "Liste - résultats", showBackground = true, widthDp = 380, heightDp = 760)
@Composable
private fun ShowListSuccessPreview() {
    SeriesTrackTheme {
        ShowListContent(
            uiState = ShowListUiState.Success(shows = PreviewData.shows, query = "", isLoadingMore = true),
            query = "",
            onQueryChange = {}, onSearch = {}, onClearQuery = {}, onRetry = {},
            onRefresh = {}, onLoadMore = {}, onShowClick = {},
        )
    }
}

@Preview(name = "Liste - erreur", showBackground = true, widthDp = 380, heightDp = 760)
@Composable
private fun ShowListErrorPreview() {
    SeriesTrackTheme {
        ShowListContent(
            uiState = ShowListUiState.Error(ErrorKind.Network),
            query = "arrow",
            onQueryChange = {}, onSearch = {}, onClearQuery = {}, onRetry = {},
            onRefresh = {}, onLoadMore = {}, onShowClick = {},
        )
    }
}
