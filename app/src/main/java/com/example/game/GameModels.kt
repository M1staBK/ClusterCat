package com.example.game

data class PlayerProfile(
    val id: String = "",
    val userId: String = "",
    val displayName: String = "Cat Keeper",
    val whiskers: Long = 150L,
    val yarn: Long = 3L,
    val nestCapacity: Int = 25,
    val totalHatched: Int = 0,
    val totalSacrificed: Int = 0,
    val dailyStreak: Int = 0,
    val lastDailyClaimDay: Long = 0L,
    /** Ids of every cat species the player has hatched at least once. */
    val discoveredCatIds: List<String> = emptyList(),
    // ---- lobby room look
    /** Which room variant is on screen (see [RoomVariants]). */
    val roomId: String = RoomVariants.DEFAULT_ID,
    /** Room variants bought with fish or unlocked by playing in their season. They stay forever. */
    val unlockedRooms: List<String> = emptyList(),
)

/** A cat living in the nest. Its look comes entirely from its species. */
data class CatEntity(
    val id: String = "",
    val userId: String = "",
    val speciesId: String = "sir_biscuit",
    val generation: Int = 1,
    val pinned: Boolean = false,
    /** Where the cat stands on the floor: 0..1 across, 0..1 from the back wall to the front. */
    val posX: Double = 0.5,
    val posY: Double = 0.5,
    /** Sleeping in the cat carrier instead of walking around the room. */
    val stored: Boolean = false,
)

/** An egg laid in the nest. It never opens by itself: the player has to tap it. */
data class EggEntity(
    val id: String = "",
    val userId: String = "",
    val slotIndex: Int = 0,
    val speciesId: String = "sir_biscuit",
    val durationSeconds: Long = 5L,
    val readyAtEpochMs: Long = 0L,
    val soupBoosted: Boolean = false,
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
