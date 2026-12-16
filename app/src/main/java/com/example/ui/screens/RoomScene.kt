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
import com.example.game.FloorKind
import com.example.game.FloorStyle
import com.example.game.WallKind
import com.example.game.WallStyle
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

// The room is drawn in "design units": a 672 x 1368 portrait picture. The wall fills the top part
// down to WALL_BOTTOM, the floor the rest. Everything here is drawn once into a bitmap (see
// RoomBackdrop) so it can be as detailed as it likes.

internal const val RW = 672f
internal const val RH = 1368f
internal const val WALL_BOTTOM = 650f
private const val FLOOR_END = 1440f

/** Cheap deterministic noise in 0..1, so a room always looks the same. */
internal fun noise(i: Int, j: Int = 0, k: Int = 0): Float {
    var x = i * 374761393 + j * 668265263 + k * 1274126177
    x = (x xor (x ushr 13)) * 1274126177
    x = x xor (x ushr 16)
    return (x and 0xFFFFFF) / 16777215f
}

internal fun Color.mix(o: Color, t: Float): Color =
    Color(red + (o.red - red) * t, green + (o.green - green) * t, blue + (o.blue - blue) * t, alpha + (o.alpha - alpha) * t)

internal fun Color.lighter(t: Float) = mix(Color.White, t)
internal fun Color.darker(t: Float) = mix(Color.Black, t)
internal fun col(v: Long) = Color(v)

internal fun DrawScope.fillRect(x: Float, y: Float, w: Float, h: Float, c: Color, a: Float = 1f) =
    drawRect(c, Offset(x, y), Size(w, h), a)

internal fun rectPath(x: Float, y: Float, w: Float, h: Float) = Path().apply {
    moveTo(x, y); lineTo(x + w, y); lineTo(x + w, y + h); lineTo(x, y + h); close()
}

internal fun DrawScope.vGrad(x: Float, y: Float, w: Float, h: Float, top: Color, bottom: Color) =
    drawPath(rectPath(x, y, w, h), Brush.verticalGradient(listOf(top, bottom), y, y + h))

internal fun DrawScope.hGrad(x: Float, y: Float, w: Float, h: Float, left: Color, right: Color) =
    drawPath(rectPath(x, y, w, h), Brush.horizontalGradient(listOf(left, right), x, x + w))

/** A soft round glow: fades from [c] at the middle to nothing at the rim. */
internal fun DrawScope.glow(cx: Float, cy: Float, r: Float, c: Color, a: Float = 1f) {
    if (a <= 0.01f) return
    drawCircle(
        brush = Brush.radialGradient(listOf(c.copy(alpha = c.alpha * a), c.copy(alpha = 0f)), Offset(cx, cy), r),
        radius = r, center = Offset(cx, cy),
    )
}

/** A soft elliptical shadow on the floor. */
internal fun DrawScope.softShadow(cx: Float, cy: Float, rx: Float, ry: Float, a: Float = 0.35f) {
    val steps = 5
    for (i in 0 until steps) {
        val f = 1f - i / steps.toFloat() * 0.75f
        drawOval(Color.Black, Offset(cx - rx * f, cy - ry * f), Size(rx * 2f * f, ry * 2f * f), a / steps * 1.6f)
    }
}

private fun DrawScope.poly(c: Color, a: Float, vararg p: Float) {
    val path = Path()
    path.moveTo(p[0], p[1])
    var i = 2
    while (i < p.size) { path.lineTo(p[i], p[i + 1]); i += 2 }
    path.close()
    drawPath(path, c, a)
}

// ---------------------------------------------------------------------------- floor helpers

private fun fxOf(u: Float, t: Float) = RW / 2f + (u - 0.5f) * RW * (1f + 0.35f * t)
private fun fyOf(t: Float) = WALL_BOTTOM + (FLOOR_END - WALL_BOTTOM) * t

private fun DrawScope.floorQuad(u0: Float, u1: Float, t0: Float, t1: Float, c: Color, a: Float = 1f) {
    val p = Path()
    p.moveTo(fxOf(u0, t0), fyOf(t0)); p.lineTo(fxOf(u1, t0), fyOf(t0))
    p.lineTo(fxOf(u1, t1), fyOf(t1)); p.lineTo(fxOf(u0, t1), fyOf(t1)); p.close()
    drawPath(p, c, a)
}

private fun DrawScope.floorLine(u0: Float, t0: Float, u1: Float, t1: Float, c: Color, w: Float, a: Float = 1f) =
    drawLine(c, Offset(fxOf(u0, t0), fyOf(t0)), Offset(fxOf(u1, t1), fyOf(t1)), w, StrokeCap.Round, null, a)

private fun rowT(i: Int, n: Int) = (i / n.toFloat()).pow(1.3f)

// ---------------------------------------------------------------------------------- the floor

internal fun DrawScope.drawFloor(f: FloorStyle) {
    val c1 = col(f.c1)
    val c2 = col(f.c2)
    fillRect(-100f, WALL_BOTTOM - 4f, RW + 200f, FLOOR_END - WALL_BOTTOM + 200f, c2)
    when (f.kind) {
        FloorKind.BROKEN -> floorBroken(c1, c2)
        FloorKind.PLANKS -> floorPlanks(c1, c2)
        FloorKind.TATAMI -> floorTatami(c1, c2)
        FloorKind.CHECKER -> floorChecker(c1, c2)
        FloorKind.CARPET -> floorCarpet(c1, c2)
        FloorKind.CONCRETE -> floorConcrete(c1, c2)
        FloorKind.CIRCUIT -> floorCircuit(c1, c2)
        FloorKind.SAND -> floorSand(c1, c2)
        FloorKind.MOSS -> floorMoss(c1, c2)
    }
    // light falls off towards the back wall and the front edge
    vGrad(-100f, WALL_BOTTOM - 4f, RW + 200f, 120f, Color.Black.copy(alpha = 0.42f), Color.Transparent)
    vGrad(-100f, FLOOR_END - 260f, RW + 200f, 330f, Color.Transparent, Color.Black.copy(alpha = 0.32f))
    hGrad(-100f, WALL_BOTTOM, 140f, FLOOR_END - WALL_BOTTOM, Color.Black.copy(alpha = 0.25f), Color.Transparent)
    hGrad(RW - 40f, WALL_BOTTOM, 140f, FLOOR_END - WALL_BOTTOM, Color.Transparent, Color.Black.copy(alpha = 0.25f))
}

private fun DrawScope.floorPlanks(c1: Color, c2: Color) {
    val rows = 11
    for (r in 0 until rows) {
        val t0 = rowT(r, rows); val t1 = rowT(r + 1, rows)
        var u = -0.2f + noise(r, 1) * 0.25f
        var b = 0
        while (u < 1.2f) {
            val len = 0.32f + noise(r, b, 2) * 0.4f
            val shade = noise(r, b, 3)
            val c = c1.mix(c2, shade * 0.55f)
            floorQuad(u, u + len, t0, t1, c)
            floorQuad(u, u + len, t0, t0 + (t1 - t0) * 0.35f, Color.White, 0.07f)
            for (g in 0 until 3) {
                val tg = t0 + (t1 - t0) * (0.2f + g * 0.27f + noise(r, b, 10 + g) * 0.1f)
                floorLine(u + 0.02f, tg, u + len - 0.02f, tg, c2.darker(0.2f), 1.4f, 0.28f)
            }
            floorLine(u + len, t0, u + len, t1, c2.darker(0.45f), 2.2f, 0.85f)
            u += len; b++
        }
        floorLine(-0.2f, t1, 1.2f, t1, c2.darker(0.5f), 2.6f, 0.8f)
    }
}

private fun DrawScope.floorBroken(c1: Color, c2: Color) {
    val rows = 11
    val dark = Color(0xFF110D0A)
    for (r in 0 until rows) {
        val t0 = rowT(r, rows); val t1 = rowT(r + 1, rows)
        var u = -0.2f + noise(r, 1) * 0.3f
        var b = 0
        while (u < 1.2f) {
            val len = 0.26f + noise(r, b, 2) * 0.45f
            val shade = noise(r, b, 3)
            val missing = noise(r, b, 4) < 0.07f
            val c = c1.mix(c2, shade * 0.7f).mix(Color(0xFF8B8378), 0.10f)
            if (missing) {
                floorQuad(u, u + len, t0, t1, dark)
                // splinters and the joist underneath
                floorLine(u + 0.01f, t0 + (t1 - t0) * 0.5f, u + len - 0.01f, t0 + (t1 - t0) * 0.5f, Color(0xFF3A2E24), 9f, 0.9f)
                for (s in 0 until 4) {
                    val su = u + len * (0.1f + noise(r, b, 20 + s) * 0.8f)
                    floorLine(su, t0, su + 0.02f, t0 + (t1 - t0) * 0.3f, c.lighter(0.1f), 3f, 0.9f)
                }
            } else {
                floorQuad(u, u + len, t0, t1, c)
                floorQuad(u, u + len, t0, t0 + (t1 - t0) * 0.3f, Color.White, 0.05f)
                for (g in 0 until 3) {
                    val tg = t0 + (t1 - t0) * (0.18f + g * 0.28f + noise(r, b, 10 + g) * 0.1f)
                    floorLine(u + 0.02f, tg, u + len - 0.02f, tg, Color.Black, 1.3f, 0.22f)
                }
                // a crack running across some boards
                if (noise(r, b, 5) < 0.22f) {
                    val cu = u + len * (0.25f + noise(r, b, 6) * 0.5f)
                    floorLine(cu, t0, cu + 0.015f, t0 + (t1 - t0) * 0.45f, dark, 2.2f, 0.95f)
                    floorLine(cu + 0.015f, t0 + (t1 - t0) * 0.45f, cu - 0.01f, t1, dark, 2.2f, 0.95f)
                }
                // nails
                floorLine(u + 0.015f, t0 + (t1 - t0) * 0.5f, u + 0.015f, t0 + (t1 - t0) * 0.5f, Color(0xFF2A221B), 3f, 0.8f)
            }
            floorLine(u + len, t0, u + len, t1, dark, 2.4f, 0.9f)
            u += len; b++
        }
        floorLine(-0.2f, t1, 1.2f, t1, dark, 2.8f, 0.85f)
    }
    // stains, debris and dust
    for (i in 0 until 7) {
        val u = noise(i, 40); val t = 0.1f + noise(i, 41) * 0.85f
        drawOval(Color.Black, Offset(fxOf(u, t) - 50f, fyOf(t) - 14f), Size(100f + noise(i, 42) * 70f, 30f + noise(i, 43) * 20f), 0.13f)
    }
    for (i in 0 until 9) {
        val u = 0.05f + noise(i, 50) * 0.9f; val t = 0.06f + noise(i, 51) * 0.9f
        val x = fxOf(u, t); val y = fyOf(t)
        val a = noise(i, 52) * PI.toFloat()
        val len = 14f + noise(i, 53) * 18f
        drawLine(c1.lighter(0.1f), Offset(x, y), Offset(x + cos(a) * len, y + sin(a) * len * 0.4f), 5f, StrokeCap.Round, null, 0.9f)
        drawLine(Color.Black, Offset(x, y + 4f), Offset(x + cos(a) * len, y + 4f + sin(a) * len * 0.4f), 3f, StrokeCap.Round, null, 0.25f)
    }
}

private fun DrawScope.floorTatami(c1: Color, c2: Color) {
    val rows = 5
    for (r in 0 until rows) {
        val t0 = rowT(r, rows); val t1 = rowT(r + 1, rows)
        val off = if (r % 2 == 0) 0f else 0.25f
        var u = -0.5f + off
        while (u < 1.3f) {
            val w = 0.5f
            val c = c1.mix(c2, noise(r, (u * 10).toInt(), 1) * 0.25f)
            floorQuad(u, u + w, t0, t1, c)
            // woven grass lines
            val lines = 9
            for (l in 1 until lines) {
                val tl = t0 + (t1 - t0) * l / lines.toFloat()
                floorLine(u + 0.01f, tl, u + w - 0.01f, tl, c2, 1.3f, 0.28f)
            }
            // dark cloth border
            floorLine(u, t0, u + w, t0, c2.darker(0.55f), 4f, 0.9f)
            floorLine(u, t1, u + w, t1, c2.darker(0.55f), 4f, 0.9f)
            floorLine(u, t0, u, t1, c2.darker(0.55f), 4f, 0.9f)
            floorLine(u + w, t0, u + w, t1, c2.darker(0.55f), 4f, 0.9f)
            u += w
        }
    }
}

private fun DrawScope.floorChecker(c1: Color, c2: Color) {
    val rows = 10; val cols = 8
    for (r in 0 until rows) {
        val t0 = rowT(r, rows); val t1 = rowT(r + 1, rows)
        for (k in -1..cols) {
            val u0 = k / cols.toFloat(); val u1 = (k + 1) / cols.toFloat()
            val c = if ((r + k) % 2 == 0) c1 else c2
            floorQuad(u0, u1, t0, t1, c)
            floorQuad(u0, u1, t0, t0 + (t1 - t0) * 0.18f, Color.White, 0.1f)
        }
    }
    for (r in 0..rows) floorLine(-0.2f, rowT(r, rows), 1.2f, rowT(r, rows), Color.Black, 1.5f, 0.22f)
    for (k in -1..cols + 1) floorLine(k / cols.toFloat(), 0f, k / cols.toFloat(), 1f, Color.Black, 1.5f, 0.22f)
}

private fun DrawScope.floorCarpet(c1: Color, c2: Color) {
    floorQuad(-0.3f, 1.3f, 0f, 1f, c1)
    for (i in 0 until 420) {
        val u = -0.1f + noise(i, 60) * 1.2f; val t = noise(i, 61)
        val x = fxOf(u, t); val y = fyOf(t)
        drawCircle(if (noise(i, 62) < 0.5f) c2 else c1.lighter(0.12f), 1.8f + noise(i, 63) * 1.6f, Offset(x, y), 0.45f)
    }
    // a round rug in the middle
    val cx = RW / 2f; val cy = fyOf(0.5f)
    drawOval(Color.Black, Offset(cx - 262f, cy - 112f), Size(524f, 232f), 0.12f)
    drawOval(c2, Offset(cx - 256f, cy - 112f), Size(512f, 224f), 1f)
    drawOval(c1.lighter(0.18f), Offset(cx - 226f, cy - 96f), Size(452f, 192f), 1f)
    drawOval(c2, Offset(cx - 180f, cy - 76f), Size(360f, 152f), 0.7f)
    drawOval(c1.lighter(0.1f), Offset(cx - 140f, cy - 60f), Size(280f, 120f), 1f)
    for (i in 0 until 30) {
        val a = i / 30f * 2f * PI.toFloat()
        drawLine(c1.lighter(0.3f), Offset(cx + cos(a) * 248f, cy + sin(a) * 108f), Offset(cx + cos(a) * 256f, cy + sin(a) * 112f), 3f, StrokeCap.Round, null, 0.8f)
    }
}

private fun DrawScope.floorConcrete(c1: Color, c2: Color) {
    floorQuad(-0.3f, 1.3f, 0f, 1f, c1)
    for (i in 0 until 500) {
        val u = -0.1f + noise(i, 70) * 1.2f; val t = noise(i, 71)
        drawCircle(if (noise(i, 72) < 0.5f) c2 else c1.lighter(0.16f), 1.2f + noise(i, 73) * 2f, Offset(fxOf(u, t), fyOf(t)), 0.35f)
    }
    for (r in 0..5) floorLine(-0.2f, rowT(r, 5), 1.2f, rowT(r, 5), c2.darker(0.3f), 2.4f, 0.8f)
    for (k in -1..4) floorLine(k * 0.25f, 0f, k * 0.25f, 1f, c2.darker(0.3f), 2.4f, 0.8f)
    for (i in 0 until 5) {
        var u = noise(i, 74); var t = noise(i, 75) * 0.7f
        for (s in 0 until 5) {
            val nu = u + (noise(i, 76 + s) - 0.5f) * 0.12f; val nt = t + 0.04f + noise(i, 80 + s) * 0.05f
            floorLine(u, t, nu, nt, c2.darker(0.5f), 1.8f, 0.8f)
            u = nu; t = nt
        }
    }
    for (i in 0 until 4) {
        val u = noise(i, 90); val t = 0.1f + noise(i, 91) * 0.8f
        drawOval(Color.Black, Offset(fxOf(u, t) - 60f, fyOf(t) - 16f), Size(120f, 32f), 0.12f)
    }
}

private fun DrawScope.floorCircuit(c1: Color, c2: Color) {
    floorQuad(-0.3f, 1.3f, 0f, 1f, c1)
    for (r in 0..10) floorLine(-0.2f, rowT(r, 10), 1.2f, rowT(r, 10), c2, 1.6f, 0.30f)
    for (k in -2..10) floorLine(k / 8f, 0f, k / 8f, 1f, c2, 1.6f, 0.30f)
    // traces and pads
    for (i in 0 until 26) {
        val u0 = (noise(i, 100) * 8).toInt() / 8f; val t0 = (noise(i, 101) * 10).toInt() / 10f
        val horizontal = noise(i, 102) < 0.5f
        val span = 1 + (noise(i, 103) * 3).toInt()
        val u1 = if (horizontal) u0 + span / 8f else u0
        val t1 = if (horizontal) t0 else min(1f, t0 + span / 10f)
        floorLine(u0, rowT((t0 * 10).toInt(), 10), u1, rowT((t1 * 10).toInt(), 10), c2, 3.2f, 0.9f)
        drawCircle(c2, 5f, Offset(fxOf(u1, rowT((t1 * 10).toInt(), 10)), fyOf(rowT((t1 * 10).toInt(), 10))), 0.9f)
    }
    for (i in 0 until 8) {
        val u = (noise(i, 110) * 6).toInt() / 8f + 0.125f; val t = rowT(1 + (noise(i, 111) * 8).toInt(), 10)
        val x = fxOf(u, t); val y = fyOf(t)
        drawRoundRect(c2, Offset(x - 22f, y - 8f), Size(44f, 16f), CornerRadius(3f), Stroke(2f), 0.9f)
    }
}

private fun DrawScope.floorSand(c1: Color, c2: Color) {
    vGrad(-100f, WALL_BOTTOM, RW + 200f, FLOOR_END - WALL_BOTTOM, c1.lighter(0.06f), c1.darker(0.06f))
    for (i in 0 until 12) {
        val t = 0.05f + i / 12f * 0.92f
        val y = fyOf(t)
        val p = Path()
        p.moveTo(-20f, y)
        var x = -20f
        while (x < RW + 20f) {
            p.quadraticTo(x + 40f, y - 10f - noise(i, (x / 40f).toInt()) * 8f, x + 80f, y)
            x += 80f
        }
        drawPath(p, c2, 0.5f, Stroke(2.5f))
    }
    for (i in 0 until 300) {
        val t = noise(i, 120); val u = -0.1f + noise(i, 121) * 1.2f
        drawCircle(if (noise(i, 122) < 0.5f) c2 else Color.White, 1.2f + noise(i, 123) * 1.4f, Offset(fxOf(u, t), fyOf(t)), 0.4f)
    }
    for (i in 0 until 9) {
        val t = 0.1f + noise(i, 124) * 0.85f; val x = fxOf(noise(i, 125), t); val y = fyOf(t)
        // a little shell
        drawOval(Color.Black, Offset(x - 9f, y + 1f), Size(18f, 7f), 0.15f)
        drawOval(Color(0xFFF6D9D3), Offset(x - 8f, y - 6f), Size(16f, 12f), 1f)
        drawLine(Color(0xFFD9A9A1), Offset(x, y - 6f), Offset(x, y + 5f), 1.2f, StrokeCap.Round, null, 0.9f)
        drawLine(Color(0xFFD9A9A1), Offset(x - 4f, y - 4f), Offset(x - 3f, y + 4f), 1.2f, StrokeCap.Round, null, 0.9f)
        drawLine(Color(0xFFD9A9A1), Offset(x + 4f, y - 4f), Offset(x + 3f, y + 4f), 1.2f, StrokeCap.Round, null, 0.9f)
    }
}

private fun DrawScope.floorMoss(c1: Color, c2: Color) {
    floorQuad(-0.3f, 1.3f, 0f, 1f, c1)
    for (i in 0 until 14) {
        val u = noise(i, 130); val t = noise(i, 131)
        drawOval(c2, Offset(fxOf(u, t) - 70f, fyOf(t) - 22f), Size(140f + noise(i, 132) * 80f, 46f + noise(i, 133) * 20f), 0.30f)
    }
    for (i in 0 until 700) {
        val t = noise(i, 134); val u = -0.1f + noise(i, 135) * 1.2f
        val x = fxOf(u, t); val y = fyOf(t)
        val s = 7f + t * 9f
        val lean = (noise(i, 136) - 0.5f) * 6f
        drawLine(if (noise(i, 137) < 0.5f) c2.darker(0.1f) else c1.lighter(0.22f), Offset(x, y), Offset(x + lean, y - s), 2f, StrokeCap.Round, null, 0.85f)
    }
    for (i in 0 until 16) {
        val t = noise(i, 138); val x = fxOf(noise(i, 139), t); val y = fyOf(t)
        val pc = if (i % 3 == 0) Color(0xFFFFF4A8) else if (i % 3 == 1) Color.White else Color(0xFFFFB3C7)
        for (p in 0 until 5) {
            val a = p / 5f * 2f * PI.toFloat()
            drawCircle(pc, 3.4f, Offset(x + cos(a) * 4f, y + sin(a) * 4f), 1f)
        }
        drawCircle(Color(0xFFE8A93A), 2.2f, Offset(x, y), 1f)
    }
}

// ---------------------------------------------------------------------------------- the wall

internal fun DrawScope.drawWall(w: WallStyle) {
    val c1 = col(w.c1)
    val c2 = col(w.c2)
    fillRect(-100f, -100f, RW + 200f, WALL_BOTTOM + 100f, c1)
    when (w.kind) {
        WallKind.TORN -> wallTorn(c1, c2)
        WallKind.PLASTER -> wallPlaster(c1, c2)
        WallKind.STRIPES -> wallStripes(c1, c2)
        WallKind.BRICK -> wallBrick(c1, c2)
        WallKind.PANEL -> wallPanel(c1, c2)
        WallKind.SHOJI -> wallShoji(c1, c2)
        WallKind.GRID -> wallGrid(c1, c2)
        WallKind.TILE -> wallTile(c1, c2)
        WallKind.STARRY -> wallStarry(c1, c2)
        WallKind.DOTS -> wallDots(c1, c2)
        WallKind.BEAD -> wallBead(c1, c2)
        WallKind.HEARTS -> wallHearts(c1, c2)
    }
    // ceiling shade (also keeps the HUD readable), room corners, skirting board
    vGrad(-100f, -100f, RW + 200f, 330f, Color.Black.copy(alpha = 0.55f), Color.Transparent)
    hGrad(-100f, -100f, 190f, WALL_BOTTOM + 100f, Color.Black.copy(alpha = 0.35f), Color.Transparent)
    hGrad(RW - 90f, -100f, 190f, WALL_BOTTOM + 100f, Color.Transparent, Color.Black.copy(alpha = 0.35f))
    vGrad(-100f, WALL_BOTTOM - 150f, RW + 200f, 150f, Color.Transparent, Color.Black.copy(alpha = 0.28f))
    skirting(if (w.kind == WallKind.GRID) c1.lighter(0.1f) else c2.darker(0.35f), w.kind == WallKind.GRID, c2)
}

private fun DrawScope.skirting(base: Color, neon: Boolean, accent: Color) {
    vGrad(-100f, WALL_BOTTOM - 34f, RW + 200f, 38f, base.lighter(0.08f), base.darker(0.15f))
    fillRect(-100f, WALL_BOTTOM - 36f, RW + 200f, 3f, Color.White, 0.18f)
    fillRect(-100f, WALL_BOTTOM + 3f, RW + 200f, 4f, Color.Black, 0.35f)
    if (neon) {
        fillRect(-100f, WALL_BOTTOM - 20f, RW + 200f, 10f, accent, 0.18f)
        fillRect(-100f, WALL_BOTTOM - 17f, RW + 200f, 3f, accent, 0.95f)
    }
}

private fun DrawScope.wallPlaster(c1: Color, c2: Color) {
    vGrad(-100f, -100f, RW + 200f, WALL_BOTTOM + 100f, c1.lighter(0.06f), c1.darker(0.06f))
    for (i in 0 until 90) {
        val x = noise(i, 1) * RW; val y = noise(i, 2) * WALL_BOTTOM
        drawOval(if (noise(i, 3) < 0.5f) c2 else Color.White, Offset(x - 40f, y - 22f), Size(80f + noise(i, 4) * 80f, 44f + noise(i, 5) * 30f), 0.07f)
    }
    for (i in 0 until 3) {
        var x = 60f + noise(i, 6) * 550f; var y = 80f + noise(i, 7) * 200f
        for (s in 0 until 6) {
            val nx = x + (noise(i, 8 + s) - 0.5f) * 26f; val ny = y + 16f + noise(i, 20 + s) * 18f
            drawLine(c2.darker(0.4f), Offset(x, y), Offset(nx, ny), 1.6f, StrokeCap.Round, null, 0.55f)
            x = nx; y = ny
        }
    }
}

private fun DrawScope.wallStripes(c1: Color, c2: Color) {
    val sw = 48f
    var x = -96f; var i = 0
    while (x < RW + 96f) {
        fillRect(x, -100f, sw, WALL_BOTTOM + 100f, if (i % 2 == 0) c1 else c2)
        hGrad(x, -100f, sw, WALL_BOTTOM + 100f, Color.White.copy(alpha = 0.10f), Color.Black.copy(alpha = 0.06f))
        x += sw; i++
    }
    // faint paper texture and a dado rail
    for (k in 0 until 120) {
        drawCircle(Color.White, 1.4f, Offset(noise(k, 1) * RW, noise(k, 2) * WALL_BOTTOM), 0.10f)
    }
    fillRect(-100f, WALL_BOTTOM - 190f, RW + 200f, 8f, c2.darker(0.3f))
    fillRect(-100f, WALL_BOTTOM - 192f, RW + 200f, 2f, Color.White, 0.3f)
}

private fun DrawScope.wallBrick(c1: Color, c2: Color) {
    val bw = 64f; val bh = 26f
    fillRect(-100f, -100f, RW + 200f, WALL_BOTTOM + 100f, c2.darker(0.35f))
    var r = 0; var y = -26f
    while (y < WALL_BOTTOM) {
        var x = -64f - (if (r % 2 == 0) 0f else bw / 2f)
        var b = 0
        while (x < RW + 64f) {
            val c = c1.mix(c2, noise(r, b, 1) * 0.8f).lighter(noise(r, b, 2) * 0.1f)
            fillRect(x + 2f, y + 2f, bw - 4f, bh - 4f, c)
            fillRect(x + 2f, y + 2f, bw - 4f, 4f, Color.White, 0.14f)
            fillRect(x + 2f, y + bh - 7f, bw - 4f, 5f, Color.Black, 0.18f)
            x += bw; b++
        }
        y += bh; r++
    }
}

private fun DrawScope.wallPanel(c1: Color, c2: Color) {
    val pw = 56f
    var x = -56f; var i = 0
    while (x < RW + 56f) {
        val c = c1.mix(c2, noise(i, 1) * 0.35f)
        fillRect(x, -100f, pw, WALL_BOTTOM + 100f, c)
        hGrad(x, -100f, pw, WALL_BOTTOM + 100f, Color.White.copy(alpha = 0.1f), Color.Black.copy(alpha = 0.12f))
        for (g in 0 until 5) {
            val gx = x + 6f + noise(i, 10 + g) * (pw - 12f)
            drawLine(c2, Offset(gx, -100f), Offset(gx + (noise(i, 20 + g) - 0.5f) * 8f, WALL_BOTTOM), 1.3f, StrokeCap.Round, null, 0.3f)
        }
        fillRect(x, -100f, 3f, WALL_BOTTOM + 100f, Color.Black, 0.35f)
        x += pw; i++
    }
    fillRect(-100f, WALL_BOTTOM - 210f, RW + 200f, 12f, c2.darker(0.3f))
    fillRect(-100f, WALL_BOTTOM - 212f, RW + 200f, 2f, Color.White, 0.3f)
}

private fun DrawScope.wallShoji(c1: Color, c2: Color) {
    vGrad(-100f, -100f, RW + 200f, WALL_BOTTOM + 100f, c1.lighter(0.1f), c1.darker(0.05f))
    val frame = c2
    val colW = 112f
    var x = -56f
    while (x < RW + 112f) {
        // paper with warm light behind it
        glow(x + colW / 2f, 280f, 230f, Color(0xFFFFE8B0), 0.25f)
        fillRect(x - 3f, -100f, 6f, WALL_BOTTOM + 100f, frame)
        fillRect(x - 3f, -100f, 2f, WALL_BOTTOM + 100f, Color.White, 0.2f)
        x += colW
    }
    for (row in 0..4) {
        val y = 20f + row * 130f
        fillRect(-100f, y - 3f, RW + 200f, 6f, frame)
        fillRect(-100f, y - 3f, RW + 200f, 2f, Color.White, 0.2f)
    }
    // paper fibre
    for (k in 0 until 140) {
        val px = noise(k, 1) * RW; val py = noise(k, 2) * WALL_BOTTOM
        drawLine(c2, Offset(px, py), Offset(px + 6f + noise(k, 3) * 10f, py + (noise(k, 4) - 0.5f) * 3f), 1f, StrokeCap.Round, null, 0.10f)
    }
    // dark wooden beam at the top
    vGrad(-100f, -100f, RW + 200f, 170f, frame.darker(0.4f), frame)
    fillRect(-100f, 68f, RW + 200f, 3f, Color.White, 0.2f)
}

private fun DrawScope.wallGrid(c1: Color, c2: Color) {
    vGrad(-100f, -100f, RW + 200f, WALL_BOTTOM + 100f, c1.darker(0.3f), c1.lighter(0.05f))
    val step = 56f
    var x = -56f
    while (x < RW + 56f) {
        drawLine(c2, Offset(x, -100f), Offset(x, WALL_BOTTOM), 6f, StrokeCap.Butt, null, 0.08f)
        drawLine(c2, Offset(x, -100f), Offset(x, WALL_BOTTOM), 1.4f, StrokeCap.Butt, null, 0.42f)
        x += step
    }
    var y = 0f
    while (y < WALL_BOTTOM) {
        drawLine(Color(0xFF3DE1FF), Offset(-100f, y), Offset(RW + 100f, y), 6f, StrokeCap.Butt, null, 0.06f)
        drawLine(Color(0xFF3DE1FF), Offset(-100f, y), Offset(RW + 100f, y), 1.4f, StrokeCap.Butt, null, 0.36f)
        y += step
    }
    // a few lit panels
    for (i in 0 until 9) {
        val px = (noise(i, 1) * 11).toInt() * step - 56f + 3f; val py = (noise(i, 2) * 10).toInt() * step + 3f
        fillRect(px, py, step - 6f, step - 6f, if (i % 2 == 0) c2 else Color(0xFF3DE1FF), 0.10f)
    }
}

private fun DrawScope.wallTile(c1: Color, c2: Color) {
    val s = 56f
    var r = 0; var y = -s
    while (y < WALL_BOTTOM) {
        var x = -s; var k = 0
        while (x < RW + s) {
            val c = c1.mix(c2, noise(r, k, 1) * 0.35f)
            fillRect(x + 2f, y + 2f, s - 4f, s - 4f, c)
            fillRect(x + 4f, y + 4f, s - 8f, 5f, Color.White, 0.22f)
            fillRect(x + 4f, y + s - 10f, s - 8f, 4f, Color.Black, 0.10f)
            x += s; k++
        }
        y += s; r++
    }
    // grout
    var gy = -s
    while (gy < WALL_BOTTOM) { fillRect(-100f, gy, RW + 200f, 2f, c2.darker(0.35f), 0.7f); gy += s }
    var gx = -s
    while (gx < RW + s) { fillRect(gx, -100f, 2f, WALL_BOTTOM + 100f, c2.darker(0.35f), 0.7f); gx += s }
}

private fun DrawScope.wallStarry(c1: Color, c2: Color) {
    vGrad(-100f, -100f, RW + 200f, WALL_BOTTOM + 100f, c1, c2)
    for (i in 0 until 150) {
        val x = noise(i, 1) * RW; val y = noise(i, 2) * (WALL_BOTTOM - 60f)
        val r = 1.1f + noise(i, 3) * 2.2f
        glow(x, y, r * 4f, Color(0xFFBFD4FF), 0.35f)
        drawCircle(Color.White, r, Offset(x, y), 0.55f + noise(i, 4) * 0.45f)
    }
    // soft nebula
    glow(150f, 200f, 260f, Color(0xFF6C4FD1), 0.22f)
    glow(520f, 380f, 240f, Color(0xFF2E9BD6), 0.18f)
}

private fun DrawScope.wallDots(c1: Color, c2: Color) {
    vGrad(-100f, -100f, RW + 200f, WALL_BOTTOM + 100f, c1.lighter(0.06f), c1)
    val s = 70f
    var r = 0; var y = 0f
    while (y < WALL_BOTTOM) {
        var x = if (r % 2 == 0) 0f else s / 2f
        while (x < RW + s) {
            for (p in 0 until 5) {
                val a = p / 5f * 2f * PI.toFloat() + r
                drawCircle(c2, 7f, Offset(x + cos(a) * 9f, y + sin(a) * 9f), 0.75f)
            }
            drawCircle(Color(0xFFFFE08A), 5f, Offset(x, y), 0.95f)
            x += s
        }
        y += s * 0.8f; r++
    }
}

private fun DrawScope.wallBead(c1: Color, c2: Color) {
    val pw = 34f
    var x = -34f; var i = 0
    while (x < RW + 34f) {
        fillRect(x, -100f, pw, WALL_BOTTOM + 100f, c1.mix(c2, noise(i, 1) * 0.25f))
        hGrad(x, -100f, pw, WALL_BOTTOM + 100f, Color.White.copy(alpha = 0.16f), Color.Black.copy(alpha = 0.10f))
        fillRect(x, -100f, 2.5f, WALL_BOTTOM + 100f, c2.darker(0.3f), 0.8f)
        fillRect(x + pw / 2f - 1f, -100f, 2f, WALL_BOTTOM + 100f, c2, 0.5f)
        x += pw; i++
    }
    fillRect(-100f, WALL_BOTTOM - 230f, RW + 200f, 12f, c2.darker(0.2f))
    fillRect(-100f, WALL_BOTTOM - 232f, RW + 200f, 2f, Color.White, 0.35f)
}

private fun heartPath(cx: Float, cy: Float, s: Float) = Path().apply {
    moveTo(cx, cy + s * 0.9f)
    cubicTo(cx - s * 1.5f, cy - s * 0.1f, cx - s * 0.6f, cy - s * 1.2f, cx, cy - s * 0.4f)
    cubicTo(cx + s * 0.6f, cy - s * 1.2f, cx + s * 1.5f, cy - s * 0.1f, cx, cy + s * 0.9f)
    close()
}

private fun DrawScope.wallHearts(c1: Color, c2: Color) {
    vGrad(-100f, -100f, RW + 200f, WALL_BOTTOM + 100f, c1.lighter(0.08f), c1)
    val s = 78f
    var r = 0; var y = 10f
    while (y < WALL_BOTTOM) {
        var x = if (r % 2 == 0) 20f else 20f + s / 2f
        var k = 0
        while (x < RW + s) {
            val hs = 11f + noise(r, k) * 4f
            drawPath(heartPath(x, y + 2f, hs), Color.Black, 0.08f)
            drawPath(heartPath(x, y, hs), c2, 0.8f)
            drawCircle(Color.White, 2.4f, Offset(x - hs * 0.5f, y - hs * 0.25f), 0.7f)
            x += s; k++
        }
        y += s * 0.7f; r++
    }
}

private fun DrawScope.wallTorn(c1: Color, c2: Color) {
    // bare plaster and some brick underneath
    val plaster = Color(0xFF8E8479)
    fillRect(-100f, -100f, RW + 200f, WALL_BOTTOM + 100f, plaster)
    // faded wallpaper with a woven pattern
    val paper = c1.mix(Color(0xFF9A8C7A), 0.15f)
    fillRect(-100f, -100f, RW + 200f, WALL_BOTTOM + 100f, paper)
    var x = -40f; var i = 0
    while (x < RW + 60f) {
        fillRect(x, -100f, 22f, WALL_BOTTOM + 100f, c1.lighter(0.07f))
        var y = 0f; var k = 0
        while (y < WALL_BOTTOM) {
            val yy = y + (if (i % 2 == 0) 0f else 30f)
            drawOval(c2, Offset(x + 3f, yy), Size(16f, 24f), 0.16f)
            drawCircle(c1.lighter(0.18f), 2.6f, Offset(x + 11f, yy + 12f), 0.5f)
            y += 60f; k++
        }
        x += 44f; i++
    }
    // water stains that ran down from the ceiling
    for (s in 0 until 4) {
        val sx = 40f + noise(s, 5) * 600f
        vGrad(sx - 28f, -20f, 56f, 220f + noise(s, 6) * 200f, Color(0xFF2A1F14).copy(alpha = 0.34f), Color.Transparent)
        glow(sx, 140f + noise(s, 7) * 90f, 70f, Color(0xFF2A1F14), 0.22f)
    }
    // where the paper has come off: bare plaster, and bricks in one big patch
    data class Hole(val cx: Float, val cy: Float, val w: Float, val h: Float, val brick: Boolean)
    val holes = listOf(
        Hole(110f, 410f, 150f, 190f, true), Hole(540f, 210f, 130f, 160f, false),
        Hole(380f, 520f, 120f, 100f, false), Hole(60f, 120f, 90f, 120f, false),
        Hole(600f, 470f, 110f, 150f, true),
    )
    for ((hi, h) in holes.withIndex()) {
        val path = Path()
        val n = 14
        for (k in 0 until n) {
            val a = k / n.toFloat() * 2f * PI.toFloat()
            val jag = 0.72f + noise(hi, k, 9) * 0.5f
            val px = h.cx + cos(a) * h.w / 2f * jag
            val py = h.cy + sin(a) * h.h / 2f * jag
            if (k == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        drawPath(path, Color.Black, 0.35f, Stroke(10f))
        drawPath(path, if (h.brick) Color(0xFF6A4638) else plaster.mix(Color(0xFFB9AFA2), 0.2f))
        clipPath(path) {
            if (h.brick) {
                var by = h.cy - h.h / 2f - 10f; var br = 0
                while (by < h.cy + h.h / 2f + 10f) {
                    var bx = h.cx - h.w / 2f - 40f - (if (br % 2 == 0) 0f else 20f)
                    var bk = 0
                    while (bx < h.cx + h.w / 2f + 40f) {
                        fillRect(bx + 1.5f, by + 1.5f, 37f, 17f, Color(0xFFA2553E).mix(Color(0xFF6C3A2B), noise(hi, br, bk)))
                        bx += 40f; bk++
                    }
                    by += 20f; br++
                }
            } else {
                for (k in 0 until 7) {
                    glow(h.cx + (noise(hi, k, 1) - 0.5f) * h.w, h.cy + (noise(hi, k, 2) - 0.5f) * h.h, 38f, Color(0xFF6A6258), 0.35f)
                }
            }
            // shadow under the torn edge
            drawPath(path, Color.Black, 0.30f, Stroke(14f))
        }
        // curled paper edge
        drawPath(path, paper.lighter(0.2f), 0.9f, Stroke(3f))
    }
    // a ragged strip of paper still hanging
    val strip = Path().apply {
        moveTo(300f, 20f); lineTo(338f, 20f); lineTo(346f, 150f); lineTo(330f, 235f); lineTo(318f, 170f); lineTo(304f, 250f); lineTo(296f, 120f); close()
    }
    drawPath(strip, Color.Black, 0.28f, Stroke(9f))
    drawPath(strip, paper.lighter(0.04f))
    drawPath(strip, paper.darker(0.3f), 0.7f, Stroke(2f))
    // cracks in the plaster
    for (i in 0 until 4) {
        var cx = 80f + noise(i, 30) * 520f; var cy = 330f + noise(i, 31) * 200f
        for (s in 0 until 8) {
            val nx = cx + (noise(i, 32 + s) - 0.5f) * 34f; val ny = cy + 14f + noise(i, 44 + s) * 22f
            drawLine(Color(0xFF1E1812), Offset(cx, cy), Offset(nx, ny), 2.2f, StrokeCap.Round, null, 0.85f)
            cx = nx; cy = ny
        }
    }
    // a hole kicked through to the dark gap behind the wall
    val hole = Path().apply {
        moveTo(205f, 190f); lineTo(262f, 176f); lineTo(292f, 214f); lineTo(274f, 270f); lineTo(224f, 282f); lineTo(190f, 240f); close()
    }
    drawPath(hole, Color.Black, 0.3f, Stroke(14f))
    drawPath(hole, Color(0xFF0F0B09))
    clipPath(hole) {
        for (k in 0 until 4) fillRect(180f, 188f + k * 26f, 130f, 9f, Color(0xFF3A2C20))
        glow(240f, 230f, 60f, Color(0xFF5B4630), 0.35f)
    }
    drawPath(hole, plaster.lighter(0.15f), 0.9f, Stroke(3f))
}

// ----------------------------------------------------------------------------------- one call

/** Draws the whole static room: wall, floor, and the light where they meet. */
internal fun DrawScope.drawRoomStatic(wall: WallStyle, floor: FloorStyle) {
    drawFloor(floor)
    drawWall(wall)
    // faint light spill on the floor below the wall
    vGrad(-100f, WALL_BOTTOM + 3f, RW + 200f, 60f, Color.Black.copy(alpha = 0.22f), Color.Transparent)
}

internal fun roomTintFor(wall: WallStyle): Color = col(wall.c1)
