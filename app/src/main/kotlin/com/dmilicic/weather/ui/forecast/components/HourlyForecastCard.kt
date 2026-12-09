package com.dmilicic.weather.ui.forecast.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmilicic.weather.R
import com.dmilicic.weather.domain.model.HourlyForecast
import com.dmilicic.weather.ui.common.PrecipitationChance
import com.dmilicic.weather.ui.common.WeatherConditionIcon
import com.dmilicic.weather.ui.common.asTemperature
import com.dmilicic.weather.ui.common.rememberHourFormatter
import com.dmilicic.weather.ui.preview.PreviewData
import com.dmilicic.weather.ui.preview.PreviewTheme

@Composable
fun HourlyForecastCard(
    hourly: List<HourlyForecast>,
    modifier: Modifier = Modifier,
) {
    val hourFormatter = rememberHourFormatter()

    SectionCard(title = stringResource(R.string.hourly_forecast), modifier = modifier) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.padding(top = 12.dp),
        ) {
            itemsIndexed(hourly, key = { _, hour -> hour.time.toString() }) { index, hour ->
                HourlyItem(
                    label = if (index == 0) stringResource(R.string.now) else hourFormatter.format(hour.time),
                    hour = hour,
                )
            }
        }
    }
}

@Composable
private fun HourlyItem(
    label: String,
    hour: HourlyForecast,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        WeatherConditionIcon(
            condition = hour.condition,
            isDay = hour.isDay,
            modifier = Modifier.size(28.dp),
        )
        Text(
            text = hour.temperature.asTemperature(),
            style = MaterialTheme.typography.titleMedium,
        )
        PrecipitationChance(probability = hour.precipitationProbability)
    }
}

@Preview
@Composable
private fun HourlyForecastCardPreview() {
    PreviewTheme {
        HourlyForecastCard(hourly = PreviewData.hourly, modifier = Modifier.padding(16.dp))
    }
}
