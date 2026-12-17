package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import com.example.game.CoatPattern
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan2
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
    /** Batting at a toy: bouncy play-bow with a fast tail. */
    val playing: Boolean = false,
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

private const val LEG_UPPER = 13f
private const val LEG_LOWER = 12f
private const val HIP_Y = 16f
private const val STAND_REACH = 23.5f

/** Build of the cat being drawn right now (drawing is single threaded, one cat at a time). */
private var B: Build = Build.CLASSIC

/**
 * Two-bone leg: hip -> knee -> foot. [bendDir] is +1 when the knee points forward (hind legs) and
 * -1 when it points back (the front elbow). The foot target is clamped to what the bones can reach.
 */
private fun Pen.leg(hx: Float, fx0: Float, fy0: Float, bendDir: Float, color: Color, upper: Float = LEG_UPPER * B.legScale, lower: Float = LEG_LOWER * B.legScale) {
    var dx = fx0 - hx
    var dy = fy0 - HIP_Y
    var dist = len(dx, dy)
    val maxD = upper + lower - 0.3f
    if (dist > maxD) { dx *= maxD / dist; dy *= maxD / dist; dist = maxD }
    dist = dist.coerceAtLeast(abs(upper - lower) + 0.6f)
    val fx = hx + dx
    val fy = HIP_Y + dy
    val base = atan2(dy, dx)
    val g = acos(((upper * upper + dist * dist - lower * lower) / (2f * upper * dist)).coerceIn(-1f, 1f))
    val ang = base - bendDir * g
    val kx = hx + cos(ang) * upper
    val ky = HIP_Y + sin(ang) * upper

    val up = path { m(hx, HIP_Y); l(kx, ky) }
    val lo = path { m(kx, ky); l(fx, fy) }
    val wUp = 9.4f * B.legThick
    val wLo = 7.3f * B.legThick
    // all ink first, then all fur, so the knee has no seam
    d.drawPath(up, inkColor, style = Stroke(width = wUp * s + ink * 2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    d.drawPath(lo, inkColor, style = Stroke(width = wLo * s + ink * 2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    d.drawPath(up, sil ?: color, style = Stroke(width = wUp * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
    d.drawPath(lo, sil ?: color, style = Stroke(width = wLo * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
    if (sil == null) {
        // light on the left of the leg, shade on the right, shade where the body overhangs
        val hl = path { m(hx - 1.9f, HIP_Y); l(kx - 1.9f, ky); l(fx - 1.5f, fy) }
        val sh = path { m(hx + 2.5f, HIP_Y); l(kx + 2.5f, ky); l(fx + 2f, fy) }
        d.drawPath(hl, glowOf(color).copy(alpha = 0.4f), style = Stroke(width = 1.6f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
        d.drawPath(sh, shadowOf(color).copy(alpha = 0.42f), style = Stroke(width = 2.2f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
        val ao = path { m(kx, ky - 2f); l(kx, ky + 1.5f) }
        d.drawPath(ao, shadowOf(color).copy(alpha = 0.22f), style = Stroke(width = 6.5f * s, cap = StrokeCap.Round))
    }
    // paw
    oval(fx + 1.4f, fy + 0.7f, 6.6f * B.paw, 3.9f * B.paw, color.tint(0.1f), ol = true, w = 0.9f)
    if (sil == null) {
        oval(fx + 0.4f, fy - 0.5f, 3.6f, 1.2f, Color.White.copy(alpha = 0.28f), ol = false)
        inkLine(fx + 0.2f, fy + 1.6f, fx + 0.2f, fy + 3.9f, 0.5f)
        inkLine(fx + 2.8f, fy + 1.7f, fx + 3.0f, fy + 3.9f, 0.5f)
    }
}

private fun Pen.drawLegs(coat: CoatLook, anim: CatAnim, far: Boolean) {
    if (anim.rest) return
    val base = legColor(coat)
    val c = if (far) base.shade(0.2f) else base
    val sx = if (far) -7f else 0f
    val tt = anim.time
    val frontHip = 27f * B.kx + sx
    val rearHip = -31f * B.kx + sx
    val two = 2f * PI.toFloat()
    if (anim.held) {
        val sw = sin(tt * 7f) * 12f
        val a = if (far) floatArrayOf(-sw * 0.6f + 6f, sw * 0.6f - 4f) else floatArrayOf(sw, -sw)
        val r = 27.5f * B.legScale
        val rad = PI.toFloat() / 180f
        leg(frontHip, frontHip + sin(a[0] * rad) * r, HIP_Y + cos(a[0] * rad) * r, -1f, c, 14.5f * B.legScale, 14f * B.legScale)
        leg(rearHip, rearHip + sin(a[1] * rad) * r, HIP_Y + cos(a[1] * rad) * r, 1f, c, 14.5f * B.legScale, 14f * B.legScale)
        return
    }
    if (anim.playing) {
        val bat = sin(tt * 9f + (if (far) 1.6f else 0f))
        // front paws bat forward and up, hind legs stay planted
        leg(frontHip, frontHip + 8f + bat * 4f, HIP_Y + 17f - max(0f, bat) * 6f, -1f, c)
        leg(rearHip, rearHip + (if (far) -1.2f else 0.8f), HIP_Y + (STAND_REACH * B.legScale), 1f, c)
        return
    }
    if (anim.moving) {
        val a = two * anim.phase
        // diagonal trot: near-front + far-rear together, far-front + near-rear together
        val front = if (far) a + PI.toFloat() else a
        val rear = if (far) a else a + PI.toFloat()
        leg(frontHip, frontHip + sin(front) * 9f, HIP_Y + (STAND_REACH * B.legScale) - max(0f, cos(front)) * 6f, -1f, c)
        leg(rearHip, rearHip + sin(rear) * 9f, HIP_Y + (STAND_REACH * B.legScale) - max(0f, cos(rear)) * 6f, 1f, c)
    } else {
        leg(frontHip, frontHip + (if (far) 1.2f else -0.8f), HIP_Y + (STAND_REACH * B.legScale), -1f, c)
        leg(rearHip, rearHip + (if (far) -1.2f else 0.8f), HIP_Y + (STAND_REACH * B.legScale), 1f, c)
    }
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
                for (i in 0 until 9) {
                    val x = -46f + i * 11f
                    taper(x, -26f, x - 3.5f, 1f + (i % 3) * 3.5f, 4.4f, 1.6f, coat.dark)
                }
                for (i in 0 until 3) {
                    val y = 2f + i * 6f
                    taper(-53f, y, -44f, y + 1.5f, 3.2f, 0f, coat.dark)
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
        oval(-6f, -13f, 30f, 3.2f, Color.White.copy(alpha = 0.1f), ol = false)
        // fur: dark flicks along the belly, light ones along the back
        if (sil == null) {
            val belly = FloatArray(48)
            val back = FloatArray(40)
            for (i in 0 until 12) {
                val x = -44f + i * 8.3f + rnd(i) * 3f
                val y = 19f + rnd(i + 20) * 3f
                belly[i * 4] = x; belly[i * 4 + 1] = y; belly[i * 4 + 2] = x - 2.4f; belly[i * 4 + 3] = y + 5.5f
            }
            for (i in 0 until 10) {
                val x = -42f + i * 8.2f + rnd(i + 40) * 2f
                val y = -22f + rnd(i + 60) * 2f
                back[i * 4] = x; back[i * 4 + 1] = y; back[i * 4 + 2] = x - 3f; back[i * 4 + 3] = y + 5f
            }
            ticks(belly, shadowOf(coat.base).copy(alpha = 0.32f), 1.0f)
            ticks(back, glowOf(coat.base).copy(alpha = 0.5f), 1.0f)
        }
    }
}

/** Outfit kinds that leave the fur showing (so fur shading and tufts make sense). */
private fun furShows(kind: String): Boolean =
    kind == "none" || kind == "plain" || kind == "collar" || kind == "cape" || kind == "cloak" || kind == "royalcape"

/** Fluffy tufts along the belly, drawn behind the body between the legs. */
private fun Pen.drawBellyFluff(coat: CoatLook) {
    if (sil != null) return
    val c = if (coat.pattern == CoatPattern.TUXEDO) coat.light else coat.base.tint(0.14f)
    val tufts = path {
        m(-24f, 24f)
        l(-22f, 28.6f); l(-19.2f, 25.2f)
        l(-16f, 29.4f); l(-13f, 25.8f)
        l(-9f, 30f); l(-6f, 26f)
        l(-2f, 29.6f); l(1f, 26f)
        l(5f, 29f); l(8f, 25.2f)
        l(11f, 28f); l(13f, 24.5f)
        z()
    }
    shape(tufts, c, 0.3f + 0.6f * B.fluff)
}

/** Light from the top left: coloured highlight above, shadow below, bounce light on the lower right. */
private fun Pen.drawSideVolume(baseC: Color, bp: Path, withForm: Boolean, coat: CoatLook) {
    if (sil != null) return
    clip(bp) {
        d.drawPath(bp, brushV(-25f, 28f, glowOf(baseC).copy(alpha = 0.36f), baseC.copy(alpha = 0f), baseC.copy(alpha = 0f), shadowOf(baseC).copy(alpha = 0.52f)))
        d.drawPath(bp, brushH(-52f, 52f, glowOf(baseC).copy(alpha = 0.08f), baseC.copy(alpha = 0f), shadowOf(baseC).copy(alpha = 0.26f)))
        // bounce light on the lower right edge
        d.drawPath(
            bp,
            brushL(-20f, -12f, 44f, 28f, baseC.copy(alpha = 0f), baseC.copy(alpha = 0f), glowOf(baseC).copy(alpha = 0.3f)),
            style = Stroke(width = 5f * s),
        )
        if (withForm) {
            // haunch and shoulder: a soft shape and a shadow line each, so the body reads as muscle not sausage
            ovalBrush(-36f, 4f, 13f, 17f, brushR(-39f, -3f, 17f, Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0f)))
            ovalBrush(30f, 4f, 11f, 16f, brushR(27f, -3f, 15f, Color.White.copy(alpha = 0.13f), Color.White.copy(alpha = 0f)))
            val sc = shadowOf(coat.base).copy(alpha = 0.2f)
            strokePath(path { m(-41f, -12f); c(-30f, -8f, -22f, 6f, -26f, 23f) }, sc, 1.5f)
            strokePath(path { m(19f, -15f); c(29f, -9f, 30f, 8f, 24f, 22f) }, sc, 1.4f)
        }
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
    B = look.build
    val pen = Pen(this, ox, oy, s, sil)
    val coat = look.coat
    val t = anim.time
    val two = 2f * PI.toFloat()
    // 1 in the middle of a stride, 0 when a foot strikes the ground
    val stride = abs(sin(two * anim.phase))
    val hop = if (anim.playing) abs(sin(t * 6.2f)) else 0f
    val bob = when {
        anim.held -> 0f
        anim.playing -> -hop * 4.5f
        anim.moving -> -stride * 2.8f
        anim.rest -> 0f
        else -> sin(t * 2.1f) * 0.5f
    }
    // the tail follows the body with two overlapping waves, so it never swings like a metronome
    val tailSwing = when {
        anim.sleeping -> sin(t * 0.9f) * 3f - 4f
        anim.playing -> sin(t * 12f) * 16f + 14f
        anim.moving -> 9f + sin(t * 5.2f) * 6f + sin(t * 8.3f + 1f) * 2.5f
        anim.rest -> sin(t * 1.6f) * 6f - 6f
        anim.held -> -14f + sin(t * 5f) * 5f
        else -> sin(t * 2.3f) * 8f + sin(t * 3.9f + 1.3f) * 3.5f
    }
    val tilt = when {
        anim.held -> -9f
        anim.playing -> 7f + sin(t * 6.2f) * 3f
        anim.moving -> sin(two * anim.phase) * 1.6f + 1.2f
        else -> 0f
    }
    val breatheAmp = if (anim.sleeping) 0.03f else if (anim.rest) 0.022f else 0.018f
    val breathe = sin(t * (if (anim.sleeping) 1.5f else 2.1f)) * breatheAmp

    rotate(degrees = tilt, pivot = pen.pt(0f, 24f)) {
        with(pen) {
            val lowered = if (anim.rest) 8f else 0f
            translate(0f, (bob + lowered + 23.5f * (1f - B.legScale)) * s) {
                // tail: mirrored tail art moved to the rear of the body
                rotate(degrees = tailSwing, pivot = pt(-50f * B.kx, 0f)) {
                    translate((-50f * B.kx - 16f) * s, (0f - 24f) * s) {
                        scale(scaleX = -0.74f * B.tail, scaleY = 0.74f * B.tail, pivot = pt(16f, 24f)) {
                            drawTail(look.tailKind, look.tailPrimary, look.tailAccent, look.tailCoat)
                        }
                    }
                }
                drawSideBack(look.bodyKind, look.bodyPrimary, look.bodyAccent)
                drawLegs(coat, anim, far = true)
                drawLegs(coat, anim, far = false)

                val furVisible = furShows(look.bodyKind)
                if (furVisible && !anim.rest) scale(scaleX = B.kx, scaleY = B.ky, pivot = pt(0f, 24f)) { drawBellyFluff(coat) }

                val body = sideBodyPath()
                var sy = if (anim.rest) 0.84f + breathe else 1f + breathe
                var sx = 1f - breathe * 0.5f
                if (anim.moving) {
                    // squash when a foot strikes, stretch in the air
                    val k = 0.03f * (1f - stride)
                    sy -= k; sx += k * 0.8f
                }
                if (anim.held) { sy = 1.06f; sx = 0.965f }
                sx *= B.kx
                sy *= B.ky
                scale(scaleX = sx, scaleY = sy, pivot = pt(0f, 24f)) {
                    drawSideFur(coat, body)
                    drawSideOutfit(look.bodyKind, look.bodyPrimary, look.bodyAccent, coat, body)
                    drawSideVolume(if (furVisible) coat.base else look.bodyPrimary, body, furVisible && !anim.rest, coat)
                    outline(body, 1.1f)
                }
                if (anim.rest) {
                    for (dx in floatArrayOf(28f, 17f)) {
                        oval(dx + 8f, 24f, 7f, 4f, legColor(coat), ol = true, w = 0.9f)
                    }
                }
                drawSideCollar(look.bodyKind, look.bodyPrimary, look.bodyAccent)

                // the head casts a soft shadow on the shoulder
                if (sil == null) {
                    clip(body) { ovalBrush(33f, 4f, 20f, 13f, brushR(33f, 4f, 20f, shadowOf(coat.base).copy(alpha = 0.5f), shadowOf(coat.base).copy(alpha = 0f))) }
                }

                // head: same art as the portraits, scaled down and set on the shoulders
                val hs = 0.92f * B.head
                var headDy = when {
                    anim.sleeping -> 12f
                    anim.rest -> 8f
                    anim.held -> 3f
                    anim.playing -> 9f
                    else -> 4f
                }
                // the head lags a little behind the body, so walking feels loose
                if (anim.moving) headDy += sin(two * anim.phase * 2f - 1.2f) * 0.9f
                val headDx = (if (anim.playing) 39f else 37f) * B.kx + 6f * (B.head - 1f)
                val headTilt = when {
                    anim.sleeping -> 10f
                    anim.held -> -4f
                    anim.playing -> sin(t * 6.2f) * 6f + 4f
                    anim.moving -> -sin(two * anim.phase) * 2.2f
                    else -> sin(t * 1.3f) * 1.5f
                }
                val gaze = when {
                    anim.held -> 0f
                    anim.moving || anim.playing -> 0.7f
                    else -> sin(t * 0.6f) * 0.8f
                }
                headDy += (1f - B.ky) * 30f - (B.head - 1f) * 8f
                val hp = Pen(this@drawCatSide, ox + headDx * s, oy + headDy * s, s * hs, sil, 1.9f / hs)
                rotate(degrees = headTilt, pivot = hp.pt(0f, -6f)) {
                    hp.drawHead(look.forHead(), if (anim.sleeping) 1f else anim.blink, anim.tongue || anim.held, anim.held, anim.time, gaze)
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
