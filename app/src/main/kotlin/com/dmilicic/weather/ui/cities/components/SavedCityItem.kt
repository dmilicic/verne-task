package com.dmilicic.weather.ui.cities.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxDefaults
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmilicic.weather.R
import com.dmilicic.weather.domain.model.City
import com.dmilicic.weather.domain.model.CurrentWeather
import com.dmilicic.weather.ui.common.PlaceholderBlock
import com.dmilicic.weather.ui.common.WeatherConditionIcon
import com.dmilicic.weather.ui.common.asTemperature
import com.dmilicic.weather.ui.common.asTimeAgo
import com.dmilicic.weather.ui.common.shimmer
import com.dmilicic.weather.ui.common.subtitle
import com.dmilicic.weather.ui.preview.PreviewData
import com.dmilicic.weather.ui.preview.PreviewTheme
import java.time.Duration

@Composable
fun SavedCityItem(
    city: City,
    weather: CurrentWeather?,
    updatedAgo: Duration?,
    isRefreshing: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val positionalThreshold = SwipeToDismissBoxDefaults.positionalThreshold
    val swipeState = remember { SwipeToDismissBoxState(SwipeToDismissBoxValue.Settled, positionalThreshold) }

    SwipeToDismissBox(
        state = swipeState,
        backgroundContent = { DeleteBackground() },
        enableDismissFromStartToEnd = false,
        onDismiss = { onDelete() },
        modifier = modifier,
    ) {
        ElevatedCard(onClick = onClick) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = city.name,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    city.subtitle?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                when {
                    weather != null -> {
                        WeatherConditionIcon(
                            condition = weather.condition,
                            isDay = weather.isDay,
                            modifier = Modifier.size(32.dp),
                        )
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = weather.temperature.asTemperature(),
                                style = MaterialTheme.typography.headlineMedium,
                            )
                            // Hidden while refreshing, the old weather is about to be replaced
                            if (updatedAgo != null && !isRefreshing) {
                                Text(
                                    text = updatedAgo.asTimeAgo(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    isRefreshing -> WeatherPlaceholder()
                }
            }
        }
    }
}

@Composable
private fun WeatherPlaceholder() {
    Row(
        modifier = Modifier.shimmer(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PlaceholderBlock(Modifier.size(32.dp), CircleShape)
        PlaceholderBlock(Modifier.size(width = 56.dp, height = 32.dp))
    }
}

@Composable
private fun DeleteBackground() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(CardDefaults.elevatedShape)
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.CenterEnd,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_delete),
            contentDescription = stringResource(R.string.city_delete),
            tint = MaterialTheme.colorScheme.onErrorContainer,
        )
    }
}

@Preview
@Composable
private fun SavedCityItemPreview() {
    PreviewTheme {
        SavedCityItem(
            city = PreviewData.zagreb,
            weather = PreviewData.current,
            updatedAgo = null,
            isRefreshing = false,
            onClick = {},
            onDelete = {},
        )
    }
}

@Preview
@Composable
private fun SavedCityItemStalePreview() {
    PreviewTheme {
        SavedCityItem(
            city = PreviewData.zagreb,
            weather = PreviewData.current,
            updatedAgo = Duration.ofHours(3),
            isRefreshing = false,
            onClick = {},
            onDelete = {},
        )
    }
}

@Preview
@Composable
private fun SavedCityItemLoadingPreview() {
    PreviewTheme {
        SavedCityItem(
            city = PreviewData.newYork,
            weather = null,
            updatedAgo = null,
            isRefreshing = true,
            onClick = {},
            onDelete = {},
        )
    }
}

@Preview
@Composable
private fun SavedCityItemWithoutWeatherPreview() {
    PreviewTheme {
        SavedCityItem(
            city = PreviewData.newYork,
            weather = null,
            updatedAgo = null,
            isRefreshing = false,
            onClick = {},
            onDelete = {},
        )
    }
}

@Preview
@Composable
private fun DeleteBackgroundPreview() {
    PreviewTheme {
        Box(Modifier.size(width = 360.dp, height = 88.dp)) {
            DeleteBackground()
        }
    }
}
