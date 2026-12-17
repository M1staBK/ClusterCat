package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import com.example.game.CatCatalog
import com.example.game.CatDef
import com.example.game.CoatPattern
import com.example.ui.theme.InkBlack
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

// ---------------------------------------------------------------- colors

internal fun Color.shade(f: Float): Color = Color(red * (1f - f), green * (1f - f), blue * (1f - f), alpha)
internal fun Color.tint(f: Float): Color =
    Color(red + (1f - red) * f, green + (1f - green) * f, blue + (1f - blue) * f, alpha)

// ------------------------------------------------------------ look models

/** Fur colors, shared by head / body / tail so a cat always matches itself. */
internal class CoatLook(
    val base: Color,
    val light: Color,
    val dark: Color,
    val spot: Color,
    val eye: Color,
    val pattern: CoatPattern,
)

internal class CatLook(
    val headKind: String, val headPrimary: Color, val headAccent: Color,
    val bodyKind: String, val bodyPrimary: Color, val bodyAccent: Color,
    val tailKind: String, val tailPrimary: Color, val tailAccent: Color,
    /** Fur of the body and legs. */
    val coat: CoatLook,
    /** Fur of the head (differs from [coat] on hybrid cats). */
    val headCoat: CoatLook = coat,
    /** Fur of the tail (differs from [coat] on hybrid cats). */
    val tailCoat: CoatLook = coat,
    val build: Build = Build.CLASSIC,
) {
    /** The same look, but with the head's fur as the main coat, for drawing the head. */
    fun forHead(): CatLook = if (headCoat === coat) this else CatLook(
        headKind, headPrimary, headAccent, bodyKind, bodyPrimary, bodyAccent,
        tailKind, tailPrimary, tailAccent, headCoat, headCoat, tailCoat, build,
    )
}

private fun coatLookOf(id: String): CoatLook {
    val c = CatCatalog.getCoat(id)
    return CoatLook(Color(c.baseHex), Color(c.lightHex), Color(c.darkHex), Color(c.spotHex), Color(c.eyeHex), c.pattern)
}

/** A hybrid: the head of one species, the body of another and the tail of a third. */
internal fun lookOfParts(headId: String, bodyId: String, tailId: String): CatLook {
    val h = CatCatalog.getCat(headId)
    val b = CatCatalog.getCat(bodyId)
    val t = CatCatalog.getCat(tailId)
    val bodyCoat = coatLookOf(b.coatId)
    return CatLook(
        h.head.kind, Color(h.head.primaryHex), Color(h.head.accentHex),
        b.body.kind, Color(b.body.primaryHex), Color(b.body.accentHex),
        t.tail.kind, Color(t.tail.primaryHex), Color(t.tail.accentHex),
        bodyCoat, coatLookOf(h.coatId), coatLookOf(t.coatId), buildFor(b.id),
    )
}

internal fun lookOf(def: CatDef): CatLook {
    val c = CatCatalog.getCoat(def.coatId)
    return CatLook(
        def.head.kind, Color(def.head.primaryHex), Color(def.head.accentHex),
        def.body.kind, Color(def.body.primaryHex), Color(def.body.accentHex),
        def.tail.kind, Color(def.tail.primaryHex), Color(def.tail.accentHex),
        CoatLook(Color(c.baseHex), Color(c.lightHex), Color(c.darkHex), Color(c.spotHex), Color(c.eyeHex), c.pattern),
    )
}

// -------------------------------------------------------------------- pen

/**
 * Tiny drawing helper. All coordinates passed to it are in "cat units"
 * (a 145 x 145 design box, origin = the middle of the body).
 * When [sil] is set everything is painted in that single color (used for undiscovered cats).
 */
internal class Pen(
    val d: DrawScope,
    val ox: Float,
    val oy: Float,
    val s: Float,
    val sil: Color? = null,
    inkBase: Float = 1.9f,
) {
    val ink: Float = (inkBase * s).coerceAtLeast(1.5f)
    val inkColor: Color = sil ?: InkBlack

    fun px(x: Float) = ox + x * s
    fun py(y: Float) = oy + y * s
    fun pt(x: Float, y: Float) = Offset(px(x), py(y))
    fun sz(w: Float, h: Float) = Size(w * s, h * s)

    fun path(build: PB.() -> Unit): Path {
        val p = Path()
        PB(p, this).build()
        return p
    }

    fun fill(p: Path, color: Color) = d.drawPath(p, sil ?: color)

    fun outline(p: Path, w: Float = 1f) =
        d.drawPath(p, inkColor, style = Stroke(width = ink * w, cap = StrokeCap.Round, join = StrokeJoin.Round))

    fun shape(p: Path, color: Color, w: Float = 1f) {
        fill(p, color)
        outline(p, w)
    }

    fun strokePath(p: Path, color: Color, wLocal: Float, cap: StrokeCap = StrokeCap.Round) =
        d.drawPath(p, sil ?: color, style = Stroke(width = wLocal * s, cap = cap, join = StrokeJoin.Round))

    /** Stroke with an ink outline around it (like a tube). */
    fun tube(p: Path, color: Color, wLocal: Float) {
        d.drawPath(p, inkColor, style = Stroke(width = wLocal * s + ink * 2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        d.drawPath(p, sil ?: color, style = Stroke(width = wLocal * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }

    /** Flat ribbon with ink edges on both sides (butt ends, meant to be clipped). */
    fun band(p: Path, color: Color, wLocal: Float) {
        d.drawPath(p, inkColor, style = Stroke(width = wLocal * s + ink * 2f, cap = StrokeCap.Butt, join = StrokeJoin.Round))
        d.drawPath(p, sil ?: color, style = Stroke(width = wLocal * s, cap = StrokeCap.Butt, join = StrokeJoin.Round))
    }

    fun oval(cx: Float, cy: Float, rx: Float, ry: Float, color: Color, ol: Boolean = true, w: Float = 1f) {
        d.drawOval(sil ?: color, pt(cx - rx, cy - ry), sz(rx * 2f, ry * 2f))
        if (ol) d.drawOval(inkColor, pt(cx - rx, cy - ry), sz(rx * 2f, ry * 2f), style = Stroke(width = ink * w))
    }

    fun circle(cx: Float, cy: Float, r: Float, color: Color, ol: Boolean = true, w: Float = 1f) {
        d.drawCircle(sil ?: color, r * s, pt(cx, cy))
        if (ol) d.drawCircle(inkColor, r * s, pt(cx, cy), style = Stroke(width = ink * w))
    }

    fun rrect(x: Float, y: Float, w: Float, h: Float, r: Float, color: Color, ol: Boolean = true, ow: Float = 1f) {
        d.drawRoundRect(sil ?: color, pt(x, y), sz(w, h), CornerRadius(r * s, r * s))
        if (ol) d.drawRoundRect(inkColor, pt(x, y), sz(w, h), CornerRadius(r * s, r * s), style = Stroke(width = ink * ow))
    }

    fun line(x1: Float, y1: Float, x2: Float, y2: Float, color: Color, wLocal: Float = 1f, cap: StrokeCap = StrokeCap.Round) =
        d.drawLine(sil ?: color, pt(x1, y1), pt(x2, y2), strokeWidth = wLocal * s, cap = cap)

    fun inkLine(x1: Float, y1: Float, x2: Float, y2: Float, w: Float = 1f) =
        d.drawLine(inkColor, pt(x1, y1), pt(x2, y2), strokeWidth = ink * w, cap = StrokeCap.Round)

    fun clip(p: Path, block: () -> Unit) = d.clipPath(p) { block() }

    /** Several overlapping circles drawn as one outlined blob (no inner outlines). */
    fun blobs(circles: List<FloatArray>, color: Color) {
        for (c in circles) d.drawCircle(inkColor, c[2] * s + ink, pt(c[0], c[1]))
        for (c in circles) d.drawCircle(sil ?: color, c[2] * s, pt(c[0], c[1]))
    }

    /** 4 pointed sparkle star. */
    fun star(cx: Float, cy: Float, r: Float, color: Color, ol: Boolean = true) {
        val p = path {
            m(cx, cy - r)
            q(cx + r * 0.18f, cy - r * 0.18f, cx + r, cy)
            q(cx + r * 0.18f, cy + r * 0.18f, cx, cy + r)
            q(cx - r * 0.18f, cy + r * 0.18f, cx - r, cy)
            q(cx - r * 0.18f, cy - r * 0.18f, cx, cy - r)
            z()
        }
        if (ol) shape(p, color, 0.8f) else fill(p, color)
    }

    /** 5 pointed classic star. */
    fun star5(cx: Float, cy: Float, r: Float, color: Color, ol: Boolean = true) {
        val p = path {
            for (i in 0 until 10) {
                val a = (-Math.PI / 2 + i * Math.PI / 5).toFloat()
                val rad = if (i % 2 == 0) r else r * 0.45f
                val x = cx + cos(a) * rad
                val y = cy + sin(a) * rad
                if (i == 0) m(x, y) else l(x, y)
            }
            z()
        }
        if (ol) shape(p, color, 0.8f) else fill(p, color)
    }
}

/** Path builder that takes cat-unit coordinates. */
internal class PB(private val p: Path, private val pen: Pen) {
    fun m(x: Float, y: Float) = p.moveTo(pen.px(x), pen.py(y))
    fun l(x: Float, y: Float) = p.lineTo(pen.px(x), pen.py(y))
    fun c(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float) =
        p.cubicTo(pen.px(x1), pen.py(y1), pen.px(x2), pen.py(y2), pen.px(x3), pen.py(y3))
    fun q(x1: Float, y1: Float, x2: Float, y2: Float) =
        p.quadraticTo(pen.px(x1), pen.py(y1), pen.px(x2), pen.py(y2))
    fun z() = p.close()
    fun poly(vararg v: Float) {
        var i = 0
        while (i + 1 < v.size) {
            if (i == 0) m(v[0], v[1]) else l(v[i], v[i + 1])
            i += 2
        }
        z()
    }
}

// ----------------------------------------------------- curve helpers (tails)

/** A chain of cubic segments: [x0,y0, (x1,y1,x2,y2,x3,y3)*]. */
internal class Curve(val pts: FloatArray) {
    val segments: Int get() = (pts.size - 2) / 6

    fun at(t: Float): FloatArray {
        val tt = t.coerceIn(0f, 0.9999f) * segments
        val seg = tt.toInt().coerceIn(0, segments - 1)
        val u = tt - seg
        val b = seg * 6
        val x0 = pts[b]; val y0 = pts[b + 1]
        val x1 = pts[b + 2]; val y1 = pts[b + 3]
        val x2 = pts[b + 4]; val y2 = pts[b + 5]
        val x3 = pts[b + 6]; val y3 = pts[b + 7]
        val v = 1f - u
        val x = v * v * v * x0 + 3f * v * v * u * x1 + 3f * v * u * u * x2 + u * u * u * x3
        val y = v * v * v * y0 + 3f * v * v * u * y1 + 3f * v * u * u * y2 + u * u * u * y3
        val dx = 3f * v * v * (x1 - x0) + 6f * v * u * (x2 - x1) + 3f * u * u * (x3 - x2)
        val dy = 3f * v * v * (y1 - y0) + 6f * v * u * (y2 - y1) + 3f * u * u * (y3 - y2)
        return floatArrayOf(x, y, atan2(dy, dx))
    }

    fun toPath(pen: Pen): Path = pen.path {
        m(pts[0], pts[1])
        var i = 2
        while (i + 5 < pts.size) {
            c(pts[i], pts[i + 1], pts[i + 2], pts[i + 3], pts[i + 4], pts[i + 5])
            i += 6
        }
    }

    /** Sub path between two t values as a polyline (for bands / rings). */
    fun slice(pen: Pen, t0: Float, t1: Float, steps: Int = 6): Path = pen.path {
        for (i in 0..steps) {
            val a = at(t0 + (t1 - t0) * i / steps)
            if (i == 0) m(a[0], a[1]) else l(a[0], a[1])
        }
    }
}

internal fun len(x: Float, y: Float) = sqrt(x * x + y * y)


// ------------------------------------------------------------- shading helpers
//
// Everything here is skipped for silhouettes (sil != null) so undiscovered cats stay flat.

/** Coloured shadow / light taken from a fur colour (looks richer than plain black and white). */
internal fun shadowOf(c: Color): Color = c.shade(0.6f)
internal fun glowOf(c: Color): Color = c.tint(0.62f)

/** Cheap deterministic noise 0..1 so fur tufts sit in the same place every frame. */
internal fun rnd(i: Int): Float {
    val v = sin(i * 12.9898f + 4.1414f) * 43758.547f
    return v - kotlin.math.floor(v)
}

// Color is a value class, so it cannot be a vararg: fixed-arity overloads (2..6 stops).
internal fun Pen.brushV(top: Float, bottom: Float, c0: Color, c1: Color): Brush =
    Brush.verticalGradient(listOf(c0, c1), py(top), py(bottom))

internal fun Pen.brushV(top: Float, bottom: Float, c0: Color, c1: Color, c2: Color): Brush =
    Brush.verticalGradient(listOf(c0, c1, c2), py(top), py(bottom))

internal fun Pen.brushV(top: Float, bottom: Float, c0: Color, c1: Color, c2: Color, c3: Color): Brush =
    Brush.verticalGradient(listOf(c0, c1, c2, c3), py(top), py(bottom))

internal fun Pen.brushV(top: Float, bottom: Float, c0: Color, c1: Color, c2: Color, c3: Color, c4: Color): Brush =
    Brush.verticalGradient(listOf(c0, c1, c2, c3, c4), py(top), py(bottom))

internal fun Pen.brushV(top: Float, bottom: Float, c0: Color, c1: Color, c2: Color, c3: Color, c4: Color, c5: Color): Brush =
    Brush.verticalGradient(listOf(c0, c1, c2, c3, c4, c5), py(top), py(bottom))

internal fun Pen.brushH(left: Float, right: Float, c0: Color, c1: Color): Brush =
    Brush.horizontalGradient(listOf(c0, c1), px(left), px(right))

internal fun Pen.brushH(left: Float, right: Float, c0: Color, c1: Color, c2: Color): Brush =
    Brush.horizontalGradient(listOf(c0, c1, c2), px(left), px(right))

internal fun Pen.brushH(left: Float, right: Float, c0: Color, c1: Color, c2: Color, c3: Color): Brush =
    Brush.horizontalGradient(listOf(c0, c1, c2, c3), px(left), px(right))

internal fun Pen.brushH(left: Float, right: Float, c0: Color, c1: Color, c2: Color, c3: Color, c4: Color): Brush =
    Brush.horizontalGradient(listOf(c0, c1, c2, c3, c4), px(left), px(right))

internal fun Pen.brushH(left: Float, right: Float, c0: Color, c1: Color, c2: Color, c3: Color, c4: Color, c5: Color): Brush =
    Brush.horizontalGradient(listOf(c0, c1, c2, c3, c4, c5), px(left), px(right))

internal fun Pen.brushR(cx: Float, cy: Float, r: Float, c0: Color, c1: Color): Brush =
    Brush.radialGradient(listOf(c0, c1), pt(cx, cy), r * s)

internal fun Pen.brushR(cx: Float, cy: Float, r: Float, c0: Color, c1: Color, c2: Color): Brush =
    Brush.radialGradient(listOf(c0, c1, c2), pt(cx, cy), r * s)

internal fun Pen.brushR(cx: Float, cy: Float, r: Float, c0: Color, c1: Color, c2: Color, c3: Color): Brush =
    Brush.radialGradient(listOf(c0, c1, c2, c3), pt(cx, cy), r * s)

internal fun Pen.brushR(cx: Float, cy: Float, r: Float, c0: Color, c1: Color, c2: Color, c3: Color, c4: Color): Brush =
    Brush.radialGradient(listOf(c0, c1, c2, c3, c4), pt(cx, cy), r * s)

internal fun Pen.brushR(cx: Float, cy: Float, r: Float, c0: Color, c1: Color, c2: Color, c3: Color, c4: Color, c5: Color): Brush =
    Brush.radialGradient(listOf(c0, c1, c2, c3, c4, c5), pt(cx, cy), r * s)

internal fun Pen.brushL(x1: Float, y1: Float, x2: Float, y2: Float, c0: Color, c1: Color): Brush =
    Brush.linearGradient(listOf(c0, c1), pt(x1, y1), pt(x2, y2))

internal fun Pen.brushL(x1: Float, y1: Float, x2: Float, y2: Float, c0: Color, c1: Color, c2: Color): Brush =
    Brush.linearGradient(listOf(c0, c1, c2), pt(x1, y1), pt(x2, y2))

internal fun Pen.brushL(x1: Float, y1: Float, x2: Float, y2: Float, c0: Color, c1: Color, c2: Color, c3: Color): Brush =
    Brush.linearGradient(listOf(c0, c1, c2, c3), pt(x1, y1), pt(x2, y2))

internal fun Pen.brushL(x1: Float, y1: Float, x2: Float, y2: Float, c0: Color, c1: Color, c2: Color, c3: Color, c4: Color): Brush =
    Brush.linearGradient(listOf(c0, c1, c2, c3, c4), pt(x1, y1), pt(x2, y2))

internal fun Pen.brushL(x1: Float, y1: Float, x2: Float, y2: Float, c0: Color, c1: Color, c2: Color, c3: Color, c4: Color, c5: Color): Brush =
    Brush.linearGradient(listOf(c0, c1, c2, c3, c4, c5), pt(x1, y1), pt(x2, y2))

/** Fills [p] with a gradient (no outline). Does nothing for silhouettes. */
internal fun Pen.paint(p: Path, b: Brush) {
    if (sil == null) d.drawPath(p, b)
}

/** A soft blob made from stacked, shrinking ovals (no shader needed). */
internal fun Pen.softOval(cx: Float, cy: Float, rx: Float, ry: Float, color: Color, layers: Int = 4) {
    if (sil != null) return
    val a = color.alpha / layers
    for (i in 0 until layers) {
        val k = 1f - i.toFloat() / layers * 0.72f
        d.drawOval(color.copy(alpha = a), pt(cx - rx * k, cy - ry * k), sz(rx * k * 2f, ry * k * 2f))
    }
}

/** Oval filled with a gradient brush. */
internal fun Pen.ovalBrush(cx: Float, cy: Float, rx: Float, ry: Float, b: Brush) {
    if (sil == null) d.drawOval(b, pt(cx - rx, cy - ry), sz(rx * 2f, ry * 2f))
}

/** Many short fur strokes in one draw call: [pts] holds x1,y1,x2,y2 per stroke, drawn as tiny curves. */
internal fun Pen.ticks(pts: FloatArray, color: Color, wLocal: Float) {
    if (sil != null || pts.size < 4) return
    val p = path {
        var i = 0
        while (i + 3 < pts.size) {
            val x1 = pts[i]; val y1 = pts[i + 1]; val x2 = pts[i + 2]; val y2 = pts[i + 3]
            m(x1, y1)
            q((x1 + x2) * 0.5f + (y2 - y1) * 0.22f, (y1 + y2) * 0.5f - (x2 - x1) * 0.22f, x2, y2)
            i += 4
        }
    }
    d.drawPath(p, color, style = Stroke(width = wLocal * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/** A tapered stroke (thick at the start, pointed at the end) as a filled shape. */
internal fun Pen.taper(x1: Float, y1: Float, x2: Float, y2: Float, w: Float, bend: Float, color: Color) {
    val dx = x2 - x1
    val dy = y2 - y1
    val l = len(dx, dy).coerceAtLeast(0.001f)
    val nx = -dy / l * w * 0.5f
    val ny = dx / l * w * 0.5f
    val mx = (x1 + x2) * 0.5f + (-dy / l) * bend
    val my = (y1 + y2) * 0.5f + (dx / l) * bend
    fill(path {
        m(x1 + nx, y1 + ny)
        q(mx + nx * 0.6f, my + ny * 0.6f, x2, y2)
        q(mx - nx * 0.6f, my - ny * 0.6f, x1 - nx, y1 - ny)
        z()
    }, color)
}
