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
import androidx.compose.runtime.getValue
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
import com.example.game.MutationRarity
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.InkBlack
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.VoidMagenta
import com.example.ui.theme.VoidPurple
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Animated procedural hand-drawn mutated cat composed of Wing/Tail + Body + Head.
 */
@Composable
fun CatSprite(
    headId: String,
    bodyId: String,
    wingId: String,
    rarity: MutationRarity,
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    phaseOffsetMs: Int = 0,
    animate: Boolean = true,
) {
    val transition = rememberInfiniteTransition(label = "cat_$phaseOffsetMs")
    val breathe by if (animate) {
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1500 + (phaseOffsetMs % 400), easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "breathe",
        )
    } else {
        androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(0.5f) }
    }

    val flutter by if (animate) {
        transition.animateFloat(
            initialValue = -7f,
            targetValue = 7f,
            animationSpec = infiniteRepeatable(
                animation = tween(1100 + (phaseOffsetMs % 300), easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "flutter",
        )
    } else {
        androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    }

    val blink by if (animate) {
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                animation = keyframes {
                    durationMillis = 3600 + (phaseOffsetMs % 900)
                    0f at 0
                    0f at 3200
                    1f at 3320
                    0f at 3460
                },
                repeatMode = RepeatMode.Restart,
            ),
            label = "blink",
        )
    } else {
        androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    }

    Canvas(modifier = modifier.size(size)) {
        if (this.size.minDimension <= 0f) return@Canvas
        val baseScale = this.size.minDimension / 145f
        val cx = this.size.width * 0.5f
        val cy = this.size.height * 0.62f
        val inkWidth = (3.2f * baseScale).coerceAtLeast(2.2f)

        // Subtle shadow on nest straw
        drawOval(
            color = InkBlack.copy(alpha = 0.24f),
            topLeft = Offset(cx - 34f * baseScale, cy + 20f * baseScale),
            size = Size(68f * baseScale, 16f * baseScale),
        )

        // Rare/Legendary shimmer halo
        if (rarity.rank >= MutationRarity.RARE.rank) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(rarity.color.copy(alpha = 0.35f), Color.Transparent),
                    center = Offset(cx, cy - 8f * baseScale),
                    radius = 64f * baseScale,
                ),
                center = Offset(cx, cy - 8f * baseScale),
                radius = 64f * baseScale,
            )
        }

        val scaleY = 1f + (breathe - 0.5f) * 0.06f
        val scaleX = 1f - (breathe - 0.5f) * 0.04f

        scale(scaleX = scaleX, scaleY = scaleY, pivot = Offset(cx, cy + 20f * baseScale)) {
            drawWingPart(wingId, cx, cy - 2f * baseScale, baseScale, flutter, inkWidth)
            drawBodyPart(bodyId, cx, cy, baseScale, inkWidth)
            drawHeadPart(headId, cx, cy - 30f * baseScale, baseScale, blink, inkWidth)
        }
    }
}

/**
 * Signature cat head portrait used in the Cat Grimoire Sets grid — mirrors the Clusterduck screenshot!
 */
@Composable
fun CatHeadPortrait(
    headId: String,
    discovered: Boolean,
    setCompleted: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 68.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        if (this.size.minDimension <= 0f) return@Canvas
        val cx = this.size.width * 0.5f
        val cy = this.size.height * 0.56f
        val baseScale = this.size.minDimension / 84f
        val inkWidth = (2.8f * baseScale).coerceAtLeast(2f)

        // Golden sunburst star behind completed sets (just like the Clusterduck screenshot!)
        if (setCompleted) {
            val points = 10
            val star = Path()
            for (i in 0 until points * 2) {
                val angle = i * (PI / points) - PI / 2
                val rad = if (i % 2 == 0) this.size.minDimension * 0.48f else this.size.minDimension * 0.36f
                val x = cx + cos(angle).toFloat() * rad
                val y = cy - 4f * baseScale + sin(angle).toFloat() * rad
                if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
            }
            star.close()
            drawPath(star, GoldGlow.copy(alpha = 0.55f))
            drawPath(star, GoldGlow, style = Stroke(2.2f * baseScale))
        }

        if (discovered) {
            drawHeadPart(headId, cx, cy, baseScale, blinkFactor = 0f, inkWidth = inkWidth)
        } else {
            // Sketchy mystery silhouette
            val r = 24f * baseScale
            drawCircle(
                color = InkBlack.copy(alpha = 0.14f),
                radius = r,
                center = Offset(cx, cy),
            )
            drawCircle(
                color = InkBlack.copy(alpha = 0.4f),
                radius = r,
                center = Offset(cx, cy),
                style = Stroke(inkWidth),
            )
        }
    }
}

/**
 * Hand-drawn Strange Feline Egg with wobble, crack progression, and ready sparkle.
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
    val transition = rememberInfiniteTransition(label = "egg")
    val wobble by transition.animateFloat(
        initialValue = if (ready) -8f else -2.5f,
        targetValue = if (ready) 8f else 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (ready) 280 else 750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "wobble",
    )

    Canvas(modifier = modifier.size(size)) {
        if (this.size.minDimension <= 0f) return@Canvas
        val cx = this.size.width * 0.5f
        val cy = this.size.height * 0.54f
        val w = this.size.width * 0.62f
        val h = this.size.height * 0.76f
        val inkWidth = (this.size.minDimension * 0.045f).coerceAtLeast(2.2f)

        val shellColor = when (rarity) {
            MutationRarity.COMMON -> Color(0xFFF5ECD8)
            MutationRarity.UNCOMMON -> Color(0xFFD4F5DD)
            MutationRarity.RARE -> Color(0xFFCDE9FF)
            MutationRarity.EPIC -> Color(0xFFEBD2FF)
            MutationRarity.LEGENDARY -> Color(0xFFFFE79E)
            MutationRarity.CURSED -> Color(0xFFFFC2D1)
        }

        if (ready || soupBoosted) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(rarity.color.copy(alpha = 0.55f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = this.size.minDimension * 0.48f,
                ),
                center = Offset(cx, cy),
                radius = this.size.minDimension * 0.48f,
            )
        }

        rotate(degrees = wobble, pivot = Offset(cx, cy + h * 0.35f)) {
            val eggPath = Path().apply {
                moveTo(cx, cy - h * 0.5f)
                cubicTo(cx + w * 0.45f, cy - h * 0.45f, cx + w * 0.55f, cy + h * 0.1f, cx + w * 0.45f, cy + h * 0.35f)
                quadraticTo(cx, cy + h * 0.58f, cx - w * 0.45f, cy + h * 0.35f)
                cubicTo(cx - w * 0.55f, cy + h * 0.1f, cx - w * 0.45f, cy - h * 0.45f, cx, cy - h * 0.5f)
                close()
            }
            drawPath(eggPath, shellColor)

            // Cute spots
            drawCircle(rarity.color.copy(alpha = 0.75f), radius = w * 0.11f, center = Offset(cx - w * 0.18f, cy - h * 0.08f))
            drawCircle(rarity.color.copy(alpha = 0.75f), radius = w * 0.08f, center = Offset(cx + w * 0.19f, cy + h * 0.12f))
            drawCircle(rarity.color.copy(alpha = 0.6f), radius = w * 0.07f, center = Offset(cx + w * 0.12f, cy - h * 0.22f))

            // Progressive crack lines
            if (progress > 0.35f || ready) {
                val crack1 = Path().apply {
                    moveTo(cx - w * 0.12f, cy - h * 0.18f)
                    lineTo(cx, cy - h * 0.05f)
                    lineTo(cx - w * 0.08f, cy + h * 0.06f)
                }
                drawPath(crack1, InkBlack, style = Stroke(width = inkWidth * 0.75f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            if (progress > 0.75f || ready) {
                val crack2 = Path().apply {
                    moveTo(cx, cy - h * 0.05f)
                    lineTo(cx + w * 0.16f, cy + h * 0.04f)
                    lineTo(cx + w * 0.08f, cy + h * 0.18f)
                }
                drawPath(crack2, InkBlack, style = Stroke(width = inkWidth * 0.75f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }

            drawPath(eggPath, InkBlack, style = Stroke(width = inkWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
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

            // Glowing void cat eyes peeking out
            drawCircle(ParchmentCream, radius = 2.6f, center = Offset(cx - rx * 0.22f, cy - ry * 0.05f))
            drawCircle(ParchmentCream, radius = 2.6f, center = Offset(cx + rx * 0.22f, cy - ry * 0.05f))
        }
    }
}
