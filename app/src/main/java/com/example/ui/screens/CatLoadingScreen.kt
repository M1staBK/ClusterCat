package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.CatCatalog
import com.example.ui.components.CatSprite

private val Ink = Color(0xFF1C1614)
private val Floor = Color(0xFF383838)

@Composable
internal fun CatLoadingScreen(progress: Float) {
    Box(Modifier.fillMaxSize().background(Color.White).clickable(enabled = false) {}) {
        // shaggy fur fringe along a dark floor
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val fur = Path().apply {
                moveTo(0f, h * 0.55f)
                val n = 9
                for (i in 0 until n) {
                    val x0 = w * i / n
                    val x1 = w * (i + 1) / n
                    val edge = (i + 0.5f) / n * 2f - 1f
                    val y = h * (0.75f - 0.19f * edge * edge)
                    quadraticTo(x0 + (x1 - x0) * 0.8f, y, x0 + (x1 - x0) * 0.3f, y - h * 0.045f)
                    quadraticTo(x1, y - h * 0.02f, x1, y + h * 0.012f)
                }
                lineTo(w, h); lineTo(0f, h); close()
            }
            drawPath(fur, Floor)
            drawPath(fur, Ink, style = Stroke(4.dp.toPx()))
        }
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.weight(1f))
            CatSprite(speciesId = CatCatalog.getCat("").id, size = 230.dp)
            Text(
                "C L U S T E R C A T",
                style = MaterialTheme.typography.headlineMedium.copy(color = Ink, fontWeight = FontWeight.Bold),
            )
            Spacer(Modifier.weight(1.8f))
            Text("Waking up the cats", color = Color.White, fontSize = 16.sp)
            Spacer(Modifier.height(8.dp))
            Box(contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxWidth(0.66f).height(26.dp)) {
                    val r = CornerRadius(size.height / 2f)
                    drawRoundRect(Color(0xFF5A5A5A), cornerRadius = r)
                    val fill = size.width * progress
                    val clip = Path().apply {
                        addRoundRect(androidx.compose.ui.geometry.RoundRect(0f, 0f, size.width, size.height, r))
                    }
                    clipPath(clip) {
                        drawRect(Color(0xFF8BB57B), size = Size(fill, size.height))
                        // moving-arrow stripes
                        var x = 0f
                        val step = size.height * 1.7f
                        while (x + size.height < fill) {
                            val p = Path().apply {
                                moveTo(x, 0f); lineTo(x + size.height * 0.5f, size.height / 2f); lineTo(x, size.height)
                            }
                            drawPath(p, Color(0xFFA5CF93), style = Stroke(size.height * 0.45f))
                            x += step
                        }
                    }
                    drawRoundRect(Ink, Offset.Zero, size, r, style = Stroke(2.dp.toPx()))
                }
                Text("${(progress * 100).toInt()}%", color = Color.White, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(48.dp))
        }
    }
}
