package com.example.game

import kotlin.math.floor
import kotlin.math.sqrt

/** Account level: grows with every egg you hatch and every new cat you discover. */
object Progression {
    const val BED_COUNT = 4

    /** Account level needed for each of the four beds (the first is free from the start). */
    val bedUnlockLevels: IntArray = intArrayOf(1, 2, 4, 7)

    /** How many cats the storage crate can hold. */
    const val CARRIER_CAPACITY = 5

    fun xp(p: PlayerProfile): Int =
        p.totalHatched + 2 * (p.discoveredCatIds.size + p.discoveredHoloIds.size + p.discoveredGildedIds.size)

    fun level(p: PlayerProfile): Int = levelForXp(xp(p))

    fun levelForXp(xp: Int): Int = 1 + floor(sqrt(xp.coerceAtLeast(0) / 3.0)).toInt()

    fun xpForLevel(level: Int): Int {
        val l = (level - 1).coerceAtLeast(0)
        return 3 * l * l
    }

    /** 0..1 progress towards the next level. */
    fun progress(p: PlayerProfile): Float {
        val xp = xp(p)
        val l = levelForXp(xp)
        val a = xpForLevel(l)
        val b = xpForLevel(l + 1)
        return ((xp - a).toFloat() / (b - a).coerceAtLeast(1)).coerceIn(0f, 1f)
    }

    fun bedsUnlocked(level: Int): Int = bedUnlockLevels.count { it <= level }.coerceIn(1, BED_COUNT)
}
