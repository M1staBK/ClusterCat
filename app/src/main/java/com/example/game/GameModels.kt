package com.example.game

data class PlayerProfile(
    val id: String = "",
    val userId: String = "",
    val displayName: String = "Cat Keeper",
    val whiskers: Long = 150L,
    val yarn: Long = 3L,
    val nestCapacity: Int = 16,
    val totalHatched: Int = 0,
    val totalSacrificed: Int = 0,
    val dailyStreak: Int = 0,
    val lastDailyClaimDay: Long = 0L,
    /** Ids of every cat species the player has hatched at least once. */
    val discoveredCatIds: List<String> = emptyList(),
    // ---- lobby room customization
    val wallId: String = "wall_cream",
    val floorId: String = "floor_wood",
    /** One entry per decor slot that is currently filled (window, wall, left, right, rug). */
    val decorIds: List<String> = listOf("window_day", "rug_round"),
    /** Room items bought with Whiskers (free items are always unlocked). */
    val unlockedRoomIds: List<String> = emptyList(),
)

/** A cat living in the nest. Its look comes entirely from its species. */
data class CatEntity(
    val id: String = "",
    val userId: String = "",
    val speciesId: String = "sir_biscuit",
    val generation: Int = 1,
    val pinned: Boolean = false,
    val posX: Double = 0.5,
    val posY: Double = 0.5,
    /** Cats in the carrying box are saved but do not occupy the active room. */
    val inStorage: Boolean = false,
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
