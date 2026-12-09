package com.dmilicic.weather.ui.preview

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import com.dmilicic.weather.ui.theme.WeatherTheme

// Fixed palette instead of dynamic color, so previews look the same on every machine
@Composable
fun PreviewTheme(content: @Composable () -> Unit) {
    WeatherTheme(dynamicColor = false) {
        Surface(content = content)
    }
}
