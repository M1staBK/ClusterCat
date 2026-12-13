package com.example.game

/** Everything you can put in your lobby room. cost == 0 means unlocked from the start. */
enum class WallStyle { PLAIN, STRIPES, DOTS, BRICKS, STARS, PANELS }
enum class FloorStyle { PLANKS, TILES, CHECKER, CARPET, GRASS }
enum class DecorSlot(val label: String) {
    WINDOW("Window"),
    WALL("Wall"),
    LEFT("Left corner"),
    RIGHT("Right corner"),
    RUG("Rug"),
}

data class WallDef(val id: String, val name: String, val styleKind: WallStyle, val colorA: Long, val colorB: Long, val cost: Long)
data class FloorDef(val id: String, val name: String, val styleKind: FloorStyle, val colorA: Long, val colorB: Long, val cost: Long)
data class DecorDef(val id: String, val name: String, val slot: DecorSlot, val cost: Long)
data class RoomPresetDef(
    val id: String,
    val name: String,
    val description: String,
    val wallId: String,
    val floorId: String,
    val decorIds: List<String>,
    val cost: Long,
)

object RoomCatalog {
    val walls: List<WallDef> = listOf(
        WallDef("wall_cream", "Cream Stripes", WallStyle.STRIPES, 0xFFF4E6C8, 0xFFEBD7AE, 0),
        WallDef("wall_sage", "Sage Plain", WallStyle.PLAIN, 0xFFBFD8B8, 0xFFA9C7A1, 0),
        WallDef("wall_peach", "Peachy Dots", WallStyle.DOTS, 0xFFF7D2C0, 0xFFEFB59B, 60),
        WallDef("wall_brick", "Cozy Brick", WallStyle.BRICKS, 0xFFC97B63, 0xFFA85F4A, 80),
        WallDef("wall_sky", "Sky Panels", WallStyle.PANELS, 0xFFBFDDF2, 0xFFA3C8E6, 100),
        WallDef("wall_night", "Starry Night", WallStyle.STARS, 0xFF2D3470, 0xFF1F2554, 160),
        WallDef("wall_lilac", "Lilac Stripes", WallStyle.STRIPES, 0xFFDCCBF2, 0xFFC9B3E8, 120),
    )

    val floors: List<FloorDef> = listOf(
        FloorDef("floor_wood", "Warm Planks", FloorStyle.PLANKS, 0xFFC99A62, 0xFFB5844F, 0),
        FloorDef("floor_tiles", "Blue Tiles", FloorStyle.TILES, 0xFF9CC7D8, 0xFF86B5C8, 40),
        FloorDef("floor_checker", "Kitchen Checker", FloorStyle.CHECKER, 0xFFF4F1E8, 0xFF3C4A57, 70),
        FloorDef("floor_carpet", "Plum Carpet", FloorStyle.CARPET, 0xFF8E5F9E, 0xFF7B4E8B, 90),
        FloorDef("floor_grass", "Indoor Meadow", FloorStyle.GRASS, 0xFF7DBE6B, 0xFF6AAA58, 110),
        FloorDef("floor_dark", "Dark Planks", FloorStyle.PLANKS, 0xFF6B4A35, 0xFF5A3C2A, 100),
    )

    val decor: List<DecorDef> = listOf(
        DecorDef("window_day", "Sunny Window", DecorSlot.WINDOW, 0),
        DecorDef("window_sunset", "Sunset Window", DecorSlot.WINDOW, 50),
        DecorDef("window_night", "Moonlit Window", DecorSlot.WINDOW, 50),
        DecorDef("poster_paw", "Paw Poster", DecorSlot.WALL, 30),
        DecorDef("string_lights", "String Lights", DecorSlot.WALL, 70),
        DecorDef("wall_clock", "Fish Clock", DecorSlot.WALL, 45),
        DecorDef("plant_pot", "Potted Plant", DecorSlot.LEFT, 35),
        DecorDef("floor_lamp", "Floor Lamp", DecorSlot.LEFT, 60),
        DecorDef("cat_tree", "Cat Tree", DecorSlot.RIGHT, 90),
        DecorDef("fish_tank", "Fish Tank", DecorSlot.RIGHT, 110),
        DecorDef("rug_round", "Round Rug", DecorSlot.RUG, 0),
        DecorDef("rug_paw", "Paw Rug", DecorSlot.RUG, 40),
        DecorDef("rug_stripes", "Striped Rug", DecorSlot.RUG, 40),
    )

    val presets: List<RoomPresetDef> = listOf(
        RoomPresetDef("theme_cafe", "Cozy Cat Café", "Warm timber, soft lights and a leafy corner.", "wall_sage", "floor_wood", listOf("window_sunset", "string_lights", "plant_pot", "cat_tree", "rug_paw"), 220),
        RoomPresetDef("theme_arcade", "Neon Meow Arcade", "Midnight walls, cool tiles and electric colour.", "wall_night", "floor_tiles", listOf("window_night", "string_lights", "poster_paw", "fish_tank", "rug_stripes"), 300),
        RoomPresetDef("theme_fixup", "Fixer-Upper Den", "A shabby lilac room ready for a makeover.", "wall_lilac", "floor_wood", listOf("window_day", "plant_pot", "rug_round"), 140),
    )

    fun presetDef(id: String): RoomPresetDef? = presets.firstOrNull { it.id == id }

    fun wall(id: String): WallDef = walls.firstOrNull { it.id == id } ?: walls.first()
    fun floor(id: String): FloorDef = floors.firstOrNull { it.id == id } ?: floors.first()
    fun decorDef(id: String): DecorDef? = decor.firstOrNull { it.id == id }

    /** Cost of any room item id (wall, floor or decor); null if unknown. */
    fun costOf(id: String): Long? =
        walls.firstOrNull { it.id == id }?.cost
            ?: floors.firstOrNull { it.id == id }?.cost
            ?: decor.firstOrNull { it.id == id }?.cost
            ?: presetDef(id)?.cost

    fun isUnlocked(id: String, profile: PlayerProfile): Boolean {
        val cost = costOf(id) ?: return false
        return cost == 0L || id in profile.unlockedRoomIds
    }
}
