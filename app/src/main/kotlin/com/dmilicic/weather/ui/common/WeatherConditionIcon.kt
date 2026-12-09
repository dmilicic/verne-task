package com.dmilicic.weather.ui.common

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmilicic.weather.R
import com.dmilicic.weather.domain.model.WeatherCondition
import com.dmilicic.weather.domain.model.WeatherCondition.CLEAR
import com.dmilicic.weather.domain.model.WeatherCondition.DRIZZLE
import com.dmilicic.weather.domain.model.WeatherCondition.FOG
import com.dmilicic.weather.domain.model.WeatherCondition.FREEZING_DRIZZLE
import com.dmilicic.weather.domain.model.WeatherCondition.FREEZING_RAIN
import com.dmilicic.weather.domain.model.WeatherCondition.MAINLY_CLEAR
import com.dmilicic.weather.domain.model.WeatherCondition.OVERCAST
import com.dmilicic.weather.domain.model.WeatherCondition.PARTLY_CLOUDY
import com.dmilicic.weather.domain.model.WeatherCondition.RAIN
import com.dmilicic.weather.domain.model.WeatherCondition.RAIN_SHOWERS
import com.dmilicic.weather.domain.model.WeatherCondition.SNOW
import com.dmilicic.weather.domain.model.WeatherCondition.SNOW_SHOWERS
import com.dmilicic.weather.domain.model.WeatherCondition.THUNDERSTORM
import com.dmilicic.weather.domain.model.WeatherCondition.THUNDERSTORM_WITH_HAIL
import com.dmilicic.weather.domain.model.WeatherCondition.UNKNOWN
import com.dmilicic.weather.ui.preview.PreviewTheme
import com.dmilicic.weather.ui.theme.CloudColor
import com.dmilicic.weather.ui.theme.MoonColor
import com.dmilicic.weather.ui.theme.RainColor
import com.dmilicic.weather.ui.theme.SnowColor
import com.dmilicic.weather.ui.theme.StormColor
import com.dmilicic.weather.ui.theme.SunColor

@Composable
fun WeatherConditionIcon(
    condition: WeatherCondition,
    isDay: Boolean,
    modifier: Modifier = Modifier,
) {
    Icon(
        painter = painterResource(condition.iconRes(isDay)),
        contentDescription = stringResource(condition.labelRes),
        tint = condition.tint(isDay),
        modifier = modifier,
    )
}

@get:StringRes
val WeatherCondition.labelRes: Int
    get() = when (this) {
        CLEAR -> R.string.condition_clear
        MAINLY_CLEAR -> R.string.condition_mainly_clear
        PARTLY_CLOUDY -> R.string.condition_partly_cloudy
        OVERCAST -> R.string.condition_overcast
        FOG -> R.string.condition_fog
        DRIZZLE -> R.string.condition_drizzle
        FREEZING_DRIZZLE -> R.string.condition_freezing_drizzle
        RAIN -> R.string.condition_rain
        FREEZING_RAIN -> R.string.condition_freezing_rain
        RAIN_SHOWERS -> R.string.condition_rain_showers
        SNOW -> R.string.condition_snow
        SNOW_SHOWERS -> R.string.condition_snow_showers
        THUNDERSTORM -> R.string.condition_thunderstorm
        THUNDERSTORM_WITH_HAIL -> R.string.condition_thunderstorm_hail
        UNKNOWN -> R.string.condition_unknown
    }

@DrawableRes
private fun WeatherCondition.iconRes(isDay: Boolean): Int = when (this) {
    CLEAR -> if (isDay) R.drawable.ic_clear_day else R.drawable.ic_clear_night
    MAINLY_CLEAR, PARTLY_CLOUDY -> if (isDay) R.drawable.ic_partly_cloudy_day else R.drawable.ic_partly_cloudy_night
    OVERCAST, UNKNOWN -> R.drawable.ic_cloud
    FOG -> R.drawable.ic_foggy
    DRIZZLE -> R.drawable.ic_rainy_light
    RAIN, RAIN_SHOWERS -> R.drawable.ic_rainy
    FREEZING_DRIZZLE, FREEZING_RAIN -> R.drawable.ic_weather_mix
    SNOW, SNOW_SHOWERS -> R.drawable.ic_weather_snowy
    THUNDERSTORM -> R.drawable.ic_thunderstorm
    THUNDERSTORM_WITH_HAIL -> R.drawable.ic_weather_hail
}

private fun WeatherCondition.tint(isDay: Boolean): Color = when (this) {
    CLEAR, MAINLY_CLEAR, PARTLY_CLOUDY -> if (isDay) SunColor else MoonColor
    OVERCAST, FOG, UNKNOWN -> CloudColor
    DRIZZLE, RAIN, RAIN_SHOWERS -> RainColor
    FREEZING_DRIZZLE, FREEZING_RAIN, SNOW, SNOW_SHOWERS -> SnowColor
    THUNDERSTORM, THUNDERSTORM_WITH_HAIL -> StormColor
}

@Preview
@Composable
private fun WeatherConditionIconPreview() {
    PreviewTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            WeatherCondition.entries.forEach { condition ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    WeatherConditionIcon(condition, isDay = true, modifier = Modifier.size(32.dp))
                    WeatherConditionIcon(condition, isDay = false, modifier = Modifier.size(32.dp))
                    Text(stringResource(condition.labelRes))
                }
            }
        }
    }
}
