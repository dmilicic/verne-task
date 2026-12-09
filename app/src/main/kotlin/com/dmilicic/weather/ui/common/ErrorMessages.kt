package com.dmilicic.weather.ui.common

import androidx.annotation.StringRes
import com.dmilicic.weather.R
import java.io.IOException

@StringRes
fun Throwable.toErrorMessage(): Int = when (this) {
    is IOException -> R.string.error_network
    else -> R.string.error_generic
}
