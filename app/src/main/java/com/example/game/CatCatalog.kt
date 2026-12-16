package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.RarityCommon
import com.example.ui.theme.RarityCursed
import com.example.ui.theme.RarityEpic
import com.example.ui.theme.RarityLegendary
import com.example.ui.theme.RarityRare
import com.example.ui.theme.RarityUncommon
import kotlin.random.Random

enum class MutationRarity(
    val label: String,
    val color: Color,
    val whiskerReward: Long,
    val rank: Int,
    /** Relative chance of an egg rolling this rarity. */
    val weight: Int,
    val hatchSeconds: Long,
) {
    COMMON("Common", RarityCommon, 15L, 0, 34, 20L),
    UNCOMMON("Uncommon", RarityUncommon, 30L, 1, 26, 45L),
    RARE("Rare", RarityRare, 65L, 2, 14, 120L),
    EPIC("Epic", RarityEpic, 140L, 3, 7, 300L),
    LEGENDARY("Legendary", RarityLegendary, 300L, 4, 3, 600L),
    CURSED("Cursed", RarityCursed, 450L, 5, 2, 900L);

    companion object {
        fun fromRaw(raw: String): MutationRarity =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: COMMON
    }
}

enum class CoatPattern { SOLID, TABBY, TUXEDO, CALICO, POINTS, SPOTS }

/** Fur colors. Head, body and tail of one cat always share the same coat so they match. */
data class CoatDef(
    val id: String,
    val baseHex: Long,
    val lightHex: Long,
    val darkHex: Long,
    val spotHex: Long,
    val eyeHex: Long,
    val pattern: CoatPattern,
)

/** One drawn piece (hat / outfit / tail). [kind] picks the drawing, the colors tint it. */
data class PartLook(val kind: String, val primaryHex: Long, val accentHex: Long)

data class CatDef(
    val id: String,
    val name: String,
    val setId: String,
    val rarity: MutationRarity,
    val coatId: String,
    val head: PartLook,
    val body: PartLook,
    val tail: PartLook,
    val flavor: String,
)

/** A genre set (Pirates, Horrors, ...). Find every cat in it to complete the set. */
data class CatSetDef(
    val id: String,
    val name: String,
    val subtitle: String,
    val rewardYarn: Long,
    val signatureCatId: String,
    val catIds: List<String>,
)

data class DailyRewardDef(
    val day: Int,
    val label: String,
    val whiskers: Long,
    val yarn: Long,
    val grantsMysteryEgg: Boolean = false,
)

object CatCatalog {

    // ------------------------------------------------------------------ coats

    private fun coat(id: String, base: Long, light: Long, dark: Long, spot: Long, eye: Long, pattern: CoatPattern) =
        CoatDef(id, base, light, dark, spot, eye, pattern)

    val coats: List<CoatDef> = listOf(
        coat("cream_tabby", 0xFFF3D5A5, 0xFFFFF1D6, 0xFFD99B52, 0xFFE8B66F, 0xFF7BC96F, CoatPattern.TABBY),
        coat("ginger", 0xFFF0A15A, 0xFFFFDDB4, 0xFFC8691F, 0xFFE58A3C, 0xFFE8B02C, CoatPattern.TABBY),
        coat("grey_tabby", 0xFFA9B0BA, 0xFFE4E8EE, 0xFF6C7480, 0xFF8C94A0, 0xFFE8D24A, CoatPattern.TABBY),
        coat("black", 0xFF3A3A46, 0xFF585866, 0xFF1F1F28, 0xFF2C2C36, 0xFFF2C94C, CoatPattern.SOLID),
        coat("white", 0xFFF7F4EE, 0xFFFFFFFF, 0xFFD5CEC0, 0xFFE9E3D6, 0xFF5BB5E8, CoatPattern.SOLID),
        coat("tuxedo", 0xFF2E2E3A, 0xFFF7F4EE, 0xFF1C1C26, 0xFF3A3A48, 0xFF7BD389, CoatPattern.TUXEDO),
        coat("calico", 0xFFF7F2E8, 0xFFFFFFFF, 0xFF3B3B44, 0xFFE58B3C, 0xFFE0A93B, CoatPattern.CALICO),
        coat("siamese", 0xFFF2E4CA, 0xFFFFF7E6, 0xFF6B4A3A, 0xFFB08968, 0xFF4FB3F0, CoatPattern.POINTS),
        coat("spotted", 0xFFEBCB93, 0xFFFFEEC8, 0xFF7A4E2B, 0xFFC99A5B, 0xFF6FC26A, CoatPattern.SPOTS),
        coat("blue_grey", 0xFF8FA3B8, 0xFFCBD7E4, 0xFF5D6F86, 0xFF7B8EA5, 0xFFF0A23C, CoatPattern.SOLID),
        coat("chocolate", 0xFF7D5236, 0xFFA97A5B, 0xFF4B2E1C, 0xFF63402A, 0xFFE9A83A, CoatPattern.SOLID),
        coat("mint", 0xFFA8E6C3, 0xFFDDFFEA, 0xFF58B686, 0xFF7FD0A2, 0xFFFF5D73, CoatPattern.SOLID),
        coat("violet", 0xFF8E70CC, 0xFFC1AEF0, 0xFF5A3E9C, 0xFF7458B8, 0xFFFFE066, CoatPattern.SOLID),
        coat("golden", 0xFFF6C453, 0xFFFFE8A0, 0xFFD9962B, 0xFFE8AE3A, 0xFFFF7A2B, CoatPattern.TABBY),
        coat("pink", 0xFFF7B8CB, 0xFFFFE2EA, 0xFFD87A99, 0xFFEA9BB5, 0xFF9B6BE0, CoatPattern.SOLID),
        coat("cyan_chrome", 0xFF74D6F2, 0xFFCBF4FF, 0xFF2D8FB8, 0xFF4FB5DA, 0xFFFF4FD8, CoatPattern.SOLID),
        coat("midnight", 0xFF2B2F5E, 0xFF4A5088, 0xFF14173A, 0xFF3A4078, 0xFFFFD84D, CoatPattern.SOLID),
        coat("dino_green", 0xFF8FCB8C, 0xFFD6F2C8, 0xFF4C9A5B, 0xFF6FB478, 0xFFFFD23C, CoatPattern.SOLID),
        coat("sand", 0xFFE8CF98, 0xFFFFF0CC, 0xFFB98A3E, 0xFFD4AE63, 0xFF35B5C9, CoatPattern.SOLID),
    )

    private val coatsById: Map<String, CoatDef> = coats.associateBy { it.id }
    fun getCoat(id: String): CoatDef = coatsById[id] ?: coats.first()

    // ------------------------------------------------------------------- cats

    private fun look(kind: String, primary: Long = 0xFFFFFFFF, accent: Long = 0xFFFFFFFF) =
        PartLook(kind, primary, accent)

    private val NONE = look("none")

    private fun cat(
        id: String, name: String, setId: String, rarity: MutationRarity, coat: String,
        head: PartLook, body: PartLook, tail: PartLook, flavor: String,
    ) = CatDef(id, name, setId, rarity, coat, head, body, tail, flavor)

    private val C = MutationRarity.COMMON
    private val U = MutationRarity.UNCOMMON
    private val R = MutationRarity.RARE
    private val E = MutationRarity.EPIC
    private val L = MutationRarity.LEGENDARY
    private val X = MutationRarity.CURSED

    val cats: List<CatDef> = listOf(
        // ---- 1. Kitty Kitties : normal housecats ------------------------------------------
        cat("sir_biscuit", "Sir Biscuit", "kitty_kitties", C, "cream_tabby", NONE,
            look("collar", 0xFFD94F4F, 0xFFFFD166), look("plain", 0, 0xFFFFF1D6), "A perfectly normal loaf-shaped hero."),
        cat("mittens", "Mittens", "kitty_kitties", C, "tuxedo", NONE,
            look("collar", 0xFF4D96FF, 0xFFFFD166), look("curl", 0, 0xFFF7F4EE), "White socks and zero regrets."),
        cat("marmalade", "Marmalade", "kitty_kitties", C, "ginger", look("sleepy"),
            NONE, look("ring", 0, 0xFFB85C1E), "Naps in 14 sunbeams a day."),
        cat("smokey", "Smokey", "kitty_kitties", U, "grey_tabby", NONE,
            look("sweater", 0xFF7BB6A4, 0xFFE8DFCE), look("fluffy", 0, 0xFFF4F5F7), "Knitted sweater, knitted brow."),
        cat("duchess", "Duchess", "kitty_kitties", U, "white", look("bow", 0xFFF58FB0, 0xFFFFD166),
            look("collar", 0xFFF58FB0, 0xFFFFFFFF), look("fluffy", 0, 0xFFFFD9E4), "Expects to be served first."),
        cat("patches", "Patches", "kitty_kitties", U, "calico", look("sleepy"),
            look("sweater", 0xFFF2B8A0, 0xFFFFF1E0), look("curl", 0, 0xFFE58B3C), "Prime suspect in the missing-sock case."),

        // ---- 2. Neighborhood : streetwear -------------------------------------------------
        cat("alley_al", "Alley Al", "neighborhood", C, "grey_tabby", look("beanie", 0xFFC0392B, 0xFFF5E6C8),
            look("hoodie", 0xFF5B6C7A, 0xFFE8DFCE), look("stick", 0, 0xFFF5E6C8), "Rules the alley, supervised by pigeons."),
        cat("bodega_bruno", "Bodega Bruno", "neighborhood", C, "black", look("cap", 0xFF2F6FDE, 0xFFFFD54A),
            look("tee", 0xFFE8E2D2, 0xFF2F6FDE), look("ring", 0, 0xFF6A6A78), "Guards the deli salmon. Allegedly."),
        cat("skater_sue", "Skater Sue", "neighborhood", U, "cream_tabby", look("beanie", 0xFF2EC4B6, 0xFFFFE066),
            look("overalls", 0xFF3A6EA5, 0xFFF5C542), look("ribbon", 0xFFE63946, 0xFFFFD166), "Ollies over the laundry basket."),
        cat("dj_scratch", "DJ Scratch", "neighborhood", U, "tuxedo", look("headphones", 0xFF8E44AD, 0xFFF5C947),
            look("hoodie", 0xFF8E44AD, 0xFFE8DFCE), look("ribbon", 0xFF8E44AD, 0xFFF5C947), "Drops beats at 3 AM. Neighbors disagree."),
        cat("varsity_vince", "Varsity Vince", "neighborhood", R, "ginger", look("cap", 0xFF1F3A93, 0xFFF5C947),
            look("varsity", 0xFF1F3A93, 0xFFF5F5F0), look("stick", 0, 0xFF1F3A93), "Quarterback of the couch-cushion team."),
        cat("cool_cleo", "Cool Cleo", "neighborhood", R, "siamese", look("shades", 0xFF1A1816, 0xFFFF5DA2),
            look("overalls", 0xFFFF5DA2, 0xFFFFE066), look("ribbon", 0xFFFF5DA2, 0xFFFFE066), "Too cool to chase the laser."),

        // ---- 3. Cat Dimension : cyber neon ------------------------------------------------
        cat("laser_lenny", "Laser Lenny", "cat_dimension", R, "black", look("visor", 0xFF3DE0FF, 0xFFFF3DDB),
            look("neon", 0xFF3DE0FF, 0xFFFF3DDB), look("cable", 0xFF2C3550, 0xFF3DE0FF), "Tracks red dots across 14 dimensions."),
        cat("chrome_chloe", "Chrome Chloe", "cat_dimension", R, "cyan_chrome", look("visor", 0xFFFF4FD8, 0xFF3DE0FF),
            look("mech", 0xFF9FB3C8, 0xFF3DE0FF), look("bolt", 0xFF3DE0FF, 0xFFFFE066), "Liquid-cooled purr processor inside."),
        cat("pixel_pip", "Pixel Pip", "cat_dimension", E, "pink", look("antennae", 0xFFFF9ECD, 0xFF3DE0FF),
            look("neon", 0xFFFF4FD8, 0xFF3DE0FF), look("cable", 0xFF3A3A5A, 0xFFFF4FD8), "Renders at eight frames per nap."),
        cat("glitch", "Glitch", "cat_dimension", E, "violet", look("headphones", 0xFF3DE0FF, 0xFFFF4FD8),
            look("mech", 0xFF5A3E9C, 0xFFFF4FD8), look("bolt", 0xFFFF4FD8, 0xFF3DE0FF), "Teleports slightly to the left."),
        cat("neo_nyx", "Neo Nyx", "cat_dimension", L, "midnight", look("visor", 0xFFFF3DDB, 0xFF3DE0FF),
            look("neon", 0xFF8E70FF, 0xFF3DE0FF), look("bolt", 0xFF3DE0FF, 0xFFFFFFFF), "Dodges lasers. Barely."),
        cat("hologram_hana", "Hologram Hana", "cat_dimension", L, "white", look("helmet", 0xFF3DE0FF, 0xFFFFFFFF),
            look("mech", 0xFFE8F4FF, 0xFF3DE0FF), look("flame", 0xFF3DE0FF, 0xFFFFFFFF), "Half cat, half light show."),

        // ---- 4. Horrors -------------------------------------------------------------------
        cat("count_meowla", "Count Meowla", "horrors", R, "black", look("vampire", 0xFF2A1A3A, 0xFFC0392B),
            look("cloak", 0xFF5A1A2E, 0xFFC0392B), look("devil", 0, 0xFFC0392B), "Sips the last of the tuna can."),
        cat("mummy_mittens", "Mummy Mittens", "horrors", R, "white", look("mummy", 0xFFE9DFC4, 0xFFB79F6A),
            look("stitched", 0xFFE9DFC4, 0xFFB79F6A), look("bone", 0xFFE9DFC4, 0xFFB79F6A), "Unrolls the toilet paper. Ancient curse."),
        cat("frankenpurr", "Frankenpurr", "horrors", E, "mint", look("mohawk", 0xFF3A3A44, 0xFF6FD08C),
            look("stitched", 0xFF6FA88A, 0xFF3A3A44), look("bolt", 0xFFB0B8C4, 0xFFFFE066), "It's alive! It wants breakfast!"),
        cat("hexy", "Hexy", "horrors", E, "violet", look("witch", 0xFF3D2A5C, 0xFF9B5DE5),
            look("robe", 0xFF3D2A5C, 0xFF9B5DE5), look("devil", 0, 0xFF9B5DE5), "Brews hairball potions."),
        cat("deep_one", "Deep One", "horrors", E, "blue_grey", look("gills", 0xFF3E7C8C, 0xFF9BE3E0),
            look("cloak", 0xFF2E4C5A, 0xFF9BE3E0), look("fin", 0xFF3E7C8C, 0xFF9BE3E0), "Whispers about the bottom of the sea."),
        cat("skele_ton", "Skele-Ton", "horrors", X, "white", look("sleepy"),
            look("stitched", 0xFFF2EEE0, 0xFF3A3A44), look("bone", 0xFFF2EEE0, 0xFF3A3A44), "Rattles when it purrs."),

        // ---- 5. Cat Ages : fantasy --------------------------------------------------------
        cat("squire_biscuit", "Squire Pip", "cat_ages", U, "cream_tabby", look("headband", 0xFFC0392B, 0xFFF5C947),
            look("vest", 0xFF8D6E4B, 0xFFF5C947), look("ring", 0, 0xFF8D6E4B), "Still learning which end of the sword is up."),
        cat("bard_brie", "Bard Brie", "cat_ages", U, "white", look("beret", 0xFFC0392B, 0xFFF5C947),
            look("vest", 0xFF2E86AB, 0xFFF5C947), look("ribbon", 0xFFC0392B, 0xFFF5C947), "Sings ballads about tuna."),
        cat("sir_pounce", "Sir Pounce-a-lot", "cat_ages", R, "grey_tabby", look("helmet", 0xFFB8C0CC, 0xFFC0392B),
            look("armor", 0xFFB8C0CC, 0xFFC0392B), look("stick", 0, 0xFFC0392B), "Knight of the Round Scratching Post."),
        cat("merlin_meow", "Merlin Meow", "cat_ages", R, "blue_grey", look("wizard", 0xFF5A3E9B, 0xFFF7D060),
            look("robe", 0xFF5A3E9B, 0xFFF7D060), look("curl", 0, 0xFFF7D060), "Specializes in summoning wet food."),
        cat("queen_whiskerina", "Queen Whiskerina", "cat_ages", E, "siamese", look("crown", 0xFFF7D060, 0xFFE0457B),
            look("royalcape", 0xFFB3243E, 0xFFF7D060), look("fluffy", 0, 0xFFF7D060), "Rules with an iron paw."),
        cat("king_fluffernutter", "King Fluffernutter", "cat_ages", E, "ginger", look("crown", 0xFFF7D060, 0xFF3A8DDE),
            look("royalcape", 0xFF3A5BA9, 0xFFF7D060), look("fluffy", 0, 0xFFF7D060), "Royal decree: more treats."),

        // ---- 6. Pirates vs Ninjas ---------------------------------------------------------
        cat("peg_paw_pete", "Peg-Paw Pete", "pirates_ninjas", U, "chocolate", look("bandana", 0xFFC0392B, 0xFFF5E6C8),
            look("vest", 0xFF6B4A2E, 0xFFF1C40F), look("ring", 0, 0xFFC0392B), "Lost a paw to a very angry crab."),
        cat("bosun_bubbles", "Bosun Bubbles", "pirates_ninjas", U, "white", look("bandana", 0xFF2E86AB, 0xFFFFFFFF),
            look("stripes", 0xFFF4F1E8, 0xFF2E4C8F), look("ring", 0, 0xFF2E4C8F), "Swabs the deck, mostly by sliding."),
        cat("captain_clawbeard", "Captain Clawbeard", "pirates_ninjas", R, "ginger", look("tricorn", 0xFF2B2B3A, 0xFFF1C40F),
            look("piratecoat", 0xFFB3243E, 0xFFF1C40F), look("curl", 0, 0xFFF1C40F), "Smuggles catnip across seven seas."),
        cat("ninja_nori", "Ninja Nori", "pirates_ninjas", R, "black", look("ninjamask", 0xFF2C3E50, 0xFFE74C3C),
            look("gi", 0xFF2C3E50, 0xFFE74C3C), look("ribbon", 0xFFE74C3C, 0xFF2C3E50), "Vanishes when the carrier opens."),
        cat("sensei_mochi", "Sensei Mochi", "pirates_ninjas", E, "white", look("headband", 0xFFE74C3C, 0xFFFFFFFF),
            look("gi", 0xFFF5F5F0, 0xFF2C3E50), look("stick", 0, 0xFFE74C3C), "Teaches the art of ignoring you."),
        cat("shadow_shiro", "Shadow Shiro", "pirates_ninjas", E, "midnight", look("ninjamask", 0xFF111827, 0xFF7C3AED),
            look("gi", 0xFF111827, 0xFF7C3AED), look("bolt", 0xFF111827, 0xFF7C3AED), "You never saw it. Nobody did."),

        // ---- 7. Wrong Species -------------------------------------------------------------
        cat("cat_o_saurus", "Cat-o-saurus", "wrong_species", E, "dino_green", look("dinohood", 0xFF6BBF59, 0xFFF2CC8F),
            look("dino", 0xFF6BBF59, 0xFFF2CC8F), look("dino", 0xFF6BBF59, 0xFFF2CC8F), "Tiny arms, maximum chaos."),
        cat("sharky", "Sharky", "wrong_species", E, "blue_grey", look("sharkhood", 0xFF8D99AE, 0xFFEDF2F4),
            look("shark", 0xFF8D99AE, 0xFFEDF2F4), look("fin", 0xFF8D99AE, 0xFFEDF2F4), "Hates bath time. Ironic."),
        cat("raptor_ruby", "Raptor Ruby", "wrong_species", E, "ginger", look("dinohood", 0xFFE76F51, 0xFFF4A261),
            look("dino", 0xFFE76F51, 0xFFF4A261), look("dino", 0xFFE76F51, 0xFFF4A261), "Hunts in packs of one."),
        cat("hammerhead_hank", "Hammerhead Hank", "wrong_species", L, "cyan_chrome", look("sharkhood", 0xFF2A9D8F, 0xFFE9F5F3),
            look("shark", 0xFF2A9D8F, 0xFFE9F5F3), look("fin", 0xFF2A9D8F, 0xFFE9F5F3), "Somehow still afraid of cucumbers."),
        cat("axolotl_ali", "Axolotl Ali", "wrong_species", L, "pink", look("gills", 0xFFFF9EBB, 0xFFFF5D8F),
            look("shark", 0xFFFFB3C9, 0xFFFF5D8F), look("fin", 0xFFFF9EBB, 0xFFFF5D8F), "Frilly pink fins, zero braincells."),
        cat("mer_meow", "Mer-Meow", "wrong_species", X, "violet", look("gills", 0xFF6C5CE7, 0xFF5CE1CE),
            look("shark", 0xFF6C5CE7, 0xFF5CE1CE), look("fin", 0xFF6C5CE7, 0xFF5CE1CE), "Sings to sailors. Wants snacks."),

        // ---- 8. Myths & Legends -----------------------------------------------------------
        cat("bastet", "Bastet", "myths_legends", E, "sand", look("pharaoh", 0xFFF4D35E, 0xFF2D6A9F),
            look("royalcape", 0xFF2D6A9F, 0xFFF4D35E), look("stick", 0, 0xFFF4D35E), "Accepts offerings of salmon."),
        cat("sphinxy", "Sphinxy", "myths_legends", E, "sand", look("pharaoh", 0xFF2D6A9F, 0xFFF4D35E),
            look("robe", 0xFFF4D35E, 0xFF2D6A9F), look("curl", 0, 0xFF2D6A9F), "Asks riddles. Never answers yours."),
        cat("kitsune_kiko", "Kitsune Kiko", "myths_legends", L, "white", look("headband", 0xFFE63946, 0xFFFFFFFF),
            look("robe", 0xFFF8F4EE, 0xFFE63946), look("nine", 0, 0xFFF4A261), "Nine tails, nine times the shedding."),
        cat("nemean_leo", "Nemean Leo", "myths_legends", L, "golden", look("mane", 0xFFC8791F, 0xFFF4A261),
            look("armor", 0xFFD9962B, 0xFFF4D35E), look("fluffy", 0, 0xFFC8791F), "Impossible to scratch. Tries anyway."),
        cat("odins_ash", "Odin's Ash", "myths_legends", L, "grey_tabby", look("helmet", 0xFF9AA5B1, 0xFFF4D35E),
            look("armor", 0xFF5A6B7B, 0xFFF4D35E), look("bolt", 0xFFF4D35E, 0xFFFFFFFF), "Brings thunder and one loud meow."),
        cat("anubis", "Anubis", "myths_legends", X, "black", look("pharaoh", 0xFF1A1A24, 0xFFF4D35E),
            look("royalcape", 0xFF1A1A24, 0xFFF4D35E), look("devil", 0, 0xFFF4D35E), "Weighs your heart against a treat."),

        // ---- 9. Dark Claws ----------------------------------------------------------------
        cat("emo_eddie", "Emo Eddie", "dark_claws", U, "black", look("sleepy"),
            look("hoodie", 0xFF2B2B3A, 0xFF8E8EA8), look("ring", 0, 0xFF8E8EA8), "Hisses softly at upbeat pop songs."),
        cat("punk_penny", "Punk Penny", "dark_claws", U, "pink", look("mohawk", 0xFFFF4FD8, 0xFF3DE0FF),
            look("leather", 0xFF2A2A33, 0xFFC0C0D0), look("bolt", 0xFFFF4FD8, 0xFFFFFFFF), "Safety pins everywhere. Safety nowhere."),
        cat("goth_gus", "Goth Gus", "dark_claws", R, "blue_grey", look("shades", 0xFF111111, 0xFF8E44AD),
            look("leather", 0xFF1F1F28, 0xFF8E44AD), look("devil", 0, 0xFF8E44AD), "It's not a phase, human."),
        cat("riot_rina", "Riot Rina", "dark_claws", R, "calico", look("bandana", 0xFF2A2A33, 0xFFE63946),
            look("vest", 0xFF2A2A33, 0xFFE63946), look("ribbon", 0xFFE63946, 0xFF2A2A33), "Knocks things off shelves in protest."),
        cat("nyx_nightfang", "Nyx Nightfang", "dark_claws", R, "violet", look("headphones", 0xFF2A2A33, 0xFF9B5DE5),
            look("cloak", 0xFF1B1030, 0xFF9B5DE5), look("devil", 0, 0xFF9B5DE5), "Only comes out for midnight tuna."),
        cat("reaper_rae", "Reaper Rae", "dark_claws", E, "midnight", look("sleepy"),
            look("cloak", 0xFF0F0F1A, 0xFFE63946), look("bone", 0xFFF2EEE0, 0xFFE63946), "Collects the last of your snacks."),

        // ---- 10. Sky Paws -----------------------------------------------------------------
        cat("cloud_cadet", "Cloud Cadet", "sky_paws", U, "white", look("cap", 0xFF3A86FF, 0xFFFFD166),
            look("flightsuit", 0xFF3A86FF, 0xFFFFD166), look("ribbon", 0xFFFFD166, 0xFF3A86FF), "Still has training wheels on the jetpack."),
        cat("ace_ambrose", "Ace Ambrose", "sky_paws", R, "ginger", look("cap", 0xFF6B705C, 0xFFFFB703),
            look("flightsuit", 0xFF6B705C, 0xFFFFB703), look("stick", 0, 0xFFFFB703), "Zoomies at Mach 2."),
        cat("captain_zoomies", "Captain Zoomies", "sky_paws", R, "grey_tabby", look("helmet", 0xFFE63946, 0xFFFCA311),
            look("flightsuit", 0xFFE63946, 0xFFFCA311), look("flame", 0xFFE63946, 0xFFFCA311), "Powered by pure liquid DnB."),
        cat("astro_nova", "Astro Nova", "sky_paws", E, "white", look("helmet", 0xFFE8EEF5, 0xFF3A86FF),
            look("spacesuit", 0xFFE8EEF5, 0xFF3A86FF), look("cable", 0xFFE8EEF5, 0xFF3A86FF), "One small step for cat."),
        cat("rocket_rue", "Rocket Rue", "sky_paws", E, "pink", look("visor", 0xFFFF70A6, 0xFFFFE066),
            look("spacesuit", 0xFFFF70A6, 0xFFFFE066), look("flame", 0xFFFF70A6, 0xFFFFE066), "Countdown? She's already gone."),
        cat("orbit_otis", "Orbit Otis", "sky_paws", L, "mint", look("antennae", 0xFF7FD99B, 0xFFFFE066),
            look("spacesuit", 0xFF3A4A5E, 0xFF7FD99B), look("cable", 0xFF3A4A5E, 0xFF7FD99B), "Not from around here. Loves tuna."),

        // ---- 11. Garden Mew ---------------------------------------------------------------
        cat("sprout", "Sprout", "garden_mew", C, "cream_tabby", look("sprout", 0xFF70E000, 0xFF80B918),
            look("overalls", 0xFF6B9E3A, 0xFFF5E6C8), look("leaf", 0xFF55A630, 0xFFAACC00), "Grows one leaf per nap."),
        cat("daisy", "Daisy", "garden_mew", C, "white", look("flowercrown", 0xFFFFFFFF, 0xFFFFD166),
            look("apron", 0xFFF7E8A4, 0xFFE8A0BF), look("leaf", 0xFF70B544, 0xFFAACC00), "Smells of sunshine and fresh cream."),
        cat("farmer_fig", "Farmer Fig", "garden_mew", U, "chocolate", look("strawhat", 0xFFE3C16F, 0xFFC0392B),
            look("overalls", 0xFF3A6EA5, 0xFFE3C16F), look("ring", 0, 0xFF5A3A1A), "Plows the couch. Plants the seeds."),
        cat("chef_basil", "Chef Basil", "garden_mew", U, "calico", look("chef", 0xFFFFFFFF, 0xFFE9ECEF),
            look("chefcoat", 0xFFFFFFFF, 0xFF2A9D8F), look("leaf", 0xFF55A630, 0xFFAACC00), "Garden-to-bowl, fresh daily."),
        cat("petal", "Petal", "garden_mew", U, "pink", look("flowercrown", 0xFFFF8FB1, 0xFFFFD166),
            look("sweater", 0xFFB7E4C7, 0xFFFFFFFF), look("leaf", 0xFF80B918, 0xFFAACC00), "Blooms when you pet her."),
        cat("moss", "Moss", "garden_mew", R, "mint", look("sprout", 0xFF2D6A4F, 0xFF95D5B2),
            look("cloak", 0xFF40916C, 0xFF95D5B2), look("leaf", 0xFF2D6A4F, 0xFF95D5B2), "Sunbathes on the windowsill for 14 hours."),

        // ---- 12. Solar Lions --------------------------------------------------------------
        cat("sunny", "Sunny", "solar_lions", E, "golden", look("mane", 0xFFF9A826, 0xFFFB5607),
            look("cape", 0xFFE85D04, 0xFFFFD166), look("fluffy", 0, 0xFFFB5607), "Basks. Nothing else. Basks."),
        cat("solstice", "Solstice", "solar_lions", L, "golden", look("mane", 0xFFF9A826, 0xFFFB5607),
            look("royalcape", 0xFFE85D04, 0xFFFFD166), look("flame", 0xFFF9A826, 0xFFFFE66D), "Blindingly majestic, still chases dust."),
        cat("lunara", "Lunara", "solar_lions", L, "white", look("mane", 0xFFB8C7E6, 0xFF7C8CC4),
            look("royalcape", 0xFF5C6BC0, 0xFFE8EAF6), look("fluffy", 0, 0xFFB8C7E6), "Sheds silver moondust everywhere."),
        cat("aurelius", "Aurelius", "solar_lions", L, "golden", look("crown", 0xFFFFD166, 0xFFE85D04),
            look("armor", 0xFFFFD166, 0xFFE85D04), look("flame", 0xFFFFD166, 0xFFE85D04), "Gold-plated. Mostly in his own mind."),
        cat("nova_leo", "Nova Leo", "solar_lions", X, "midnight", look("mane", 0xFF5B21B6, 0xFFF472B6),
            look("cape", 0xFF2E1065, 0xFFF472B6), look("flame", 0xFF7C3AED, 0xFFF472B6), "Contains a tiny purring galaxy."),
        cat("eclipse", "Eclipse", "solar_lions", X, "black", look("mane", 0xFFF9A826, 0xFF111827),
            look("royalcape", 0xFF111827, 0xFFF9A826), look("flame", 0xFF111827, 0xFFF9A826), "Swallows the sun, still wants dinner."),
    )

    private val catsById: Map<String, CatDef> = cats.associateBy { it.id }

    fun findCat(id: String): CatDef? = catsById[id]
    fun getCat(id: String): CatDef = catsById[id] ?: cats.first()

    // ------------------------------------------------------------------- sets

    private fun set(id: String, name: String, subtitle: String, reward: Long, signature: String) =
        CatSetDef(id, name, subtitle, reward, signature, cats.filter { it.setId == id }.map { it.id })

    val sets: List<CatSetDef> = listOf(
        set("kitty_kitties", "Kitty Kitties", "Just normal, totally unmutated housecats.", 2, "sir_biscuit"),
        set("neighborhood", "Neighborhood", "Alley kings, bodega guards and street style.", 3, "alley_al"),
        set("cat_dimension", "Cat Dimension", "Neon felines slipping between laser pointers.", 5, "laser_lenny"),
        set("horrors", "Horrors", "Fangs, bandages and unsettling purrs.", 5, "count_meowla"),
        set("cat_ages", "Cat Ages", "Knights, bards, wizards and fluffy royalty.", 4, "merlin_meow"),
        set("pirates_ninjas", "Pirates vs Ninjas", "Swashbuckling claws and midnight roof runners.", 4, "captain_clawbeard"),
        set("wrong_species", "Wrong Species", "Wait... did that hatch from a cat egg?", 6, "sharky"),
        set("myths_legends", "Myths & Legends", "Ancient guardians demanding 3 AM tributes.", 7, "kitsune_kiko"),
        set("dark_claws", "Dark Claws", "It's not a phase. Pass the midnight tuna.", 4, "goth_gus"),
        set("sky_paws", "Sky Paws", "High-altitude zoomies, zero FAA clearance.", 5, "astro_nova"),
        set("garden_mew", "Garden Mew", "Photosynthesizing nap enthusiasts.", 3, "sprout"),
        set("solar_lions", "Solar Lions", "Radiant apex purr-dators forged in starlight.", 10, "solstice"),
    )

    private val setsById: Map<String, CatSetDef> = sets.associateBy { it.id }
    fun getSet(id: String): CatSetDef = setsById[id] ?: sets.first()

    fun isSetComplete(set: CatSetDef, discovered: Set<String>): Boolean =
        set.catIds.all { it in discovered }

    // ---------------------------------------------------------- daily rewards

    val dailyRewards: List<DailyRewardDef> = listOf(
        DailyRewardDef(1, "Day 1", whiskers = 100, yarn = 1),
        DailyRewardDef(2, "Day 2", whiskers = 150, yarn = 2),
        DailyRewardDef(3, "Day 3", whiskers = 220, yarn = 2),
        DailyRewardDef(4, "Day 4", whiskers = 300, yarn = 3),
        DailyRewardDef(5, "Day 5", whiskers = 400, yarn = 4),
        DailyRewardDef(6, "Day 6", whiskers = 550, yarn = 5),
        DailyRewardDef(7, "Day 7", whiskers = 800, yarn = 8, grantsMysteryEgg = true),
    )
}

object CatGenetics {

    data class BredEgg(
        val speciesId: String,
        val rarity: MutationRarity,
        val durationSeconds: Long,
        /** Species the head and tail come from. Equal to [speciesId] for a plain pure egg. */
        val headId: String = speciesId,
        val tailId: String = speciesId,
        val mutant: Boolean = false,
    )

    /** Chance that each of the 3 parts mutates when two cats breed. */
    const val BASE_MUTATION_CHANCE = 0.08
    const val TONIC_MUTATION_CHANCE = 0.40

    /**
     * Breeds two cats. Each part (head, body, tail) is taken from one of the two parents at random.
     * With a small chance a part mutates instead: it comes from a set neither parent has any part
     * from, so it adds something new to the mix.
     */
    fun breedOffspring(a: CatEntity, b: CatEntity, mutationChance: Double): BredEgg {
        val parentSpecies = listOf(a.headPart, a.bodyPart, a.tailPart, b.headPart, b.bodyPart, b.tailPart)
        val parentSets = parentSpecies.mapNotNull { CatCatalog.findCat(it)?.setId }.toSet()
        val outsiders = CatCatalog.cats.filter { it.setId !in parentSets }
        var mutated = false

        fun pick(fromA: String, fromB: String): String {
            if (outsiders.isNotEmpty() && Random.nextDouble() < mutationChance) {
                mutated = true
                return weightedPick(outsiders) { it.rarity.weight.toDouble() }.id
            }
            return if (Random.nextBoolean()) fromA else fromB
        }

        val head = pick(a.headPart, b.headPart)
        val body = pick(a.bodyPart, b.bodyPart)
        val tail = pick(a.tailPart, b.tailPart)
        val best = eggRarity(head, body, tail)
        return BredEgg(
            speciesId = body,
            rarity = best,
            durationSeconds = best.hatchSeconds,
            headId = head,
            tailId = tail,
            mutant = mutated,
        )
    }

    private fun <T> weightedPick(items: List<T>, weight: (T) -> Double): T {
        val total = items.sumOf(weight)
        var roll = Random.nextDouble() * total
        for (item in items) {
            roll -= weight(item)
            if (roll <= 0.0) return item
        }
        return items.last()
    }

    /** Chance that a freshly laid egg is a "pure" egg (head, body and tail from one species). */
    const val PURE_EGG_CHANCE = 0.08

    /**
     * An egg is as rare as the parts inside it: mostly the average of the three parts, pulled up
     * towards the best one.
     */
    fun eggRarity(headId: String, bodyId: String, tailId: String): MutationRarity {
        val ranks = listOf(headId, bodyId, tailId).map { (CatCatalog.findCat(it)?.rarity ?: MutationRarity.COMMON).rank }
        val rank = Math.round((ranks.sum() + ranks.max()) / 4.0).toInt().coerceIn(0, MutationRarity.entries.size - 1)
        return MutationRarity.entries.first { it.rank == rank }
    }

    /**
     * Rolls a new egg. Every part (head, body, tail) is rolled on its own, so most eggs are
     * hybrids and a pure egg is rare ([PURE_EGG_CHANCE]). Rare parts are rare, and the egg takes as
     * long to hatch as its rarity says. [rarityFloor] guarantees that at least one part has that
     * rarity (Hairball Soup, shop eggs, the day-7 reward). With cats in the nest, a part may come
     * from the set one of them belongs to.
     */
    fun breedEgg(
        nestCats: List<CatEntity>,
        rarityFloor: MutationRarity? = null,
        soupBoosted: Boolean = false,
    ): BredEgg {
        val floorRank = rarityFloor?.rank ?: 0
        val rareBoost = if (soupBoosted) 1.7 else 1.0
        val parentSets = nestCats.mapNotNull { CatCatalog.findCat(it.speciesId)?.setId }

        fun rollOne(minRank: Int): CatDef {
            if (parentSets.isNotEmpty() && Random.nextDouble() < 0.25) {
                val pool = CatCatalog.cats.filter { it.setId == parentSets.random() && it.rarity.rank >= minRank }
                if (pool.isNotEmpty()) {
                    return weightedPick(pool) { it.rarity.weight * (if (it.rarity.rank >= MutationRarity.RARE.rank) rareBoost else 1.0) }
                }
            }
            val tiers = MutationRarity.entries.filter { it.rank >= minRank }
            val tier = weightedPick(tiers) { t ->
                t.weight * (if (t.rank >= MutationRarity.RARE.rank) rareBoost else 1.0)
            }
            return CatCatalog.cats.filter { it.rarity == tier }.ifEmpty { CatCatalog.cats }.random()
        }

        val parts: List<CatDef> = if (Random.nextDouble() < PURE_EGG_CHANCE) {
            val one = rollOne(floorRank)
            listOf(one, one, one)
        } else {
            val list = MutableList(3) { rollOne(0) }
            if (floorRank > 0 && list.none { it.rarity.rank >= floorRank }) {
                list[Random.nextInt(3)] = rollOne(floorRank)
            }
            list
        }
        val rarity = eggRarity(parts[0].id, parts[1].id, parts[2].id)
        return BredEgg(
            speciesId = parts[1].id,
            rarity = rarity,
            durationSeconds = rarity.hatchSeconds,
            headId = parts[0].id,
            tailId = parts[2].id,
        )
    }
}
