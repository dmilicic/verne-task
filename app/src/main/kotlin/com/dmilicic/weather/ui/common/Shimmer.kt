package com.dmilicic.weather.ui.common

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dmilicic.weather.ui.preview.PreviewTheme
import kotlinx.coroutines.launch

private const val SHIMMER_DURATION_MS = 1200
private const val BAND_WIDTH_FRACTION = 0.5f

// Used as an alpha mask, so only the alpha matters
private val DimmedMask = Color.Black.copy(alpha = 0.35f)
private val FullMask = Color.Black

/**
 * Sweeps a highlight across everything drawn by this element. It masks the content's alpha instead of
 * painting a color on top, so it fits any theme.
 */
fun Modifier.shimmer(): Modifier = this then ShimmerElement

@Composable
fun PlaceholderBlock(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(4.dp),
) {
    Box(modifier.background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f), shape))
}

private data object ShimmerElement : ModifierNodeElement<ShimmerNode>() {
    override fun create() = ShimmerNode()

    override fun update(node: ShimmerNode) = Unit

    override fun InspectorInfo.inspectableProperties() {
        name = "shimmer"
    }
}

private class ShimmerNode : Modifier.Node(), DrawModifierNode {

    private val progress = Animatable(0f)

    override fun onAttach() {
        coroutineScope.launch {
            progress.animateTo(
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(SHIMMER_DURATION_MS, easing = LinearEasing)),
            )
        }
    }

    override fun ContentDrawScope.draw() {
        val bandWidth = size.width * BAND_WIDTH_FRACTION
        // Reading progress here only invalidates drawing, the shimmer never causes recomposition
        val bandStart = -bandWidth + (size.width + bandWidth) * progress.value
        val mask = Brush.linearGradient(
            colors = listOf(DimmedMask, FullMask, DimmedMask),
            start = Offset(bandStart, 0f),
            end = Offset(bandStart + bandWidth, 0f),
        )

        drawIntoCanvas { it.saveLayer(size.toRect(), Paint()) }
        drawContent()
        drawRect(brush = mask, blendMode = BlendMode.DstIn)
        drawIntoCanvas { it.restore() }
    }
}

@Preview
@Composable
private fun ShimmerPreview() {
    PreviewTheme {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .shimmer(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PlaceholderBlock(Modifier.size(40.dp), CircleShape)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PlaceholderBlock(Modifier.size(width = 160.dp, height = 16.dp))
                PlaceholderBlock(Modifier.size(width = 220.dp, height = 12.dp))
            }
        }
    }
}
