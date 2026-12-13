package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import com.example.game.CoatPattern
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/**
 * Side-on cat body: a long "sausage" body, four animated legs, a tail from the rear and a
 * front-facing head on top (the head keeps all the hats, ears and faces of the sets).
 *
 * Everything is drawn facing RIGHT in cat units; the caller mirrors the canvas for left.
 */

/** What a cat is doing right now. Everything here is cheap to change every frame. */
internal class CatAnim(
    /** Seconds, drives breathing, tail and ear idle motion. */
    val time: Float = 0f,
    /** Gait cycle 0..1 (only used while [moving]). */
    val phase: Float = 0f,
    val moving: Boolean = false,
    /** Lying down like a loaf. */
    val rest: Boolean = false,
    val sleeping: Boolean = false,
    /** Picked up by the finger. */
    val held: Boolean = false,
    /** 0 = open eyes, 1 = closed. */
    val blink: Float = 0f,
    val tongue: Boolean = false,
)

private val BellyShade = Color(0xFF3A1E2E)

internal fun Pen.sideBodyPath(): Path = path {
    m(-50f, 4f)
    c(-53f, -14f, -36f, -25f, -8f, -25f)
    c(16f, -25f, 40f, -21f, 46f, -5f)
    c(52f, 10f, 42f, 25f, 18f, 26f)
    q(-12f, 29f, -36f, 26f)
    c(-49f, 24f, -53f, 14f, -50f, 4f)
    z()
}

private fun legColor(coat: CoatLook): Color = when (coat.pattern) {
    CoatPattern.TUXEDO -> coat.light
    CoatPattern.POINTS -> coat.dark
    else -> coat.base
}

/** One leg: hip -> foot, a tube with a paw on the end. */
private fun Pen.leg(hx: Float, hy: Float, angleDeg: Float, length: Float, lift: Float, color: Color) {
    val a = angleDeg * (PI.toFloat() / 180f)
    val fx = hx + sin(a) * length
    val fy = hy + cos(a) * length - lift
    val p = path { m(hx, hy); l(fx, fy) }
    tube(p, color, 8.6f)
    // paw
    oval(fx + 1.2f, fy + 0.6f, 6.4f, 3.7f, color.tint(0.12f), ol = true, w = 0.9f)
}

private fun Pen.drawLegs(coat: CoatLook, anim: CatAnim, far: Boolean) {
    if (anim.rest) return
    val base = legColor(coat)
    val c = if (far) base.shade(0.16f) else base
    val sx = if (far) -7f else 0f
    val tt = anim.time
    val ang: FloatArray
    val lift: FloatArray
    val len: Float
    if (anim.held) {
        len = 24f
        val sw = sin(tt * 7f) * 12f
        ang = if (far) floatArrayOf(-sw * 0.6f + 6f, sw * 0.6f - 4f) else floatArrayOf(sw, -sw)
        lift = floatArrayOf(0f, 0f)
        legPair(c, sx, ang, lift, len)
        return
    }
    len = 17f
    if (anim.moving) {
        val a = 2f * PI.toFloat() * anim.phase
        // diagonal trot: near-front + far-rear together, far-front + near-rear together
        val front = if (far) a + PI.toFloat() else a
        val rear = if (far) a else a + PI.toFloat()
        ang = floatArrayOf(sin(front) * 30f, sin(rear) * 30f)
        lift = floatArrayOf(max(0f, cos(front)) * 5f, max(0f, cos(rear)) * 5f)
    } else {
        ang = floatArrayOf(if (far) 3f else -2f, if (far) -3f else 2f)
        lift = floatArrayOf(0f, 0f)
    }
    legPair(c, sx, ang, lift, len)
}

private fun Pen.legPair(c: Color, sx: Float, ang: FloatArray, lift: FloatArray, len: Float) {
    // front leg then rear leg; hips sit inside the body, which is drawn over them
    leg(29f + sx, 10f, ang[0], len, lift[0], c)
    leg(-33f + sx, 10f, ang[1], len, lift[1], c)
}

// ---------------------------------------------------------------- body layers

/** Capes, hoods and spikes that sit behind the body. */
internal fun Pen.drawSideBack(kind: String, p: Color, a: Color) {
    when (kind) {
        "cape", "cloak", "royalcape" -> {
            val cape = path {
                m(30f, -12f)
                c(10f, -26f, -40f, -22f, -72f, 6f)
                c(-62f, 20f, -50f, 30f, -30f, 28f)
                q(0f, 22f, 30f, 14f)
                z()
            }
            shape(cape, p)
            clip(cape) {
                oval(-10f, 8f, 40f, 18f, p.shade(0.2f), ol = false)
                strokePath(path { m(-72f, 6f); c(-62f, 20f, -50f, 30f, -30f, 28f) }, a, if (kind == "cape") 3.6f else 6f)
            }
            outline(cape)
        }
        "hoodie" -> {
            val hood = path { m(22f, -14f); c(8f, -34f, -14f, -26f, -18f, -12f); q(0f, -6f, 22f, -14f); z() }
            shape(hood, p.shade(0.2f))
        }
        "dino" -> {
            for (i in 0 until 5) {
                val x = -34f + i * 14f
                val sp = path { poly(x - 6f, -14f, x, -28f + (if (i % 2 == 0) 0f else 3f), x + 6f, -14f) }
                shape(sp, a.shade(0.1f), 0.9f)
            }
        }
        "shark" -> {
            val fin = path { m(-12f, -15f); c(-8f, -34f, 8f, -38f, 12f, -34f); c(6f, -28f, 6f, -20f, 12f, -15f); z() }
            shape(fin, p.shade(0.15f), 0.95f)
        }
    }
}

private fun Pen.drawSideFur(coat: CoatLook, bp: Path) {
    fill(bp, coat.base)
    clip(bp) {
        when (coat.pattern) {
            CoatPattern.TABBY -> {
                for (i in 0 until 8) {
                    val x = -44f + i * 11.5f
                    strokePath(path { m(x, -18f); q(x + 2f, -8f, x - 3f, 1f + (i % 3) * 2.5f) }, coat.dark, 3f)
                }
                for (i in 0 until 3) {
                    val y = 2f + i * 6f
                    strokePath(path { m(-52f, y); q(-48f, y - 1f, -44f, y + 1.5f) }, coat.dark, 2.4f)
                }
            }
            CoatPattern.TUXEDO -> {
                oval(8f, 22f, 40f, 15f, coat.light, ol = false)
                oval(38f, 8f, 12f, 16f, coat.light, ol = false)
            }
            CoatPattern.CALICO -> {
                oval(-30f, -6f, 17f, 13f, coat.spot, ol = false)
                oval(8f, 14f, 15f, 12f, coat.dark, ol = false)
                oval(-6f, -14f, 10f, 5f, coat.spot, ol = false)
            }
            CoatPattern.POINTS -> {
                oval(-46f, 8f, 12f, 18f, coat.dark.copy(alpha = 0.7f), ol = false)
                oval(2f, -17f, 34f, 6f, coat.dark.copy(alpha = 0.35f), ol = false)
            }
            CoatPattern.SPOTS -> {
                val sp = arrayOf(
                    floatArrayOf(-38f, -4f), floatArrayOf(-24f, -10f), floatArrayOf(-12f, 0f), floatArrayOf(2f, -8f),
                    floatArrayOf(16f, 2f), floatArrayOf(28f, -6f), floatArrayOf(-30f, 10f), floatArrayOf(-4f, 12f),
                )
                for (q in sp) oval(q[0], q[1], 3.2f, 2.8f, coat.dark, ol = false)
            }
            CoatPattern.SOLID -> Unit
        }
        if (coat.pattern != CoatPattern.TUXEDO) {
            oval(0f, 22f, 38f, 8f, coat.light.copy(alpha = 0.7f), ol = false)
        }
        // soft underside shade + back highlight
        oval(0f, 30f, 56f, 13f, BellyShade.copy(alpha = 0.16f), ol = false)
        oval(-6f, -13f, 30f, 3.2f, Color.White.copy(alpha = 0.3f), ol = false)
    }
}

/**
 * Outfit on the side-on body. The fronts of the old sweaters, capes and so on are mapped to
 * clean bands and panels so every set still reads from the side.
 */
private fun Pen.drawSideOutfit(kind: String, p: Color, a: Color, coat: CoatLook, bp: Path) {
    fun band(x: Float, w: Float, c: Color) = fill(path { poly(x, -20f, x + w, -20f, x + w, 30f, x, 30f) }, c)
    when (kind) {
        "none", "plain", "cape", "cloak", "royalcape", "hoodie" -> {
            if (kind == "hoodie") {
                clip(bp) {
                    fill(bp, p)
                    oval(0f, 30f, 56f, 13f, BellyShade.copy(alpha = 0.18f), ol = false)
                }
                fill(path { m(-6f, 6f); l(22f, 6f); l(24f, 20f); l(-8f, 20f); z() }, p.shade(0.14f))
                line(26f, -3f, 24f, 8f, a, 1.7f)
            }
        }
        "collar" -> {
            // handled near the neck by the caller
        }
        "sweater", "stripes", "tee", "varsity" -> {
            clip(bp) {
                fill(bp, p)
                var x = -52f
                var i = 0
                while (x < 48f) {
                    if (i % 2 == 0) band(x, 6f, a)
                    x += 6f; i++
                }
                oval(0f, 30f, 56f, 13f, BellyShade.copy(alpha = 0.18f), ol = false)
                if (kind == "varsity") strokePath(path { m(28f, -16f); l(24f, 26f) }, a, 5f)
            }
        }
        "chefcoat", "gi", "robe", "piratecoat", "leather", "stitched" -> {
            clip(bp) {
                fill(bp, p)
                oval(0f, 30f, 56f, 13f, BellyShade.copy(alpha = 0.18f), ol = false)
                oval(-8f, -12f, 30f, 3f, Color.White.copy(alpha = 0.2f), ol = false)
                band(-6f, 8f, a)
                if (kind == "stitched") {
                    for (k in 0 until 4) line(-36f + k * 20f, -14f, -30f + k * 20f, 24f, BellyShade.copy(alpha = 0.55f), 0.9f)
                }
                if (kind == "chefcoat") for (k in 0 until 3) circle(-24f + k * 9f, -2f, 2f, a, w = 0.7f)
                if (kind == "piratecoat") fill(path { poly(-52f, 14f, 48f, 14f, 48f, 20f, -52f, 20f) }, Color(0xFF2A2230))
            }
        }
        "apron", "overalls", "vest" -> {
            clip(bp) {
                fill(bp, if (kind == "apron") a else coat.base)
                oval(0f, 30f, 56f, 13f, BellyShade.copy(alpha = 0.16f), ol = false)
            }
            val bib = path { m(-6f, -16f); l(32f, -16f); l(30f, 28f); l(-14f, 28f); z() }
            clip(bp) { fill(bib, p); fill(path { poly(-14f, 8f, 28f, 8f, 28f, 20f, -14f, 20f) }, p.shade(0.12f)) }
            outline(bib, 0.8f)
            circle(8f, -3f, 2.2f, a, w = 0.7f)
        }
        "spacesuit", "flightsuit", "neon", "mech", "armor", "shark", "dino" -> {
            clip(bp) {
                fill(bp, if (kind == "shark" || kind == "dino") p else p)
                oval(0f, 30f, 56f, 13f, BellyShade.copy(alpha = 0.2f), ol = false)
                oval(-8f, -12f, 30f, 3f, Color.White.copy(alpha = 0.22f), ol = false)
                when (kind) {
                    "armor", "mech" -> for (k in 0 until 4) {
                        val x = -40f + k * 22f
                        strokePath(path { m(x, -18f); q(x + 8f, 4f, x, 28f) }, a, 3.2f)
                    }
                    "shark", "dino" -> oval(6f, 24f, 44f, 12f, a, ol = false)
                    else -> {
                        band(-18f, 5f, a)
                        band(14f, 5f, a)
                        circle(-4f, 6f, 4.6f, a, w = 0.7f)
                    }
                }
            }
        }
        else -> {
            clip(bp) {
                fill(bp, p)
                band(-6f, 7f, a)
                oval(0f, 30f, 56f, 13f, BellyShade.copy(alpha = 0.18f), ol = false)
            }
        }
    }
}

/** Collar sits around the neck, right under the head. */
private fun Pen.drawSideCollar(kind: String, p: Color, a: Color) {
    if (kind != "collar") return
    val band = path { m(22f, -9f); q(29f, -3f, 34f, -9f); l(37f, 3f); q(29f, 11f, 22f, 3f); z() }
    shape(band, p, 0.9f)
    circle(32f, 9f, 3.4f, a, w = 0.9f)
}

/** The whole cat, facing right. */
internal fun DrawScope.drawCatSide(
    look: CatLook,
    ox: Float,
    oy: Float,
    s: Float,
    anim: CatAnim,
    sil: Color? = null,
) {
    val pen = Pen(this, ox, oy, s, sil)
    val coat = look.coat
    val t = anim.time
    val bob = when {
        anim.held -> 0f
        anim.moving -> -abs(sin(2f * PI.toFloat() * anim.phase)) * 2.6f
        anim.rest -> 0f
        else -> sin(t * 2.1f) * 0.5f
    }
    val tailSwing = if (anim.sleeping) sin(t * 0.9f) * 3f else if (anim.moving) sin(t * 6f) * 7f else sin(t * 2.3f) * 9f
    val tilt = if (anim.held) -9f else if (anim.moving) sin(2f * PI.toFloat() * anim.phase) * 1.6f else 0f

    rotate(degrees = tilt, pivot = pen.pt(0f, 24f)) {
        with(pen) {
            val lowered = if (anim.rest) 8f else 0f
            translate(0f, (bob + lowered) * s) {
                // tail: mirrored tail art moved to the rear of the body
                rotate(degrees = tailSwing, pivot = pt(-50f, 0f)) {
                    translate((-50f - 16f) * s, (0f - 24f) * s) {
                        scale(scaleX = -0.74f, scaleY = 0.74f, pivot = pt(16f, 24f)) {
                            drawTail(look.tailKind, look.tailPrimary, look.tailAccent, coat)
                        }
                    }
                }
                drawSideBack(look.bodyKind, look.bodyPrimary, look.bodyAccent)
                drawLegs(coat, anim, far = true)
                drawLegs(coat, anim, far = false)

                val body = sideBodyPath()
                val squash = if (anim.rest) 0.84f else 1f + sin(t * 2.1f) * 0.012f
                scale(scaleX = 1f, scaleY = squash, pivot = pt(0f, 24f)) {
                    drawSideFur(coat, body)
                    drawSideOutfit(look.bodyKind, look.bodyPrimary, look.bodyAccent, coat, body)
                    outline(body, 1.1f)
                }
                if (anim.rest) {
                    for (dx in floatArrayOf(28f, 17f)) {
                        oval(dx + 8f, 24f, 7f, 4f, legColor(coat), ol = true, w = 0.9f)
                    }
                }
                drawSideCollar(look.bodyKind, look.bodyPrimary, look.bodyAccent)

                // head: same art as the portraits, scaled down and set on the shoulders
                val hs = 0.8f
                val headDy = when {
                    anim.sleeping -> 14f
                    anim.rest -> 10f
                    anim.held -> 6f
                    else -> 7f
                }
                val headDx = if (anim.sleeping) 36f else 36f
                val headTilt = if (anim.sleeping) 10f else if (anim.held) -4f else sin(t * 1.3f) * 1.5f
                val hp = Pen(this@drawCatSide, ox + headDx * s, oy + headDy * s, s * hs, sil, 1.9f / hs)
                rotate(degrees = headTilt, pivot = hp.pt(0f, -6f)) {
                    hp.drawHead(look, if (anim.sleeping) 1f else anim.blink, anim.tongue || anim.held, anim.held, anim.time)
                }
                if (anim.sleeping && sil == null) {
                    for (k in 0 until 3) {
                        val ph = (t * 0.45f + k / 3f) % 1f
                        val zx = 54f + ph * 16f
                        val zy = -36f - ph * 24f
                        val zs = 3f + k * 0.8f + ph * 2f
                        val zp = path { m(zx - zs, zy - zs); l(zx + zs, zy - zs); l(zx - zs, zy + zs); l(zx + zs, zy + zs) }
                        strokePath(zp, Color(0xFF4A3A6E).copy(alpha = 1f - ph), 1.9f)
                    }
                }
            }
        }
    }
}
