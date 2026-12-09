package com.dmilicic.weather.ui.forecast

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dmilicic.weather.R
import com.dmilicic.weather.ui.forecast.components.CurrentWeatherHeader
import com.dmilicic.weather.ui.forecast.components.DailyForecastCard
import com.dmilicic.weather.ui.forecast.components.HourlyForecastCard
import com.dmilicic.weather.ui.forecast.components.WeatherDetailsCard
import com.dmilicic.weather.ui.preview.PreviewData
import com.dmilicic.weather.ui.preview.PreviewTheme
import java.time.Duration

@Composable
fun ForecastScreen(
    viewModel: ForecastViewModel,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        viewModel.onScreenShown()
        viewModel.refreshIfStale()
    }

    ForecastContent(
        uiState = uiState,
        onBack = onBack,
        onRefresh = viewModel::refresh,
        onErrorShown = viewModel::onErrorShown,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ForecastContent(
    uiState: ForecastUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onErrorShown: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val current = uiState.current
    val layoutDirection = LocalLayoutDirection.current

    // Without a cached forecast the error gets the whole screen instead of a snackbar
    if (current != null && uiState.errorMessage != null) {
        val message = stringResource(uiState.errorMessage)
        LaunchedEffect(uiState.errorMessage) {
            snackbarHostState.showSnackbar(message)
            onErrorShown()
        }
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(uiState.city?.name.orEmpty()) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_arrow_back), stringResource(R.string.navigate_back))
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        when {
            current != null -> PullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding()),
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = innerPadding.calculateStartPadding(layoutDirection) + 16.dp,
                        end = innerPadding.calculateEndPadding(layoutDirection) + 16.dp,
                        bottom = innerPadding.calculateBottomPadding() + 16.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    item {
                        CurrentWeatherHeader(
                            current = current,
                            today = uiState.daily.firstOrNull(),
                            updatedAgo = uiState.updatedAgo,
                        )
                    }
                    item { WeatherDetailsCard(current = current) }
                    if (uiState.hourly.isNotEmpty()) {
                        item { HourlyForecastCard(hourly = uiState.hourly) }
                    }
                    if (uiState.daily.isNotEmpty()) {
                        item { DailyForecastCard(daily = uiState.daily) }
                    }
                }
            }

            uiState.errorMessage != null -> ErrorState(
                message = stringResource(uiState.errorMessage),
                onRetry = onRefresh,
                modifier = Modifier.padding(innerPadding),
            )

            else -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
private fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_cloud_off),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(64.dp),
        )
        Text(
            text = message,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Button(onClick = onRetry) {
            Text(stringResource(R.string.retry))
        }
    }
}

@PreviewLightDark
@Composable
private fun ForecastContentPreview() {
    PreviewTheme {
        ForecastContent(
            uiState = ForecastUiState(
                city = PreviewData.zagreb,
                current = PreviewData.current,
                hourly = PreviewData.hourly,
                daily = PreviewData.daily,
            ),
            onBack = {},
            onRefresh = {},
            onErrorShown = {},
        )
    }
}

@Preview
@Composable
private fun ForecastRefreshingPreview() {
    PreviewTheme {
        ForecastContent(
            uiState = ForecastUiState(
                city = PreviewData.zagreb,
                current = PreviewData.nightCurrent,
                hourly = PreviewData.hourly,
                daily = PreviewData.daily,
                isRefreshing = true,
            ),
            onBack = {},
            onRefresh = {},
            onErrorShown = {},
        )
    }
}

@Preview
@Composable
private fun ForecastStalePreview() {
    PreviewTheme {
        ForecastContent(
            uiState = ForecastUiState(
                city = PreviewData.zagreb,
                current = PreviewData.current,
                hourly = PreviewData.hourly,
                daily = PreviewData.daily,
                updatedAgo = Duration.ofHours(3),
            ),
            onBack = {},
            onRefresh = {},
            onErrorShown = {},
        )
    }
}

@Preview
@Composable
private fun ForecastLoadingPreview() {
    PreviewTheme {
        ForecastContent(
            uiState = ForecastUiState(city = PreviewData.zagreb),
            onBack = {},
            onRefresh = {},
            onErrorShown = {},
        )
    }
}

@Preview
@Composable
private fun ForecastErrorPreview() {
    PreviewTheme {
        ForecastContent(
            uiState = ForecastUiState(city = PreviewData.zagreb, errorMessage = R.string.error_network),
            onBack = {},
            onRefresh = {},
            onErrorShown = {},
        )
    }
}
