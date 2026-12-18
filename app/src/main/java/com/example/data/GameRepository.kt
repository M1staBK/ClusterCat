package com.example.data

import android.content.Context
import android.util.Log
import com.example.game.Achievements
import com.example.game.BedLooks
import com.example.game.CatCatalog
import com.example.game.CrateLooks
import com.example.game.CatEntity
import com.example.game.CatGenetics
import com.example.game.EggEntity
import com.example.game.MutationRarity
import com.example.game.CodeReward
import com.example.game.PlayerProfile
import com.example.game.Progression
import com.example.game.RoomStyles
import com.example.game.RedeemCodes
import com.example.game.RoomVariants
import com.example.game.SetTiers
import com.example.game.YarnExchange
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
    /** Which round the newly completed sets were finished in: 0 normal, 1 holo, 2 gilded. */
    val completedFinish: Int = 0,
    /** Sets that just moved on to their next round (Holo or Gilded). */
    val startedRoundSetIds: List<String> = emptyList(),
    /** Head, body and tail did not all come from the same species. */
    val isHybrid: Boolean = false,
    /** One of the parts mutated (came from a set neither parent had). */
    val mutant: Boolean = false,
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
                cats.filter { it.isPure }.forEach { known.add(it.speciesId) }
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
        val duration = hatchSeconds(currentProfile(), traits.durationSeconds.coerceIn(1L, 86_400L))
        val egg = EggEntity(
            id = newEggId("egg"),
            userId = userId,
            slotIndex = slotIndex,
            speciesId = traits.speciesId,
            headId = traits.headId,
            tailId = traits.tailId,
            mutant = traits.mutant,
            durationSeconds = duration,
            readyAtEpochMs = System.currentTimeMillis() + duration * 1000L,
            soupBoosted = soupBoosted,
        )
        eggsFlow.value = (eggsFlow.value + egg).sortedBy { it.slotIndex }
    }

    /**
     * Breeds two cats from the room. The pair is not used up: the egg appears in a free bed and the
     * breeding costs fish. A mutation tonic (if you own one) is used up to make a mutation likely.
     * Returns whether a tonic was used.
     */
    suspend fun breedCats(
        userId: String,
        aId: String,
        bId: String,
        slotIndex: Int,
        fishCost: Long,
    ): Result<Boolean> = mutate {
        val p = currentProfile()
        require(aId != bId) { "Pick two different cats" }
        val a = catsFlow.value.firstOrNull { it.id == aId && !it.stored } ?: error("First cat is not in the room")
        val b = catsFlow.value.firstOrNull { it.id == bId && !it.stored } ?: error("Second cat is not in the room")
        require(p.whiskers >= fishCost) { "Breeding costs $fishCost fish bones" }
        check(eggsFlow.value.none { it.slotIndex == slotIndex }) { "That bed already has an egg" }
        val useTonic = p.tonics > 0
        val chance = if (useTonic) CatGenetics.TONIC_MUTATION_CHANCE else CatGenetics.BASE_MUTATION_CHANCE
        val traits = CatGenetics.breedOffspring(a, b, chance)
        val egg = EggEntity(
            id = newEggId("bred_egg"),
            userId = userId,
            slotIndex = slotIndex,
            speciesId = traits.speciesId,
            headId = traits.headId,
            tailId = traits.tailId,
            mutant = traits.mutant,
            durationSeconds = hatchSeconds(p, traits.durationSeconds),
            readyAtEpochMs = System.currentTimeMillis() + hatchSeconds(p, traits.durationSeconds) * 1000L,
        )
        eggsFlow.value = (eggsFlow.value + egg).sortedBy { it.slotIndex }
        profileFlow.value = p.copy(
            whiskers = p.whiskers - fishCost,
            tonics = if (useTonic) p.tonics - 1 else p.tonics,
            totalBred = (p.totalBred + 1).coerceAtMost(10_000_000),
        )
        useTonic
    }

    // ------------------------------------------------------------------- shop

    /** Buys an egg that goes straight into a free bed. Pays fish bones, or yarn when [premium]. */
    suspend fun buyEgg(
        userId: String,
        slotIndex: Int,
        price: Long,
        premium: Boolean,
        rarityFloor: MutationRarity?,
    ): Result<Unit> = mutate {
        val p = currentProfile()
        if (premium) require(p.yarn >= price) { "Need $price yarn" } else require(p.whiskers >= price) { "Need $price fish bones" }
        check(eggsFlow.value.none { it.slotIndex == slotIndex }) { "That bed already has an egg" }
        val traits = CatGenetics.breedEgg(nestCats = emptyList(), rarityFloor = rarityFloor)
        val egg = EggEntity(
            id = newEggId("shop_egg"),
            userId = userId,
            slotIndex = slotIndex,
            speciesId = traits.speciesId,
            headId = traits.headId,
            tailId = traits.tailId,
            durationSeconds = hatchSeconds(p, traits.durationSeconds),
            readyAtEpochMs = System.currentTimeMillis() + hatchSeconds(p, traits.durationSeconds) * 1000L,
        )
        eggsFlow.value = (eggsFlow.value + egg).sortedBy { it.slotIndex }
        profileFlow.value = if (premium) p.copy(yarn = p.yarn - price) else p.copy(whiskers = p.whiskers - price)
    }

    suspend fun buyTonic(price: Long): Result<Unit> = mutate {
        val p = currentProfile()
        require(p.yarn >= price) { "Need $price yarn" }
        profileFlow.value = p.copy(yarn = p.yarn - price, tonics = (p.tonics + 1).coerceAtMost(99))
    }

    /** Makes an egg ready to open (it still has to be tapped to hatch). */
    suspend fun rushEgg(userId: String, egg: EggEntity, profile: PlayerProfile): Result<Unit> = mutate {
        val p = currentProfile()
        val rushCost = 1L + egg.rarity.rank
        require(p.yarn >= rushCost) { "Rushing this egg costs $rushCost yarn" }
        require(eggsFlow.value.any { it.id == egg.id }) { "Egg no longer exists" }
        eggsFlow.value = eggsFlow.value.map {
            if (it.id == egg.id) it.copy(readyAtEpochMs = 0L) else it
        }
        profileFlow.value = p.copy(yarn = (p.yarn - rushCost).coerceAtLeast(0L))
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
        val head = CatCatalog.getCat(egg.headPart)
        val tail = CatCatalog.getCat(egg.tailPart)
        // the cat's finish comes from the round its set (or, for a hybrid, its weakest part's set) is in
        val finish = SetTiers.finishForParts(head.id, species.id, tail.id, p)
        val cat = CatEntity(
            id = newEggId("cat"),
            userId = userId,
            speciesId = species.id,
            headId = head.id,
            tailId = tail.id,
            mutant = egg.mutant,
            generation = (maxGeneration + 1).coerceIn(1, 99999),
            pinned = false,
            posX = bedSpawnX(egg.slotIndex) + (Random.nextDouble() - 0.5) * 0.06,
            posY = bedSpawnY(egg.slotIndex) + Random.nextDouble() * 0.03,
            finish = finish,
        )

        // only a "complete" cat (head, body and tail from one species) counts as found, in its own round
        val isNew = cat.isPure && species.id !in SetTiers.found(p, finish)
        val withFind = if (!isNew) p else when (finish) {
            SetTiers.HOLO -> p.copy(discoveredHoloIds = (p.discoveredHoloIds + species.id).distinct())
            SetTiers.GILDED -> p.copy(discoveredGildedIds = (p.discoveredGildedIds + species.id).distinct())
            else -> p.copy(discoveredCatIds = (p.discoveredCatIds + species.id).distinct())
        }

        val newlyCompletedSets = if (!isNew) emptyList() else CatCatalog.sets.filter { set ->
            !SetTiers.isDone(set, p, finish) && SetTiers.isDone(set, withFind, finish)
        }
        val setBonusYarn = newlyCompletedSets.sumOf { SetTiers.rewardYarn(it, finish) }
        // finishing a round starts the next one (the set turns Holo, then Gilded)
        val startedRound = if (finish >= SetTiers.GILDED) emptyList() else newlyCompletedSets.map { it.id }
        val hatchWhiskers = 10L + (if (isNew) 15L else 0L)

        eggsFlow.value = eggsFlow.value.filterNot { it.id == egg.id }
        catsFlow.value = catsFlow.value + cat
        profileFlow.value = withFind.copy(
            whiskers = (p.whiskers + hatchWhiskers).coerceAtMost(100_000_000L),
            yarn = (p.yarn + setBonusYarn).coerceAtMost(1_000_000L),
            totalHatched = (p.totalHatched + 1).coerceAtMost(10_000_000),
        )

        HatchOutcome(
            cat = cat,
            isNewSpecies = isNew,
            newlyCompletedSetIds = newlyCompletedSets.map { it.id },
            bonusYarn = setBonusYarn,
            completedFinish = finish,
            startedRoundSetIds = startedRound,
            isHybrid = !cat.isPure,
            mutant = cat.mutant,
        )
    }

    suspend fun sacrificeCat(userId: String, cat: CatEntity, profile: PlayerProfile): Result<Long> = mutate {
        val p = currentProfile()
        val stored = catsFlow.value.firstOrNull { it.id == cat.id }
            ?: error("Cat no longer exists")
        require(!stored.pinned) { "Pinned cats cannot be sacrificed" }

        val earned = listOf(stored.headPart, stored.bodyPart, stored.tailPart)
            .maxOf { CatCatalog.getCat(it).rarity.whiskerReward }.coerceAtLeast(10L) * (1 shl stored.finish) // Holo pays x2, Gilded x4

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
        val duration = hatchSeconds(p, traits.durationSeconds.coerceIn(1L, 86_400L))
        val egg = EggEntity(
            id = newEggId("soup_egg"),
            userId = userId,
            slotIndex = slotIndex,
            speciesId = traits.speciesId,
            headId = traits.headId,
            tailId = traits.tailId,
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
                headId = traits.headId,
                tailId = traits.tailId,
                durationSeconds = traits.durationSeconds,
                readyAtEpochMs = System.currentTimeMillis() + traits.durationSeconds * 1000L,
                soupBoosted = true,
            )
            eggsFlow.value = (eggsFlow.value + egg).sortedBy { it.slotIndex }
        }
        dayIndex + 1
    }

    // ------------------------------------------------------------------- room

    /**
     * Puts a room variant on screen. Locked rooms are bought with fish first; seasonal rooms
     * cannot be bought, they unlock when you play during their season. Returns the fish spent.
     */
    suspend fun selectRoom(roomId: String): Result<Long> = mutate {
        val p = currentProfile()
        val v = RoomVariants.all.firstOrNull { it.id == roomId } ?: error("Unknown room")
        var spent = 0L
        var next = p
        if (!RoomVariants.isUnlocked(v, p)) {
            val season = v.season
            if (season != null) error("Unlocks when you play during ${season.label}")
            if (v.premium) {
                require(p.yarn >= v.cost) { "Need ${v.cost} yarn for that room" }
                next = next.copy(yarn = p.yarn - v.cost)
            } else {
                require(p.whiskers >= v.cost) { "Need ${v.cost} fish bones for that room" }
                next = next.copy(whiskers = p.whiskers - v.cost)
            }
            spent = v.cost
            next = next.copy(unlockedRooms = (p.unlockedRooms + v.id).distinct())
        }
        // the theme's own decorations fill any empty spot (and are yours from then on)
        val newDecor = next.decor.mapIndexed { i, cur -> if (cur.isEmpty()) v.decor.getOrElse(i) { "" } else cur }
        val gifted = v.decor.filter { it.isNotEmpty() }.map { RoomStyles.decorKey(it) }
        profileFlow.value = next.copy(
            roomId = v.id,
            wallId = "",
            floorId = "",
            decor = newDecor,
            unlockedRooms = (next.unlockedRooms + gifted).distinct(),
        )
        spent
    }

    private fun PlayerProfile.pay(cost: Long, premium: Boolean, what: String): PlayerProfile {
        if (cost <= 0L) return this
        return if (premium) {
            require(yarn >= cost) { "Need $cost yarn for $what" }
            copy(yarn = yarn - cost)
        } else {
            require(whiskers >= cost) { "Need $cost fish bones for $what" }
            copy(whiskers = whiskers - cost)
        }
    }

    /** Puts a bed look on bed [slot], buying it first if needed. Returns what was spent. */
    suspend fun setBedLook(slot: Int, id: String): Result<Long> = mutate {
        val p = currentProfile()
        require(slot in 0..3) { "Unknown bed" }
        val look = BedLooks.find(id) ?: error("Unknown bed look")
        var next = p
        var spent = 0L
        if (!BedLooks.owns(look, p)) {
            next = p.pay(look.cost, look.premium, "that bed").copy(unlockedRooms = (p.unlockedRooms + BedLooks.key(id)).distinct())
            spent = look.cost
        }
        val list = List(4) { i -> next.bedLooks.getOrNull(i) ?: BedLooks.defaults[i] }.toMutableList()
        list[slot] = id
        profileFlow.value = next.copy(bedLooks = list)
        spent
    }

    suspend fun setCrateLook(id: String): Result<Long> = mutate {
        val p = currentProfile()
        val look = CrateLooks.find(id) ?: error("Unknown carrier look")
        var next = p
        var spent = 0L
        if (!CrateLooks.owns(look, p)) {
            next = p.pay(look.cost, look.premium, "that carrier").copy(unlockedRooms = (p.unlockedRooms + CrateLooks.key(id)).distinct())
            spent = look.cost
        }
        profileFlow.value = next.copy(crateLook = id)
        spent
    }

    /** Picks a wall (buying it first if needed). Returns what was spent. */
    suspend fun selectWall(id: String): Result<Long> = mutate {
        val p = currentProfile()
        val w = RoomStyles.wall(id) ?: error("Unknown wall")
        var next = p
        var spent = 0L
        if (!RoomStyles.ownsWall(w, p)) {
            next = p.pay(w.cost, w.premium, "that wall").copy(unlockedRooms = (p.unlockedRooms + RoomStyles.wallKey(id)).distinct())
            spent = w.cost
        }
        profileFlow.value = next.copy(wallId = id)
        spent
    }

    suspend fun selectFloor(id: String): Result<Long> = mutate {
        val p = currentProfile()
        val f = RoomStyles.floor(id) ?: error("Unknown floor")
        var next = p
        var spent = 0L
        if (!RoomStyles.ownsFloor(f, p)) {
            next = p.pay(f.cost, f.premium, "that floor").copy(unlockedRooms = (p.unlockedRooms + RoomStyles.floorKey(id)).distinct())
            spent = f.cost
        }
        profileFlow.value = next.copy(floorId = id)
        spent
    }

    /** Puts a decoration in spot [slot] (0 left, 1 right, 2 wall), or empties it when [id] is blank. */
    suspend fun placeDecor(slot: Int, id: String): Result<Long> = mutate {
        val p = currentProfile()
        require(slot in 0..2) { "Unknown spot" }
        var next = p
        var spent = 0L
        if (id.isNotEmpty()) {
            val d = RoomStyles.decor(id) ?: error("Unknown decoration")
            require(d.onWall == (slot == 2)) { if (d.onWall) "That one hangs on the wall" else "That one stands on the floor" }
            if (!RoomStyles.ownsDecor(d, p)) {
                next = p.pay(d.cost, d.premium, "that decoration").copy(unlockedRooms = (p.unlockedRooms + RoomStyles.decorKey(id)).distinct())
                spent = d.cost
            }
        }
        // the same decoration cannot stand in both floor spots
        val newDecor = next.decor.toMutableList().also { list ->
            if (id.isNotEmpty()) for (i in list.indices) if (i != slot && list[i] == id) list[i] = ""
            list[slot] = id
        }
        profileFlow.value = next.copy(decor = newDecor)
        spent
    }

    // beds in room space (same numbers as RoomField): a hatched cat appears just in front of its bed
    private val bedU = doubleArrayOf(0.498, 0.262, 0.740, 0.491)
    private val bedV = doubleArrayOf(0.579, 0.725, 0.722, 0.943)
    private fun bedSpawnX(slot: Int) = ((bedU[slot.coerceIn(0, 3)] - 0.07) / 0.86).coerceIn(0.03, 0.97)
    private fun bedSpawnY(slot: Int) = ((bedV[slot.coerceIn(0, 3)] + 0.04 - 0.475) / 0.49).coerceIn(0.0, 1.0)

    /** Egg hatch time after the decoration bonus. */
    private fun hatchSeconds(p: PlayerProfile, seconds: Long): Long {
        val pct = RoomStyles.hatchBonusPct(p.decor)
        return (seconds * (100 - pct) / 100L).coerceAtLeast(3L)
    }

    /** Gives you every seasonal room whose season is on today. Returns the names of new ones. */
    suspend fun unlockSeasonRooms(): Result<List<String>> = mutate {
        val p = currentProfile()
        val fresh = RoomVariants.inSeasonNow().filter { it.id !in p.unlockedRooms }
        if (fresh.isNotEmpty()) {
            profileFlow.value = p.copy(unlockedRooms = (p.unlockedRooms + fresh.map { it.id }).distinct())
        }
        fresh.map { it.name }
    }

    // ------------------------------------------------------------------- cats

    /** Remembers where a cat was dropped on the floor. */
    suspend fun moveCat(catId: String, x: Double, y: Double): Result<Unit> = mutate {
        catsFlow.value = catsFlow.value.map {
            if (it.id == catId) it.copy(posX = x.coerceIn(0.0, 1.0), posY = y.coerceIn(0.0, 1.0)) else it
        }
    }

    /** Pays a redeem code's reward. A code works once per save. */
    suspend fun redeemCode(code: String): Result<CodeReward> = mutate {
        val p = currentProfile()
        val key = RedeemCodes.normalize(code)
        check(key.isNotEmpty()) { "Type a code first" }
        val reward = RedeemCodes.find(key) ?: error("That code does not work")
        check(key !in p.redeemedCodes) { "You already used that code" }
        profileFlow.value = p.copy(
            yarn = (p.yarn + reward.yarn).coerceAtMost(1_000_000L),
            whiskers = (p.whiskers + reward.whiskers).coerceAtMost(100_000_000L),
            redeemedCodes = p.redeemedCodes + key,
        )
        reward
    }

    /** Swaps yarn for fish bones at [YarnExchange.BONES_PER_YARN]. Returns the bones received. */
    suspend fun exchangeYarn(yarn: Long): Result<Long> = mutate {
        val p = currentProfile()
        require(yarn > 0L) { "Pick an amount" }
        require(p.yarn >= yarn) { "Need $yarn yarn" }
        val bones = yarn * YarnExchange.BONES_PER_YARN
        profileFlow.value = p.copy(
            yarn = p.yarn - yarn,
            whiskers = (p.whiskers + bones).coerceAtMost(100_000_000L),
        )
        bones
    }

    /** Claims the yarn of achievements that are done and not yet collected. Returns the yarn paid. */
    suspend fun claimAchievements(ids: List<String>): Result<Long> = mutate {
        val p = currentProfile()
        val defs = ids.distinct().mapNotNull { Achievements.find(it) }
            .filter { Achievements.isClaimable(p, it) }
        check(defs.isNotEmpty()) { "Nothing to claim yet" }
        val yarn = defs.sumOf { it.rewardYarn }
        profileFlow.value = p.copy(
            yarn = (p.yarn + yarn).coerceAtMost(1_000_000L),
            claimedAchievements = (p.claimedAchievements + defs.map { it.id }).distinct(),
        )
        yarn
    }

    /** Puts a cat into the carrier (stored = true) or lets it out into the room. */
    suspend fun setCatStored(catId: String, stored: Boolean): Result<Unit> = mutate {
        if (stored) {
            check(catsFlow.value.count { it.stored } < Progression.CARRIER_CAPACITY) {
                "Storage is full (${Progression.CARRIER_CAPACITY} cats)"
            }
        }
        catsFlow.value = catsFlow.value.map {
            if (it.id == catId) it.copy(stored = stored, posX = 0.3 + Random.nextDouble() * 0.4, posY = 0.3 + Random.nextDouble() * 0.5) else it
        }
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
    put("tonics", tonics)
    put("nestCapacity", nestCapacity)
    put("totalHatched", totalHatched)
    put("totalSacrificed", totalSacrificed)
    put("dailyStreak", dailyStreak)
    put("lastDailyClaimDay", lastDailyClaimDay)
    put("discoveredCatIds", JSONArray(discoveredCatIds))
    put("discoveredHoloIds", JSONArray(discoveredHoloIds))
    put("discoveredGildedIds", JSONArray(discoveredGildedIds))
    put("claimedAchievements", JSONArray(claimedAchievements))
    put("totalBred", totalBred)
    put("redeemedCodes", JSONArray(redeemedCodes))
    put("roomId", roomId)
    put("unlockedRooms", JSONArray(unlockedRooms))
    put("wallId", wallId)
    put("floorId", floorId)
    put("decor", JSONArray(decor))
    put("bedLooks", JSONArray(bedLooks))
    put("crateLook", crateLook)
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
        tonics = optInt("tonics", d.tonics),
        nestCapacity = maxOf(optInt("nestCapacity", d.nestCapacity), d.nestCapacity),
        totalHatched = optInt("totalHatched", d.totalHatched),
        totalSacrificed = optInt("totalSacrificed", d.totalSacrificed),
        dailyStreak = optInt("dailyStreak", d.dailyStreak),
        lastDailyClaimDay = optLong("lastDailyClaimDay", d.lastDailyClaimDay),
        discoveredCatIds = optJSONArray("discoveredCatIds").toStringList()
            .filter { CatCatalog.findCat(it) != null },
        discoveredHoloIds = optJSONArray("discoveredHoloIds").toStringList()
            .filter { CatCatalog.findCat(it) != null },
        discoveredGildedIds = optJSONArray("discoveredGildedIds").toStringList()
            .filter { CatCatalog.findCat(it) != null },
        claimedAchievements = optJSONArray("claimedAchievements").toStringList()
            .filter { Achievements.find(it) != null },
        totalBred = optInt("totalBred", d.totalBred),
        redeemedCodes = optJSONArray("redeemedCodes").toStringList(),
        roomId = optString("roomId", d.roomId).let { id -> if (RoomVariants.all.any { it.id == id }) id else d.roomId },
        unlockedRooms = optJSONArray("unlockedRooms").toStringList(),
        wallId = optString("wallId", "").let { if (RoomStyles.wall(it) != null) it else "" },
        floorId = optString("floorId", "").let { if (RoomStyles.floor(it) != null) it else "" },
        decor = optJSONArray("decor").toStringList().let { list ->
            List(3) { i -> list.getOrNull(i)?.takeIf { RoomStyles.decor(it) != null } ?: "" }
        },
        bedLooks = optJSONArray("bedLooks").toStringList().let { list ->
            List(4) { i -> list.getOrNull(i)?.takeIf { BedLooks.find(it) != null } ?: BedLooks.defaults[i] }
        },
        crateLook = optString("crateLook", "orig").let { if (CrateLooks.find(it) != null) it else "orig" },
    )
}

private fun CatEntity.toJson() = JSONObject().apply {
    put("id", id)
    put("userId", userId)
    put("speciesId", speciesId)
    put("headId", headId)
    put("tailId", tailId)
    put("mutant", mutant)
    put("generation", generation)
    put("pinned", pinned)
    put("posX", posX)
    put("posY", posY)
    put("stored", stored)
    put("finish", finish)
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
        headId = optString("headId", "").takeIf { CatCatalog.findCat(it) != null } ?: "",
        tailId = optString("tailId", "").takeIf { CatCatalog.findCat(it) != null } ?: "",
        mutant = optBoolean("mutant", false),
        generation = optInt("generation", d.generation),
        pinned = optBoolean("pinned", d.pinned),
        posX = optDouble("posX", d.posX),
        posY = optDouble("posY", d.posY),
        stored = optBoolean("stored", d.stored),
        finish = optInt("finish", 0),
    )
}

private fun EggEntity.toJson() = JSONObject().apply {
    put("id", id)
    put("userId", userId)
    put("slotIndex", slotIndex)
    put("speciesId", speciesId)
    put("headId", headId)
    put("tailId", tailId)
    put("mutant", mutant)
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
        headId = optString("headId", "").takeIf { CatCatalog.findCat(it) != null } ?: "",
        tailId = optString("tailId", "").takeIf { CatCatalog.findCat(it) != null } ?: "",
        mutant = optBoolean("mutant", false),
        durationSeconds = optLong("durationSeconds", d.durationSeconds),
        readyAtEpochMs = optLong("readyAtEpochMs", d.readyAtEpochMs),
        soupBoosted = optBoolean("soupBoosted", d.soupBoosted),
    )
}
