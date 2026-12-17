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
import androidx.compose.runtime.remember
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import com.example.game.FloorStyle
import com.example.game.WallStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.graphics.Canvas as GfxCanvas

private const val TAU = 2f * PI.toFloat()
private fun wave(t: Float, period: Float, phase: Float = 0f) = sin((t / period + phase) * TAU)

/** 0..1 position in a loop that repeats every [period] seconds (period must divide 60). */
private fun loop(t: Float, period: Float, offset: Float = 0f): Float {
    val v = (t / period + offset) % 1f
    return if (v < 0f) v + 1f else v
}

private fun renderStatic(wall: WallStyle, floor: FloorStyle): ImageBitmap {
    val s = 1.4f
    val bmp = ImageBitmap((RW * s).toInt(), (RH * s).toInt())
    val canvas = GfxCanvas(bmp)
    CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, canvas, Size(RW * s, RH * s)) {
        scale(s, Offset.Zero) { drawRoomStatic(wall, floor) }
    }
    return bmp
}

/**
 * The whole room behind the cats: the wall and floor (drawn once into a bitmap), then the
 * decorations, the storage crate and the theme's own animation, all in design units mapped onto
 * the screen with [scale] and the offsets.
 */
@Composable
internal fun RoomLayers(
    roomId: String,
    fx: String,
    wall: WallStyle,
    floor: FloorStyle,
    decor: List<String>,
    crateX: Float,
    crateY: Float,
    crateHot: Boolean,
    voidHot: Boolean = false,
    voidOpen: Float = 0f,
    zoom: Float,
    offX: Float,
    offY: Float,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val paintedId = remember(roomId) {
        if (PAINTED_ROOMS) context.resources.getIdentifier("room_$roomId", "drawable", context.packageName) else 0
    }
    val painted = paintedId != 0
    val bitmap by produceState<ImageBitmap?>(null, wall.id, floor.id, paintedId) {
        value = withContext(Dispatchers.Default) {
            if (painted) ImageBitmap.imageResource(context.resources, paintedId) else renderStatic(wall, floor)
        }
    }
    val transition = rememberInfiniteTransition(label = "room")
    val clock by transition.animateFloat(
        initialValue = 0f,
        targetValue = 60f,
        animationSpec = infiniteRepeatable(tween(60_000, easing = LinearEasing), RepeatMode.Restart),
        label = "roomClock",
    )
    val bmp = bitmap
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(Color(wall.c1).copy(alpha = 1f))
        if (bmp != null) {
            drawImage(
                image = bmp,
                srcSize = IntSize(bmp.width, bmp.height),
                dstOffset = IntOffset(offX.toInt(), offY.toInt()),
                dstSize = IntSize((RW * zoom).toInt() + 1, (RH * zoom).toInt() + 1),
                filterQuality = FilterQuality.Medium,
            )
        }
        translate(offX, offY) {
            scale(zoom, Offset.Zero) {
                val t = clock
                // far to near: wall item, floor items, crate, then the weather of the room
                if (!painted) {
                    drawDecorSlot(decor.getOrElse(2) { "" }, 2, t, roomId)
                    drawDecorSlot(decor.getOrElse(0) { "" }, 0, t, roomId)
                    drawDecorSlot(decor.getOrElse(1) { "" }, 1, t, roomId)
                    drawCrate(crateX, crateY, crateHot, t)
                } else {
                    drawVoidFlap(t, voidHot, voidOpen)
                }
                if (painted && crateHot) {
                    // the painted carrier is the drop target: ring it in gold while a cat is dragged over it
                    val pulse = 0.5f + 0.5f * wave(t, 1f)
                    drawOval(Color(0xFFF5C947), Offset(crateX - 110f, crateY - 120f), Size(220f, 150f), 0.5f + 0.4f * pulse, Stroke(5f))
                }
                drawFx(fx, t)
            }
        }
    }
}

private fun DrawScope.drawDecorSlot(id: String, slot: Int, t: Float, theme: String) {
    val x = when (slot) { 0 -> DECOR_LEFT_X; 1 -> DECOR_RIGHT_X; else -> DECOR_WALL_X }
    val y = when (slot) { 0 -> DECOR_FLOOR_Y; 1 -> DECOR_FLOOR_Y + 10f; else -> DECOR_WALL_Y }
    if (id.isEmpty()) {
        // an empty spot: a dashed hint that it can be filled
        val cy = if (slot == 2) y else y - 40f
        drawCircle(Color.White, 34f, Offset(x, cy), 0.28f, Stroke(3f))
        drawLine(Color.White, Offset(x - 12f, cy), Offset(x + 12f, cy), 4f, StrokeCap.Round, null, 0.5f)
        drawLine(Color.White, Offset(x, cy - 12f), Offset(x, cy + 12f), 4f, StrokeCap.Round, null, 0.5f)
    } else {
        drawDecor(id, x, y, t, theme)
    }
}

// ------------------------------------------------------------------------ the room animations

private fun DrawScope.drawFx(fx: String, t: Float) {
    when (fx) {
        "dust" -> fxDust(t)
        "pollen" -> fxMotes(t, Color(0xFFE8F5A0), Color(0xFF9BD67A), 26, up = false)
        "bubbles" -> fxBubbles(t, 16)
        "lanterns" -> fxLanterns(t)
        "caustics" -> { fxCaustics(t); fxBubbles(t, 10) }
        "rays" -> fxRays(t)
        "stars" -> fxStars(t)
        "neon" -> fxNeon(t)
        "frost" -> fxGlints(t, Color(0xFFD8F2FF), 26)
        "petals" -> fxFalling(t, Color(0xFFFFB7C9), Color(0xFFFF8FB0), 22)
        "fireflies" -> fxFireflies(t, 16)
        "leaves" -> fxFalling(t, Color(0xFFE2761B), Color(0xFFB5381F), 22)
        "bats" -> fxBats(t)
        "xmas" -> { fxGlints(t, Color(0xFFFFE9A8), 22); fxBokeh(t) }
        "hearts" -> fxHearts(t)
    }
}

private fun DrawScope.fxDust(t: Float) {
    // light falling through the hole in the wall
    val shaft = Path().apply { moveTo(232f, 204f); lineTo(280f, 196f); lineTo(470f, 700f); lineTo(300f, 720f); close() }
    drawPath(shaft, Color(0xFFFFE6B0), 0.07f + 0.02f * wave(t, 10f))
    val shaft2 = Path().apply { moveTo(214f, 228f); lineTo(236f, 224f); lineTo(330f, 700f); lineTo(250f, 712f); close() }
    drawPath(shaft2, Color(0xFFFFF2D0), 0.06f)
    for (i in 0 until 36) {
        val p = loop(t, if (i % 2 == 0) 30f else 60f, noise(i, 1))
        val x = 230f + noise(i, 2) * 230f + p * 90f * (if (i % 3 == 0) -1f else 1f) + wave(t, 12f, noise(i, 3)) * 10f
        val y = 210f + noise(i, 4) * 480f + wave(t, 10f, noise(i, 5)) * 14f
        val a = (0.25f + 0.5f * noise(i, 6)) * (0.5f + 0.5f * wave(t, 6f, noise(i, 7)))
        drawCircle(Color(0xFFFFEFC8), 1.4f + noise(i, 8) * 1.8f, Offset(x, y), a)
    }
    // a bare bulb swinging slightly on its cord, now and then flickering
    val sw = wave(t, 6f) * 5f
    val flick = if (wave(t, 15f) > 0.96f) 0.35f else 1f
    drawLine(Color(0xFF1E1812), Offset(560f + sw * 0.2f, -20f), Offset(560f + sw, 128f), 3f, StrokeCap.Round, null, 1f)
    glow(560f + sw, 150f, 150f, Color(0xFFFFD27A), 0.30f * flick)
    drawCircle(Color(0xFFFFF0B8), 12f, Offset(560f + sw, 142f), flick)
}

private fun DrawScope.fxMotes(t: Float, a: Color, b: Color, n: Int, up: Boolean) {
    for (i in 0 until n) {
        val p = loop(t, if (i % 3 == 0) 20f else 30f, noise(i, 11))
        val x = noise(i, 12) * RW + wave(t, 10f, noise(i, 13)) * 24f
        val y = if (up) RH * (1.05f - p * 1.1f) else RH * (p * 1.1f - 0.05f) * 0.8f
        val fade = sin(p * PI.toFloat())
        drawCircle(if (i % 2 == 0) a else b, 2f + noise(i, 14) * 2.4f, Offset(x, y), 0.65f * fade)
    }
}

private fun DrawScope.fxBubbles(t: Float, n: Int) {
    for (i in 0 until n) {
        val p = loop(t, if (i % 2 == 0) 20f else 30f, noise(i, 21))
        val r = 8f + noise(i, 22) * 22f
        val x = noise(i, 23) * RW + wave(t, 6f, noise(i, 24)) * 16f
        val y = RH * (1.02f - p * 1.08f)
        val a = 0.55f * sin(p * PI.toFloat())
        drawCircle(Color(0xFFBFEFFF), r, Offset(x, y), a * 0.35f)
        drawCircle(Color.White, r, Offset(x, y), a, Stroke(2f))
        drawCircle(Color.White, r * 0.22f, Offset(x - r * 0.4f, y - r * 0.4f), a)
    }
}

private fun DrawScope.fxLanterns(t: Float) {
    for (i in 0 until 3) {
        val x = when (i) { 0 -> 70f; 1 -> 602f; else -> 336f }
        val top = if (i == 2) 60f else -20f
        val len = if (i == 2) 40f else 250f
        val sw = wave(t, 6f, i * 0.31f) * 6f
        val lx = x + sw; val ly = top + len
        drawLine(Color(0xFF2B2018), Offset(x, top), Offset(lx, ly), 2.5f, StrokeCap.Round, null, 1f)
        if (i == 2) continue
        glow(lx, ly + 36f, 120f, Color(0xFFFFC46A), 0.28f + 0.05f * wave(t, 4f, i * 0.2f))
        drawOval(Color(0xFFE8503A), Offset(lx - 26f, ly), Size(52f, 74f))
        drawOval(Color(0xFFFFB05A), Offset(lx - 20f, ly + 8f), Size(40f, 58f), 0.8f)
        for (k in 1..3) drawLine(Color(0xFF7A2418), Offset(lx - 26f + k * 13f, ly + 2f), Offset(lx - 26f + k * 13f, ly + 72f), 1.4f, StrokeCap.Round, null, 0.35f)
        drawLine(Color(0xFF3B2418), Offset(lx - 14f, ly), Offset(lx + 14f, ly), 6f, StrokeCap.Round, null, 1f)
        drawLine(Color(0xFF3B2418), Offset(lx - 14f, ly + 74f), Offset(lx + 14f, ly + 74f), 6f, StrokeCap.Round, null, 1f)
        drawLine(Color(0xFFE8503A), Offset(lx, ly + 76f), Offset(lx, ly + 100f + sw), 2f, StrokeCap.Round, null, 1f)
    }
    fxMotes(t, Color(0xFFFFD98A), Color(0xFFFFB05A), 14, up = true)
}

private fun DrawScope.fxCaustics(t: Float) {
    // slow ribbons of light rippling over floor and wall
    for (i in 0 until 9) {
        val y0 = 640f + i * 86f
        val path = Path()
        path.moveTo(-20f, y0)
        var x = -20f
        while (x < RW + 40f) {
            val ph = (x / 120f) + t / 6f * (1f + (i % 2)) + i * 0.4f
            path.lineTo(x + 24f, y0 + sin(ph * TAU / 2f) * 12f)
            x += 24f
        }
        drawPath(path, Color(0xFFD8F6FF), 0.10f + 0.04f * wave(t, 6f, i * 0.2f), Stroke(7f))
        drawPath(path, Color.White, 0.10f, Stroke(2f))
    }
    for (i in 0 until 6) {
        val y0 = 80f + i * 90f
        val path = Path()
        path.moveTo(-20f, y0)
        var x = -20f
        while (x < RW + 40f) {
            val ph = (x / 140f) + t / 10f + i * 0.5f
            path.lineTo(x + 28f, y0 + sin(ph * TAU) * 9f)
            x += 28f
        }
        drawPath(path, Color.White, 0.07f, Stroke(3f))
    }
}

private fun DrawScope.fxRays(t: Float) {
    for (i in 0 until 4) {
        val sweep = wave(t, 30f, i * 0.12f) * 46f
        val x0 = 40f + i * 120f + sweep
        val ray = Path().apply { moveTo(x0, -20f); lineTo(x0 + 70f, -20f); lineTo(x0 + 330f + sweep, 1000f); lineTo(x0 + 120f + sweep, 1000f); close() }
        drawPath(ray, Color(0xFFFFC27A), 0.07f + 0.04f * wave(t, 12f, i * 0.25f))
    }
    fxMotes(t, Color(0xFFFFD9A0), Color(0xFFFFB878), 22, up = true)
}

private fun DrawScope.fxStars(t: Float) {
    // a shooting star every 20 s
    val p = (t % 20f) / 20f
    if (p < 0.07f) {
        val q = p / 0.07f
        val sx = 560f - q * 380f; val sy = 40f + q * 180f
        drawLine(Color.White, Offset(sx, sy), Offset(sx + 70f, sy - 32f), 3f, StrokeCap.Round, null, 0.9f * (1f - q))
        glow(sx, sy, 26f, Color(0xFFBFD4FF), 0.9f * (1f - q))
    }
    fxFireflies(t, 12)
    // moon light on the floor
}

private fun DrawScope.fxNeon(t: Float) {
    // a scan line slowly sweeps down the wall, floor traces pulse
    val p = loop(t, 6f)
    val y = -40f + p * (WALL_BOTTOM + 40f)
    drawRect(Color(0xFF3DE1FF), Offset(-20f, y - 8f), Size(RW + 40f, 16f), 0.06f)
    drawLine(Color(0xFF3DE1FF), Offset(-20f, y), Offset(RW + 20f, y), 2f, StrokeCap.Butt, null, 0.35f)
    val pulse = 0.5f + 0.5f * wave(t, 4f)
    // data sparks running along the floor lines
    for (i in 0 until 8) {
        val q = loop(t, if (i % 2 == 0) 10f else 12f, noise(i, 31))
        val yy = WALL_BOTTOM + 90f + noise(i, 32) * 600f
        val x = -20f + q * (RW + 40f)
        glow(x, yy, 18f, Color(0xFF3DE1FF), 0.8f)
    }
}

private fun DrawScope.fxGlints(t: Float, c: Color, n: Int) {
    for (i in 0 until n) {
        val x = noise(i, 41) * RW; val y = 80f + noise(i, 42) * (RH - 160f)
        val a = (0.5f + 0.5f * wave(t, 3f + (i % 3), noise(i, 43))).let { it * it }
        val r = 5f + noise(i, 44) * 9f
        drawLine(c, Offset(x - r, y), Offset(x + r, y), 2f, StrokeCap.Round, null, a)
        drawLine(c, Offset(x, y - r), Offset(x, y + r), 2f, StrokeCap.Round, null, a)
        drawCircle(c, r * 0.35f, Offset(x, y), a)
    }
}

private fun DrawScope.fxFalling(t: Float, a: Color, b: Color, n: Int) {
    for (i in 0 until n) {
        val p = loop(t, if (i % 2 == 0) 20f else 30f, noise(i, 51))
        val x = noise(i, 52) * RW + wave(t, 6f, noise(i, 53)) * 36f + p * 40f
        val y = RH * (p * 1.1f - 0.05f)
        val r = 6f + noise(i, 54) * 6f
        rotate(p * 360f * 2f, Offset(x, y)) {
            drawOval(if (i % 2 == 0) a else b, Offset(x - r * 1.5f, y - r * 0.7f), Size(r * 3f, r * 1.4f), 0.9f)
        }
    }
}

private fun DrawScope.fxFireflies(t: Float, n: Int) {
    for (i in 0 until n) {
        val cx = noise(i, 61) * RW; val cy = 200f + noise(i, 62) * (RH - 300f)
        val x = cx + sin((t / 30f * 2f + noise(i, 63)) * TAU) * 40f
        val y = cy + cos((t / 20f * 3f + noise(i, 64)) * TAU) * 30f
        val a = (0.5f + 0.5f * wave(t, 4f, noise(i, 65)))
        glow(x, y, 26f, Color(0xFFFFF08A), a * 0.9f)
        drawCircle(Color(0xFFFFFBD0), 2.6f, Offset(x, y), a)
    }
}

private fun DrawScope.fxBats(t: Float) {
    for (i in 0 until 3) {
        val p = loop(t, if (i == 0) 15f else 20f, i * 0.33f)
        val x = -60f + p * (RW + 120f)
        val y = 150f + i * 120f + sin((p * 3f + i) * TAU) * 40f
        val flap = sin(t * 14f + i) * 12f
        val wing = Path().apply {
            moveTo(x, y)
            quadraticTo(x - 20f, y - 22f + flap, x - 44f, y - 4f)
            quadraticTo(x - 22f, y + 2f, x, y + 10f)
            quadraticTo(x + 22f, y + 2f, x + 44f, y - 4f)
            quadraticTo(x + 20f, y - 22f + flap, x, y)
            close()
        }
        drawPath(wing, Color(0xFF110C16), 0.95f)
        drawCircle(Color(0xFFFF4D4D), 1.6f, Offset(x - 3f, y + 1f), 0.9f)
        drawCircle(Color(0xFFFF4D4D), 1.6f, Offset(x + 3f, y + 1f), 0.9f)
    }
    // candle light flickering low in the corners and a bit of drifting fog
    for (i in 0 until 2) {
        val x = if (i == 0) 70f else 602f
        glow(x, 700f, 150f, Color(0xFFFF9B3D), 0.16f + 0.08f * wave(t, 1f + i, i * 0.3f))
    }
    for (i in 0 until 5) {
        val p = loop(t, 30f, noise(i, 71))
        drawOval(Color(0xFFC9B8E8), Offset(-200f + p * (RW + 400f), 1180f + i * 36f), Size(300f, 60f), 0.07f)
    }
}

private fun DrawScope.fxBokeh(t: Float) {
    for (i in 0 until 8) {
        val x = noise(i, 81) * RW; val y = 100f + noise(i, 82) * 500f
        val a = 0.25f + 0.25f * wave(t, 6f, noise(i, 83))
        glow(x, y, 40f + noise(i, 84) * 30f, if (i % 2 == 0) Color(0xFFFFD166) else Color(0xFFFF6B6B), a)
    }
}

private fun DrawScope.fxHearts(t: Float) {
    for (i in 0 until 14) {
        val p = loop(t, if (i % 2 == 0) 20f else 30f, noise(i, 91))
        val x = noise(i, 92) * RW + wave(t, 6f, noise(i, 93)) * 20f
        val y = RH * (1.05f - p * 1.1f)
        val r = 8f + noise(i, 94) * 8f
        val hp = Path().apply {
            moveTo(x, y + r * 0.9f)
            cubicTo(x - r * 1.5f, y - r * 0.1f, x - r * 0.6f, y - r * 1.2f, x, y - r * 0.4f)
            cubicTo(x + r * 0.6f, y - r * 1.2f, x + r * 1.5f, y - r * 0.1f, x, y + r * 0.9f)
            close()
        }
        drawPath(hp, Color(0xFFFF6B8B), 0.75f * sin(p * PI.toFloat()))
    }
}

// ------------------------------------------------------------------ beds

/** A square cat bed seen in perspective: cream rim with brown dots, brown mat. Locked beds are grey with a lock. */
@Composable
internal fun BedSprite(roomId: String, dim: Boolean, level: Int = 0, modifier: Modifier = Modifier) {
    val neon = roomId == "neon"
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val lw = (w * 0.012f).coerceAtLeast(1.5f)
        fun diamond(x0: Float, y0: Float, x1: Float, y1: Float, yOff: Float = 0f) = Path().apply {
            moveTo((x0 + x1) / 2f, y0 + yOff)
            lineTo(x1, (y0 + y1) / 2f + yOff)
            lineTo((x0 + x1) / 2f, y1 + yOff)
            lineTo(x0, (y0 + y1) / 2f + yOff)
            close()
        }
        val rimC = if (dim) Color(0xFFB8B8BC) else if (neon) Color(0xFF4B2F80) else Color(0xFFF4E9D3)
        val sideC = if (dim) Color(0xFF8E8E93) else if (neon) Color(0xFF2A1A4D) else Color(0xFFD9C6A3)
        val matC = if (dim) Color(0xFF9D9DA2) else if (neon) Color(0xFF140C28) else Color(0xFF8A5E3F)
        val lineC = if (dim) Color(0xFF5E5E63) else if (neon) Color(0xFFC08BFF) else Color(0xFF5B3A26)
        // shadow
        drawPath(diamond(w * 0.02f, h * 0.10f, w * 0.98f, h * 0.98f, h * 0.02f), Color.Black.copy(alpha = 0.18f))
        // thickness
        drawPath(diamond(0f, 0.04f * h, w, 0.90f * h, h * 0.07f), sideC)
        drawPath(diamond(0f, 0.04f * h, w, 0.90f * h, h * 0.07f), lineC, style = Stroke(lw))
        // rim
        val rim = diamond(0f, 0.04f * h, w, 0.90f * h)
        drawPath(rim, rimC)
        // dots along the rim
        if (!dim) {
            val dotC = if (neon) Color(0xFFC08BFF) else Color(0xFF8A5E3F)
            // dots on the rim, midway between the outer and inner diamond edges
            val ox = w * 0.5f; val oy = h * 0.47f
            val corners = listOf(
                Offset(ox, h * 0.10f), Offset(w * 0.93f, oy), Offset(ox, h * 0.84f), Offset(w * 0.07f, oy),
            )
            for (k in 0 until 4) {
                val p0 = corners[k]; val p1 = corners[(k + 1) % 4]
                for (i in 0 until 4) {
                    val f = (i + 0.5f) / 4f
                    drawCircle(dotC, w * 0.016f, Offset(p0.x + (p1.x - p0.x) * f, p0.y + (p1.y - p0.y) * f))
                }
            }
        }
        // mat
        drawPath(diamond(w * 0.14f, h * 0.17f, w * 0.86f, h * 0.77f), matC)
        drawPath(diamond(w * 0.14f, h * 0.17f, w * 0.86f, h * 0.77f), lineC.copy(alpha = 0.6f), style = Stroke(lw * 0.8f))
        drawPath(rim, lineC, style = Stroke(lw))
        if (dim) {
            // padlock
            val cx = w / 2f
            val cy = h * 0.47f
            val r = w * 0.06f
            drawRoundRect(Color(0xFF4A4A50), Offset(cx - r, cy - r * 0.2f), Size(r * 2f, r * 1.6f), androidx.compose.ui.geometry.CornerRadius(r * 0.3f))
            drawArc(Color(0xFF4A4A50), 180f, 180f, false, Offset(cx - r * 0.65f, cy - r * 1.3f), Size(r * 1.3f, r * 1.4f), style = Stroke(r * 0.35f))
        }
    }
}


/** The cat flap is The Void: the painted flap swings up as a cat comes near and shows a swirling hole. */
private fun DrawScope.drawVoidFlap(t: Float, hot: Boolean, open: Float) {
    if (open <= 0.01f) return
    val cx = VOID_U * RW
    val cy = VOID_V * RH
    val w = 54f
    val h = 42f
    val top = cy - h / 2f
    val vh = h * open
    // the hole grows from the top as the flap lifts
    drawRoundRect(Color(0xFF1A0B2E), Offset(cx - w / 2f, top), Size(w, vh), androidx.compose.ui.geometry.CornerRadius(5f))
    val spin = (t / 10f) * 360f
    val ccy = top + vh / 2f
    for (i in 0 until 4) {
        val r = (18f - i * 4f) * open
        drawArc(
            color = Color(0xFFB36BFF).copy(alpha = (0.35f + 0.15f * i) * open),
            startAngle = spin * (1f + i * 0.4f) + i * 70f,
            sweepAngle = 250f,
            useCenter = false,
            topLeft = Offset(cx - r, ccy - r * 0.78f),
            size = Size(r * 2f, r * 1.56f),
            style = Stroke(2.4f, cap = StrokeCap.Round),
        )
    }
    drawCircle(Color.Black, 3.5f * open, Offset(cx, ccy))
    // the lifted flap: a thin wooden strip hinged at the top
    val flapH = h * (1f - open) * 0.5f + 5f
    drawRoundRect(
        Color(0xFF8A5A3A).copy(alpha = 0.95f), Offset(cx - w / 2f - 2f, top - flapH + 3f), Size(w + 4f, flapH),
        androidx.compose.ui.geometry.CornerRadius(3f),
    )
    if (hot) {
        val pulse = 0.5f + 0.5f * wave(t, 1f)
        drawRoundRect(
            Color(0xFFD9A6FF), Offset(cx - w / 2f - 6f, top - 6f), Size(w + 12f, vh + 12f),
            androidx.compose.ui.geometry.CornerRadius(9f), Stroke(4f), 0.5f + 0.5f * pulse,
        )
    }
}
