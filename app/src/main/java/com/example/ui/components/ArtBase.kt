package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import com.example.game.CoatPattern

private val EarPink = Color(0xFFE79BA6)
private val NosePink = Color(0xFFE8838F)
private val Blush = Color(0xFFFF8FA3)

// ------------------------------------------------------------------ shapes

internal fun Pen.headPath(): Path = path {
    m(0f, -57f)
    c(19f, -57f, 35f, -47f, 34f, -30f)
    c(33f, -14f, 17f, -6f, 0f, -6f)
    c(-17f, -6f, -33f, -14f, -34f, -30f)
    c(-35f, -47f, -19f, -57f, 0f, -57f)
    z()
}

internal fun Pen.bodyPath(): Path = path {
    m(-17f, -12f)
    c(-31f, -6f, -34f, 19f, -21f, 27f)
    q(0f, 33f, 21f, 27f)
    c(34f, 19f, 31f, -6f, 17f, -12f)
    z()
}

private fun Pen.earPath(dir: Float): Path = path {
    m(dir * 34f, -35f)
    c(dir * 37f, -52f, dir * 33f, -66f, dir * 25f, -73f)
    c(dir * 18f, -68f, dir * 12f, -61f, dir * 8f, -55f)
    z()
}

private fun Pen.earInner(dir: Float): Path = path {
    m(dir * 29f, -44f)
    c(dir * 31f, -54f, dir * 28f, -62f, dir * 25f, -66f)
    c(dir * 20f, -62f, dir * 16f, -58f, dir * 14f, -55f)
    z()
}

// ------------------------------------------------------------------- head

internal fun Pen.drawEars(coat: CoatLook, time: Float = 0f) {
    for (dir in floatArrayOf(-1f, 1f)) {
        var c = coat.base
        if (coat.pattern == CoatPattern.POINTS) c = coat.dark
        if (coat.pattern == CoatPattern.CALICO) c = if (dir < 0f) coat.spot else coat.dark
        val ear = earPath(dir)
        fill(ear, c)
        clip(ear) {
            // bottom shading so ears feel round
            oval(dir * 20f, -42f, 14f, 10f, c.shade(0.2f), ol = false)
        }
        fill(earInner(dir), EarPink.tint(0.1f).copy(alpha = 0.9f))
        outline(ear)
    }
}

/** Head shape + fur pattern + muzzle. Face (eyes/nose/mouth) is drawn by [drawFace]. */
internal fun Pen.drawHeadBase(coat: CoatLook) {
    val head = headPath()
    fill(head, coat.base)
    clip(head) {
        when (coat.pattern) {
            CoatPattern.TABBY -> {
                for (x in floatArrayOf(-8f, 0f, 8f)) {
                    val len = if (x == 0f) 13f else 9f
                    strokePath(path { m(x, -58f); q(x * 0.9f, -58f + len * 0.5f, x * 0.8f, -58f + len) }, coat.dark, 2.6f)
                }
                for (dir in floatArrayOf(-1f, 1f)) {
                    strokePath(path { m(dir * 36f, -38f); l(dir * 27f, -35f) }, coat.dark, 2.3f)
                    strokePath(path { m(dir * 36f, -31f); l(dir * 26f, -29f) }, coat.dark, 2.3f)
                    strokePath(path { m(dir * 36f, -24f); l(dir * 27f, -24f) }, coat.dark, 2.3f)
                }
            }
            CoatPattern.TUXEDO -> {
                fill(path {
                    m(-6f, -52f); q(-5f, -38f, -18f, -24f); q(-14f, -6f, 0f, -6f)
                    q(14f, -6f, 18f, -24f); q(5f, -38f, 6f, -52f); q(0f, -57f, -6f, -52f); z()
                }, coat.light)
            }
            CoatPattern.CALICO -> {
                oval(-21f, -47f, 17f, 15f, coat.spot, ol = false)
                oval(24f, -46f, 15f, 14f, coat.dark, ol = false)
            }
            CoatPattern.POINTS -> {
                oval(0f, -23f, 23f, 18f, coat.dark.copy(alpha = 0.78f), ol = false)
            }
            CoatPattern.SPOTS -> {
                val spots = arrayOf(
                    floatArrayOf(-23f, -45f, 2.8f), floatArrayOf(25f, -41f, 2.5f), floatArrayOf(-28f, -29f, 2.2f),
                    floatArrayOf(4f, -51f, 2.4f), floatArrayOf(17f, -52f, 2f), floatArrayOf(-11f, -53f, 2f),
                    floatArrayOf(29f, -26f, 2.1f),
                )
                for (sp in spots) oval(sp[0], sp[1], sp[2], sp[2] * 0.85f, coat.dark, ol = false)
            }
            CoatPattern.SOLID -> Unit
        }
        // soft lower shading + top-left highlight
        oval(0f, -1f, 42f, 15f, Color(0xFF3A1E2E).copy(alpha = 0.14f), ol = false)
        oval(-15f, -50f, 10f, 3.6f, Color.White.copy(alpha = 0.28f), ol = false)
    }
    outline(head, 1.1f)
}

internal fun Pen.drawMuzzle(coat: CoatLook) {
    val c = if (coat.pattern == CoatPattern.POINTS) coat.light.copy(alpha = 0.95f) else coat.light
    oval(0f, -18.5f, 12.5f, 8.5f, c, ol = false)
}

/** Simple sketchy face like the vertical reference: small dark eyes, tiny nose, "w" mouth. */
internal fun Pen.drawFace(
    coat: CoatLook,
    headKind: String,
    blink: Float,
    showMouth: Boolean = true,
    tongue: Boolean = false,
    open: Boolean = false,
) {
    drawMuzzle(coat)
    for (dir in floatArrayOf(-1f, 1f)) oval(dir * 25f, -21f, 4.4f, 2.8f, Blush.copy(alpha = 0.30f), ol = false)

    val closed = blink > 0.5f
    for (dir in floatArrayOf(-1f, 1f)) {
        val ex = dir * 12.5f
        val ey = -31f
        if (closed) {
            strokePath(path { m(ex - 5f, ey + 0.5f); q(ex, ey + 4.2f, ex + 5f, ey + 0.5f) }, inkColor, 1.7f)
        } else if (open) {
            // surprised: round white eyes with a small pupil
            oval(ex, ey, 5.4f, 6.2f, Color.White, ol = true, w = 0.9f)
            circle(ex, ey + 0.6f, 2.4f, Color(0xFF1B1418), ol = false)
            circle(ex - 0.8f, ey - 0.6f, 0.9f, Color.White, ol = false)
        } else {
            // big storybook eyes: coloured iris, dark pupil, two sparkles
            oval(ex, ey, 5.9f, 6.7f, coat.eye, ol = true, w = 1.0f)
            oval(ex + dir * 0.3f, ey + 0.4f, 3.3f, 4.8f, Color(0xFF16101A), ol = false)
            circle(ex - dir * 1.5f, ey - 2.4f, 1.8f, Color.White, ol = false)
            circle(ex + dir * 1.6f, ey + 2.0f, 0.85f, Color.White, ol = false)
            if (headKind == "sleepy") {
                val lid = path {
                    m(ex - 6f, ey - 8f); l(ex + 6f, ey - 8f); l(ex + 6f, ey - 0.4f)
                    q(ex, ey + 2.0f, ex - 6f, ey - 0.4f); z()
                }
                fill(lid, coat.base)
                strokePath(path { m(ex - 6f, ey - 0.4f); q(ex, ey + 2.2f, ex + 6f, ey - 0.4f) }, inkColor, 1.5f)
            }
        }
    }

    val nose = path {
        m(-3.2f, -24.2f); q(0f, -25.8f, 3.2f, -24.2f); q(2.2f, -21.4f, 0f, -20.4f); q(-2.2f, -21.4f, -3.2f, -24.2f); z()
    }
    shape(nose, NosePink, 0.7f)
    if (showMouth) {
        strokePath(path { m(0f, -20.2f); l(0f, -18.4f) }, inkColor, 0.9f)
        if (open) {
            val mouth = path { m(-4.2f, -17.6f); q(0f, -9.4f, 4.2f, -17.6f); q(0f, -15.6f, -4.2f, -17.6f); z() }
            shape(mouth, Color(0xFF7A2E3E), 0.8f)
            oval(0f, -13.4f, 2.4f, 1.4f, Color(0xFFFF8FA3), ol = false)
        } else {
            strokePath(path { m(-5f, -17.4f); q(-2.5f, -14.4f, 0f, -18.2f); q(2.5f, -14.4f, 5f, -17.4f) }, inkColor, 0.95f)
            if (tongue) {
                val tg = path { m(-1.8f, -15.6f); l(-1.8f, -12.4f); q(0f, -10.6f, 1.8f, -12.4f); l(1.8f, -15.6f); z() }
                shape(tg, Color(0xFFFF8FA3), 0.6f)
                line(0f, -15.2f, 0f, -12.6f, Color(0xFFD9576F), 0.6f)
            }
        }
    }
    val wc = inkColor.copy(alpha = 0.45f)
    for (dir in floatArrayOf(-1f, 1f)) {
        line(dir * 19f, -22f, dir * 38f, -25f, wc, 0.75f)
        line(dir * 19f, -19.5f, dir * 39f, -19.5f, wc, 0.75f)
        line(dir * 19f, -17f, dir * 37f, -14.5f, wc, 0.75f)
    }
}

// ------------------------------------------------------------------- body

internal fun Pen.drawBodyBase(coat: CoatLook, bellyVisible: Boolean = true) {
    val body = bodyPath()
    fill(body, coat.base)
    clip(body) {
        if (bellyVisible) {
            if (coat.pattern == CoatPattern.TUXEDO) {
                oval(0f, 9f, 14f, 21f, coat.light, ol = false)
            } else {
                oval(0f, 13f, 13f, 14f, coat.light.copy(alpha = 0.85f), ol = false)
            }
        }
        when (coat.pattern) {
            CoatPattern.TABBY -> for (dir in floatArrayOf(-1f, 1f)) {
                for (y in floatArrayOf(-1f, 6f, 13f, 20f)) {
                    strokePath(path { m(dir * 36f, y); q(dir * 27f, y - 1.5f, dir * 21f, y + 1f) }, coat.dark, 2.4f)
                }
            }
            CoatPattern.CALICO -> {
                oval(-22f, 4f, 14f, 13f, coat.spot, ol = false)
                oval(21f, 17f, 13f, 12f, coat.dark, ol = false)
            }
            CoatPattern.SPOTS -> {
                val spots = arrayOf(
                    floatArrayOf(-22f, 2f), floatArrayOf(23f, 6f), floatArrayOf(-18f, 18f),
                    floatArrayOf(18f, 20f), floatArrayOf(-26f, 12f), floatArrayOf(27f, 14f),
                )
                for (sp in spots) oval(sp[0], sp[1], 2.9f, 2.5f, coat.dark, ol = false)
            }
            else -> Unit
        }
        oval(0f, 34f, 40f, 12f, Color(0xFF3A1E2E).copy(alpha = 0.14f), ol = false)
        oval(-17f, -2f, 4f, 11f, Color.White.copy(alpha = 0.18f), ol = false)
    }
}

internal fun Pen.drawBodyOutline() = outline(bodyPath(), 1.1f)

internal fun Pen.drawPaws(coat: CoatLook) {
    val c = when (coat.pattern) {
        CoatPattern.TUXEDO -> coat.light
        CoatPattern.POINTS -> coat.dark
        else -> coat.base
    }
    for (dir in floatArrayOf(-1f, 1f)) {
        oval(dir * 11.5f, 27f, 8.2f, 5.6f, c, ol = true, w = 0.95f)
        // toe lines
        for (k in -1..1) {
            if (sil == null) inkLine(dir * 11.5f + k * 2.8f, 27.6f, dir * 11.5f + k * 2.8f, 30f, 0.55f)
        }
    }
}
