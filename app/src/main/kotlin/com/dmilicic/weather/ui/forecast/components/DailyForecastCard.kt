package com.dmilicic.weather.ui.forecast.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.dmilicic.weather.R
import com.dmilicic.weather.domain.model.DailyForecast
import com.dmilicic.weather.ui.common.PrecipitationChance
import com.dmilicic.weather.ui.common.WeatherConditionIcon
import com.dmilicic.weather.ui.common.asTemperature
import com.dmilicic.weather.ui.common.rememberWeekdayFormatter
import com.dmilicic.weather.ui.preview.PreviewData
import com.dmilicic.weather.ui.preview.PreviewTheme

@Composable
fun DailyForecastCard(
    daily: List<DailyForecast>,
    modifier: Modifier = Modifier,
) {
    val weekdayFormatter = rememberWeekdayFormatter()
    // All bars share one scale so the days can be compared at a glance
    val weekRange = daily.minOf { it.minTemperature }..daily.maxOf { it.maxTemperature }

    SectionCard(title = stringResource(R.string.daily_forecast, daily.size), modifier = modifier) {
        daily.forEachIndexed { index, day ->
            DailyRow(
                label = if (index == 0) stringResource(R.string.today) else weekdayFormatter.format(day.date),
                day = day,
                weekRange = weekRange,
            )
        }
    }
}

@Composable
private fun DailyRow(
    label: String,
    day: DailyForecast,
    weekRange: ClosedFloatingPointRange<Double>,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.width(64.dp),
        )
        WeatherConditionIcon(
            condition = day.condition,
            isDay = true,
            modifier = Modifier.size(28.dp),
        )
        PrecipitationChance(
            probability = day.precipitationProbability,
            modifier = Modifier.width(56.dp),
        )
        Text(
            text = day.minTemperature.asTemperature(),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            modifier = Modifier.width(40.dp),
        )
        TemperatureRangeBar(
            min = day.minTemperature,
            max = day.maxTemperature,
            weekRange = weekRange,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp),
        )
        Text(
            text = day.maxTemperature.asTemperature(),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.width(40.dp),
        )
    }
}

@Composable
private fun TemperatureRangeBar(
    min: Double,
    max: Double,
    weekRange: ClosedFloatingPointRange<Double>,
    modifier: Modifier = Modifier,
) {
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val barColor = MaterialTheme.colorScheme.primary

    Canvas(modifier.height(6.dp)) {
        val span = (weekRange.endInclusive - weekRange.start).takeIf { it > 0 } ?: 1.0
        val start = ((min - weekRange.start) / span).toFloat() * size.width
        val end = ((max - weekRange.start) / span).toFloat() * size.width
        val cornerRadius = CornerRadius(size.height / 2)

        scale(scaleX = if (layoutDirection == LayoutDirection.Rtl) -1f else 1f, scaleY = 1f) {
            drawRoundRect(color = trackColor, cornerRadius = cornerRadius)
            drawRoundRect(
                color = barColor,
                topLeft = Offset(start, 0f),
                size = Size((end - start).coerceAtLeast(size.height), size.height),
                cornerRadius = cornerRadius,
            )
        }
    }
}

@Preview
@Composable
private fun DailyForecastCardPreview() {
    PreviewTheme {
        DailyForecastCard(daily = PreviewData.daily, modifier = Modifier.padding(16.dp))
    }
}
