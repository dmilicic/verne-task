package com.dmilicic.weather.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmilicic.weather.R
import com.dmilicic.weather.ui.preview.PreviewTheme
import com.dmilicic.weather.ui.theme.RainColor

// Below this it's just noise, so we don't show anything
private const val MIN_VISIBLE_PROBABILITY = 10

@Composable
fun PrecipitationChance(
    probability: Int?,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (probability != null && probability >= MIN_VISIBLE_PROBABILITY) {
            Icon(
                painter = painterResource(R.drawable.ic_water_drop),
                contentDescription = null,
                tint = RainColor,
                modifier = Modifier.size(12.dp),
            )
            Text(
                text = stringResource(R.string.percentage, probability),
                style = MaterialTheme.typography.labelMedium,
                color = RainColor,
            )
        }
    }
}

@Preview
@Composable
private fun PrecipitationChancePreview() {
    PreviewTheme {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            listOf(10, 45, 100).forEach { PrecipitationChance(probability = it) }
        }
    }
}
