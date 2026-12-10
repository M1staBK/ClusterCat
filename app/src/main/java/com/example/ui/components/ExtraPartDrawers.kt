package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.ui.theme.GoldCompleted
import com.example.ui.theme.InkBlack
import com.example.ui.theme.ParchmentCream

private fun inkLine(width: Float) = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round)

private fun poly(vararg xy: Float): Path = Path().apply {
    moveTo(xy[0], xy[1])
    var i = 2
    while (i + 1 < xy.size) {
        lineTo(xy[i], xy[i + 1])
        i += 2
    }
    close()
}

private fun DrawScope.shape(path: Path, fill: Color, inkW: Float) {
    drawPath(path, fill)
    drawPath(path, InkBlack, style = inkLine(inkW))
}

private fun DrawScope.ball(center: Offset, radius: Float, fill: Color, inkW: Float) {
    drawCircle(fill, radius, center)
    drawCircle(InkBlack, radius, center, style = inkLine(inkW))
}

/** Signature accessories for the extended head parts (drawn on top of the base cat head). */
internal fun DrawScope.drawExtraHeadAccessory(
    headId: String,
    cx: Float,
    cy: Float,
    s: Float,
    r: Float,
    primary: Color,
    accent: Color,
    inkW: Float,
) {
    when (headId) {
        "head_hero_mask" -> {
            val mask = Path().apply {
                moveTo(cx - 25f * s, cy - 9f * s)
                quadraticTo(cx, cy - 17f * s, cx + 25f * s, cy - 9f * s)
                lineTo(cx + 22f * s, cy + 4f * s)
                quadraticTo(cx + 12f * s, cy + 1f * s, cx + 6f * s, cy + 5f * s)
                lineTo(cx - 6f * s, cy + 5f * s)
                quadraticTo(cx - 12f * s, cy + 1f * s, cx - 22f * s, cy + 4f * s)
                close()
            }
            shape(mask, accent, inkW * 0.9f)
            for (d in listOf(-1f, 1f)) {
                drawOval(ParchmentCream, Offset(cx + d * 11f * s - 5f * s, cy - 7f * s), Size(10f * s, 8f * s))
                drawCircle(InkBlack, 2.4f * s, Offset(cx + d * 11f * s, cy - 3f * s))
            }
        }

        "head_pumpkin" -> {
            for (d in listOf(-1f, 1f)) {
                drawLine(
                    InkBlack.copy(alpha = 0.3f),
                    Offset(cx + d * 10f * s, cy - r * 0.8f),
                    Offset(cx + d * 13f * s, cy + r * 0.7f),
                    strokeWidth = 2f * s,
                    cap = StrokeCap.Round,
                )
            }
            drawLine(InkBlack, Offset(cx, cy - r * 0.85f), Offset(cx + 3f * s, cy - r * 1.3f), strokeWidth = 7f * s, cap = StrokeCap.Round)
            drawLine(accent, Offset(cx, cy - r * 0.85f), Offset(cx + 3f * s, cy - r * 1.3f), strokeWidth = 4.5f * s, cap = StrokeCap.Round)
            drawOval(accent, Offset(cx + 4f * s, cy - r * 1.35f), Size(12f * s, 6f * s))
        }

        "head_swim_goggles" -> {
            drawLine(InkBlack, Offset(cx - r * 1.05f, cy - 4f * s), Offset(cx + r * 1.05f, cy - 4f * s), strokeWidth = 5f * s)
            drawLine(accent, Offset(cx - r * 1.05f, cy - 4f * s), Offset(cx + r * 1.05f, cy - 4f * s), strokeWidth = 3f * s)
            for (d in listOf(-1f, 1f)) {
                val c = Offset(cx + d * 11f * s, cy - 3f * s)
                drawCircle(accent.copy(alpha = 0.55f), 9.5f * s, c)
                drawCircle(InkBlack, 9.5f * s, c, style = inkLine(inkW * 0.85f))
                drawCircle(ParchmentCream.copy(alpha = 0.8f), 2f * s, Offset(c.x - 3f * s, c.y - 3f * s))
            }
        }

        "head_pilgrim_hat" -> {
            shape(poly(cx - 15f * s, cy - 20f * s, cx - 12f * s, cy - 48f * s, cx + 12f * s, cy - 48f * s, cx + 15f * s, cy - 20f * s), accent, inkW)
            drawRoundRect(accent, Offset(cx - 26f * s, cy - 25f * s), Size(52f * s, 7f * s), CornerRadius(3f * s))
            drawRoundRect(InkBlack, Offset(cx - 26f * s, cy - 25f * s), Size(52f * s, 7f * s), CornerRadius(3f * s), style = inkLine(inkW * 0.9f))
            drawRoundRect(GoldCompleted, Offset(cx - 6f * s, cy - 36f * s), Size(12f * s, 9f * s), CornerRadius(1.5f * s))
            drawRoundRect(InkBlack, Offset(cx - 6f * s, cy - 36f * s), Size(12f * s, 9f * s), CornerRadius(1.5f * s), style = inkLine(inkW * 0.7f))
        }

        "head_kitsune_mask" -> {
            for (d in listOf(-1f, 1f)) {
                shape(poly(cx + d * r * 0.98f, cy + 2f * s, cx + d * r * 1.32f, cy + 11f * s, cx + d * r * 0.72f, cy + 13f * s), ParchmentCream, inkW * 0.7f)
                drawLine(accent, Offset(cx + d * 16f * s, cy - 1f * s), Offset(cx + d * 25f * s, cy + 9f * s), strokeWidth = 3f * s, cap = StrokeCap.Round)
            }
            shape(poly(cx, cy - 24f * s, cx + 5f * s, cy - 17f * s, cx, cy - 10f * s, cx - 5f * s, cy - 17f * s), accent, inkW * 0.7f)
        }

        "head_cone" -> {
            shape(poly(cx - 13f * s, cy - 18f * s, cx, cy - 56f * s, cx + 13f * s, cy - 18f * s), accent, inkW)
            drawLine(ParchmentCream, Offset(cx - 8f * s, cy - 32f * s), Offset(cx + 8f * s, cy - 32f * s), strokeWidth = 5f * s)
            drawRoundRect(accent, Offset(cx - 17f * s, cy - 21f * s), Size(34f * s, 5f * s), CornerRadius(2f * s))
            drawRoundRect(InkBlack, Offset(cx - 17f * s, cy - 21f * s), Size(34f * s, 5f * s), CornerRadius(2f * s), style = inkLine(inkW * 0.8f))
        }

        "head_astro_helmet" -> {
            val c = Offset(cx, cy - 2f * s)
            drawCircle(accent.copy(alpha = 0.28f), r * 1.5f, c)
            drawCircle(InkBlack, r * 1.5f, c, style = inkLine(inkW))
            drawArc(
                color = ParchmentCream.copy(alpha = 0.85f),
                startAngle = 200f,
                sweepAngle = 50f,
                useCenter = false,
                topLeft = Offset(cx - r * 1.15f, cy - r * 1.35f),
                size = Size(r * 1.6f, r * 1.5f),
                style = inkLine(inkW * 1.1f),
            )
        }

        "head_cupcake" -> {
            for (i in 0..2) {
                val w = (38f - i * 9f) * s
                val y = cy - r * 0.8f - i * 8f * s
                drawOval(accent, Offset(cx - w / 2f, y - 6f * s), Size(w, 12f * s))
                drawOval(InkBlack, Offset(cx - w / 2f, y - 6f * s), Size(w, 12f * s), style = inkLine(inkW * 0.8f))
            }
            ball(Offset(cx, cy - r * 0.8f - 24f * s), 5f * s, Color(0xFFE63946), inkW * 0.7f)
        }

        "head_snowcap" -> {
            drawArc(accent, 180f, 180f, true, Offset(cx - r * 0.92f, cy - r * 1.28f), Size(r * 1.84f, r * 1.25f))
            drawArc(InkBlack, 180f, 180f, true, Offset(cx - r * 0.92f, cy - r * 1.28f), Size(r * 1.84f, r * 1.25f), style = inkLine(inkW))
            drawRoundRect(ParchmentCream, Offset(cx - r * 0.98f, cy - r * 0.78f), Size(r * 1.96f, 9f * s), CornerRadius(4f * s))
            drawRoundRect(InkBlack, Offset(cx - r * 0.98f, cy - r * 0.78f), Size(r * 1.96f, 9f * s), CornerRadius(4f * s), style = inkLine(inkW * 0.85f))
            ball(Offset(cx, cy - r * 1.36f), 7f * s, ParchmentCream, inkW * 0.8f)
        }

        "head_crown" -> {
            shape(
                poly(
                    cx - 20f * s, cy - 20f * s, cx - 22f * s, cy - 42f * s, cx - 10f * s, cy - 30f * s,
                    cx, cy - 46f * s, cx + 10f * s, cy - 30f * s, cx + 22f * s, cy - 42f * s, cx + 20f * s, cy - 20f * s,
                ),
                accent,
                inkW,
            )
            ball(Offset(cx - 10f * s, cy - 24f * s), 2.6f * s, Color(0xFFE63946), inkW * 0.5f)
            ball(Offset(cx, cy - 24f * s), 2.6f * s, Color(0xFF4361EE), inkW * 0.5f)
            ball(Offset(cx + 10f * s, cy - 24f * s), 2.6f * s, Color(0xFF2A9D8F), inkW * 0.5f)
        }

        "head_robot" -> {
            drawLine(InkBlack, Offset(cx, cy - r * 0.85f), Offset(cx, cy - r * 1.5f), strokeWidth = 2.8f * s, cap = StrokeCap.Round)
            ball(Offset(cx, cy - r * 1.58f), 5f * s, accent, inkW * 0.8f)
            drawRoundRect(accent.copy(alpha = 0.55f), Offset(cx - 20f * s, cy - 9f * s), Size(40f * s, 12f * s), CornerRadius(3f * s))
            drawRoundRect(InkBlack, Offset(cx - 20f * s, cy - 9f * s), Size(40f * s, 12f * s), CornerRadius(3f * s), style = inkLine(inkW * 0.8f))
            for (d in listOf(-1f, 1f)) {
                drawCircle(ParchmentCream, 2.6f * s, Offset(cx + d * 11f * s, cy - 3f * s))
                ball(Offset(cx + d * r * 1.0f, cy + 4f * s), 3.2f * s, accent, inkW * 0.6f)
            }
        }

        "head_angler" -> {
            val stalk = Path().apply {
                moveTo(cx, cy - r * 0.85f)
                quadraticTo(cx - 6f * s, cy - r * 1.9f, cx + 16f * s, cy - r * 1.7f)
            }
            drawPath(stalk, InkBlack, style = inkLine(inkW))
            drawCircle(accent.copy(alpha = 0.35f), 12f * s, Offset(cx + 16f * s, cy - r * 1.7f))
            ball(Offset(cx + 16f * s, cy - r * 1.7f), 5.5f * s, accent, inkW * 0.7f)
            for (i in -2..2) {
                val tx = cx + i * 6f * s
                shape(poly(tx - 2.6f * s, cy + 11f * s, tx + 2.6f * s, cy + 11f * s, tx, cy + 18f * s), ParchmentCream, inkW * 0.5f)
            }
        }
    }
}

/** Chest / belly decoration for the extended body parts (drawn before the body outline). */
internal fun DrawScope.drawExtraBodyPattern(
    bodyId: String,
    cx: Float,
    cy: Float,
    s: Float,
    primary: Color,
    accent: Color,
    inkW: Float,
) {
    when (bodyId) {
        "body_hero_suit" -> {
            drawRoundRect(accent, Offset(cx - 22f * s, cy + 9f * s), Size(44f * s, 5f * s), CornerRadius(2f * s))
            shape(poly(cx - 9f * s, cy - 12f * s, cx + 9f * s, cy - 12f * s, cx + 9f * s, cy + 1f * s, cx, cy + 9f * s, cx - 9f * s, cy + 1f * s), accent, inkW * 0.7f)
            val bolt = Path().apply {
                moveTo(cx + 2f * s, cy - 9f * s)
                lineTo(cx - 3f * s, cy - 1f * s)
                lineTo(cx + 1f * s, cy - 1f * s)
                lineTo(cx - 2f * s, cy + 6f * s)
            }
            drawPath(bolt, ParchmentCream, style = inkLine(2f * s))
        }

        "body_ghost_sheet" -> {
            drawOval(InkBlack, Offset(cx - 11f * s, cy - 13f * s), Size(6f * s, 9f * s))
            drawOval(InkBlack, Offset(cx + 5f * s, cy - 13f * s), Size(6f * s, 9f * s))
            drawOval(InkBlack, Offset(cx - 3f * s, cy + 0f * s), Size(6f * s, 7f * s))
            for (i in -2..2) {
                val x = cx + i * 10.5f * s
                drawCircle(primary, 5.5f * s, Offset(x, cy + 14f * s))
                drawArc(InkBlack, 0f, 180f, false, Offset(x - 5.5f * s, cy + 8.5f * s), Size(11f * s, 11f * s), style = inkLine(inkW * 0.8f))
            }
        }

        "body_medal_jersey" -> {
            drawRoundRect(accent, Offset(cx - 22f * s, cy - 4f * s), Size(44f * s, 7f * s), CornerRadius(0f))
            drawLine(Color(0xFFE63946), Offset(cx - 6f * s, cy - 20f * s), Offset(cx, cy + 2f * s), strokeWidth = 3.5f * s)
            drawLine(Color(0xFF4361EE), Offset(cx + 6f * s, cy - 20f * s), Offset(cx, cy + 2f * s), strokeWidth = 3.5f * s)
            ball(Offset(cx, cy + 7f * s), 6f * s, GoldCompleted, inkW * 0.7f)
        }

        "body_feast_apron" -> {
            shape(poly(cx - 14f * s, cy - 8f * s, cx + 14f * s, cy - 8f * s, cx + 18f * s, cy + 16f * s, cx - 18f * s, cy + 16f * s), accent, inkW * 0.7f)
            drawLine(accent, Offset(cx - 12f * s, cy - 8f * s), Offset(cx - 8f * s, cy - 20f * s), strokeWidth = 2.5f * s)
            drawLine(accent, Offset(cx + 12f * s, cy - 8f * s), Offset(cx + 8f * s, cy - 20f * s), strokeWidth = 2.5f * s)
            drawRoundRect(InkBlack.copy(alpha = 0.25f), Offset(cx - 8f * s, cy + 3f * s), Size(16f * s, 8f * s), CornerRadius(2f * s))
        }

        "body_spirit_robe" -> {
            drawLine(accent, Offset(cx - 14f * s, cy - 20f * s), Offset(cx, cy - 2f * s), strokeWidth = 4f * s, cap = StrokeCap.Round)
            drawLine(accent, Offset(cx + 14f * s, cy - 20f * s), Offset(cx, cy - 2f * s), strokeWidth = 4f * s, cap = StrokeCap.Round)
            drawRoundRect(accent, Offset(cx - 24f * s, cy + 4f * s), Size(48f * s, 6f * s), CornerRadius(2f * s))
            ball(Offset(cx, cy + 7f * s), 4.2f * s, ParchmentCream, inkW * 0.6f)
        }

        "body_paper_bag" -> {
            drawRoundRect(accent, Offset(cx - 11f * s, cy - 8f * s), Size(22f * s, 15f * s), CornerRadius(2f * s))
            for (i in -2..2) {
                drawLine(
                    InkBlack.copy(alpha = 0.35f),
                    Offset(cx + i * 9f * s, cy - 20f * s),
                    Offset(cx + i * 9f * s + 4f * s, cy + 16f * s),
                    strokeWidth = 1.6f * s,
                )
            }
        }

        "body_space_suit" -> {
            drawRoundRect(accent, Offset(cx - 12f * s, cy - 10f * s), Size(24f * s, 14f * s), CornerRadius(3f * s))
            drawCircle(Color(0xFFE63946), 2.3f * s, Offset(cx - 6f * s, cy - 3f * s))
            drawCircle(Color(0xFFFFD166), 2.3f * s, Offset(cx, cy - 3f * s))
            drawCircle(Color(0xFF2A9D8F), 2.3f * s, Offset(cx + 6f * s, cy - 3f * s))
            drawRect(Color(0xFFE63946), Offset(cx - 22f * s, cy - 6f * s), Size(8f * s, 6f * s))
        }

        "body_donut" -> {
            drawOval(accent, Offset(cx - 22f * s, cy - 14f * s), Size(44f * s, 30f * s))
            drawOval(primary, Offset(cx - 7f * s, cy - 5f * s), Size(14f * s, 9f * s))
            drawOval(InkBlack, Offset(cx - 7f * s, cy - 5f * s), Size(14f * s, 9f * s), style = inkLine(inkW * 0.7f))
            val sprinkle = listOf(Color(0xFFFFFFFF), Color(0xFFFFD166), Color(0xFF4CC9F0))
            for (i in 0 until 7) {
                val x = cx + (i - 3) * 6.5f * s
                val y = cy + (if (i % 2 == 0) -9f else 8f) * s
                drawLine(sprinkle[i % 3], Offset(x, y), Offset(x + 3.5f * s, y + 2f * s), strokeWidth = 2f * s, cap = StrokeCap.Round)
            }
        }

        "body_parka" -> {
            drawOval(ParchmentCream, Offset(cx - 20f * s, cy - 22f * s), Size(40f * s, 14f * s))
            drawOval(InkBlack, Offset(cx - 20f * s, cy - 22f * s), Size(40f * s, 14f * s), style = inkLine(inkW * 0.8f))
            drawLine(InkBlack.copy(alpha = 0.6f), Offset(cx, cy - 9f * s), Offset(cx, cy + 18f * s), strokeWidth = 2f * s)
            drawRoundRect(accent, Offset(cx - 18f * s, cy + 4f * s), Size(10f * s, 9f * s), CornerRadius(2f * s))
            drawRoundRect(accent, Offset(cx + 8f * s, cy + 4f * s), Size(10f * s, 9f * s), CornerRadius(2f * s))
        }

        "body_royal_cape" -> {
            drawOval(ParchmentCream, Offset(cx - 22f * s, cy - 22f * s), Size(44f * s, 14f * s))
            for (i in -2..2) {
                drawOval(InkBlack, Offset(cx + i * 8f * s - 1.5f * s, cy - 17f * s), Size(3f * s, 5f * s))
            }
            drawOval(InkBlack, Offset(cx - 22f * s, cy - 22f * s), Size(44f * s, 14f * s), style = inkLine(inkW * 0.8f))
            for (i in 0..2) {
                ball(Offset(cx, cy - 4f * s + i * 8f * s), 2.6f * s, accent, inkW * 0.5f)
            }
        }

        "body_mecha" -> {
            drawRoundRect(accent, Offset(cx - 20f * s, cy - 14f * s), Size(40f * s, 26f * s), CornerRadius(4f * s))
            drawRoundRect(InkBlack, Offset(cx - 20f * s, cy - 14f * s), Size(40f * s, 26f * s), CornerRadius(4f * s), style = inkLine(inkW * 0.7f))
            ball(Offset(cx, cy - 2f * s), 6.5f * s, Color(0xFF4CC9F0), inkW * 0.7f)
            drawCircle(ParchmentCream, 2.2f * s, Offset(cx - 1.5f * s, cy - 3.5f * s))
            for (d in listOf(-1f, 1f)) {
                drawCircle(InkBlack, 1.8f * s, Offset(cx + d * 15f * s, cy - 10f * s))
                drawCircle(InkBlack, 1.8f * s, Offset(cx + d * 15f * s, cy + 8f * s))
            }
        }

        "body_pearl_shell" -> {
            for (i in -3..3) {
                drawLine(accent, Offset(cx, cy + 16f * s), Offset(cx + i * 8f * s, cy - 16f * s), strokeWidth = 2f * s, cap = StrokeCap.Round)
            }
            ball(Offset(cx, cy + 2f * s), 5f * s, ParchmentCream, inkW * 0.6f)
        }
    }
}

/** Wings, tails and back-accessories for the extended wing parts (drawn behind the body). */
internal fun DrawScope.drawExtraWing(
    wingId: String,
    cx: Float,
    cy: Float,
    s: Float,
    primary: Color,
    accent: Color,
    inkW: Float,
) {
    when (wingId) {
        "wing_hero_cape" -> {
            val cape = Path().apply {
                moveTo(cx - 24f * s, cy - 18f * s)
                cubicTo(cx - 62f * s, cy - 6f * s, cx - 58f * s, cy + 34f * s, cx - 36f * s, cy + 32f * s)
                lineTo(cx + 36f * s, cy + 32f * s)
                cubicTo(cx + 58f * s, cy + 34f * s, cx + 62f * s, cy - 6f * s, cx + 24f * s, cy - 18f * s)
                close()
            }
            shape(cape, primary, inkW)
            drawLine(accent, Offset(cx - 34f * s, cy + 29f * s), Offset(cx + 34f * s, cy + 29f * s), strokeWidth = 3f * s, cap = StrokeCap.Round)
        }

        "wing_cobweb" -> {
            for (d in listOf(-1f, 1f)) {
                val c = Offset(cx + d * 48f * s, cy - 6f * s)
                for (k in 0 until 6) {
                    rotate(degrees = k * 30f, pivot = c) {
                        drawLine(InkBlack.copy(alpha = 0.8f), Offset(c.x - 21f * s, c.y), Offset(c.x + 21f * s, c.y), strokeWidth = inkW * 0.55f)
                    }
                }
                drawCircle(InkBlack.copy(alpha = 0.7f), 21f * s, c, style = inkLine(inkW * 0.5f))
                drawCircle(InkBlack.copy(alpha = 0.7f), 12f * s, c, style = inkLine(inkW * 0.5f))
            }
            ball(Offset(cx + 52f * s, cy + 10f * s), 4f * s, accent, inkW * 0.7f)
        }

        "wing_swim_ring" -> {
            drawOval(InkBlack, Offset(cx - 46f * s, cy - 10f * s), Size(92f * s, 46f * s), style = inkLine(inkW * 0.7f))
            drawOval(accent, Offset(cx - 40f * s, cy - 4f * s), Size(80f * s, 34f * s), style = Stroke(width = 10f * s))
            drawArc(primary, 20f, 40f, false, Offset(cx - 40f * s, cy - 4f * s), Size(80f * s, 34f * s), style = Stroke(width = 10f * s))
            drawArc(primary, 200f, 40f, false, Offset(cx - 40f * s, cy - 4f * s), Size(80f * s, 34f * s), style = Stroke(width = 10f * s))
        }

        "wing_turkey_fan" -> {
            val colors = listOf(primary, accent, Color(0xFF8D5524))
            for (i in 0..4) {
                val pivot = Offset(cx, cy + 6f * s)
                rotate(degrees = (i - 2) * 28f, pivot = pivot) {
                    drawOval(colors[i % 3], Offset(cx - 9f * s, cy - 56f * s), Size(18f * s, 46f * s))
                    drawOval(InkBlack, Offset(cx - 9f * s, cy - 56f * s), Size(18f * s, 46f * s), style = inkLine(inkW * 0.8f))
                }
            }
        }

        "wing_spirit_flames" -> {
            for (d in listOf(-1f, 1f)) {
                val flame = Path().apply {
                    moveTo(cx + d * 22f * s, cy + 8f * s)
                    cubicTo(cx + d * 58f * s, cy + 6f * s, cx + d * 66f * s, cy - 30f * s, cx + d * 50f * s, cy - 46f * s)
                    cubicTo(cx + d * 48f * s, cy - 28f * s, cx + d * 34f * s, cy - 24f * s, cx + d * 34f * s, cy - 14f * s)
                    cubicTo(cx + d * 30f * s, cy - 6f * s, cx + d * 26f * s, cy - 2f * s, cx + d * 22f * s, cy - 2f * s)
                    close()
                }
                shape(flame, primary.copy(alpha = 0.92f), inkW)
                drawCircle(accent.copy(alpha = 0.85f), 5f * s, Offset(cx + d * 48f * s, cy - 20f * s))
            }
        }

        "wing_umbrella" -> {
            drawLine(InkBlack, Offset(cx + 39f * s, cy - 44f * s), Offset(cx + 39f * s, cy + 4f * s), strokeWidth = 3f * s, cap = StrokeCap.Round)
            drawArc(primary, 180f, 180f, true, Offset(cx + 8f * s, cy - 70f * s), Size(62f * s, 48f * s))
            drawArc(InkBlack, 180f, 180f, true, Offset(cx + 8f * s, cy - 70f * s), Size(62f * s, 48f * s), style = inkLine(inkW))
            for (i in -1..1) {
                drawLine(accent, Offset(cx + 39f * s, cy - 70f * s), Offset(cx + 39f * s + i * 18f * s, cy - 46f * s), strokeWidth = 1.8f * s)
            }
        }

        "wing_rocket" -> {
            for (d in listOf(-1f, 1f)) {
                val x = cx + d * 40f * s
                shape(poly(x - 6f * s, cy + 20f * s, x, cy + 40f * s, x + 6f * s, cy + 20f * s), accent, inkW * 0.8f)
                drawRoundRect(primary, Offset(x - 7f * s, cy - 16f * s), Size(14f * s, 36f * s), CornerRadius(6f * s))
                drawRoundRect(InkBlack, Offset(x - 7f * s, cy - 16f * s), Size(14f * s, 36f * s), CornerRadius(6f * s), style = inkLine(inkW))
                shape(poly(x - 7f * s, cy - 14f * s, x, cy - 30f * s, x + 7f * s, cy - 14f * s), Color(0xFFE63946), inkW * 0.8f)
            }
        }

        "wing_candy_cane" -> {
            val cane = Path().apply {
                moveTo(cx + 22f * s, cy + 14f * s)
                cubicTo(cx + 60f * s, cy + 14f * s, cx + 70f * s, cy - 34f * s, cx + 46f * s, cy - 40f * s)
                cubicTo(cx + 34f * s, cy - 42f * s, cx + 30f * s, cy - 30f * s, cx + 38f * s, cy - 26f * s)
            }
            drawPath(cane, InkBlack, style = inkLine(12f * s))
            drawPath(cane, ParchmentCream, style = inkLine(8f * s))
            drawPath(cane, accent, style = Stroke(width = 8f * s, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f * s, 9f * s))))
        }

        "wing_ice_crystals" -> {
            val spec = listOf(
                floatArrayOf(34f, 8f, 34f),
                floatArrayOf(48f, 0f, 26f),
                floatArrayOf(26f, -10f, 42f),
            )
            for (d in listOf(-1f, 1f)) {
                for (c in spec) {
                    val x = cx + d * c[0] * s
                    val y = cy + c[1] * s
                    val h = c[2] * s
                    shape(poly(x - 6f * s, y, x, y - h, x + 6f * s, y), primary.copy(alpha = 0.9f), inkW * 0.8f)
                    drawLine(accent, Offset(x, y - h * 0.9f), Offset(x, y - 2f * s), strokeWidth = 1.6f * s)
                }
            }
        }

        "wing_scepter" -> {
            drawLine(InkBlack, Offset(cx + 44f * s, cy - 34f * s), Offset(cx + 34f * s, cy + 26f * s), strokeWidth = 7f * s, cap = StrokeCap.Round)
            drawLine(accent, Offset(cx + 44f * s, cy - 34f * s), Offset(cx + 34f * s, cy + 26f * s), strokeWidth = 4.2f * s, cap = StrokeCap.Round)
            ball(Offset(cx + 45f * s, cy - 40f * s), 8f * s, primary, inkW)
            drawCircle(ParchmentCream.copy(alpha = 0.85f), 2.4f * s, Offset(cx + 42f * s, cy - 43f * s))
            drawCircle(GoldCompleted.copy(alpha = 0.6f), 2.2f * s, Offset(cx - 46f * s, cy - 24f * s))
            drawCircle(GoldCompleted.copy(alpha = 0.6f), 1.6f * s, Offset(cx - 38f * s, cy - 36f * s))
        }

        "wing_gear_arms" -> {
            for (d in listOf(-1f, 1f)) {
                val g = Offset(cx + d * 46f * s, cy - 4f * s)
                for (i in 0 until 8) {
                    rotate(degrees = i * 45f, pivot = g) {
                        drawRoundRect(accent, Offset(g.x - 3.2f * s, g.y - 20f * s), Size(6.4f * s, 9f * s), CornerRadius(1f * s))
                    }
                }
                ball(g, 14f * s, primary, inkW)
                ball(g, 5f * s, accent, inkW * 0.7f)
            }
        }

        "wing_coral_fins" -> {
            for (d in listOf(-1f, 1f)) {
                for (i in 0..2) {
                    val start = Offset(cx + d * 22f * s, cy + 8f * s - i * 4f * s)
                    val end = Offset(cx + d * (48f + i * 7f) * s, cy - 30f * s + i * 15f * s)
                    drawLine(InkBlack, start, end, strokeWidth = 7f * s, cap = StrokeCap.Round)
                    drawLine(primary, start, end, strokeWidth = 4.2f * s, cap = StrokeCap.Round)
                    ball(end, 4.6f * s, accent, inkW * 0.7f)
                }
            }
        }
    }
}
