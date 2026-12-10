package com.example.data

import android.content.Context
import android.util.Log
import com.example.game.CatCatalog
import com.example.game.CatEntity
import com.example.game.CatGenetics
import com.example.game.EggEntity
import com.example.game.MutationRarity
import com.example.game.PlayerProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import kotlin.random.Random

data class HatchOutcome(
    val cat: CatEntity,
    val newlyDiscoveredParts: List<String>,
    val newlyCompletedSetIds: List<String>,
    val bonusCatnipBills: Long,
)

/**
 * Local-only save. Everything lives in one JSON blob in SharedPreferences,
 * so there is no account, network or cloud dependency.
 */
class GameRepository(context: Context) {

    companion object {
        const val LOCAL_USER_ID = "local_player"
        private const val TAG = "GameRepository"
        private const val PREFS_NAME = "clustercat_save"
        private const val KEY_SAVE = "save_v1"
    }

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val lock = Any()

    private val profileFlow = MutableStateFlow<PlayerProfile?>(null)
    private val catsFlow = MutableStateFlow<List<CatEntity>>(emptyList())
    private val eggsFlow = MutableStateFlow<List<EggEntity>>(emptyList())

    init {
        load()
    }

    fun observeProfile(userId: String): Flow<PlayerProfile?> = profileFlow.asStateFlow()

    fun observeCats(userId: String): Flow<List<CatEntity>> = catsFlow.asStateFlow()

    fun observeEggs(userId: String): Flow<List<EggEntity>> = eggsFlow.asStateFlow()

    // ---------------------------------------------------------------- storage

    private fun load() {
        val raw = prefs.getString(KEY_SAVE, null) ?: return
        try {
            val root = JSONObject(raw)
            profileFlow.value = root.optJSONObject("profile")?.toProfile()
            catsFlow.value = root.optJSONArray("cats").toObjects { it.toCat() }
            eggsFlow.value = root.optJSONArray("eggs").toObjects { it.toEgg() }
                .sortedBy { it.slotIndex }
        } catch (e: Exception) {
            Log.e(TAG, "Could not read local save", e)
        }
    }

    private fun persist() {
        val root = JSONObject().apply {
            profileFlow.value?.let { put("profile", it.toJson()) }
            put("cats", JSONArray(catsFlow.value.map { it.toJson() }))
            put("eggs", JSONArray(eggsFlow.value.map { it.toJson() }))
        }
        prefs.edit().putString(KEY_SAVE, root.toString()).apply()
    }

    private inline fun <T> mutate(block: () -> T): Result<T> = try {
        val result = synchronized(lock) {
            val value = block()
            persist()
            value
        }
        Result.success(result)
    } catch (e: Exception) {
        Log.w(TAG, "Local write failed", e)
        Result.failure(e)
    }

    private fun currentProfile(): PlayerProfile =
        profileFlow.value ?: error("No save loaded yet")

    private fun newEggId(prefix: String) =
        "${prefix}_${UUID.randomUUID().toString().replace("-", "").take(14)}"

    // ------------------------------------------------------------------ game

    suspend fun ensureStarterNest(userId: String, rawDisplayName: String): Result<Unit> = mutate {
        if (profileFlow.value != null) return@mutate
        val safeName = rawDisplayName.trim().ifBlank { "Cat Keeper" }.take(50)
        profileFlow.value = PlayerProfile(
            id = userId,
            userId = userId,
            displayName = safeName,
            discoveredPartIds = listOf("head_classic", "body_loaf", "wing_fluffy_tail", "head_sprout"),
        )
        catsFlow.value = listOf(
            CatEntity(
                id = newEggId("starter_cat_1"),
                userId = userId,
                name = "Sir Biscuit",
                headId = "head_classic",
                bodyId = "body_loaf",
                wingId = "wing_fluffy_tail",
                rarity = MutationRarity.COMMON.name,
                posX = 0.34,
                posY = 0.48,
            ),
            CatEntity(
                id = newEggId("starter_cat_2"),
                userId = userId,
                name = "Sproutling",
                headId = "head_sprout",
                bodyId = "body_loaf",
                wingId = "wing_fluffy_tail",
                rarity = MutationRarity.COMMON.name,
                posX = 0.66,
                posY = 0.54,
            ),
        )
        eggsFlow.value = listOf(
            EggEntity(
                id = newEggId("starter_egg_1"),
                userId = userId,
                slotIndex = 0,
                rarity = MutationRarity.UNCOMMON.name,
                headId = "head_beanie",
                bodyId = "body_hoodie",
                wingId = "wing_fluffy_tail",
                durationSeconds = 4L,
                readyAtEpochMs = System.currentTimeMillis() + 3500L,
            )
        )
    }

    suspend fun spawnEgg(
        userId: String,
        slotIndex: Int,
        traits: CatGenetics.BredEggTraits,
        soupBoosted: Boolean = false,
    ): Result<Unit> = mutate {
        require(slotIndex in 0..5) { "Invalid egg slotIndex" }
        check(eggsFlow.value.none { it.slotIndex == slotIndex }) { "Egg slot already in use" }
        val duration = traits.durationSeconds.coerceIn(1L, 3600L)
        val egg = EggEntity(
            id = newEggId("egg"),
            userId = userId,
            slotIndex = slotIndex,
            rarity = traits.rarity.name,
            headId = traits.headId.take(40),
            bodyId = traits.bodyId.take(40),
            wingId = traits.wingId.take(40),
            durationSeconds = duration,
            readyAtEpochMs = System.currentTimeMillis() + duration * 1000L,
            soupBoosted = soupBoosted,
        )
        eggsFlow.value = (eggsFlow.value + egg).sortedBy { it.slotIndex }
    }

    suspend fun rushEgg(userId: String, egg: EggEntity, profile: PlayerProfile): Result<Unit> = mutate {
        val p = currentProfile()
        require(p.catnipBills >= 1L) { "Not enough Catnip Bills" }
        require(eggsFlow.value.any { it.id == egg.id }) { "Egg no longer exists" }
        eggsFlow.value = eggsFlow.value.map {
            if (it.id == egg.id) it.copy(readyAtEpochMs = 0L) else it
        }
        profileFlow.value = p.copy(catnipBills = (p.catnipBills - 1L).coerceAtLeast(0L))
    }

    suspend fun warmEgg(userId: String, egg: EggEntity, reduceMs: Long = 1500L): Result<Unit> = mutate {
        eggsFlow.value = eggsFlow.value.map {
            if (it.id == egg.id) {
                it.copy(readyAtEpochMs = (it.readyAtEpochMs - reduceMs).coerceAtLeast(0L))
            } else it
        }
    }

    suspend fun hatchEgg(
        userId: String,
        egg: EggEntity,
        profile: PlayerProfile,
        maxGeneration: Int,
    ): Result<HatchOutcome> = mutate {
        val p = currentProfile()
        require(eggsFlow.value.any { it.id == egg.id }) { "Egg no longer exists" }

        val cat = CatEntity(
            id = newEggId("cat"),
            userId = userId,
            name = CatGenetics.generateName().take(40),
            headId = egg.headId.take(40),
            bodyId = egg.bodyId.take(40),
            wingId = egg.wingId.take(40),
            rarity = MutationRarity.fromRaw(egg.rarity).name,
            generation = (maxGeneration + 1).coerceIn(1, 99999),
            pinned = false,
            posX = 0.22 + Random.nextDouble() * 0.56,
            posY = 0.28 + Random.nextDouble() * 0.44,
        )

        val oldSet = p.discoveredPartIds.toSet()
        val newParts = listOf(egg.headId, egg.bodyId, egg.wingId)
            .filter { it !in oldSet }
            .distinct()
        val updatedParts = (p.discoveredPartIds + newParts).distinct().take(150)
        val updatedSet = updatedParts.toSet()

        val newlyCompletedSets = CatCatalog.sets.filter { set ->
            val wasDone = set.headId in oldSet && set.bodyId in oldSet && set.wingId in oldSet
            val isNowDone = set.headId in updatedSet && set.bodyId in updatedSet && set.wingId in updatedSet
            !wasDone && isNowDone
        }
        val setBonusBills = newlyCompletedSets.sumOf { it.rewardBills }
        val hatchWhiskers = 10L + (p.charmWhiskersLevel * 3L)

        eggsFlow.value = eggsFlow.value.filterNot { it.id == egg.id }
        catsFlow.value = catsFlow.value + cat
        profileFlow.value = p.copy(
            whiskers = (p.whiskers + hatchWhiskers).coerceAtMost(100_000_000L),
            catnipBills = (p.catnipBills + setBonusBills).coerceAtMost(1_000_000L),
            totalHatched = (p.totalHatched + 1).coerceAtMost(10_000_000),
            discoveredPartIds = updatedParts,
        )

        HatchOutcome(
            cat = cat,
            newlyDiscoveredParts = newParts,
            newlyCompletedSetIds = newlyCompletedSets.map { it.id },
            bonusCatnipBills = setBonusBills,
        )
    }

    suspend fun sacrificeCat(userId: String, cat: CatEntity, profile: PlayerProfile): Result<Long> = mutate {
        val p = currentProfile()
        val stored = catsFlow.value.firstOrNull { it.id == cat.id }
            ?: error("Cat no longer exists")
        require(!stored.pinned) { "Pinned cats cannot be sacrificed" }

        val baseWhiskers = MutationRarity.fromRaw(stored.rarity).whiskerReward
        val multiplier = 1.0 + (p.charmWhiskersLevel * 0.15)
        val earned = (baseWhiskers * multiplier).toLong().coerceAtLeast(10L)

        catsFlow.value = catsFlow.value.filterNot { it.id == cat.id }
        profileFlow.value = p.copy(
            whiskers = (p.whiskers + earned).coerceAtMost(100_000_000L),
            totalSacrificed = (p.totalSacrificed + 1).coerceAtMost(10_000_000),
        )
        earned
    }

    suspend fun brewHairballSoup(
        userId: String,
        sacrificedCats: List<CatEntity>,
        slotIndex: Int,
        profile: PlayerProfile,
    ): Result<Unit> = mutate {
        val p = currentProfile()
        require(sacrificedCats.size == 3) { "Soup requires exactly 3 cats" }
        require(sacrificedCats.none { it.pinned }) { "Pinned cats cannot enter Hairball Soup" }
        require(slotIndex in 0..5)
        val ids = sacrificedCats.map { it.id }.toSet()
        require(catsFlow.value.count { it.id in ids } == 3) { "Some cats no longer exist" }
        check(eggsFlow.value.none { it.slotIndex == slotIndex }) { "Egg slot already in use" }

        val traits = CatGenetics.breedEgg(
            nestCats = sacrificedCats,
            mutationLevel = p.charmMutationLevel,
            speedLevel = p.charmSpeedLevel,
            soupBoosted = true,
            guaranteedRarityFloor = MutationRarity.RARE,
        )
        val duration = traits.durationSeconds.coerceIn(1L, 3600L)
        val egg = EggEntity(
            id = newEggId("soup_egg"),
            userId = userId,
            slotIndex = slotIndex,
            rarity = traits.rarity.name,
            headId = traits.headId.take(40),
            bodyId = traits.bodyId.take(40),
            wingId = traits.wingId.take(40),
            durationSeconds = duration,
            readyAtEpochMs = System.currentTimeMillis() + duration * 1000L,
            soupBoosted = true,
        )
        val bonusWhiskers = 45L + (p.charmWhiskersLevel * 10L)

        catsFlow.value = catsFlow.value.filterNot { it.id in ids }
        eggsFlow.value = (eggsFlow.value + egg).sortedBy { it.slotIndex }
        profileFlow.value = p.copy(
            whiskers = (p.whiskers + bonusWhiskers).coerceAtMost(100_000_000L),
            totalSacrificed = (p.totalSacrificed + 3).coerceAtMost(10_000_000),
        )
    }

    suspend fun toggleCatPinned(userId: String, cat: CatEntity): Result<Unit> = mutate {
        val stored = catsFlow.value.firstOrNull { it.id == cat.id } ?: error("Cat no longer exists")
        catsFlow.value = catsFlow.value.map {
            if (it.id == stored.id) it.copy(pinned = !stored.pinned) else it
        }
    }

    suspend fun claimDailyReward(
        userId: String,
        profile: PlayerProfile,
        todayEpochDay: Long,
        freeEggSlot: Int?,
    ): Result<Int> = mutate {
        val p = currentProfile()
        require(todayEpochDay > p.lastDailyClaimDay) { "Already claimed today" }

        val nextStreak = if (p.lastDailyClaimDay == todayEpochDay - 1L) {
            (p.dailyStreak + 1).coerceAtMost(36500)
        } else {
            1
        }
        val dayIndex = (nextStreak - 1) % 7
        val reward = CatCatalog.dailyRewards[dayIndex]

        profileFlow.value = p.copy(
            whiskers = (p.whiskers + reward.whiskers).coerceAtMost(100_000_000L),
            catnipBills = (p.catnipBills + reward.catnipBills).coerceAtMost(1_000_000L),
            dailyStreak = nextStreak,
            lastDailyClaimDay = todayEpochDay,
        )

        if (reward.grantsMysteryEgg && freeEggSlot != null &&
            eggsFlow.value.none { it.slotIndex == freeEggSlot }
        ) {
            val traits = CatGenetics.breedEgg(
                nestCats = emptyList(),
                mutationLevel = p.charmMutationLevel,
                speedLevel = p.charmSpeedLevel,
                soupBoosted = true,
                guaranteedRarityFloor = MutationRarity.EPIC,
            )
            val egg = EggEntity(
                id = newEggId("daily_egg"),
                userId = userId,
                slotIndex = freeEggSlot.coerceIn(0, 5),
                rarity = traits.rarity.name,
                headId = traits.headId.take(40),
                bodyId = traits.bodyId.take(40),
                wingId = traits.wingId.take(40),
                durationSeconds = 3L,
                readyAtEpochMs = System.currentTimeMillis() + 3000L,
                soupBoosted = true,
            )
            eggsFlow.value = (eggsFlow.value + egg).sortedBy { it.slotIndex }
        }
        dayIndex + 1
    }

    suspend fun claimCheevo(userId: String, cheevoId: String, profile: PlayerProfile): Result<Unit> = mutate {
        val p = currentProfile()
        val def = CatCatalog.cheevos.firstOrNull { it.id == cheevoId }
            ?: error("Unknown cheevo: $cheevoId")
        require(cheevoId !in p.claimedCheevoIds) { "Already claimed" }

        profileFlow.value = p.copy(
            claimedCheevoIds = (p.claimedCheevoIds + cheevoId).distinct().take(50),
            catnipBills = (p.catnipBills + def.rewardBills).coerceAtMost(1_000_000L),
            whiskers = (p.whiskers + def.rewardWhiskers).coerceAtMost(100_000_000L),
        )
    }

    suspend fun upgradeCharm(userId: String, charmId: String, profile: PlayerProfile): Result<Unit> = mutate {
        val p = currentProfile()
        val def = CatCatalog.charms.firstOrNull { it.id == charmId }
            ?: error("Unknown charm: $charmId")

        val currentLevel = when (charmId) {
            "mutation" -> p.charmMutationLevel
            "speed" -> p.charmSpeedLevel
            "capacity" -> p.charmCapacityLevel
            "whiskers" -> p.charmWhiskersLevel
            else -> error("Invalid charm")
        }
        require(currentLevel < def.maxLevel) { "Charm already maxed" }
        val cost = def.baseCostWhiskers * (currentLevel + 1)
        require(p.whiskers >= cost) { "Not enough Whiskers" }

        val next = currentLevel + 1
        val paid = p.copy(whiskers = (p.whiskers - cost).coerceAtLeast(0L))
        profileFlow.value = when (charmId) {
            "mutation" -> paid.copy(charmMutationLevel = next)
            "speed" -> paid.copy(charmSpeedLevel = next)
            "capacity" -> paid.copy(
                charmCapacityLevel = next,
                nestCapacity = (12 + next * 2).coerceIn(10, 40),
            )
            else -> paid.copy(charmWhiskersLevel = next)
        }
    }
}

// ------------------------------------------------------------- JSON helpers

private fun <T> JSONArray?.toObjects(map: (JSONObject) -> T): List<T> {
    if (this == null) return emptyList()
    return (0 until length()).mapNotNull { optJSONObject(it)?.let(map) }
}

private fun JSONArray?.toStringList(): List<String> {
    if (this == null) return emptyList()
    return (0 until length()).map { getString(it) }
}

private fun PlayerProfile.toJson() = JSONObject().apply {
    put("id", id)
    put("userId", userId)
    put("displayName", displayName)
    put("whiskers", whiskers)
    put("catnipBills", catnipBills)
    put("nestCapacity", nestCapacity)
    put("totalHatched", totalHatched)
    put("totalSacrificed", totalSacrificed)
    put("dailyStreak", dailyStreak)
    put("lastDailyClaimDay", lastDailyClaimDay)
    put("charmMutationLevel", charmMutationLevel)
    put("charmSpeedLevel", charmSpeedLevel)
    put("charmCapacityLevel", charmCapacityLevel)
    put("charmWhiskersLevel", charmWhiskersLevel)
    put("discoveredPartIds", JSONArray(discoveredPartIds))
    put("claimedCheevoIds", JSONArray(claimedCheevoIds))
}

private fun JSONObject.toProfile(): PlayerProfile {
    val d = PlayerProfile()
    return PlayerProfile(
        id = optString("id", d.id),
        userId = optString("userId", d.userId),
        displayName = optString("displayName", d.displayName),
        whiskers = optLong("whiskers", d.whiskers),
        catnipBills = optLong("catnipBills", d.catnipBills),
        nestCapacity = optInt("nestCapacity", d.nestCapacity),
        totalHatched = optInt("totalHatched", d.totalHatched),
        totalSacrificed = optInt("totalSacrificed", d.totalSacrificed),
        dailyStreak = optInt("dailyStreak", d.dailyStreak),
        lastDailyClaimDay = optLong("lastDailyClaimDay", d.lastDailyClaimDay),
        charmMutationLevel = optInt("charmMutationLevel", d.charmMutationLevel),
        charmSpeedLevel = optInt("charmSpeedLevel", d.charmSpeedLevel),
        charmCapacityLevel = optInt("charmCapacityLevel", d.charmCapacityLevel),
        charmWhiskersLevel = optInt("charmWhiskersLevel", d.charmWhiskersLevel),
        discoveredPartIds = optJSONArray("discoveredPartIds").toStringList(),
        claimedCheevoIds = optJSONArray("claimedCheevoIds").toStringList(),
    )
}

private fun CatEntity.toJson() = JSONObject().apply {
    put("id", id)
    put("userId", userId)
    put("name", name)
    put("headId", headId)
    put("bodyId", bodyId)
    put("wingId", wingId)
    put("rarity", rarity)
    put("generation", generation)
    put("pinned", pinned)
    put("posX", posX)
    put("posY", posY)
}

private fun JSONObject.toCat(): CatEntity {
    val d = CatEntity()
    return CatEntity(
        id = optString("id", d.id),
        userId = optString("userId", d.userId),
        name = optString("name", d.name),
        headId = optString("headId", d.headId),
        bodyId = optString("bodyId", d.bodyId),
        wingId = optString("wingId", d.wingId),
        rarity = optString("rarity", d.rarity),
        generation = optInt("generation", d.generation),
        pinned = optBoolean("pinned", d.pinned),
        posX = optDouble("posX", d.posX),
        posY = optDouble("posY", d.posY),
    )
}

private fun EggEntity.toJson() = JSONObject().apply {
    put("id", id)
    put("userId", userId)
    put("slotIndex", slotIndex)
    put("rarity", rarity)
    put("headId", headId)
    put("bodyId", bodyId)
    put("wingId", wingId)
    put("durationSeconds", durationSeconds)
    put("readyAtEpochMs", readyAtEpochMs)
    put("soupBoosted", soupBoosted)
}

private fun JSONObject.toEgg(): EggEntity {
    val d = EggEntity()
    return EggEntity(
        id = optString("id", d.id),
        userId = optString("userId", d.userId),
        slotIndex = optInt("slotIndex", d.slotIndex),
        rarity = optString("rarity", d.rarity),
        headId = optString("headId", d.headId),
        bodyId = optString("bodyId", d.bodyId),
        wingId = optString("wingId", d.wingId),
        durationSeconds = optLong("durationSeconds", d.durationSeconds),
        readyAtEpochMs = optLong("readyAtEpochMs", d.readyAtEpochMs),
        soupBoosted = optBoolean("soupBoosted", d.soupBoosted),
    )
}
