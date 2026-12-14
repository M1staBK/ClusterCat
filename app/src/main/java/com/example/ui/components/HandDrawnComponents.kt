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
import androidx.compose.ui.graphics.Brush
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

/** The soft currency is fish now. (Kept under the old function name so every screen picks it up.) */
@Composable
fun WhiskerFeatherIcon(modifier: Modifier = Modifier, iconSize: Dp = 22.dp) = FishIcon(modifier, iconSize)

/** Fish bone: the everyday currency, drawn from the game's own art. */
@Composable
fun FishIcon(modifier: Modifier = Modifier, iconSize: Dp = 22.dp) {
    androidx.compose.foundation.Image(
        painter = androidx.compose.ui.res.painterResource(com.example.R.drawable.ic_fishbone),
        contentDescription = "Fish bones",
        modifier = modifier.size(iconSize),
    )
}

/** Yarn: the premium currency, drawn from the game's own art. */
@Composable
fun YarnIcon(modifier: Modifier = Modifier, iconSize: Dp = 22.dp) {
    androidx.compose.foundation.Image(
        painter = androidx.compose.ui.res.painterResource(com.example.R.drawable.ic_yarn),
        contentDescription = "Yarn",
        modifier = modifier.size(iconSize),
    )
}

/** Little cat head, used for the cat counter. */
@Composable
fun CatFaceIcon(modifier: Modifier = Modifier, iconSize: Dp = 26.dp, tint: Color = ParchmentCream) {
    Canvas(modifier = modifier.size(iconSize)) {
        val w = size.width
        val h = size.height
        val ink = (w * 0.075f).coerceAtLeast(1.6f)
        val head = Path().apply {
            moveTo(w * 0.14f, h * 0.22f)
            lineTo(w * 0.30f, h * 0.36f)
            quadraticTo(w * 0.5f, h * 0.30f, w * 0.70f, h * 0.36f)
            lineTo(w * 0.86f, h * 0.22f)
            quadraticTo(w * 0.94f, h * 0.55f, w * 0.80f, h * 0.76f)
            quadraticTo(w * 0.5f, h * 0.98f, w * 0.20f, h * 0.76f)
            quadraticTo(w * 0.06f, h * 0.55f, w * 0.14f, h * 0.22f)
            close()
        }
        drawPath(head, tint)
        drawPath(head, InkBlack, style = Stroke(width = ink, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawCircle(InkBlack, w * 0.045f, Offset(w * 0.35f, h * 0.55f))
        drawCircle(InkBlack, w * 0.045f, Offset(w * 0.65f, h * 0.55f))
        val mouth = Path().apply {
            moveTo(w * 0.42f, h * 0.68f)
            quadraticTo(w * 0.46f, h * 0.74f, w * 0.5f, h * 0.68f)
            quadraticTo(w * 0.54f, h * 0.74f, w * 0.58f, h * 0.68f)
        }
        drawPath(mouth, InkBlack, style = Stroke(width = ink * 0.7f, cap = StrokeCap.Round))
        drawCircle(Color(0xFFE8838F), w * 0.03f, Offset(w * 0.5f, h * 0.63f))
    }
}

/** The cat carrier ("cat jail"): a travel crate with a handle and a grill door. */
@Composable
fun CarrierIcon(modifier: Modifier = Modifier, iconSize: Dp = 40.dp, open: Boolean = false) {
    Canvas(modifier = modifier.size(iconSize)) {
        val w = size.width
        val h = size.height
        val ink = (w * 0.06f).coerceAtLeast(1.8f)
        // handle
        val handle = Path().apply {
            moveTo(w * 0.32f, h * 0.30f)
            quadraticTo(w * 0.32f, h * 0.08f, w * 0.5f, h * 0.08f)
            quadraticTo(w * 0.68f, h * 0.08f, w * 0.68f, h * 0.30f)
        }
        drawPath(handle, InkBlack, style = Stroke(width = w * 0.11f, cap = StrokeCap.Round))
        drawPath(handle, Color(0xFFE8A33D), style = Stroke(width = w * 0.06f, cap = StrokeCap.Round))
        // crate
        val body = Rect(w * 0.08f, h * 0.28f, w * 0.92f, h * 0.88f)
        drawRoundRect(Color(0xFF7DB9E8), Offset(body.left, body.top), Size(body.width, body.height), CornerRadius(w * 0.1f))
        // a cat peeking from behind the bars
        drawOval(Color(0xFFF7F0DC), Offset(w * 0.26f, h * 0.44f), Size(w * 0.48f, h * 0.38f))
        val earL = Path().apply { moveTo(w * 0.28f, h * 0.52f); lineTo(w * 0.31f, h * 0.36f); lineTo(w * 0.42f, h * 0.46f); close() }
        val earR = Path().apply { moveTo(w * 0.72f, h * 0.52f); lineTo(w * 0.69f, h * 0.36f); lineTo(w * 0.58f, h * 0.46f); close() }
        drawPath(earL, Color(0xFFF7F0DC)); drawPath(earR, Color(0xFFF7F0DC))
        drawCircle(InkBlack, w * 0.03f, Offset(w * 0.40f, h * 0.60f))
        drawCircle(InkBlack, w * 0.03f, Offset(w * 0.60f, h * 0.60f))
        // grill bars
        for (k in 0..4) {
            val x = w * (0.22f + k * 0.14f)
            drawLine(InkBlack, Offset(x, h * 0.34f), Offset(x, h * 0.82f), strokeWidth = ink * 0.9f, cap = StrokeCap.Round)
        }
        drawRoundRect(
            InkBlack, Offset(body.left, body.top), Size(body.width, body.height), CornerRadius(w * 0.1f),
            style = Stroke(width = ink),
        )
        // base strip + latch
        drawLine(InkBlack, Offset(w * 0.08f, h * 0.84f), Offset(w * 0.92f, h * 0.84f), strokeWidth = ink, cap = StrokeCap.Round)
        drawCircle(Color(0xFFE8A33D), w * 0.045f, Offset(w * 0.5f, h * 0.30f))
        drawCircle(InkBlack, w * 0.045f, Offset(w * 0.5f, h * 0.30f), style = Stroke(width = ink * 0.7f))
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
