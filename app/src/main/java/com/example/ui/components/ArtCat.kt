package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate

/** Colour used when a cat has not been discovered yet (flat shadow shape). */
internal val SilhouetteColor = Color(0xFFBDB4A0)

/** Size of the box a full cat is designed in, in "cat units". */
internal const val CAT_BOX_W = 152f
internal const val CAT_BOX_H = 138f

/**
 * Draws one complete cat. (ox, oy) is the pixel position of the cat's local origin (the middle of
 * its body) and [s] the pixel size of one cat unit. Layer order, back to front:
 * tail, cape/hood, body, outfit, paws, mane, ears, head, face, hat.
 */
internal fun DrawScope.drawCatArt(
    look: CatLook,
    ox: Float,
    oy: Float,
    s: Float,
    blink: Float = 0f,
    tailSwing: Float = 0f,
    sil: Color? = null,
) {
    val pen = Pen(this, ox, oy, s, sil)
    with(pen) {
        rotate(degrees = tailSwing, pivot = pt(16f, 24f)) {
            drawTail(look.tailKind, look.tailPrimary, look.tailAccent, look.coat)
        }
        drawBodyBack(look.bodyKind, look.bodyPrimary, look.bodyAccent)
        drawBodyBase(look.coat)
        drawOutfit(look.bodyKind, look.bodyPrimary, look.bodyAccent, look.coat, bodyPath())
        drawBodyOutline()
        drawPaws(look.coat)
        drawHead(look, blink)
    }
}

/** Head only (used for set portraits). */
internal fun Pen.drawHead(look: CatLook, blink: Float) {
    drawHeadBack(look.headKind, look.headPrimary, look.headAccent)
    if (look.headKind !in EarCoveringKinds) drawEars(look.coat)
    drawHeadBase(look.coat)
    drawFace(look.coat, look.headKind, blink)
    drawHeadGear(look.headKind, look.headPrimary, look.headAccent, look.coat)
}

/** Centers the full cat inside a square-ish canvas and returns (ox, oy, s). */
internal fun fullCatMetrics(width: Float, height: Float): FloatArray {
    val s = minOf(width / CAT_BOX_W, height / CAT_BOX_H)
    val ox = width * 0.5f
    // box spans y -104 .. +34 in cat units
    val oy = (height - CAT_BOX_H * s) * 0.5f + 104f * s
    return floatArrayOf(ox, oy, s)
}

internal fun Offset.plus(dx: Float, dy: Float) = Offset(x + dx, y + dy)
