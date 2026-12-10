package com.example.game

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class PlayerProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Cat Keeper",
    val whiskers: Long = 120L,
    val catnipBills: Long = 3L,
    val nestCapacity: Int = 12,
    val totalHatched: Int = 0,
    val totalSacrificed: Int = 0,
    val dailyStreak: Int = 0,
    val lastDailyClaimDay: Long = 0L,
    val charmMutationLevel: Int = 0,
    val charmSpeedLevel: Int = 0,
    val charmCapacityLevel: Int = 0,
    val charmWhiskersLevel: Int = 0,
    val discoveredPartIds: List<String> = emptyList(),
    val claimedCheevoIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CatEntity(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "Tabby",
    val headId: String = "head_classic",
    val bodyId: String = "body_loaf",
    val wingId: String = "wing_fluffy_tail",
    val rarity: String = "COMMON",
    val generation: Int = 1,
    val pinned: Boolean = false,
    val posX: Double = 0.5,
    val posY: Double = 0.5,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class EggEntity(
    @DocumentId val id: String = "",
    val userId: String = "",
    val slotIndex: Int = 0,
    val rarity: String = "COMMON",
    val headId: String = "head_classic",
    val bodyId: String = "body_loaf",
    val wingId: String = "wing_fluffy_tail",
    val durationSeconds: Long = 5L,
    val readyAtEpochMs: Long = 0L,
    val soupBoosted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
