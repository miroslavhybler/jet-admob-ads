package com.jet.admob.example

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.cos
import kotlin.math.sin

// Illustration colors stay the same on light and dark surfaces.
private enum class Landscape(val sky: Color, val horizon: Color, val hill: Color, val ink: Color) {
    Blue(Color(0xFF91C4FF), Color(0xFFFFF1CF), Color(0xFF4289EC), Color(0xFF18429C)),
    Pine(Color(0xFF81E0CD), Color(0xFFFFF9CC), Color(0xFF1EAB92), Color(0xFF006257)),
    Apricot(Color(0xFFFFAF8F), Color(0xFFFFE6A7), Color(0xFFEE724D), Color(0xFF9B372A)),
    Iris(Color(0xFFBEAAFD), Color(0xFFFFDAEB), Color(0xFF9473E9), Color(0xFF493897)),
    Rose(Color(0xFFFFA9C3), Color(0xFFFFE5C3), Color(0xFFE95288), Color(0xFF96294D)),
    Gold(Color(0xFFFFCE6A), Color(0xFFFFF0BE), Color(0xFFF7981B), Color(0xFF924411)),
    Lake(Color(0xFF8FD4F1), Color(0xFFD8FBED), Color(0xFF1899B6), Color(0xFF145175)),
}

private val Format.scene: Landscape get() = when (this) {
    Format.Fixed -> Landscape.Blue
    Format.Adaptive -> Landscape.Pine
    Format.Native -> Landscape.Apricot
    Format.FullScreen -> Landscape.Iris
    Format.Interstitial -> Landscape.Rose
    Format.Rewarded -> Landscape.Gold
    Format.Feed -> Landscape.Lake
}

/** The adjacent label describes the placement, so the illustration is decorative. */
@Composable
internal fun PlacementArt(
    modifier: Modifier = Modifier,
    format: Format,
    showDevice: Boolean = true,
) {
    Canvas(modifier = modifier) {
        val scene = format.scene
        drawRect(brush = Brush.verticalGradient(listOf(scene.sky, scene.horizon)))
        val unit = minOf(size.width / 128f, size.height / 96f)
        val sunX = if (format.ordinal % 2 == 0) .21f else .79f
        drawCircle(
            color = Color.White.copy(alpha = .85f),
            radius = size.minDimension * .14f,
            center = Offset(size.width * sunX, size.height * .33f),
        )
        withTransform({
            scale(size.width / 160f, size.height / 96f, pivot = Offset.Zero)
            if (sunX > .5f) scale(-1f, 1f, pivot = Offset(80f, 48f))
        }) {
            drawPath(
                path = Path().apply {
                    moveTo(0f, 60f)
                    lineTo(27f, 43f)
                    lineTo(68f, 71f)
                    lineTo(122f, 30f)
                    lineTo(139f, 47f)
                    lineTo(160f, 38f)
                    lineTo(160f, 96f)
                    lineTo(0f, 96f)
                    close()
                },
                color = scene.hill.copy(alpha = .55f),
            )
            drawPath(
                path = Path().apply {
                    moveTo(0f, 48f)
                    cubicTo(36f, 53f, 46f, 92f, 99f, 70f)
                    lineTo(160f, 50f)
                    lineTo(160f, 96f)
                    lineTo(0f, 96f)
                    close()
                },
                color = scene.hill,
            )
            drawPath(
                path = Path().apply {
                    moveTo(0f, 74f)
                    cubicTo(54f, 89f, 116f, 91f, 160f, 64f)
                    lineTo(160f, 96f)
                    lineTo(0f, 96f)
                    close()
                },
                color = scene.ink,
            )
            for (x in listOf(8f, 15f, 133f, 143f, 154f)) {
                val top = if (x == 143f || x == 8f) 48f else 60f
                drawPath(
                    path = Path().apply {
                        moveTo(x, top)
                        lineTo(x + 7f, 81f)
                        lineTo(x - 7f, 81f)
                        close()
                    },
                    color = scene.ink,
                )
            }
        }
        if (showDevice) {
            withTransform({
                translate(center.x - 26f * unit, center.y - 41f * unit)
                scale(unit, unit, pivot = Offset.Zero)
            }) { device(format, scene) }
        }
    }
}

private fun DrawScope.device(format: Format, scene: Landscape) {
    fun block(color: Color, x: Float, y: Float, width: Float, height: Float, radius: Float = 2f) {
        drawRoundRect(color, Offset(x, y), Size(width, height), CornerRadius(radius))
    }
    fun lines(y: Float) {
        block(scene.ink.copy(alpha = .32f), 7f, y, 37f, 4f)
        block(scene.ink.copy(alpha = .16f), 7f, y + 7f, 27f, 3f)
    }
    block(Color.Black.copy(alpha = .14f), 2f, 3f, 52f, 82f, 9f)
    block(scene.ink, 0f, 0f, 52f, 82f, 9f)
    block(Color.White, 2.5f, 2.5f, 47f, 77f, 7f)
    block(scene.ink, 20f, 5f, 12f, 2.5f)

    when (format) {
        Format.Fixed, Format.Adaptive -> {
            lines(15f)
            lines(30f)
            lines(45f)
            if (format == Format.Fixed) {
                block(scene.hill, 7f, 61f, 38f, 13f)
            } else {
                block(scene.hill, 3f, 59f, 46f, 16f, 3f)
                drawLine(Color.White, Offset(10f, 67f), Offset(42f, 67f), strokeWidth = 2f)
                for (x in listOf(10f, 42f)) {
                    for (dy in listOf(-4f, 4f)) {
                        drawLine(Color.White, Offset(x, 67f), Offset(if (x < 26f) 14f else 38f, 67f + dy), 2f)
                    }
                }
            }
        }
        Format.Native, Format.Feed, Format.FullScreen -> {
            val full = format == Format.FullScreen
            if (!full) lines(14f)
            block(scene.hill, 6f, if (full) 12f else 30f, 40f, if (full) 36f else 23f, 4f)
            drawCircle(Color.White, 3.5f, Offset(16f, if (full) 22f else 37f))
            val y = if (full) 44f else 50f
            drawPath(Path().apply {
                moveTo(9f, y)
                lineTo(20f, y - 8f)
                lineTo(25f, y - 5f)
                lineTo(35f, y - 13f)
                lineTo(43f, y)
                close()
            }, scene.ink)
            lines(if (full) 52f else 60f)
            if (full) block(scene.hill, 7f, 66f, 38f, 8f, 4f)
        }
        Format.Interstitial, Format.Rewarded -> {
            block(scene.hill, 5f, 11f, 42f, 64f, 5f)
            drawCircle(Color.White, 14f, Offset(26f, 43f))
            if (format == Format.Interstitial) {
                drawPath(Path().apply {
                    moveTo(22f, 35f)
                    lineTo(34f, 43f)
                    lineTo(22f, 51f)
                    close()
                }, scene.ink)
                for (dy in listOf(3f, -3f)) {
                    drawLine(Color.White, Offset(36f, 19f - dy), Offset(42f, 19f + dy), 2f, StrokeCap.Round)
                }
            } else {
                drawPath(Path().apply {
                    moveTo(26f, 32f)
                    for (index in 1..9) {
                        val angle = (index * Math.PI / 5 - Math.PI / 2).toFloat()
                        val radius = if (index % 2 == 0) 11f else 5.5f
                        lineTo(26f + radius * cos(angle), 43f + radius * sin(angle))
                    }
                    close()
                }, scene.hill)
            }
        }
    }
}
