package com.example.game

data class PlayerProfile(
    val id: String = "",
    val userId: String = "",
    val displayName: String = "Cat Keeper",
    /** Fish bones: the everyday currency. (Saved as "whiskers" so old saves keep working.) */
    val whiskers: Long = 150L,
    /** Yarn: the premium currency. */
    val yarn: Long = 3L,
    /** Mutation tonics bought in the shop: each one makes the next breeding much likelier to mutate. */
    val tonics: Int = 0,
    val nestCapacity: Int = 25,
    val totalHatched: Int = 0,
    val totalSacrificed: Int = 0,
    val dailyStreak: Int = 0,
    val lastDailyClaimDay: Long = 0L,
    /** Ids of every cat species the player has hatched at least once. */
    val discoveredCatIds: List<String> = emptyList(),
    /** Cats found in their Holo form. A set starts its Holo round once every plain cat of it is found. */
    val discoveredHoloIds: List<String> = emptyList(),
    /** Cats found in their Gilded form. A set starts its Gilded round once its Holo round is done. */
    val discoveredGildedIds: List<String> = emptyList(),
    /** Ids of the achievements whose yarn reward was already collected. */
    val claimedAchievements: List<String> = emptyList(),
    /** How many eggs were bred (for achievements). */
    val totalBred: Int = 0,
    /** Redeem codes already used on this save (each works once). */
    val redeemedCodes: List<String> = emptyList(),
    // ---- lobby room look
    /** Which room variant is on screen (see [RoomVariants]). */
    val roomId: String = RoomVariants.DEFAULT_ID,
    /** Room variants bought with fish or unlocked by playing in their season. They stay forever. */
    val unlockedRooms: List<String> = emptyList(),
    /** Own wall and floor picks. Empty means "the one that belongs to the room theme". */
    val wallId: String = "",
    val floorId: String = "",
    /** What stands in the three decoration spots: left, right, wall. Empty = nothing. */
    val decor: List<String> = listOf("", "", ""),
    /** Look of each of the four beds (see [BedLooks]) and of the storage carrier (see [CrateLooks]). */
    val bedLooks: List<String> = BedLooks.defaults,
    val crateLook: String = "orig",
)

/**
 * A cat living in the nest. It is built from three parts (head, body, tail). Each part comes from
 * a cat species, so a cat can be a hybrid. [speciesId] is the body species (kept for old saves and
 * for anything that only needs "the" species). The part ids are empty on saves from before breeding.
 */
data class CatEntity(
    val id: String = "",
    val userId: String = "",
    val speciesId: String = "sir_biscuit",
    val headId: String = "",
    val tailId: String = "",
    /** True when one of the parts came from a mutation (a set neither parent belonged to). */
    val mutant: Boolean = false,
    val generation: Int = 1,
    val pinned: Boolean = false,
    /** Where the cat stands on the floor: 0..1 across, 0..1 from the back wall to the front. */
    val posX: Double = 0.5,
    val posY: Double = 0.5,
    /** Sleeping in the cat carrier instead of walking around the room. */
    val stored: Boolean = false,
    /** 0 plain, 1 holographic, 2 gilded. */
    val finish: Int = 0,
) {
    val headPart: String get() = headId.ifEmpty { speciesId }
    val bodyPart: String get() = speciesId
    val tailPart: String get() = tailId.ifEmpty { speciesId }

    /** A "complete" cat: head, body and tail all come from the same species. */
    val isPure: Boolean get() = headPart == bodyPart && bodyPart == tailPart
}

/** An egg laid in the nest. It never opens by itself: the player has to tap it. */
data class EggEntity(
    val id: String = "",
    val userId: String = "",
    val slotIndex: Int = 0,
    val speciesId: String = "sir_biscuit",
    val headId: String = "",
    val tailId: String = "",
    val mutant: Boolean = false,
    val durationSeconds: Long = 5L,
    val readyAtEpochMs: Long = 0L,
    val soupBoosted: Boolean = false,
) {
    val headPart: String get() = headId.ifEmpty { speciesId }
    val tailPart: String get() = tailId.ifEmpty { speciesId }

    /** The egg is as rare as the parts inside it. */
    val rarity: MutationRarity get() = CatGenetics.eggRarity(headPart, speciesId, tailPart)
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
