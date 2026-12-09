package com.urdufonts.app.ui.util

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.urdufonts.app.ui.theme.CreamWash
import com.urdufonts.app.ui.theme.HeaderWash

/**
 * The design's header wash behind every screen: #E8F5EB on the left to #F7F4EB on the right,
 * full strength to ~100dp, faded to white by ~175dp (the design's 110px and 190px on a 390px frame).
 */
@Composable
fun BlurOverlay(modifier: Modifier) {
    Box(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(175.dp)
                // Its own layer, so the fade only cuts the wash and not the white page under it
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        ) {
            drawRect(Brush.horizontalGradient(listOf(HeaderWash.copy(alpha = 0.7f), CreamWash /* full strength: at 70% its yellow washes out to white and the wash reads green */)))
            // Keep the wash at the top, fade it out further down
            drawRect(
                Brush.verticalGradient(
                    0f to Color.Black,
                    101.dp.toPx() / size.height to Color.Black,
                    1f to Color.Transparent
                ),
                blendMode = BlendMode.DstIn
            )
        }
    }
}

/** The same wash as [BlurOverlay], drawn as a white page background (for screens outside the tab host). */
fun Modifier.headerWash(): Modifier = this.drawBehind {
    drawRect(Color.White)
    val h = 175.dp.toPx()
    drawRect(Brush.horizontalGradient(listOf(HeaderWash.copy(alpha = 0.7f), CreamWash /* full strength: at 70% its yellow washes out to white and the wash reads green */)), size = androidx.compose.ui.geometry.Size(size.width, h))
    drawRect(
        Brush.verticalGradient(0f to Color.Transparent, 101.dp.toPx() / h to Color.Transparent, 1f to Color.White, endY = h),
        size = androidx.compose.ui.geometry.Size(size.width, h)
    )
}
