package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.sin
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

/** A quick flick of one ear every few seconds (degrees, 0 most of the time). */
private fun earTwitch(dir: Float, time: Float): Float {
    val cyc = (time * 0.23f + (if (dir > 0f) 0.41f else 0f)) % 1f
    return if (cyc < 0.07f) sin(cyc / 0.07f * 9.42f) * 9f * dir else 0f
}

internal fun Pen.drawEars(coat: CoatLook, time: Float = 0f) {
    for (dir in floatArrayOf(-1f, 1f)) {
        var c = coat.base
        if (coat.pattern == CoatPattern.POINTS) c = coat.dark
        if (coat.pattern == CoatPattern.CALICO) c = if (dir < 0f) coat.spot else coat.dark
        val ear = earPath(dir)
        val inner = earInner(dir)
        d.rotate(degrees = earTwitch(dir, time), pivot = pt(dir * 20f, -48f)) {
            fill(ear, c)
            clip(ear) {
                // bottom shading so ears feel round, light on the outer edge
                oval(dir * 20f, -42f, 14f, 10f, c.shade(0.2f), ol = false)
                paint(ear, brushL(dir * 36f, -72f, dir * 10f, -52f, glowOf(c).copy(alpha = 0.34f), c.copy(alpha = 0f), shadowOf(c).copy(alpha = 0.3f)))
            }
            fill(inner, EarPink.tint(0.1f).copy(alpha = 0.9f))
            clip(inner) {
                paint(inner, brushV(-67f, -44f, EarPink.tint(0.45f).copy(alpha = 0.5f), EarPink.copy(alpha = 0f), shadowOf(EarPink).copy(alpha = 0.55f)))
                // a few light fur wisps inside the ear
                ticks(
                    floatArrayOf(
                        dir * 15f, -54f, dir * 20f, -62f,
                        dir * 19f, -53f, dir * 23f, -63f,
                        dir * 23f, -52f, dir * 26f, -62f,
                    ),
                    coat.light.copy(alpha = 0.85f), 1.1f,
                )
            }
            outline(ear)
        }
    }
}

/** Head shape + fur pattern + muzzle. Face (eyes/nose/mouth) is drawn by [drawFace]. */
internal fun Pen.drawHeadBase(coat: CoatLook) {
    val head = headPath()
    // fluffy cheek tufts stick out behind the head
    for (dir in floatArrayOf(-1f, 1f)) {
        val tuft = path {
            m(dir * 30f, -29f)
            q(dir * 36f, -30f, dir * 38.5f, -25f)
            q(dir * 35.5f, -24.5f, dir * 34f, -21.5f)
            q(dir * 38f, -18.5f, dir * 35.5f, -14f)
            q(dir * 30f, -14.5f, dir * 27f, -10f)
            l(dir * 20f, -14f)
            z()
        }
        shape(tuft, if (coat.pattern == CoatPattern.POINTS) coat.dark else coat.base, 0.9f)
    }
    fill(head, coat.base)
    clip(head) {
        when (coat.pattern) {
            CoatPattern.TABBY -> {
                taper(0f, -58f, 0f, -43f, 4.2f, 0f, coat.dark)
                taper(-8f, -57.5f, -6.5f, -47f, 3.4f, 1f, coat.dark)
                taper(8f, -57.5f, 6.5f, -47f, 3.4f, -1f, coat.dark)
                for (dir in floatArrayOf(-1f, 1f)) {
                    taper(dir * 37f, -39f, dir * 25f, -35.5f, 3.6f, dir * 1.2f, coat.dark)
                    taper(dir * 37f, -31.5f, dir * 25f, -29.5f, 3.4f, dir * 1.0f, coat.dark)
                    taper(dir * 37f, -24f, dir * 26f, -24f, 3.0f, 0f, coat.dark)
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
        // volume: coloured light from the top left, shadow under the chin and on the right cheek
        paint(head, brushV(-57f, -6f, glowOf(coat.base).copy(alpha = 0.36f), coat.base.copy(alpha = 0f), coat.base.copy(alpha = 0f), shadowOf(coat.base).copy(alpha = 0.5f)))
        paint(head, brushH(-34f, 36f, coat.base.copy(alpha = 0f), coat.base.copy(alpha = 0f), shadowOf(coat.base).copy(alpha = 0.3f)))
        ovalBrush(-14f, -46f, 21f, 14f, brushR(-14f, -46f, 21f, Color.White.copy(alpha = 0.34f), Color.White.copy(alpha = 0f)))
        // fur: a few light flicks on the forehead and dark ones at the cheeks
        ticks(
            floatArrayOf(-9f, -51f, -12f, -45f, -3f, -53f, -5f, -47f, 6f, -53f, 4f, -47f, 13f, -51f, 10f, -45f),
            glowOf(coat.base).copy(alpha = 0.5f), 1.0f,
        )
        ticks(
            floatArrayOf(-30f, -16f, -25f, -12f, 30f, -16f, 25f, -12f, -22f, -9f, -17f, -8f, 22f, -9f, 17f, -8f),
            shadowOf(coat.base).copy(alpha = 0.4f), 1.0f,
        )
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
    /** -1..1: where the pupils look (side to side). */
    gaze: Float = 0f,
    /** Seconds, makes the whiskers sway a little. */
    time: Float = 0f,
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
            // iris: dark at the top (lid shadow), glowing at the bottom
            ovalBrush(ex, ey, 5.7f, 6.5f, brushV(ey - 6.5f, ey + 6.5f, shadowOf(coat.eye).copy(alpha = 0.8f), coat.eye.copy(alpha = 0f), glowOf(coat.eye).copy(alpha = 0.55f)))
            val gz = gaze * 1.3f
            oval(ex + dir * 0.3f + gz, ey + 0.4f, 3.3f, 4.8f, Color(0xFF16101A), ol = false)
            circle(ex - dir * 1.5f + gz * 0.6f, ey - 2.4f, 1.8f, Color.White, ol = false)
            circle(ex + dir * 1.6f + gz * 0.6f, ey + 2.0f, 0.85f, Color.White, ol = false)
            // heavy upper lid line with a little flick at the outer corner
            strokePath(path { m(ex - 6.2f, ey - 1.6f); q(ex, ey - 9.2f, ex + 6.2f, ey - 1.6f) }, inkColor, 1.7f)
            inkLine(ex + dir * 5.8f, ey - 2.4f, ex + dir * 8f, ey - 4.4f, 0.8f)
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
    if (sil == null) circle(-0.9f, -24.1f, 0.75f, Color.White.copy(alpha = 0.7f), ol = false)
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
    val dark = coat.base.red * 0.3f + coat.base.green * 0.59f + coat.base.blue * 0.11f < 0.24f
    val wc = if (dark && sil == null) Color(0xFFE6DDF0).copy(alpha = 0.6f) else inkColor.copy(alpha = 0.45f)
    for (dir in floatArrayOf(-1f, 1f)) {
        val sw = sin(time * 1.7f + dir) * 0.7f
        strokePath(path { m(dir * 19f, -22f); q(dir * 30f, -26.5f + sw, dir * 40f, -26f + sw * 2f) }, wc, 0.75f)
        strokePath(path { m(dir * 19f, -19.5f); q(dir * 30f, -20.5f + sw, dir * 41f, -19.5f + sw * 2f) }, wc, 0.75f)
        strokePath(path { m(dir * 19f, -17f); q(dir * 30f, -15f + sw, dir * 39f, -12f + sw * 2f) }, wc, 0.75f)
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
