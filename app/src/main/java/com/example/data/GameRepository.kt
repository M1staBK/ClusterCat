package com.example.data

import android.content.Context
import com.example.R
import com.example.game.CatCatalog
import com.example.game.CatEntity
import com.example.game.CatGenetics
import com.example.game.EggEntity
import com.example.game.MutationRarity
import com.example.game.PlayerProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.UUID
import kotlin.random.Random

data class HatchOutcome(
    val cat: CatEntity,
    val newlyDiscoveredParts: List<String>,
    val newlyCompletedSetIds: List<String>,
    val bonusCatnipBills: Long,
)

class GameRepository(
    private val databaseId: String,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        context.applicationContext.getString(R.string.firestore_database_id)
    )

    private val db: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance(databaseId)
    }

    private suspend fun getDb(): FirebaseFirestore = withContext(Dispatchers.IO) { db }

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)
    private fun catsCol(uid: String) = userDoc(uid).collection("cats")
    private fun eggsCol(uid: String) = userDoc(uid).collection("eggs")

    fun observeProfile(userId: String): Flow<Pair<PlayerProfile?, Boolean>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val firestore = getDb()
        val path = "users/$uid"
        emitAll(
            firestore.collection("users").document(uid).snapshots(MetadataChanges.INCLUDE)
                .map { snapshot ->
                    val profile = snapshot.toObject(
                        PlayerProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                    profile to snapshot.metadata.hasPendingWrites()
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeCats(userId: String): Flow<List<CatEntity>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val firestore = getDb()
        val path = "users/$uid/cats"
        emitAll(
            firestore.collection("users").document(uid).collection("cats").snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CatEntity::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeEggs(userId: String): Flow<List<EggEntity>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val firestore = getDb()
        val path = "users/$uid/eggs"
        emitAll(
            firestore.collection("users").document(uid).collection("eggs").snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        EggEntity::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.slotIndex }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureStarterNest(userId: String, rawDisplayName: String): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val firestore = getDb()
            val existing = firestore.collection("users").document(uid).get().await()
            if (existing.exists()) {
                return Result.success(Unit)
            }
            val safeName = rawDisplayName.trim().ifBlank { "Cat Keeper" }.take(50)
            val now = System.currentTimeMillis()
            val starterProfile = mapOf(
                "userId" to uid,
                "displayName" to safeName,
                "whiskers" to 120L,
                "catnipBills" to 3L,
                "nestCapacity" to 12,
                "totalHatched" to 0,
                "totalSacrificed" to 0,
                "dailyStreak" to 0,
                "lastDailyClaimDay" to 0L,
                "charmMutationLevel" to 0,
                "charmSpeedLevel" to 0,
                "charmCapacityLevel" to 0,
                "charmWhiskersLevel" to 0,
                "discoveredPartIds" to listOf("head_classic", "body_loaf", "wing_fluffy_tail", "head_sprout"),
                "claimedCheevoIds" to emptyList<String>(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )

            val cat1Id = "starter_cat_1_${UUID.randomUUID().toString().take(8)}"
            val cat2Id = "starter_cat_2_${UUID.randomUUID().toString().take(8)}"
            val egg1Id = "starter_egg_1_${UUID.randomUUID().toString().take(8)}"

            val cat1 = mapOf(
                "userId" to uid,
                "name" to "Sir Biscuit",
                "headId" to "head_classic",
                "bodyId" to "body_loaf",
                "wingId" to "wing_fluffy_tail",
                "rarity" to MutationRarity.COMMON.name,
                "generation" to 1,
                "pinned" to false,
                "posX" to 0.34,
                "posY" to 0.48,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            val cat2 = mapOf(
                "userId" to uid,
                "name" to "Sproutling",
                "headId" to "head_sprout",
                "bodyId" to "body_loaf",
                "wingId" to "wing_fluffy_tail",
                "rarity" to MutationRarity.COMMON.name,
                "generation" to 1,
                "pinned" to false,
                "posX" to 0.66,
                "posY" to 0.54,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            val egg1 = mapOf(
                "userId" to uid,
                "slotIndex" to 0,
                "rarity" to MutationRarity.UNCOMMON.name,
                "headId" to "head_beanie",
                "bodyId" to "body_hoodie",
                "wingId" to "wing_fluffy_tail",
                "durationSeconds" to 4L,
                "readyAtEpochMs" to now + 3500L,
                "soupBoosted" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )

            db.runBatch { batch ->
                batch.set(userDoc(uid), starterProfile)
                batch.set(catsCol(uid).document(cat1Id), cat1)
                batch.set(catsCol(uid).document(cat2Id), cat2)
                batch.set(eggsCol(uid).document(egg1Id), egg1)
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun spawnEgg(
        userId: String,
        slotIndex: Int,
        traits: CatGenetics.BredEggTraits,
        soupBoosted: Boolean = false,
    ): Result<Unit> {
        val eggId = "egg_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val docPath = "users/$userId/eggs/$eggId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(slotIndex in 0..5) { "Invalid egg slotIndex" }
            val now = System.currentTimeMillis()
            val payload = mapOf(
                "userId" to uid,
                "slotIndex" to slotIndex,
                "rarity" to traits.rarity.name,
                "headId" to traits.headId.take(40),
                "bodyId" to traits.bodyId.take(40),
                "wingId" to traits.wingId.take(40),
                "durationSeconds" to traits.durationSeconds.coerceIn(1L, 3600L),
                "readyAtEpochMs" to now + traits.durationSeconds * 1000L,
                "soupBoosted" to soupBoosted,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            eggsCol(uid).document(eggId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun rushEgg(userId: String, egg: EggEntity, profile: PlayerProfile): Result<Unit> {
        val docPath = "users/$userId/eggs/${egg.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(egg.id.isNotBlank())
            require(profile.catnipBills >= 1L) { "Not enough Catnip Bills" }

            db.runBatch { batch ->
                batch.update(
                    eggsCol(uid).document(egg.id),
                    mapOf(
                        "readyAtEpochMs" to 0L,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                batch.update(
                    userDoc(uid),
                    mapOf(
                        "catnipBills" to (profile.catnipBills - 1L).coerceAtLeast(0L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun warmEgg(userId: String, egg: EggEntity, reduceMs: Long = 1500L): Result<Unit> {
        val docPath = "users/$userId/eggs/${egg.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(egg.id.isNotBlank())
            val nextReady = (egg.readyAtEpochMs - reduceMs).coerceAtLeast(0L)
            eggsCol(uid).document(egg.id).update(
                mapOf(
                    "readyAtEpochMs" to nextReady,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun hatchEgg(
        userId: String,
        egg: EggEntity,
        profile: PlayerProfile,
        maxGeneration: Int,
    ): Result<HatchOutcome> {
        val catId = "cat_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val docPath = "users/$userId/cats/$catId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(egg.id.isNotBlank())

            val catName = CatGenetics.generateName().take(40)
            val posX = 0.22 + Random.nextDouble() * 0.56
            val posY = 0.28 + Random.nextDouble() * 0.44
            val gen = (maxGeneration + 1).coerceIn(1, 99999)

            val catPayload = mapOf(
                "userId" to uid,
                "name" to catName,
                "headId" to egg.headId.take(40),
                "bodyId" to egg.bodyId.take(40),
                "wingId" to egg.wingId.take(40),
                "rarity" to MutationRarity.fromRaw(egg.rarity).name,
                "generation" to gen,
                "pinned" to false,
                "posX" to posX,
                "posY" to posY,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )

            val oldSet = profile.discoveredPartIds.toSet()
            val candidateParts = listOf(egg.headId, egg.bodyId, egg.wingId)
            val newParts = candidateParts.filter { it !in oldSet }.distinct()
            val updatedParts = (profile.discoveredPartIds + newParts).distinct().take(150)
            val updatedSet = updatedParts.toSet()

            val newlyCompletedSets = CatCatalog.sets.filter { set ->
                val wasDone = set.headId in oldSet && set.bodyId in oldSet && set.wingId in oldSet
                val isNowDone = set.headId in updatedSet && set.bodyId in updatedSet && set.wingId in updatedSet
                !wasDone && isNowDone
            }
            val setBonusBills = newlyCompletedSets.sumOf { it.rewardBills }
            val hatchWhiskers = 10L + (profile.charmWhiskersLevel * 3L)

            db.runBatch { batch ->
                batch.delete(eggsCol(uid).document(egg.id))
                batch.set(catsCol(uid).document(catId), catPayload)
                batch.update(
                    userDoc(uid),
                    mapOf(
                        "whiskers" to (profile.whiskers + hatchWhiskers).coerceAtMost(100_000_000L),
                        "catnipBills" to (profile.catnipBills + setBonusBills).coerceAtMost(1_000_000L),
                        "totalHatched" to (profile.totalHatched + 1).coerceAtMost(10_000_000),
                        "discoveredPartIds" to updatedParts,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }.await()

            val createdCat = CatEntity(
                id = catId,
                userId = uid,
                name = catName,
                headId = egg.headId,
                bodyId = egg.bodyId,
                wingId = egg.wingId,
                rarity = MutationRarity.fromRaw(egg.rarity).name,
                generation = gen,
                pinned = false,
                posX = posX,
                posY = posY,
            )

            Result.success(
                HatchOutcome(
                    cat = createdCat,
                    newlyDiscoveredParts = newParts,
                    newlyCompletedSetIds = newlyCompletedSets.map { it.id },
                    bonusCatnipBills = setBonusBills,
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun sacrificeCat(userId: String, cat: CatEntity, profile: PlayerProfile): Result<Long> {
        val docPath = "users/$userId/cats/${cat.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(cat.id.isNotBlank())
            require(!cat.pinned) { "Pinned cats cannot be sacrificed" }

            val baseWhiskers = MutationRarity.fromRaw(cat.rarity).whiskerReward
            val multiplier = 1.0 + (profile.charmWhiskersLevel * 0.15)
            val earned = (baseWhiskers * multiplier).toLong().coerceAtLeast(10L)

            db.runBatch { batch ->
                batch.delete(catsCol(uid).document(cat.id))
                batch.update(
                    userDoc(uid),
                    mapOf(
                        "whiskers" to (profile.whiskers + earned).coerceAtMost(100_000_000L),
                        "totalSacrificed" to (profile.totalSacrificed + 1).coerceAtMost(10_000_000),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }.await()
            Result.success(earned)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun brewHairballSoup(
        userId: String,
        sacrificedCats: List<CatEntity>,
        slotIndex: Int,
        profile: PlayerProfile,
    ): Result<Unit> {
        val eggId = "soup_egg_${UUID.randomUUID().toString().replace("-", "").take(14)}"
        val docPath = "users/$userId/eggs/$eggId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(sacrificedCats.size == 3) { "Soup requires exactly 3 cats" }
            require(sacrificedCats.none { it.pinned }) { "Pinned cats cannot enter Hairball Soup" }
            require(slotIndex in 0..5)

            val traits = CatGenetics.breedEgg(
                nestCats = sacrificedCats,
                mutationLevel = profile.charmMutationLevel,
                speedLevel = profile.charmSpeedLevel,
                soupBoosted = true,
                guaranteedRarityFloor = MutationRarity.RARE,
            )
            val now = System.currentTimeMillis()
            val eggPayload = mapOf(
                "userId" to uid,
                "slotIndex" to slotIndex,
                "rarity" to traits.rarity.name,
                "headId" to traits.headId.take(40),
                "bodyId" to traits.bodyId.take(40),
                "wingId" to traits.wingId.take(40),
                "durationSeconds" to traits.durationSeconds.coerceIn(1L, 3600L),
                "readyAtEpochMs" to now + traits.durationSeconds * 1000L,
                "soupBoosted" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            val bonusWhiskers = 45L + (profile.charmWhiskersLevel * 10L)

            db.runBatch { batch ->
                sacrificedCats.forEach { batch.delete(catsCol(uid).document(it.id)) }
                batch.set(eggsCol(uid).document(eggId), eggPayload)
                batch.update(
                    userDoc(uid),
                    mapOf(
                        "whiskers" to (profile.whiskers + bonusWhiskers).coerceAtMost(100_000_000L),
                        "totalSacrificed" to (profile.totalSacrificed + 3).coerceAtMost(10_000_000),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleCatPinned(userId: String, cat: CatEntity): Result<Unit> {
        val docPath = "users/$userId/cats/${cat.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(cat.id.isNotBlank())
            catsCol(uid).document(cat.id).update(
                mapOf(
                    "pinned" to !cat.pinned,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun claimDailyReward(
        userId: String,
        profile: PlayerProfile,
        todayEpochDay: Long,
        freeEggSlot: Int?,
    ): Result<Int> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(todayEpochDay > profile.lastDailyClaimDay) { "Already claimed today" }

            val nextStreak = if (profile.lastDailyClaimDay == todayEpochDay - 1L) {
                (profile.dailyStreak + 1).coerceAtMost(36500)
            } else {
                1
            }
            val dayIndex = ((nextStreak - 1) % 7)
            val reward = CatCatalog.dailyRewards[dayIndex]

            db.runBatch { batch ->
                batch.update(
                    userDoc(uid),
                    mapOf(
                        "whiskers" to (profile.whiskers + reward.whiskers).coerceAtMost(100_000_000L),
                        "catnipBills" to (profile.catnipBills + reward.catnipBills).coerceAtMost(1_000_000L),
                        "dailyStreak" to nextStreak,
                        "lastDailyClaimDay" to todayEpochDay,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                if (reward.grantsMysteryEgg && freeEggSlot != null) {
                    val traits = CatGenetics.breedEgg(
                        nestCats = emptyList(),
                        mutationLevel = profile.charmMutationLevel,
                        speedLevel = profile.charmSpeedLevel,
                        soupBoosted = true,
                        guaranteedRarityFloor = MutationRarity.EPIC,
                    )
                    val eggId = "daily_egg_${UUID.randomUUID().toString().replace("-", "").take(14)}"
                    batch.set(
                        eggsCol(uid).document(eggId),
                        mapOf(
                            "userId" to uid,
                            "slotIndex" to freeEggSlot.coerceIn(0, 5),
                            "rarity" to traits.rarity.name,
                            "headId" to traits.headId.take(40),
                            "bodyId" to traits.bodyId.take(40),
                            "wingId" to traits.wingId.take(40),
                            "durationSeconds" to 3L,
                            "readyAtEpochMs" to System.currentTimeMillis() + 3000L,
                            "soupBoosted" to true,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                }
            }.await()
            Result.success(dayIndex + 1)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun claimCheevo(userId: String, cheevoId: String, profile: PlayerProfile): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val def = CatCatalog.cheevos.firstOrNull { it.id == cheevoId }
                ?: error("Unknown cheevo: $cheevoId")
            require(cheevoId !in profile.claimedCheevoIds) { "Already claimed" }

            val updatedClaimed = (profile.claimedCheevoIds + cheevoId).distinct().take(50)
            userDoc(uid).update(
                mapOf(
                    "claimedCheevoIds" to updatedClaimed,
                    "catnipBills" to (profile.catnipBills + def.rewardBills).coerceAtMost(1_000_000L),
                    "whiskers" to (profile.whiskers + def.rewardWhiskers).coerceAtMost(100_000_000L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upgradeCharm(userId: String, charmId: String, profile: PlayerProfile): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val def = CatCatalog.charms.firstOrNull { it.id == charmId }
                ?: error("Unknown charm: $charmId")

            val currentLevel = when (charmId) {
                "mutation" -> profile.charmMutationLevel
                "speed" -> profile.charmSpeedLevel
                "capacity" -> profile.charmCapacityLevel
                "whiskers" -> profile.charmWhiskersLevel
                else -> error("Invalid charm")
            }
            require(currentLevel < def.maxLevel) { "Charm already maxed" }
            val cost = def.baseCostWhiskers * (currentLevel + 1)
            require(profile.whiskers >= cost) { "Not enough Whiskers" }

            val fieldName = when (charmId) {
                "mutation" -> "charmMutationLevel"
                "speed" -> "charmSpeedLevel"
                "capacity" -> "charmCapacityLevel"
                else -> "charmWhiskersLevel"
            }

            val updates = mutableMapOf<String, Any>(
                "whiskers" to (profile.whiskers - cost).coerceAtLeast(0L),
                fieldName to (currentLevel + 1),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (charmId == "capacity") {
                updates["nestCapacity"] = (12 + (currentLevel + 1) * 2).coerceIn(10, 40)
            }

            userDoc(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }
}
