package com.example.game

import java.util.Calendar

/** A date window in the year, e.g. Dec 10 - Dec 31. Wraps over New Year when start > end. */
data class SeasonWindow(
    val label: String,
    val startMonth: Int,
    val startDay: Int,
    val endMonth: Int,
    val endDay: Int,
    /** What drifts through the room while it is on screen: snow, petals, sparkles, leaves, bats, hearts. */
    val particle: String,
) {
    fun contains(month: Int, day: Int): Boolean {
        val now = month * 100 + day
        val start = startMonth * 100 + startDay
        val end = endMonth * 100 + endDay
        return if (start <= end) now in start..end else (now >= start || now <= end)
    }

    fun containsNow(cal: Calendar = Calendar.getInstance()): Boolean =
        contains(cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
}

data class RoomVariant(
    val id: String,
    val name: String,
    /** Price. 0 for the free room and for seasonal rooms. Fish bones, or yarn when [premium]. */
    val cost: Long,
    val blurb: String,
    /** Seasonal rooms unlock by playing while the season is on, and then stay yours. */
    val season: SeasonWindow? = null,
    /** Costs yarn (the premium currency) instead of fish bones. */
    val premium: Boolean = false,
)

/** The same room painted in different colours. Backgrounds live in res/drawable-nodpi/room_<id>.jpg. */
object RoomVariants {
    const val DEFAULT_ID = "attic"

    val all: List<RoomVariant> = listOf(
        RoomVariant("attic", "Lavender Attic", 0L, "The original cosy wreck."),
        RoomVariant("sage", "Sage Nook", 150L, "Soft greens and warm wood."),
        RoomVariant("peach", "Peach Parlour", 150L, "Sunny and sweet."),
        RoomVariant("cafe", "Cat Cafe", 400L, "Tatami mats, paper lanterns and a slow ceiling fan."),
        RoomVariant("ocean", "Ocean Den", 300L, "Cool blue and calm."),
        RoomVariant("sunset", "Sunset Loft", 300L, "Burnt orange evenings."),
        RoomVariant("night", "Midnight Lair", 500L, "For cats that own the night."),
        RoomVariant("neon", "Meow Arcade", 12L, "Glowing neon, arcade cabinets and a flickering sign.", premium = true),
        RoomVariant("winter", "Frosty Flat", 0L, "Icy walls and drifting snow.",
            SeasonWindow("Winter (Dec - Feb)", 12, 1, 2, 28, "snow")),
        RoomVariant("spring", "Blossom Room", 0L, "Pink walls and floating petals.",
            SeasonWindow("Spring (Mar - May)", 3, 1, 5, 31, "petals")),
        RoomVariant("summer", "Sunny Studio", 0L, "Golden light and fireflies.",
            SeasonWindow("Summer (Jun - Aug)", 6, 1, 8, 31, "sparkles")),
        RoomVariant("autumn", "Maple Lodge", 0L, "Falling leaves and rust tones.",
            SeasonWindow("Autumn (Sep - Nov)", 9, 1, 11, 30, "leaves")),
        RoomVariant("halloween", "Spooky Attic", 0L, "Bats in the rafters.",
            SeasonWindow("Halloween (Oct 15 - Nov 2)", 10, 15, 11, 2, "bats")),
        RoomVariant("christmas", "Festive Flat", 0L, "Holly red and snowy.",
            SeasonWindow("Christmas (Dec 10 - Dec 31)", 12, 10, 12, 31, "snow")),
        RoomVariant("valentine", "Lovebird Loft", 0L, "Hearts everywhere.",
            SeasonWindow("Valentine (Feb 1 - Feb 16)", 2, 1, 2, 16, "hearts")),
    )

    fun get(id: String): RoomVariant = all.firstOrNull { it.id == id } ?: all.first()

    fun isUnlocked(v: RoomVariant, p: PlayerProfile): Boolean =
        (v.cost == 0L && v.season == null) || v.id in p.unlockedRooms

    /** Seasonal rooms whose season is on right now. */
    fun inSeasonNow(cal: Calendar = Calendar.getInstance()): List<RoomVariant> =
        all.filter { it.season?.containsNow(cal) == true }
}
