package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.CatCatalog
import com.example.game.CatEntity
import com.example.game.EggEntity
import com.example.game.Progression
import com.example.game.FloorStyle
import com.example.game.RoomVariants
import com.example.game.WallStyle
import com.example.ui.components.CatPose
import com.example.ui.components.CatSprite
import com.example.ui.components.catFinish
import com.example.ui.components.EggSprite
import com.example.ui.components.YarnIcon
import com.example.ui.theme.GoldCompleted
import com.example.ui.theme.InkBlack
import com.example.ui.theme.MintRibbonInactive
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.RarityCursed
import com.example.ui.theme.VoidMagenta
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

// The room is one painted picture (672 x 1368, portrait). Everything in it is placed in picture
// coordinates (u, v in 0..1) and mapped to the screen the same way the picture is centre-cropped.

private const val IMG_W = 672f
private const val IMG_H = 1368f

/** Where the walkable floor starts (back wall) and ends (front edge), as v of the picture. */
private const val V_BACK = 0.475f
private const val V_FRONT = 0.965f

/** The four cat beds in the picture: centre of each bed. */
private val BED_U = floatArrayOf(0.498f, 0.262f, 0.740f, 0.491f)
private val BED_V = floatArrayOf(0.579f, 0.725f, 0.722f, 0.943f)

/** The storage crate painted into the back-right corner of every room. */
// the painted carrier sits at the right of the back wall; the drawn one a bit further in
private val CRATE_U = if (PAINTED_ROOMS) 0.784f else 0.600f
private val CRATE_V = if (PAINTED_ROOMS) 0.453f else 0.497f

private fun floorLeft(v: Float) = 0.07f
private fun floorRight(v: Float) = 0.93f
private fun vOf(fy: Float) = V_BACK + fy.coerceIn(0f, 1f) * (V_FRONT - V_BACK)
private fun uOf(fx: Float, v: Float) = floorLeft(v) + fx.coerceIn(0f, 1f) * (floorRight(v) - floorLeft(v))
private fun fyOf(v: Float) = ((v - V_BACK) / (V_FRONT - V_BACK)).coerceIn(0f, 1f)
private fun fxOf(u: Float, v: Float) = ((u - floorLeft(v)) / (floorRight(v) - floorLeft(v))).coerceIn(0f, 1f)

private fun inBed(u: Float, v: Float): Boolean {
    for (i in 0 until 4) {
        val a = (u - BED_U[i]) / 0.16f
        val b = (v - (BED_V[i] + 0.012f)) / 0.058f
        if (a * a + b * b < 1f) return true
    }
    return false
}

@Stable
private class FieldGeom {
    var w = 1f
    var h = 1f
    var scale = 1f
    var offX = 0f
    var offY = 0f
    /** Where cats can go to play: (u, v) in front of each playable decoration. */
    var playSpots: List<Pair<Float, Float>> = emptyList()
    /** Beds that are open and have no egg: a cat can go to sleep there and lay one. */
    var freeBeds: Set<Int> = emptySet()

    fun update(width: Float, height: Float) {
        w = width
        h = height
        scale = max(width / IMG_W, height / IMG_H)
        offX = (width - IMG_W * scale) / 2f
        offY = (height - IMG_H * scale) / 2f
    }

    fun sx(u: Float) = offX + u * IMG_W * scale
    fun sy(v: Float) = offY + v * IMG_H * scale
    fun u(x: Float) = (x - offX) / (IMG_W * scale)
    fun v(y: Float) = (y - offY) / (IMG_H * scale)

    /** Cats get a bit smaller at the back of the room and bigger at the front. */
    fun depth(v: Float) = 0.80f + 0.42f * fyOf(v)
    fun catWidthPx() = IMG_W * scale * 0.205f
}

/** One cat wandering around. Position and pose are read while drawing, so no recomposition. */
@Stable
private class Mover(u0: Float, v0: Float, seed: Int) {
    var u by mutableFloatStateOf(u0)
    var v by mutableFloatStateOf(v0)
    val pose = CatPose()
    var sortKey = v0
    var targetU = u0
    var targetV = v0
    /** 0 idle, 1 walking, 2 lying down, 3 asleep, 4 playing */
    var mode = 0
    var timer = 0.3f + (seed and 7) * 0.35f
    var dragging = false
    /** True while walking to a decoration to play with it. */
    var toPlay = false
    /** Bed this cat is heading to / sleeping in to lay an egg (-1 = none). */
    var bedSlot = -1
    var laying = false
    /** Set when the nap is over: the slot to lay an egg in. */
    var layReady = -1
    val rng = java.util.Random(seed.toLong())
}

private fun pickTarget(m: Mover, spots: List<Pair<Float, Float>>) {
    m.toPlay = false
    if (spots.isNotEmpty() && m.rng.nextFloat() < 0.4f) {
        val sp = spots[m.rng.nextInt(spots.size)]
        m.targetU = (sp.first + (m.rng.nextFloat() - 0.5f) * 0.05f).coerceIn(0.07f, 0.93f)
        m.targetV = (sp.second + (m.rng.nextFloat() - 0.5f) * 0.02f).coerceIn(V_BACK, V_FRONT)
        m.toPlay = true
        return
    }
    for (i in 0 until 10) {
        val fx = 0.03f + 0.94f * m.rng.nextFloat()
        val fy = m.rng.nextFloat()
        val v = vOf(fy)
        val u = uOf(fx, v)
        val dx = (u - m.u) * IMG_W
        val dy = (v - m.v) * IMG_H
        if (!inBed(u, v) && sqrt(dx * dx + dy * dy) < 300f) {
            m.targetU = u
            m.targetV = v
            return
        }
    }
    m.targetU = m.u
    m.targetV = m.v
}

private fun stepMover(m: Mover, dt: Float, spots: List<Pair<Float, Float>>, freeBeds: Set<Int>, claimed: Set<Int>) {
    m.pose.time += dt
    if (m.dragging) {
        m.bedSlot = -1
        m.laying = false
        return
    }
    when (m.mode) {
        1 -> {
            val dx = (m.targetU - m.u) * IMG_W
            val dy = (m.targetV - m.v) * IMG_H
            val dist = sqrt(dx * dx + dy * dy)
            if (dist < 3f) {
                m.pose.moving = false
                if (m.bedSlot >= 0) {
                    if (m.bedSlot in freeBeds) {
                        // curl up in the bed; the egg comes when the nap is over
                        m.mode = 3
                        m.laying = true
                        m.pose.rest = true
                        m.pose.sleeping = true
                        m.timer = 3f
                    } else {
                        m.bedSlot = -1
                        m.mode = 0
                        m.timer = 1f
                    }
                } else if (m.toPlay) {
                    m.mode = 4
                    m.pose.playing = true
                    m.timer = 3.5f + m.rng.nextFloat() * 3f
                    m.toPlay = false
                } else {
                    m.mode = 0
                    m.timer = 1.2f + m.rng.nextFloat() * 3.5f
                }
            } else {
                val stepLen = min(dist, 46f * dt)
                m.u += dx / dist * stepLen / IMG_W
                m.v += dy / dist * stepLen / IMG_H
                if (abs(dx) > 5f) m.pose.facing = if (dx > 0f) 1f else -1f
                m.pose.phase = (m.pose.phase + dt * 1.9f) % 1f
                m.pose.moving = true
            }
        }
        else -> {
            m.pose.moving = false
            m.timer -= dt
            if (m.timer <= 0f && m.laying) {
                m.laying = false
                m.layReady = m.bedSlot
                m.bedSlot = -1
                m.pose.rest = false
                m.pose.sleeping = false
                m.mode = 0
                m.timer = 2f
            } else if (m.timer <= 0f) {
                val r = m.rng.nextFloat()
                m.pose.rest = false
                m.pose.sleeping = false
                m.pose.playing = false
                when {
                    r < 0.55f -> {
                        val avail = freeBeds.filter { it !in claimed }
                        if (avail.isNotEmpty() && m.rng.nextFloat() < 0.6f) {
                            val slot = avail[m.rng.nextInt(avail.size)]
                            m.bedSlot = slot
                            m.toPlay = false
                            m.targetU = BED_U[slot]
                            m.targetV = BED_V[slot] + 0.015f
                        } else {
                            pickTarget(m, spots)
                        }
                        m.mode = 1
                    }
                    r < 0.78f -> {
                        m.mode = 2
                        m.pose.rest = true
                        m.timer = 4f + m.rng.nextFloat() * 5f
                    }
                    r < 0.9f -> {
                        m.mode = 3
                        m.pose.rest = true
                        m.pose.sleeping = true
                        m.timer = 6f + m.rng.nextFloat() * 6f
                    }
                    else -> {
                        m.mode = 0
                        m.timer = 1f + m.rng.nextFloat() * 2f
                    }
                }
            }
        }
    }
    m.sortKey = m.v
}

private sealed interface Hit {
    class OnDecor(val slot: Int) : Hit
    class OnCat(val cat: CatEntity, val mover: Mover) : Hit
    class OnBed(val slot: Int) : Hit
    data object OnCrate : Hit
}

/** Painted room with beds (and the eggs in them), wandering cats and seasonal weather. */
@Composable
internal fun RoomPlayfield(
    roomId: String,
    wall: WallStyle,
    floor: FloorStyle,
    decor: List<String>,
    onDecorTap: (slot: Int) -> Unit,
    cats: List<CatEntity>,
    eggs: List<EggEntity>,
    bedsOpen: Int,
    nowEpochMs: Long,
    nextLayAtMs: Long,
    soupSelectedIds: List<String>,
    breedFirstId: String?,
    storedCount: Int,
    onCrateTap: () -> Unit,
    onCatTap: (CatEntity) -> Unit,
    onCatDrop: (CatEntity, Float, Float) -> Unit,
    onCatToCarrier: (CatEntity) -> Unit,
    onCatToVoid: (CatEntity) -> Unit,
    onEggTap: (EggEntity) -> Unit,
    onRushEgg: (EggEntity) -> Unit,
    onEmptyBedTap: (slot: Int, open: Boolean) -> Unit,
    onCatLaidEgg: (catId: String, slot: Int) -> Unit = { _, _ -> },
    bedLooks: List<String> = com.example.game.BedLooks.defaults,
    crateLook: String = "orig",
    onBedLongPress: (slot: Int) -> Unit = {},
    onCrateLongPress: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val geom = remember { FieldGeom() }
    val layEgg by rememberUpdatedState(onCatLaidEgg)
    val movers = remember { HashMap<String, Mover>() }
    var orderTick by remember { mutableIntStateOf(0) }

    // movers follow the cat list: new cats appear where they were saved, gone cats are forgotten
    val alive = HashSet<String>()
    for (c in cats) {
        alive.add(c.id)
        if (movers[c.id] == null) {
            val v = vOf(c.posY.toFloat())
            movers[c.id] = Mover(uOf(c.posX.toFloat(), v), v, c.id.hashCode())
        }
    }
    movers.keys.retainAll(alive)

    // one loop moves every cat; it only touches draw-time state, so nothing recomposes per frame
    LaunchedEffect(Unit) {
        var last = 0L
        var acc = 0f
        while (true) {
            androidx.compose.runtime.withFrameNanos { now ->
                if (last != 0L) {
                    val dt = ((now - last) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    val claimed = HashSet<Int>()
                    for (m in movers.values) if (m.bedSlot >= 0) claimed.add(m.bedSlot)
                    for ((id, m) in movers) {
                        stepMover(m, dt, geom.playSpots, geom.freeBeds, claimed)
                        if (m.layReady >= 0) {
                            val slot = m.layReady
                            m.layReady = -1
                            layEgg(id, slot)
                        }
                    }
                    acc += dt
                    if (acc > 0.3f) {
                        acc = 0f
                        orderTick++
                    }
                }
                last = now
            }
        }
    }

    val room = remember(roomId) { RoomVariants.get(roomId) }
    val tapDecor by rememberUpdatedState(onDecorTap)
    val density = LocalDensity.current
    val tapCat by rememberUpdatedState(onCatTap)
    val dropCat by rememberUpdatedState(onCatDrop)
    val toCarrier by rememberUpdatedState(onCatToCarrier)
    val toVoid by rememberUpdatedState(onCatToVoid)
    var voidHot by remember { mutableStateOf(false) }
    var voidNear by remember { mutableStateOf(false) }
    val voidOpen by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (voidNear || voidHot) 1f else 0f,
        animationSpec = androidx.compose.animation.core.tween(280),
        label = "voidOpen",
    )
    val tapCrate by rememberUpdatedState(onCrateTap)
    val longCrate by rememberUpdatedState(onCrateLongPress)
    val longBed by rememberUpdatedState(onBedLongPress)
    var crateHot by remember { mutableStateOf(false) }
    val tapEgg by rememberUpdatedState(onEggTap)
    val tapBed by rememberUpdatedState(onEmptyBedTap)
    val catsNow by rememberUpdatedState(cats)
    val eggsNow by rememberUpdatedState(eggs)
    val bedsNow by rememberUpdatedState(bedsOpen)

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val wPx = with(density) { maxWidth.toPx() }
        val hPx = with(density) { maxHeight.toPx() }
        geom.update(wPx, hPx)
        geom.freeBeds = (0 until bedsOpen).filter { sl -> eggs.none { it.slotIndex == sl } }.toSet()

        // play spots: in front of each playable decoration
        geom.playSpots = remember(decor) {
            val list = ArrayList<Pair<Float, Float>>()
            for (slot in 0..1) {
                if (PAINTED_ROOMS) break
                val d = com.example.game.RoomStyles.decor(decor.getOrElse(slot) { "" })
                if (d != null && d.playable) {
                    val x = if (slot == 0) DECOR_LEFT_X else DECOR_RIGHT_X
                    list.add(Pair(x / RW + (if (slot == 0) 0.07f else -0.07f), (DECOR_FLOOR_Y + 70f) / RH))
                }
            }
            list
        }

        // the room: wall, floor, decorations, crate and the theme's own animation
        RoomLayers(
            roomId = roomId,
            fx = room.fx,
            wall = wall,
            floor = floor,
            decor = decor,
            crateX = CRATE_U * RW,
            crateY = CRATE_V * RH,
            crateHot = crateHot,
            voidHot = voidHot,
            voidOpen = voidOpen,
            crateLookId = crateLook,
            zoom = geom.scale,
            offX = geom.offX,
            offY = geom.offY,
        )

        // ------------------------------------------------------------- beds and eggs
        val eggPx = IMG_W * geom.scale * 0.115f
        val eggDp = with(density) { eggPx.toDp() }
        val bedWPx = IMG_W * geom.scale * 0.34f
        val bedHPx = bedWPx * 0.72f
        val bedWDp = with(density) { bedWPx.toDp() }
        val bedHDp = with(density) { bedHPx.toDp() }
        val firstFree = (0 until bedsOpen).firstOrNull { slot -> eggs.none { it.slotIndex == slot } }
        for (slot in 0 until 4) {
            val cx = geom.sx(BED_U[slot])
            val cy = geom.sy(BED_V[slot])
            val egg = eggs.firstOrNull { it.slotIndex == slot }
            val open = slot < bedsOpen
            Box(
                modifier = Modifier
                    .offset { IntOffset((cx - bedWPx / 2f).toInt(), (cy - bedHPx * 0.62f).toInt()) }
                    .size(bedWDp, bedHDp),
            ) {
                BedSprite(look = com.example.game.BedLooks.get(bedLooks.getOrElse(slot) { com.example.game.BedLooks.defaults[slot] }), locked = !open, modifier = Modifier.fillMaxSize())
            }
            if (egg != null) {
                val remainingMs = (egg.readyAtEpochMs - nowEpochMs).coerceAtLeast(0L)
                val totalMs = (egg.durationSeconds * 1000L).coerceAtLeast(1000L)
                val progress = (1f - remainingMs.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
                val ready = remainingMs == 0L
                Box(
                    modifier = Modifier
                        .offset { IntOffset((cx - eggPx / 2f).toInt(), (cy - eggPx * 0.95f).toInt()) }
                        .size(eggDp),
                ) {
                    EggSprite(
                        rarity = egg.rarity,
                        progress = progress,
                        ready = ready,
                        soupBoosted = egg.soupBoosted,
                        size = eggDp,
                    )
                }
            } else if (!open) {
                val lvl = Progression.bedUnlockLevels[slot]
                Column(
                    modifier = Modifier.offset { IntOffset((cx - eggPx * 0.5f).toInt(), (cy - eggPx * 0.55f).toInt()) }.size(eggDp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                ) {
                    Icon(Icons.Default.Lock, contentDescription = "Locked bed", tint = ParchmentCream, modifier = Modifier.size(20.dp))
                    Text(
                        "Lv $lvl",
                        style = MaterialTheme.typography.labelMedium.copy(color = ParchmentCream, fontWeight = FontWeight.Bold),
                    )
                }
            } else if (slot == firstFree) {
                Box(
                    modifier = Modifier
                        .offset { IntOffset((cx - eggPx * 0.9f).toInt(), (cy - eggPx * 0.3f).toInt()) }
                        .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    Text("Send a cat to bed", style = MaterialTheme.typography.labelSmall.copy(color = ParchmentCream, fontSize = 11.sp))
                }
            }
        }

        // storage crate label (the crate itself is part of the picture)
        run {
            val cx = geom.sx(CRATE_U)
            val cy = geom.sy(CRATE_V + 0.047f)
            if (crateHot) Box(
                modifier = Modifier
                    .offset { IntOffset((cx - with(density) { 46.dp.toPx() }).toInt(), cy.toInt()) }
                    .background(if (crateHot) GoldCompleted else Color(0xFF2B2B27).copy(alpha = 0.88f), RoundedCornerShape(8.dp))
                    .border(1.dp, ParchmentCream.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Text(
                    "DROP HERE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (crateHot) InkBlack else ParchmentCream, fontWeight = FontWeight.Bold, fontSize = 11.sp,
                    ),
                )
            }
        }

        // ------------------------------------------------------------------- cats
        val baseW = geom.catWidthPx()
        val baseWdp = with(density) { baseW.toDp() }
        val sorted = remember(cats, orderTick) { cats.sortedBy { movers[it.id]?.sortKey ?: 0f } }
        for (cat in sorted) {
            val mover = movers[cat.id] ?: continue
            androidx.compose.runtime.key(cat.id) {
                val selected = cat.id in soupSelectedIds || cat.id == breedFirstId
                Box(
                    modifier = Modifier
                        .size(baseWdp, baseWdp * 0.7f)
                        .graphicsLayer {
                            val d = geom.depth(mover.v) * (if (mover.pose.held) 1.1f else 1f)
                            scaleX = d
                            scaleY = d
                            transformOrigin = TransformOrigin(0.5f, 0.857f)
                            translationX = geom.sx(mover.u) - size.width / 2f
                            translationY = geom.sy(mover.v) - size.width * 0.6f - (if (mover.pose.held) size.width * 0.12f else 0f)
                        }
                        .then(
                            if (selected) {
                                Modifier.drawBehind {
                                    drawOval(
                                        VoidMagenta.copy(alpha = 0.35f),
                                        Offset(size.width * 0.1f, size.width * 0.5f),
                                        Size(size.width * 0.8f, size.width * 0.18f),
                                    )
                                    drawOval(
                                        GoldCompleted,
                                        Offset(size.width * 0.1f, size.width * 0.5f),
                                        Size(size.width * 0.8f, size.width * 0.18f),
                                        style = Stroke(width = 4f),
                                    )
                                }
                            } else {
                                Modifier
                            }
                        ),
                ) {
                    CatSprite(
                        speciesId = cat.speciesId,
                        size = baseWdp,
                        pose = mover.pose,
                        headId = cat.headPart,
                        tailId = cat.tailPart,
                        modifier = Modifier.catFinish(cat.finish),
                    )
                    if (cat.pinned) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Favorited",
                            tint = RarityCursed,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .size(14.dp)
                                .background(ParchmentCream, CircleShape)
                                .padding(1.dp),
                        )
                    }
                }
            }
        }

        // ------------------------------------------------- touch: tap, or drag a cat
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val start = down.position

                        // what did the finger land on? topmost cat first, then beds
                        var hit: Hit? = null
                        var bestKey = -1f
                        for (c in catsNow) {
                            val m = movers[c.id] ?: continue
                            val d = geom.depth(m.v)
                            val w = geom.catWidthPx() * d
                            val sx = geom.sx(m.u)
                            val sy = geom.sy(m.v)
                            val inside = start.x in (sx - w * 0.5f)..(sx + w * 0.5f) &&
                                start.y in (sy - w * 0.62f)..(sy + w * 0.12f)
                            if (inside && m.sortKey >= bestKey) {
                                bestKey = m.sortKey
                                hit = Hit.OnCat(c, m)
                            }
                        }
                        if (hit == null) {
                            for (slot in 0 until 4) {
                                val bx = geom.sx(BED_U[slot])
                                val by = geom.sy(BED_V[slot])
                                val rx = IMG_W * geom.scale * 0.16f
                                val ry = IMG_H * geom.scale * 0.05f
                                val a = (start.x - bx) / rx
                                val b = (start.y - by) / ry
                                if (a * a + b * b < 1f) hit = Hit.OnBed(slot)
                            }
                        }
                        if (hit == null) {
                            val a = (start.x - geom.sx(CRATE_U)) / (IMG_W * geom.scale * 0.13f)
                            val b = (start.y - geom.sy(CRATE_V)) / (IMG_H * geom.scale * 0.05f)
                            if (a * a + b * b < 1f) hit = Hit.OnCrate
                        }

                        if (hit == null && !PAINTED_ROOMS) {
                            for (slot in 0..2) {
                                val dx = if (slot == 0) DECOR_LEFT_X else if (slot == 1) DECOR_RIGHT_X else DECOR_WALL_X
                                val dy = if (slot == 2) DECOR_WALL_Y else DECOR_FLOOR_Y - 90f
                                val hw = if (slot == 2) 0.30f else 0.12f
                                val hh = if (slot == 2) 0.10f else 0.07f
                                if (abs(start.x - geom.sx(dx / RW)) < IMG_W * geom.scale * hw &&
                                    abs(start.y - geom.sy(dy / RH)) < IMG_H * geom.scale * hh
                                ) hit = Hit.OnDecor(slot)
                            }
                        }

                        when (val h = hit) {
                            is Hit.OnDecor -> {
                                var moved = false
                                while (true) {
                                    val ev = awaitPointerEvent()
                                    val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                                    if ((ch.position - start).getDistance() > viewConfiguration.touchSlop) moved = true
                                    if (!ch.pressed) break
                                }
                                if (!moved) tapDecor(h.slot)
                            }
                            null -> {
                                // wait for the finger to lift, nothing to do
                                while (true) {
                                    val ev = awaitPointerEvent()
                                    if (ev.changes.none { it.id == down.id && it.pressed }) break
                                }
                            }
                            is Hit.OnCrate -> {
                                when (tapOrHold(down.id, start, viewConfiguration.touchSlop, viewConfiguration.longPressTimeoutMillis)) {
                                    0 -> tapCrate()
                                    2 -> { longCrate(); waitLift(down.id) }
                                    else -> waitLift(down.id)
                                }
                            }
                            is Hit.OnBed -> {
                                when (tapOrHold(down.id, start, viewConfiguration.touchSlop, viewConfiguration.longPressTimeoutMillis)) {
                                    0 -> {
                                        val egg = eggsNow.firstOrNull { it.slotIndex == h.slot }
                                        if (egg != null) tapEgg(egg) else tapBed(h.slot, h.slot < bedsNow)
                                    }
                                    2 -> { longBed(h.slot); waitLift(down.id) }
                                    else -> waitLift(down.id)
                                }
                            }
                            is Hit.OnCat -> {
                                val m = h.mover
                                val grabX = start.x - geom.sx(m.u)
                                val grabY = start.y - geom.sy(m.v)
                                var dragging = false
                                var inZone = false
                                var inVoid = false
                                while (true) {
                                    val ev = awaitPointerEvent()
                                    val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                                    if (!ch.pressed) break
                                    val pos = ch.position
                                    if (!dragging && (pos - start).getDistance() > viewConfiguration.touchSlop) {
                                        dragging = true
                                        m.dragging = true
                                        m.pose.held = true
                                        m.pose.moving = false
                                        m.pose.rest = false
                                        m.pose.sleeping = false
                                        m.sortKey = 2f
                                    }
                                    if (dragging) {
                                        ch.consume()
                                        m.u = geom.u(pos.x - grabX).coerceIn(0f, 1f)
                                        m.v = geom.v(pos.y - grabY).coerceIn(0.1f, 1f)
                                        if (m.v > 0.05f) m.sortKey = 2f
                                        val ca = (pos.x - geom.sx(CRATE_U)) / (IMG_W * geom.scale * 0.17f)
                                        val cb = (pos.y - geom.sy(CRATE_V - 0.02f)) / (IMG_H * geom.scale * 0.075f)
                                        val now = ca * ca + cb * cb < 1f
                                        if (now != inZone) {
                                            inZone = now
                                            crateHot = now
                                        }
                                        val va = (pos.x - geom.sx(VOID_U)) / (IMG_W * geom.scale * 0.11f)
                                        val vb = (pos.y - geom.sy(VOID_V + 0.01f)) / (IMG_H * geom.scale * 0.05f)
                                        val nowVoid = PAINTED_ROOMS && va * va + vb * vb < 1f
                                        val na = (pos.x - geom.sx(VOID_U)) / (IMG_W * geom.scale * 0.26f)
                                        val nb = (pos.y - geom.sy(VOID_V + 0.01f)) / (IMG_H * geom.scale * 0.11f)
                                        voidNear = PAINTED_ROOMS && na * na + nb * nb < 1f
                                        if (nowVoid != inVoid) {
                                            inVoid = nowVoid
                                            voidHot = nowVoid
                                        }
                                    }
                                }
                                if (dragging) {
                                    m.dragging = false
                                    m.pose.held = false
                                    crateHot = false
                                    voidHot = false
                                    voidNear = false
                                    if (inVoid) {
                                        toVoid(h.cat)
                                    } else if (inZone) {
                                        toCarrier(h.cat)
                                    } else {
                                        // put it back inside the room
                                        val v = m.v.coerceIn(V_BACK, V_FRONT)
                                        // landed on a bed: slide the cat down in front of it
                                        val bumped = if (inBed(m.u, v)) (v + 0.06f).coerceAtMost(V_FRONT) else v
                                        val u = m.u.coerceIn(floorLeft(v), floorRight(v))
                                        m.v = bumped
                                        m.u = u
                                        m.mode = 0
                                        m.timer = 1.5f
                                        dropCat(h.cat, fxOf(u, bumped), fyOf(bumped))
                                    }
                                } else {
                                    tapCat(h.cat)
                                }
                            }
                        }
                    }
                },
        )

        // ---- rush buttons sit above the touch layer so they can be pressed
        for (slot in 0 until 4) {
            val egg = eggs.firstOrNull { it.slotIndex == slot } ?: continue
            val remainingMs = (egg.readyAtEpochMs - nowEpochMs).coerceAtLeast(0L)
            val cx = geom.sx(BED_U[slot])
            val cy = geom.sy(BED_V[slot])
            Row(
                modifier = Modifier
                    .offset { IntOffset((cx - eggPx * 0.75f).toInt(), (cy + eggPx * 0.05f).toInt()) }
                    .clip(RoundedCornerShape(50))
                    .background(if (remainingMs == 0L) GoldCompleted else Color.Black.copy(alpha = 0.55f))
                    .border(1.5.dp, InkBlack, RoundedCornerShape(50))
                    .then(if (remainingMs > 0L) Modifier.clickable { onRushEgg(egg) } else Modifier)
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (remainingMs == 0L) {
                    Text("TAP!", style = MaterialTheme.typography.labelSmall.copy(color = InkBlack, fontWeight = FontWeight.Bold, fontSize = 11.sp))
                } else {
                    Text(
                        "${fmtWait(remainingMs)} ",
                        style = MaterialTheme.typography.labelSmall.copy(color = ParchmentCream, fontWeight = FontWeight.Bold, fontSize = 11.sp),
                    )
                    YarnIcon(iconSize = 14.dp)
                    Text("${1 + egg.rarity.rank}", style = MaterialTheme.typography.labelSmall.copy(color = MintRibbonInactive, fontSize = 11.sp))
                }
            }
        }
    }
}


/** 1h 05m / 12m 30s / 45s: hatch waits are mostly minutes now. */
private fun fmtWait(ms: Long): String {
    val t = (ms / 1000L) + 1L
    val h = t / 3600L
    val m = (t % 3600L) / 60L
    val sec = t % 60L
    return when {
        h > 0 -> "${h}h ${m.toString().padStart(2, '0')}m"
        m > 0 -> "${m}m ${sec.toString().padStart(2, '0')}s"
        else -> "${sec}s"
    }
}

/** Finger down on something: 0 = quick tap, 1 = finger moved away, 2 = held long enough. */
private suspend fun androidx.compose.ui.input.pointer.AwaitPointerEventScope.tapOrHold(
    id: androidx.compose.ui.input.pointer.PointerId,
    start: androidx.compose.ui.geometry.Offset,
    slop: Float,
    holdMs: Long,
): Int {
    val r = withTimeoutOrNull(holdMs) {
        while (true) {
            val ev = awaitPointerEvent()
            val ch = ev.changes.firstOrNull { it.id == id } ?: return@withTimeoutOrNull 1
            if ((ch.position - start).getDistance() > slop) return@withTimeoutOrNull 1
            if (!ch.pressed) return@withTimeoutOrNull 0
        }
        @Suppress("UNREACHABLE_CODE")
        1
    }
    return r ?: 2
}

private suspend fun androidx.compose.ui.input.pointer.AwaitPointerEventScope.waitLift(id: androidx.compose.ui.input.pointer.PointerId) {
    while (true) {
        val ev = awaitPointerEvent()
        val ch = ev.changes.firstOrNull { it.id == id } ?: break
        if (!ch.pressed) break
    }
}
