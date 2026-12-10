package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.game.CatCatalog
import com.example.ui.theme.GoldCompleted
import com.example.ui.theme.InkBlack
import com.example.ui.theme.ParchmentCream
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private fun inkStroke(width: Float) = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round)

internal fun DrawScope.drawWingPart(
    wingId: String,
    cx: Float,
    cy: Float,
    scale: Float,
    flutterDeg: Float,
    inkWidth: Float,
) {
    val part = CatCatalog.getPart(wingId)
    val primary = Color(part.primaryHex)
    val accent = Color(part.accentHex)

    rotate(degrees = flutterDeg, pivot = Offset(cx, cy)) {
        when (wingId) {
            "wing_fluffy_tail" -> {
                val tail = Path().apply {
                    moveTo(cx + 22f * scale, cy + 16f * scale)
                    cubicTo(
                        cx + 58f * scale, cy + 12f * scale,
                        cx + 64f * scale, cy - 28f * scale,
                        cx + 42f * scale, cy - 32f * scale,
                    )
                    cubicTo(
                        cx + 28f * scale, cy - 35f * scale,
                        cx + 40f * scale, cy + 2f * scale,
                        cx + 18f * scale, cy + 8f * scale,
                    )
                    close()
                }
                drawPath(tail, primary)
                drawPath(tail, InkBlack, style = inkStroke(inkWidth))
                drawCircle(accent, radius = 8f * scale, center = Offset(cx + 43f * scale, cy - 24f * scale))
            }

            "wing_cardboard_box" -> {
                val box = Path().apply {
                    moveTo(cx - 38f * scale, cy - 4f * scale)
                    lineTo(cx - 56f * scale, cy - 18f * scale)
                    lineTo(cx - 48f * scale, cy + 18f * scale)
                    lineTo(cx - 24f * scale, cy + 18f * scale)
                    close()
                }
                drawPath(box, primary)
                drawPath(box, InkBlack, style = inkStroke(inkWidth))
                val boxR = Path().apply {
                    moveTo(cx + 38f * scale, cy - 4f * scale)
                    lineTo(cx + 56f * scale, cy - 18f * scale)
                    lineTo(cx + 48f * scale, cy + 18f * scale)
                    lineTo(cx + 24f * scale, cy + 18f * scale)
                    close()
                }
                drawPath(boxR, primary)
                drawPath(boxR, InkBlack, style = inkStroke(inkWidth))
                drawLine(accent, Offset(cx - 50f * scale, cy - 4f * scale), Offset(cx - 36f * scale, cy + 10f * scale), strokeWidth = inkWidth * 0.8f)
            }

            "wing_holo_fins" -> {
                for (dir in listOf(-1f, 1f)) {
                    val fin = Path().apply {
                        moveTo(cx + dir * 24f * scale, cy - 6f * scale)
                        lineTo(cx + dir * 64f * scale, cy - 34f * scale)
                        lineTo(cx + dir * 50f * scale, cy - 4f * scale)
                        lineTo(cx + dir * 60f * scale, cy + 14f * scale)
                        lineTo(cx + dir * 26f * scale, cy + 12f * scale)
                        close()
                    }
                    drawPath(fin, primary.copy(alpha = 0.85f))
                    drawPath(fin, InkBlack, style = inkStroke(inkWidth))
                    drawLine(accent, Offset(cx + dir * 30f * scale, cy), Offset(cx + dir * 56f * scale, cy - 22f * scale), strokeWidth = inkWidth * 0.7f)
                }
            }

            "wing_tentacles" -> {
                for (i in 0..2) {
                    val dir = if (i % 2 == 0) 1f else -1f
                    val yOff = (i - 1) * 14f * scale
                    val tentacle = Path().apply {
                        moveTo(cx + dir * 20f * scale, cy + yOff)
                        quadraticTo(cx + dir * 55f * scale, cy + yOff - 24f * scale, cx + dir * 64f * scale, cy + yOff + 6f * scale)
                        quadraticTo(cx + dir * 48f * scale, cy + yOff + 14f * scale, cx + dir * 20f * scale, cy + yOff + 8f * scale)
                        close()
                    }
                    drawPath(tentacle, primary)
                    drawPath(tentacle, InkBlack, style = inkStroke(inkWidth))
                    drawCircle(accent, radius = 3.5f * scale, center = Offset(cx + dir * 48f * scale, cy + yOff - 4f * scale))
                }
            }

            "wing_spell_scrolls" -> {
                for (dir in listOf(-1f, 1f)) {
                    val x = cx + dir * 46f * scale
                    val y = cy - 10f * scale
                    drawRoundRect(
                        color = primary,
                        topLeft = Offset(x - 10f * scale, y - 18f * scale),
                        size = Size(20f * scale, 34f * scale),
                        cornerRadius = CornerRadius(4f * scale, 4f * scale),
                    )
                    drawRoundRect(
                        color = InkBlack,
                        topLeft = Offset(x - 10f * scale, y - 18f * scale),
                        size = Size(20f * scale, 34f * scale),
                        cornerRadius = CornerRadius(4f * scale, 4f * scale),
                        style = Stroke(inkWidth * 0.85f),
                    )
                    drawCircle(accent, radius = 4f * scale, center = Offset(x, y))
                }
            }

            "wing_ninja_scarf" -> {
                val scarf = Path().apply {
                    moveTo(cx + 16f * scale, cy - 16f * scale)
                    quadraticTo(cx + 58f * scale, cy - 30f * scale, cx + 68f * scale, cy - 6f * scale)
                    lineTo(cx + 54f * scale, cy + 4f * scale)
                    quadraticTo(cx + 42f * scale, cy - 12f * scale, cx + 16f * scale, cy - 4f * scale)
                    close()
                }
                drawPath(scarf, accent)
                drawPath(scarf, InkBlack, style = inkStroke(inkWidth))
            }

            "wing_axolotl" -> {
                for (dir in listOf(-1f, 1f)) {
                    for (j in -1..1) {
                        val angle = j * 0.35f
                        val endX = cx + dir * (44f + cos(angle) * 16f) * scale
                        val endY = cy + j * 14f * scale
                        drawLine(
                            color = accent,
                            start = Offset(cx + dir * 24f * scale, cy + 2f * scale),
                            end = Offset(endX, endY),
                            strokeWidth = 7f * scale,
                            cap = StrokeCap.Round,
                        )
                        drawCircle(primary, radius = 5f * scale, center = Offset(endX, endY))
                        drawCircle(InkBlack, radius = 5f * scale, center = Offset(endX, endY), style = Stroke(inkWidth * 0.65f))
                    }
                }
            }

            "wing_nine_tails" -> {
                for (i in 0..4) {
                    val spread = (i - 2) * 0.36f
                    val tipX = cx + (30f + cos(spread) * 34f) * scale
                    val tipY = cy + (sin(spread) * 36f - 10f) * scale
                    val tail = Path().apply {
                        moveTo(cx + 16f * scale, cy + 12f * scale)
                        quadraticTo(cx + 42f * scale, cy + sin(spread) * 18f * scale, tipX, tipY)
                        quadraticTo(cx + 34f * scale, cy + sin(spread) * 28f * scale + 12f * scale, cx + 14f * scale, cy + 18f * scale)
                        close()
                    }
                    drawPath(tail, if (i % 2 == 0) primary else accent)
                    drawPath(tail, InkBlack, style = inkStroke(inkWidth * 0.8f))
                }
            }

            "wing_bat" -> {
                for (dir in listOf(-1f, 1f)) {
                    val bat = Path().apply {
                        moveTo(cx + dir * 20f * scale, cy - 4f * scale)
                        lineTo(cx + dir * 64f * scale, cy - 34f * scale)
                        quadraticTo(cx + dir * 56f * scale, cy - 6f * scale, cx + dir * 62f * scale, cy + 10f * scale)
                        quadraticTo(cx + dir * 44f * scale, cy + 4f * scale, cx + dir * 38f * scale, cy + 18f * scale)
                        quadraticTo(cx + dir * 28f * scale, cy + 8f * scale, cx + dir * 20f * scale, cy + 10f * scale)
                        close()
                    }
                    drawPath(bat, primary)
                    drawPath(bat, InkBlack, style = inkStroke(inkWidth))
                }
            }

            "wing_jetpack" -> {
                for (dir in listOf(-1f, 1f)) {
                    val px = cx + dir * 34f * scale
                    drawRoundRect(
                        color = primary,
                        topLeft = Offset(px - 9f * scale, cy - 16f * scale),
                        size = Size(18f * scale, 32f * scale),
                        cornerRadius = CornerRadius(6f * scale, 6f * scale),
                    )
                    drawRoundRect(
                        color = InkBlack,
                        topLeft = Offset(px - 9f * scale, cy - 16f * scale),
                        size = Size(18f * scale, 32f * scale),
                        cornerRadius = CornerRadius(6f * scale, 6f * scale),
                        style = Stroke(inkWidth * 0.9f),
                    )
                    val flame = Path().apply {
                        moveTo(px - 6f * scale, cy + 17f * scale)
                        lineTo(px, cy + 34f * scale)
                        lineTo(px + 6f * scale, cy + 17f * scale)
                        close()
                    }
                    drawPath(flame, accent)
                }
            }

            "wing_leaf_vine" -> {
                val vine = Path().apply {
                    moveTo(cx + 22f * scale, cy + 14f * scale)
                    quadraticTo(cx + 56f * scale, cy + 4f * scale, cx + 52f * scale, cy - 26f * scale)
                }
                drawPath(vine, primary, style = Stroke(width = inkWidth * 1.4f, cap = StrokeCap.Round))
                val leaf = Path().apply {
                    moveTo(cx + 52f * scale, cy - 26f * scale)
                    quadraticTo(cx + 72f * scale, cy - 38f * scale, cx + 62f * scale, cy - 14f * scale)
                    quadraticTo(cx + 52f * scale, cy - 10f * scale, cx + 52f * scale, cy - 26f * scale)
                }
                drawPath(leaf, accent)
                drawPath(leaf, InkBlack, style = inkStroke(inkWidth * 0.85f))
            }

            "wing_phoenix" -> { // solar plumes
                for (dir in listOf(-1f, 1f)) {
                    val plume = Path().apply {
                        moveTo(cx + dir * 20f * scale, cy - 4f * scale)
                        cubicTo(
                            cx + dir * 58f * scale, cy - 44f * scale,
                            cx + dir * 74f * scale, cy - 10f * scale,
                            cx + dir * 56f * scale, cy + 18f * scale,
                        )
                        quadraticTo(cx + dir * 36f * scale, cy + 14f * scale, cx + dir * 20f * scale, cy + 12f * scale)
                        close()
                    }
                    drawPath(plume, primary)
                    drawPath(plume, InkBlack, style = inkStroke(inkWidth))
                    drawCircle(accent, radius = 6f * scale, center = Offset(cx + dir * 48f * scale, cy - 12f * scale))
                }
            }

            else -> drawExtraWing(wingId, cx, cy, scale, primary, accent, inkWidth)
        }
    }
}

internal fun DrawScope.drawBodyPart(
    bodyId: String,
    cx: Float,
    cy: Float,
    scale: Float,
    inkWidth: Float,
) {
    val part = CatCatalog.getPart(bodyId)
    val primary = Color(part.primaryHex)
    val accent = Color(part.accentHex)

    val w = 54f * scale
    val h = 44f * scale

    // Main chubby cat loaf silhouette
    val bodyPath = Path().apply {
        moveTo(cx - w * 0.48f, cy + h * 0.42f)
        cubicTo(
            cx - w * 0.56f, cy - h * 0.15f,
            cx - w * 0.36f, cy - h * 0.52f,
            cx, cy - h * 0.50f,
        )
        cubicTo(
            cx + w * 0.36f, cy - h * 0.52f,
            cx + w * 0.56f, cy - h * 0.15f,
            cx + w * 0.48f, cy + h * 0.42f,
        )
        quadraticTo(cx, cy + h * 0.54f, cx - w * 0.48f, cy + h * 0.42f)
        close()
    }
    drawPath(bodyPath, primary)

    // Body pattern details
    when (bodyId) {
        "body_loaf" -> {
            drawOval(accent.copy(alpha = 0.45f), Offset(cx - 12f * scale, cy - 6f * scale), Size(24f * scale, 22f * scale))
        }
        "body_hoodie" -> {
            drawRoundRect(accent, Offset(cx - 16f * scale, cy + 2f * scale), Size(32f * scale, 14f * scale), CornerRadius(6f * scale))
            drawLine(accent, Offset(cx - 6f * scale, cy - 16f * scale), Offset(cx - 6f * scale, cy), strokeWidth = 2.5f * scale)
            drawLine(accent, Offset(cx + 6f * scale, cy - 16f * scale), Offset(cx + 6f * scale, cy), strokeWidth = 2.5f * scale)
        }
        "body_chrome" -> {
            drawRoundRect(accent, Offset(cx - 14f * scale, cy - 10f * scale), Size(28f * scale, 18f * scale), CornerRadius(4f * scale))
            drawCircle(ParchmentCream, radius = 4f * scale, center = Offset(cx, cy - 1f * scale))
        }
        "body_ooze" -> {
            drawCircle(accent, radius = 6f * scale, center = Offset(cx - 10f * scale, cy))
            drawCircle(accent, radius = 4.5f * scale, center = Offset(cx + 12f * scale, cy + 6f * scale))
            drawCircle(primary, radius = 5f * scale, center = Offset(cx - 18f * scale, cy + 18f * scale))
        }
        "body_wizard_robe" -> {
            drawCircle(accent, radius = 4.5f * scale, center = Offset(cx - 10f * scale, cy - 2f * scale))
            drawCircle(accent, radius = 3.5f * scale, center = Offset(cx + 11f * scale, cy + 6f * scale))
            drawCircle(accent, radius = 4f * scale, center = Offset(cx + 2f * scale, cy - 12f * scale))
        }
        "body_corsair" -> {
            drawLine(accent, Offset(cx - 20f * scale, cy - 14f * scale), Offset(cx + 20f * scale, cy + 12f * scale), strokeWidth = 5f * scale)
            drawCircle(accent, radius = 4f * scale, center = Offset(cx, cy + 8f * scale))
        }
        "body_dino" -> {
            for (i in -1..1) {
                drawOval(accent, Offset(cx + i * 11f * scale - 4f * scale, cy - 8f * scale), Size(8f * scale, 12f * scale))
            }
        }
        "body_sphinx" -> {
            drawArc(accent, 0f, 180f, false, Offset(cx - 18f * scale, cy - 22f * scale), Size(36f * scale, 22f * scale), style = Stroke(5f * scale))
        }
        "body_studded" -> {
            drawLine(accent, Offset(cx - 16f * scale, cy - 16f * scale), Offset(cx + 16f * scale, cy + 14f * scale), strokeWidth = 4f * scale)
            drawCircle(ParchmentCream, radius = 2.5f * scale, center = Offset(cx - 8f * scale, cy - 8f * scale))
            drawCircle(ParchmentCream, radius = 2.5f * scale, center = Offset(cx + 6f * scale, cy + 4f * scale))
        }
        "body_flight_suit" -> {
            drawLine(accent, Offset(cx, cy - 20f * scale), Offset(cx, cy + 18f * scale), strokeWidth = 3f * scale)
            drawRect(accent, Offset(cx + 6f * scale, cy - 8f * scale), Size(10f * scale, 7f * scale))
        }
        "body_terracotta" -> {
            drawRect(accent, Offset(cx - 26f * scale, cy - 20f * scale), Size(52f * scale, 9f * scale))
            drawRect(InkBlack, Offset(cx - 26f * scale, cy - 20f * scale), Size(52f * scale, 9f * scale), style = Stroke(inkWidth * 0.8f))
        }
        "body_astral" -> {
            drawCircle(accent, radius = 5f * scale, center = Offset(cx - 11f * scale, cy - 5f * scale))
            drawCircle(accent, radius = 3.5f * scale, center = Offset(cx + 10f * scale, cy + 4f * scale))
            drawCircle(ParchmentCream, radius = 2.2f * scale, center = Offset(cx + 4f * scale, cy - 11f * scale))
        }
        else -> drawExtraBodyPattern(bodyId, cx, cy, scale, primary, accent, inkWidth)
    }

    drawPath(bodyPath, InkBlack, style = inkStroke(inkWidth))

    // Cute front paws
    for (dir in listOf(-1f, 1f)) {
        val px = cx + dir * 13f * scale
        val py = cy + h * 0.40f
        drawOval(primary, Offset(px - 7f * scale, py - 5f * scale), Size(14f * scale, 10f * scale))
        drawOval(InkBlack, Offset(px - 7f * scale, py - 5f * scale), Size(14f * scale, 10f * scale), style = Stroke(inkWidth * 0.85f))
    }
}

internal fun DrawScope.drawHeadPart(
    headId: String,
    cx: Float,
    cy: Float,
    scale: Float,
    blinkFactor: Float,
    inkWidth: Float,
) {
    val part = CatCatalog.getPart(headId)
    val primary = Color(part.primaryHex)
    val accent = Color(part.accentHex)
    val r = 27f * scale

    // Special back-head aura for Solar Lion mane
    if (headId == "head_solar_lion") {
        val spikes = 12
        val manePath = Path()
        for (i in 0 until spikes * 2) {
            val angle = i * (PI / spikes)
            val rad = if (i % 2 == 0) r * 1.48f else r * 1.12f
            val x = cx + cos(angle).toFloat() * rad
            val y = cy + sin(angle).toFloat() * rad
            if (i == 0) manePath.moveTo(x, y) else manePath.lineTo(x, y)
        }
        manePath.close()
        drawPath(manePath, accent)
        drawPath(manePath, InkBlack, style = inkStroke(inkWidth * 0.9f))
    }

    // Cat ears (unless slime or hammerhead replaces them)
    if (headId != "head_slime" && headId != "head_shark") {
        for (dir in listOf(-1f, 1f)) {
            val ear = Path().apply {
                moveTo(cx + dir * r * 0.28f, cy - r * 0.72f)
                lineTo(cx + dir * r * 0.92f, cy - r * 1.32f)
                lineTo(cx + dir * r * 0.92f, cy - r * 0.28f)
                close()
            }
            drawPath(ear, primary)
            drawPath(ear, InkBlack, style = inkStroke(inkWidth))
        }
    }

    // Main head shape
    when (headId) {
        "head_shark" -> {
            // Hammerhead T-bar cat head
            drawRoundRect(primary, Offset(cx - r * 1.45f, cy - r * 0.65f), Size(r * 2.9f, r * 0.8f), CornerRadius(12f * scale))
            drawRoundRect(InkBlack, Offset(cx - r * 1.45f, cy - r * 0.65f), Size(r * 2.9f, r * 0.8f), CornerRadius(12f * scale), style = Stroke(inkWidth))
            drawOval(primary, Offset(cx - r * 0.88f, cy - r * 0.55f), Size(r * 1.76f, r * 1.48f))
            drawOval(InkBlack, Offset(cx - r * 0.88f, cy - r * 0.55f), Size(r * 1.76f, r * 1.48f), style = Stroke(inkWidth))
        }
        "head_slime" -> {
            val slime = Path().apply {
                moveTo(cx - r, cy)
                cubicTo(cx - r, cy - r * 1.15f, cx + r, cy - r * 1.15f, cx + r, cy)
                lineTo(cx + r * 1.05f, cy + r * 0.7f)
                quadraticTo(cx + r * 0.6f, cy + r * 1.1f, cx + r * 0.35f, cy + r * 0.75f)
                quadraticTo(cx, cy + r * 1.15f, cx - r * 0.3f, cy + r * 0.75f)
                quadraticTo(cx - r * 0.7f, cy + r * 1.1f, cx - r * 1.05f, cy + r * 0.7f)
                close()
            }
            drawPath(slime, primary)
            drawPath(slime, InkBlack, style = inkStroke(inkWidth))
        }
        else -> {
            drawOval(primary, Offset(cx - r * 1.08f, cy - r * 0.86f), Size(r * 2.16f, r * 1.76f))
            drawOval(InkBlack, Offset(cx - r * 1.08f, cy - r * 0.86f), Size(r * 2.16f, r * 1.76f), style = Stroke(inkWidth))
        }
    }

    // Eyes (cyclops vs cyborg visor vs pirate patch vs classic cute eyes)
    val eyeOpenHeight = (7.5f * (1f - blinkFactor * 0.85f)).coerceAtLeast(1.2f) * scale
    when (headId) {
        "head_cyclops" -> {
            drawCircle(ParchmentCream, radius = 11f * scale, center = Offset(cx, cy - 3f * scale))
            drawCircle(InkBlack, radius = 11f * scale, center = Offset(cx, cy - 3f * scale), style = Stroke(inkWidth))
            drawCircle(InkBlack, radius = 5f * scale, center = Offset(cx, cy - 3f * scale))
            drawCircle(ParchmentCream, radius = 1.8f * scale, center = Offset(cx - 2f * scale, cy - 5f * scale))
        }
        "head_cyborg" -> {
            drawRoundRect(accent, Offset(cx - 21f * scale, cy - 10f * scale), Size(42f * scale, 13f * scale), CornerRadius(6f * scale))
            drawRoundRect(InkBlack, Offset(cx - 21f * scale, cy - 10f * scale), Size(42f * scale, 13f * scale), CornerRadius(6f * scale), style = Stroke(inkWidth * 0.85f))
            drawLine(Color(0xFFFF4D6D), Offset(cx - 14f * scale, cy - 3.5f * scale), Offset(cx + 14f * scale, cy - 3.5f * scale), strokeWidth = 3f * scale, cap = StrokeCap.Round)
        }
        else -> {
            val eyeOffsetX = if (headId == "head_shark") 26f * scale else 11f * scale
            val eyeOffsetY = if (headId == "head_shark") -8f * scale else -3f * scale
            drawOval(InkBlack, Offset(cx - eyeOffsetX - 4.5f * scale, cy + eyeOffsetY - eyeOpenHeight * 0.5f), Size(9f * scale, eyeOpenHeight))
            if (headId == "head_pirate") {
                drawLine(InkBlack, Offset(cx - 22f * scale, cy - 15f * scale), Offset(cx + 24f * scale, cy + 2f * scale), strokeWidth = 2.8f * scale)
                drawCircle(InkBlack, radius = 7.5f * scale, center = Offset(cx + eyeOffsetX, cy + eyeOffsetY))
            } else {
                drawOval(InkBlack, Offset(cx + eyeOffsetX - 4.5f * scale, cy + eyeOffsetY - eyeOpenHeight * 0.5f), Size(9f * scale, eyeOpenHeight))
            }
            if (blinkFactor < 0.5f) {
                drawCircle(ParchmentCream, radius = 1.8f * scale, center = Offset(cx - eyeOffsetX - 1.5f * scale, cy + eyeOffsetY - 1.5f * scale))
                if (headId != "head_pirate") {
                    drawCircle(ParchmentCream, radius = 1.8f * scale, center = Offset(cx + eyeOffsetX - 1.5f * scale, cy + eyeOffsetY - 1.5f * scale))
                }
            }
        }
    }

    // Cute :3 cat mouth & nose + whiskers
    val mouthY = cy + 7f * scale
    drawOval(Color(0xFFE07A5F), Offset(cx - 3.5f * scale, mouthY - 3f * scale), Size(7f * scale, 5f * scale))
    val mouthPath = Path().apply {
        moveTo(cx - 7f * scale, mouthY + 3f * scale)
        quadraticTo(cx - 3.5f * scale, mouthY + 7f * scale, cx, mouthY + 3f * scale)
        quadraticTo(cx + 3.5f * scale, mouthY + 7f * scale, cx + 7f * scale, mouthY + 3f * scale)
    }
    drawPath(mouthPath, InkBlack, style = Stroke(width = inkWidth * 0.75f, cap = StrokeCap.Round))
    for (dir in listOf(-1f, 1f)) {
        drawLine(InkBlack, Offset(cx + dir * 16f * scale, mouthY), Offset(cx + dir * 32f * scale, mouthY - 3f * scale), strokeWidth = inkWidth * 0.55f, cap = StrokeCap.Round)
        drawLine(InkBlack, Offset(cx + dir * 16f * scale, mouthY + 4f * scale), Offset(cx + dir * 31f * scale, mouthY + 6f * scale), strokeWidth = inkWidth * 0.55f, cap = StrokeCap.Round)
    }

    // Signature Head Accessories
    when (headId) {
        "head_beanie" -> {
            drawArc(accent, 180f, 180f, true, Offset(cx - r * 0.92f, cy - r * 1.28f), Size(r * 1.84f, r * 1.25f))
            drawArc(InkBlack, 180f, 180f, true, Offset(cx - r * 0.92f, cy - r * 1.28f), Size(r * 1.84f, r * 1.25f), style = Stroke(inkWidth))
            drawRoundRect(accent, Offset(cx - r * 0.98f, cy - r * 0.78f), Size(r * 1.96f, 9f * scale), CornerRadius(4f * scale))
            drawRoundRect(InkBlack, Offset(cx - r * 0.98f, cy - r * 0.78f), Size(r * 1.96f, 9f * scale), CornerRadius(4f * scale), style = Stroke(inkWidth * 0.85f))
        }
        "head_wizard" -> {
            val hat = Path().apply {
                moveTo(cx - 26f * scale, cy - 16f * scale)
                lineTo(cx + 26f * scale, cy - 16f * scale)
                lineTo(cx + 12f * scale, cy - 22f * scale)
                lineTo(cx + 3f * scale, cy - 52f * scale)
                lineTo(cx - 14f * scale, cy - 22f * scale)
                close()
            }
            drawPath(hat, accent)
            drawPath(hat, InkBlack, style = inkStroke(inkWidth))
            drawCircle(GoldCompleted, radius = 3.5f * scale, center = Offset(cx - 2f * scale, cy - 30f * scale))
        }
        "head_pirate" -> {
            drawArc(accent, 180f, 180f, true, Offset(cx - r * 0.98f, cy - r * 1.08f), Size(r * 1.96f, r * 0.9f))
            drawArc(InkBlack, 180f, 180f, true, Offset(cx - r * 0.98f, cy - r * 1.08f), Size(r * 1.96f, r * 0.9f), style = Stroke(inkWidth * 0.9f))
        }
        "head_emo" -> {
            val bangs = Path().apply {
                moveTo(cx - 25f * scale, cy - 12f * scale)
                quadraticTo(cx - 6f * scale, cy - 30f * scale, cx + 22f * scale, cy - 16f * scale)
                lineTo(cx + 10f * scale, cy + 4f * scale)
                lineTo(cx - 4f * scale, cy - 4f * scale)
                lineTo(cx - 18f * scale, cy + 5f * scale)
                close()
            }
            drawPath(bangs, primary)
            drawPath(bangs, InkBlack, style = inkStroke(inkWidth * 0.85f))
        }
        "head_aviator" -> {
            drawRoundRect(accent, Offset(cx - 22f * scale, cy - 25f * scale), Size(18f * scale, 12f * scale), CornerRadius(5f * scale))
            drawRoundRect(accent, Offset(cx + 4f * scale, cy - 25f * scale), Size(18f * scale, 12f * scale), CornerRadius(5f * scale))
            drawRoundRect(InkBlack, Offset(cx - 22f * scale, cy - 25f * scale), Size(18f * scale, 12f * scale), CornerRadius(5f * scale), style = Stroke(inkWidth * 0.8f))
            drawRoundRect(InkBlack, Offset(cx + 4f * scale, cy - 25f * scale), Size(18f * scale, 12f * scale), CornerRadius(5f * scale), style = Stroke(inkWidth * 0.8f))
        }
        "head_sprout" -> {
            drawLine(accent, Offset(cx, cy - r * 0.85f), Offset(cx, cy - r * 1.45f), strokeWidth = 3.5f * scale, cap = StrokeCap.Round)
            drawOval(accent, Offset(cx - 12f * scale, cy - r * 1.68f), Size(13f * scale, 8f * scale))
            drawOval(accent, Offset(cx, cy - r * 1.72f), Size(13f * scale, 8f * scale))
            drawOval(InkBlack, Offset(cx - 12f * scale, cy - r * 1.68f), Size(13f * scale, 8f * scale), style = Stroke(inkWidth * 0.7f))
            drawOval(InkBlack, Offset(cx, cy - r * 1.72f), Size(13f * scale, 8f * scale), style = Stroke(inkWidth * 0.7f))
        }
        else -> drawExtraHeadAccessory(headId, cx, cy, scale, r, primary, accent, inkWidth)
    }
}
