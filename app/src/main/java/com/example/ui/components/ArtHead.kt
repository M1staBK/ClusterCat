package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path

private val Dark = Color(0xFF2A2230)

internal val HoodKinds = setOf("dinohood", "sharkhood", "pharaoh", "mummy")

/** Arch-shaped hood: a dome with a face opening cut out. Used by dino / shark / pharaoh. */
private fun Pen.hoodPath(top: Float, side: Float): Path = path {
    m(-side, -26f)
    c(-side - 5f, top + 6f, side + 5f, top + 6f, side, -26f)
    c(side - 4f, -37f, 24f, -48f, 0f, -49f)
    c(-24f, -48f, -side + 4f, -37f, -side, -26f)
    z()
}

/** Gear drawn on top of the face. */
internal fun Pen.drawHeadGear(kind: String, p: Color, a: Color, coat: CoatLook) {
    when (kind) {
        "bow" -> {
            for (dir in floatArrayOf(-1f, 1f)) {
                val loop = path { poly(23f, -58f, 23f + dir * 15f, -68f, 23f + dir * 15f, -48f) }
                shape(loop, p, 0.9f)
            }
            circle(23f, -58f, 3.6f, a, w = 0.9f)
            oval(20f, -61f, 1.2f, 0.9f, Color.White.copy(alpha = 0.8f), ol = false)
        }
        "beanie" -> {
            val dome = path { m(-30f, -46f); c(-33f, -76f, 33f, -76f, 30f, -46f); z() }
            shape(dome, p)
            clip(dome) {
                for (i in -4..4) line(i * 7f, -78f, i * 7f * 0.8f, -46f, p.shade(0.18f), 1f)
            }
            val band = path { m(-32f, -53f); q(0f, -57f, 32f, -53f); l(32f, -43f); q(0f, -39f, -32f, -43f); z() }
            shape(band, a, 0.95f)
            for (i in -4..4) line(i * 7f, -54f + kotlin.math.abs(i) * 0.5f, i * 7f, -42f + kotlin.math.abs(i) * 0.5f, Dark.copy(alpha = 0.18f), 0.8f)
            blobs(listOf(floatArrayOf(0f, -67f, 6.4f)), a)
            for (k in 0..3) circle(-2f + k * 1.8f, -68f + (k % 2) * 2f, 0.7f, Color.White.copy(alpha = 0.55f), ol = false)
        }
        "cap" -> {
            val dome = path { m(-30f, -46f); c(-32f, -72f, 32f, -72f, 30f, -46f); q(0f, -42f, -30f, -46f); z() }
            shape(dome, p)
            clip(dome) {
                oval(0f, -48f, 28f, 3f, Color.Black.copy(alpha = 0.18f), ol = false)
                line(0f, -70f, 0f, -48f, p.shade(0.18f), 1.1f)
                line(-15f, -66f, -8f, -48f, p.shade(0.18f), 1.1f); line(15f, -66f, 8f, -48f, p.shade(0.18f), 1.1f)
            }
            oval(0f, -48f, 29f, 4.4f, p.shade(0.22f), w = 0.95f)
            circle(0f, -71f, 2.6f, a, w = 0.8f)
            circle(0f, -58f, 5f, a, w = 0.8f)
            star5(0f, -58f, 3f, p, ol = false)
        }
        "chef" -> {
            blobs(listOf(floatArrayOf(-14f, -69f, 12f), floatArrayOf(0f, -76f, 14.5f), floatArrayOf(14f, -69f, 12f)), p)
            clip(path { m(-40f, -52f); l(40f, -52f); l(40f, -100f); l(-40f, -100f); z() }) {
                oval(-4f, -78f, 3.4f, 8f, a.copy(alpha = 0.55f), ol = false)
                oval(14f, -70f, 2.6f, 6f, a.copy(alpha = 0.55f), ol = false)
            }
            val band = path { m(-25f, -60f); l(25f, -60f); l(24f, -47f); q(0f, -43f, -24f, -47f); z() }
            shape(band, p, 0.95f)
            line(-12f, -58f, -12f, -47f, a.copy(alpha = 0.6f), 1f); line(0f, -58f, 0f, -45f, a.copy(alpha = 0.6f), 1f); line(12f, -58f, 12f, -47f, a.copy(alpha = 0.6f), 1f)
        }
        "beret" -> {
            val hat = path {
                m(-31f, -50f); c(-36f, -72f, 24f, -78f, 33f, -58f); c(37f, -48f, -26f, -42f, -31f, -50f); z()
            }
            shape(hat, p)
            clip(hat) { oval(10f, -48f, 26f, 5f, Color.Black.copy(alpha = 0.16f), ol = false); oval(-12f, -63f, 9f, 4f, Color.White.copy(alpha = 0.22f), ol = false) }
            line(-2f, -69f, 0f, -75f, p.shade(0.3f), 2.8f)
            circle(-22f, -54f, 3f, a, w = 0.8f)
        }
        "bandana" -> {
            val cloth = path {
                m(-34f, -36f); c(-37f, -64f, 37f, -64f, 34f, -36f)
                c(22f, -44f, 10f, -42f, 0f, -45f); c(-10f, -42f, -22f, -44f, -34f, -36f); z()
            }
            shape(cloth, p)
            clip(cloth) {
                for (pt in arrayOf(floatArrayOf(-18f, -52f), floatArrayOf(-4f, -57f), floatArrayOf(14f, -54f), floatArrayOf(25f, -47f), floatArrayOf(-27f, -44f), floatArrayOf(5f, -47f))) {
                    circle(pt[0], pt[1], 1.7f, a, ol = false)
                }
            }
            val knot = path { poly(33f, -42f, 47f, -50f, 44f, -38f, 50f, -34f, 36f, -35f) }
            shape(knot, p, 0.9f)
            // eyepatch
            line(-12f, -31f, -34f, -44f, Dark, 1.6f); line(-12f, -31f, 14f, -46f, Dark, 1.6f)
            oval(-12.5f, -31f, 8f, 9f, Dark, w = 0.9f)
            oval(-14.5f, -34f, 2.4f, 1.6f, Color.White.copy(alpha = 0.3f), ol = false)
        }
        "tricorn" -> {
            val hat = path {
                m(-40f, -45f); l(-27f, -68f); q(0f, -76f, 27f, -68f); l(40f, -45f); q(0f, -57f, -40f, -45f); z()
            }
            shape(hat, p)
            clip(hat) { oval(0f, -50f, 40f, 4f, Color.Black.copy(alpha = 0.25f), ol = false); oval(-12f, -66f, 12f, 3f, Color.White.copy(alpha = 0.16f), ol = false) }
            strokePath(path { m(-40f, -45f); q(0f, -57f, 40f, -45f) }, a, 2.4f)
            circle(0f, -60f, 4.6f, Color(0xFFF5F1E6), w = 0.8f)
            circle(-1.6f, -60.4f, 0.9f, Dark, ol = false); circle(1.6f, -60.4f, 0.9f, Dark, ol = false)
            line(-1.6f, -57.6f, 1.6f, -57.6f, Dark, 0.7f)
            // feather
            val fe = path { m(30f, -64f); q(46f, -78f, 44f, -58f); q(38f, -62f, 30f, -64f); z() }
            shape(fe, a.tint(0.2f), 0.7f)
        }
        "ninjamask" -> {
            val mask = path { m(-34f, -26f); q(0f, -17f, 34f, -26f); c(33f, -12f, 16f, -6f, 0f, -6f); c(-16f, -6f, -33f, -12f, -34f, -26f); z() }
            shape(mask, p, 1f)
            strokePath(path { m(-34f, -26f); q(0f, -17f, 34f, -26f) }, a, 1.6f)
            clip(mask) { oval(0f, -1f, 40f, 12f, Color.Black.copy(alpha = 0.25f), ol = false) }
            for (dir in floatArrayOf(-1f, 1f)) line(dir * 4f, -42f, dir * 20f, -38f, inkColor, 2.4f)
        }
        "headband" -> {
            val band = path { m(-34f, -41f); q(0f, -48f, 34f, -41f); l(34f, -49f); q(0f, -56f, -34f, -49f); z() }
            shape(band, p, 0.95f)
            rrect(-10f, -54f, 20f, 11f, 3f, Color(0xFFB8C0CC), ow = 0.9f)
            rrect(-7.5f, -51.4f, 15f, 6f, 1.6f, Color(0xFFD9DEE6), ol = false)
            strokePath(path { m(-4f, -49f); l(4f, -49f); m(0f, -51f); l(0f, -46f) }, Dark, 1f)
            val t1 = path { m(32f, -46f); q(44f, -48f, 54f, -38f); l(48f, -36f); q(42f, -42f, 33f, -41f); z() }
            val t2 = path { m(32f, -44f); q(42f, -38f, 50f, -26f); l(44f, -27f); q(40f, -35f, 33f, -39f); z() }
            shape(t2, p.shade(0.12f), 0.8f); shape(t1, p, 0.8f)
        }
        "wizard" -> {
            oval(0f, -50f, 41f, 8.8f, p.shade(0.15f), w = 1f)
            val cone = path {
                m(-27f, -52f); c(-23f, -68f, -7f, -86f, 12f, -95f)
                c(9f, -80f, 19f, -66f, 27f, -52f); q(0f, -45f, -27f, -52f); z()
            }
            shape(cone, p)
            clip(cone) {
                oval(-12f, -68f, 6f, 16f, Color.White.copy(alpha = 0.12f), ol = false)
                fill(path { m(-30f, -57f); q(0f, -50f, 30f, -57f); l(30f, -49f); q(0f, -42f, -30f, -49f); z() }, a)
            }
            outline(cone, 1f)
            star(-5f, -72f, 4f, a, ol = false); star(8f, -81f, 2.8f, a, ol = false)
            circle(-12f, -62f, 1.1f, a, ol = false)
        }
        "witch" -> {
            oval(0f, -50f, 44f, 9.5f, p.shade(0.1f), w = 1f)
            val cone = path {
                m(-24f, -52f); c(-20f, -64f, -12f, -72f, -6f, -80f)
                c(-4f, -88f, 8f, -90f, 16f, -84f)
                c(10f, -82f, 8f, -80f, 12f, -74f)
                c(18f, -66f, 24f, -60f, 26f, -52f); q(0f, -45f, -24f, -52f); z()
            }
            shape(cone, p)
            clip(cone) {
                fill(path { m(-30f, -57f); q(0f, -50f, 30f, -57f); l(30f, -49f); q(0f, -42f, -30f, -49f); z() }, a)
                oval(-12f, -66f, 5f, 14f, Color.White.copy(alpha = 0.12f), ol = false)
            }
            rrect(-5.5f, -55.5f, 11f, 9f, 1.5f, Color(0xFFF4C430), ow = 0.8f)
            rrect(-2.6f, -52.8f, 5.2f, 3.6f, 0.8f, p, ol = false)
        }
        "helmet" -> {
            // glass bubble over head; neck ring
            val bubble = path { m(-41f, -32f); c(-41f, -66f, 41f, -66f, 41f, -32f); c(41f, -4f, 20f, -3f, 0f, -3f); c(-20f, -3f, -41f, -4f, -41f, -32f); z() }
            fill(bubble, Color(0xFFBFE9FF).copy(alpha = 0.22f))
            strokePath(bubble, Color(0xFFDDF3FF), 2.2f)
            outline(bubble, 1.2f)
            strokePath(path { m(-30f, -50f); q(-24f, -58f, -12f, -61f) }, Color.White.copy(alpha = 0.85f), 2.4f)
            circle(-34f, -42f, 1.5f, Color.White.copy(alpha = 0.85f), ol = false)
            val ring = path { m(-36f, -8f); q(0f, 4f, 36f, -8f); l(35f, 0f); q(0f, 12f, -35f, 0f); z() }
            shape(ring, p.shade(0.08f), 1f)
            strokePath(path { m(-34f, -4f); q(0f, 7f, 34f, -4f) }, a, 1.4f)
            circle(-26f, -2f, 1.4f, a, ol = false); circle(26f, -2f, 1.4f, a, ol = false)
        }
        "antennae" -> {
            val band = path { m(-23f, -53f); q(0f, -61f, 23f, -53f) }
            tube(band, p.shade(0.25f), 3.2f)
            for (dir in floatArrayOf(-1f, 1f)) {
                val st = path { m(dir * 12f, -57f); q(dir * 20f, -73f, dir * 27f, -79f) }
                tube(st, p, 1.7f)
                circle(dir * 27f, -82f, 5f, a, w = 0.95f)
                circle(dir * 25.6f, -83.6f, 1.5f, Color.White.copy(alpha = 0.8f), ol = false)
            }
        }
        "visor" -> {
            val v = path {
                m(-33f, -40f); q(0f, -44f, 33f, -40f); l(34f, -27f); q(0f, -22f, -34f, -27f); z()
            }
            fill(v, a.copy(alpha = 0.9f))
            clip(v) {
                strokePath(path { m(-34f, -31.5f); l(34f, -31.5f) }, p.copy(alpha = 0.35f), 5f)
                oval(-12f, -37f, 9f, 2.6f, Color.White.copy(alpha = 0.2f), ol = false)
            }
            strokePath(path { m(-30f, -31.5f); l(30f, -31.5f) }, p, 1.2f)
            outline(v, 1.1f)
            for (dir in floatArrayOf(-1f, 1f)) {
                circle(dir * 12.5f, -31.5f, 3.4f, p, ol = false)
                circle(dir * 12.5f, -31.5f, 1.5f, Color.White, ol = false)
            }
            tube(path { m(31f, -40f); l(40f, -54f) }, Color(0xFF5B6478), 1.3f)
            circle(40.5f, -55f, 2.6f, p, w = 0.8f)
        }
        "headphones" -> {
            val band = path { m(-34f, -34f); c(-38f, -76f, 38f, -76f, 34f, -34f) }
            tube(band, a, 3.4f)
            strokePath(path { m(-30f, -58f); q(0f, -67f, 30f, -58f) }, p, 1.4f)
            for (dir in floatArrayOf(-1f, 1f)) {
                rrect(if (dir < 0f) -43f else 31f, -45f, 12f, 22f, 5.4f, p, ow = 1f)
                oval(dir * 37f, -34f, 2.8f, 6.8f, a, ol = false)
                oval(dir * 37f, -34f, 1.2f, 2.8f, p.tint(0.5f), ol = false)
            }
        }
        "mummy" -> {
            val head = headPath()
            val wrapC = p
            clip(head) {
                for (y in floatArrayOf(-58f, -51f, -44f, -16f, -9f)) {
                    band(path { m(-42f, y + 3f); l(42f, y - 3f) }, wrapC, 5.6f)
                }
            }
            val flap = path { m(32f, -48f); q(44f, -46f, 48f, -36f); l(42f, -36f); q(38f, -42f, 31f, -43f); z() }
            shape(flap, wrapC, 0.8f)
            outline(head, 1.1f)
        }
        "vampire" -> {
            val hair = path {
                m(-34f, -36f); c(-37f, -64f, 37f, -64f, 34f, -36f)
                c(26f, -49f, 10f, -48f, 0f, -53f); c(-10f, -48f, -26f, -49f, -34f, -36f); z()
            }
            shape(hair, p)
            clip(hair) { oval(-14f, -58f, 10f, 3.4f, Color.White.copy(alpha = 0.2f), ol = false) }
            for (dir in floatArrayOf(-1f, 1f)) {
                val fang = path { poly(dir * 4.2f - 1.6f, -17.5f, dir * 4.2f + 1.6f, -17.5f, dir * 4.2f, -12.5f) }
                shape(fang, Color.White, 0.6f)
            }
        }
        "dinohood" -> drawAnimalHood(p, a, dino = true)
        "sharkhood" -> drawAnimalHood(p, a, dino = false)
        "mohawk" -> {
            val back = path { poly(-8f, -54f, -10f, -70f, -4f, -62f, 0f, -80f, 4f, -62f, 10f, -70f, 8f, -54f) }
            shape(back, p)
            val front = path { poly(-4f, -55f, -4f, -66f, 0f, -61f, 4f, -66f, 4f, -55f) }
            fill(front, a)
            for (dir in floatArrayOf(-1f, 1f)) circle(dir * 31f, -48f, 2f, Color(0xFFD7DDE8), w = 0.6f)
        }
        "shades" -> {
            for (dir in floatArrayOf(-1f, 1f)) {
                val lens = path {
                    m(dir * 2f, -40f); l(dir * 22f, -40f); q(dir * 24f, -27f, dir * 13f, -24f); q(dir * 3f, -26f, dir * 2f, -40f); z()
                }
                shape(lens, p, 1f)
                clip(lens) {
                    strokePath(path { m(dir * 6f, -37f); l(dir * 11f, -29f) }, Color.White.copy(alpha = 0.6f), 1.6f)
                    strokePath(path { m(dir * 11f, -38f); l(dir * 14f, -33f) }, Color.White.copy(alpha = 0.4f), 1f)
                }
                line(dir * 22f, -37f, dir * 34f, -35f, p, 1.6f)
            }
            line(-2f, -37f, 2f, -37f, p, 1.8f)
        }
        "crown" -> {
            val crown = path {
                m(-22f, -51f); l(-25f, -73f); l(-12f, -62f); l(0f, -78f); l(12f, -62f); l(25f, -73f); l(22f, -51f); q(0f, -45f, -22f, -51f); z()
            }
            shape(crown, p)
            clip(crown) { oval(-10f, -62f, 4f, 11f, Color.White.copy(alpha = 0.35f), ol = false) }
            strokePath(path { m(-21f, -55f); q(0f, -49f, 21f, -55f) }, p.shade(0.3f), 1.2f)
            circle(0f, -57f, 3.4f, a, w = 0.8f)
            circle(-12f, -56f, 2.2f, Color(0xFF3AA0E8), w = 0.7f); circle(12f, -56f, 2.2f, Color(0xFF3AA0E8), w = 0.7f)
            circle(-25f, -73f, 2.3f, Color.White, w = 0.7f); circle(0f, -78f, 2.6f, Color.White, w = 0.7f); circle(25f, -73f, 2.3f, Color.White, w = 0.7f)
        }
        "pharaoh" -> {
            // striped lappets hanging at the sides
            for (dir in floatArrayOf(-1f, 1f)) {
                val lap = path { poly(dir * 36f, -28f, dir * 46f, -3f, dir * 30f, -1f, dir * 27f, -26f) }
                shape(lap, p, 0.95f)
                clip(lap) {
                    for (i in 0..4) line(dir * 20f, -26f + i * 6f, dir * 52f, -22f + i * 6f, a, 2.2f)
                }
            }
            val hood = hoodPath(-70f, 38f)
            fill(hood, p)
            clip(hood) {
                for (i in -3..4) line(-45f, -48f + i * 8f, 45f, -38f + i * 8f, a, 3f)
                oval(-12f, -62f, 8f, 3f, Color.White.copy(alpha = 0.3f), ol = false)
            }
            outline(hood, 1.1f)
            val cobra = path { poly(0f, -62f, -4f, -50f, 4f, -50f) }
            shape(cobra, a, 0.8f)
        }
        "sprout" -> {
            tube(path { m(0f, -55f); q(2f, -64f, 0f, -71f) }, a, 1.8f)
            for (dir in floatArrayOf(-1f, 1f)) {
                val leaf = path {
                    m(0f, -69f); c(dir * 5f, -81f, dir * 21f, -80f, dir * 23f, -72f)
                    c(dir * 15f, -64f, dir * 6f, -64f, 0f, -69f); z()
                }
                shape(leaf, p, 0.95f)
                strokePath(path { m(dir * 2f, -69f); q(dir * 11f, -72f, dir * 19f, -72f) }, a, 0.9f)
            }
            circle(0f, -55f, 2.2f, a.shade(0.2f), w = 0.7f)
        }
        "flowercrown" -> {
            strokePath(path { m(-31f, -42f); q(0f, -66f, 31f, -42f) }, Color(0xFF4CAF50), 2.6f)
            for (fx in floatArrayOf(-26f, -13f, 0f, 13f, 26f)) {
                val fy = -59f + fx * fx / 85f
                oval(fx + (if (fx < 0f) -4f else 4f), fy + 1f, 3.2f, 1.8f, Color(0xFF3E9E45), w = 0.7f)
                val petal = if ((fx / 13f).toInt() % 2 == 0) p else p.shade(0.12f)
                for (k in 0 until 5) {
                    val ang = (k * 72f - 90f) * 0.0174533f
                    circle(fx + kotlin.math.cos(ang) * 3.7f, fy + kotlin.math.sin(ang) * 3.7f, 2.7f, petal, w = 0.7f)
                }
                circle(fx, fy, 2.3f, a, w = 0.7f)
            }
        }
        "strawhat" -> {
            oval(0f, -48f, 46f, 9f, p.shade(0.1f), w = 1f)
            val dome = path { m(-25f, -50f); c(-27f, -80f, 27f, -80f, 25f, -50f); q(0f, -44f, -25f, -50f); z() }
            shape(dome, p)
            clip(dome) {
                for (i in -5..5) line(i * 5f, -80f, i * 6f, -45f, p.shade(0.2f), 0.6f)
                for (y in floatArrayOf(-72f, -64f, -57f)) line(-30f, y, 30f, y, p.shade(0.14f), 0.6f)
                oval(-10f, -68f, 6f, 10f, Color.White.copy(alpha = 0.16f), ol = false)
            }
            val ribbon = path { m(-25.5f, -55f); q(0f, -48f, 25.5f, -55f); l(25f, -49f); q(0f, -42f, -25f, -49f); z() }
            shape(ribbon, a, 0.9f)
            val bow = path { poly(20f, -50f, 31f, -56f, 29f, -44f) }
            shape(bow, a, 0.8f)
        }
        "gills" -> {
            for (dir in floatArrayOf(-1f, 1f)) {
                for (k in 0..2) {
                    val sx = dir * 31f
                    val sy = -38f + k * 7f
                    val ex = dir * (51f - k * 1.5f)
                    val ey = -52f + k * 12f
                    tube(path { m(sx, sy); q(dir * 42f, sy - 8f, ex, ey) }, p, 2.2f)
                    for (j in -1..1) {
                        circle(ex + dir * 2.5f, ey + j * 3f, 2.3f, a, w = 0.7f)
                    }
                }
            }
        }
        else -> Unit
    }
}

private fun Pen.drawAnimalHood(p: Color, a: Color, dino: Boolean) {
    // crest on top (drawn behind hood)
    if (dino) {
        for (i in -1..1) {
            val sp = path { poly(i * 13f - 7f, -58f, i * 13f, -75f + kotlin.math.abs(i) * 6f, i * 13f + 7f, -58f) }
            shape(sp, a, 0.9f)
        }
    } else {
        val fin = path { m(-10f, -60f); q(-4f, -72f, 6f, -82f); q(12f, -70f, 14f, -58f); z() }
        shape(fin, p.shade(0.15f), 1f)
    }
    val hood = hoodPath(-70f, 37f)
    fill(hood, p)
    clip(hood) {
        oval(-14f, -62f, 9f, 3.4f, Color.White.copy(alpha = 0.26f), ol = false)
        oval(0f, -30f, 44f, 20f, Color.Black.copy(alpha = 0.0f), ol = false)
        if (dino) {
            for (pt in arrayOf(floatArrayOf(-26f, -44f), floatArrayOf(24f, -47f), floatArrayOf(-8f, -64f), floatArrayOf(8f, -60f))) {
                oval(pt[0], pt[1], 3.4f, 2.4f, a.copy(alpha = 0.5f), ol = false)
            }
        }
    }
    outline(hood, 1.1f)
    if (dino) {
        for (dir in floatArrayOf(-1f, 1f)) {
            circle(dir * 17f, -56f, 5.6f, Color.White, w = 0.9f)
            circle(dir * 17f + dir * 0.6f, -55.6f, 2.4f, Dark, ol = false)
            circle(dir * 16f, -57f, 0.9f, Color.White, ol = false)
        }
    } else {
        // teeth along the face opening
        for (i in -4..4) {
            val x = i * 5.6f
            val y = -49f + (i * i) * 0.14f + kotlin.math.abs(i) * 0.4f
            val tooth = path { poly(x - 2.6f, y - 0.6f, x + 2.6f, y - 0.6f, x, y + 4.6f) }
            shape(tooth, Color.White, 0.5f)
        }
        for (dir in floatArrayOf(-1f, 1f)) {
            circle(dir * 22f, -53f, 3f, Dark, ol = false)
            circle(dir * 21.2f, -54f, 0.9f, Color.White, ol = false)
        }
    }
}


/** Things that sit behind the head (drawn before the ears and head). */
internal fun Pen.drawHeadBack(kind: String, p: Color, a: Color) {
    when (kind) {
        "mane" -> {
            val outer = ArrayList<FloatArray>()
            val inner = ArrayList<FloatArray>()
            for (k in 0 until 14) {
                val ang = (k * 360f / 14f - 90f) * 0.0174533f
                outer.add(floatArrayOf(kotlin.math.cos(ang) * 33f, -31f + kotlin.math.sin(ang) * 31f, 11.5f))
                inner.add(floatArrayOf(kotlin.math.cos(ang) * 34f, -31f + kotlin.math.sin(ang) * 32f, 5.2f))
            }
            blobs(outer, p)
            for (c in inner) circle(c[0], c[1], c[2], a, ol = false)
            circle(0f, -31f, 30f, p.shade(0.1f), ol = false)
        }
    }
}

/** Gear kinds that completely cover the ears. */
internal val EarCoveringKinds = setOf(
    "beanie", "cap", "chef", "beret", "wizard", "witch", "tricorn", "strawhat",
    "pharaoh", "dinohood", "sharkhood", "mummy",
)
