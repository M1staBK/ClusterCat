package com.example.ui.screens

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

// Decorations, drawn in room design units (see RoomScene). Floor decorations stand with their feet
// on (cx, baseY); the wall decoration is centred on (cx, cy). [t] is a clock in seconds that wraps
// at 60, so every period used here divides 60 evenly and nothing jumps when it wraps.

internal const val DECOR_LEFT_X = 118f
internal const val DECOR_RIGHT_X = 556f
internal const val DECOR_FLOOR_Y = 712f
internal const val DECOR_WALL_X = 336f
internal const val DECOR_WALL_Y = 330f

private const val TAU = 2f * PI.toFloat()

private fun wave(t: Float, period: Float, phase: Float = 0f) = sin((t / period + phase) * TAU)

private fun DrawScope.rrect(x: Float, y: Float, w: Float, h: Float, r: Float, c: Color, a: Float = 1f) =
    drawRoundRect(color = c, topLeft = Offset(x, y), size = Size(w, h), cornerRadius = CornerRadius(r), alpha = a)

private fun DrawScope.rrectLine(x: Float, y: Float, w: Float, h: Float, r: Float, c: Color, sw: Float, a: Float = 1f) =
    drawRoundRect(c, Offset(x, y), Size(w, h), CornerRadius(r), Stroke(sw), a)

private fun DrawScope.line(x0: Float, y0: Float, x1: Float, y1: Float, c: Color, w: Float, a: Float = 1f) =
    drawLine(c, Offset(x0, y0), Offset(x1, y1), w, StrokeCap.Round, null, a)

/** Draws the decoration [id]. [floorX]/[floorY] for floor items; wall items use the same two numbers as their centre. */
internal fun DrawScope.drawDecor(id: String, x: Float, y: Float, t: Float, theme: String) {
    when (id) {
        "box" -> decBox(x, y)
        "lamp" -> decLamp(x, y, t)
        "yarnbasket" -> decYarn(x, y, t)
        "scratch" -> decScratch(x, y, t)
        "cattree" -> decTree(x, y)
        "arcade" -> decArcade(x, y, t)
        "jukebox" -> decJuke(x, y, t)
        "tank" -> decTank(x, y, t)
        "plant" -> decPlant(x, y, t)
        "bookshelf" -> decShelf(x, y)
        "fan" -> decFan(x, y, t)
        "window" -> decWindow(x, y, t, theme)
        "frame" -> decFrame(x, y)
        "clock" -> decClock(x, y, t)
        "lights" -> decLights(y, t)
        "neonsign" -> decNeon(x, y, t)
    }
}

// ---------------------------------------------------------------------------------- floor items

private fun DrawScope.decBox(x: Float, y: Float) {
    softShadow(x, y + 4f, 92f, 16f, 0.4f)
    val w = 150f; val h = 104f
    val c = Color(0xFFC59A62)
    // back flaps
    rrect(x - w / 2f - 6f, y - h - 22f, 40f, 30f, 4f, c.darker(0.25f))
    rrect(x + w / 2f - 34f, y - h - 20f, 40f, 28f, 4f, c.darker(0.2f))
    vGrad(x - w / 2f, y - h, w, h, c.lighter(0.1f), c.darker(0.18f))
    hGrad(x - w / 2f, y - h, w, h, Color.Transparent, Color.Black.copy(alpha = 0.16f))
    // corrugation
    for (i in 1 until 9) line(x - w / 2f + 4f, y - h + i * 11.5f, x + w / 2f - 4f, y - h + i * 11.5f, Color.Black, 1.2f, 0.08f)
    // a cat-sized door
    val door = Path().apply {
        moveTo(x - 30f, y); lineTo(x - 30f, y - 46f)
        quadraticTo(x - 30f, y - 76f, x, y - 76f); quadraticTo(x + 30f, y - 76f, x + 30f, y - 46f); lineTo(x + 30f, y); close()
    }
    drawPath(door, Color(0xFF241812))
    clipPath(door) { glow(x, y - 20f, 50f, Color(0xFF5C4430), 0.7f) }
    drawPath(door, c.darker(0.4f), 1f, Stroke(3f))
    // tape and label
    fillRect(x - w / 2f, y - h + 6f, w, 12f, Color(0xFFE8D4A8), 0.55f)
    rrect(x + 34f, y - 54f, 36f, 24f, 3f, Color.White, 0.85f)
    line(x + 39f, y - 46f, x + 64f, y - 46f, Color(0xFFB0A090), 2f)
    line(x + 39f, y - 38f, x + 58f, y - 38f, Color(0xFFB0A090), 2f)
    // front flaps
    rrect(x - w / 2f, y - h - 4f, 54f, 13f, 3f, c.lighter(0.16f))
    rrect(x + w / 2f - 54f, y - h - 4f, 54f, 13f, 3f, c.lighter(0.1f))
}

private fun DrawScope.decLamp(x: Float, y: Float, t: Float) {
    softShadow(x, y + 3f, 44f, 10f, 0.4f)
    val pulse = 0.9f + 0.1f * wave(t, 6f)
    glow(x, y - 190f, 150f, Color(0xFFFFD27A), 0.38f * pulse)
    // the lit cone on the wall behind
    val cone = Path().apply { moveTo(x - 34f, y - 168f); lineTo(x - 90f, y - 330f); lineTo(x + 90f, y - 330f); lineTo(x + 34f, y - 168f); close() }
    drawPath(cone, Brush.verticalGradient(listOf(Color(0xFFFFE6A0).copy(alpha = 0.0f), Color(0xFFFFE6A0).copy(alpha = 0.16f * pulse)), y - 330f, y - 168f))
    drawOval(Color(0xFF3A3430), Offset(x - 32f, y - 14f), Size(64f, 18f))
    drawOval(Color(0xFF5A524A), Offset(x - 30f, y - 17f), Size(60f, 14f))
    fillRect(x - 4f, y - 175f, 8f, 168f, Color(0xFF4A4038))
    fillRect(x - 4f, y - 175f, 3f, 168f, Color.White, 0.2f)
    val shade = Path().apply { moveTo(x - 30f, y - 168f); lineTo(x - 52f, y - 214f); lineTo(x + 52f, y - 214f); lineTo(x + 30f, y - 168f); close() }
    drawPath(shade, Brush.horizontalGradient(listOf(Color(0xFFE9B96E), Color(0xFFFFE6A8), Color(0xFFD9A25A)), x - 52f, x + 52f))
    drawOval(Color(0xFFFFF4CC), Offset(x - 30f, y - 174f), Size(60f, 12f), 0.9f)
    drawPath(shade, Color.Black, 0.25f, Stroke(2f))
}

private fun DrawScope.decYarn(x: Float, y: Float, t: Float) {
    softShadow(x, y + 3f, 82f, 14f, 0.38f)
    val basket = Path().apply {
        moveTo(x - 76f, y - 54f); lineTo(x - 62f, y - 4f); quadraticTo(x, y + 8f, x + 62f, y - 4f); lineTo(x + 76f, y - 54f); close()
    }
    drawPath(basket, Brush.horizontalGradient(listOf(Color(0xFFB07C45), Color(0xFFD9A468), Color(0xFF9A6A38)), x - 76f, x + 76f))
    clipPath(basket) {
        for (i in 0 until 6) line(x - 80f, y - 48f + i * 9f, x + 80f, y - 48f + i * 9f + 2f, Color.Black, 2f, 0.18f)
        for (i in -6..6) line(x + i * 12f, y - 54f, x + i * 10f, y, Color(0xFF7A5028), 1.6f, 0.28f)
    }
    // yarn balls peeking out
    val colors = listOf(Color(0xFFF0668F), Color(0xFF5DC4D9), Color(0xFFF5C947))
    val bob = wave(t, 4f) * 2f
    for ((i, c) in colors.withIndex()) {
        val bx = x - 40f + i * 40f; val by = y - 66f - (if (i == 1) 14f else 0f) + bob * (if (i == 1) 1f else 0f)
        drawCircle(c, 24f, Offset(bx, by))
        drawCircle(Color.White, 8f, Offset(bx - 8f, by - 9f), 0.28f)
        for (k in -2..2) drawLine(c.darker(0.25f), Offset(bx - 20f, by + k * 7f), Offset(bx + 20f, by + k * 7f - 6f), 1.4f, StrokeCap.Round, null, 0.6f)
        drawCircle(Color.Black, 24f, Offset(bx, by), 0.14f, Stroke(2f))
    }
    // a loose thread
    val thread = Path().apply { moveTo(x + 34f, y - 52f); quadraticTo(x + 90f, y - 20f, x + 128f, y - 6f + wave(t, 5f) * 3f) }
    drawPath(thread, colors[1], 1f, Stroke(3f, cap = StrokeCap.Round))
    drawOval(Color(0xFF7A5028), Offset(x - 78f, y - 62f), Size(156f, 16f))
    drawOval(Color(0xFFD9A468), Offset(x - 78f, y - 64f), Size(156f, 12f), 0.9f)
}

private fun DrawScope.decScratch(x: Float, y: Float, t: Float) {
    softShadow(x, y + 4f, 62f, 12f, 0.4f)
    rrect(x - 56f, y - 16f, 112f, 18f, 5f, Color(0xFF8C6A46))
    fillRect(x - 56f, y - 16f, 112f, 4f, Color.White, 0.18f)
    val postTop = y - 176f
    hGrad(x - 17f, postTop, 34f, 160f, Color(0xFFC8AC7C), Color(0xFFA48858))
    for (i in 0 until 22) line(x - 17f, postTop + 4f + i * 7.2f, x + 17f, postTop + 8f + i * 7.2f, Color(0xFF6B5532), 1.8f, 0.55f)
    rrect(x - 40f, postTop - 12f, 80f, 16f, 6f, Color(0xFFA36A45))
    fillRect(x - 40f, postTop - 12f, 80f, 4f, Color.White, 0.2f)
    // a toy on a string swaying
    val sway = wave(t, 3f) * 10f
    val tx = x + 40f + sway * 0.3f
    line(x + 28f, postTop - 4f, tx, postTop + 54f, Color(0xFFE8E0D0), 1.6f)
    drawCircle(Color(0xFFF0668F), 8f, Offset(tx, postTop + 58f))
    drawCircle(Color.White, 2.6f, Offset(tx - 3f, postTop + 55f), 0.6f)
}

private fun DrawScope.decTree(x: Float, y: Float) {
    softShadow(x, y + 4f, 86f, 15f, 0.42f)
    val wood = Color(0xFF9A6C43)
    val fur = Color(0xFFD9C9B0)
    rrect(x - 72f, y - 20f, 144f, 22f, 7f, fur.darker(0.15f))
    fillRect(x - 70f, y - 18f, 140f, 5f, Color.White, 0.25f)
    // lower post wrapped in rope
    hGrad(x - 14f, y - 120f, 28f, 100f, Color(0xFFC8AC7C), Color(0xFFA48858))
    for (i in 0 until 14) line(x - 14f, y - 118f + i * 7.2f, x + 14f, y - 114f + i * 7.2f, Color(0xFF6B5532), 1.7f, 0.5f)
    // house box with a round door
    rrect(x - 60f, y - 210f, 120f, 92f, 8f, fur)
    hGrad(x - 60f, y - 210f, 120f, 92f, Color.White.copy(alpha = 0.12f), Color.Black.copy(alpha = 0.18f))
    drawCircle(Color(0xFF2A2018), 28f, Offset(x - 8f, y - 160f))
    glow(x - 8f, y - 150f, 30f, Color(0xFF6A5238), 0.6f)
    drawCircle(fur.darker(0.35f), 28f, Offset(x - 8f, y - 160f), 1f, Stroke(3f))
    // roof bed
    rrect(x - 64f, y - 226f, 128f, 22f, 10f, wood)
    rrect(x - 56f, y - 233f, 112f, 14f, 7f, Color(0xFFE9A0B2))
    fillRect(x - 54f, y - 232f, 108f, 3f, Color.White, 0.3f)
    // fur flecks
    for (i in 0 until 26) {
        val fx = x - 56f + noise(i, 1, 77) * 112f; val fy = y - 208f + noise(i, 2, 77) * 88f
        line(fx, fy, fx + 3f, fy - 5f, Color.White, 1.4f, 0.35f)
    }
}

private fun DrawScope.decArcade(x: Float, y: Float, t: Float) {
    softShadow(x, y + 4f, 70f, 13f, 0.45f)
    val body = Color(0xFF2B2F6B)
    val neon = Color(0xFFFF3FA4)
    val cyan = Color(0xFF3DE1FF)
    glow(x, y - 100f, 120f, neon, 0.14f + 0.04f * wave(t, 4f))
    val shape = Path().apply {
        moveTo(x - 56f, y); lineTo(x - 56f, y - 170f); lineTo(x - 44f, y - 212f); lineTo(x + 44f, y - 212f); lineTo(x + 56f, y - 170f); lineTo(x + 56f, y); close()
    }
    drawPath(shape, Brush.horizontalGradient(listOf(body.lighter(0.12f), body, body.darker(0.35f)), x - 56f, x + 56f))
    drawPath(shape, Color.Black, 0.3f, Stroke(3f))
    line(x - 56f, y - 170f, x - 44f, y - 212f, neon, 3f, 0.95f)
    line(x + 56f, y - 170f, x + 44f, y - 212f, neon, 3f, 0.95f)
    // marquee
    rrect(x - 44f, y - 204f, 88f, 20f, 3f, Color(0xFF14143A))
    for (i in 0 until 7) fillRect(x - 36f + i * 11f, y - 198f, 7f, 8f, if ((i + (t * 2f).toInt()) % 2 == 0) neon else cyan, 0.95f)
    // screen
    rrect(x - 42f, y - 176f, 84f, 66f, 6f, Color(0xFF0A0A1F))
    clipPath(Path().apply { moveTo(x - 40f, y - 174f); lineTo(x + 40f, y - 174f); lineTo(x + 40f, y - 112f); lineTo(x - 40f, y - 112f); close() }) {
        glow(x, y - 142f, 60f, cyan, 0.30f)
        // a tiny game: a ball bouncing between two paddles
        val bx = x + wave(t, 2f) * 28f; val by = y - 142f + wave(t, 1f) * 18f
        drawCircle(Color.White, 4f, Offset(bx, by))
        fillRect(x - 36f, y - 150f + wave(t, 2f, 0.1f) * 12f, 4f, 24f, cyan)
        fillRect(x + 32f, y - 150f - wave(t, 2f, 0.1f) * 12f, 4f, 24f, neon)
        for (i in 0 until 4) fillRect(x - 34f + i * 18f, y - 170f, 12f, 5f, if ((i + (t).toInt()) % 3 == 0) Color(0xFFF5C947) else Color(0xFF7B4DFF), 0.9f)
    }
    // control panel
    val panel = Path().apply { moveTo(x - 52f, y - 98f); lineTo(x + 52f, y - 98f); lineTo(x + 56f, y - 76f); lineTo(x - 56f, y - 76f); close() }
    drawPath(panel, body.darker(0.3f))
    line(x - 26f, y - 94f, x - 26f, y - 82f, Color(0xFFE0E0E0), 4f)
    drawCircle(Color(0xFFFF4D6D), 6f, Offset(x - 26f, y - 98f))
    drawCircle(Color(0xFFF5C947), 5f, Offset(x + 10f, y - 86f))
    drawCircle(Color(0xFF63D99B), 5f, Offset(x + 26f, y - 88f))
    drawCircle(cyan, 5f, Offset(x + 42f, y - 90f))
    // coin door
    rrect(x - 18f, y - 52f, 36f, 40f, 3f, Color(0xFF14143A))
    rrect(x - 8f, y - 42f, 16f, 6f, 2f, Color(0xFFF5C947))
}

private fun DrawScope.decJuke(x: Float, y: Float, t: Float) {
    softShadow(x, y + 4f, 70f, 13f, 0.42f)
    val hue = (t / 6f) % 1f
    fun rainbow(off: Float): Color {
        val h = ((hue + off) % 1f) * 6f
        val f = h - h.toInt()
        return when (h.toInt()) {
            0 -> Color(1f, f, 0f); 1 -> Color(1f - f, 1f, 0f); 2 -> Color(0f, 1f, f)
            3 -> Color(0f, 1f - f, 1f); 4 -> Color(f, 0f, 1f); else -> Color(1f, 0f, 1f - f)
        }
    }
    glow(x, y - 100f, 120f, rainbow(0f), 0.16f)
    val shape = Path().apply {
        moveTo(x - 58f, y); lineTo(x - 58f, y - 130f); quadraticTo(x - 58f, y - 206f, x, y - 206f); quadraticTo(x + 58f, y - 206f, x + 58f, y - 130f); lineTo(x + 58f, y); close()
    }
    drawPath(shape, Brush.horizontalGradient(listOf(Color(0xFF8E3A2A), Color(0xFFC55A3E), Color(0xFF6E2A1E)), x - 58f, x + 58f))
    drawPath(shape, Color.Black, 0.35f, Stroke(3f))
    // glowing tubes along the arch
    val arch = Path().apply { moveTo(x - 46f, y - 128f); quadraticTo(x - 46f, y - 192f, x, y - 192f); quadraticTo(x + 46f, y - 192f, x + 46f, y - 128f) }
    drawPath(arch, rainbow(0.1f), 0.30f, Stroke(12f, cap = StrokeCap.Round))
    drawPath(arch, rainbow(0.1f), 1f, Stroke(4f, cap = StrokeCap.Round))
    // window with a spinning record
    rrect(x - 36f, y - 164f, 72f, 62f, 12f, Color(0xFF1A1020))
    glow(x, y - 133f, 44f, rainbow(0.4f), 0.35f)
    drawCircle(Color(0xFF14101A), 24f, Offset(x, y - 133f))
    drawCircle(Color(0xFFF5C947), 8f, Offset(x, y - 133f))
    val a = t / 2f * TAU
    line(x + cos(a) * 10f, y - 133f + sin(a) * 10f, x + cos(a) * 22f, y - 133f + sin(a) * 22f, Color.White, 2f, 0.5f)
    // speaker grill
    for (i in 0 until 5) line(x - 38f, y - 90f + i * 11f, x + 38f, y - 90f + i * 11f, Color(0xFF2A1612), 5f, 0.9f)
    for (i in 0 until 5) line(x - 38f, y - 92f + i * 11f, x + 38f, y - 92f + i * 11f, Color.White, 1.2f, 0.12f)
    rrect(x - 34f, y - 34f, 68f, 22f, 6f, Color(0xFF241210))
    for (i in 0 until 6) drawCircle(rainbow(i / 6f), 4f, Offset(x - 26f + i * 10.4f, y - 23f))
}

private fun DrawScope.decTank(x: Float, y: Float, t: Float) {
    softShadow(x, y + 4f, 80f, 14f, 0.42f)
    // stand
    rrect(x - 74f, y - 70f, 148f, 70f, 5f, Color(0xFF5A4636))
    fillRect(x - 74f, y - 70f, 148f, 4f, Color.White, 0.2f)
    line(x, y - 66f, x, y - 4f, Color.Black, 2f, 0.25f)
    val top = y - 70f - 118f
    // water
    vGrad(x - 66f, top, 132f, 118f, Color(0xFF7ADCF0), Color(0xFF2E8FB8))
    glow(x - 20f, top + 20f, 70f, Color.White, 0.25f)
    // sand and plants
    vGrad(x - 66f, y - 70f - 16f, 132f, 16f, Color(0xFFEAD8A0), Color(0xFFCFB878))
    for (i in 0 until 5) {
        val px = x - 54f + i * 27f
        val sw = wave(t, 6f, i * 0.2f) * 5f
        val p = Path().apply { moveTo(px, y - 86f); quadraticTo(px + sw, y - 120f, px + sw * 1.6f, y - 150f - (i % 2) * 14f) }
        drawPath(p, Color(0xFF3DAA5A), 1f, Stroke(5f, cap = StrokeCap.Round))
    }
    // fish
    for (f in 0 until 2) {
        val ph = (t / 10f + f * 0.4f) % 1f
        val pos = if (ph < 0.5f) ph * 2f else 2f - ph * 2f
        val fx = x - 40f + pos * 80f
        val fy = top + 46f + f * 28f + wave(t, 3f, f * 0.3f) * 4f
        val face = if (ph < 0.5f) 1f else -1f
        val c = if (f == 0) Color(0xFFFF8A3D) else Color(0xFFF5C947)
        drawOval(c, Offset(fx - 11f, fy - 6f), Size(22f, 12f))
        val tail = Path().apply { moveTo(fx - 10f * face, fy); lineTo(fx - 19f * face, fy - 6f); lineTo(fx - 19f * face, fy + 6f); close() }
        drawPath(tail, c.darker(0.1f))
        drawCircle(Color.Black, 1.6f, Offset(fx + 6f * face, fy - 1.5f))
    }
    // bubbles
    for (b in 0 until 4) {
        val ph = (t / 3f + b * 0.27f) % 1f
        drawCircle(Color.White, 2.5f + b % 2, Offset(x + 20f + b * 6f + wave(t, 2f, b * 0.2f) * 3f, y - 90f - ph * 100f), 0.55f * (1f - ph * 0.5f), Stroke(1.2f))
    }
    // glass frame and lid light
    rrectLine(x - 66f, top, 132f, 118f, 4f, Color.White, 3f, 0.6f)
    rrect(x - 70f, top - 12f, 140f, 14f, 4f, Color(0xFF2A2A30))
    fillRect(x - 60f, top - 4f, 120f, 3f, Color(0xFFBFF4FF), 0.9f)
    line(x - 56f, top + 8f, x - 56f, top + 90f, Color.White, 4f, 0.18f)
}

private fun DrawScope.decPlant(x: Float, y: Float, t: Float) {
    softShadow(x, y + 3f, 52f, 11f, 0.38f)
    val pot = Path().apply { moveTo(x - 36f, y - 62f); lineTo(x - 26f, y); lineTo(x + 26f, y); lineTo(x + 36f, y - 62f); close() }
    drawPath(pot, Brush.horizontalGradient(listOf(Color(0xFFD9805A), Color(0xFFF0A07A), Color(0xFFB8603E)), x - 36f, x + 36f))
    rrect(x - 40f, y - 72f, 80f, 16f, 4f, Color(0xFFE59068))
    fillRect(x - 38f, y - 71f, 76f, 3f, Color.White, 0.25f)
    drawOval(Color(0xFF3A2A1E), Offset(x - 34f, y - 76f), Size(68f, 12f))
    // big leaves
    for (i in 0 until 9) {
        val ang = (-80f + i * 20f) * PI.toFloat() / 180f
        val len = 90f + noise(i, 1, 9) * 50f
        val sw = wave(t, 6f, i * 0.11f) * 4f
        val lx = x + sin(ang) * len * 0.8f + sw
        val ly = y - 74f - cos(ang) * len
        val stem = Path().apply { moveTo(x, y - 72f); quadraticTo(x + sin(ang) * len * 0.3f, y - 74f - len * 0.6f, lx, ly) }
        drawPath(stem, Color(0xFF2F7A44), 1f, Stroke(3f, cap = StrokeCap.Round))
        rotate(ang * 180f / PI.toFloat() + sw, Offset(lx, ly)) {
            val leaf = Path().apply {
                moveTo(lx, ly + 6f); quadraticTo(lx - 28f, ly - 14f, lx, ly - 52f); quadraticTo(lx + 28f, ly - 14f, lx, ly + 6f); close()
            }
            drawPath(leaf, Color(0xFF3FA45E).mix(Color(0xFF2B7A45), noise(i, 2, 9)))
            line(lx, ly + 4f, lx, ly - 46f, Color.White, 1.5f, 0.3f)
        }
    }
}

private fun DrawScope.decShelf(x: Float, y: Float) {
    softShadow(x, y + 3f, 80f, 13f, 0.4f)
    val wood = Color(0xFF8A6038)
    rrect(x - 68f, y - 206f, 136f, 206f, 4f, wood.darker(0.35f))
    val bookColors = listOf(0xFFB5322F, 0xFF2E6B9E, 0xFF3F8F55, 0xFFD6A93A, 0xFF7B4DB5, 0xFFD9725A, 0xFF3A8F9C)
    for (shelf in 0 until 4) {
        val sy = y - 200f + shelf * 50f
        fillRect(x - 62f, sy, 124f, 46f, Color(0xFF20150E))
        var bx = x - 60f; var i = 0
        while (bx < x + 54f) {
            val bw = 9f + noise(shelf, i, 3) * 8f
            val bh = 30f + noise(shelf, i, 4) * 14f
            val skip = shelf == 2 && i in 5..6
            if (!skip) {
                if (noise(shelf, i, 5) < 0.12f) {
                    // a book lying down
                } else {
                    val c = Color(bookColors[((noise(shelf, i, 6) * bookColors.size).toInt()).coerceAtMost(bookColors.size - 1)])
                    fillRect(bx, sy + 46f - bh, bw, bh, c)
                    fillRect(bx, sy + 46f - bh, 2f, bh, Color.White, 0.2f)
                    fillRect(bx + 1f, sy + 46f - bh + 6f, bw - 2f, 2f, Color.White, 0.4f)
                }
            }
            bx += bw + 1f; i++
        }
        fillRect(x - 66f, sy + 44f, 132f, 6f, wood)
        fillRect(x - 66f, sy + 44f, 132f, 2f, Color.White, 0.2f)
    }
    // a mug and a tiny plant on top shelf gap
    rrect(x + 16f, y - 186f, 16f, 14f, 3f, Color(0xFFF2E6D8))
    drawCircle(Color(0xFF3FA45E), 8f, Offset(x - 30f, y - 178f))
    fillRect(x - 36f, y - 172f, 12f, 8f, Color(0xFFD9805A))
}

// ----------------------------------------------------------------------------------- wall items

private fun DrawScope.decFan(x: Float, y: Float, t: Float) {
    val r = 262f
    val squash = 0.30f
    // down rod from the ceiling
    fillRect(x - 6f, -120f, 12f, y + 120f - 40f, Color(0xFF2B2420))
    fillRect(x - 6f, -120f, 3f, y + 120f - 40f, Color.White, 0.18f)
    // canopy plate at the ceiling
    drawOval(Color(0xFF3B322C), Offset(x - 40f, 30f), Size(80f, 22f))
    drawOval(Color(0xFF55493F), Offset(x - 40f, 26f), Size(80f, 22f))
    // the blades, back ones first so the front ones overlap them
    val spin = t / 5f * TAU // one slow turn every 5 s
    val blades = 5
    val order = (0 until blades).sortedBy { sin(spin + it * TAU / blades) }
    // a faint disc: the air the blades push around
    drawOval(Color.White, Offset(x - r, y - r * squash + 14f), Size(r * 2f, r * 2f * squash), 0.035f)
    // soft shadow of the fan on the wall behind
    drawOval(Color.Black, Offset(x - r * 0.95f, y - r * squash * 0.95f + 52f), Size(r * 1.9f, r * 2f * squash * 0.95f), 0.10f)
    for (k in order) {
        val th = spin + k * TAU / blades
        val c = cos(th); val s = sin(th)
        fun pt(rad: Float, side: Float): Offset {
            val wx = rad * c - side * s
            val wy = rad * s + side * c
            return Offset(x + wx, y + 14f + wy * squash)
        }
        val blade = Path()
        val p0 = pt(42f, -26f); blade.moveTo(p0.x, p0.y)
        val p1 = pt(r - 30f, -44f); blade.lineTo(p1.x, p1.y)
        val p2 = pt(r, -28f); blade.quadraticTo(p2.x, p2.y, pt(r, 0f).x, pt(r, 0f).y)
        val p3 = pt(r, 28f); blade.quadraticTo(p3.x, p3.y, pt(r - 30f, 44f).x, pt(r - 30f, 34f).y)
        val p4 = pt(42f, 26f); blade.lineTo(p4.x, p4.y)
        blade.close()
        val lit = 0.78f + 0.22f * c
        val base = Color(0xFFB98650).mix(Color(0xFF7A5230), (1f - lit) * 1.2f)
        drawPath(blade, Color.Black, 0.28f, Stroke(7f))
        drawPath(blade, Brush.linearGradient(listOf(base.lighter(0.12f), base, base.darker(0.2f)), pt(42f, 0f), pt(r, 0f)))
        // wood grain and the bright rim of the leading edge
        for (g in -1..1) {
            val a = pt(70f, g * 10f); val b = pt(r - 40f, g * 12f)
            drawLine(Color.Black, a, b, 1.4f, StrokeCap.Round, null, 0.20f)
        }
        val e0 = pt(60f, -22f); val e1 = pt(r - 24f, -32f)
        drawLine(Color.White, e0, e1, 2.4f, StrokeCap.Round, null, 0.30f * lit)
        // blade irons
        val h0 = pt(54f, 0f)
        drawCircle(Color(0xFF3B322C), 6f, h0)
    }
    // motor housing and the little light under it
    drawOval(Color(0xFF2B2420), Offset(x - 44f, y - 8f), Size(88f, 44f))
    drawOval(Color(0xFF4A3F36), Offset(x - 40f, y - 12f), Size(80f, 34f))
    fillRect(x - 40f, y + 6f, 80f, 6f, Color(0xFF3B322C))
    drawOval(Color(0xFF6A5A4C), Offset(x - 22f, y - 14f), Size(44f, 14f))
    val bulb = 0.9f + 0.1f * wave(t, 5f)
    glow(x, y + 40f, 70f, Color(0xFFFFE6A0), 0.5f * bulb)
    drawOval(Color(0xFFFFF4CC), Offset(x - 22f, y + 24f), Size(44f, 24f), 0.95f)
    drawOval(Color(0xFFFFFFFF), Offset(x - 12f, y + 28f), Size(24f, 12f), 0.6f)
}

private fun DrawScope.decWindow(x: Float, y: Float, t: Float, theme: String) {
    val w = 190f; val h = 240f
    val night = theme == "night" || theme == "neon" || theme == "bats"
    val dusk = theme == "sunset"
    val sky = when {
        night -> listOf(Color(0xFF0E1433), Color(0xFF2B3A78))
        dusk -> listOf(Color(0xFF5E4FA3), Color(0xFFFFB067))
        else -> listOf(Color(0xFF6FC3F2), Color(0xFFD6F0FF))
    }
    // light spilling into the room
    if (!night) glow(x, y + h / 2f + 40f, 200f, if (dusk) Color(0xFFFFC27A) else Color(0xFFFFF2C8), 0.22f)
    rrect(x - w / 2f - 10f, y - h / 2f - 10f, w + 20f, h + 20f, 6f, Color(0xFF5A4636))
    vGrad(x - w / 2f, y - h / 2f, w, h, sky[0], sky[1])
    clipPath(rectPath(x - w / 2f, y - h / 2f, w, h)) {
        if (night) {
            for (i in 0 until 14) drawCircle(Color.White, 1.4f + noise(i, 4, 8) * 1.4f, Offset(x - w / 2f + noise(i, 1, 8) * w, y - h / 2f + noise(i, 2, 8) * h * 0.8f), 0.5f + 0.4f * wave(t, 3f, noise(i, 3, 8)))
            drawCircle(Color(0xFFFFF4D2), 22f, Offset(x + 34f, y - 50f))
            drawCircle(Color(0xFF1B2250), 20f, Offset(x + 44f, y - 56f))
            glow(x + 34f, y - 50f, 60f, Color(0xFFFFF4D2), 0.25f)
        } else {
            // two clouds drifting across; the loop is 60 s
            for (c in 0 until 2) {
                val cx = x - w / 2f - 60f + ((t / 60f + c * 0.5f) % 1f) * (w + 120f)
                val cy = y - h / 2f + 50f + c * 46f
                drawOval(Color.White, Offset(cx - 30f, cy - 9f), Size(60f, 22f), 0.9f)
                drawOval(Color.White, Offset(cx - 16f, cy - 20f), Size(36f, 26f), 0.9f)
            }
            if (!dusk) drawCircle(Color(0xFFFFE680), 18f, Offset(x - 50f, y - 70f))
            else drawCircle(Color(0xFFFFE0A0), 34f, Offset(x + 30f, y + 70f))
        }
        // far hills
        val hill = Path().apply { moveTo(x - w / 2f, y + h / 2f); lineTo(x - w / 2f, y + 60f); quadraticTo(x - 30f, y + 20f, x + 30f, y + 66f); quadraticTo(x + 70f, y + 44f, x + w / 2f, y + 70f); lineTo(x + w / 2f, y + h / 2f); close() }
        drawPath(hill, if (night) Color(0xFF0B1030) else if (dusk) Color(0xFF50356B) else Color(0xFF6FBF7A))
    }
    // glass sheen and cross bars
    val sheen = Path().apply { moveTo(x - w / 2f, y - h / 2f + 20f); lineTo(x - w / 2f + 70f, y - h / 2f); lineTo(x - w / 2f + 100f, y - h / 2f); lineTo(x - w / 2f, y - h / 2f + 130f); close() }
    drawPath(sheen, Color.White, 0.12f)
    fillRect(x - 3f, y - h / 2f, 6f, h, Color(0xFF5A4636))
    fillRect(x - w / 2f, y - 3f, w, 6f, Color(0xFF5A4636))
    // sill and curtains
    rrect(x - w / 2f - 22f, y + h / 2f + 8f, w + 44f, 14f, 4f, Color(0xFF6B5340))
    fillRect(x - w / 2f - 22f, y + h / 2f + 8f, w + 44f, 3f, Color.White, 0.25f)
    for (side in listOf(-1f, 1f)) {
        val sw = wave(t, 6f, if (side < 0f) 0f else 0.5f) * 3f
        val cur = Path().apply {
            moveTo(x + side * (w / 2f + 16f), y - h / 2f - 14f)
            lineTo(x + side * (w / 2f - 52f), y - h / 2f - 14f)
            quadraticTo(x + side * (w / 2f - 40f) + sw, y, x + side * (w / 2f - 56f) + sw, y + h / 2f + 4f)
            lineTo(x + side * (w / 2f + 16f), y + h / 2f + 4f); close()
        }
        drawPath(cur, Brush.horizontalGradient(listOf(Color(0xFFB5524A), Color(0xFFD87468), Color(0xFF9A3F3A)), x - w / 2f, x + w / 2f))
        for (f in 0 until 4) line(x + side * (w / 2f - 6f - f * 12f), y - h / 2f - 10f, x + side * (w / 2f - 12f - f * 12f) + sw, y + h / 2f, Color.Black, 1.5f, 0.12f)
    }
    line(x - w / 2f - 30f, y - h / 2f - 16f, x + w / 2f + 30f, y - h / 2f - 16f, Color(0xFF3B2F26), 5f)
}

private fun DrawScope.decFrame(x: Float, y: Float) {
    val w = 128f; val h = 156f
    drawOval(Color.Black, Offset(x - w / 2f + 4f, y + h / 2f - 6f), Size(w, 14f), 0.14f)
    rrect(x - w / 2f, y - h / 2f, w, h, 6f, Color(0xFFC9A24F))
    rrect(x - w / 2f + 8f, y - h / 2f + 8f, w - 16f, h - 16f, 3f, Color(0xFF8A6A2A))
    vGrad(x - w / 2f + 12f, y - h / 2f + 12f, w - 24f, h - 24f, Color(0xFFF6E7C8), Color(0xFFE0C898))
    // a very good cat
    val cx = x; val cy = y + 14f
    val cat = Color(0xFF3B3430)
    drawOval(cat, Offset(cx - 34f, cy - 14f), Size(68f, 58f))
    val earL = Path().apply { moveTo(cx - 32f, cy - 4f); lineTo(cx - 30f, cy - 40f); lineTo(cx - 8f, cy - 14f); close() }
    val earR = Path().apply { moveTo(cx + 32f, cy - 4f); lineTo(cx + 30f, cy - 40f); lineTo(cx + 8f, cy - 14f); close() }
    drawPath(earL, cat); drawPath(earR, cat)
    drawCircle(Color(0xFFFFE680), 6f, Offset(cx - 14f, cy + 4f)); drawCircle(Color(0xFFFFE680), 6f, Offset(cx + 14f, cy + 4f))
    fillRect(cx - 2f, cy - 4f, 4f, 16f, Color.Black, 0.8f)
    fillRect(cx - 17f, cy + 2f, 4f, 8f, Color.Black, 0.8f)
    fillRect(cx + 11f, cy + 2f, 4f, 8f, Color.Black, 0.8f)
    // bow tie
    drawCircle(Color(0xFFE0505A), 5f, Offset(cx, cy + 36f))
    fillRect(cx - 16f, cy + 31f, 12f, 10f, Color(0xFFE0505A)); fillRect(cx + 4f, cy + 31f, 12f, 10f, Color(0xFFE0505A))
    drawLine(Color.White, Offset(x - w / 2f + 12f, y - h / 2f + 14f), Offset(x - w / 2f + 40f, y - h / 2f + 14f), 3f, StrokeCap.Round, null, 0.5f)
}

private fun DrawScope.decClock(x: Float, y: Float, t: Float) {
    val r = 58f
    drawOval(Color.Black, Offset(x - r + 4f, y + r - 10f), Size(r * 2f, 16f), 0.15f)
    drawCircle(Color(0xFF5A4636), r + 8f, Offset(x, y))
    drawCircle(Color(0xFF8A6A48), r + 5f, Offset(x, y), 0.6f, Stroke(2f))
    drawCircle(Color(0xFFF8F0DE), r, Offset(x, y))
    glow(x - 16f, y - 20f, 40f, Color.White, 0.35f)
    for (i in 0 until 12) {
        val a = i / 12f * TAU
        val big = i % 3 == 0
        line(x + sin(a) * (r - (if (big) 14f else 9f)), y - cos(a) * (r - (if (big) 14f else 9f)), x + sin(a) * (r - 4f), y - cos(a) * (r - 4f), Color(0xFF3B2F26), if (big) 4f else 2f)
    }
    // hands: hour and minute rest at 10:10 and the little paw second hand ticks round
    fun hand(angle: Float, len: Float, w: Float, c: Color) {
        line(x - sin(angle) * 8f, y + cos(angle) * 8f, x + sin(angle) * len, y - cos(angle) * len, c, w)
    }
    hand(-60f * PI.toFloat() / 180f, r * 0.5f, 5f, Color(0xFF3B2F26))
    hand(60f * PI.toFloat() / 180f, r * 0.74f, 4f, Color(0xFF3B2F26))
    val sec = (t.toInt() % 60) / 60f * TAU
    hand(sec, r * 0.82f, 2f, Color(0xFFE0505A))
    drawCircle(Color(0xFFE0505A), 5f, Offset(x, y))
    drawCircle(Color(0xFFF0668F), 4f, Offset(x + sin(sec) * r * 0.82f, y - cos(sec) * r * 0.82f))
}

private fun DrawScope.decLights(y: Float, t: Float) {
    // a swag of fairy lights across the whole wall
    val top = y - 120f
    val path = Path().apply { moveTo(-20f, top); quadraticTo(RW / 2f, top + 150f, RW + 20f, top) }
    drawPath(path, Color(0xFF2A2420), 1f, Stroke(2.6f))
    val colors = listOf(Color(0xFFFF6B6B), Color(0xFFFFD166), Color(0xFF63D99B), Color(0xFF5DC4D9), Color(0xFFB465FF))
    val n = 13
    for (i in 0 until n) {
        val f = (i + 0.5f) / n
        // point on the quadratic curve
        val bx = (1f - f) * (1f - f) * -20f + 2f * (1f - f) * f * RW / 2f + f * f * (RW + 20f)
        val by = (1f - f) * (1f - f) * top + 2f * (1f - f) * f * (top + 150f) + f * f * top
        val on = 0.55f + 0.45f * wave(t, 3f, i * 0.23f)
        val c = colors[i % colors.size]
        line(bx, by, bx, by + 12f, Color(0xFF2A2420), 2f)
        glow(bx, by + 22f, 30f, c, 0.55f * on)
        drawOval(c, Offset(bx - 5f, by + 12f), Size(10f, 16f), 0.45f + 0.55f * on)
        drawOval(Color.White, Offset(bx - 2f, by + 14f), Size(3f, 6f), 0.6f * on)
    }
}

private fun DrawScope.decNeon(x: Float, y: Float, t: Float) {
    // flicker: mostly on, sometimes sputtering (the 60 s loop is built from whole periods)
    val flick = if (wave(t, 12f) > 0.93f && wave(t, 0.5f) > 0f) 0.25f else 1f
    val pink = Color(0xFFFF3FA4)
    val cyan = Color(0xFF3DE1FF)
    val a = flick
    // mounting plate
    rrect(x - 150f, y - 82f, 300f, 164f, 14f, Color(0xFF0C0A1C), 0.75f)
    glow(x, y, 220f, pink, 0.22f * a)
    fun tube(p: Path, c: Color, wd: Float = 5f) {
        drawPath(p, c, 0.20f * a, Stroke(wd * 3.4f, cap = StrokeCap.Round))
        drawPath(p, c, 0.55f * a, Stroke(wd * 1.8f, cap = StrokeCap.Round))
        drawPath(p, Color.White, 0.9f * a, Stroke(wd * 0.55f, cap = StrokeCap.Round))
    }
    // a cat head outline
    val head = Path().apply {
        moveTo(x - 56f, y + 44f)
        quadraticTo(x - 84f, y + 4f, x - 66f, y - 50f)
        lineTo(x - 36f, y - 28f)
        quadraticTo(x, y - 40f, x + 36f, y - 28f)
        lineTo(x + 66f, y - 50f)
        quadraticTo(x + 84f, y + 4f, x + 56f, y + 44f)
        quadraticTo(x, y + 62f, x - 56f, y + 44f)
    }
    tube(head, pink)
    val eyeL = Path().apply { moveTo(x - 34f, y + 2f); quadraticTo(x - 26f, y - 10f, x - 16f, y + 2f) }
    val eyeR = Path().apply { moveTo(x + 16f, y + 2f); quadraticTo(x + 26f, y - 10f, x + 34f, y + 2f) }
    tube(eyeL, cyan, 4f); tube(eyeR, cyan, 4f)
    val nose = Path().apply { moveTo(x - 7f, y + 18f); lineTo(x + 7f, y + 18f); lineTo(x, y + 27f); close() }
    tube(nose, cyan, 3.5f)
    for (s in listOf(-1f, 1f)) {
        val wh = Path().apply { moveTo(x + s * 22f, y + 24f); lineTo(x + s * 62f, y + 20f) }
        val wh2 = Path().apply { moveTo(x + s * 22f, y + 32f); lineTo(x + s * 60f, y + 38f) }
        tube(wh, cyan, 3.2f); tube(wh2, cyan, 3.2f)
    }
    // stars twinkling beside it
    for (s in listOf(-1f, 1f)) {
        val sx = x + s * 118f; val sy = y - 30f + (if (s < 0f) 0f else 24f)
        val tw = 0.5f + 0.5f * wave(t, 2f, if (s < 0f) 0f else 0.5f)
        val star = Path().apply { moveTo(sx, sy - 14f); lineTo(sx + 4f, sy - 4f); lineTo(sx + 14f, sy); lineTo(sx + 4f, sy + 4f); lineTo(sx, sy + 14f); lineTo(sx - 4f, sy + 4f); lineTo(sx - 14f, sy); lineTo(sx - 4f, sy - 4f); close() }
        drawPath(star, cyan, (0.4f + 0.6f * tw) * a, Stroke(3f, join = androidx.compose.ui.graphics.StrokeJoin.Round))
    }
}

// ---------------------------------------------------------------------------- the storage crate

internal fun DrawScope.drawCrate(x: Float, y: Float, hot: Boolean, t: Float) {
    val w = 132f; val h = 84f
    softShadow(x, y + 4f, 86f, 15f, 0.42f)
    if (hot) glow(x, y - 40f, 120f, Color(0xFFF5C947), 0.45f + 0.15f * wave(t, 1f))
    val wood = Color(0xFFB07C45)
    vGrad(x - w / 2f, y - h, w, h, wood.lighter(0.1f), wood.darker(0.22f))
    for (i in 1..4) line(x - w / 2f + 3f, y - h + i * (h / 5f), x + w / 2f - 3f, y - h + i * (h / 5f), Color.Black, 2f, 0.3f)
    for (i in 0 until 5) line(x - w / 2f + 6f, y - h + 4f + i * 16f, x + w / 2f - 6f, y - h + 8f + i * 16f, Color(0xFF7A5028), 1.2f, 0.2f)
    // frame and corner straps
    rrectLine(x - w / 2f, y - h, w, h, 3f, Color(0xFF5A3A1C), 5f)
    for (s in listOf(-1f, 1f)) {
        fillRect(x + s * (w / 2f - 16f) - 7f, y - h, 14f, h, Color(0xFF6B4524))
        fillRect(x + s * (w / 2f - 16f) - 7f, y - h, 3f, h, Color.White, 0.15f)
    }
    // lid with rope handles
    rrect(x - w / 2f - 6f, y - h - 14f, w + 12f, 16f, 3f, Color(0xFF8A5E30))
    fillRect(x - w / 2f - 6f, y - h - 14f, w + 12f, 4f, Color.White, 0.2f)
    drawOval(Color(0xFFE8D4A8), Offset(x - 22f, y - h * 0.5f - 6f), Size(44f, 14f), 1f, Stroke(4f))
    // a pawprint stencil
    val px = x; val py = y - h * 0.28f
    drawOval(Color.White, Offset(px - 9f, py - 4f), Size(18f, 14f), 0.55f)
    for (k in -1..2) drawCircle(Color.White, 3.6f, Offset(px - 10f + (k + 1) * 6.6f, py - 10f - (if (k == 0 || k == 1) 3f else 0f)), 0.55f)
}
