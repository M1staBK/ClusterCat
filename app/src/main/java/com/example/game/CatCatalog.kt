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
) {
    COMMON("Common", RarityCommon, 15L, 0),
    UNCOMMON("Uncommon", RarityUncommon, 30L, 1),
    RARE("Rare", RarityRare, 65L, 2),
    EPIC("Epic", RarityEpic, 140L, 3),
    LEGENDARY("Legendary", RarityLegendary, 300L, 4),
    CURSED("Cursed", RarityCursed, 450L, 5);

    companion object {
        fun fromRaw(raw: String): MutationRarity =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: COMMON
    }
}

enum class PartSlot(val label: String) {
    HEAD("Head"),
    BODY("Body"),
    WING("Wings & Tail"),
}

data class CatPart(
    val id: String,
    val name: String,
    val slot: PartSlot,
    val setId: String,
    val rarity: MutationRarity,
    val flavor: String,
    val primaryHex: Long,
    val accentHex: Long,
)

data class ProphecySet(
    val id: String,
    val name: String,
    val subtitle: String,
    val signatureHeadId: String,
    val headId: String,
    val bodyId: String,
    val wingId: String,
    val rewardBills: Long,
)

data class CheevoDef(
    val id: String,
    val title: String,
    val description: String,
    val target: Int,
    val rewardBills: Long,
    val rewardWhiskers: Long,
)

data class CharmDef(
    val id: String,
    val title: String,
    val description: String,
    val maxLevel: Int,
    val baseCostWhiskers: Long,
)

data class DailyRewardDef(
    val day: Int,
    val label: String,
    val whiskers: Long,
    val catnipBills: Long,
    val grantsMysteryEgg: Boolean = false,
)

object CatCatalog {

    val sets: List<ProphecySet> = listOf(
        ProphecySet(
            id = "kitty_kitties",
            name = "Kitty Kitties",
            subtitle = "Just a normal, totally unmutated housecat.",
            signatureHeadId = "head_classic",
            headId = "head_classic",
            bodyId = "body_loaf",
            wingId = "wing_fluffy_tail",
            rewardBills = 3,
        ),
        ProphecySet(
            id = "neighborhood",
            name = "Neighborhood",
            subtitle = "Alley kings, bodega supervisors, and warm beanies.",
            signatureHeadId = "head_beanie",
            headId = "head_beanie",
            bodyId = "body_hoodie",
            wingId = "wing_cardboard_box",
            rewardBills = 4,
        ),
        ProphecySet(
            id = "cat_dimension",
            name = "Cat Dimension",
            subtitle = "Cyber-neon felines slipping between laser pointers.",
            signatureHeadId = "head_cyborg",
            headId = "head_cyborg",
            bodyId = "body_chrome",
            wingId = "wing_holo_fins",
            rewardBills = 6,
        ),
        ProphecySet(
            id = "horrors",
            name = "Horrors",
            subtitle = "Dripping ectoplasm, extra eyes, and unsettling purrs.",
            signatureHeadId = "head_slime",
            headId = "head_slime",
            bodyId = "body_ooze",
            wingId = "wing_tentacles",
            rewardBills = 6,
        ),
        ProphecySet(
            id = "cat_ages",
            name = "Cat Ages",
            subtitle = "Arcane mages and velvet-robed potion knockers.",
            signatureHeadId = "head_wizard",
            headId = "head_wizard",
            bodyId = "body_wizard_robe",
            wingId = "wing_spell_scrolls",
            rewardBills = 5,
        ),
        ProphecySet(
            id = "pirates_ninjas",
            name = "Pirates vs Ninjas",
            subtitle = "Swashbuckling claws and midnight roof runners.",
            signatureHeadId = "head_pirate",
            headId = "head_pirate",
            bodyId = "body_corsair",
            wingId = "wing_ninja_scarf",
            rewardBills = 5,
        ),
        ProphecySet(
            id = "wrong_species",
            name = "Wrong Species",
            subtitle = "Wait... are we sure that hatched from a cat egg?",
            signatureHeadId = "head_shark",
            headId = "head_shark",
            bodyId = "body_dino",
            wingId = "wing_axolotl",
            rewardBills = 7,
        ),
        ProphecySet(
            id = "myths_legends",
            name = "Myths & Legends",
            subtitle = "Ancient temple guardians demanding 3 AM tributes.",
            signatureHeadId = "head_cyclops",
            headId = "head_cyclops",
            bodyId = "body_sphinx",
            wingId = "wing_nine_tails",
            rewardBills = 8,
        ),
        ProphecySet(
            id = "dark_claws",
            name = "Dark Claws",
            subtitle = "It's not a phase, human. Pass the midnight tuna.",
            signatureHeadId = "head_emo",
            headId = "head_emo",
            bodyId = "body_studded",
            wingId = "wing_bat",
            rewardBills = 6,
        ),
        ProphecySet(
            id = "sky_paws",
            name = "Sky Paws",
            subtitle = "High-altitude zoomies with zero FAA clearance.",
            signatureHeadId = "head_aviator",
            headId = "head_aviator",
            bodyId = "body_flight_suit",
            wingId = "wing_jetpack",
            rewardBills = 6,
        ),
        ProphecySet(
            id = "garden_mew",
            name = "Garden Mew",
            subtitle = "Photosynthesizing nap enthusiasts.",
            signatureHeadId = "head_sprout",
            headId = "head_sprout",
            bodyId = "body_terracotta",
            wingId = "wing_leaf_vine",
            rewardBills = 5,
        ),
        ProphecySet(
            id = "solar_lions",
            name = "Solar Lions",
            subtitle = "Radiant apex purr-dators forged in starlight.",
            signatureHeadId = "head_solar_lion",
            headId = "head_solar_lion",
            bodyId = "body_astral",
            wingId = "wing_phoenix",
            rewardBills = 10,
        ),
        ProphecySet(
            id = "mutant_heroes",
            name = "Mutant Heroes",
            subtitle = "Radioactive litter gave them powers. Mostly napping powers.",
            signatureHeadId = "head_hero_mask",
            headId = "head_hero_mask",
            bodyId = "body_hero_suit",
            wingId = "wing_hero_cape",
            rewardBills = 7,
        ),
        ProphecySet(
            id = "spooky_season",
            name = "Spooky Season",
            subtitle = "Trick-or-treat? Neither: the treat is the cat.",
            signatureHeadId = "head_pumpkin",
            headId = "head_pumpkin",
            bodyId = "body_ghost_sheet",
            wingId = "wing_cobweb",
            rewardBills = 6,
        ),
        ProphecySet(
            id = "summer_games",
            name = "Summer Games",
            subtitle = "Gold medal in the 100m sofa dash.",
            signatureHeadId = "head_swim_goggles",
            headId = "head_swim_goggles",
            bodyId = "body_medal_jersey",
            wingId = "wing_swim_ring",
            rewardBills = 5,
        ),
        ProphecySet(
            id = "tuna_sgiving",
            name = "Tuna-sgiving",
            subtitle = "Gratitude, gravy, and a very suspicious feather fan.",
            signatureHeadId = "head_pilgrim_hat",
            headId = "head_pilgrim_hat",
            bodyId = "body_feast_apron",
            wingId = "wing_turkey_fan",
            rewardBills = 4,
        ),
        ProphecySet(
            id = "fabled_spirits",
            name = "Fabled Spirits",
            subtitle = "Shrine guardians who only answer to the sound of a can opener.",
            signatureHeadId = "head_kitsune_mask",
            headId = "head_kitsune_mask",
            bodyId = "body_spirit_robe",
            wingId = "wing_spirit_flames",
            rewardBills = 10,
        ),
        ProphecySet(
            id = "stragglers",
            name = "Stragglers",
            subtitle = "Leftover mutations that did not fit any other set.",
            signatureHeadId = "head_cone",
            headId = "head_cone",
            bodyId = "body_paper_bag",
            wingId = "wing_umbrella",
            rewardBills = 4,
        ),
        ProphecySet(
            id = "space_cats",
            name = "Space Cats",
            subtitle = "One small step for cat, one giant leap off the couch.",
            signatureHeadId = "head_astro_helmet",
            headId = "head_astro_helmet",
            bodyId = "body_space_suit",
            wingId = "wing_rocket",
            rewardBills = 7,
        ),
        ProphecySet(
            id = "sweet_tooth",
            name = "Sweet Tooth",
            subtitle = "Sugar rush zoomies at 3 AM guaranteed.",
            signatureHeadId = "head_cupcake",
            headId = "head_cupcake",
            bodyId = "body_donut",
            wingId = "wing_candy_cane",
            rewardBills = 5,
        ),
        ProphecySet(
            id = "frost_fur",
            name = "Frost Fur",
            subtitle = "Cold paws, warm hearts, zero chill.",
            signatureHeadId = "head_snowcap",
            headId = "head_snowcap",
            bodyId = "body_parka",
            wingId = "wing_ice_crystals",
            rewardBills = 6,
        ),
        ProphecySet(
            id = "royal_court",
            name = "Royal Court",
            subtitle = "All hail the sovereign of the sunbeam.",
            signatureHeadId = "head_crown",
            headId = "head_crown",
            bodyId = "body_royal_cape",
            wingId = "wing_scepter",
            rewardBills = 8,
        ),
        ProphecySet(
            id = "robo_rumble",
            name = "Robo Rumble",
            subtitle = "Beep boop meow. Battery life: nine lives.",
            signatureHeadId = "head_robot",
            headId = "head_robot",
            bodyId = "body_mecha",
            wingId = "wing_gear_arms",
            rewardBills = 7,
        ),
        ProphecySet(
            id = "deep_sea",
            name = "Deep Sea Mews",
            subtitle = "Something is glowing in the bathtub.",
            signatureHeadId = "head_angler",
            headId = "head_angler",
            bodyId = "body_pearl_shell",
            wingId = "wing_coral_fins",
            rewardBills = 9,
        ),
    )

    val parts: List<CatPart> = listOf(
        // 1. Kitty Kitties (Common)
        CatPart("head_classic", "Cream Tabby", PartSlot.HEAD, "kitty_kitties", MutationRarity.COMMON, "Round cheeks and innocent whiskers.", 0xFFF3D5A5, 0xFFD99B52),
        CatPart("body_loaf", "Chonky Loaf", PartSlot.BODY, "kitty_kitties", MutationRarity.COMMON, "Aerodynamically baked bread silhouette.", 0xFFF2CFA0, 0xFFC98746),
        CatPart("wing_fluffy_tail", "Fluffy Swish", PartSlot.WING, "kitty_kitties", MutationRarity.COMMON, "Swishes menacingly before pouncing.", 0xFFE6B67A, 0xFFFAF0DF),

        // 2. Neighborhood (Common / Uncommon)
        CatPart("head_beanie", "Alley Beanie", PartSlot.HEAD, "neighborhood", MutationRarity.COMMON, "Wears a knit cap and judges passersby.", 0xFFC8A682, 0xFFB85D43),
        CatPart("body_hoodie", "Bodega Hoodie", PartSlot.BODY, "neighborhood", MutationRarity.UNCOMMON, "Always smells faintly of deli salmon.", 0xFF7D938A, 0xFFE8DFCE),
        CatPart("wing_cardboard_box", "Cardboard Cape", PartSlot.WING, "neighborhood", MutationRarity.UNCOMMON, "If it fits, it flies.", 0xFFD0A36C, 0xFF8F6538),

        // 3. Cat Dimension (Rare / Epic)
        CatPart("head_cyborg", "Laser Visor", PartSlot.HEAD, "cat_dimension", MutationRarity.RARE, "Tracks red dots in 14 dimensions.", 0xFF7AD7F0, 0xFF2874A6),
        CatPart("body_chrome", "Chrome Chassis", PartSlot.BODY, "cat_dimension", MutationRarity.RARE, "Liquid-cooled purr processor inside.", 0xFFB0C4DE, 0xFF4ECDC4),
        CatPart("wing_holo_fins", "Holo Wings", PartSlot.WING, "cat_dimension", MutationRarity.EPIC, "Glitches slightly when petted backwards.", 0xFF5CE1CE, 0xFF6C5CE7),

        // 4. Horrors (Rare / Cursed)
        CatPart("head_slime", "Ecto-Melt", PartSlot.HEAD, "horrors", MutationRarity.RARE, "Blorps happily when you rattle kibble.", 0xFFB9F6CA, 0xFF52B788),
        CatPart("body_ooze", "Sludge Puddle", PartSlot.BODY, "horrors", MutationRarity.EPIC, "Never stays inside the litterbox.", 0xFF95D5B2, 0xFF2D6A4F),
        CatPart("wing_tentacles", "Void Tentacles", PartSlot.WING, "horrors", MutationRarity.CURSED, "Extra limbs for knocking over mugs.", 0xFF9D4EDD, 0xFFE0AAFF),

        // 5. Cat Ages (Uncommon / Rare)
        CatPart("head_wizard", "Hex Hat", PartSlot.HEAD, "cat_ages", MutationRarity.UNCOMMON, "Specializes in summoning wet food.", 0xFFE6C79C, 0xFF6C4AB6),
        CatPart("body_wizard_robe", "Starry Cloak", PartSlot.BODY, "cat_ages", MutationRarity.RARE, "Covered in mystical cat hair.", 0xFF5A3E9B, 0xFFF7D060),
        CatPart("wing_spell_scrolls", "Arcane Runes", PartSlot.WING, "cat_ages", MutationRarity.RARE, "Floating parchment sigils.", 0xFFEDE0C8, 0xFFF5C947),

        // 6. Pirates vs Ninjas (Uncommon / Rare)
        CatPart("head_pirate", "Corsair Patch", PartSlot.HEAD, "pirates_ninjas", MutationRarity.UNCOMMON, "Lost an eye battling a cucumber.", 0xFFD9B08C, 0xFFC0392B),
        CatPart("body_corsair", "Swashbuckler Coat", PartSlot.BODY, "pirates_ninjas", MutationRarity.RARE, "Smuggles catnip across seven seas.", 0xFF34495E, 0xFFF1C40F),
        CatPart("wing_ninja_scarf", "Shinobi Scarf", PartSlot.WING, "pirates_ninjas", MutationRarity.RARE, "Vanishes the instant a vet carrier opens.", 0xFF2C3E50, 0xFFE74C3C),

        // 7. Wrong Species (Epic / Cursed)
        CatPart("head_shark", "Hammerhead Mew", PartSlot.HEAD, "wrong_species", MutationRarity.EPIC, "Somehow still hates bath time.", 0xFF8D99AE, 0xFFEDF2F4),
        CatPart("body_dino", "Scale Rex", PartSlot.BODY, "wrong_species", MutationRarity.EPIC, "Tiny arms, maximum chaos.", 0xFF81B29A, 0xFFF2CC8F),
        CatPart("wing_axolotl", "Axolotl Frills", PartSlot.WING, "wrong_species", MutationRarity.CURSED, "Frilly pink fins with zero braincells.", 0xFFFF9EBB, 0xFFFF5D8F),

        // 8. Myths & Legends (Epic / Legendary)
        CatPart("head_cyclops", "Oracle Eye", PartSlot.HEAD, "myths_legends", MutationRarity.EPIC, "Sees the bottom of the food bowl even when full.", 0xFFE9C46A, 0xFFF4A261),
        CatPart("body_sphinx", "Gilded Sphinx", PartSlot.BODY, "myths_legends", MutationRarity.LEGENDARY, "Refuses to move unless praised.", 0xFFF4D35E, 0xFFEE964B),
        CatPart("wing_nine_tails", "Nine-Tail Aura", PartSlot.WING, "myths_legends", MutationRarity.LEGENDARY, "Nine fluffy tails of pure static electricity.", 0xFFFFE5B4, 0xFFFF9F1C),

        // 9. Dark Claws (Uncommon / Rare)
        CatPart("head_emo", "Midnight Bangs", PartSlot.HEAD, "dark_claws", MutationRarity.UNCOMMON, "Hisses softly at upbeat pop songs.", 0xFF4A4E69, 0xFFC9ADA7),
        CatPart("body_studded", "Spiked Vest", PartSlot.BODY, "dark_claws", MutationRarity.RARE, "Too cool for catnip mice.", 0xFF22223B, 0xFFB5BAC9),
        CatPart("wing_bat", "Vampire Wings", PartSlot.WING, "dark_claws", MutationRarity.RARE, "Glides silently onto your keyboard at night.", 0xFF3D348B, 0xFF9A031E),

        // 10. Sky Paws (Uncommon / Rare)
        CatPart("head_aviator", "Pilot Goggles", PartSlot.HEAD, "sky_paws", MutationRarity.UNCOMMON, "Ready for zoomies at Mach 2.", 0xFFDDB892, 0xFF4CC9F0),
        CatPart("body_flight_suit", "Aero Suit", PartSlot.BODY, "sky_paws", MutationRarity.RARE, "G-force tested on living room curtains.", 0xFF6B705C, 0xFFFFB703),
        CatPart("wing_jetpack", "Kibble Thrusters", PartSlot.WING, "sky_paws", MutationRarity.EPIC, "Powered by pure liquid DnB.", 0xFFE63946, 0xFFFCA311),

        // 11. Garden Mew (Common / Uncommon)
        CatPart("head_sprout", "Seedling Sprout", PartSlot.HEAD, "garden_mew", MutationRarity.COMMON, "Grows one tiny leaf per afternoon nap.", 0xFFE5D4B3, 0xFF70E000),
        CatPart("body_terracotta", "Potted Loaf", PartSlot.BODY, "garden_mew", MutationRarity.UNCOMMON, "Fits snugly inside any houseplant pot.", 0xFFCB6D51, 0xFF80B918),
        CatPart("wing_leaf_vine", "Monstera Tail", PartSlot.WING, "garden_mew", MutationRarity.UNCOMMON, "Sunbathes on the windowsill for 14 hours.", 0xFF55A630, 0xFFAACC00),

        // 12. Solar Lions (Legendary)
        CatPart("head_solar_lion", "Sunburst Mane", PartSlot.HEAD, "solar_lions", MutationRarity.LEGENDARY, "Blindingly majestic, still chases dust specks.", 0xFFFFBE0B, 0xFFFB5607),
        CatPart("body_astral", "Nebula Coat", PartSlot.BODY, "solar_lions", MutationRarity.LEGENDARY, "Contains a tiny purring galaxy.", 0xFF3A0CA3, 0xFFFFD166),
        CatPart("wing_phoenix", "Solar Plumes", PartSlot.WING, "solar_lions", MutationRarity.LEGENDARY, "Sheds sparkling golden fur everywhere.", 0xFFFF9F1C, 0xFFFFE66D),

        // Extended collection
        CatPart("head_hero_mask", "Midnight Mask", PartSlot.HEAD, "mutant_heroes", MutationRarity.RARE, "Identity secret. Litterbox location: also secret.", 0xFFC9A27A, 0xFF1D3557),
        CatPart("body_hero_suit", "Caped Crusader Suit", PartSlot.BODY, "mutant_heroes", MutationRarity.RARE, "Powered entirely by justice and tuna.", 0xFFE63946, 0xFFFFD166),
        CatPart("wing_hero_cape", "Billowing Cape", PartSlot.WING, "mutant_heroes", MutationRarity.EPIC, "Billows even indoors. Nobody knows why.", 0xFF1D3557, 0xFFFFD166),
        CatPart("head_pumpkin", "Jack-o'-Mew", PartSlot.HEAD, "spooky_season", MutationRarity.UNCOMMON, "Carved with a purr-fectly crooked grin.", 0xFFFF8C1A, 0xFF3A7D1E),
        CatPart("body_ghost_sheet", "Boo Sheet", PartSlot.BODY, "spooky_season", MutationRarity.RARE, "Haunts the laundry basket nightly.", 0xFFF1F1F1, 0xFFB8C0CC),
        CatPart("wing_cobweb", "Cobweb Cape", PartSlot.WING, "spooky_season", MutationRarity.RARE, "Spiders pay rent in flies.", 0xFFE8E8F0, 0xFF2B2D42),
        CatPart("head_swim_goggles", "Splash Goggles", PartSlot.HEAD, "summer_games", MutationRarity.COMMON, "Hates baths, loves goggles.", 0xFFF0D0A0, 0xFF00B4D8),
        CatPart("body_medal_jersey", "Champion Jersey", PartSlot.BODY, "summer_games", MutationRarity.UNCOMMON, "Won gold in the hallway sprint.", 0xFF2A9D8F, 0xFFE9C46A),
        CatPart("wing_swim_ring", "Floaty Ring", PartSlot.WING, "summer_games", MutationRarity.UNCOMMON, "Safety first, drama second.", 0xFFFFFFFF, 0xFFFF6B6B),
        CatPart("head_pilgrim_hat", "Buckle Hat", PartSlot.HEAD, "tuna_sgiving", MutationRarity.COMMON, "Brought casseroles. Ate the casseroles.", 0xFFD8B48A, 0xFF2B2118),
        CatPart("body_feast_apron", "Feast Apron", PartSlot.BODY, "tuna_sgiving", MutationRarity.COMMON, "Stained with 14 kinds of gravy.", 0xFFB07A4F, 0xFFF4EBDD),
        CatPart("wing_turkey_fan", "Tail Feather Fan", PartSlot.WING, "tuna_sgiving", MutationRarity.UNCOMMON, "Fans out when someone mentions leftovers.", 0xFFC1440E, 0xFFE9A23B),
        CatPart("head_kitsune_mask", "Kitsune Mask", PartSlot.HEAD, "fabled_spirits", MutationRarity.EPIC, "Grins knowingly at closed doors.", 0xFFF4F1EA, 0xFFD62828),
        CatPart("body_spirit_robe", "Shrine Robe", PartSlot.BODY, "fabled_spirits", MutationRarity.LEGENDARY, "Blessed by a thousand head-boops.", 0xFF6D597A, 0xFFFFD166),
        CatPart("wing_spirit_flames", "Foxfire Tails", PartSlot.WING, "fabled_spirits", MutationRarity.LEGENDARY, "Warm to the touch, cold to the vet.", 0xFF48CAE4, 0xFFCAF0F8),
        CatPart("head_cone", "Traffic Cone Hat", PartSlot.HEAD, "stragglers", MutationRarity.COMMON, "Reroutes household traffic.", 0xFFC8B79A, 0xFFFF7F11),
        CatPart("body_paper_bag", "Grocery Bag", PartSlot.BODY, "stragglers", MutationRarity.COMMON, "If it fits, it sits, if it rips, it flips.", 0xFFC9A66B, 0xFFE8D5A8),
        CatPart("wing_umbrella", "Busted Umbrella", PartSlot.WING, "stragglers", MutationRarity.UNCOMMON, "Keeps off 12% of the rain.", 0xFF6C757D, 0xFFADB5BD),
        CatPart("head_astro_helmet", "Fishbowl Helmet", PartSlot.HEAD, "space_cats", MutationRarity.RARE, "Contains 100% recycled catmosphere.", 0xFFE0E0E0, 0xFF90E0EF),
        CatPart("body_space_suit", "Mission Suit", PartSlot.BODY, "space_cats", MutationRarity.RARE, "Passed zero-gravity zoomies training.", 0xFFF8F9FA, 0xFF4361EE),
        CatPart("wing_rocket", "Twin Boosters", PartSlot.WING, "space_cats", MutationRarity.EPIC, "T-minus nap time. Ignition.", 0xFFADB5BD, 0xFFFF9F1C),
        CatPart("head_cupcake", "Frosting Swirl", PartSlot.HEAD, "sweet_tooth", MutationRarity.COMMON, "Smells like a trap, tastes like victory.", 0xFFF2CFA0, 0xFFFF8FAB),
        CatPart("body_donut", "Sprinkle Donut", PartSlot.BODY, "sweet_tooth", MutationRarity.UNCOMMON, "Hole in one. Hole in two. Hole in snack.", 0xFFE9B872, 0xFFFF70A6),
        CatPart("wing_candy_cane", "Candy Cane Tail", PartSlot.WING, "sweet_tooth", MutationRarity.UNCOMMON, "Hooks onto anything. Anything.", 0xFFFFFFFF, 0xFFE63946),
        CatPart("head_snowcap", "Pom Pom Cap", PartSlot.HEAD, "frost_fur", MutationRarity.UNCOMMON, "Pom is for batting. Obviously.", 0xFFDCE6F0, 0xFF4895EF),
        CatPart("body_parka", "Puffy Parka", PartSlot.BODY, "frost_fur", MutationRarity.RARE, "Cannot put arms down. Does not care.", 0xFF4CC9F0, 0xFFCAF0F8),
        CatPart("wing_ice_crystals", "Ice Shards", PartSlot.WING, "frost_fur", MutationRarity.RARE, "Tinkles when it zooms.", 0xFF90E0EF, 0xFFFFFFFF),
        CatPart("head_crown", "Golden Crown", PartSlot.HEAD, "royal_court", MutationRarity.RARE, "Heavy is the head that owns the sunbeam.", 0xFFE6C79C, 0xFFFFC300),
        CatPart("body_royal_cape", "Ermine Mantle", PartSlot.BODY, "royal_court", MutationRarity.EPIC, "Shedding is a royal privilege.", 0xFF7B2CBF, 0xFFFFC300),
        CatPart("wing_scepter", "Orb Scepter", PartSlot.WING, "royal_court", MutationRarity.EPIC, "Used mainly for knocking things off tables.", 0xFF9D4EDD, 0xFFFFC300),
        CatPart("head_robot", "Bolt Brain", PartSlot.HEAD, "robo_rumble", MutationRarity.RARE, "Processing... treats? Treats.", 0xFFADB5BD, 0xFFE63946),
        CatPart("body_mecha", "Mecha Plating", PartSlot.BODY, "robo_rumble", MutationRarity.EPIC, "Dents instantly under a belly rub.", 0xFF6C757D, 0xFFADB5BD),
        CatPart("wing_gear_arms", "Gear Arms", PartSlot.WING, "robo_rumble", MutationRarity.RARE, "Squeaks only when you are sleeping.", 0xFF8D99AE, 0xFFFFC300),
        CatPart("head_angler", "Lure Light", PartSlot.HEAD, "deep_sea", MutationRarity.EPIC, "Glows brighter near the fridge.", 0xFF264653, 0xFFFFE66D),
        CatPart("body_pearl_shell", "Scallop Shell", PartSlot.BODY, "deep_sea", MutationRarity.RARE, "Opens only for sardines.", 0xFFF4A6B7, 0xFFFFD6E0),
        CatPart("wing_coral_fins", "Coral Fins", PartSlot.WING, "deep_sea", MutationRarity.CURSED, "Sways to an unheard sea shanty.", 0xFFFF6F91, 0xFFFFC75F),
    )

    private val partsById: Map<String, CatPart> = parts.associateBy { it.id }
    val heads: List<CatPart> = parts.filter { it.slot == PartSlot.HEAD }
    val bodies: List<CatPart> = parts.filter { it.slot == PartSlot.BODY }
    val wings: List<CatPart> = parts.filter { it.slot == PartSlot.WING }

    fun getPart(id: String): CatPart = partsById[id] ?: parts.first()

    val cheevos: List<CheevoDef> = listOf(
        CheevoDef("hatch_1", "First Crack", "Hatch your very first strange feline egg.", 1, 2, 50),
        CheevoDef("hatch_10", "Cat Whisperer", "Hatch 10 mutated kittens in your nest.", 10, 4, 150),
        CheevoDef("hatch_30", "Feline Chaos", "Hatch 30 eggs across any lineage.", 30, 8, 400),
        CheevoDef("hatch_100", "Egg Tycoon", "Hatch 100 eggs. Your nest is a factory now.", 100, 12, 800),
        CheevoDef("void_5", "Feed The Void", "Yeet 5 cats into The Void Hole.", 5, 3, 100),
        CheevoDef("void_20", "Abyssal Butler", "Sacrifice 20 cats to keep the nest cozy.", 20, 6, 300),
        CheevoDef("parts_6", "Weird Science", "Discover 6 unique mutated cat parts.", 6, 3, 120),
        CheevoDef("parts_18", "Grimoire Scholar", "Discover 18 mutated parts in the Cat Grimoire.", 18, 7, 350),
        CheevoDef("parts_48", "Mutation Maniac", "Discover 48 mutated parts in the Cat Grimoire.", 48, 12, 600),
        CheevoDef("parts_36", "Supreme Geneticist", "Unlock all ${parts.size} mutated feline parts!", parts.size, 25, 1500),
        CheevoDef("set_1", "Prophecy Fulfilled", "Complete your first Prophecy Set.", 1, 5, 250),
        CheevoDef("set_5", "Collector of Curios", "Complete 5 Prophecy Sets in the Grimoire.", 5, 15, 750),
        CheevoDef("set_10", "Grimoire Master", "Complete 10 Prophecy Sets.", 10, 25, 1500),
        CheevoDef("set_20", "Prophecy Legend", "Complete 20 Prophecy Sets.", 20, 40, 3000),
        CheevoDef("rarity_legendary", "Golden Purr", "Hatch a Legendary or Cursed cat.", 1, 6, 300),
        CheevoDef("streak_3", "Loyal Human", "Claim Daily Treats 3 days in a row.", 3, 5, 200),
    )

    val charms: List<CharmDef> = listOf(
        CharmDef("mutation", "Lucky Collar", "Boosts chance of wild rarity mutations when laying eggs (+6% per level).", 10, 80),
        CharmDef("speed", "Warm Sunbeam Lamp", "Speeds up egg incubation timers (-8% hatch time per level).", 10, 75),
        CharmDef("capacity", "Cozy Cat Tree", "Increases max cats allowed in your nest (+2 slots per level).", 10, 110),
        CharmDef("whiskers", "Golden Jingle Bell", "Earns bonus Whiskers when sacrificing cats (+15% per level).", 10, 90),
    )

    val dailyRewards: List<DailyRewardDef> = listOf(
        DailyRewardDef(1, "Day 1", whiskers = 100, catnipBills = 1),
        DailyRewardDef(2, "Day 2", whiskers = 150, catnipBills = 2),
        DailyRewardDef(3, "Day 3", whiskers = 220, catnipBills = 2),
        DailyRewardDef(4, "Day 4", whiskers = 300, catnipBills = 3),
        DailyRewardDef(5, "Day 5", whiskers = 400, catnipBills = 4),
        DailyRewardDef(6, "Day 6", whiskers = 550, catnipBills = 5),
        DailyRewardDef(7, "Day 7", whiskers = 800, catnipBills = 8, grantsMysteryEgg = true),
    )
}

object CatGenetics {
    private val prefixes = listOf(
        "Sir", "Lord", "Captain", "Princess", "Doctor", "Professor", "Baron",
        "DJ", "Tiny", "Mega", "Count", "Agent", "Chef", "Astro", "Spooky", "Lil"
    )
    private val cores = listOf(
        "Whiskers", "Blep", "Gloompus", "Noodle", "Biscuit", "Hairball", "Mochi",
        "Gremlin", "Paws", "Tuna", "Cheddar", "Mittens", "Chaos", "Pickles",
        "Sprout", "Croissant", "Beans", "Zapper", "Sphinx", "Waffles"
    )
    private val suffixes = listOf("", "", "", " III", " Jr.", " Prime", " X", " 9000", " Esq.")

    fun generateName(): String =
        "${prefixes.random()} ${cores.random()}${suffixes.random()}".trim()

    data class BredEggTraits(
        val headId: String,
        val bodyId: String,
        val wingId: String,
        val rarity: MutationRarity,
        val durationSeconds: Long,
    )

    fun breedEgg(
        nestCats: List<CatEntity>,
        mutationLevel: Int,
        speedLevel: Int,
        soupBoosted: Boolean = false,
        guaranteedRarityFloor: MutationRarity? = null,
    ): BredEggTraits {
        val parentA = nestCats.randomOrNull()
        val parentB = nestCats.randomOrNull()

        val mutateChance = (0.28 + mutationLevel * 0.055 + if (soupBoosted) 0.35 else 0.0).coerceAtMost(0.92)

        fun pickSlot(slot: PartSlot, idA: String?, idB: String?): CatPart {
            val pool = when (slot) {
                PartSlot.HEAD -> CatCatalog.heads
                PartSlot.BODY -> CatCatalog.bodies
                PartSlot.WING -> CatCatalog.wings
            }
            val inheritedId = listOfNotNull(idA, idB).randomOrNull()
            val shouldMutate = inheritedId == null || Random.nextDouble() < mutateChance
            if (!shouldMutate) {
                return CatCatalog.getPart(inheritedId)
            }
            // Weighted rarity mutation roll
            val rareBonus = mutationLevel * 0.025 + if (soupBoosted) 0.28 else 0.0
            val roll = Random.nextDouble()
            val targetRarity = when {
                guaranteedRarityFloor != null && guaranteedRarityFloor.rank >= MutationRarity.RARE.rank -> {
                    when {
                        roll < 0.14 -> MutationRarity.CURSED
                        roll < 0.34 -> MutationRarity.LEGENDARY
                        roll < 0.65 -> MutationRarity.EPIC
                        else -> MutationRarity.RARE
                    }
                }
                roll < (0.04 + rareBonus * 0.35) -> MutationRarity.CURSED
                roll < (0.10 + rareBonus * 0.65) -> MutationRarity.LEGENDARY
                roll < (0.22 + rareBonus * 0.90) -> MutationRarity.EPIC
                roll < (0.44 + rareBonus) -> MutationRarity.RARE
                roll < 0.75 -> MutationRarity.UNCOMMON
                else -> MutationRarity.COMMON
            }
            val candidates = pool.filter { it.rarity == targetRarity }
            return (if (candidates.isNotEmpty()) candidates else pool).random()
        }

        val head = pickSlot(PartSlot.HEAD, parentA?.headId, parentB?.headId)
        val body = pickSlot(PartSlot.BODY, parentA?.bodyId, parentB?.bodyId)
        val wing = pickSlot(PartSlot.WING, parentA?.wingId, parentB?.wingId)

        val highest = listOf(head.rarity, body.rarity, wing.rarity).maxBy { it.rank }
        val finalRarity = if (guaranteedRarityFloor != null && highest.rank < guaranteedRarityFloor.rank) {
            guaranteedRarityFloor
        } else {
            highest
        }

        val baseSec = when (finalRarity) {
            MutationRarity.COMMON -> 5L
            MutationRarity.UNCOMMON -> 7L
            MutationRarity.RARE -> 10L
            MutationRarity.EPIC -> 14L
            MutationRarity.LEGENDARY -> 18L
            MutationRarity.CURSED -> 20L
        }
        val speedFactor = (1.0 - speedLevel * 0.075).coerceAtLeast(0.25)
        val finalSeconds = (baseSec * speedFactor).toLong().coerceAtLeast(3L)

        return BredEggTraits(
            headId = head.id,
            bodyId = body.id,
            wingId = wing.id,
            rarity = finalRarity,
            durationSeconds = finalSeconds,
        )
    }
}
