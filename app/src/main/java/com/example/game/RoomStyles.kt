package com.example.game

/** How a wall is drawn. The colours of each [WallStyle] decide the rest. */
enum class WallKind { TORN, PLASTER, STRIPES, BRICK, PANEL, SHOJI, GRID, TILE, STARRY, DOTS, BEAD, HEARTS }

enum class FloorKind { BROKEN, PLANKS, TATAMI, CHECKER, CARPET, CONCRETE, CIRCUIT, SAND, MOSS }

/** A wall you can pick on its own. [cost] is fish bones, or yarn when [premium]. */
data class WallStyle(
    val id: String,
    val name: String,
    val kind: WallKind,
    val c1: Long,
    val c2: Long,
    val cost: Long,
    val premium: Boolean = false,
)

data class FloorStyle(
    val id: String,
    val name: String,
    val kind: FloorKind,
    val c1: Long,
    val c2: Long,
    val cost: Long,
    val premium: Boolean = false,
)

enum class DecorSlot { LEFT, RIGHT, WALL }

/**
 * A decoration for one of the three spots in a room (left and right on the floor, and one on the
 * wall). Every decoration works in every room. [bonusPct] makes eggs hatch faster, and three
 * decorations from the same [set] add a set bonus.
 */
data class DecorDef(
    val id: String,
    val name: String,
    val onWall: Boolean,
    val set: String,
    val cost: Long,
    val premium: Boolean,
    val bonusPct: Int,
    val blurb: String,
    /** Cats walk over to it now and then and play. */
    val playable: Boolean = false,
)

object RoomStyles {
    const val SET_BONUS_PCT = 8
    const val MAX_BONUS_PCT = 30

    val walls: List<WallStyle> = listOf(
        WallStyle("torn", "Torn Wallpaper", WallKind.TORN, 0xFF7B6A86L, 0xFF4A4350L, 0L),
        WallStyle("plaster", "Cream Plaster", WallKind.PLASTER, 0xFFEADFC8L, 0xFFD2C3A4L, 0L),
        WallStyle("sage", "Sage Stripes", WallKind.STRIPES, 0xFFA6BF9FL, 0xFF8FAE88L, 60L),
        WallStyle("peach", "Peach Stripes", WallKind.STRIPES, 0xFFF6CDB0L, 0xFFEBB18CL, 60L),
        WallStyle("brick", "Red Brick", WallKind.BRICK, 0xFFB35A44L, 0xFF8A3F30L, 120L),
        WallStyle("panel", "Wood Panels", WallKind.PANEL, 0xFFA97B4FL, 0xFF84582FL, 120L),
        WallStyle("shoji", "Paper Shoji", WallKind.SHOJI, 0xFFF0E7CFL, 0xFF6B4A2BL, 200L),
        WallStyle("grid", "Neon Grid", WallKind.GRID, 0xFF150F30L, 0xFFFF2E93L, 8L, premium = true),
        WallStyle("mint", "Mint Tiles", WallKind.TILE, 0xFFC4E6D8L, 0xFF9FD0BFL, 100L),
        WallStyle("ocean", "Ocean Tiles", WallKind.TILE, 0xFF92CBE8L, 0xFF5FA9D1L, 120L),
        WallStyle("stucco", "Sunset Stucco", WallKind.PLASTER, 0xFFF2A468L, 0xFFD9784AL, 100L),
        WallStyle("starry", "Starry Night", WallKind.STARRY, 0xFF1C2447L, 0xFF33407AL, 200L),
        WallStyle("bead", "Sunny Beadboard", WallKind.BEAD, 0xFFF3D978L, 0xFFDDBB4AL, 100L),
        WallStyle("blossom", "Blossom Dots", WallKind.DOTS, 0xFFF8CFDCL, 0xFFE58FADL, 120L),
        WallStyle("maple", "Maple Panels", WallKind.PANEL, 0xFFC56C2EL, 0xFF93481CL, 120L),
        WallStyle("hearts", "Heart Wallpaper", WallKind.HEARTS, 0xFFF6B0C6L, 0xFFE0607FL, 150L),
        WallStyle("holly", "Holly Stripes", WallKind.STRIPES, 0xFFB5322FL, 0xFF2E6B47L, 150L),
        WallStyle("ice", "Ice Panels", WallKind.PANEL, 0xFFC3E6F3L, 0xFF8FC3DDL, 150L),
        WallStyle("spooky", "Spooky Purple", WallKind.STRIPES, 0xFF3E2C5CL, 0xFF2B1D42L, 150L),
    )

    val floors: List<FloorStyle> = listOf(
        FloorStyle("broken", "Broken Boards", FloorKind.BROKEN, 0xFF6E5A48L, 0xFF3F3328L, 0L),
        FloorStyle("oak", "Oak Planks", FloorKind.PLANKS, 0xFFC9965FL, 0xFFA87843L, 0L),
        FloorStyle("tatami", "Tatami Mats", FloorKind.TATAMI, 0xFFB9C77FL, 0xFF8EA05AL, 150L),
        FloorStyle("checker", "Checker Tile", FloorKind.CHECKER, 0xFFF2E9D8L, 0xFFA59580L, 100L),
        FloorStyle("carpet", "Rose Carpet", FloorKind.CARPET, 0xFFC98A9BL, 0xFFB2748AL, 100L),
        FloorStyle("concrete", "Concrete", FloorKind.CONCRETE, 0xFF8D8D92L, 0xFF6E6E74L, 60L),
        FloorStyle("circuit", "Circuit Floor", FloorKind.CIRCUIT, 0xFF15122BL, 0xFF3DE1FFL, 8L, premium = true),
        FloorStyle("sand", "Beach Sand", FloorKind.SAND, 0xFFE8D29BL, 0xFFD3B97AL, 100L),
        FloorStyle("moss", "Mossy Turf", FloorKind.MOSS, 0xFF6FA86AL, 0xFF4F8A52L, 120L),
        FloorStyle("teal", "Teal Carpet", FloorKind.CARPET, 0xFF4FA6A6L, 0xFF3C8C8CL, 100L),
        FloorStyle("terracotta", "Terracotta", FloorKind.CHECKER, 0xFFD58B5CL, 0xFFB96F44L, 120L),
        FloorStyle("dark", "Dark Boards", FloorKind.PLANKS, 0xFF4A3A34L, 0xFF372B27L, 120L),
        FloorStyle("frost", "Frosted Planks", FloorKind.PLANKS, 0xFFDCE8EEL, 0xFFB8CBD6L, 120L),
        FloorStyle("cream", "Cream Carpet", FloorKind.CARPET, 0xFFF2E6D8L, 0xFFE4D3BEL, 100L),
    )

    val decor: List<DecorDef> = listOf(
        DecorDef("box", "Cardboard Fort", false, "cozy", 0L, false, 2, "Every cat loves a box.", playable = true),
        DecorDef("lamp", "Floor Lamp", false, "cozy", 0L, false, 2, "A warm little light."),
        DecorDef("yarnbasket", "Yarn Basket", false, "cozy", 120L, false, 3, "Soft balls to bat around.", playable = true),
        DecorDef("scratch", "Scratching Post", false, "cozy", 150L, false, 3, "Claws out!", playable = true),
        DecorDef("cattree", "Cat Tree", false, "cozy", 300L, false, 5, "Three floors of fun.", playable = true),
        DecorDef("arcade", "Arcade Cabinet", false, "arcade", 300L, false, 5, "Insert fish bone to play."),
        DecorDef("jukebox", "Jukebox", false, "arcade", 250L, false, 4, "Glows to the beat."),
        DecorDef("tank", "Fish Tank", false, "nature", 250L, false, 4, "Cat TV.", playable = true),
        DecorDef("plant", "Potted Plant", false, "nature", 100L, false, 3, "Leafy and chewable."),
        DecorDef("bookshelf", "Bookshelf", false, "study", 150L, false, 3, "Stories about mice."),
        DecorDef("fan", "Ceiling Fan", true, "cozy", 200L, false, 5, "Turns slowly."),
        DecorDef("window", "Window", true, "nature", 0L, false, 3, "Shows the weather outside."),
        DecorDef("frame", "Paw Frame", true, "study", 0L, false, 2, "A portrait of a very good cat."),
        DecorDef("clock", "Wall Clock", true, "study", 80L, false, 3, "Tick tock, nap o'clock."),
        DecorDef("lights", "String Lights", true, "cozy", 120L, false, 3, "Twinkles all day."),
        DecorDef("neonsign", "Neon Sign", true, "arcade", 6L, true, 4, "MEOW in glowing tubes."),
    )

    private val wallsById = walls.associateBy { it.id }
    private val floorsById = floors.associateBy { it.id }
    private val decorById = decor.associateBy { it.id }

    fun wall(id: String): WallStyle? = wallsById[id]
    fun floor(id: String): FloorStyle? = floorsById[id]
    fun decor(id: String): DecorDef? = decorById[id]

    /** Keys used in [PlayerProfile.unlockedRooms] for things bought one by one. */
    fun wallKey(id: String) = "wall:$id"
    fun floorKey(id: String) = "floor:$id"
    fun decorKey(id: String) = "deco:$id"

    fun ownsWall(s: WallStyle, p: PlayerProfile) = s.cost == 0L || wallKey(s.id) in p.unlockedRooms
    fun ownsFloor(s: FloorStyle, p: PlayerProfile) = s.cost == 0L || floorKey(s.id) in p.unlockedRooms
    fun ownsDecor(d: DecorDef, p: PlayerProfile) = d.cost == 0L || decorKey(d.id) in p.unlockedRooms

    /** The wall in use: the player's pick, else the one that belongs to the room theme. */
    fun activeWall(p: PlayerProfile): WallStyle =
        wallsById[p.wallId] ?: wallsById[RoomVariants.get(p.roomId).wallId] ?: walls.first()

    fun activeFloor(p: PlayerProfile): FloorStyle =
        floorsById[p.floorId] ?: floorsById[RoomVariants.get(p.roomId).floorId] ?: floors.first()

    /** Total hatch-time reduction in percent from the three decorations in the room. */
    fun hatchBonusPct(decorIds: List<String>): Int {
        val items = decorIds.mapNotNull { decorById[it] }
        if (items.isEmpty()) return 0
        var pct = items.sumOf { it.bonusPct }
        if (items.size == 3 && items.map { it.set }.distinct().size == 1) pct += SET_BONUS_PCT
        return pct.coerceAtMost(MAX_BONUS_PCT)
    }

    fun setBonusActive(decorIds: List<String>): Boolean {
        val items = decorIds.mapNotNull { decorById[it] }
        return items.size == 3 && items.map { it.set }.distinct().size == 1
    }
}
