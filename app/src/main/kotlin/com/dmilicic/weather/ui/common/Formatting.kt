package com.dmilicic.weather.ui.common

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import com.dmilicic.weather.R
import com.dmilicic.weather.domain.model.City
import java.time.Duration
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

fun Double.asTemperature(): String = "${roundToInt()}°"

val City.subtitle: String?
    get() = listOfNotNull(region, country)
        .filter { it != name }
        .distinct()
        .joinToString(", ")
        .ifEmpty { null }

@Composable
fun Duration.asTimeAgo(): String {
    val days = toDays().toInt()
    val hours = toHours().toInt()
    val minutes = toMinutes().toInt()
    return when {
        days > 0 -> pluralStringResource(R.plurals.days_ago, days, days)
        hours > 0 -> pluralStringResource(R.plurals.hours_ago, hours, hours)
        else -> pluralStringResource(R.plurals.minutes_ago, minutes, minutes)
    }
}

@Composable
fun rememberHourFormatter(): DateTimeFormatter {
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val is24Hour = DateFormat.is24HourFormat(context)
    return remember(locale, is24Hour) {
        DateTimeFormatter.ofPattern(if (is24Hour) "HH:mm" else "h a", locale)
    }
}

@Composable
fun rememberWeekdayFormatter(): DateTimeFormatter {
    val locale = LocalConfiguration.current.locales[0]
    return remember(locale) { DateTimeFormatter.ofPattern("EEE", locale) }
}
