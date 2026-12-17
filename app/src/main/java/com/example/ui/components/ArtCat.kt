package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

/** Colour used when a cat has not been discovered yet (flat shadow shape). */
internal val SilhouetteColor = Color(0xFFBDB4A0)

/** Size of the box a full cat is designed in, in "cat units". */
internal const val CAT_BOX_W = 176f
internal const val CAT_BOX_H = 104f

/** Draws one complete cat, facing right (see [drawCatSide]). */
internal fun DrawScope.drawCatArt(
    look: CatLook,
    ox: Float,
    oy: Float,
    s: Float,
    anim: CatAnim = CatAnim(),
    sil: Color? = null,
) = drawCatSide(look, ox, oy, s, anim, sil)

/** Head only (used for set portraits and by the side-on cat). */
internal fun Pen.drawHead(look: CatLook, blink: Float, tongue: Boolean = false, open: Boolean = false, time: Float = 0f, gaze: Float = 0f) {
    drawHeadBack(look.headKind, look.headPrimary, look.headAccent)
    if (look.headKind !in EarCoveringKinds) drawEars(look.coat, time)
    drawHeadBase(look.coat)
    drawFace(look.coat, look.headKind, blink, tongue = tongue, open = open, gaze = gaze, time = time)
    drawHeadGear(look.headKind, look.headPrimary, look.headAccent, look.coat)
}

/**
 * Fits the side-on cat into a canvas and returns (ox, oy, s). Faces right: the tail sticks out
 * the left, the head the right, so the origin is nudged right of centre.
 */
internal fun fullCatMetrics(width: Float, height: Float): FloatArray {
    val s = minOf(width / CAT_BOX_W, height / CAT_BOX_H)
    val ox = width * 0.5f + 6f * s
    // content spans y -52 .. +36 in cat units
    val oy = height * 0.5f + 12f * s
    return floatArrayOf(ox, oy, s)
}

internal fun Offset.plus(dx: Float, dy: Float) = Offset(x + dx, y + dy)
