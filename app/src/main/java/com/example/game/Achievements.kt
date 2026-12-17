package com.example.game

/** One goal that pays yarn once. [progress] reads the current value from the save. */
data class AchievementDef(
    val id: String,
    val name: String,
    val description: String,
    val goal: Int,
    val rewardYarn: Long,
    val group: String,
    val progress: (PlayerProfile) -> Int,
)

object Achievements {

    private fun roomsOwned(p: PlayerProfile): Int = p.unlockedRooms.count { id -> RoomVariants.all.any { it.id == id } }

    private fun a(id: String, group: String, name: String, desc: String, goal: Int, yarn: Long, progress: (PlayerProfile) -> Int) =
        AchievementDef(id, name, desc, goal, yarn, group, progress)

    val all: List<AchievementDef> = listOf(
        // ---- hatching
        a("hatch_1", "Hatching", "First Crack", "Hatch your first egg.", 1, 1) { it.totalHatched },
        a("hatch_10", "Hatching", "Egg Enthusiast", "Hatch 10 eggs.", 10, 2) { it.totalHatched },
        a("hatch_50", "Hatching", "Nest Keeper", "Hatch 50 eggs.", 50, 3) { it.totalHatched },
        a("hatch_150", "Hatching", "Hatchery Boss", "Hatch 150 eggs.", 150, 5) { it.totalHatched },
        a("hatch_400", "Hatching", "Egg-ceptional", "Hatch 400 eggs.", 400, 8) { it.totalHatched },
        // ---- collection
        a("found_12", "Collection", "Cat Spotter", "Find 12 different cats.", 12, 2) { it.discoveredCatIds.size },
        a("found_30", "Collection", "Cat Collector", "Find 30 different cats.", 30, 3) { it.discoveredCatIds.size },
        a("found_50", "Collection", "Cat Curator", "Find 50 different cats.", 50, 5) { it.discoveredCatIds.size },
        a("found_72", "Collection", "Gotta Hatch 'Em All", "Find every cat in the game.", CatCatalog.cats.size, 10) { it.discoveredCatIds.size },
        // ---- sets
        a("sets_1", "Sets", "Full House", "Complete 1 set.", 1, 2) { SetTiers.setsDone(it, SetTiers.PLAIN) },
        a("sets_4", "Sets", "Set Hunter", "Complete 4 sets.", 4, 4) { SetTiers.setsDone(it, SetTiers.PLAIN) },
        a("sets_8", "Sets", "Set Master", "Complete 8 sets.", 8, 6) { SetTiers.setsDone(it, SetTiers.PLAIN) },
        a("sets_12", "Sets", "Grimoire Complete", "Complete all 12 sets.", 12, 12) { SetTiers.setsDone(it, SetTiers.PLAIN) },
        a("holo_1", "Sets", "Holo Hunter", "Finish the Holo round of 1 set.", 1, 4) { SetTiers.setsDone(it, SetTiers.HOLO) },
        a("holo_4", "Sets", "Rainbow Collector", "Finish the Holo round of 4 sets.", 4, 8) { SetTiers.setsDone(it, SetTiers.HOLO) },
        a("holo_12", "Sets", "Prismatic Perfection", "Finish the Holo round of all 12 sets.", 12, 20) { SetTiers.setsDone(it, SetTiers.HOLO) },
        a("gild_1", "Sets", "Touch of Gold", "Finish the Gilded round of 1 set.", 1, 6) { SetTiers.setsDone(it, SetTiers.GILDED) },
        a("gild_4", "Sets", "Gold Rush", "Finish the Gilded round of 4 sets.", 4, 12) { SetTiers.setsDone(it, SetTiers.GILDED) },
        a("gild_12", "Sets", "Solid Gold Grimoire", "Finish the Gilded round of all 12 sets.", 12, 30) { SetTiers.setsDone(it, SetTiers.GILDED) },
        // ---- breeding
        a("bred_1", "Breeding", "Matchmaker", "Breed 1 pair of cats.", 1, 1) { it.totalBred },
        a("bred_10", "Breeding", "Cat Cupid", "Breed 10 times.", 10, 2) { it.totalBred },
        a("bred_50", "Breeding", "Kitten Factory", "Breed 50 times.", 50, 4) { it.totalBred },
        a("bred_150", "Breeding", "Dynasty", "Breed 150 times.", 150, 6) { it.totalBred },
        // ---- the void and the soup
        a("void_10", "Chaos", "Into the Void", "Send 10 cats through the cat flap or into the soup.", 10, 1) { it.totalSacrificed },
        a("void_50", "Chaos", "Cat Flap Regular", "Send 50 cats away.", 50, 3) { it.totalSacrificed },
        a("void_200", "Chaos", "Void Whisperer", "Send 200 cats away.", 200, 6) { it.totalSacrificed },
        // ---- daily treats
        a("streak_3", "Daily", "Regular Customer", "Reach a 3 day treat streak.", 3, 1) { it.dailyStreak },
        a("streak_7", "Daily", "Week of Treats", "Reach a 7 day treat streak.", 7, 3) { it.dailyStreak },
        a("streak_30", "Daily", "Devoted Keeper", "Reach a 30 day treat streak.", 30, 10) { it.dailyStreak },
        // ---- level and rooms
        a("level_5", "Progress", "Rising Keeper", "Reach level 5.", 5, 2) { Progression.level(it) },
        a("level_10", "Progress", "Seasoned Keeper", "Reach level 10.", 10, 4) { Progression.level(it) },
        a("level_20", "Progress", "Legendary Keeper", "Reach level 20.", 20, 8) { Progression.level(it) },
        a("rooms_3", "Progress", "Interior Designer", "Own 3 rooms.", 3, 3) { roomsOwned(it) },
        a("rooms_6", "Progress", "Property Tycoon", "Own 6 rooms.", 6, 6) { roomsOwned(it) },
    )

    private val byId: Map<String, AchievementDef> = all.associateBy { it.id }
    fun find(id: String): AchievementDef? = byId[id]

    fun isDone(p: PlayerProfile, def: AchievementDef): Boolean = def.progress(p) >= def.goal
    fun isClaimed(p: PlayerProfile, def: AchievementDef): Boolean = def.id in p.claimedAchievements
    fun isClaimable(p: PlayerProfile, def: AchievementDef): Boolean = isDone(p, def) && !isClaimed(p, def)

    fun claimable(p: PlayerProfile): List<AchievementDef> = all.filter { isClaimable(p, it) }
}
