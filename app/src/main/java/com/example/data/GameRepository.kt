package com.example.data

import android.content.Context
import android.util.Log
import com.example.game.CatCatalog
import com.example.game.CatEntity
import com.example.game.CatGenetics
import com.example.game.DecorSlot
import com.example.game.EggEntity
import com.example.game.PlayerProfile
import com.example.game.RoomCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import kotlin.random.Random

data class HatchOutcome(
    val cat: CatEntity,
    val isNewSpecies: Boolean,
    val newlyCompletedSetIds: List<String>,
    val bonusYarn: Long,
    val spawnedCats: List<CatEntity> = listOf(cat),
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
        private const val KEY_SAVE = "save_v2"
        private const val KEY_SAVE_LEGACY = "save_v1"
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
        val rawV2 = prefs.getString(KEY_SAVE, null)
        val raw = rawV2 ?: prefs.getString(KEY_SAVE_LEGACY, null) ?: return
        try {
            val root = JSONObject(raw)
            var profile = root.optJSONObject("profile")?.toProfile()
            var cats = root.optJSONArray("cats").toCats()
            val eggs = root.optJSONArray("eggs").toEggs().sortedBy { it.slotIndex }
            if (profile != null && rawV2 == null) {
                // Old v1 save: cats used loose head/body/tail parts, so keep the currencies and
                // streak but start a fresh nest with the new cat species.
                cats = starterCats(profile.userId.ifBlank { LOCAL_USER_ID })
            }
            if (profile != null) {
                val known = profile.discoveredCatIds.toMutableSet()
                cats.forEach { known.add(it.speciesId) }
                profile = profile.copy(discoveredCatIds = known.toList())
            }
            profileFlow.value = profile
            catsFlow.value = cats
            eggsFlow.value = eggs
            if (rawV2 == null) persist()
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

    private fun starterCats(userId: String): List<CatEntity> = listOf(
        CatEntity(
            id = newEggId("starter_cat_1"),
            userId = userId,
            speciesId = "sir_biscuit",
            posX = 0.30,
            posY = 0.45,
        ),
        CatEntity(
            id = newEggId("starter_cat_2"),
            userId = userId,
            speciesId = "mittens",
            posX = 0.68,
            posY = 0.62,
        ),
    )

    suspend fun ensureStarterNest(userId: String, rawDisplayName: String): Result<Unit> = mutate {
        if (profileFlow.value != null) return@mutate
        val safeName = rawDisplayName.trim().ifBlank { "Cat Keeper" }.take(50)
        val cats = starterCats(userId)
        profileFlow.value = PlayerProfile(
            id = userId,
            userId = userId,
            displayName = safeName,
            discoveredCatIds = cats.map { it.speciesId },
        )
        catsFlow.value = cats
        eggsFlow.value = listOf(
            EggEntity(
                id = newEggId("starter_egg_1"),
                userId = userId,
                slotIndex = 0,
                speciesId = "alley_al",
                durationSeconds = 4L,
                readyAtEpochMs = System.currentTimeMillis() + 3500L,
            )
        )
    }

    suspend fun spawnEgg(
        userId: String,
        slotIndex: Int,
        traits: CatGenetics.BredEgg,
        soupBoosted: Boolean = false,
    ): Result<Unit> = mutate {
        require(slotIndex in 0..5) { "Invalid egg slotIndex" }
        check(eggsFlow.value.none { it.slotIndex == slotIndex }) { "Egg slot already in use" }
        val duration = traits.durationSeconds.coerceIn(1L, 3600L)
        val egg = EggEntity(
            id = newEggId("egg"),
            userId = userId,
            slotIndex = slotIndex,
            speciesId = traits.speciesId,
            durationSeconds = duration,
            readyAtEpochMs = System.currentTimeMillis() + duration * 1000L,
            soupBoosted = soupBoosted,
        )
        eggsFlow.value = (eggsFlow.value + egg).sortedBy { it.slotIndex }
    }

    /** Makes an egg ready to open (it still has to be tapped to hatch). */
    suspend fun rushEgg(userId: String, egg: EggEntity, profile: PlayerProfile): Result<Unit> = mutate {
        val p = currentProfile()
        require(p.yarn >= 1L) { "Not enough Yarn" }
        require(eggsFlow.value.any { it.id == egg.id }) { "Egg no longer exists" }
        eggsFlow.value = eggsFlow.value.map {
            if (it.id == egg.id) it.copy(readyAtEpochMs = 0L) else it
        }
        profileFlow.value = p.copy(yarn = (p.yarn - 1L).coerceAtLeast(0L))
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

        val species = CatCatalog.getCat(egg.speciesId)
        val set = CatCatalog.getSet(species.setId)
        // A hatch releases a little trio from the same collection. Species are shuffled
        // independently so repeated eggs still produce different combinations.
        val trioDefs = (set.catIds.mapNotNull { CatCatalog.findCat(it) }.shuffled().take(3))
            .ifEmpty { listOf(species) }
        val existingCats = catsFlow.value
        val roomLeft = (p.nestCapacity - existingCats.count { !it.inStorage }).coerceAtLeast(0)
        require(roomLeft >= trioDefs.size) { "The room needs ${trioDefs.size} free spaces for this set hatch. Store a cat first." }
        val spawned = trioDefs.mapIndexed { index, def ->
            CatEntity(
                id = newEggId("cat"),
                userId = userId,
                speciesId = def.id,
                generation = (maxGeneration + 1).coerceIn(1, 99999),
                pinned = false,
                posX = (0.12 + Random.nextDouble() * 0.76),
                posY = (0.10 + Random.nextDouble() * 0.80),
            )
        }
        val cat = spawned.first()
        val oldSet = p.discoveredCatIds.toSet()
        val isNew = spawned.any { it.speciesId !in oldSet }
        val discoveredNow = (p.discoveredCatIds + spawned.map { it.speciesId }).distinct()
        val updatedSet = discoveredNow.toSet()

        val newlyCompletedSets = CatCatalog.sets.filter { setDef ->
            !CatCatalog.isSetComplete(setDef, oldSet) && CatCatalog.isSetComplete(setDef, updatedSet)
        }
        val setBonusYarn = newlyCompletedSets.sumOf { it.rewardYarn }
        val hatchWhiskers = spawned.sumOf { spawnedCat ->
            10L + (if (spawnedCat.speciesId !in oldSet) 15L else 0L)
        }

        eggsFlow.value = eggsFlow.value.filterNot { it.id == egg.id }
        catsFlow.value = catsFlow.value + spawned
        profileFlow.value = p.copy(
            whiskers = (p.whiskers + hatchWhiskers).coerceAtMost(100_000_000L),
            yarn = (p.yarn + setBonusYarn).coerceAtMost(1_000_000L),
            totalHatched = (p.totalHatched + spawned.size).coerceAtMost(10_000_000),
            discoveredCatIds = discoveredNow,
        )

        HatchOutcome(
            cat = cat,
            isNewSpecies = isNew,
            newlyCompletedSetIds = newlyCompletedSets.map { it.id },
            bonusYarn = setBonusYarn,
            spawnedCats = spawned,
        )
    }

    suspend fun setCatStored(cat: CatEntity, stored: Boolean): Result<Unit> = mutate {
        require(catsFlow.value.any { it.id == cat.id }) { "Cat no longer exists" }
        if (stored) {
            require(cat.pinned.not()) { "Unfavorite this cat before putting it in storage." }
            require(catsFlow.value.count { !it.inStorage } > 1) { "Keep at least one cat in your room." }
        }
        catsFlow.value = catsFlow.value.map { if (it.id == cat.id) it.copy(inStorage = stored) else it }
    }

    suspend fun sacrificeCat(userId: String, cat: CatEntity, profile: PlayerProfile): Result<Long> = mutate {
        val p = currentProfile()
        val stored = catsFlow.value.firstOrNull { it.id == cat.id }
            ?: error("Cat no longer exists")
        require(!stored.pinned) { "Pinned cats cannot be sacrificed" }

        val earned = CatCatalog.getCat(stored.speciesId).rarity.whiskerReward.coerceAtLeast(10L)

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
            rarityFloor = com.example.game.MutationRarity.RARE,
            soupBoosted = true,
        )
        val duration = traits.durationSeconds.coerceIn(1L, 3600L)
        val egg = EggEntity(
            id = newEggId("soup_egg"),
            userId = userId,
            slotIndex = slotIndex,
            speciesId = traits.speciesId,
            durationSeconds = duration,
            readyAtEpochMs = System.currentTimeMillis() + duration * 1000L,
            soupBoosted = true,
        )
        val bonusWhiskers = 45L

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
            yarn = (p.yarn + reward.yarn).coerceAtMost(1_000_000L),
            dailyStreak = nextStreak,
            lastDailyClaimDay = todayEpochDay,
        )

        if (reward.grantsMysteryEgg && freeEggSlot != null &&
            eggsFlow.value.none { it.slotIndex == freeEggSlot }
        ) {
            val traits = CatGenetics.breedEgg(
                nestCats = emptyList(),
                rarityFloor = com.example.game.MutationRarity.EPIC,
                soupBoosted = true,
            )
            val egg = EggEntity(
                id = newEggId("daily_egg"),
                userId = userId,
                slotIndex = freeEggSlot.coerceIn(0, 5),
                speciesId = traits.speciesId,
                durationSeconds = 3L,
                readyAtEpochMs = System.currentTimeMillis() + 3000L,
                soupBoosted = true,
            )
            eggsFlow.value = (eggsFlow.value + egg).sortedBy { it.slotIndex }
        }
        dayIndex + 1
    }

    // ------------------------------------------------------------------- room

    /**
     * Puts a wall, floor or decor item in the lobby. Locked items are bought with Whiskers
     * first. Returns the Whiskers spent (0 when it was already unlocked).
     */
    suspend fun selectRoomItem(itemId: String): Result<Long> = mutate {
        val p = currentProfile()
        val cost = RoomCatalog.costOf(itemId) ?: error("Unknown room item")
        val unlocked = RoomCatalog.isUnlocked(itemId, p)
        var spent = 0L
        var next = p
        if (!unlocked) {
            require(p.whiskers >= cost) { "Need $cost Whiskers for that" }
            spent = cost
            next = next.copy(
                whiskers = p.whiskers - cost,
                unlockedRoomIds = (p.unlockedRoomIds + itemId).distinct(),
            )
        }
        val wall = RoomCatalog.walls.firstOrNull { it.id == itemId }
        val floor = RoomCatalog.floors.firstOrNull { it.id == itemId }
        val decor = RoomCatalog.decorDef(itemId)
        val preset = RoomCatalog.presetDef(itemId)
        next = when {
            preset != null -> next.copy(
                wallId = preset.wallId,
                floorId = preset.floorId,
                decorIds = preset.decorIds,
                unlockedRoomIds = (next.unlockedRoomIds + preset.id + preset.wallId + preset.floorId + preset.decorIds).distinct(),
            )
            wall != null -> next.copy(wallId = wall.id)
            floor != null -> next.copy(floorId = floor.id)
            decor != null -> {
                // one item per slot: swap out whatever sits in the same slot
                val kept = next.decorIds.filter { RoomCatalog.decorDef(it)?.slot != decor.slot }
                next.copy(decorIds = kept + decor.id)
            }
            else -> next
        }
        profileFlow.value = next
        spent
    }

    suspend fun clearDecorSlot(slot: DecorSlot): Result<Unit> = mutate {
        val p = currentProfile()
        profileFlow.value = p.copy(
            decorIds = p.decorIds.filter { RoomCatalog.decorDef(it)?.slot != slot },
        )
    }
}

// ------------------------------------------------------------- JSON helpers

private fun JSONArray?.toStringList(): List<String> {
    if (this == null) return emptyList()
    return (0 until length()).map { getString(it) }
}

private fun JSONArray?.toCats(): List<CatEntity> {
    if (this == null) return emptyList()
    return (0 until length()).mapNotNull { optJSONObject(it)?.toCat() }
}

private fun JSONArray?.toEggs(): List<EggEntity> {
    if (this == null) return emptyList()
    return (0 until length()).mapNotNull { optJSONObject(it)?.toEgg() }
}

private fun PlayerProfile.toJson() = JSONObject().apply {
    put("id", id)
    put("userId", userId)
    put("displayName", displayName)
    put("whiskers", whiskers)
    put("yarn", yarn)
    put("nestCapacity", nestCapacity)
    put("totalHatched", totalHatched)
    put("totalSacrificed", totalSacrificed)
    put("dailyStreak", dailyStreak)
    put("lastDailyClaimDay", lastDailyClaimDay)
    put("discoveredCatIds", JSONArray(discoveredCatIds))
    put("wallId", wallId)
    put("floorId", floorId)
    put("decorIds", JSONArray(decorIds))
    put("unlockedRoomIds", JSONArray(unlockedRoomIds))
}

private fun JSONObject.toProfile(): PlayerProfile {
    val d = PlayerProfile()
    // v1 saves called the premium currency "catnipBills"
    val yarnValue = if (has("yarn")) optLong("yarn", d.yarn) else optLong("catnipBills", d.yarn)
    return PlayerProfile(
        id = optString("id", d.id),
        userId = optString("userId", d.userId),
        displayName = optString("displayName", d.displayName),
        whiskers = optLong("whiskers", d.whiskers),
        yarn = yarnValue,
        nestCapacity = maxOf(optInt("nestCapacity", d.nestCapacity), d.nestCapacity),
        totalHatched = optInt("totalHatched", d.totalHatched),
        totalSacrificed = optInt("totalSacrificed", d.totalSacrificed),
        dailyStreak = optInt("dailyStreak", d.dailyStreak),
        lastDailyClaimDay = optLong("lastDailyClaimDay", d.lastDailyClaimDay),
        discoveredCatIds = optJSONArray("discoveredCatIds").toStringList()
            .filter { CatCatalog.findCat(it) != null },
        wallId = optString("wallId", d.wallId),
        floorId = optString("floorId", d.floorId),
        decorIds = if (has("decorIds")) optJSONArray("decorIds").toStringList() else d.decorIds,
        unlockedRoomIds = optJSONArray("unlockedRoomIds").toStringList(),
    )
}

private fun CatEntity.toJson() = JSONObject().apply {
    put("id", id)
    put("userId", userId)
    put("speciesId", speciesId)
    put("generation", generation)
    put("pinned", pinned)
    put("posX", posX)
    put("posY", posY)
    put("inStorage", inStorage)
}

/** Returns null for cats saved by the old part-based version (they have no species). */
private fun JSONObject.toCat(): CatEntity? {
    val species = optString("speciesId", "")
    if (species.isBlank() || CatCatalog.findCat(species) == null) return null
    val d = CatEntity()
    return CatEntity(
        id = optString("id", d.id),
        userId = optString("userId", d.userId),
        speciesId = species,
        generation = optInt("generation", d.generation),
        pinned = optBoolean("pinned", d.pinned),
        posX = optDouble("posX", d.posX),
        posY = optDouble("posY", d.posY),
        inStorage = optBoolean("inStorage", d.inStorage),
    )
}

private fun EggEntity.toJson() = JSONObject().apply {
    put("id", id)
    put("userId", userId)
    put("slotIndex", slotIndex)
    put("speciesId", speciesId)
    put("durationSeconds", durationSeconds)
    put("readyAtEpochMs", readyAtEpochMs)
    put("soupBoosted", soupBoosted)
}

private fun JSONObject.toEgg(): EggEntity? {
    val species = optString("speciesId", "")
    if (species.isBlank() || CatCatalog.findCat(species) == null) return null
    val d = EggEntity()
    return EggEntity(
        id = optString("id", d.id),
        userId = optString("userId", d.userId),
        slotIndex = optInt("slotIndex", d.slotIndex),
        speciesId = species,
        durationSeconds = optLong("durationSeconds", d.durationSeconds),
        readyAtEpochMs = optLong("readyAtEpochMs", d.readyAtEpochMs),
        soupBoosted = optBoolean("soupBoosted", d.soupBoosted),
    )
}
