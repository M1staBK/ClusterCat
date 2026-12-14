package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Things that move in a room picture, drawn in picture pixels (the picture is 672 x 1368 here):
 * a soft shade under the HUD, the slow ceiling fan of the Cat Cafe, and the neon glow of the
 * Meow Arcade. All loops last 60 s or divide it evenly, so nothing pops when the clock wraps.
 */
@Composable
internal fun RoomEffects(
    roomId: String,
    scale: Float,
    offX: Float,
    offY: Float,
    imgW: Float,
    imgH: Float,
) {
    val transition = rememberInfiniteTransition(label = "room")
    val clock by transition.animateFloat(
        initialValue = 0f,
        targetValue = 60f,
        animationSpec = infiniteRepeatable(tween(60_000, easing = LinearEasing), RepeatMode.Restart),
        label = "roomClock",
    )
    Canvas(modifier = Modifier.fillMaxSize()) {
        fun px(x: Float) = offX + x * scale
        fun py(y: Float) = offY + y * scale
        fun glow(x: Float, y: Float, r: Float, color: Color, alpha: Float) {
            if (alpha <= 0.01f) return
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(color.copy(alpha = alpha), color.copy(alpha = 0f)),
                    center = Offset(px(x), py(y)),
                    radius = r * scale,
                ),
                radius = r * scale,
                center = Offset(px(x), py(y)),
            )
        }

        // shade under the buttons so they read on any wall
        val shade = when (roomId) {
            "neon" -> Color(0xFF0B0716)
            "cafe" -> Color(0xFF4A3220)
            "night" -> Color(0xFF0B0F24)
            else -> Color(0xFF2A2230)
        }
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(shade.copy(alpha = 0.62f), shade.copy(alpha = 0.40f), shade.copy(alpha = 0f)),
                startY = 0f,
                endY = py(330f),
            ),
            size = Size(size.width, py(330f).coerceAtLeast(1f)),
        )

        when (roomId) {
            "cafe" -> drawFan(clock, ::px, ::py, scale)
            "neon" -> drawNeon(clock, ::glow, ::px, ::py, scale)
        }
    }
}

private fun wave(t: Float, period: Float, phase: Float = 0f): Float =
    0.5f + 0.5f * sin(2f * PI.toFloat() * (t / period + phase))

private fun DrawScope.drawFan(
    t: Float,
    px: (Float) -> Float,
    py: (Float) -> Float,
    scale: Float,
) {
    val cx = 336f
    val cy = 122f
    val spin = t / 5f * 2f * PI.toFloat() // one slow turn every 5 seconds
    // rod from the ceiling
    drawLine(Color(0xFF3A2616), Offset(px(cx), py(0f)), Offset(px(cx), py(cy - 6f)), strokeWidth = 5f * scale, cap = StrokeCap.Round)
    drawLine(Color(0xFF8B5E3C), Offset(px(cx), py(0f)), Offset(px(cx), py(cy - 6f)), strokeWidth = 2.6f * scale, cap = StrokeCap.Round)
    // faint blur disc so the motion reads as a spinning fan
    drawOval(
        Color.White.copy(alpha = 0.07f),
        Offset(px(cx - 66f), py(cy - 15f)),
        Size(132f * scale, 30f * scale),
    )
    val squash = 0.24f
    // blades behind the hub first (sin < 0 means the far side), then the near ones
    val order = (0 until 4).sortedBy { sin(spin + it * PI.toFloat() / 2f) }
    for (k in order) {
        val a = spin + k * PI.toFloat() / 2f
        val ca = cos(a)
        val sa = sin(a)
        fun pt(r: Float, w: Float): Offset {
            // a point r along the blade and w across it, squashed for the tilted view
            val x = r * ca - w * sa
            val y = r * sa + w * ca
            return Offset(px(cx + x), py(cy + y * squash))
        }
        val blade = Path().apply {
            val p1 = pt(13f, -6f)
            val p2 = pt(63f, -8.5f)
            val p3 = pt(63f, 8.5f)
            val p4 = pt(13f, 6f)
            moveTo(p1.x, p1.y)
            lineTo(p2.x, p2.y)
            lineTo(p3.x, p3.y)
            lineTo(p4.x, p4.y)
            close()
        }
        val near = sa >= 0f
        drawPath(blade, if (near) Color(0xFF9A6A44) else Color(0xFF7A5232))
        drawPath(blade, Color(0xFF2E1D10), style = Stroke(width = 1.6f * scale))
    }
    // hub and little light
    drawOval(Color(0xFF2E1D10), Offset(px(cx - 11f), py(cy - 6f)), Size(22f * scale, 13f * scale))
    drawOval(Color(0xFFC9A36B), Offset(px(cx - 8.5f), py(cy - 5f)), Size(17f * scale, 9f * scale))
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFFFFE9B0).copy(alpha = 0.55f), Color(0xFFFFE9B0).copy(alpha = 0f)),
            center = Offset(px(cx), py(cy + 9f)),
            radius = 30f * scale,
        ),
        radius = 30f * scale,
        center = Offset(px(cx), py(cy + 9f)),
    )
    drawOval(Color(0xFFFFF1CC), Offset(px(cx - 6f), py(cy + 3f)), Size(12f * scale, 8f * scale))
}

private fun DrawScope.drawNeon(
    t: Float,
    glow: (Float, Float, Float, Color, Float) -> Unit,
    px: (Float) -> Float,
    py: (Float) -> Float,
    scale: Float,
) {
    val cyan = Color(0xFF3DF5FF)
    val pink = Color(0xFFFF4FD8)
    val yellow = Color(0xFFFFD84A)
    val orange = Color(0xFFFF8A3D)
    val violet = Color(0xFFA06BFF)

    // MEOW ARCADE sign: breathes, and now and then stutters like a real tube
    val ft = t % 10f
    val flick = if (ft in 7.0f..7.12f || ft in 7.25f..7.33f || ft in 7.5f..7.56f) 0.25f else 1f
    val signA = (0.20f + 0.14f * wave(t, 3f)) * flick
    for (i in 0..4) glow(352f + i * 31f, 458f, 52f, cyan, signA)
    glow(350f, 452f, 40f, pink, signA * 0.8f)

    // the three neon cats on the wall
    glow(500f, 490f, 46f, yellow, (0.18f + 0.16f * wave(t, 4f, 0.1f)) * (if (ft in 3.0f..3.08f) 0.3f else 1f))
    glow(458f, 545f, 40f, cyan, 0.16f + 0.16f * wave(t, 5f, 0.35f))
    glow(414f, 556f, 40f, pink, 0.16f + 0.16f * wave(t, 6f, 0.6f))

    // light running along the neon wire at the top of the wall, in both directions
    val run1 = ((t / 6f) % 1f) * (672f + 240f) - 120f
    val run2 = 672f - (((t / 10f) % 1f) * (672f + 240f) - 120f)
    glow(run1, 372f, 95f, pink, 0.42f)
    glow(run2, 380f, 95f, cyan, 0.34f)

    // paper lanterns
    glow(497f, 380f, 62f, orange, 0.20f + 0.10f * wave(t, 4f))
    glow(543f, 428f, 52f, orange, 0.18f + 0.10f * wave(t, 5f, 0.4f))

    // arcade cabinets flicker
    glow(606f, 525f, 48f, violet, 0.20f + 0.14f * wave(t, 2f))
    glow(654f, 498f, 44f, cyan, 0.18f + 0.14f * wave(t, 3f, 0.5f))

    // city lights twinkling in the window
    val dots = listOf(
        Triple(14f, 432f, yellow), Triple(32f, 452f, Color.White), Triple(20f, 478f, pink),
        Triple(38f, 498f, cyan), Triple(12f, 516f, yellow), Triple(30f, 536f, Color.White),
        Triple(44f, 470f, orange), Triple(10f, 458f, cyan),
    )
    for ((i, d) in dots.withIndex()) {
        val a = wave(t, 2f + (i % 3), i * 0.17f)
        drawCircle(d.third.copy(alpha = 0.25f + 0.6f * a), (1.5f + 1.2f * a) * scale, Offset(px(d.first), py(d.second)))
    }

    // glowing circuit lines in the floor
    glow(60f, 1290f, 70f, cyan, 0.10f + 0.20f * wave(t, 6f))
    glow(130f, 1215f, 60f, pink, 0.08f + 0.18f * wave(t, 5f, 0.3f))
    glow(600f, 1295f, 70f, cyan, 0.10f + 0.20f * wave(t, 6f, 0.5f))
    glow(560f, 1190f, 60f, pink, 0.08f + 0.18f * wave(t, 5f, 0.8f))
}

// ------------------------------------------------------------------ beds

private class BedStyle(
    val rim: Color,
    val side: Color,
    val inner: Color,
    val line: Color,
    val neon: Boolean = false,
)

private fun bedStyle(roomId: String): BedStyle = when (roomId) {
    "neon" -> BedStyle(Color(0xFF5A3A93), Color(0xFF2E1D52), Color(0xFF140C28), Color(0xFFC08BFF), neon = true)
    "cafe" -> BedStyle(Color(0xFFF6EEDD), Color(0xFFC9A57A), Color(0xFF8E9A6C), Color(0xFF3B2A1B))
    "night" -> BedStyle(Color(0xFFD9DCF2), Color(0xFF6B72A8), Color(0xFF2A2E57), Color(0xFF13152B))
    else -> BedStyle(Color(0xFFF4EBDD), Color(0xFFB9977F), Color(0xFF6B5546), Color(0xFF3A2A22))
}

/** A round cat bed (cushion rim, dark hollow) drawn to fit the box it is given. */
@Composable
internal fun BedSprite(roomId: String, dim: Boolean, modifier: Modifier = Modifier) {
    val st = bedStyle(roomId)
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val lw = (w * 0.012f).coerceAtLeast(1.5f)
        // soft ground shadow
        drawOval(Color.Black.copy(alpha = 0.20f), Offset(w * 0.03f, h * 0.38f), Size(w * 0.94f, h * 0.62f))
        // cushion side
        drawOval(st.side, Offset(0f, h * 0.22f), Size(w, h * 0.72f))
        drawOval(st.line, Offset(0f, h * 0.22f), Size(w, h * 0.72f), style = Stroke(lw))
        // rim top
        drawOval(st.rim, Offset(0f, h * 0.04f), Size(w, h * 0.74f))
        // fluffy bumps along the rim
        for (i in 0 until 16) {
            val a = i / 16f * 2f * PI.toFloat()
            val bx = w * 0.5f + cos(a) * w * 0.47f
            val by = h * 0.41f + sin(a) * h * 0.355f
            drawCircle(st.rim, h * 0.075f, Offset(bx, by))
        }
        drawOval(st.line, Offset(0f, h * 0.04f), Size(w, h * 0.74f), style = Stroke(lw))
        // hollow
        drawOval(st.inner, Offset(w * 0.13f, h * 0.15f), Size(w * 0.74f, h * 0.50f))
        drawOval(st.line.copy(alpha = 0.6f), Offset(w * 0.13f, h * 0.15f), Size(w * 0.74f, h * 0.50f), style = Stroke(lw * 0.8f))
        drawOval(Color.White.copy(alpha = if (st.neon) 0.06f else 0.12f), Offset(w * 0.2f, h * 0.2f), Size(w * 0.4f, h * 0.14f))
        if (st.neon) {
            drawOval(Color(0xFFB26BFF).copy(alpha = 0.55f), Offset(0f, h * 0.04f), Size(w, h * 0.74f), style = Stroke(lw * 1.8f))
        }
        if (dim) drawOval(Color.Black.copy(alpha = 0.38f), Offset(0f, h * 0.04f), Size(w, h * 0.90f))
    }
}
