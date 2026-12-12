package com.example.ui.components

import androidx.compose.ui.graphics.Color
import com.example.game.CoatPattern
import kotlin.math.cos
import kotlin.math.sin

/** Samples a curve into circles that shrink/grow from [r0] to [r1]. Returns them as x,y,r triples. */
private fun Curve.circles(r0: Float, r1: Float, n: Int): List<FloatArray> {
    val out = ArrayList<FloatArray>(n + 1)
    for (i in 0..n) {
        val t = i.toFloat() / n
        val pt = at(t)
        out.add(floatArrayOf(pt[0], pt[1], r0 + (r1 - r0) * t))
    }
    return out
}

/** Furry tail with the cat's own pattern (rings for tabbies, dark tip for points...). */
private fun Pen.furTail(cv: Curve, r0: Float, r1: Float, coat: CoatLook, n: Int = 24, tip: Color? = null) {
    val cs = cv.circles(r0, r1, n)
    blobs(cs, coat.base)
    when (coat.pattern) {
        CoatPattern.TABBY -> for (i in 0..n) if ((i / 3) % 2 == 1 && i > 2) {
            val k = cs[i]; circle(k[0], k[1], k[2] * 0.96f, coat.dark, ol = false)
        }
        CoatPattern.POINTS -> for (i in (n * 0.55f).toInt()..n) {
            val k = cs[i]; circle(k[0], k[1], k[2] * 0.96f, coat.dark, ol = false)
        }
        CoatPattern.TUXEDO -> for (i in (n * 0.8f).toInt()..n) {
            val k = cs[i]; circle(k[0], k[1], k[2] * 0.96f, coat.light, ol = false)
        }
        CoatPattern.SPOTS -> for (i in 3..n step 4) {
            val k = cs[i]; circle(k[0], k[1], k[2] * 0.45f, coat.dark, ol = false)
        }
        else -> Unit
    }
    if (tip != null) for (i in (n - 4)..n) {
        val k = cs[i]; circle(k[0], k[1], k[2] * 0.96f, tip, ol = false)
    }
    // soft highlight along the top
    for (i in 2 until n step 3) {
        val k = cs[i]
        circle(k[0] - 0.8f, k[1] - k[2] * 0.35f, k[2] * 0.28f, Color.White.copy(alpha = 0.2f), ol = false)
    }
}

/** Tail drawn BEHIND the body. [p]/[a] are the tail gear colors, fur comes from [coat]. */
internal fun Pen.drawTail(kind: String, p: Color, a: Color, coat: CoatLook) {
    when (kind) {
        "curl" -> {
            val cv = Curve(floatArrayOf(16f, 24f, 40f, 38f, 68f, 28f, 62f, 6f, 59f, -6f, 46f, -6f, 46f, 4f))
            furTail(cv, 6.2f, 4.4f, coat, 30, tip = a)
        }
        "ring" -> {
            val cv = Curve(floatArrayOf(16f, 24f, 44f, 36f, 64f, 16f, 52f, -10f))
            val cs = cv.circles(6.4f, 5f, 26)
            blobs(cs, coat.base)
            for (i in 0..26) if ((i / 3) % 2 == 1) circle(cs[i][0], cs[i][1], cs[i][2] * 0.96f, a, ol = false)
            circle(cs[26][0], cs[26][1], cs[26][2] * 0.96f, a, ol = false)
        }
        "fluffy" -> {
            val cv = Curve(floatArrayOf(16f, 24f, 42f, 40f, 72f, 20f, 58f, -14f))
            val cs = cv.circles(6f, 11f, 18)
            blobs(cs, coat.base)
            for (i in 10..18) circle(cs[i][0] + 1.2f, cs[i][1] - 1.2f, cs[i][2] * 0.55f, a.copy(alpha = 0.7f), ol = false)
            for (i in 3..17 step 3) circle(cs[i][0] - 1f, cs[i][1] - cs[i][2] * 0.4f, cs[i][2] * 0.25f, Color.White.copy(alpha = 0.25f), ol = false)
        }
        "stick" -> {
            val cv = Curve(floatArrayOf(18f, 24f, 38f, 28f, 56f, 14f, 52f, -26f))
            val cs = cv.circles(3.6f, 2.8f, 18)
            blobs(cs, coat.base)
            val e = cs.last()
            blobs(listOf(floatArrayOf(e[0], e[1] - 3f, 6.2f), floatArrayOf(e[0] - 1f, e[1] - 9f, 5f)), a)
            circle(e[0] - 1.5f, e[1] - 10f, 1.6f, Color.White.copy(alpha = 0.35f), ol = false)
        }
        "devil" -> {
            val cv = Curve(floatArrayOf(16f, 24f, 44f, 36f, 64f, 14f, 50f, -12f))
            furTail(cv, 5f, 3.6f, coat, 22)
            val e = cv.at(1f)
            val dx = cos(e[2]); val dy = sin(e[2])
            val nx = -dy; val ny = dx
            val ex = e[0]; val ey = e[1]
            val tip = path {
                poly(
                    ex + nx * 6.5f, ey + ny * 6.5f,
                    ex + dx * 12f, ey + dy * 12f,
                    ex - nx * 6.5f, ey - ny * 6.5f,
                    ex - dx * 2.5f, ey - dy * 2.5f,
                )
            }
            shape(tip, a, 0.9f)
        }
        "bolt" -> {
            val zig = path { m(16f, 24f); l(40f, 30f); l(34f, 14f); l(58f, 20f); l(48f, -2f); l(66f, -6f) }
            tube(zig, p, 6f)
            strokePath(zig, a, 1.6f)
            star(68f, -9f, 5.4f, a)
        }
        "nine" -> {
            val angles = floatArrayOf(-178f, -150f, -124f, -56f, -30f, -2f)
            for (deg in angles) {
                val rad = deg * 0.0174533f
                val len = 62f
                val ex = cos(rad) * len
                val ey = 16f + sin(rad) * len
                val side = if (deg < -90f) -1f else 1f
                val c1x = cos(rad) * len * 0.35f
                val c1y = 16f + sin(rad) * len * 0.35f + 8f
                val c2x = cos(rad) * len * 0.72f + side * 6f
                val c2y = 16f + sin(rad) * len * 0.72f - 4f
                val cv = Curve(floatArrayOf(0f, 16f, c1x, c1y, c2x, c2y, ex, ey))
                val cs = cv.circles(3.6f, 6.4f, 14)
                blobs(cs, coat.base)
                for (i in 9..14) circle(cs[i][0], cs[i][1], cs[i][2] * 0.78f, a, ol = false)
            }
        }
        "dino" -> {
            val cv = Curve(floatArrayOf(16f, 24f, 44f, 38f, 64f, 26f, 68f, 8f))
            val cs = cv.circles(9f, 3.4f, 20)
            // dorsal spikes first (behind)
            for (i in 3..17 step 3) {
                val pt = cv.at(i / 20f)
                val dx = cos(pt[2]); val dy = sin(pt[2])
                val nx = dy; val ny = -dx
                val r = cs[i][2]
                val sp = path {
                    poly(
                        pt[0] + nx * (r - 1f) - dx * 3.4f, pt[1] + ny * (r - 1f) - dy * 3.4f,
                        pt[0] + nx * (r + 7f), pt[1] + ny * (r + 7f),
                        pt[0] + nx * (r - 1f) + dx * 3.4f, pt[1] + ny * (r - 1f) + dy * 3.4f,
                    )
                }
                shape(sp, a, 0.85f)
            }
            blobs(cs, p)
            for (i in 2..19) circle(cs[i][0] + 0.8f, cs[i][1] + cs[i][2] * 0.35f, cs[i][2] * 0.5f, a.copy(alpha = 0.55f), ol = false)
            for (i in 3..17 step 4) circle(cs[i][0] - 1f, cs[i][1] - cs[i][2] * 0.35f, cs[i][2] * 0.22f, Color.White.copy(alpha = 0.3f), ol = false)
        }
        "fin" -> {
            val cv = Curve(floatArrayOf(16f, 24f, 38f, 36f, 52f, 30f, 58f, 14f))
            val cs = cv.circles(6.2f, 3.6f, 16)
            blobs(cs, p)
            val e = cv.at(1f)
            val dx = cos(e[2]); val dy = sin(e[2])
            val nx = -dy; val ny = dx
            val ex = e[0]; val ey = e[1]
            val fin = path {
                m(ex, ey)
                q(ex + nx * 10f + dx * 3f, ey + ny * 10f + dy * 3f, ex + nx * 17f + dx * 14f, ey + ny * 17f + dy * 14f)
                q(ex + dx * 6f, ey + dy * 6f, ex - nx * 17f + dx * 14f, ey - ny * 17f + dy * 14f)
                q(ex - nx * 10f + dx * 3f, ey - ny * 10f + dy * 3f, ex, ey)
                z()
            }
            shape(fin, a)
            strokePath(path { m(ex, ey); l(ex + dx * 12f, ey + dy * 12f) }, p, 1.2f)
            strokePath(path { m(ex, ey); l(ex + nx * 12f + dx * 9f, ey + ny * 12f + dy * 9f) }, p, 1f)
            strokePath(path { m(ex, ey); l(ex - nx * 12f + dx * 9f, ey - ny * 12f + dy * 9f) }, p, 1f)
        }
        "leaf" -> {
            val cv = Curve(floatArrayOf(16f, 24f, 38f, 34f, 54f, 24f, 56f, 6f))
            tube(cv.toPath(this), p.shade(0.15f), 2.6f)
            val e = cv.at(1f)
            val dx = cos(e[2]); val dy = sin(e[2])
            val nx = -dy; val ny = dx
            val ex = e[0]; val ey = e[1]
            val len = 36f; val wd = 15f
            val tipx = ex + dx * len; val tipy = ey + dy * len
            val leaf = path {
                m(ex, ey)
                c(ex + dx * 8f + nx * wd, ey + dy * 8f + ny * wd, tipx - dx * 10f + nx * wd * 0.7f, tipy - dy * 10f + ny * wd * 0.7f, tipx, tipy)
                c(tipx - dx * 10f - nx * wd * 0.7f, tipy - dy * 10f - ny * wd * 0.7f, ex + dx * 8f - nx * wd, ey + dy * 8f - ny * wd, ex, ey)
                z()
            }
            shape(leaf, p)
            clip(leaf) {
                oval(ex + dx * 14f + nx * 4f, ey + dy * 14f + ny * 4f, 7f, 3f, Color.White.copy(alpha = 0.2f), ol = false)
            }
            strokePath(path { m(ex, ey); l(tipx - dx * 3f, tipy - dy * 3f) }, a, 1.3f)
            for (k in 1..3) {
                val bx = ex + dx * (k * 8f); val by = ey + dy * (k * 8f)
                strokePath(path { m(bx, by); l(bx + nx * 8f + dx * 5f, by + ny * 8f + dy * 5f) }, a, 0.8f)
                strokePath(path { m(bx, by); l(bx - nx * 8f + dx * 5f, by - ny * 8f + dy * 5f) }, a, 0.8f)
            }
        }
        "flame" -> {
            val cv = Curve(floatArrayOf(16f, 24f, 42f, 38f, 66f, 24f, 56f, 2f))
            val cs = cv.circles(6.4f, 3.2f, 18)
            blobs(cs, p)
            for (i in 2..17) circle(cs[i][0], cs[i][1], cs[i][2] * 0.5f, a.copy(alpha = 0.8f), ol = false)
            val e = cs.last()
            val ex = e[0]; val ey = e[1]
            val outer = path {
                m(ex - 6f, ey + 3f); c(ex - 11f, ey - 8f, ex - 3f, ey - 14f, ex - 1f, ey - 25f)
                c(ex + 4f, ey - 15f, ex + 11f, ey - 9f, ex + 6f, ey + 3f); q(ex, ey + 8f, ex - 6f, ey + 3f); z()
            }
            shape(outer, p)
            val inner = path {
                m(ex - 3f, ey + 2f); c(ex - 5f, ey - 5f, ex - 1f, ey - 8f, ex, ey - 15f)
                c(ex + 2f, ey - 8f, ex + 5f, ey - 5f, ex + 3f, ey + 2f); q(ex, ey + 4f, ex - 3f, ey + 2f); z()
            }
            fill(inner, a)
        }
        "cable" -> {
            val cv = Curve(floatArrayOf(16f, 24f, 44f, 38f, 60f, 18f, 48f, -8f))
            tube(cv.toPath(this), p, 4.4f)
            for (i in 2..10 step 2) {
                val pt = cv.at(i / 12f)
                circle(pt[0], pt[1], 2.8f, a, w = 0.7f)
            }
            val e = cv.at(1f)
            rrect(e[0] - 4f, e[1] - 11f, 8f, 11f, 2f, a, ow = 0.9f)
            line(e[0] - 2f, e[1] - 14f, e[0] - 2f, e[1] - 11f, a, 1.4f)
            line(e[0] + 2f, e[1] - 14f, e[0] + 2f, e[1] - 11f, a, 1.4f)
        }
        "ribbon" -> {
            val cv = Curve(floatArrayOf(16f, 24f, 38f, 40f, 54f, 14f, 66f, 30f, 74f, 42f, 70f, 10f, 62f, 4f))
            tube(cv.toPath(this), p, 5.4f)
            val e = cv.at(1f)
            val f1 = path { poly(e[0] - 3f, e[1] + 1f, e[0] + 6f, e[1] - 12f, e[0] + 7f, e[1] - 2f) }
            val f2 = path { poly(e[0] - 3f, e[1] + 1f, e[0] - 10f, e[1] - 10f, e[0] - 2f, e[1] - 6f) }
            shape(f2, a, 0.8f); shape(f1, p, 0.8f)
            strokePath(cv.slice(this, 0.1f, 0.9f, 10), a, 1.2f)
        }
        "bone" -> {
            val cv = Curve(floatArrayOf(16f, 24f, 42f, 38f, 64f, 20f, 54f, -4f))
            strokePath(cv.toPath(this), p.shade(0.25f), 2f)
            for (i in 0..9) {
                val pt = cv.at(i / 9f)
                circle(pt[0], pt[1], 4.8f - i * 0.22f, p, w = 0.9f)
                circle(pt[0] - 1f, pt[1] - 1.2f, 1.2f, Color.White.copy(alpha = 0.6f), ol = false)
            }
        }
        else -> {
            // "plain" swishy tail
            val cv = Curve(floatArrayOf(16f, 24f, 44f, 36f, 64f, 16f, 52f, -10f))
            furTail(cv, 6.2f, 4.2f, coat, 24, tip = a)
        }
    }
}
