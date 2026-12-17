package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.game.CatCatalog
import com.example.game.MutationRarity
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.InkBlack
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.VoidMagenta
import com.example.ui.theme.VoidPurple
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
private fun rememberLoop(
    animate: Boolean,
    from: Float,
    to: Float,
    millis: Int,
    label: String,
): State<Float> {
    val staticValue = remember { mutableFloatStateOf((from + to) * 0.5f) }
    if (!animate) return staticValue
    val transition = rememberInfiniteTransition(label = label)
    return transition.animateFloat(
        initialValue = from,
        targetValue = to,
        animationSpec = infiniteRepeatable(
            animation = tween(millis, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = label,
    )
}

/**
 * Live state of one cat in the room. The room's animation loop writes it every frame and the cat's
 * canvas reads it while drawing, so animating 25 cats never recomposes anything.
 */
@Stable
class CatPose {
    /** 1 = looking right, -1 = looking left. */
    var facing by mutableFloatStateOf(1f)
    /** Gait cycle 0..1 while walking. */
    var phase by mutableFloatStateOf(0f)
    /** Seconds, drives breathing, blinking and tail motion. */
    var time by mutableFloatStateOf(0f)
    var moving by mutableStateOf(false)
    var rest by mutableStateOf(false)
    var sleeping by mutableStateOf(false)
    var held by mutableStateOf(false)
    /** Batting at a toy or decoration: bouncy play-bow with a fast tail. */
    var playing by mutableStateOf(false)
}

/**
 * A complete hand-drawn side-on cat: everything (hat, outfit, tail, fur) comes from the species so
 * a cat always matches its set. Pass a [pose] to drive it from the room, or leave it null for a
 * self-animating idle cat (dialogs, tiles). Undiscovered cats can be shown as a flat [silhouette].
 */
@Composable
fun CatSprite(
    speciesId: String,
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    phaseOffsetMs: Int = 0,
    animate: Boolean = true,
    silhouette: Boolean = false,
    showHalo: Boolean = true,
    showShadow: Boolean = false,
    pose: CatPose? = null,
    /** Species of the head and tail for hybrid cats (null = same as [speciesId]). */
    headId: String? = null,
    tailId: String? = null,
) {
    val def = remember(speciesId) { CatCatalog.getCat(speciesId) }
    val look = remember(def, headId, tailId) {
        if ((headId == null || headId == speciesId) && (tailId == null || tailId == speciesId)) lookOf(def)
        else lookOfParts(headId ?: speciesId, speciesId, tailId ?: speciesId)
    }
    val rarity = def.rarity
    val tongue = remember(speciesId) { (speciesId.hashCode() and 0x7fffffff) % 3 == 0 }

    // idle clock for cats that are not driven by a pose
    val idleTime: State<Float> = if (pose == null && animate) {
        rememberInfiniteTransition(label = "idle").animateFloat(
            initialValue = 0f,
            targetValue = 600f,
            animationSpec = infiniteRepeatable(tween(600_000, easing = LinearEasing)),
            label = "idleTime",
        )
    } else {
        remember { mutableFloatStateOf(0.6f) }
    }

    Canvas(modifier = modifier.size(width = size, height = size * 0.7f)) {
        if (this.size.minDimension <= 0f) return@Canvas
        val m = fullCatMetrics(this.size.width, this.size.height)
        val ox = m[0]; val oy = m[1]; val s = m[2]

        val time = (pose?.time ?: idleTime.value) + phaseOffsetMs / 1000f
        val held = pose?.held == true
        val sleeping = pose?.sleeping == true
        // a blink every ~3.8 s, lasting 0.15 s, staggered per cat
        val bt = (time + (speciesId.hashCode() and 0xff) / 90f) % 3.8f
        val blink = if (bt > 3.65f) 1f else 0f
        val anim = CatAnim(
            time = time,
            phase = pose?.phase ?: 0f,
            moving = pose?.moving == true,
            rest = pose?.rest == true,
            sleeping = sleeping,
            held = held,
            blink = blink,
            tongue = tongue,
            playing = pose?.playing == true,
        )
        val facing = pose?.facing ?: 1f

        scale(scaleX = facing, scaleY = 1f, pivot = Offset(this.size.width * 0.5f, 0f)) {
            if (showShadow) {
                // soft contact shadow: a radial gradient squashed flat, tighter and darker right under the paws
                val lift = if (held) 0.55f else 1f
                val shrink = if (anim.moving) 1f - 0.05f * abs(sin(2f * PI.toFloat() * anim.phase)) else 1f
                val sc = Offset(ox + 2f * s, oy + 45.5f * s + (if (held) 12f * s else 0f))
                val a = (if (silhouette) 0.14f else 0.4f) * lift
                val r = 66f * s * lift * shrink
                scale(scaleX = 1f, scaleY = 0.15f, pivot = sc) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(InkBlack.copy(alpha = a), InkBlack.copy(alpha = a * 0.5f), InkBlack.copy(alpha = 0f)),
                            center = sc,
                            radius = r,
                        ),
                        radius = r,
                        center = sc,
                    )
                }
                if (!silhouette) {
                    scale(scaleX = 1f, scaleY = 0.12f, pivot = sc) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(InkBlack.copy(alpha = 0.34f * lift), InkBlack.copy(alpha = 0f)),
                                center = sc,
                                radius = r * 0.55f,
                            ),
                            radius = r * 0.55f,
                            center = sc,
                        )
                    }
                }
            }

            if (showHalo && !silhouette && rarity.rank >= MutationRarity.RARE.rank) {
                val c = Offset(ox + 4f * s, oy - 6f * s)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(rarity.color.copy(alpha = 0.34f), Color.Transparent),
                        center = c,
                        radius = 78f * s,
                    ),
                    center = c,
                    radius = 78f * s,
                )
            }

            drawCatArt(look = look, ox = ox, oy = oy, s = s, anim = anim, sil = if (silhouette) SilhouetteColor else null)
        }
    }
}

/**
 * Head portrait used on the set tiles in the Cat Grimoire (like the Clusterduck set grid).
 */
@Composable
fun CatHeadPortrait(
    speciesId: String,
    discovered: Boolean,
    setCompleted: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 68.dp,
) {
    val def = remember(speciesId) { CatCatalog.getCat(speciesId) }
    val look = remember(def) { lookOf(def) }

    Canvas(modifier = modifier.size(size)) {
        val box = this.size.minDimension
        if (box <= 0f) return@Canvas
        val cx = this.size.width * 0.5f
        val cy = this.size.height * 0.52f

        if (setCompleted) {
            val points = 10
            val star = Path()
            for (i in 0 until points * 2) {
                val angle = i * (PI / points) - PI / 2
                val rad = if (i % 2 == 0) box * 0.50f else box * 0.38f
                val x = cx + cos(angle).toFloat() * rad
                val y = cy + sin(angle).toFloat() * rad
                if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
            }
            star.close()
            drawPath(star, GoldGlow.copy(alpha = 0.55f))
            drawPath(star, GoldGlow, style = Stroke(2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }

        // head box in cat units: x -50..50, y -104..-4  (100 x 100)
        val s = box / 108f
        val pen = Pen(this, cx, cy + 54f * s, s, if (discovered) null else SilhouetteColor)
        pen.drawHead(look, blink = 0f)
    }
}

/**
 * Hand-drawn mystery egg with wobble, crack progression and a ready sparkle.
 * Eggs never open on their own: when [ready] they wobble and wait to be tapped.
 */
@Composable
fun EggSprite(
    rarity: MutationRarity,
    progress: Float,
    ready: Boolean,
    soupBoosted: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
) {
    val wobble by rememberLoop(true, if (ready) -8f else -2.5f, if (ready) 8f else 2.5f, if (ready) 280 else 750, "wobble")
    val sparkle by rememberLoop(ready, 0f, 1f, 700, "sparkle")

    Canvas(modifier = modifier.size(size)) {
        if (this.size.minDimension <= 0f) return@Canvas
        val cx = this.size.width * 0.5f
        val cy = this.size.height * 0.54f
        val w = this.size.width * 0.62f
        val h = this.size.height * 0.76f
        val ink = (this.size.minDimension * 0.045f).coerceAtLeast(2.2f)

        val shell = when (rarity) {
            MutationRarity.COMMON -> Color(0xFFF7EEDB)
            MutationRarity.UNCOMMON -> Color(0xFFD9F6E0)
            MutationRarity.RARE -> Color(0xFFD3EBFF)
            MutationRarity.EPIC -> Color(0xFFEDD8FF)
            MutationRarity.LEGENDARY -> Color(0xFFFFEBAA)
            MutationRarity.CURSED -> Color(0xFFFFC9D6)
        }

        if (ready || soupBoosted) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(rarity.color.copy(alpha = 0.35f + 0.25f * sparkle), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = this.size.minDimension * 0.52f,
                ),
                center = Offset(cx, cy),
                radius = this.size.minDimension * 0.52f,
            )
        }

        // soft ground shadow
        drawOval(
            color = InkBlack.copy(alpha = 0.2f),
            topLeft = Offset(cx - w * 0.5f, cy + h * 0.46f),
            size = Size(w, h * 0.1f),
        )

        rotate(degrees = wobble, pivot = Offset(cx, cy + h * 0.45f)) {
            val egg = Path().apply {
                moveTo(cx, cy - h * 0.5f)
                cubicTo(cx + w * 0.45f, cy - h * 0.45f, cx + w * 0.55f, cy + h * 0.1f, cx + w * 0.45f, cy + h * 0.35f)
                quadraticTo(cx, cy + h * 0.58f, cx - w * 0.45f, cy + h * 0.35f)
                cubicTo(cx - w * 0.55f, cy + h * 0.1f, cx - w * 0.45f, cy - h * 0.45f, cx, cy - h * 0.5f)
                close()
            }
            drawPath(egg, shell)
            // shading on the lower right + a glossy highlight on the upper left
            drawPath(
                egg,
                Brush.linearGradient(
                    colors = listOf(Color.Transparent, InkBlack.copy(alpha = 0.16f)),
                    start = Offset(cx - w * 0.2f, cy - h * 0.2f),
                    end = Offset(cx + w * 0.55f, cy + h * 0.5f),
                ),
            )
            drawOval(
                Color.White.copy(alpha = 0.55f),
                Offset(cx - w * 0.30f, cy - h * 0.34f),
                Size(w * 0.14f, h * 0.2f),
            )

            // rarity-colored spots and a paw print
            val spot = rarity.color.copy(alpha = 0.78f)
            drawCircle(spot, w * 0.10f, Offset(cx - w * 0.2f, cy + h * 0.02f))
            drawCircle(spot, w * 0.075f, Offset(cx + w * 0.2f, cy + h * 0.16f))
            drawCircle(spot, w * 0.06f, Offset(cx + w * 0.13f, cy - h * 0.2f))
            val pawY = cy + h * 0.22f
            drawOval(spot.copy(alpha = 0.55f), Offset(cx - w * 0.1f, pawY), Size(w * 0.2f, h * 0.1f))
            val toes = listOf(-0.14f to 0.0f, -0.05f to -0.035f, 0.05f to -0.035f, 0.14f to 0.0f)
            for ((tx, ty) in toes) {
                drawCircle(spot.copy(alpha = 0.55f), w * 0.035f, Offset(cx + tx * w, pawY - h * 0.02f + ty * h))
            }

            val crackStroke = Stroke(width = ink * 0.75f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            if (progress > 0.35f || ready) {
                val crack = Path().apply {
                    moveTo(cx - w * 0.12f, cy - h * 0.2f)
                    lineTo(cx, cy - h * 0.07f)
                    lineTo(cx - w * 0.08f, cy + h * 0.04f)
                }
                drawPath(crack, InkBlack, style = crackStroke)
            }
            if (progress > 0.75f || ready) {
                val crack = Path().apply {
                    moveTo(cx, cy - h * 0.07f)
                    lineTo(cx + w * 0.16f, cy + h * 0.02f)
                    lineTo(cx + w * 0.08f, cy + h * 0.14f)
                }
                drawPath(crack, InkBlack, style = crackStroke)
            }

            drawPath(egg, InkBlack, style = Stroke(width = ink, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }

        if (ready) {
            // twinkling sparkles around a ready egg
            val r = this.size.minDimension * (0.05f + 0.025f * sparkle)
            for ((dx, dy) in listOf(-0.36f to -0.3f, 0.38f to -0.1f, 0.3f to 0.38f)) {
                val c = Offset(cx + dx * this.size.width, cy + dy * this.size.height)
                val p = Path().apply {
                    moveTo(c.x, c.y - r * 2f); lineTo(c.x + r * 0.5f, c.y - r * 0.5f)
                    lineTo(c.x + r * 2f, c.y); lineTo(c.x + r * 0.5f, c.y + r * 0.5f)
                    lineTo(c.x, c.y + r * 2f); lineTo(c.x - r * 0.5f, c.y + r * 0.5f)
                    lineTo(c.x - r * 2f, c.y); lineTo(c.x - r * 0.5f, c.y - r * 0.5f)
                    close()
                }
                drawPath(p, GoldGlow)
            }
        }
    }
}

@Composable
fun VoidHoleSprite(
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
) {
    val transition = rememberInfiniteTransition(label = "void")
    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing)),
        label = "spin",
    )

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (this.size.minDimension <= 0f) return@Canvas
            val cx = this.size.width * 0.5f
            val cy = this.size.height * 0.55f
            val rx = this.size.width * 0.44f
            val ry = this.size.height * 0.32f

            drawOval(VoidPurple, Offset(cx - rx, cy - ry), Size(rx * 2f, ry * 2f))
            rotate(degrees = spin * 0.2f, pivot = Offset(cx, cy)) {
                drawOval(VoidMagenta.copy(alpha = 0.6f), Offset(cx - rx * 0.75f, cy - ry * 0.7f), Size(rx * 1.5f, ry * 1.4f), style = Stroke(3f))
            }
            drawOval(InkBlack, Offset(cx - rx * 0.6f, cy - ry * 0.55f), Size(rx * 1.2f, ry * 1.1f))
            drawOval(InkBlack, Offset(cx - rx, cy - ry), Size(rx * 2f, ry * 2f), style = Stroke(4f))

            drawCircle(ParchmentCream, radius = 2.6f, center = Offset(cx - rx * 0.22f, cy - ry * 0.05f))
            drawCircle(ParchmentCream, radius = 2.6f, center = Offset(cx + rx * 0.22f, cy - ry * 0.05f))
        }
    }
}
