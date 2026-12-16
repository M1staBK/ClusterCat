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
    /** The wall and floor this theme uses (see [RoomStyles]). */
    val wallId: String = "plaster",
    val floorId: String = "oak",
    /** Which animation is exclusive to this theme (see RoomEffects). */
    val fx: String = "none",
    /** Decorations put in empty spots when the theme is chosen: left, right, wall. */
    val decor: List<String> = listOf("", "", ""),
)

/** The same room painted in different colours. Backgrounds live in res/drawable-nodpi/room_<id>.jpg. */
object RoomVariants {
    const val DEFAULT_ID = "attic"

    val all: List<RoomVariant> = listOf(
        RoomVariant("attic", "Broken Attic", 0L, "Torn wallpaper, cracked boards and plenty of dust.",
            wallId = "torn", floorId = "broken", fx = "dust"),
        RoomVariant("sage", "Sage Nook", 150L, "Soft greens, warm wood and drifting pollen.",
            wallId = "sage", floorId = "oak", fx = "pollen", decor = listOf("plant", "yarnbasket", "window")),
        RoomVariant("peach", "Peach Parlour", 150L, "Sunny stripes, tiles and floating soap bubbles.",
            wallId = "peach", floorId = "checker", fx = "bubbles", decor = listOf("scratch", "lamp", "frame")),
        RoomVariant("cafe", "Cat Cafe", 400L, "Paper walls, tatami and a big slow ceiling fan.",
            wallId = "shoji", floorId = "tatami", fx = "lanterns", decor = listOf("bookshelf", "plant", "fan")),
        RoomVariant("ocean", "Ocean Den", 300L, "Cool tiles, bubbles and rippling light.",
            wallId = "ocean", floorId = "teal", fx = "caustics", decor = listOf("tank", "box", "clock")),
        RoomVariant("sunset", "Sunset Loft", 300L, "Burnt orange evenings with slow sun rays.",
            wallId = "stucco", floorId = "terracotta", fx = "rays", decor = listOf("lamp", "cattree", "window")),
        RoomVariant("night", "Midnight Lair", 500L, "Stars, a shooting star and fireflies.",
            wallId = "starry", floorId = "dark", fx = "stars", decor = listOf("lamp", "bookshelf", "window")),
        RoomVariant("neon", "Meow Arcade", 12L, "Glowing neon, a flickering sign and a circuit floor.",
            premium = true, wallId = "grid", floorId = "circuit", fx = "neon", decor = listOf("arcade", "jukebox", "neonsign")),
        RoomVariant("winter", "Frosty Flat", 0L, "Icy walls and twinkling frost.",
            SeasonWindow("Winter (Dec - Feb)", 12, 1, 2, 28, "twinkle"),
            wallId = "ice", floorId = "frost", fx = "frost", decor = listOf("lamp", "yarnbasket", "window")),
        RoomVariant("spring", "Blossom Room", 0L, "Pink dots and floating petals.",
            SeasonWindow("Spring (Mar - May)", 3, 1, 5, 31, "petals"),
            wallId = "blossom", floorId = "moss", fx = "petals", decor = listOf("plant", "scratch", "window")),
        RoomVariant("summer", "Sunny Studio", 0L, "Golden light and fireflies.",
            SeasonWindow("Summer (Jun - Aug)", 6, 1, 8, 31, "sparkles"),
            wallId = "bead", floorId = "sand", fx = "fireflies", decor = listOf("tank", "plant", "window")),
        RoomVariant("autumn", "Maple Lodge", 0L, "Falling leaves and rust tones.",
            SeasonWindow("Autumn (Sep - Nov)", 9, 1, 11, 30, "leaves"),
            wallId = "maple", floorId = "dark", fx = "leaves", decor = listOf("bookshelf", "lamp", "clock")),
        RoomVariant("halloween", "Spooky Attic", 0L, "Bats, cobwebs and flickering candlelight.",
            SeasonWindow("Halloween (Oct 15 - Nov 2)", 10, 15, 11, 2, "bats"),
            wallId = "spooky", floorId = "broken", fx = "bats", decor = listOf("box", "lamp", "frame")),
        RoomVariant("christmas", "Festive Flat", 0L, "Holly stripes and twinkling lights.",
            SeasonWindow("Christmas (Dec 10 - Dec 31)", 12, 10, 12, 31, "lights"),
            wallId = "holly", floorId = "cream", fx = "xmas", decor = listOf("cattree", "yarnbasket", "lights")),
        RoomVariant("valentine", "Lovebird Loft", 0L, "Hearts everywhere.",
            SeasonWindow("Valentine (Feb 1 - Feb 16)", 2, 1, 2, 16, "hearts"),
            wallId = "hearts", floorId = "cream", fx = "hearts", decor = listOf("yarnbasket", "lamp", "frame")),
    )

    fun get(id: String): RoomVariant = all.firstOrNull { it.id == id } ?: all.first()

    fun isUnlocked(v: RoomVariant, p: PlayerProfile): Boolean =
        (v.cost == 0L && v.season == null) || v.id in p.unlockedRooms

    /** Seasonal rooms whose season is on right now. */
    fun inSeasonNow(cal: Calendar = Calendar.getInstance()): List<RoomVariant> =
        all.filter { it.season?.containsNow(cal) == true }
}
