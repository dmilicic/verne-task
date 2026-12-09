package com.dmilicic.weather.ui.cities

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.AppBarWithSearch
import androidx.compose.material3.ExpandedDockedSearchBarWithGap
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarState
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dmilicic.weather.R
import com.dmilicic.weather.domain.model.City
import com.dmilicic.weather.ui.cities.components.SavedCityItem
import com.dmilicic.weather.ui.common.PlaceholderBlock
import com.dmilicic.weather.ui.common.shimmer
import com.dmilicic.weather.ui.common.subtitle
import com.dmilicic.weather.ui.preview.PreviewData
import com.dmilicic.weather.ui.preview.PreviewTheme
import kotlinx.coroutines.launch

@Composable
fun CitiesScreen(
    onCityClick: (cityId: Long) -> Unit,
    viewModel: CitiesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchState by viewModel.searchState.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        viewModel.onScreenShown()
        viewModel.refresh()
    }

    CitiesContent(
        uiState = uiState,
        searchState = searchState,
        onQueryChange = viewModel::onQueryChange,
        onSearchResultClick = { city ->
            // The forecast is cached against the saved city, so it has to be stored before we navigate
            viewModel.onSearchResultClick(city, onSaved = { onCityClick(city.id) })
        },
        onCityClick = { city ->
            viewModel.onSavedCityClick(city)
            onCityClick(city.id)
        },
        onDeleteCity = viewModel::onDeleteCity,
        onMessageShown = viewModel::onMessageShown,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CitiesContent(
    uiState: CitiesUiState,
    searchState: SearchState,
    onQueryChange: (String) -> Unit,
    onSearchResultClick: (City) -> Unit,
    onCityClick: (City) -> Unit,
    onDeleteCity: (Long) -> Unit,
    onMessageShown: () -> Unit,
) {
    val searchBarState = rememberSearchBarState()
    val textFieldState = rememberTextFieldState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val currentOnQueryChange by rememberUpdatedState(onQueryChange)
    val layoutDirection = LocalLayoutDirection.current

    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text.toString() }.collect { currentOnQueryChange(it) }
    }

    // The query only filters search results, keeping it around in the collapsed bar would be misleading
    LaunchedEffect(searchBarState.currentValue) {
        if (searchBarState.currentValue == SearchBarValue.Collapsed) textFieldState.clearText()
    }

    uiState.message?.let { messageRes ->
        val message = stringResource(messageRes)
        LaunchedEffect(messageRes) {
            snackbarHostState.showSnackbar(message)
            onMessageShown()
        }
    }

    val inputField = @Composable {
        CitySearchField(
            textFieldState = textFieldState,
            searchBarState = searchBarState,
            onCollapse = { scope.launch { searchBarState.animateToCollapsed() } },
        )
    }

    Scaffold(
        topBar = {
            AppBarWithSearch(state = searchBarState, inputField = inputField)
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        when {
            uiState.isLoading -> Unit
            uiState.cities.isEmpty() -> EmptyCities(Modifier.padding(innerPadding))
            else -> LazyColumn(
                contentPadding = PaddingValues(
                    start = innerPadding.calculateStartPadding(layoutDirection) + 16.dp,
                    end = innerPadding.calculateEndPadding(layoutDirection) + 16.dp,
                    top = innerPadding.calculateTopPadding() + 8.dp,
                    bottom = innerPadding.calculateBottomPadding() + 16.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(uiState.cities.entries.toList(), key = { it.key.id }) { (city, weather) ->
                    SavedCityItem(
                        city = city,
                        weather = weather,
                        updatedAgo = uiState.updatedAgo[city],
                        isRefreshing = uiState.isRefreshing,
                        onClick = { onCityClick(city) },
                        onDelete = { onDeleteCity(city.id) },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
    }

    ExpandedDockedSearchBarWithGap(state = searchBarState, inputField = inputField) {
        SearchResults(
            state = searchState,
            onResultClick = { city ->
                scope.launch { searchBarState.animateToCollapsed() }
                onSearchResultClick(city)
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CitySearchField(
    textFieldState: TextFieldState,
    searchBarState: SearchBarState,
    onCollapse: () -> Unit,
) {
    val keyboard = LocalSoftwareKeyboardController.current
    SearchBarDefaults.InputField(
        textFieldState = textFieldState,
        searchBarState = searchBarState,
        onSearch = { keyboard?.hide() },
        placeholder = { Text(stringResource(R.string.search_hint)) },
        leadingIcon = {
            if (searchBarState.currentValue == SearchBarValue.Expanded) {
                IconButton(onClick = onCollapse) {
                    Icon(painterResource(R.drawable.ic_arrow_back), stringResource(R.string.search_close))
                }
            } else {
                Icon(painterResource(R.drawable.ic_search), contentDescription = null)
            }
        },
        trailingIcon = {
            if (textFieldState.text.isNotEmpty()) {
                IconButton(onClick = { textFieldState.clearText() }) {
                    Icon(painterResource(R.drawable.ic_close), stringResource(R.string.search_clear))
                }
            }
        },
    )
}

@Composable
private fun SearchResults(
    state: SearchState,
    onResultClick: (City) -> Unit,
) {
    when (state) {
        SearchState.Idle -> Unit
        SearchState.Loading -> SearchResultsPlaceholder()
        is SearchState.Error -> SearchMessage(stringResource(state.message))
        is SearchState.Results -> {
            if (state.cities.isEmpty()) {
                SearchMessage(stringResource(R.string.search_no_results))
                return
            }
            LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
                items(state.cities, key = { it.id }) { city ->
                    ListItem(
                        onClick = { onResultClick(city) },
                        leadingContent = {
                            Icon(painterResource(R.drawable.ic_location_on), contentDescription = null)
                        },
                        supportingContent = city.subtitle?.let { { Text(it) } },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    ) {
                        Text(city.name)
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultsPlaceholder() {
    // Different widths so the rows don't look like a stamped pattern
    val nameWidths = listOf(0.45f, 0.6f, 0.35f, 0.5f)

    Column(
        Modifier
            .padding(vertical = 8.dp)
            .shimmer(),
    ) {
        nameWidths.forEach { nameWidth ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PlaceholderBlock(Modifier.size(24.dp), CircleShape)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PlaceholderBlock(
                        Modifier
                            .fillMaxWidth(nameWidth)
                            .height(16.dp),
                    )
                    PlaceholderBlock(
                        Modifier
                            .fillMaxWidth(nameWidth + 0.2f)
                            .height(12.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchMessage(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
    )
}

@Composable
private fun EmptyCities(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_partly_cloudy_day),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(72.dp),
        )
        Text(
            text = stringResource(R.string.cities_empty_title),
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            text = stringResource(R.string.cities_empty_message),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@PreviewLightDark
@Composable
private fun CitiesContentPreview() {
    PreviewTheme {
        CitiesContent(
            uiState = CitiesUiState(isLoading = false, cities = PreviewData.savedCities, isRefreshing = true),
            searchState = SearchState.Idle,
            onQueryChange = {},
            onSearchResultClick = {},
            onCityClick = {},
            onDeleteCity = {},
            onMessageShown = {},
        )
    }
}

@Preview
@Composable
private fun CitiesEmptyPreview() {
    PreviewTheme {
        CitiesContent(
            uiState = CitiesUiState(isLoading = false),
            searchState = SearchState.Idle,
            onQueryChange = {},
            onSearchResultClick = {},
            onCityClick = {},
            onDeleteCity = {},
            onMessageShown = {},
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
private fun CitySearchFieldPreview() {
    PreviewTheme {
        CitySearchField(
            textFieldState = rememberTextFieldState(),
            searchBarState = rememberSearchBarState(),
            onCollapse = {},
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
private fun CitySearchFieldExpandedPreview() {
    PreviewTheme {
        CitySearchField(
            textFieldState = rememberTextFieldState("Paris"),
            searchBarState = rememberSearchBarState(initialValue = SearchBarValue.Expanded),
            onCollapse = {},
        )
    }
}

@Preview
@Composable
private fun SearchResultsPreview() {
    PreviewTheme {
        SearchResults(state = SearchState.Results(PreviewData.searchResults), onResultClick = {})
    }
}

@Preview
@Composable
private fun SearchResultsLoadingPreview() {
    PreviewTheme {
        SearchResults(state = SearchState.Loading, onResultClick = {})
    }
}

@Preview
@Composable
private fun SearchNoResultsPreview() {
    PreviewTheme {
        SearchResults(state = SearchState.Results(emptyList()), onResultClick = {})
    }
}

@Preview
@Composable
private fun SearchErrorPreview() {
    PreviewTheme {
        SearchResults(state = SearchState.Error(R.string.error_network), onResultClick = {})
    }
}
