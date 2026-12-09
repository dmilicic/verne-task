package com.dmilicic.weather.ui.forecast.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dmilicic.weather.R
import com.dmilicic.weather.domain.model.CurrentWeather
import com.dmilicic.weather.domain.model.DailyForecast
import com.dmilicic.weather.ui.common.WeatherConditionIcon
import com.dmilicic.weather.ui.common.asTemperature
import com.dmilicic.weather.ui.common.asTimeAgo
import com.dmilicic.weather.ui.common.labelRes
import com.dmilicic.weather.ui.preview.PreviewData
import com.dmilicic.weather.ui.preview.PreviewTheme
import java.time.Duration
import kotlin.math.roundToInt

@Composable
fun CurrentWeatherHeader(
    current: CurrentWeather,
    today: DailyForecast?,
    updatedAgo: Duration?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        WeatherConditionIcon(
            condition = current.condition,
            isDay = current.isDay,
            modifier = Modifier.size(96.dp),
        )
        Text(
            text = current.temperature.asTemperature(),
            style = MaterialTheme.typography.displayLarge.copy(fontSize = 88.sp, lineHeight = 96.sp),
        )
        Text(
            text = stringResource(current.condition.labelRes),
            style = MaterialTheme.typography.titleLarge,
        )
        if (today != null) {
            Text(
                text = stringResource(
                    R.string.high_low,
                    today.maxTemperature.asTemperature(),
                    today.minTemperature.asTemperature(),
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        if (updatedAgo != null) {
            UpdatedAgoLabel(updatedAgo = updatedAgo, modifier = Modifier.padding(top = 12.dp))
        }
    }
}

@Composable
private fun UpdatedAgoLabel(
    updatedAgo: Duration,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_history),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = stringResource(R.string.updated_ago, updatedAgo.asTimeAgo()),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
fun WeatherDetailsCard(
    current: CurrentWeather,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            WeatherDetail(
                iconRes = R.drawable.ic_thermostat,
                label = stringResource(R.string.feels_like),
                value = current.apparentTemperature.asTemperature(),
                modifier = Modifier.weight(1f),
            )
            WeatherDetail(
                iconRes = R.drawable.ic_humidity_percentage,
                label = stringResource(R.string.humidity),
                value = stringResource(R.string.percentage, current.humidity),
                modifier = Modifier.weight(1f),
            )
            WeatherDetail(
                iconRes = R.drawable.ic_air,
                label = stringResource(R.string.wind),
                value = stringResource(R.string.wind_speed, current.windSpeed.roundToInt()),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun WeatherDetail(
    @DrawableRes iconRes: Int,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

@Preview
@Composable
private fun CurrentWeatherHeaderPreview() {
    PreviewTheme {
        CurrentWeatherHeader(current = PreviewData.current, today = PreviewData.daily.first(), updatedAgo = null)
    }
}

@Preview
@Composable
private fun CurrentWeatherHeaderNightPreview() {
    PreviewTheme {
        CurrentWeatherHeader(current = PreviewData.nightCurrent, today = null, updatedAgo = null)
    }
}

@Preview
@Composable
private fun CurrentWeatherHeaderStalePreview() {
    PreviewTheme {
        CurrentWeatherHeader(
            current = PreviewData.current,
            today = PreviewData.daily.first(),
            updatedAgo = Duration.ofHours(3),
        )
    }
}

@Preview
@Composable
private fun WeatherDetailsCardPreview() {
    PreviewTheme {
        WeatherDetailsCard(current = PreviewData.current, modifier = Modifier.padding(16.dp))
    }
}
