package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import com.example.game.BedLook
import com.example.game.CrateLooks
import com.example.game.FloorStyle
import com.example.game.WallStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.graphics.Canvas as GfxCanvas

private const val TAU = 2f * PI.toFloat()

// sprites cut out of the painted backgrounds (all backgrounds are 1008 x 2052 pixels)
private const val IMG_PX_W = 1008f
private const val IMG_PX_H = 2052f
private const val FLAP_X0 = 270f
private const val FLAP_Y0 = 795f
private const val FLAP_W = 140f
private const val FLAP_H = 130f
/** A swimmer: home position (room image pixels), how far it drifts, laps per minute. */
private class Swimmer(val name: String, val x: Float, val y: Float, val range: Float, val laps: Int, val phase: Float)
private const val ART_SCALE = 1.409f
private val SEA = listOf(
    Swimmer("shark", 642f, 600f, 90f, 2, 0f),
    Swimmer("turtle", 588f, 713f, 60f, 1, 2f),
    Swimmer("ray", 777f, 366f, 90f, 2, 1f),
    Swimmer("school", 109f, 395f, 60f, 3, 3f),
    Swimmer("fish1", 332f, 383f, 60f, 4, 4f),
    Swimmer("yellow", 476f, 732f, 35f, 5, 5f),
    Swimmer("angel", 526f, 750f, 40f, 4, 1.5f),
    Swimmer("shoal", 160f, 589f, 30f, 3, 2.5f),
)
private const val CRATE_X0 = 630f
private const val CRATE_Y0 = 820f
private const val CRATE_W = 330f
private const val CRATE_H = 220f

/** The flap panel of each painted room: left, top, right, bottom in image pixels. */
private val FLAP_BOX: Map<String, FloatArray> = mapOf(
    "attic" to floatArrayOf(294f, 828f, 374f, 912f),
    "winter" to floatArrayOf(302f, 832f, 367f, 905f),
    "valentine" to floatArrayOf(302f, 815f, 374f, 899f),
    "neon" to floatArrayOf(297f, 830f, 371f, 900f),
    "sunset" to floatArrayOf(291f, 835f, 368f, 900f),
    "summer" to floatArrayOf(298f, 819f, 373f, 901f),
    "sage" to floatArrayOf(291f, 820f, 373f, 897f),
    "ocean" to floatArrayOf(294f, 828f, 374f, 912f),
    "halloween" to floatArrayOf(286f, 823f, 372f, 896f),
    "night" to floatArrayOf(282f, 821f, 371f, 897f),
    "christmas" to floatArrayOf(301f, 826f, 371f, 901f),
)

/** Colour filter that dyes a picture: everything becomes shades of [tint] (black outlines stay black). */
internal fun dyeFilter(tint: Long): ColorFilter {
    val c = Color(tint)
    val g = 1.28f
    val lr = 0.30f; val lg = 0.59f; val lb = 0.11f
    return ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                g * c.red * lr, g * c.red * lg, g * c.red * lb, 0f, 0f,
                g * c.green * lr, g * c.green * lg, g * c.green * lb, 0f, 0f,
                g * c.blue * lr, g * c.blue * lg, g * c.blue * lb, 0f, 0f,
                0f, 0f, 0f, 1f, 0f,
            ),
        ),
    )
}
private fun wave(t: Float, period: Float, phase: Float = 0f) = sin((t / period + phase) * TAU)

/** 0..1 position in a loop that repeats every [period] seconds (period must divide 60). */
private fun loop(t: Float, period: Float, offset: Float = 0f): Float {
    val v = (t / period + offset) % 1f
    return if (v < 0f) v + 1f else v
}

private fun renderStatic(wall: WallStyle, floor: FloorStyle): ImageBitmap {
    val s = 1.4f
    val bmp = ImageBitmap((RW * s).toInt(), (RH * s).toInt())
    val canvas = GfxCanvas(bmp)
    CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, canvas, Size(RW * s, RH * s)) {
        scale(s, Offset.Zero) { drawRoomStatic(wall, floor) }
    }
    return bmp
}

/**
 * The whole room behind the cats: the wall and floor (drawn once into a bitmap), then the
 * decorations, the storage crate and the theme's own animation, all in design units mapped onto
 * the screen with [scale] and the offsets.
 */
@Composable
internal fun RoomLayers(
    roomId: String,
    fx: String,
    wall: WallStyle,
    floor: FloorStyle,
    decor: List<String>,
    crateX: Float,
    crateY: Float,
    crateHot: Boolean,
    voidHot: Boolean = false,
    voidOpen: Float = 0f,
    crateLookId: String = "orig",
    zoom: Float,
    offX: Float,
    offY: Float,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val paintedId = remember(roomId) {
        if (PAINTED_ROOMS) context.resources.getIdentifier("room_$roomId", "drawable", context.packageName) else 0
    }
    val painted = paintedId != 0
    val bitmap by produceState<ImageBitmap?>(null, wall.id, floor.id, paintedId) {
        value = withContext(Dispatchers.Default) {
            if (painted) ImageBitmap.imageResource(context.resources, paintedId) else renderStatic(wall, floor)
        }
    }
    // rooms whose windows look out on something (the ocean): the scenery sits behind the room picture,
    // and the room picture is see-through where there is glass
    val backdrop by produceState<ImageBitmap?>(null, roomId) {
        value = withContext(Dispatchers.Default) {
            val id = context.resources.getIdentifier("room_${roomId}_back", "drawable", context.packageName)
            if (PAINTED_ROOMS && id != 0) ImageBitmap.imageResource(context.resources, id) else null
        }
    }
    val crateSprite by produceState<ImageBitmap?>(null, roomId) {
        value = withContext(Dispatchers.Default) {
            val id = context.resources.getIdentifier("crate_$roomId", "drawable", context.packageName)
            if (id != 0) ImageBitmap.imageResource(context.resources, id) else null
        }
    }
    val flapSprite by produceState<ImageBitmap?>(null, roomId) {
        value = withContext(Dispatchers.Default) {
            val id = context.resources.getIdentifier("flap_$roomId", "drawable", context.packageName)
            if (id != 0) ImageBitmap.imageResource(context.resources, id) else null
        }
    }
    val crateDye = remember(crateLookId) { if (crateLookId == "orig") null else dyeFilter(CrateLooks.get(crateLookId).tint) }
    val transition = rememberInfiniteTransition(label = "room")
    val clock by transition.animateFloat(
        initialValue = 0f,
        targetValue = 60f,
        animationSpec = infiniteRepeatable(tween(60_000, easing = LinearEasing), RepeatMode.Restart),
        label = "roomClock",
    )
    // ocean room: the sea life swims behind the room picture, so beams and pillars cover it
    val sea = remember(roomId) {
        if (roomId != "ocean") emptyList() else SEA.mapNotNull { s ->
            val id = context.resources.getIdentifier("sea_${s.name}", "drawable", context.packageName)
            if (id == 0) null else s to ImageBitmap.imageResource(context.resources, id)
        }
    }
    // neon room: the lit parts of the painted signs and arcade, cut out so they can be animated
    val neonBits = remember(roomId) {
        if (roomId != "neon") emptyMap<String, ImageBitmap>() else NEON_PIECES.mapNotNull { (name, piece) ->
            val id = context.resources.getIdentifier(piece.res, "drawable", context.packageName)
            if (id == 0) null else name to ImageBitmap.imageResource(context.resources, id)
        }.toMap()
    }
    val bmp = bitmap
    val back = backdrop
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(Color(wall.c1).copy(alpha = 1f))
        val dstW = (RW * zoom).toInt() + 1
        val dstH = (RH * zoom).toInt() + 1
        if (back != null) {
            // the scenery behind the glass
            drawImage(
                image = back,
                srcSize = IntSize(back.width, back.height),
                dstOffset = IntOffset(offX.toInt(), offY.toInt()),
                dstSize = IntSize(dstW, dstH),
                filterQuality = FilterQuality.Medium,
            )
        }
        if (painted) {
            val sx = dstW / IMG_PX_W
            val sy = dstH / IMG_PX_H
            val ox = offX.toInt().toFloat()
            val oy = offY.toInt().toFloat()
            for ((s, img) in sea) {
                // whole numbers of laps per 60 s clock, so nothing jumps when it restarts
                val a = clock / 60f * TAU * s.laps + s.phase
                val x = ox + (s.x + sin(a) * s.range) * sx
                val y = oy + (s.y + sin(a * 3f) * 7f) * sy
                val w = img.width * ART_SCALE * sx
                val h = img.height * ART_SCALE * sy
                // the painted animals face left; mirror them while they swim right
                scale(if (cos(a) > 0f) -1f else 1f, 1f, Offset(x + w / 2f, y + h / 2f)) {
                    drawImage(img, dstOffset = IntOffset(x.roundToInt(), y.roundToInt()), dstSize = IntSize(w.roundToInt(), h.roundToInt()))
                }
            }
        }
        // the room picture itself, on top of the scenery and the swimmers
        if (bmp != null) {
            drawImage(
                image = bmp,
                srcSize = IntSize(bmp.width, bmp.height),
                dstOffset = IntOffset(offX.toInt(), offY.toInt()),
                dstSize = IntSize(dstW, dstH),
                filterQuality = FilterQuality.Medium,
            )
        }
        if (painted) {
            val sx = dstW / IMG_PX_W
            val sy = dstH / IMG_PX_H
            val ox = offX.toInt().toFloat()
            val oy = offY.toInt().toFloat()
            val cs = crateSprite
            if (cs != null && crateDye != null) {
                drawImage(
                    image = cs,
                    dstOffset = IntOffset((ox + CRATE_X0 * sx).roundToInt(), (oy + CRATE_Y0 * sy).roundToInt()),
                    dstSize = IntSize((CRATE_W * sx).roundToInt() + 1, (CRATE_H * sy).roundToInt() + 1),
                    colorFilter = crateDye,
                    filterQuality = FilterQuality.Medium,
                )
            }
            drawFlap(flapSprite, FLAP_BOX[roomId], voidOpen, voidHot, clock, ox, oy, sx, sy)
            if (neonBits.isNotEmpty()) drawNeonPieces(neonBits, clock, ox, oy, sx, sy)
        }
        translate(offX, offY) {
            scale(zoom, Offset.Zero) {
                val t = clock
                // far to near: wall item, floor items, crate, then the weather of the room
                if (!painted) {
                    drawDecorSlot(decor.getOrElse(2) { "" }, 2, t, roomId)
                    drawDecorSlot(decor.getOrElse(0) { "" }, 0, t, roomId)
                    drawDecorSlot(decor.getOrElse(1) { "" }, 1, t, roomId)
                    drawCrate(crateX, crateY, crateHot, t)
                }
                if (painted && crateHot) {
                    // the painted carrier is the drop target: ring it in gold while a cat is dragged over it
                    val pulse = 0.5f + 0.5f * wave(t, 1f)
                    drawOval(Color(0xFFF5C947), Offset(crateX - 120f, crateY - 78f), Size(240f, 156f), 0.5f + 0.4f * pulse, Stroke(5f))
                }
                drawFx(fx, t)
            }
        }
    }
}

private fun DrawScope.drawDecorSlot(id: String, slot: Int, t: Float, theme: String) {
    val x = when (slot) { 0 -> DECOR_LEFT_X; 1 -> DECOR_RIGHT_X; else -> DECOR_WALL_X }
    val y = when (slot) { 0 -> DECOR_FLOOR_Y; 1 -> DECOR_FLOOR_Y + 10f; else -> DECOR_WALL_Y }
    if (id.isEmpty()) {
        // an empty spot: a dashed hint that it can be filled
        val cy = if (slot == 2) y else y - 40f
        drawCircle(Color.White, 34f, Offset(x, cy), 0.28f, Stroke(3f))
        drawLine(Color.White, Offset(x - 12f, cy), Offset(x + 12f, cy), 4f, StrokeCap.Round, null, 0.5f)
        drawLine(Color.White, Offset(x, cy - 12f), Offset(x, cy + 12f), 4f, StrokeCap.Round, null, 0.5f)
    } else {
        drawDecor(id, x, y, t, theme)
    }
}

// ------------------------------------------------------------------------ the room animations

private fun DrawScope.drawFx(fx: String, t: Float) {
    when (fx) {
        "dust" -> fxDust(t)
        "pollen" -> fxMotes(t, Color(0xFFE8F5A0), Color(0xFF9BD67A), 26, up = false)
        "bubbles" -> fxBubbles(t, 16)
        "lanterns" -> fxLanterns(t)
        "rays" -> fxRays(t)
        "stars" -> fxStars(t)
        "neon" -> fxNeon(t)
        "frost" -> fxGlints(t, Color(0xFFD8F2FF), 26)
        "petals" -> fxFalling(t, Color(0xFFFFB7C9), Color(0xFFFF8FB0), 22)
        "fireflies" -> fxFireflies(t, 16)
        "leaves" -> fxFalling(t, Color(0xFFE2761B), Color(0xFFB5381F), 22)
        "bats" -> fxBats(t)
        "xmas" -> { fxGlints(t, Color(0xFFFFE9A8), 22); fxBokeh(t) }
        "hearts" -> fxHearts(t)
    }
}

private fun DrawScope.fxDust(t: Float) {
    // light falling through the hole in the wall
    val shaft = Path().apply { moveTo(232f, 204f); lineTo(280f, 196f); lineTo(470f, 700f); lineTo(300f, 720f); close() }
    drawPath(shaft, Color(0xFFFFE6B0), 0.07f + 0.02f * wave(t, 10f))
    val shaft2 = Path().apply { moveTo(214f, 228f); lineTo(236f, 224f); lineTo(330f, 700f); lineTo(250f, 712f); close() }
    drawPath(shaft2, Color(0xFFFFF2D0), 0.06f)
    for (i in 0 until 36) {
        val p = loop(t, if (i % 2 == 0) 30f else 60f, noise(i, 1))
        val x = 230f + noise(i, 2) * 230f + p * 90f * (if (i % 3 == 0) -1f else 1f) + wave(t, 12f, noise(i, 3)) * 10f
        val y = 210f + noise(i, 4) * 480f + wave(t, 10f, noise(i, 5)) * 14f
        val a = (0.25f + 0.5f * noise(i, 6)) * (0.5f + 0.5f * wave(t, 6f, noise(i, 7)))
        drawCircle(Color(0xFFFFEFC8), 1.4f + noise(i, 8) * 1.8f, Offset(x, y), a)
    }
    // a bare bulb swinging slightly on its cord, now and then flickering
    val sw = wave(t, 6f) * 5f
    val flick = if (wave(t, 15f) > 0.96f) 0.35f else 1f
    drawLine(Color(0xFF1E1812), Offset(560f + sw * 0.2f, -20f), Offset(560f + sw, 128f), 3f, StrokeCap.Round, null, 1f)
    glow(560f + sw, 150f, 150f, Color(0xFFFFD27A), 0.30f * flick)
    drawCircle(Color(0xFFFFF0B8), 12f, Offset(560f + sw, 142f), flick)
}

private fun DrawScope.fxMotes(t: Float, a: Color, b: Color, n: Int, up: Boolean) {
    for (i in 0 until n) {
        val p = loop(t, if (i % 3 == 0) 20f else 30f, noise(i, 11))
        val x = noise(i, 12) * RW + wave(t, 10f, noise(i, 13)) * 24f
        val y = if (up) RH * (1.05f - p * 1.1f) else RH * (p * 1.1f - 0.05f) * 0.8f
        val fade = sin(p * PI.toFloat())
        drawCircle(if (i % 2 == 0) a else b, 2f + noise(i, 14) * 2.4f, Offset(x, y), 0.65f * fade)
    }
}

private fun DrawScope.fxBubbles(t: Float, n: Int) {
    for (i in 0 until n) {
        val p = loop(t, if (i % 2 == 0) 20f else 30f, noise(i, 21))
        val r = 8f + noise(i, 22) * 22f
        val x = noise(i, 23) * RW + wave(t, 6f, noise(i, 24)) * 16f
        val y = RH * (1.02f - p * 1.08f)
        val a = 0.55f * sin(p * PI.toFloat())
        drawCircle(Color(0xFFBFEFFF), r, Offset(x, y), a * 0.35f)
        drawCircle(Color.White, r, Offset(x, y), a, Stroke(2f))
        drawCircle(Color.White, r * 0.22f, Offset(x - r * 0.4f, y - r * 0.4f), a)
    }
}

private fun DrawScope.fxLanterns(t: Float) {
    for (i in 0 until 3) {
        val x = when (i) { 0 -> 70f; 1 -> 602f; else -> 336f }
        val top = if (i == 2) 60f else -20f
        val len = if (i == 2) 40f else 250f
        val sw = wave(t, 6f, i * 0.31f) * 6f
        val lx = x + sw; val ly = top + len
        drawLine(Color(0xFF2B2018), Offset(x, top), Offset(lx, ly), 2.5f, StrokeCap.Round, null, 1f)
        if (i == 2) continue
        glow(lx, ly + 36f, 120f, Color(0xFFFFC46A), 0.28f + 0.05f * wave(t, 4f, i * 0.2f))
        drawOval(Color(0xFFE8503A), Offset(lx - 26f, ly), Size(52f, 74f))
        drawOval(Color(0xFFFFB05A), Offset(lx - 20f, ly + 8f), Size(40f, 58f), 0.8f)
        for (k in 1..3) drawLine(Color(0xFF7A2418), Offset(lx - 26f + k * 13f, ly + 2f), Offset(lx - 26f + k * 13f, ly + 72f), 1.4f, StrokeCap.Round, null, 0.35f)
        drawLine(Color(0xFF3B2418), Offset(lx - 14f, ly), Offset(lx + 14f, ly), 6f, StrokeCap.Round, null, 1f)
        drawLine(Color(0xFF3B2418), Offset(lx - 14f, ly + 74f), Offset(lx + 14f, ly + 74f), 6f, StrokeCap.Round, null, 1f)
        drawLine(Color(0xFFE8503A), Offset(lx, ly + 76f), Offset(lx, ly + 100f + sw), 2f, StrokeCap.Round, null, 1f)
    }
    fxMotes(t, Color(0xFFFFD98A), Color(0xFFFFB05A), 14, up = true)
}

private fun DrawScope.fxRays(t: Float) {
    for (i in 0 until 4) {
        val sweep = wave(t, 30f, i * 0.12f) * 46f
        val x0 = 40f + i * 120f + sweep
        val ray = Path().apply { moveTo(x0, -20f); lineTo(x0 + 70f, -20f); lineTo(x0 + 330f + sweep, 1000f); lineTo(x0 + 120f + sweep, 1000f); close() }
        drawPath(ray, Color(0xFFFFC27A), 0.07f + 0.04f * wave(t, 12f, i * 0.25f))
    }
    fxMotes(t, Color(0xFFFFD9A0), Color(0xFFFFB878), 22, up = true)
}

private fun DrawScope.fxStars(t: Float) {
    // a shooting star every 20 s
    val p = (t % 20f) / 20f
    if (p < 0.07f) {
        val q = p / 0.07f
        val sx = 560f - q * 380f; val sy = 40f + q * 180f
        drawLine(Color.White, Offset(sx, sy), Offset(sx + 70f, sy - 32f), 3f, StrokeCap.Round, null, 0.9f * (1f - q))
        glow(sx, sy, 26f, Color(0xFFBFD4FF), 0.9f * (1f - q))
    }
    fxFireflies(t, 12)
    // moon light on the floor
}

// ------------------------------------------------------------------ the neon room: disco + arcade

/** A lit part of the painted room: the picture of just its glowing pixels, and where it sits (image pixels). */
private class NeonPiece(val res: String, val x: Float, val y: Float)

private val NEON_PIECES = mapOf(
    "sign" to NeonPiece("glow_neon_sign", 470f, 625f),
    "catyel" to NeonPiece("glow_neon_catyel", 730f, 715f),
    "catcyan" to NeonPiece("glow_neon_catcyan", 640f, 775f),
    "side" to NeonPiece("glow_neon_side", 905f, 565f),
    "strip" to NeonPiece("glow_neon_strip", 0f, 535f),
    "screen0" to NeonPiece("glow_neon_screen0", 895f, 765f),
    "screen1" to NeonPiece("glow_neon_screen1", 960f, 700f),
    "screen2" to NeonPiece("glow_neon_screen2", 960f, 785f),
    "screen3" to NeonPiece("glow_neon_screen3", 888f, 703f),
)

private val NEON_PINK = Color(0xFFFF4FD8)
private val NEON_CYAN = Color(0xFF3DE1FF)
private val NEON_YELLOW = Color(0xFFFFE34D)
private val NEON_VIOLET = Color(0xFFA06BFF)
private val NEON_GREEN = Color(0xFF55FF9A)
private val NEON_DARK = Color(0xFF1B1745)
private val DISCO = listOf(NEON_PINK, NEON_CYAN, NEON_YELLOW, NEON_VIOLET, NEON_GREEN)

private fun discoColor(i: Int): Color = DISCO[((i % DISCO.size) + DISCO.size) % DISCO.size]

/** Slides smoothly through [DISCO] once every [period] seconds (period must divide 60). */
private fun discoBlend(t: Float, period: Float, offset: Float = 0f): Color {
    val w = loop(t, period, offset) * DISCO.size
    val i = w.toInt()
    val f = w - i
    return lerp(discoColor(i), discoColor(i + 1), f * f * (3f - 2f * f))
}

/** 0..1..0 triangle wave, one lap per unit of [u]. */
private fun tri(u: Float): Float {
    val v = u - kotlin.math.floor(u)
    return kotlin.math.abs(v * 2f - 1f)
}

/** How dark a sign is right now (0 lit, 1 dark): some signs flicker like worn neon, the cats take turns. */
private fun neonDim(name: String, t: Float): Float = when (name) {
    "sign" -> {
        val p = loop(t, 10f)
        if (p in 0.50f..0.52f || p in 0.54f..0.56f || p in 0.60f..0.64f) 0.85f else 0f
    }
    "side" -> {
        val p = loop(t, 12f)
        if (p in 0.25f..0.27f || p in 0.29f..0.33f) 0.85f else 0f
    }
    "catyel" -> { val s = 0.5f + 0.5f * wave(t, 4f); (1f - s) * (1f - s) * 0.8f }
    "catcyan" -> { val s = 0.5f + 0.5f * wave(t, 4f); s * s * 0.8f }
    else -> 0f
}

private fun DrawScope.drawNeonPieces(bits: Map<String, ImageBitmap>, t: Float, ox: Float, oy: Float, sx: Float, sy: Float) {
    /** Draws a piece on top of the painting. [clip] = left, top, right, bottom inside the piece (image pixels). */
    fun sprite(name: String, tint: Color?, alpha: Float, clip: FloatArray? = null) {
        val img = bits[name] ?: return
        val piece = NEON_PIECES.getValue(name)
        if (alpha <= 0.01f) return
        val x = ox + piece.x * sx
        val y = oy + piece.y * sy
        val w = img.width * sx
        val h = img.height * sy
        val paint = {
            drawImage(
                image = img,
                dstOffset = IntOffset(x.roundToInt(), y.roundToInt()),
                dstSize = IntSize(w.roundToInt() + 1, h.roundToInt() + 1),
                alpha = alpha.coerceIn(0f, 1f),
                colorFilter = tint?.let { ColorFilter.tint(it, BlendMode.SrcIn) },
                filterQuality = FilterQuality.Medium,
            )
        }
        if (clip == null) paint() else clipRect(x + clip[0] * sx, y + clip[1] * sy, x + clip[2] * sx, y + clip[3] * sy) { paint() }
    }

    // the long tube along the ceiling: slow colour drift, and a bright pulse running along it
    sprite("strip", lerp(NEON_PINK, NEON_CYAN, 0.5f + 0.5f * wave(t, 10f)), 0.40f)
    run {
        val c = -80f + loop(t, 4f) * 1160f
        sprite("strip", Color(0xFFFFF0FF), 0.85f, floatArrayOf(c - 60f, 0f, c + 60f, 70f))
    }

    // MEOW ARCADE: worn-out neon flicker, and a light that runs through the tubes
    val signDim = neonDim("sign", t)
    sprite("sign", NEON_DARK, signDim)
    if (signDim == 0f) {
        sprite("sign", NEON_CYAN, 0.25f + 0.2f * (0.5f + 0.5f * wave(t, 4f)))
        val c = -40f + loop(t, 6f) * 340f
        sprite("sign", Color(0xFFEFFFFF), 0.9f, floatArrayOf(c - 26f, 0f, c + 26f, 150f))
    }

    // the two cats take turns to light up
    sprite("catyel", NEON_DARK, neonDim("catyel", t))
    sprite("catcyan", NEON_DARK, neonDim("catcyan", t))

    // the big NEON sign on the right changes colour and sputters now and then
    val sideDim = neonDim("side", t)
    sprite("side", NEON_DARK, sideDim)
    if (sideDim == 0f) sprite("side", discoBlend(t, 12f), 0.65f)

    // arcade cabinets: attract mode, colours step every second, a scan bar and a tiny game of pong
    val step = t.toInt()
    val screenColors = listOf(NEON_CYAN, NEON_PINK, NEON_YELLOW, NEON_GREEN)
    sprite("screen0", screenColors[step % 4], 0.60f)
    run {
        val barY = loop(t, 2f) * 55f
        sprite("screen0", Color.White, 0.55f, floatArrayOf(0f, barY, 45f, barY + 5f))
    }
    sprite("screen1", discoBlend(t, 6f, 0.3f), 0.45f)
    sprite("screen2", screenColors[(step / 2 + 1) % 4], 0.55f)
    sprite("screen3", if ((t * 2f).toInt() % 2 == 0) NEON_YELLOW else NEON_PINK, 0.55f)
    run {
        // pong on the second cabinet (screen2 is at 960,785, 48 x 65 pixels)
        val px = ox + 960f * sx
        val py = oy + 785f * sy
        val bx = 6f + tri(t / 3f) * 34f
        val by = 6f + tri(t / 5f) * 52f
        val white = Color.White
        drawRect(white, Offset(px + bx * sx, py + by * sy), Size(4f * sx, 4f * sy), 0.95f)
        drawRect(white, Offset(px + 3f * sx, py + (by - 5f).coerceIn(2f, 48f) * sy), Size(3f * sx, 14f * sy), 0.9f)
        drawRect(white, Offset(px + 42f * sx, py + (by - 8f).coerceIn(2f, 48f) * sy), Size(3f * sx, 14f * sy), 0.9f)
    }
}

private fun DrawScope.fxNeon(t: Float) {
    val beat = (0.5f + 0.5f * wave(t, 0.5f)).let { it * it }

    // the whole room slowly changes colour, and breathes with the music
    drawRect(discoBlend(t, 20f), Offset.Zero, Size(RW, RH), 0.045f + 0.035f * beat)

    // light the signs and the arcade throw on the wall and floor (room units = image pixels x 2/3)
    glow(400f, 467f, 190f, NEON_CYAN, 0.22f * (1f - neonDim("sign", t)) * (0.8f + 0.2f * wave(t, 4f)))
    glow(637f, 413f, 130f, discoBlend(t, 12f), 0.22f * (1f - neonDim("side", t)))
    glow(523f, 507f, 70f, NEON_YELLOW, 0.20f * (1f - neonDim("catyel", t)))
    glow(457f, 553f, 70f, NEON_CYAN, 0.20f * (1f - neonDim("catcyan", t)))
    glow(612f, 640f, 120f, discoBlend(t, 4f), 0.14f + 0.05f * beat)

    // coloured light spots drifting over the walls and floor
    for (i in 0 until 26) {
        val onWall = i % 3 != 0
        val p = loop(t, when (i % 3) { 0 -> 60f; 1 -> 30f; else -> 20f }, noise(i, 71))
        val x = if (i % 2 == 0) p * RW else (1f - p) * RW
        val y = if (onWall) 300f + noise(i, 72) * 320f else 650f + noise(i, 72) * 680f
        val rad = 9f + noise(i, 73) * 14f
        val h = rad * (if (onWall) 2f else 1.1f)
        val fade = sin(p * PI.toFloat())
        val col = lerp(discoColor(i), discoColor(i + 2), 0.5f + 0.5f * wave(t, 12f, noise(i, 74)))
        val a = (0.16f + 0.16f * (0.5f + 0.5f * wave(t, 2f, noise(i, 75)))) * fade
        drawOval(col, Offset(x - rad, y - h / 2f), Size(rad * 2f, h), a)
        drawOval(Color.White, Offset(x - rad * 0.45f, y - h * 0.22f), Size(rad * 0.9f, h * 0.44f), a * 0.55f)
    }

    // the disco ball hangs from the ceiling in the middle of the room
    val cx = 336f
    val cy = 372f
    val r = 38f
    // soft dark violet like the outlines of the painted room, not pure black
    val ink = Color(0xFF241A45)

    // beams of light sweeping out of the ball
    for (k in 0 until 5) {
        val sweep = sin((t / 12f + k * 0.2f) * TAU) * 0.85f
        val ang = PI.toFloat() / 2f + sweep + (k - 2) * 0.35f
        val col = lerp(discoColor(k), discoColor(k + 1), 0.5f + 0.5f * wave(t, 10f, k * 0.2f))
        for ((half, a) in listOf(0.075f to 0.09f, 0.032f to 0.08f)) {
            val beam = Path().apply {
                moveTo(cx, cy)
                lineTo(cx + 1400f * cos(ang - half), cy + 1400f * sin(ang - half))
                lineTo(cx + 1400f * cos(ang + half), cy + 1400f * sin(ang + half))
                close()
            }
            drawPath(beam, col, a)
        }
    }

    glow(cx, cy, r * 2.6f, Color(0xFFE79BE0), 0.18f + 0.07f * beat)

    // the cord and the cap it hangs from
    drawLine(ink, Offset(cx, -30f), Offset(cx, cy - r), 2.6f, StrokeCap.Round, null, 0.95f)
    drawRect(ink, Offset(cx - 8f, cy - r - 7f), Size(16f, 9f), 0.95f)

    // the ball: a muted dark core, then rows of little mirrors that turn with the ball
    drawCircle(Color(0xFF30265E), r, Offset(cx, cy), 1f)
    val rot = t / 10f * TAU
    val tones = listOf(Color(0xFF7FA9DD), Color(0xFFCF86C4), Color(0xFFA08CD8), Color(0xFFB9B2E6))
    val dark = Color(0xFF2A2158)
    val bands = 8
    val cols = 12
    val dLon = TAU / cols
    val ballShape = Path().apply { addOval(androidx.compose.ui.geometry.Rect(cx - r, cy - r, cx + r, cy + r)) }
    clipPath(ballShape) {
        for (j in 0 until bands) {
            val lat0 = -PI.toFloat() / 2f + j * PI.toFloat() / bands
            val lat1 = lat0 + PI.toFloat() / bands
            val latC = (lat0 + lat1) / 2f
            val yc = cy - r * sin(latC)
            val hh = r * (sin(lat1) - sin(lat0)) * 0.9f
            for (i in 0 until cols) {
                val th = rot + i * dLon
                val facing = cos(th)
                if (facing < 0.08f) continue
                val xc = cx + r * cos(latC) * sin(th)
                val ww = r * cos(latC) * 2f * facing * sin(dLon / 2f) * 0.9f
                val tone = tones[(noise(i, j, 5) * 4f).toInt().coerceIn(0, 3)]
                val lit = 0.22f + 0.55f * (0.5f + 0.5f * cos(th - 0.9f))
                var c = lerp(dark, tone, lit)
                val flash = (0.5f + 0.5f * wave(t, 2f, noise(i, j, 9))).let { it * it * it * it * it * it }
                c = lerp(c, Color(0xFFE9DEFF), flash * 0.5f)
                drawRect(c, Offset(xc - ww / 2f, yc - hh / 2f), Size(ww, hh), 1f)
                // faint seams between the mirrors instead of hard black lines
                drawRect(dark, Offset(xc - ww / 2f, yc - hh / 2f), Size(ww, hh), 0.35f, Stroke(0.9f))
            }
        }
        // a soft shadow on the lower right, so the ball looks round and painted rather than flat
        drawCircle(
            brush = androidx.compose.ui.graphics.Brush.radialGradient(
                listOf(Color.Transparent, Color(0xFF1B1238).copy(alpha = 0.55f)),
                center = Offset(cx - r * 0.35f, cy - r * 0.4f),
                radius = r * 1.6f,
            ),
            radius = r, center = Offset(cx, cy),
        )
    }
    drawCircle(ink, r, Offset(cx, cy), 0.95f, Stroke(3f))
    glow(cx - r * 0.45f, cy - r * 0.5f, 9f, Color(0xFFFFD6F6), 0.55f)

    // twinkles around the ball
    val spark = listOf(
        Triple(-1.55f, -0.85f, NEON_CYAN), Triple(1.6f, -0.6f, NEON_PINK), Triple(-1.9f, 0.55f, Color(0xFFFFE6FA)),
        Triple(1.45f, 0.95f, NEON_YELLOW), Triple(0.15f, 1.7f, Color(0xFFFFE6FA)),
    )
    spark.forEachIndexed { n, (dx, dy, c) ->
        val a = (0.5f + 0.5f * wave(t, if (n % 2 == 0) 2f else 3f, n * 0.2f)).let { it * it } * 0.8f
        val x = cx + dx * r
        val y = cy + dy * r
        val len = 3f + 6f * a
        drawLine(c, Offset(x - len, y), Offset(x + len, y), 1.8f, StrokeCap.Round, null, a)
        drawLine(c, Offset(x, y - len), Offset(x, y + len), 1.8f, StrokeCap.Round, null, a)
        glow(x, y, 7f, c, a * 0.7f)
    }
}

private fun DrawScope.fxGlints(t: Float, c: Color, n: Int) {
    for (i in 0 until n) {
        val x = noise(i, 41) * RW; val y = 80f + noise(i, 42) * (RH - 160f)
        val a = (0.5f + 0.5f * wave(t, 3f + (i % 3), noise(i, 43))).let { it * it }
        val r = 5f + noise(i, 44) * 9f
        drawLine(c, Offset(x - r, y), Offset(x + r, y), 2f, StrokeCap.Round, null, a)
        drawLine(c, Offset(x, y - r), Offset(x, y + r), 2f, StrokeCap.Round, null, a)
        drawCircle(c, r * 0.35f, Offset(x, y), a)
    }
}

private fun DrawScope.fxFalling(t: Float, a: Color, b: Color, n: Int) {
    for (i in 0 until n) {
        val p = loop(t, if (i % 2 == 0) 20f else 30f, noise(i, 51))
        val x = noise(i, 52) * RW + wave(t, 6f, noise(i, 53)) * 36f + p * 40f
        val y = RH * (p * 1.1f - 0.05f)
        val r = 6f + noise(i, 54) * 6f
        rotate(p * 360f * 2f, Offset(x, y)) {
            drawOval(if (i % 2 == 0) a else b, Offset(x - r * 1.5f, y - r * 0.7f), Size(r * 3f, r * 1.4f), 0.9f)
        }
    }
}

private fun DrawScope.fxFireflies(t: Float, n: Int) {
    for (i in 0 until n) {
        val cx = noise(i, 61) * RW; val cy = 200f + noise(i, 62) * (RH - 300f)
        val x = cx + sin((t / 30f * 2f + noise(i, 63)) * TAU) * 40f
        val y = cy + cos((t / 20f * 3f + noise(i, 64)) * TAU) * 30f
        val a = (0.5f + 0.5f * wave(t, 4f, noise(i, 65)))
        glow(x, y, 26f, Color(0xFFFFF08A), a * 0.9f)
        drawCircle(Color(0xFFFFFBD0), 2.6f, Offset(x, y), a)
    }
}

private fun DrawScope.fxBats(t: Float) {
    for (i in 0 until 3) {
        val p = loop(t, if (i == 0) 15f else 20f, i * 0.33f)
        val x = -60f + p * (RW + 120f)
        val y = 150f + i * 120f + sin((p * 3f + i) * TAU) * 40f
        val flap = sin(t * 14f + i) * 12f
        val wing = Path().apply {
            moveTo(x, y)
            quadraticTo(x - 20f, y - 22f + flap, x - 44f, y - 4f)
            quadraticTo(x - 22f, y + 2f, x, y + 10f)
            quadraticTo(x + 22f, y + 2f, x + 44f, y - 4f)
            quadraticTo(x + 20f, y - 22f + flap, x, y)
            close()
        }
        drawPath(wing, Color(0xFF110C16), 0.95f)
        drawCircle(Color(0xFFFF4D4D), 1.6f, Offset(x - 3f, y + 1f), 0.9f)
        drawCircle(Color(0xFFFF4D4D), 1.6f, Offset(x + 3f, y + 1f), 0.9f)
    }
    // candle light flickering low in the corners and a bit of drifting fog
    for (i in 0 until 2) {
        val x = if (i == 0) 70f else 602f
        glow(x, 700f, 150f, Color(0xFFFF9B3D), 0.16f + 0.08f * wave(t, 1f + i, i * 0.3f))
    }
    for (i in 0 until 5) {
        val p = loop(t, 30f, noise(i, 71))
        drawOval(Color(0xFFC9B8E8), Offset(-200f + p * (RW + 400f), 1180f + i * 36f), Size(300f, 60f), 0.07f)
    }
}

private fun DrawScope.fxBokeh(t: Float) {
    for (i in 0 until 8) {
        val x = noise(i, 81) * RW; val y = 100f + noise(i, 82) * 500f
        val a = 0.25f + 0.25f * wave(t, 6f, noise(i, 83))
        glow(x, y, 40f + noise(i, 84) * 30f, if (i % 2 == 0) Color(0xFFFFD166) else Color(0xFFFF6B6B), a)
    }
}

private fun DrawScope.fxHearts(t: Float) {
    for (i in 0 until 14) {
        val p = loop(t, if (i % 2 == 0) 20f else 30f, noise(i, 91))
        val x = noise(i, 92) * RW + wave(t, 6f, noise(i, 93)) * 20f
        val y = RH * (1.05f - p * 1.1f)
        val r = 8f + noise(i, 94) * 8f
        val hp = Path().apply {
            moveTo(x, y + r * 0.9f)
            cubicTo(x - r * 1.5f, y - r * 0.1f, x - r * 0.6f, y - r * 1.2f, x, y - r * 0.4f)
            cubicTo(x + r * 0.6f, y - r * 1.2f, x + r * 1.5f, y - r * 0.1f, x, y + r * 0.9f)
            close()
        }
        drawPath(hp, Color(0xFFFF6B8B), 0.75f * sin(p * PI.toFloat()))
    }
}

// ------------------------------------------------------------------ beds

/** A painted cat bed (res/drawable-nodpi/bed_<id>.png). Locked beds are muted. */
@Composable
internal fun BedSprite(look: BedLook, locked: Boolean, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val id = remember(look.id) { context.resources.getIdentifier("bed_${look.id}", "drawable", context.packageName) }
    val img = ImageBitmap.imageResource(context.resources, if (id != 0) id else com.example.R.drawable.bed_lilac)
    val muted = remember { ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.35f) }) }
    Canvas(modifier = modifier) {
        drawImage(
            img,
            dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
            colorFilter = if (locked) muted else null,
            filterQuality = FilterQuality.Medium,
        )
    }
}

/**
 * The painted cat flap swings up on its hinge as a cat comes near. The void waits behind it, so
 * the hole shows while the flap is lifted and is hidden again when it drops.
 */
private fun DrawScope.drawFlap(
    sprite: ImageBitmap?,
    box: FloatArray?,
    open: Float,
    hot: Boolean,
    t: Float,
    ox: Float,
    oy: Float,
    sx: Float,
    sy: Float,
) {
    if (open <= 0.01f || sprite == null || box == null) return
    val x0 = ox + (box[0] + 1.5f) * sx
    val y0 = oy + (box[1] + 1.5f) * sy
    val x1 = ox + (box[2] - 1.5f) * sx
    val y1 = oy + (box[3] - 1.5f) * sy
    val w = x1 - x0
    val h = y1 - y0
    val cx = (x0 + x1) / 2f
    val cy = (y0 + y1) / 2f
    // the void behind the flap
    val va = (open * 3f).coerceAtMost(1f)
    drawRoundRect(
        brush = Brush.radialGradient(
            listOf(Color(0xFF05010D), Color(0xFF220C3F), Color(0xFF4B1D7A)),
            center = Offset(cx, cy),
            radius = maxOf(w, h) * 0.8f,
        ),
        topLeft = Offset(x0, y0),
        size = Size(w, h),
        cornerRadius = CornerRadius(w * 0.08f),
        alpha = va,
    )
    val spin = (t / 10f) * 360f
    for (i in 0 until 4) {
        val r = w * 0.40f - i * w * 0.08f
        drawArc(
            color = Color(0xFFB36BFF).copy(alpha = (0.35f + 0.15f * i) * va),
            startAngle = spin * (1f + i * 0.4f) + i * 70f,
            sweepAngle = 250f,
            useCenter = false,
            topLeft = Offset(cx - r, cy - r * 0.9f),
            size = Size(r * 2f, r * 1.8f),
            style = Stroke(w * 0.045f, cap = StrokeCap.Round),
        )
    }
    drawCircle(Color.Black, w * 0.07f, Offset(cx, cy), va)
    for (i in 0 until 7) {
        val a = (t / 6f + i / 7f) * TAU
        val rr = w * (0.12f + 0.26f * ((i * 37) % 10) / 10f)
        drawCircle(Color(0xFFE8D4FF), 1.4f, Offset(cx + cos(a) * rr, cy + sin(a) * rr * 0.9f), va * (0.4f + 0.4f * wave(t, 3f, i * 0.2f)))
    }
    // the flap itself: squashed towards its top edge (the hinge) as it lifts
    val f = 1f - 0.82f * open
    val hingeY = oy + box[1] * sy
    val sprTop = oy + FLAP_Y0 * sy
    val dstTop = hingeY - (hingeY - sprTop) * f
    val dstH = FLAP_H * sy * f
    val dstW = FLAP_W * sx * (1f - 0.10f * open)
    val dstX = ox + FLAP_X0 * sx + (FLAP_W * sx - dstW) / 2f
    drawImage(
        image = sprite,
        dstOffset = IntOffset(dstX.roundToInt(), dstTop.roundToInt()),
        dstSize = IntSize(dstW.roundToInt().coerceAtLeast(1), dstH.roundToInt().coerceAtLeast(1)),
        alpha = 1f - 0.12f * open,
        filterQuality = FilterQuality.Medium,
    )
    if (hot) {
        val pulse = 0.5f + 0.5f * wave(t, 1f)
        drawRoundRect(
            Color(0xFFD9A6FF), Offset(x0 - 6f, y0 - 6f), Size(w + 12f, h + 12f),
            CornerRadius(w * 0.14f), alpha = 0.5f + 0.5f * pulse, style = Stroke(3f),
        )
    }
}
