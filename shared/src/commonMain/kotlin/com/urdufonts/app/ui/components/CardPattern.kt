package com.urdufonts.app.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate

/*
 * The design's card background (".uf-pat" in the design file), drawn the same way:
 * - a white fill (the design has #FDFDFC → #F8F8F5; the app keeps cards white);
 * - an 80-unit star tile shown 132px wide, stroke #7C7566 0.5, at 8% opacity;
 * - an oval fade keeping the tile in one area; three variants repeat down a list (CSS nth-child 3n+1, 3n+2, 3n).
 * Design px are on a 390px-wide frame, so they are scaled by 360/390 to dp.
 */

private const val DESIGN_TO_DP = 360f / 390f

// Design: a faint off-white, #FDFDFC at the top to #F8F8F5 at the bottom
private val CardFillTop = Color(0xFFFDFDFC).copy(alpha = 0.7f)
private val CardFillBottom = Color(0xFFF8F8F5).copy(alpha = 0.7f)

private val PatternInk = Color(0xFF7C7566).copy(alpha = 0.12f)

/** One variant: tile offset (design px) and the fade oval (centre and radii as parts of the card). */
private class PatternVariant(
    val tileX: Float, val tileY: Float,
    val centreX: Float, val centreY: Float,
    val radiusX: Float, val radiusY: Float
)

private val Variants = listOf(
    PatternVariant(62f, -38f, 0.92f, 0.18f, 0.58f, 1.20f),
    PatternVariant(-46f, 22f, 0.06f, 0.86f, 0.52f, 1.20f),
    PatternVariant(18f, 54f, 0.74f, 1.04f, 0.60f, 1.10f)
)

/** The design's 80×80 tile, scaled by [k]. */
private fun tilePath(k: Float) = Path().apply {
    fun poly(vararg p: Float) {
        moveTo(p[0] * k, p[1] * k)
        var i = 2
        while (i < p.size) { lineTo(p[i] * k, p[i + 1] * k); i += 2 }
        close()
    }
    fun line(x1: Float, y1: Float, x2: Float, y2: Float) { moveTo(x1 * k, y1 * k); lineTo(x2 * k, y2 * k) }
    fun quad(x1: Float, y1: Float, cx: Float, cy: Float, x2: Float, y2: Float) {
        moveTo(x1 * k, y1 * k); quadraticTo(cx * k, cy * k, x2 * k, y2 * k)
    }
    poly(40f, 12f, 48f, 32f, 68f, 40f, 48f, 48f, 40f, 68f, 32f, 48f, 12f, 40f, 32f, 32f)
    poly(20.2f, 20.2f, 40f, 28f, 59.8f, 20.2f, 52f, 40f, 59.8f, 59.8f, 40f, 52f, 20.2f, 59.8f, 28f, 40f)
    addOval(Rect(Offset(40f * k, 40f * k), 8.5f * k))
    addOval(Rect(Offset(40f * k, 40f * k), 3.2f * k))
    line(40f, 0f, 40f, 12f); line(40f, 68f, 40f, 80f); line(0f, 40f, 12f, 40f); line(68f, 40f, 80f, 40f)
    line(0f, 0f, 20.2f, 20.2f); line(80f, 0f, 59.8f, 20.2f); line(0f, 80f, 20.2f, 59.8f); line(80f, 80f, 59.8f, 59.8f)
    quad(12f, 0f, 12f, 12f, 0f, 12f); quad(68f, 0f, 68f, 12f, 80f, 12f)
    quad(12f, 80f, 12f, 68f, 0f, 68f); quad(68f, 80f, 68f, 68f, 80f, 68f)
    quad(24f, 0f, 20f, 14f, 0f, 24f); quad(56f, 0f, 60f, 14f, 80f, 24f)
    quad(24f, 80f, 20f, 66f, 0f, 56f); quad(56f, 80f, 60f, 66f, 80f, 56f)
}

/** Fills the card like the design: soft off-white plus the faint star pattern; [index] picks the variant. */
fun Modifier.cardPattern(index: Int): Modifier = this.drawWithCache {
    val v = Variants[((index % 3) + 3) % 3]
    // Matched to the design by zooming both: its rosette is about 1.5x the old 132px tile
    val tile = 200f * DESIGN_TO_DP * density            // px
    val k = tile / 80f
    val path = tilePath(k)
    val stroke = Stroke(width = 0.5f * k)
    val startX = (v.tileX * DESIGN_TO_DP * density).let { it - kotlin.math.ceil(it / tile) * tile }
    val startY = (v.tileY * DESIGN_TO_DP * density).let { it - kotlin.math.ceil(it / tile) * tile }
    val rx = v.radiusX * size.width
    val ry = v.radiusY * size.height
    val centre = Offset(v.centreX * size.width, v.centreY * size.height)
    // A circle of radius ry, stretched sideways to rx: the CSS ellipse, fully opaque at the centre, clear at its edge
    val fade = Brush.radialGradient(listOf(Color.Black, Color.Transparent), center = centre, radius = ry)
    onDrawBehind {
        drawRect(Brush.verticalGradient(listOf(CardFillTop, CardFillBottom)))
        drawIntoCanvas { it.saveLayer(Rect(Offset.Zero, size), Paint()) }
        clipRect {
            var y = startY
            while (y < size.height) {
                var x = startX
                while (x < size.width) {
                    translate(x, y) { drawPath(path, PatternInk, style = stroke) }
                    x += tile
                }
                y += tile
            }
        }
        scale(scaleX = rx / ry, scaleY = 1f, pivot = centre) {
            val reach = maxOf(size.width, size.height) * 4f
            drawRect(fade, topLeft = Offset(centre.x - reach, -reach), size = androidx.compose.ui.geometry.Size(reach * 2, reach * 2), blendMode = BlendMode.DstIn)
        }
        drawIntoCanvas { it.restore() }
    }
}
