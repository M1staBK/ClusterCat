package com.example.ui.components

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
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.game.DecorSlot
import com.example.game.FloorDef
import com.example.game.FloorStyle
import com.example.game.RoomCatalog
import com.example.game.WallDef
import com.example.game.WallStyle
import com.example.ui.theme.InkBlack
import kotlin.math.pow

private fun rnd(i: Int): Float {
    val x = (i * 1103515245 + 12345) and 0x7fffffff
    return (x % 10000) / 10000f
}

private val FrameCream = Color(0xFFF6EBD3)
private val Wood = Color(0xFFB5835A)
private val WoodDark = Color(0xFF8C6240)

// ------------------------------------------------------------------ wall

internal fun DrawScope.drawWall(def: WallDef, w: Float, bottom: Float) {
    val a = Color(def.colorA)
    val b = Color(def.colorB)
    when (def.styleKind) {
        WallStyle.PLAIN -> {
            drawRect(Brush.verticalGradient(listOf(a.tint(0.14f), a), 0f, bottom), size = Size(w, bottom))
        }
        WallStyle.STRIPES -> {
            drawRect(a, size = Size(w, bottom))
            val n = 12
            val sw = w / n
            for (i in 0 until n step 2) drawRect(b, Offset(i * sw, 0f), Size(sw, bottom))
        }
        WallStyle.DOTS -> {
            drawRect(a, size = Size(w, bottom))
            var row = 0
            var y = 16f
            while (y < bottom) {
                var x = if (row % 2 == 0) 16f else 33f
                while (x < w) {
                    drawCircle(b, 5f, Offset(x, y))
                    x += 34f
                }
                y += 30f
                row++
            }
        }
        WallStyle.BRICKS -> {
            drawRect(a, size = Size(w, bottom))
            val mortar = a.shade(0.3f)
            val rowH = 26f
            var r = 0
            var y = 0f
            while (y < bottom) {
                drawLine(mortar, Offset(0f, y), Offset(w, y), 2.5f)
                var x = if (r % 2 == 0) 0f else 27f
                while (x < w) {
                    drawLine(mortar, Offset(x, y), Offset(x, minOf(y + rowH, bottom)), 2.5f)
                    x += 54f
                }
                // a few darker bricks for texture
                val k = (rnd(r * 7) * 8f).toInt()
                drawRect(b.copy(alpha = 0.5f), Offset(k * 54f + (if (r % 2 == 0) 0f else 27f), y), Size(54f, rowH))
                y += rowH
                r++
            }
        }
        WallStyle.STARS -> {
            drawRect(Brush.verticalGradient(listOf(a, b), 0f, bottom), size = Size(w, bottom))
            for (i in 0 until 46) {
                val x = rnd(i * 2) * w
                val y = rnd(i * 2 + 1) * bottom * 0.92f
                val r = 1.3f + rnd(i + 99) * 2.4f
                drawCircle(Color.White.copy(alpha = 0.55f + rnd(i + 5) * 0.4f), r, Offset(x, y))
            }
        }
        WallStyle.PANELS -> {
            drawRect(a, size = Size(w, bottom))
            val n = 4
            val pw = w / n
            for (i in 0 until n) {
                val tl = Offset(i * pw + pw * 0.08f, bottom * 0.12f)
                val sz = Size(pw * 0.84f, bottom * 0.76f)
                drawRect(a.tint(0.16f), tl, sz)
                drawRect(b, tl, sz, style = Stroke(3f))
            }
        }
    }
}

// ----------------------------------------------------------------- floor

internal fun DrawScope.drawFloor(def: FloorDef, w: Float, top: Float, bottom: Float) {
    val a = Color(def.colorA)
    val b = Color(def.colorB)
    val fh = bottom - top
    fun rowY(i: Int, n: Int): Float = top + fh * (i.toFloat() / n).pow(1.5f)

    drawRect(a, Offset(0f, top), Size(w, fh))
    when (def.styleKind) {
        FloorStyle.PLANKS -> {
            val n = 7
            for (i in 0 until n step 2) {
                drawRect(b.copy(alpha = 0.22f), Offset(0f, rowY(i, n)), Size(w, rowY(i + 1, n) - rowY(i, n)))
            }
            for (i in 1 until n) drawLine(b, Offset(0f, rowY(i, n)), Offset(w, rowY(i, n)), 3f)
            for (i in 0 until n) {
                val y0 = rowY(i, n)
                val y1 = rowY(i + 1, n)
                val count = 4
                for (k in 0 until count) {
                    val x = ((k + (if (i % 2 == 0) 0.2f else 0.7f)) * w / count)
                    drawLine(b, Offset(x, y0), Offset(x, y1), 2.5f)
                }
            }
        }
        FloorStyle.TILES -> {
            val n = 7
            for (i in 1 until n) drawLine(b, Offset(0f, rowY(i, n)), Offset(w, rowY(i, n)), 2.5f)
            for (k in -8..8) {
                drawLine(b, Offset(w / 2f + k * w * 0.07f, top), Offset(w / 2f + k * w * 0.17f, bottom), 2.5f)
            }
        }
        FloorStyle.CHECKER -> {
            val n = 7
            val m = 12
            for (i in 0 until n) {
                val y0 = rowY(i, n)
                val y1 = rowY(i + 1, n)
                val s0 = 0.07f + 0.10f * ((y0 - top) / fh)
                val s1 = 0.07f + 0.10f * ((y1 - top) / fh)
                for (j in 0 until m) {
                    if ((i + j) % 2 == 0) {
                        val q = Path().apply {
                            moveTo(w / 2f + (j - m / 2f) * w * s0, y0)
                            lineTo(w / 2f + (j + 1 - m / 2f) * w * s0, y0)
                            lineTo(w / 2f + (j + 1 - m / 2f) * w * s1, y1)
                            lineTo(w / 2f + (j - m / 2f) * w * s1, y1)
                            close()
                        }
                        drawPath(q, b)
                    }
                }
            }
        }
        FloorStyle.CARPET -> {
            for (i in 0 until 110) {
                val x = rnd(i * 3) * w
                val y = top + rnd(i * 3 + 1) * fh
                drawCircle(b.copy(alpha = 0.55f), 2.6f, Offset(x, y))
            }
            drawRect(b, Offset(8f, top + 8f), Size(w - 16f, fh - 16f), style = Stroke(3f))
        }
        FloorStyle.GRASS -> {
            for (i in 0 until 140) {
                val x = rnd(i * 3) * w
                val y = top + 10f + rnd(i * 3 + 1) * (fh - 10f)
                drawLine(b, Offset(x, y), Offset(x - 4f, y - 9f), 2.6f, StrokeCap.Round)
                drawLine(b, Offset(x, y), Offset(x + 4f, y - 8f), 2.6f, StrokeCap.Round)
                drawLine(b, Offset(x, y), Offset(x, y - 11f), 2.6f, StrokeCap.Round)
            }
        }
    }
    // depth shading near the wall
    drawRect(
        Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.2f), Color.Transparent), top, top + fh * 0.5f),
        Offset(0f, top),
        Size(w, fh),
    )
}

// ---------------------------------------------------------------- decor

private fun DrawScope.drawWindow(kind: String, w: Float, horizon: Float) {
    val x = w * 0.10f
    val y = horizon * 0.14f
    val ww = w * 0.28f
    val wh = horizon * 0.60f
    val skyColors = when (kind) {
        "window_night" -> listOf(Color(0xFF141A4A), Color(0xFF2C3A86))
        "window_sunset" -> listOf(Color(0xFFFF7E5F), Color(0xFFFFD27A))
        else -> listOf(Color(0xFF86CFFF), Color(0xFFDDF3FF))
    }
    drawRect(Brush.verticalGradient(skyColors, y, y + wh), Offset(x, y), Size(ww, wh))
    when (kind) {
        "window_night" -> {
            drawCircle(Color(0xFFFFF3C4), wh * 0.14f, Offset(x + ww * 0.7f, y + wh * 0.3f))
            drawCircle(Color(0xFF1F2A6B), wh * 0.11f, Offset(x + ww * 0.7f + wh * 0.06f, y + wh * 0.27f))
            for (i in 0 until 7) {
                drawCircle(Color.White, 1.8f + rnd(i) * 1.6f, Offset(x + ww * rnd(i + 20), y + wh * 0.7f * rnd(i + 40)))
            }
        }
        "window_sunset" -> {
            drawCircle(Color(0xFFFFF0A8), wh * 0.2f, Offset(x + ww * 0.5f, y + wh * 0.78f))
            val hills = Path().apply {
                moveTo(x, y + wh)
                lineTo(x, y + wh * 0.82f)
                quadraticTo(x + ww * 0.25f, y + wh * 0.62f, x + ww * 0.5f, y + wh * 0.84f)
                quadraticTo(x + ww * 0.78f, y + wh * 0.66f, x + ww, y + wh * 0.8f)
                lineTo(x + ww, y + wh)
                close()
            }
            drawPath(hills, Color(0xFF8E4A5E))
        }
        else -> {
            drawCircle(Color(0xFFFFE066), wh * 0.13f, Offset(x + ww * 0.22f, y + wh * 0.26f))
            val cx = x + ww * 0.66f
            val cy = y + wh * 0.38f
            drawOval(Color.White, Offset(cx - ww * 0.16f, cy - wh * 0.06f), Size(ww * 0.32f, wh * 0.14f))
            drawOval(Color.White, Offset(cx - ww * 0.08f, cy - wh * 0.14f), Size(ww * 0.2f, wh * 0.14f))
        }
    }
    // frame + cross bars
    drawLine(FrameCream, Offset(x + ww / 2f, y), Offset(x + ww / 2f, y + wh), 7f)
    drawLine(FrameCream, Offset(x, y + wh / 2f), Offset(x + ww, y + wh / 2f), 7f)
    drawRect(InkBlack, Offset(x, y), Size(ww, wh), style = Stroke(5f))
    drawLine(InkBlack, Offset(x + ww / 2f, y), Offset(x + ww / 2f, y + wh), 2f)
    drawLine(InkBlack, Offset(x, y + wh / 2f), Offset(x + ww, y + wh / 2f), 2f)
    drawRect(FrameCream, Offset(x - 8f, y + wh), Size(ww + 16f, 9f))
    drawRect(InkBlack, Offset(x - 8f, y + wh), Size(ww + 16f, 9f), style = Stroke(3f))
}

private fun DrawScope.drawPawPrint(cx: Float, cy: Float, r: Float, color: Color) {
    drawOval(color, Offset(cx - r * 0.55f, cy - r * 0.2f), Size(r * 1.1f, r * 0.95f))
    drawCircle(color, r * 0.26f, Offset(cx - r * 0.75f, cy - r * 0.38f))
    drawCircle(color, r * 0.26f, Offset(cx - r * 0.28f, cy - r * 0.78f))
    drawCircle(color, r * 0.26f, Offset(cx + r * 0.28f, cy - r * 0.78f))
    drawCircle(color, r * 0.26f, Offset(cx + r * 0.75f, cy - r * 0.38f))
}

private fun DrawScope.drawWallDecor(kind: String, w: Float, horizon: Float) {
    when (kind) {
        "poster_paw" -> {
            val x = w * 0.66f
            val y = horizon * 0.16f
            val pw = w * 0.15f
            val ph = horizon * 0.58f
            drawRect(Color(0xFFFDE7B0), Offset(x, y), Size(pw, ph))
            drawRect(InkBlack, Offset(x, y), Size(pw, ph), style = Stroke(5f))
            drawRect(Color(0xFFE0657F).copy(alpha = 0.35f), Offset(x + 8f, y + 8f), Size(pw - 16f, ph - 16f), style = Stroke(2f))
            drawPawPrint(x + pw / 2f, y + ph * 0.55f, pw * 0.28f, Color(0xFFE0657F))
        }
        "string_lights" -> {
            val y0 = horizon * 0.1f
            val sag = horizon * 0.28f
            val wire = Path().apply {
                moveTo(0f, y0)
                quadraticTo(w / 2f, y0 + sag * 2f, w, y0)
            }
            drawPath(wire, InkBlack, style = Stroke(3f, cap = StrokeCap.Round))
            val colors = listOf(Color(0xFFF94144), Color(0xFFF9C74F), Color(0xFF90BE6D), Color(0xFF4D96FF), Color(0xFFF9844A))
            for (i in 1..9) {
                val t = i / 10f
                val u = 1f - t
                val bx = 2f * u * t * (w / 2f) + t * t * w
                val by = u * u * y0 + 2f * u * t * (y0 + sag * 2f) + t * t * y0
                drawCircle(colors[i % colors.size].copy(alpha = 0.28f), 17f, Offset(bx, by + 9f))
                drawCircle(colors[i % colors.size], 7f, Offset(bx, by + 9f))
                drawCircle(InkBlack, 7f, Offset(bx, by + 9f), style = Stroke(2f))
            }
        }
        "wall_clock" -> {
            val cx = w * 0.72f
            val cy = horizon * 0.42f
            val r = horizon * 0.2f
            val tail = Path().apply {
                moveTo(cx - r * 0.8f, cy)
                lineTo(cx - r * 1.5f, cy - r * 0.6f)
                lineTo(cx - r * 1.5f, cy + r * 0.6f)
                close()
            }
            drawPath(tail, Color(0xFFFF9F5A))
            drawPath(tail, InkBlack, style = Stroke(4f))
            drawCircle(Color(0xFFFFF6E5), r, Offset(cx, cy))
            drawCircle(InkBlack, r, Offset(cx, cy), style = Stroke(5f))
            for (k in 0 until 12) {
                val ang = k * 0.5236f
                val px = cx + kotlin.math.sin(ang) * r * 0.82f
                val py = cy - kotlin.math.cos(ang) * r * 0.82f
                drawCircle(InkBlack, 1.8f, Offset(px, py))
            }
            drawLine(InkBlack, Offset(cx, cy), Offset(cx, cy - r * 0.55f), 3.5f, StrokeCap.Round)
            drawLine(InkBlack, Offset(cx, cy), Offset(cx + r * 0.4f, cy + r * 0.1f), 3.5f, StrokeCap.Round)
            drawCircle(Color(0xFFE23D55), 3f, Offset(cx, cy))
        }
    }
}

private fun DrawScope.drawLeftDecor(kind: String, w: Float, baseY: Float, h: Float, horizon: Float) {
    val cx = w * 0.09f
    when (kind) {
        "plant_pot" -> {
            val pw = w * 0.11f
            val ph = h * 0.075f
            val leaf = Color(0xFF4CAF50)
            val leafDark = Color(0xFF2E8B3F)
            for (k in -2..2) {
                val tx = cx + k * pw * 0.42f
                val ty = baseY - ph - h * (0.15f + 0.04f * (2 - kotlin.math.abs(k)))
                val l = Path().apply {
                    moveTo(cx, baseY - ph)
                    quadraticTo(cx + k * pw * 0.5f - pw * 0.25f, (baseY - ph + ty) / 2f, tx, ty)
                    quadraticTo(cx + k * pw * 0.5f + pw * 0.28f, (baseY - ph + ty) / 2f, cx, baseY - ph)
                    close()
                }
                drawPath(l, if (k % 2 == 0) leaf else leafDark)
                drawPath(l, InkBlack, style = Stroke(3f))
            }
            val pot = Path().apply {
                moveTo(cx - pw / 2f, baseY - ph)
                lineTo(cx + pw / 2f, baseY - ph)
                lineTo(cx + pw * 0.36f, baseY)
                lineTo(cx - pw * 0.36f, baseY)
                close()
            }
            drawPath(pot, Color(0xFFD9774B))
            drawPath(pot, InkBlack, style = Stroke(4f))
            drawRect(Color(0xFFE88F63), Offset(cx - pw * 0.54f, baseY - ph - 7f), Size(pw * 1.08f, 12f))
            drawRect(InkBlack, Offset(cx - pw * 0.54f, baseY - ph - 7f), Size(pw * 1.08f, 12f), style = Stroke(3f))
        }
        "floor_lamp" -> {
            val topY = horizon * 0.5f
            drawCircle(Color(0xFFFFE9A0).copy(alpha = 0.32f), h * 0.26f, Offset(cx, topY + 10f))
            drawLine(InkBlack, Offset(cx, baseY), Offset(cx, topY + 20f), 9f, StrokeCap.Round)
            drawLine(Color(0xFF9A7A4F), Offset(cx, baseY), Offset(cx, topY + 20f), 4.5f, StrokeCap.Round)
            drawOval(Color(0xFF6D5538), Offset(cx - w * 0.04f, baseY - 8f), Size(w * 0.08f, 16f))
            drawOval(InkBlack, Offset(cx - w * 0.04f, baseY - 8f), Size(w * 0.08f, 16f), style = Stroke(3f))
            val shade = Path().apply {
                moveTo(cx - w * 0.035f, topY - 6f)
                lineTo(cx + w * 0.035f, topY - 6f)
                lineTo(cx + w * 0.06f, topY + 30f)
                lineTo(cx - w * 0.06f, topY + 30f)
                close()
            }
            drawPath(shade, Color(0xFFFFD66B))
            drawPath(shade, InkBlack, style = Stroke(4f))
        }
    }
}

private fun DrawScope.drawRightDecor(kind: String, w: Float, baseY: Float, h: Float, horizon: Float) {
    val cx = w * 0.87f
    when (kind) {
        "cat_tree" -> {
            val baseW = w * 0.2f
            val sisal = Color(0xFFD9C28C)
            val carpet = Color(0xFFB5835A)
            val topY = baseY - h * 0.42f
            // post
            drawRect(sisal, Offset(cx - w * 0.017f, topY), Size(w * 0.034f, baseY - topY))
            var ly = topY + 6f
            while (ly < baseY) {
                drawLine(Wood.copy(alpha = 0.8f), Offset(cx - w * 0.017f, ly), Offset(cx + w * 0.017f, ly + 4f), 2f)
                ly += 10f
            }
            drawRect(InkBlack, Offset(cx - w * 0.017f, topY), Size(w * 0.034f, baseY - topY), style = Stroke(3.5f))
            // base
            drawRoundRect(carpet, Offset(cx - baseW / 2f, baseY - h * 0.03f), Size(baseW, h * 0.04f), CornerRadius(8f, 8f))
            drawRoundRect(InkBlack, Offset(cx - baseW / 2f, baseY - h * 0.03f), Size(baseW, h * 0.04f), CornerRadius(8f, 8f), style = Stroke(4f))
            // cube house
            val hx = cx - w * 0.075f
            val hy = baseY - h * 0.22f
            drawRoundRect(carpet, Offset(hx, hy), Size(w * 0.15f, h * 0.1f), CornerRadius(8f, 8f))
            drawRoundRect(InkBlack, Offset(hx, hy), Size(w * 0.15f, h * 0.1f), CornerRadius(8f, 8f), style = Stroke(4f))
            drawCircle(Color(0xFF3A2A1E), h * 0.032f, Offset(cx, hy + h * 0.055f))
            drawCircle(InkBlack, h * 0.032f, Offset(cx, hy + h * 0.055f), style = Stroke(3f))
            // top perch
            drawRoundRect(carpet, Offset(cx - w * 0.09f, topY - h * 0.02f), Size(w * 0.18f, h * 0.034f), CornerRadius(8f, 8f))
            drawRoundRect(InkBlack, Offset(cx - w * 0.09f, topY - h * 0.02f), Size(w * 0.18f, h * 0.034f), CornerRadius(8f, 8f), style = Stroke(4f))
        }
        "fish_tank" -> {
            val tw = w * 0.22f
            val th = h * 0.14f
            val tx = cx - tw / 2f
            val ty = baseY - h * 0.17f - th
            // table
            drawRect(Wood, Offset(tx - 6f, ty + th), Size(tw + 12f, 10f))
            drawRect(InkBlack, Offset(tx - 6f, ty + th), Size(tw + 12f, 10f), style = Stroke(3f))
            drawLine(InkBlack, Offset(tx + 4f, ty + th + 10f), Offset(tx + 4f, baseY), 7f)
            drawLine(InkBlack, Offset(tx + tw - 4f, ty + th + 10f), Offset(tx + tw - 4f, baseY), 7f)
            drawLine(Wood, Offset(tx + 4f, ty + th + 10f), Offset(tx + 4f, baseY), 3.5f)
            drawLine(Wood, Offset(tx + tw - 4f, ty + th + 10f), Offset(tx + tw - 4f, baseY), 3.5f)
            // tank
            drawRect(Brush.verticalGradient(listOf(Color(0xFFA6EAFF), Color(0xFF4FB7DD)), ty, ty + th), Offset(tx, ty), Size(tw, th))
            drawRect(Color(0xFFF0D9A0), Offset(tx, ty + th - 9f), Size(tw, 9f))
            drawLine(Color(0xFF3E9E45), Offset(tx + tw * 0.2f, ty + th - 9f), Offset(tx + tw * 0.17f, ty + th * 0.45f), 3.5f, StrokeCap.Round)
            drawLine(Color(0xFF3E9E45), Offset(tx + tw * 0.26f, ty + th - 9f), Offset(tx + tw * 0.3f, ty + th * 0.55f), 3.5f, StrokeCap.Round)
            val fx = tx + tw * 0.6f
            val fy = ty + th * 0.42f
            drawOval(Color(0xFFFF8A3D), Offset(fx - 13f, fy - 8f), Size(26f, 16f))
            val fishTail = Path().apply {
                moveTo(fx + 12f, fy)
                lineTo(fx + 22f, fy - 8f)
                lineTo(fx + 22f, fy + 8f)
                close()
            }
            drawPath(fishTail, Color(0xFFFF8A3D))
            drawCircle(InkBlack, 2f, Offset(fx - 6f, fy - 2f))
            drawCircle(Color.White.copy(alpha = 0.7f), 3f, Offset(tx + tw * 0.82f, ty + th * 0.7f))
            drawCircle(Color.White.copy(alpha = 0.7f), 2f, Offset(tx + tw * 0.86f, ty + th * 0.5f))
            drawRect(InkBlack, Offset(tx, ty), Size(tw, th), style = Stroke(4.5f))
        }
    }
}

private fun DrawScope.drawRug(kind: String, w: Float, horizon: Float, h: Float) {
    val cx = w * 0.5f
    val cy = horizon + (h - horizon) * 0.60f
    val rx = w * 0.27f
    val ry = (h - horizon) * 0.17f
    when (kind) {
        "rug_round" -> {
            drawOval(Color(0xFFE97A8E), Offset(cx - rx, cy - ry), Size(rx * 2f, ry * 2f))
            drawOval(Color(0xFFF7B6C2), Offset(cx - rx * 0.76f, cy - ry * 0.76f), Size(rx * 1.52f, ry * 1.52f))
            drawOval(Color(0xFFFDE3E8), Offset(cx - rx * 0.5f, cy - ry * 0.5f), Size(rx, ry))
            drawOval(InkBlack, Offset(cx - rx, cy - ry), Size(rx * 2f, ry * 2f), style = Stroke(4f))
        }
        "rug_paw" -> {
            drawOval(Color(0xFF3AA6A0), Offset(cx - rx, cy - ry), Size(rx * 2f, ry * 2f))
            drawOval(Color(0xFFFFF1D6).copy(alpha = 0.55f), Offset(cx - rx * 0.88f, cy - ry * 0.88f), Size(rx * 1.76f, ry * 1.76f), style = Stroke(3f))
            drawPawPrint(cx, cy + ry * 0.12f, ry * 0.78f, Color(0xFFFFF1D6))
            drawOval(InkBlack, Offset(cx - rx, cy - ry), Size(rx * 2f, ry * 2f), style = Stroke(4f))
        }
        "rug_stripes" -> {
            val topW = rx * 1.5f
            val botW = rx * 2.1f
            val yT = cy - ry
            val yB = cy + ry
            val n = 7
            for (i in 0 until n) {
                val t0 = i.toFloat() / n
                val t1 = (i + 1).toFloat() / n
                val q = Path().apply {
                    moveTo(cx - topW / 2f + topW * t0, yT)
                    lineTo(cx - topW / 2f + topW * t1, yT)
                    lineTo(cx - botW / 2f + botW * t1, yB)
                    lineTo(cx - botW / 2f + botW * t0, yB)
                    close()
                }
                drawPath(q, if (i % 2 == 0) Color(0xFF5BA4CF) else Color(0xFFF4E8C8))
            }
            val outline = Path().apply {
                moveTo(cx - topW / 2f, yT)
                lineTo(cx + topW / 2f, yT)
                lineTo(cx + botW / 2f, yB)
                lineTo(cx - botW / 2f, yB)
                close()
            }
            drawPath(outline, InkBlack, style = Stroke(4f))
        }
    }
}

/** Small floor toys make the den feel lived-in; their locations are stable so cats can
 * naturally wander past them and enter their play animation cycle. */
private fun DrawScope.drawFloorToys(w: Float, horizon: Float, h: Float) {
    val floorH = h - horizon
    val ink = InkBlack
    // Three soft woven cradle beds for lounging and playful rocking.
    val bedY = horizon + floorH * 0.54f
    listOf(0.30f, 0.70f, 0.50f).forEachIndexed { index, xFrac ->
        val bedW = if (index == 2) w * 0.31f else w * 0.25f
        val bedH = floorH * 0.105f
        val bedX = w * xFrac - bedW / 2f
        val y = bedY + (if (index == 2) floorH * 0.22f else 0f)
        drawOval(Color(0xFFB68A62), Offset(bedX, y), Size(bedW, bedH))
        drawOval(Color(0xFFF2E4C9), Offset(bedX + bedW * 0.06f, y - bedH * 0.12f), Size(bedW * 0.88f, bedH * 0.76f))
        drawOval(ink, Offset(bedX, y), Size(bedW, bedH), style = Stroke(3f))
        drawOval(Color(0xFFD4B895), Offset(bedX + bedW * 0.15f, y + bedH * 0.10f), Size(bedW * 0.70f, bedH * 0.52f), style = Stroke(2f))
    }
    // Yarn ball
    val bx = w * 0.16f
    val by = horizon + floorH * 0.62f
    drawCircle(Color(0xFF4F9BCB), floorH * 0.027f, Offset(bx, by))
    drawCircle(ink, floorH * 0.027f, Offset(bx, by), style = Stroke(2.5f))
    drawLine(Color(0xFFB8E2F2), Offset(bx - 12f, by - 10f), Offset(bx + 13f, by + 10f), 2.5f)
    drawLine(Color(0xFFB8E2F2), Offset(bx - 13f, by + 8f), Offset(bx + 10f, by - 12f), 2.5f)
    // Fish-shaped kicker toy
    val fx = w * 0.82f
    val fy = horizon + floorH * 0.47f
    val fish = Path().apply {
        moveTo(fx - 22f, fy)
        quadraticTo(fx, fy - 17f, fx + 21f, fy)
        quadraticTo(fx, fy + 17f, fx - 22f, fy)
        close()
    }
    drawPath(fish, Color(0xFFE6A35B))
    val tail = Path().apply { moveTo(fx + 18f, fy); lineTo(fx + 32f, fy - 10f); lineTo(fx + 32f, fy + 10f); close() }
    drawPath(tail, Color(0xFFD27C48))
    drawPath(fish, ink, style = Stroke(2.5f))
    drawCircle(ink, 2.4f, Offset(fx - 12f, fy - 2f))
    // Feather wand
    val wx = w * 0.70f
    val wy = horizon + floorH * 0.78f
    drawLine(Color(0xFF76563B), Offset(wx - 35f, wy + 20f), Offset(wx + 38f, wy - 18f), 4f, StrokeCap.Round)
    val feather = Path().apply {
        moveTo(wx + 28f, wy - 15f)
        quadraticTo(wx + 55f, wy - 45f, wx + 60f, wy - 8f)
        quadraticTo(wx + 47f, wy + 2f, wx + 28f, wy - 15f)
        close()
    }
    drawPath(feather, Color(0xFF63B9A5))
    drawPath(feather, ink, style = Stroke(2f))
    // Scratching pad
    val sx = w * 0.20f
    val sy = horizon + floorH * 0.83f
    drawRoundRect(Color(0xFFB78B5C), Offset(sx - 31f, sy - 12f), Size(62f, 24f), CornerRadius(5f))
    drawRoundRect(ink, Offset(sx - 31f, sy - 12f), Size(62f, 24f), CornerRadius(5f), style = Stroke(2.5f))
    for (i in -2..2) drawLine(Color(0xFF76563B), Offset(sx + i * 10f, sy - 8f), Offset(sx + i * 10f, sy + 8f), 2f)
}

/**
 * The lobby room: wallpaper, floor, window and furniture. Cats are drawn on top of this.
 */
@Composable
fun RoomBackdrop(
    wallId: String,
    floorId: String,
    decorIds: List<String>,
    modifier: Modifier = Modifier,
) {
    val wall = RoomCatalog.wall(wallId)
    val floor = RoomCatalog.floor(floorId)
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val horizon = h * 0.40f
        val baseY = horizon + (h - horizon) * 0.34f

        drawWall(wall, w, horizon)
        val decor = decorIds.mapNotNull { RoomCatalog.decorDef(it) }
        for (d in decor) {
            when (d.slot) {
                DecorSlot.WINDOW -> drawWindow(d.id, w, horizon)
                DecorSlot.WALL -> drawWallDecor(d.id, w, horizon)
                else -> Unit
            }
        }

        drawFloor(floor, w, horizon, h)

        // baseboard
        val board = Color(wall.colorB).shade(0.28f)
        drawRect(board, Offset(0f, horizon - 12f), Size(w, 12f))
        drawLine(InkBlack, Offset(0f, horizon), Offset(w, horizon), 4.5f)
        drawLine(InkBlack, Offset(0f, horizon - 12f), Offset(w, horizon - 12f), 2f)

        for (d in decor) if (d.slot == DecorSlot.RUG) drawRug(d.id, w, horizon, h)
        drawFloorToys(w, horizon, h)
        for (d in decor) {
            when (d.slot) {
                DecorSlot.LEFT -> drawLeftDecor(d.id, w, baseY, h, horizon)
                DecorSlot.RIGHT -> drawRightDecor(d.id, w, baseY, h, horizon)
                else -> Unit
            }
        }
    }
}
