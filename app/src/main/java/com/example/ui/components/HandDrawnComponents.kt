package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.YarnPink
import com.example.ui.theme.YarnPinkDark
import com.example.ui.theme.GoldCompleted
import com.example.ui.theme.HudPillDark
import com.example.ui.theme.InkBlack
import com.example.ui.theme.MintProgressFill
import com.example.ui.theme.MintRibbonActive
import com.example.ui.theme.MintRibbonInactive
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.WhiskersCream

/**
 * Hand-drawn sketchy ink card inspired directly by Clusterduck's notebook UI.
 */
@Composable
fun SketchyCard(
    modifier: Modifier = Modifier,
    containerColor: Color = ParchmentCream,
    borderColor: Color = InkBlack,
    cornerRadius: Dp = 16.dp,
    shadowOffset: Dp = 3.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(modifier = modifier) {
        // Hard comic ink shadow behind card
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadowOffset, y = shadowOffset)
                .clip(shape)
                .background(InkBlack.copy(alpha = 0.25f))
        )
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .then(
                    if (onClick != null) {
                        Modifier.clickable(role = Role.Button, onClick = onClick)
                    } else {
                        Modifier
                    }
                ),
            shape = shape,
            color = containerColor,
            border = BorderStroke(2.5.dp, borderColor),
        ) {
            content()
        }
    }
}

/**
 * Dark pill badge at the top of the screen matching Clusterduck's Feathers & Duck Bucks pills.
 */
@Composable
fun CurrencyPill(
    valueText: String,
    iconContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    showPlus: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(50),
        color = HudPillDark.copy(alpha = 0.92f),
        border = BorderStroke(2.dp, InkBlack),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            iconContent()
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = WhiskersCream,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (showPlus) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(ParchmentCream)
                        .border(1.5.dp, InkBlack, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "+",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = InkBlack,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
fun WhiskerFeatherIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.15f, h * 0.85f)
            quadraticTo(w * 0.25f, h * 0.2f, w * 0.88f, h * 0.12f)
            quadraticTo(w * 0.8f, h * 0.75f, w * 0.15f, h * 0.85f)
            close()
        }
        drawPath(path, color = WhiskersCream)
        drawPath(path, color = InkBlack, style = Stroke(width = 2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(
            color = InkBlack,
            start = Offset(w * 0.15f, h * 0.85f),
            end = Offset(w * 0.72f, h * 0.28f),
            strokeWidth = 2f,
            cap = StrokeCap.Round,
        )
    }
}

/** A ball of yarn with a loose strand. Replaces the old catnip bill currency icon. */
@Composable
fun YarnIcon(modifier: Modifier = Modifier, iconSize: Dp = 22.dp) {
    Canvas(modifier = modifier.size(iconSize)) {
        val w = size.width
        val h = size.height
        val c = Offset(w * 0.46f, h * 0.48f)
        val r = w * 0.38f
        val ball = Path().apply { addOval(Rect(c.x - r, c.y - r, c.x + r, c.y + r)) }

        // loose strand curling out of the ball (drawn first, ball sits on top)
        val strand = Path().apply {
            moveTo(c.x + r * 0.55f, c.y + r * 0.8f)
            cubicTo(w * 0.78f, h * 1.02f, w * 1.02f, h * 0.82f, w * 0.82f, h * 0.74f)
        }
        drawPath(strand, InkBlack, style = Stroke(width = w * 0.15f, cap = StrokeCap.Round))
        drawPath(strand, YarnPink, style = Stroke(width = w * 0.08f, cap = StrokeCap.Round))

        drawCircle(YarnPink, r, c)
        clipPath(ball) {
            // wound bands
            for (k in -1..1) {
                val y = c.y + k * r * 0.62f
                val band = Path().apply {
                    moveTo(c.x - r * 1.1f, y - r * 0.3f)
                    quadraticTo(c.x, y + r * 0.55f, c.x + r * 1.1f, y - r * 0.3f)
                }
                drawPath(band, YarnPinkDark, style = Stroke(width = w * 0.055f, cap = StrokeCap.Round))
            }
            val cross = Path().apply {
                moveTo(c.x - r * 0.75f, c.y - r * 1.0f)
                quadraticTo(c.x + r * 0.1f, c.y, c.x + r * 0.6f, c.y + r * 1.0f)
            }
            drawPath(cross, YarnPinkDark, style = Stroke(width = w * 0.05f, cap = StrokeCap.Round))
            drawCircle(Color.White.copy(alpha = 0.45f), r * 0.2f, Offset(c.x - r * 0.38f, c.y - r * 0.42f))
        }
        drawCircle(InkBlack, r, c, style = Stroke(width = w * 0.075f))
    }
}

/**
 * Bookmark ribbon tab sticking out the top of the Cat Grimoire, matching the Clusterduck screenshot!
 */
@Composable
fun GrimoireBookmarkTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor = if (selected) MintRibbonActive else MintRibbonInactive
    val topLift = if (selected) (-6).dp else 2.dp
    Box(
        modifier = modifier
            .offset(y = topLift)
            .height(if (selected) 58.dp else 50.dp)
            .minimumInteractiveComponentSize()
            .drawBehind {
                val w = size.width
                val h = size.height
                val notchDepth = h * 0.16f
                val ribbonPath = Path().apply {
                    moveTo(0f, h)
                    lineTo(0f, 0f)
                    lineTo(w * 0.5f, notchDepth)
                    lineTo(w, 0f)
                    lineTo(w, h)
                    close()
                }
                drawPath(ribbonPath, color = bgColor)
                drawPath(
                    ribbonPath,
                    color = InkBlack,
                    style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                color = InkBlack,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = 13.sp,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Progress pill or golden "Completed!" pill matching the screenshot's set tiles.
 */
@Composable
fun SetStatusPill(
    discovered: Int,
    total: Int,
    modifier: Modifier = Modifier,
) {
    val completed = discovered >= total
    val progress = if (total > 0) (discovered.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(22.dp)
            .clip(RoundedCornerShape(50))
            .background(if (completed) GoldCompleted else ParchmentWarm)
            .border(1.8.dp, InkBlack, RoundedCornerShape(50)),
        contentAlignment = Alignment.Center,
    ) {
        if (!completed && progress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(1.5.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(19.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MintProgressFill)
                )
            }
        }
        Text(
            text = if (completed) "Completed!" else "$discovered/$total",
            style = MaterialTheme.typography.labelSmall.copy(
                color = InkBlack,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
            ),
            maxLines = 1,
        )
    }
}

/**
 * Live animated equalizer bars for the Liquid DnB Music button.
 */
@Composable
fun EqualizerBars(
    active: Boolean,
    modifier: Modifier = Modifier,
    barColor: Color = InkBlack,
) {
    val transition = rememberInfiniteTransition(label = "eq")
    val b1 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(260, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "b1",
    )
    val b2 by transition.animateFloat(
        initialValue = 0.9f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(340, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "b2",
    )
    val b3 by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(290, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "b3",
    )

    Row(
        modifier = modifier.size(18.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        val heights = if (active) listOf(b1, b2, b3) else listOf(0.22f, 0.22f, 0.22f)
        heights.forEach { frac ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(16.dp * frac)
                    .clip(RoundedCornerShape(2.dp))
                    .background(barColor)
            )
        }
    }
}

/**
 * Hand-drawn close button ("X") matching the Clusterduck screenshot's top-right square button.
 */
@Composable
fun SketchyCloseButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .minimumInteractiveComponentSize()
            .offset(x = 0.dp, y = 0.dp)
            .drawBehind {
                // Slight ink shadow
                drawRoundRect(
                    color = InkBlack,
                    topLeft = Offset(3.dp.toPx(), 3.dp.toPx()),
                    size = size,
                    cornerRadius = CornerRadius(10.dp.toPx()),
                )
            }
            .clip(RoundedCornerShape(10.dp))
            .background(ParchmentCream)
            .border(2.8.dp, InkBlack, RoundedCornerShape(10.dp))
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(18.dp)) {
            drawLine(
                color = InkBlack,
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height),
                strokeWidth = 6f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = InkBlack,
                start = Offset(size.width, 0f),
                end = Offset(0f, size.height),
                strokeWidth = 6f,
                cap = StrokeCap.Round,
            )
        }
    }
}
