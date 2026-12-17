package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer

/** Shimmer painted over the cat only: 1 = holographic rainbow, 2 = gilded gold. */
fun Modifier.catFinish(finish: Int): Modifier = if (finish <= 0) this else composed {
    val t by rememberInfiniteTransition(label = "finish").animateFloat(
        0f, 1f, infiniteRepeatable(tween(2600, easing = LinearEasing)), label = "shine",
    )
    val colors = if (finish == 1) {
        listOf(Color(0xFFFF7AD9), Color(0xFF7AF0FF), Color(0xFFB8FF8A), Color(0xFFB28CFF), Color(0xFFFF7AD9))
    } else {
        listOf(Color(0xFFD99A12), Color(0xFFFFD54A), Color(0xFFFFF7C2), Color(0xFFFFD54A), Color(0xFFD99A12))
    }
    graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.drawWithContent {
        drawContent()
        val shift = t * size.width
        drawRect(
            Brush.linearGradient(colors, Offset(shift, shift), Offset(shift + size.width, shift + size.width), TileMode.Repeated),
            alpha = if (finish == 1) 0.45f else 0.6f,
            blendMode = BlendMode.SrcAtop,
        )
    }
}
