package com.example.ui.screens

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.DrawStyle
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.game.WallKind
import com.example.game.WallStyle
import kotlin.math.sqrt

// Hand-drawn "ink" look: dark wobbly outlines, flat colours, hard little shadows, props on the floor.

internal val INK = Color(0xFF2B1F18)

// back wall rectangle of the room box (design units); everything outside it is side wall or ceiling
internal const val BX0 = 96f
internal const val BX1 = 576f
internal const val BY0 = 282f
internal const val BY1 = 642f

private fun jit(i: Int, k: Int) = noise(i, k, 77) - 0.5f

/** A line that wobbles a little, like it was drawn with a pen. */
internal fun DrawScope.inkLine(x0: Float, y0: Float, x1: Float, y1: Float, w: Float = 3f, c: Color = INK, a: Float = 1f) {
    val dx = x1 - x0
    val dy = y1 - y0
    val len = sqrt(dx * dx + dy * dy)
    val n = (len / 46f).toInt().coerceIn(1, 14)
    val seed = (x0 * 7f + y0 * 13f + x1 * 3f).toInt()
    var px = x0
    var py = y0
    for (i in 1..n) {
        val f = i / n.toFloat()
        var qx = x0 + dx * f
        var qy = y0 + dy * f
        if (i < n) {
            qx += jit(seed, i) * 2.6f
            qy += jit(seed, i + 40) * 2.6f
        }
        drawLine(c, Offset(px, py), Offset(qx, qy), w, StrokeCap.Round, null, a)
        px = qx
        py = qy
    }
}

internal fun polyPath(p: FloatArray): Path {
    val path = Path()
    path.moveTo(p[0], p[1])
    var i = 2
    while (i < p.size) {
        path.lineTo(p[i], p[i + 1]); i += 2
    }
    path.close()
    return path
}

/** Filled polygon with an ink outline. */
internal fun DrawScope.inkPoly(c: Color, w: Float, vararg p: Float) {
    val path = polyPath(p)
    drawPath(path, c)
    drawPath(path, INK, 1f, Stroke(w, 4f, StrokeCap.Round, StrokeJoin.Round))
}

internal fun DrawScope.inkOval(cx: Float, cy: Float, rx: Float, ry: Float, c: Color, w: Float = 2.6f) {
    drawOval(c, Offset(cx - rx, cy - ry), Size(rx * 2f, ry * 2f))
    drawOval(INK, Offset(cx - rx, cy - ry), Size(rx * 2f, ry * 2f), 1f, Stroke(w))
}

internal fun DrawScope.inkRRect(x: Float, y: Float, w: Float, h: Float, r: Float, c: Color, sw: Float = 2.6f) {
    drawRoundRect(c, Offset(x, y), Size(w, h), CornerRadius(r), Fill, 1f)
    drawRoundRect(INK, Offset(x, y), Size(w, h), CornerRadius(r), Stroke(sw), 1f)
}

/** A small hard-edged floor shadow (no blur). */
internal fun DrawScope.flatShadow(cx: Float, cy: Float, rx: Float, ry: Float, a: Float = 0.16f) {
    drawOval(INK, Offset(cx - rx, cy - ry), Size(rx * 2f, ry * 2f), a)
}

// ---- outlined replacements used by the decorations (same arguments as the draw* calls) ----

internal fun DrawScope.iCircle(color: Color, radius: Float, center: Offset, alpha: Float = 1f, style: DrawStyle = Fill) {
    drawCircle(color, radius, center, alpha, style)
    if (style === Fill && alpha >= 0.85f && radius >= 6f) drawCircle(INK, radius, center, 0.9f, Stroke(2.2f))
}

internal fun DrawScope.iOval(color: Color, topLeft: Offset, size: Size, alpha: Float = 1f, style: DrawStyle = Fill) {
    drawOval(color, topLeft, size, alpha, style)
    if (style === Fill && alpha >= 0.85f && size.width >= 12f && size.height >= 10f) drawOval(INK, topLeft, size, 0.9f, Stroke(2.2f))
}

internal fun DrawScope.iPath(path: Path, color: Color, alpha: Float = 1f, style: DrawStyle = Fill) {
    drawPath(path, color, alpha, style)
    if (style === Fill && alpha >= 0.85f) drawPath(path, INK, 0.9f, Stroke(2.4f, 4f, StrokeCap.Round, StrokeJoin.Round))
}

internal fun DrawScope.iPath(path: Path, brush: Brush, alpha: Float = 1f, style: DrawStyle = Fill) {
    drawPath(path, brush, alpha, style)
    if (style === Fill && alpha >= 0.85f) drawPath(path, INK, 0.9f, Stroke(2.4f, 4f, StrokeCap.Round, StrokeJoin.Round))
}

private fun lum(c: Color) = 0.3f * c.red + 0.59f * c.green + 0.11f * c.blue

// ------------------------------------------------------------------------------ the room box

/** Ceiling with wooden beams, the two side walls, skirting boards and the door with its cat flap. */
internal fun DrawScope.drawShell(w: WallStyle) {
    val c1 = col(w.c1)
    val c2 = col(w.c2)
    val dark = lum(c1) < 0.3f
    val neon = w.kind == WallKind.GRID
    val ceil = if (dark) c1.darker(0.2f).mix(Color(0xFF4B3A66), 0.3f) else c1.mix(Color(0xFFC9AA7E), 0.5f)
    val beam = if (dark) Color(0xFF2E2552) else Color(0xFF8A5E37)
    val side = if (dark) c1.lighter(0.06f) else c1.darker(0.1f)
    val base = if (dark) c1.lighter(0.12f) else c2.darker(0.38f)

    // ceiling and beams
    inkPoly(ceil, 3f, -3f, -3f, RW + 3f, -3f, BX1, BY0, BX0, BY0)
    for (f in floatArrayOf(0.14f, 0.5f, 0.86f)) {
        val tx = RW * f
        val bx = BX0 + (BX1 - BX0) * f
        inkPoly(beam, 3f, tx - 28f, -3f, tx + 28f, -3f, bx + 13f, BY0, bx - 13f, BY0)
        inkLine(tx - 6f, 0f, bx - 2f, BY0 - 4f, 1.6f, Color.White, 0.18f)
    }
    val yb = 150f
    val l0 = BX0 * (yb - 15f) / BY0
    val l1 = BX0 * (yb + 15f) / BY0
    inkPoly(beam, 3f, l0, yb - 15f, RW - l0, yb - 15f, RW - l1, yb + 15f, l1, yb + 15f)
    inkPoly(beam, 3f, BX0, BY0 - 6f, BX1, BY0 - 6f, BX1, BY0 + 18f, BX0, BY0 + 18f)

    // side walls
    inkPoly(side, 3f, -3f, -3f, BX0, BY0, BX0, BY1, -3f, 716f)
    inkPoly(side, 3f, RW + 3f, -3f, BX1, BY0, BX1, BY1, RW + 3f, 716f)
    for (f in floatArrayOf(0.3f, 0.55f, 0.8f)) {
        inkLine(0f, 716f * f, BX0, BY0 + (BY1 - BY0) * f, 1.8f, c2, 0.45f)
        inkLine(RW, 716f * f, BX1, BY0 + (BY1 - BY0) * f, 1.8f, c2, 0.45f)
    }
    // skirting
    inkPoly(base, 3f, BX0, 612f, BX1, 612f, BX1, BY1, BX0, BY1)
    inkPoly(base, 3f, -3f, 686f, BX0, 612f, BX0, BY1, -3f, 716f)
    inkPoly(base, 3f, RW + 3f, 686f, BX1, 612f, BX1, BY1, RW + 3f, 716f)
    inkLine(BX0, BY0, BX0, BY1, 4f)
    inkLine(BX1, BY0, BX1, BY1, 4f)
    if (neon) {
        for (x in floatArrayOf(BX0, BX1)) inkLine(x, BY0, x, BY1, 2.2f, Color(0xFFFF2E93), 0.9f)
        inkLine(BX0, BY0 + 20f, BX1, BY0 + 20f, 2.2f, Color(0xFF3DE1FF), 0.9f)
    }

    // door with a cat flap
    val frame = if (dark) Color(0xFF3B4B7A) else Color(0xFFF1E8DA)
    val doorC = if (dark) Color(0xFF22304F) else c2.lighter(0.3f).mix(Color(0xFFE7A9B5), 0.5f)
    inkRRect(116f, 410f, 128f, 232f, 4f, frame)
    inkRRect(127f, 421f, 106f, 221f, 3f, doorC)
    inkRRect(138f, 436f, 84f, 78f, 3f, doorC.darker(0.1f), 2f)
    drawCircle(Color(0xFFE0B04A), 5.5f, Offset(220f, 560f))
    drawCircle(INK, 5.5f, Offset(220f, 560f), 1f, Stroke(2f))
    inkRRect(150f, 560f, 58f, 16f, 3f, Color(0xFFFAF3E2), 2.2f)
    inkLine(157f, 565f, 201f, 565f, 1.8f)
    inkLine(157f, 571f, 188f, 571f, 1.8f)
    inkRRect(148f, 580f, 62f, 62f, 6f, Color(0xFFF3EBDD))
    inkRRect(157f, 589f, 44f, 46f, 4f, Color(0xFFBFD8E6), 2.2f)
    inkLine(163f, 596f, 172f, 618f, 1.6f, Color.White, 0.7f)
    if (neon) drawRoundRect(Color(0xFF3DE1FF), Offset(116f, 410f), Size(128f, 232f), CornerRadius(4f), Stroke(2.4f), 0.9f)
}

// ------------------------------------------------------------------------------- floor props

private fun DrawScope.yarn(x: Float, y: Float, r: Float, c: Color, tx: Float, ty: Float) {
    flatShadow(x, y + r * 0.85f, r * 1.1f, r * 0.32f)
    val th = Path()
    th.moveTo(x + r * 0.7f, y + r * 0.5f)
    th.cubicTo(x + r * 1.6f, y + r * 0.2f, tx - r, ty - r, tx, ty)
    drawPath(th, c.darker(0.2f), 1f, Stroke(2.4f, 4f, StrokeCap.Round))
    inkOval(x, y, r, r, c)
    inkLine(x - r * 0.65f, y - r * 0.25f, x + r * 0.55f, y + r * 0.5f, 1.8f, c.darker(0.4f))
    inkLine(x - r * 0.5f, y - r * 0.6f, x + r * 0.7f, y + r * 0.1f, 1.8f, c.darker(0.4f))
    inkLine(x - r * 0.7f, y + r * 0.15f, x + r * 0.2f, y + r * 0.75f, 1.8f, c.darker(0.4f))
}

private fun DrawScope.mouse(x: Float, y: Float, k: Float, flip: Float, c: Color) {
    flatShadow(x, y + 9f * k, 28f * k, 6f * k)
    val tail = Path()
    tail.moveTo(x - 22f * k * flip, y)
    tail.cubicTo(x - 40f * k * flip, y - 10f * k, x - 46f * k * flip, y + 8f * k, x - 58f * k * flip, y - 2f * k)
    drawPath(tail, INK, 1f, Stroke(2.6f, 4f, StrokeCap.Round))
    inkOval(x, y, 24f * k, 12f * k, c)
    inkOval(x + 16f * k * flip, y - 9f * k, 7f * k, 7f * k, Color(0xFFE9A3B0), 2f)
    drawCircle(INK, 1.8f * k + 0.6f, Offset(x + 15f * k * flip, y - 2f * k))
    drawCircle(Color(0xFFE9768E), 2.2f * k, Offset(x + 25f * k * flip, y + 1f * k))
}

private fun DrawScope.bowl(x: Float, y: Float, w: Float, c: Color, food: Color) {
    flatShadow(x, y + w * 0.14f, w * 0.58f, w * 0.14f)
    inkOval(x, y, w * 0.5f, w * 0.2f, c.darker(0.12f))
    inkOval(x, y - w * 0.04f, w * 0.42f, w * 0.15f, food, 2f)
}

private fun DrawScope.openBox(x: Float, y: Float, w: Float) {
    val h = w * 0.46f
    val tan = Color(0xFFD7AB70)
    flatShadow(x + w * 0.5f, y + 6f, w * 0.62f, w * 0.09f, 0.2f)
    inkPoly(Color(0xFF8E6B42), 3f, x + w * 0.08f, y - h, x + w * 0.92f, y - h, x + w * 0.82f, y - h - w * 0.26f, x + w * 0.18f, y - h - w * 0.26f)
    inkPoly(tan.darker(0.05f), 3f, x, y - h, x + w * 0.08f, y - h - w * 0.4f, x + w * 0.34f, y - h - w * 0.42f, x + w * 0.2f, y - h)
    inkPoly(tan.darker(0.12f), 3f, x + w, y - h, x + w * 0.92f, y - h - w * 0.36f, x + w * 0.68f, y - h - w * 0.38f, x + w * 0.8f, y - h)
    inkPoly(tan, 3f, x, y, x + w, y, x + w, y - h, x, y - h)
    inkPoly(tan.lighter(0.15f), 2.4f, x + w * 0.3f, y - h, x + w * 0.7f, y - h, x + w * 0.66f, y - h + 12f, x + w * 0.34f, y - h + 12f)
}

private fun DrawScope.closedBox(x: Float, y: Float, w: Float) {
    val h = w * 0.62f
    val tan = Color(0xFFD7AB70)
    flatShadow(x + w * 0.5f, y + 5f, w * 0.6f, w * 0.09f, 0.2f)
    inkPoly(tan.lighter(0.18f), 3f, x, y - h, x + w * 0.2f, y - h - w * 0.26f, x + w * 1.1f, y - h - w * 0.26f, x + w, y - h)
    inkPoly(tan.darker(0.15f), 3f, x + w, y, x + w * 1.1f, y - w * 0.26f, x + w * 1.1f, y - h - w * 0.26f, x + w, y - h)
    inkPoly(tan, 3f, x, y, x + w, y, x + w, y - h, x, y - h)
    inkPoly(Color(0xFFEBDCB8), 2f, x + w * 0.38f, y - h, x + w * 0.62f, y - h, x + w * 0.72f, y - h - w * 0.26f, x + w * 0.48f, y - h - w * 0.26f)
    inkRRect(x + w * 0.1f, y - h * 0.62f, w * 0.34f, h * 0.3f, 2f, Color(0xFFF6EFDD), 1.8f)
}

private fun DrawScope.scratchBoard(x: Float, y: Float, w: Float) {
    flatShadow(x + w * 0.5f, y + 4f, w * 0.6f, 7f, 0.2f)
    inkPoly(Color(0xFFC59B62), 3f, x, y, x + w, y, x + w * 0.9f, y - w * 0.42f, x + w * 0.08f, y - w * 0.42f)
    for (i in 1..6) inkLine(x + w * 0.12f + i * w * 0.12f, y - w * 0.07f, x + w * 0.1f + i * w * 0.115f, y - w * 0.36f, 1.5f, Color(0xFF6B4A28), 0.7f)
    drawCircle(Color(0xFFB88D55), 3f, Offset(x + w * 0.5f, y - w * 0.43f))
}

private fun DrawScope.paperBag(x: Float, y: Float, w: Float) {
    flatShadow(x + w * 0.5f, y + 4f, w * 0.6f, 8f, 0.2f)
    inkPoly(Color(0xFFC9A27A), 3f, x, y, x + w, y - 6f, x + w * 0.95f, y - w * 0.8f, x + w * 0.1f, y - w * 0.74f)
    inkPoly(Color(0xFF9E7A55), 2.4f, x + w * 0.1f, y - w * 0.74f, x + w * 0.95f, y - w * 0.8f, x + w * 0.8f, y - w * 0.98f, x + w * 0.22f, y - w * 0.92f)
    inkLine(x + w * 0.3f, y - 4f, x + w * 0.4f, y - w * 0.7f, 1.8f, Color(0xFF8A6A48), 0.8f)
}

private fun DrawScope.banana(x: Float, y: Float, s: Float) {
    flatShadow(x, y + 14f * s, 40f * s, 6f * s)
    val p = Path()
    p.moveTo(x - 40f * s, y - 12f * s)
    p.cubicTo(x - 30f * s, y + 20f * s, x + 20f * s, y + 24f * s, x + 44f * s, y - 20f * s)
    p.cubicTo(x + 22f * s, y + 2f * s, x - 20f * s, y + 6f * s, x - 40f * s, y - 12f * s)
    p.close()
    drawPath(p, Color(0xFFF7D64A))
    drawPath(p, INK, 1f, Stroke(2.6f, 4f, StrokeCap.Round, StrokeJoin.Round))
    drawCircle(INK, 3.4f * s, Offset(x + 44f * s, y - 20f * s))
}

private fun DrawScope.carrot(x: Float, y: Float, s: Float) {
    flatShadow(x, y + 10f * s, 36f * s, 5f * s)
    inkPoly(Color(0xFFF08A32), 2.6f, x - 30f * s, y - 4f * s, x + 30f * s, y - 10f * s, x + 34f * s, y + 4f * s, x - 28f * s, y + 8f * s)
    inkLine(x - 8f * s, y - 2f * s, x - 2f * s, y + 5f * s, 1.5f, Color(0xFFB4561A))
    inkOval(x + 36f * s, y - 4f * s, 9f * s, 5f * s, Color(0xFF4FA85A), 2f)
    inkOval(x + 32f * s, y - 12f * s, 8f * s, 5f * s, Color(0xFF63BE6C), 2f)
}

private fun DrawScope.coin(x: Float, y: Float) {
    flatShadow(x, y + 7f, 13f, 4f, 0.2f)
    inkOval(x, y, 12f, 8.5f, Color(0xFFF2C94C), 2.2f)
    drawOval(Color(0xFFB88B1E), Offset(x - 6f, y - 4f), Size(12f, 8f), 1f, Stroke(1.6f))
}

private fun DrawScope.cushion(x: Float, y: Float, w: Float, c: Color) {
    flatShadow(x, y + w * 0.18f, w * 0.55f, w * 0.12f, 0.2f)
    inkOval(x, y, w * 0.5f, w * 0.28f, c)
    inkOval(x, y - w * 0.02f, w * 0.34f, w * 0.17f, c.lighter(0.12f), 1.8f)
    inkLine(x - 6f, y - 4f, x + 6f, y + 4f, 1.6f, c.darker(0.4f))
    inkLine(x + 6f, y - 4f, x - 6f, y + 4f, 1.6f, c.darker(0.4f))
}

private fun DrawScope.pompom(x: Float, y: Float, r: Float, c: Color) {
    flatShadow(x, y + r * 0.9f, r, r * 0.28f, 0.18f)
    inkOval(x, y, r, r, c, 2.2f)
    for (i in 0 until 6) {
        val a = i * 1.047f
        inkLine(x + kotlin.math.cos(a) * r * 0.35f, y + kotlin.math.sin(a) * r * 0.35f, x + kotlin.math.cos(a) * r * 0.85f, y + kotlin.math.sin(a) * r * 0.85f, 1.3f, c.darker(0.35f))
    }
}

private fun DrawScope.featherWand(x: Float, y: Float) {
    inkLine(x, y, x + 90f, y + 40f, 4.5f, INK)
    inkLine(x, y, x + 90f, y + 40f, 2.4f, Color(0xFF9A6A3A))
    val cols = longArrayOf(0xFFE5484DL, 0xFFF5C947L, 0xFF3FA6D6L, 0xFF63D99BL)
    for (i in cols.indices) inkOval(x - 6f - i * 8f, y - 14f + i * 7f, 16f, 5f, Color(cols[i]), 2f)
}

private fun DrawScope.fishDish(x: Float, y: Float, w: Float) {
    bowl(x, y, w, Color(0xFF9FB8C8), Color(0xFFD9E7F0))
    inkOval(x, y - w * 0.06f, w * 0.2f, w * 0.07f, Color(0xFFF08A32), 1.8f)
}

private fun DrawScope.mugToy(x: Float, y: Float) {
    flatShadow(x, y + 8f, 30f, 6f, 0.2f)
    inkRRect(x - 20f, y - 20f, 40f, 26f, 4f, Color(0xFFF7F4EC))
    inkOval(x + 24f, y - 6f, 8f, 8f, Color(0xFFF7F4EC), 2.2f)
    inkLine(x - 6f, y - 12f, x + 8f, y - 12f, 1.6f, Color(0xFF8AA8C0))
}

/** The clutter that makes a room look lived in. Positions keep clear of the egg beds and the carrier. */
internal fun DrawScope.drawClutter() {
    bowl(262f, 672f, 62f, Color(0xFF4F8FCB), Color(0xFF8A6A48))
    bowl(512f, 668f, 62f, Color(0xFFE56D93), Color(0xFF8A6A48))
    mouse(64f, 770f, 1f, 1f, Color(0xFF9A9AA6))
    mouse(578f, 1150f, 0.95f, -1f, Color(0xFF8D8D99))
    yarn(34f, 996f, 20f, Color(0xFFD9457A), 90f, 1060f)
    yarn(392f, 892f, 18f, Color(0xFF3A6FD0), 450f, 950f)
    yarn(154f, 1236f, 22f, Color(0xFFC03A62), 236f, 1262f)
    openBox(14f, 1296f, 150f)
    closedBox(540f, 1250f, 90f)
    scratchBoard(40f, 884f, 104f)
    paperBag(590f, 920f, 74f)
    featherWand(536f, 800f)
    carrot(486f, 888f, 1f)
    banana(446f, 1130f, 1f)
    coin(60f, 1310f); coin(106f, 1330f); coin(470f, 1262f); coin(226f, 1360f)
    cushion(560f, 1346f, 90f, Color(0xFF9BC49A))
    pompom(626f, 1066f, 14f, Color(0xFF58A6E0))
    pompom(480f, 1196f, 12f, Color(0xFFF4F1E8))
    pompom(36f, 1130f, 11f, Color(0xFFF4F1E8))
    mugToy(404f, 1178f)
    fishDish(250f, 1356f, 62f)
    drawCircle(Color(0xFFF5C947), 8f, Offset(18f, 912f)); drawCircle(INK, 8f, Offset(18f, 912f), 1f, Stroke(2f))
    drawCircle(Color(0xFF9BD36B), 8f, Offset(632f, 960f)); drawCircle(INK, 8f, Offset(632f, 960f), 1f, Stroke(2f))
}

/** Tiny pen-scratches over the floor and wall so flat colour reads as paper. */
internal fun DrawScope.drawGrain() {
    for (i in 0 until 110) {
        val x = noise(i, 3, 31) * RW
        val y = 660f + noise(i, 4, 31) * (RH - 680f)
        val l = 6f + noise(i, 5, 31) * 12f
        drawLine(INK, Offset(x, y), Offset(x + l, y + (noise(i, 6, 31) - 0.5f) * 3f), 1.8f, StrokeCap.Round, null, 0.10f)
    }
    for (i in 0 until 40) {
        val x = BX0 + 10f + noise(i, 7, 31) * (BX1 - BX0 - 20f)
        val y = BY0 + 30f + noise(i, 8, 31) * 260f
        val l = 5f + noise(i, 9, 31) * 9f
        drawLine(INK, Offset(x, y), Offset(x + l, y + 1f), 1.6f, StrokeCap.Round, null, 0.08f)
    }
}
