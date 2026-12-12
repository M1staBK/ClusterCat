package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap

private val Dark = Color(0xFF2A2230)

/** Layers that sit behind the body (capes, hoods, collars). */
internal fun Pen.drawBodyBack(kind: String, p: Color, a: Color) {
    when (kind) {
        "hoodie" -> {
            val hood = path {
                m(-27f, -10f); c(-34f, -34f, 34f, -34f, 27f, -10f); q(0f, 0f, -27f, -10f); z()
            }
            shape(hood, p.shade(0.2f))
        }
        "cape", "cloak", "royalcape" -> {
            val cape = path {
                m(-17f, -12f)
                c(-30f, -4f, -45f, 16f, -41f, 33f)
                q(0f, 42f, 41f, 33f)
                c(45f, 16f, 30f, -4f, 17f, -12f)
                z()
            }
            if (kind == "cloak") {
                for (dir in floatArrayOf(-1f, 1f)) {
                    val collar = path { poly(dir * 12f, -10f, dir * 40f, -46f, dir * 28f, -4f) }
                    shape(collar, p)
                    fill(path { poly(dir * 16f, -12f, dir * 36f, -40f, dir * 27f, -8f) }, a)
                }
            }
            shape(cape, if (kind == "royalcape") p else p)
            clip(cape) {
                // inner lining shadow
                oval(0f, 6f, 26f, 30f, p.shade(0.22f), ol = false)
                if (kind == "royalcape") strokePath(cape, a, 7.5f)
                if (kind == "cloak") strokePath(path { m(-44f, 36f); q(0f, 46f, 44f, 36f) }, a, 5f)
                if (kind == "cape") strokePath(path { m(-44f, 36f); q(0f, 46f, 44f, 36f) }, a, 3.6f)
            }
            outline(cape)
            if (kind == "royalcape") {
                for (i in 0 until 5) {
                    val x = -28f + i * 14f
                    oval(x, 34.5f - (if (i % 2 == 0) 0f else 0.5f), 1.7f, 2.4f, Dark, ol = false)
                }
            }
        }
        "dino" -> {
            for (i in -1..1) {
                val sp = path { poly(i * 12f - 6f, -10f, i * 12f, -26f, i * 12f + 6f, -10f) }
                shape(sp, a.shade(0.1f), 0.9f)
            }
        }
    }
}

/** The outfit drawn on top of the (already furred) body. [bp] is the body path used for clipping. */
internal fun Pen.drawOutfit(kind: String, p: Color, a: Color, coat: CoatLook, bp: Path) {
    when (kind) {
        "collar" -> {
            val band = path { m(-19f, -9f); q(0f, -1f, 19f, -9f); l(18f, -3f); q(0f, 5f, -18f, -3f); z() }
            shape(band, p, 0.9f)
            circle(0f, 3.4f, 3.6f, a, w = 0.9f)
            line(0f, 1.6f, 0f, 5.2f, Dark.copy(alpha = 0.55f), 0.7f)
        }
        "sweater" -> {
            clip(bp) {
                fill(bp, p)
                for (y in floatArrayOf(2f, 11f, 20f)) {
                    fill(path { poly(-40f, y, 40f, y, 40f, y + 4.2f, -40f, y + 4.2f) }, a)
                }
                oval(-16f, 4f, 3.5f, 14f, Color.White.copy(alpha = 0.16f), ol = false)
                oval(0f, 34f, 40f, 12f, Dark.copy(alpha = 0.14f), ol = false)
            }
            val neck = path { m(-18f, -9f); q(0f, -1f, 18f, -9f); l(17f, -3f); q(0f, 5f, -17f, -3f); z() }
            shape(neck, p.shade(0.15f), 0.9f)
            for (i in -2..2) line(i * 6f, -1f + (if (i % 2 == 0) 0f else 0.5f), i * 6f, 3f - kotlin.math.abs(i) * 0.4f, Dark.copy(alpha = 0.25f), 0.6f)
        }
        "hoodie" -> {
            clip(bp) {
                fill(bp, p)
                oval(0f, 34f, 40f, 12f, Dark.copy(alpha = 0.16f), ol = false)
                oval(-16f, 4f, 3.5f, 14f, Color.White.copy(alpha = 0.14f), ol = false)
            }
            // pocket
            val pocket = path { m(-17f, 12f); l(17f, 12f); l(21f, 25f); l(-21f, 25f); z() }
            fill(pocket, p.shade(0.14f)); outline(pocket, 0.8f)
            // strings
            line(-5f, -2f, -6f, 8f, a, 1.7f); line(5f, -2f, 6f, 8f, a, 1.7f)
            circle(-6f, 9f, 1.4f, a, ol = false); circle(6f, 9f, 1.4f, a, ol = false)
        }
        "varsity" -> {
            clip(bp) {
                fill(bp, p)
                fill(path { poly(-40f, 17f, 40f, 17f, 40f, 21f, -40f, 21f) }, a)
                fill(path { poly(-40f, 22f, 40f, 22f, 40f, 24.5f, -40f, 24.5f) }, a)
                oval(0f, 34f, 40f, 12f, Dark.copy(alpha = 0.16f), ol = false)
                // white sleeve stripes
                strokePath(path { m(-31f, -6f); q(-29f, 8f, -25f, 24f) }, a, 3.4f)
                strokePath(path { m(31f, -6f); q(29f, 8f, 25f, 24f) }, a, 3.4f)
            }
            line(0f, -2f, 0f, 27f, Dark.copy(alpha = 0.55f), 1f)
            val col = path { m(-19f, -9f); q(0f, -1f, 19f, -9f); l(18f, -3f); q(0f, 5f, -18f, -3f); z() }
            shape(col, a, 0.9f)
            circle(-12f, 8f, 4.6f, a, w = 0.9f)
            star5(-12f, 8f, 3f, p, ol = false)
        }
        "chefcoat" -> {
            clip(bp) {
                fill(bp, p)
                oval(0f, 34f, 40f, 12f, Dark.copy(alpha = 0.13f), ol = false)
                oval(-16f, 4f, 3.5f, 14f, Color.White.copy(alpha = 0.6f), ol = false)
            }
            line(0f, -2f, 0f, 27f, Dark.copy(alpha = 0.3f), 0.9f)
            for (dir in floatArrayOf(-1f, 1f)) for (y in floatArrayOf(2f, 10f, 18f)) circle(dir * 6f, y, 1.9f, a, w = 0.7f)
            val tie = path { poly(-7f, -3f, 7f, -3f, 0f, 5f) }
            shape(tie, Color(0xFFD64545), 0.8f)
        }
        "apron" -> {
            clip(bp) {
                fill(bp, a)
                oval(0f, 34f, 40f, 12f, Dark.copy(alpha = 0.13f), ol = false)
            }
            val ap = path { m(-12f, -5f); l(12f, -5f); l(21f, 29f); l(-21f, 29f); z() }
            clip(bp) { fill(ap, p) }
            outline(ap, 0.85f)
            line(-12f, -5f, -26f, -11f, p, 2.2f); line(12f, -5f, 26f, -11f, p, 2.2f)
            val pocket = path { m(-9f, 14f); l(9f, 14f); l(9f, 23f); l(-9f, 23f); z() }
            fill(pocket, p.shade(0.1f)); outline(pocket, 0.7f)
            circle(0f, 7f, 2.2f, a, ol = false)
        }
        "piratecoat" -> {
            clip(bp) {
                fill(bp, p)
                oval(0f, 34f, 40f, 12f, Dark.copy(alpha = 0.18f), ol = false)
                // white shirt frill
                fill(path { poly(-9f, -10f, 9f, -10f, 3f, 24f, -3f, 24f) }, Color(0xFFF7F1E3))
                // belt
                fill(path { poly(-40f, 16f, 40f, 16f, 40f, 21f, -40f, 21f) }, Dark)
            }
            for (dir in floatArrayOf(-1f, 1f)) {
                val lapel = path { poly(dir * 3f, -6f, dir * 19f, -10f, dir * 12f, 22f, dir * 5f, 22f) }
                fill(lapel, p.shade(0.18f)); outline(lapel, 0.8f)
                for (y in floatArrayOf(2f, 9f)) circle(dir * 10f, y, 1.8f, a, w = 0.6f)
            }
            rrect(-4.5f, 15.4f, 9f, 6.6f, 1.4f, a, ow = 0.8f)
            // ruffle at neck
            val ruff = path { m(-8f, -5f); q(-4f, 0f, 0f, -2f); q(4f, 0f, 8f, -5f); l(5f, 4f); l(0f, 1f); l(-5f, 4f); z() }
            shape(ruff, Color(0xFFFFFAF0), 0.7f)
        }
        "stripes" -> {
            clip(bp) {
                fill(bp, a)
                var y = -12f
                var i = 0
                while (y < 34f) {
                    if (i % 2 == 0) fill(path { poly(-40f, y, 40f, y, 40f, y + 5.2f, -40f, y + 5.2f) }, p)
                    y += 5.2f; i++
                }
                oval(0f, 34f, 40f, 12f, Dark.copy(alpha = 0.14f), ol = false)
            }
            val scarf = path { poly(-8f, -4f, 8f, -4f, 0f, 6f) }
            shape(scarf, Color(0xFFD64545), 0.8f)
        }
        "gi" -> {
            clip(bp) {
                fill(bp, p)
                oval(0f, 34f, 40f, 12f, Color.Black.copy(alpha = 0.2f), ol = false)
                oval(-17f, 4f, 3.5f, 14f, Color.White.copy(alpha = 0.1f), ol = false)
                strokePath(path { m(-22f, -10f); l(6f, 14f) }, a, 2.4f)
                strokePath(path { m(22f, -10f); l(-6f, 14f) }, a, 2.4f)
            }
            val obi = path { m(-30f, 12f); l(30f, 12f); l(30f, 18f); l(-30f, 18f); z() }
            clip(bp) { fill(obi, a); strokePath(obi, Dark.copy(alpha = 0.6f), 0.7f) }
            val knot = path { poly(-4f, 12f, 4f, 12f, 8f, 25f, 2f, 22f, -2f, 25f, -8f, 24f) }
            shape(knot, a, 0.7f)
        }
        "vest" -> {
            clip(bp) {
                fill(bp, p)
                oval(0f, 34f, 40f, 12f, Color.Black.copy(alpha = 0.18f), ol = false)
            }
            for (row in 0..2) {
                for (dir in floatArrayOf(-1f, 1f)) {
                    val y = -1f + row * 9f
                    rrect(if (dir < 0f) -22f else 2f, y, 20f, 7.4f, 2f, a, ol = true, ow = 0.65f)
                    inkLine((if (dir < 0f) -22f else 2f) + 3f, y + 3.7f, (if (dir < 0f) -22f else 2f) + 17f, y + 3.7f, 0.35f)
                }
            }
            line(-21f, -8f, -8f, 5f, a.shade(0.2f), 2.2f); line(21f, -8f, 8f, 5f, a.shade(0.2f), 2.2f)
        }
        "robe" -> {
            clip(bp) {
                fill(bp, p)
                oval(0f, 34f, 40f, 12f, Color.Black.copy(alpha = 0.2f), ol = false)
                oval(-17f, 4f, 3.5f, 14f, Color.White.copy(alpha = 0.14f), ol = false)
                fill(path { poly(-40f, 22f, 40f, 22f, 40f, 34f, -40f, 34f) }, a)
                fill(path { poly(-40f, 21f, 40f, 21f, 40f, 22.5f, -40f, 22.5f) }, p.shade(0.3f))
            }
            star(-15f, 6f, 4.5f, a); star(15f, 12f, 3.6f, a); star(4f, 0.5f, 3f, a)
            circle(-8f, 16f, 1.2f, a, ol = false); circle(11f, 2f, 1.1f, a, ol = false)
            val v = path { m(-8f, -8f); l(8f, -8f); l(0f, 6f); z() }
            fill(v, coat.light); outline(v, 0.7f)
        }
        "cape" -> {
            // front: little coat bib + clasp strap
            clip(bp) { oval(0f, 34f, 40f, 12f, Dark.copy(alpha = 0.14f), ol = false) }
            line(-17f, -8f, -6f, -4f, a.shade(0.2f), 2f); line(17f, -8f, 6f, -4f, a.shade(0.2f), 2f)
            circle(0f, -3f, 3.8f, a, w = 0.9f)
            circle(-0.8f, -3.8f, 1.1f, Color.White.copy(alpha = 0.8f), ol = false)
        }
        "cloak" -> {
            clip(bp) { oval(0f, 34f, 40f, 12f, Dark.copy(alpha = 0.14f), ol = false) }
            line(-17f, -8f, -6f, -4f, a, 2.2f); line(17f, -8f, 6f, -4f, a, 2.2f)
            circle(0f, -3f, 3.4f, a, w = 0.9f)
        }
        "royalcape" -> {
            clip(bp) { oval(0f, 34f, 40f, 12f, Dark.copy(alpha = 0.14f), ol = false) }
            // fluffy white collar
            val fur = listOf(
                floatArrayOf(-15f, -4f, 5.4f), floatArrayOf(-8f, -1f, 5.4f), floatArrayOf(0f, 0.5f, 5.6f),
                floatArrayOf(8f, -1f, 5.4f), floatArrayOf(15f, -4f, 5.4f),
            )
            blobs(fur, a)
            for (i in fur.indices) if (i % 2 == 0) oval(fur[i][0], fur[i][1] + 1f, 0.9f, 1.6f, Dark, ol = false)
            // gold chain + gem
            strokePath(path { m(-14f, 3f); q(0f, 14f, 14f, 3f) }, Color(0xFFF4C430), 1.5f)
            circle(0f, 10f, 3f, Color(0xFFE23D55), w = 0.8f)
        }
        "spacesuit" -> {
            clip(bp) {
                fill(bp, p)
                oval(0f, 34f, 40f, 12f, Color(0xFF6B7A99).copy(alpha = 0.3f), ol = false)
                oval(-17f, 4f, 3.5f, 14f, Color.White.copy(alpha = 0.7f), ol = false)
                fill(path { poly(-40f, 16f, 40f, 16f, 40f, 19.5f, -40f, 19.5f) }, a)
            }
            rrect(-11f, -1f, 22f, 12f, 3f, Color(0xFF47546E), ow = 0.8f)
            circle(-6f, 5f, 2f, a, w = 0.6f); circle(0f, 5f, 2f, Color(0xFF6BE0F2), w = 0.6f); circle(6f, 5f, 2f, Color(0xFFF2D14B), w = 0.6f)
            val ring = path { m(-19f, -8f); q(0f, 0f, 19f, -8f); l(18f, -3f); q(0f, 5f, -18f, -3f); z() }
            shape(ring, Color(0xFFD7DDE8), 0.9f)
            circle(-22f, 6f, 3.6f, a, w = 0.7f)
        }
        "flightsuit" -> {
            clip(bp) {
                fill(bp, p)
                oval(0f, 34f, 40f, 12f, Dark.copy(alpha = 0.2f), ol = false)
                oval(-17f, 4f, 3.5f, 14f, Color.White.copy(alpha = 0.2f), ol = false)
                fill(path { poly(-40f, 14f, 40f, 14f, 40f, 18f, -40f, 18f) }, a)
            }
            line(0f, -4f, 0f, 14f, Dark.copy(alpha = 0.6f), 1.2f)
            for (dir in floatArrayOf(-1f, 1f)) {
                rrect(if (dir < 0f) -19f else 5f, 1f, 14f, 8f, 2f, p.shade(0.15f), ow = 0.7f)
                line(dir * 5f, 3f, dir * 17f, 3f, Dark.copy(alpha = 0.4f), 0.6f)
            }
            circle(-25f, 8f, 3.2f, a, w = 0.7f); star5(-25f, 8f, 2f, p, ol = false)
            val col = path { m(-19f, -9f); q(0f, -1f, 19f, -9f); l(18f, -3f); q(0f, 5f, -18f, -3f); z() }
            shape(col, a, 0.8f)
        }
        "neon" -> {
            clip(bp) {
                fill(bp, p)
                oval(0f, 34f, 40f, 12f, Color.Black.copy(alpha = 0.25f), ol = false)
                for (w in floatArrayOf(5f, 2f)) {
                    val c = if (w > 3f) a.copy(alpha = 0.28f) else a
                    strokePath(path { m(-30f, 4f); l(-14f, 4f); l(-8f, 12f); l(8f, 12f) }, c, w)
                    strokePath(path { m(30f, 14f); l(16f, 14f); l(10f, 6f); l(8f, 6f) }, c, w)
                    strokePath(path { m(0f, 12f); l(0f, 27f) }, c, w)
                }
            }
            circle(-14f, 4f, 1.8f, a, ol = false); circle(16f, 14f, 1.8f, a, ol = false)
            val col = path { poly(-19f, -9f, -11f, 2f, 0f, -6f, 11f, 2f, 19f, -9f, 14f, -12f, -14f, -12f) }
            shape(col, p.shade(0.2f), 0.8f)
            strokePath(path { m(-11f, 2f); l(0f, -6f); l(11f, 2f) }, a, 1.6f)
        }
        "mech" -> {
            clip(bp) {
                fill(bp, p)
                oval(0f, 34f, 40f, 12f, Color(0xFF3A4660).copy(alpha = 0.3f), ol = false)
                oval(-16f, 3f, 4f, 14f, Color.White.copy(alpha = 0.5f), ol = false)
                strokePath(path { m(-40f, 14f); l(40f, 14f) }, p.shade(0.4f), 1.3f)
                strokePath(path { m(-14f, -12f); l(-14f, 30f) }, p.shade(0.4f), 1.1f)
                strokePath(path { m(14f, -12f); l(14f, 30f) }, p.shade(0.4f), 1.1f)
            }
            circle(0f, 5f, 6.2f, Color(0xFF2B3347), w = 0.9f)
            circle(0f, 5f, 3.8f, a.copy(alpha = 0.95f), ol = false)
            circle(-1f, 4f, 1.2f, Color.White.copy(alpha = 0.8f), ol = false)
            for (dir in floatArrayOf(-1f, 1f)) {
                oval(dir * 26f, -2f, 6f, 4.6f, p.shade(0.12f), w = 0.9f)
                circle(dir * 22f, 20f, 1.1f, p.shade(0.45f), ol = false); circle(dir * 22f, 8f, 1.1f, p.shade(0.45f), ol = false)
            }
        }
        "stitched" -> {
            clip(bp) {
                fill(bp, p)
                oval(0f, 34f, 40f, 12f, Dark.copy(alpha = 0.2f), ol = false)
                fill(path { poly(-40f, -14f, -2f, -14f, -2f, 8f, -40f, 8f) }, p.tint(0.2f))
                fill(path { poly(10f, 10f, 40f, 10f, 40f, 40f, 10f, 40f) }, p.shade(0.18f))
                strokePath(path { m(-2f, -14f); l(-2f, 40f) }, Dark, 1.4f)
                strokePath(path { m(-40f, 8f); l(-2f, 8f) }, Dark, 1.4f)
                strokePath(path { m(10f, 10f); l(40f, 10f) }, Dark, 1.4f)
            }
            for (i in 0..4) {
                val y = -8f + i * 7f
                line(-5f, y, 1f, y + 2f, a, 1.1f); line(-5f, y + 2f, 1f, y, a, 1.1f)
            }
            for (i in 0..3) {
                val x = 12f + i * 7f
                line(x, 7f, x + 2f, 13f, a, 1.1f); line(x + 2f, 7f, x, 13f, a, 1.1f)
            }
        }
        "dino" -> {
            clip(bp) {
                fill(bp, p)
                oval(0f, 34f, 40f, 12f, Dark.copy(alpha = 0.2f), ol = false)
                oval(0f, 12f, 14f, 18f, a, ol = false)
                for (y in floatArrayOf(5f, 10f, 15f, 20f, 25f)) {
                    strokePath(path { m(-12f, y); q(0f, y + 2.4f, 12f, y) }, a.shade(0.18f), 0.9f)
                }
                for (pt in arrayOf(floatArrayOf(-24f, 2f), floatArrayOf(24f, 6f), floatArrayOf(-22f, 18f), floatArrayOf(23f, 20f))) {
                    strokePath(path { m(pt[0] - 3f, pt[1]); q(pt[0], pt[1] + 3f, pt[0] + 3f, pt[1]) }, p.shade(0.25f), 1f)
                }
            }
        }
        "shark" -> {
            clip(bp) {
                fill(bp, p)
                oval(0f, 34f, 40f, 12f, Dark.copy(alpha = 0.2f), ol = false)
                oval(0f, 16f, 17f, 22f, a, ol = false)
            }
            for (dir in floatArrayOf(-1f, 1f)) for (k in 0..2) {
                strokePath(path { m(dir * (24f - k * 1.3f), 0f + k * 4.4f); q(dir * 21f, 2f + k * 4.4f, dir * (23f - k * 1.3f), 5f + k * 4.4f) }, p.shade(0.35f), 1.1f)
            }
        }
        "leather" -> {
            clip(bp) {
                fill(bp, p)
                oval(0f, 34f, 40f, 12f, Color.Black.copy(alpha = 0.3f), ol = false)
                oval(-18f, 2f, 3.5f, 13f, Color.White.copy(alpha = 0.13f), ol = false)
                fill(path { poly(-8f, -10f, 8f, -10f, 3f, 24f, -3f, 24f) }, Color(0xFFF2F2F2))
            }
            for (dir in floatArrayOf(-1f, 1f)) {
                val lapel = path { poly(dir * 3f, -9f, dir * 20f, -11f, dir * 14f, 6f, dir * 6f, 10f) }
                fill(lapel, p.tint(0.08f)); outline(lapel, 0.8f)
                circle(dir * 22f, 2f, 1.5f, a, ol = false)
                circle(dir * 24f, 8f, 1.5f, a, ol = false)
            }
            strokePath(path { m(-6f, 10f); l(5f, 26f) }, a, 1.1f)
            circle(4.6f, 25f, 1.8f, a, w = 0.6f)
        }
        "tee" -> {
            clip(bp) {
                fill(bp, p)
                oval(0f, 34f, 40f, 12f, Dark.copy(alpha = 0.16f), ol = false)
                oval(-17f, 3f, 3.5f, 14f, Color.White.copy(alpha = 0.6f), ol = false)
            }
            val bolt = path { poly(2f, 1f, -7f, 14f, -1f, 14f, -4f, 25f, 8f, 10f, 2f, 10f, 5f, 1f) }
            shape(bolt, a, 0.8f)
            val col = path { m(-18f, -9f); q(0f, -1f, 18f, -9f); l(17f, -4f); q(0f, 4f, -17f, -4f); z() }
            shape(col, p.shade(0.14f), 0.8f)
        }
        "overalls" -> {
            clip(bp) {
                fill(path { poly(-40f, 9f, 40f, 9f, 40f, 40f, -40f, 40f) }, p)
                fill(path { poly(-11f, -4f, 11f, -4f, 11f, 12f, -11f, 12f) }, p)
                oval(0f, 34f, 40f, 12f, Dark.copy(alpha = 0.16f), ol = false)
                oval(-16f, 18f, 3f, 9f, Color.White.copy(alpha = 0.14f), ol = false)
                strokePath(path { m(-40f, 9f); l(40f, 9f) }, p.shade(0.25f), 0.9f)
            }
            line(-9f, -4f, -15f, -11f, p, 2.6f); line(9f, -4f, 15f, -11f, p, 2.6f)
            circle(-9f, -3f, 1.7f, a, w = 0.6f); circle(9f, -3f, 1.7f, a, w = 0.6f)
            rrect(-6f, 4f, 12f, 6f, 1.5f, p.shade(0.15f), ow = 0.7f)
            line(-16f, 9f, -16f, 24f, p.shade(0.25f), 0.7f)
        }
        "armor" -> {
            clip(bp) {
                fill(bp, p)
                oval(0f, 34f, 40f, 12f, Color(0xFF7A5A0E).copy(alpha = 0.3f), ol = false)
                oval(-15f, 3f, 5f, 14f, Color.White.copy(alpha = 0.45f), ol = false)
                strokePath(path { m(0f, -12f); l(0f, 30f) }, a, 1.6f)
                strokePath(path { m(-30f, 6f); q(0f, 12f, 30f, 6f) }, a, 1.3f)
                strokePath(path { m(-30f, 17f); q(0f, 23f, 30f, 17f) }, a, 1.3f)
            }
            for (dir in floatArrayOf(-1f, 1f)) {
                oval(dir * 26f, -2f, 8f, 6f, p.tint(0.1f), w = 0.95f)
                oval(dir * 26f, -2f, 4.4f, 3f, a, ol = false)
                circle(dir * 10f, 12f, 1.2f, a.shade(0.3f), ol = false)
            }
            // gem
            circle(0f, 3f, 3.1f, Color(0xFF3AA0E8), w = 0.8f)
        }
        else -> Unit
    }
}
