package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.LiquidDnbEngine
import com.example.data.GameRepository
import com.example.data.HatchOutcome
import com.example.game.CatCatalog
import com.example.game.CatEntity
import com.example.game.CatGenetics
import com.example.game.EggEntity
import com.example.game.PlayerProfile
import com.example.game.Progression
import com.example.game.UiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class GameViewModel(
    private val repository: GameRepository,
    private val currentUserId: String,
    private val displayName: String,
    val audioEngine: LiquidDnbEngine,
) : ViewModel() {

    companion object {
        const val TAG = "ClustercatVM"
        const val STOP_TIMEOUT_MS = 5000L
        /** A new egg is laid by itself this often while there is a free slot. */
        const val AUTO_LAY_INTERVAL_MS = 12_000L
        /** Fish bones it costs to breed two cats. */
        const val BREED_COST = 40L
        const val EGG_PRICE_FISH = 80L
        const val EGG_PRICE_RARE_YARN = 6L
        const val EGG_PRICE_EPIC_YARN = 12L
        const val TONIC_PRICE_YARN = 3L
    }

    val profileState: StateFlow<UiState<PlayerProfile?>> = repository.observeProfile(currentUserId)
        .map<PlayerProfile?, UiState<PlayerProfile?>> { UiState.Success(it) }
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Error observing profile", error)
            emit(UiState.Error(error.message ?: "Failed to load save"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading,
        )

    val catsState: StateFlow<UiState<List<CatEntity>>> = repository.observeCats(currentUserId)
        .map<List<CatEntity>, UiState<List<CatEntity>>> { UiState.Success(it) }
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Error observing cats", error)
            emit(UiState.Error(error.message ?: "Failed to load cats"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading,
        )

    val eggsState: StateFlow<UiState<List<EggEntity>>> = repository.observeEggs(currentUserId)
        .map<List<EggEntity>, UiState<List<EggEntity>>> { UiState.Success(it) }
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Error observing eggs", error)
            emit(UiState.Error(error.message ?: "Failed to load eggs"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading,
        )

    private val _nowEpochMs = MutableStateFlow(System.currentTimeMillis())
    val nowEpochMs: StateFlow<Long> = _nowEpochMs.asStateFlow()

    /** When the next egg will be laid automatically (counts down only while a slot is free). */
    private val _nextLayAtMs = MutableStateFlow(System.currentTimeMillis() + AUTO_LAY_INTERVAL_MS)
    val nextLayAtMs: StateFlow<Long> = _nextLayAtMs.asStateFlow()

    private val _hatchCelebration = MutableStateFlow<HatchOutcome?>(null)
    val hatchCelebration: StateFlow<HatchOutcome?> = _hatchCelebration.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _soupModeActive = MutableStateFlow(false)
    val soupModeActive: StateFlow<Boolean> = _soupModeActive.asStateFlow()

    private val _soupSelectedIds = MutableStateFlow<List<String>>(emptyList())
    val soupSelectedIds: StateFlow<List<String>> = _soupSelectedIds.asStateFlow()

    /** The first cat picked for breeding; the next cat you tap becomes its partner. */
    private val _breedFirst = MutableStateFlow<CatEntity?>(null)
    val breedFirst: StateFlow<CatEntity?> = _breedFirst.asStateFlow()

    private var lastLevel = 0

    init {
        viewModelScope.launch {
            repository.ensureStarterNest(currentUserId, displayName)
                .onFailure { err ->
                    _statusBanner.value = err.message ?: "Could not initialize starter nest"
                }
            // seasonal rooms are yours for good once you open the game during their season
            repository.unlockSeasonRooms().onSuccess { names ->
                if (names.isNotEmpty()) {
                    audioEngine.playRewardChime()
                    _statusBanner.value = "Seasonal room unlocked: ${names.joinToString(", ")}! Find it in The Den."
                }
            }
        }

        // announce level ups (each level can open a new egg bed)
        viewModelScope.launch {
            repository.observeProfile(currentUserId).collect { p ->
                if (p == null || p.id.isEmpty()) return@collect
                val lvl = Progression.level(p)
                if (lastLevel in 1 until lvl) {
                    val before = Progression.bedsUnlocked(lastLevel)
                    val after = Progression.bedsUnlocked(lvl)
                    audioEngine.playRewardChime()
                    _statusBanner.value = if (after > before) "Level $lvl! A new egg bed is open!" else "Level $lvl!"
                }
                lastLevel = lvl
            }
        }

        // 500ms clock tick for egg countdowns. Eggs are laid by themselves, but they are
        // NEVER opened by themselves: a ready egg waits until the player taps it.
        viewModelScope.launch {
            while (isActive) {
                delay(500L)
                val now = System.currentTimeMillis()
                _nowEpochMs.value = now
            }
        }
    }

    /** Egg slots (beds) that are open at the player's account level. */
    private fun openBeds(profile: PlayerProfile): Int = Progression.bedsUnlocked(Progression.level(profile))

    private fun activeCats(cats: List<CatEntity>) = cats.filter { !it.stored }

    private suspend fun autoLayTick(now: Long) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val cats = (catsState.value as? UiState.Success)?.data ?: return
        val eggs = (eggsState.value as? UiState.Success)?.data ?: return
        if (profile.id.isEmpty()) return

        val usedSlots = eggs.map { it.slotIndex }.toSet()
        val freeSlot = (0 until openBeds(profile)).firstOrNull { it !in usedSlots }
        if (freeSlot == null || cats.isEmpty()) {
            // nest is full: hold the timer so a freed slot gets a full countdown again
            _nextLayAtMs.value = now + AUTO_LAY_INTERVAL_MS
            return
        }
        if (now < _nextLayAtMs.value) return

        _nextLayAtMs.value = now + AUTO_LAY_INTERVAL_MS
        layEggInSlot(freeSlot, cats, playSound = false)
    }

    private suspend fun layEggInSlot(slot: Int, cats: List<CatEntity>, playSound: Boolean) {
        if (playSound) audioEngine.playEggTap()
        val traits = CatGenetics.breedEgg(nestCats = cats)
        repository.spawnEgg(currentUserId, slot, traits)
            .onFailure { _statusBanner.value = it.message ?: "Failed to lay egg" }
    }

    /** A cat has slept in an empty bed for a while: it lays an egg there. */
    fun catLaidEgg(catId: String, slot: Int) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val cats = (catsState.value as? UiState.Success)?.data ?: return
        val eggs = (eggsState.value as? UiState.Success)?.data ?: return
        if (slot !in 0 until openBeds(profile) || eggs.any { it.slotIndex == slot }) return
        val mother = cats.firstOrNull { it.id == catId } ?: return
        val pool = activeCats(cats).ifEmpty { listOf(mother) }
        viewModelScope.launch { layEggInSlot(slot, pool, playSound = true) }
    }

    /** Optional shortcut: tap an empty egg slot to lay an egg right now instead of waiting. */
    fun layEggNow() {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val cats = (catsState.value as? UiState.Success)?.data ?: return
        val eggs = (eggsState.value as? UiState.Success)?.data ?: return

        val usedSlots = eggs.map { it.slotIndex }.toSet()
        val freeSlot = (0 until openBeds(profile)).firstOrNull { it !in usedSlots }
        if (freeSlot == null) {
            _statusBanner.value = "Your beds are full! Open an egg first."
            return
        }
        if (cats.isEmpty()) {
            _statusBanner.value = "You need at least one cat to lay eggs."
            return
        }
        _nextLayAtMs.value = System.currentTimeMillis() + AUTO_LAY_INTERVAL_MS
        viewModelScope.launch { layEggInSlot(freeSlot, cats, playSound = true) }
    }

    fun onEggTapped(egg: EggEntity) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val cats = (catsState.value as? UiState.Success)?.data ?: return
        val ready = _nowEpochMs.value >= egg.readyAtEpochMs

        if (!ready) {
            audioEngine.playEggTap()  // tapping only wiggles the egg, it no longer shortens the wait
            return
        }

        val inRoom = activeCats(cats).size
        if (inRoom >= profile.nestCapacity) {
            _statusBanner.value = "Room full ($inRoom/${profile.nestCapacity})! Put a cat in storage or yeet one into The Void."
            return
        }

        val maxGen = cats.maxOfOrNull { it.generation } ?: 1
        viewModelScope.launch {
            repository.hatchEgg(currentUserId, egg, profile, maxGen)
                .onSuccess { outcome ->
                    audioEngine.playHatchPop()
                    _hatchCelebration.value = outcome
                }
                .onFailure { _statusBanner.value = it.message ?: "Could not hatch egg" }
        }
    }

    fun rushEgg(egg: EggEntity) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val rushCost = 1L + egg.rarity.rank
        if (profile.yarn < rushCost) {
            _statusBanner.value = "Need $rushCost yarn to finish this egg right now!"
            return
        }
        viewModelScope.launch {
            repository.rushEgg(currentUserId, egg, profile)
                .onSuccess { audioEngine.playRewardChime() }
                .onFailure { _statusBanner.value = it.message ?: "Failed to rush egg" }
        }
    }

    fun toggleCatPin(cat: CatEntity) {
        audioEngine.playMeowChirp()
        viewModelScope.launch {
            repository.toggleCatPinned(currentUserId, cat)
                .onFailure { _statusBanner.value = it.message ?: "Failed to update cat" }
        }
    }

    /** Collects the yarn of achievements that are done. Pass one id, or all the claimable ones. */
    fun claimAchievements(ids: List<String>) {
        viewModelScope.launch {
            repository.claimAchievements(ids)
                .onSuccess { yarn ->
                    audioEngine.playRewardChime()
                    _statusBanner.value = "Achievement reward: +$yarn yarn!"
                }
                .onFailure { _statusBanner.value = it.message ?: "Could not claim" }
        }
    }

    fun sacrificeCatToVoid(cat: CatEntity) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val catName = if (cat.isPure) CatCatalog.getCat(cat.speciesId).name else "Hybrid cat"
        if (cat.pinned) {
            _statusBanner.value = "$catName is Favorited! Unpin first before sacrificing."
            return
        }
        viewModelScope.launch {
            repository.sacrificeCat(currentUserId, cat, profile)
                .onSuccess { whiskers ->
                    audioEngine.playVoidWhoosh()
                    _statusBanner.value = "$catName went through the cat flap (+$whiskers fish)"
                }
                .onFailure { _statusBanner.value = it.message ?: "Failed to sacrifice cat" }
        }
    }

    // ------------------------------------------------------------ breeding

    fun startBreeding(cat: CatEntity) {
        _breedFirst.value = cat
        _soupModeActive.value = false
        _statusBanner.value = "Now tap a partner for this cat (breeding costs $BREED_COST fish bones)."
    }

    fun cancelBreeding() {
        _breedFirst.value = null
    }

    /** Called when a cat is tapped while breeding is on: that cat becomes the partner. */
    fun breedWith(second: CatEntity) {
        val first = _breedFirst.value ?: return
        if (first.id == second.id) {
            _breedFirst.value = null
            return
        }
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val eggs = (eggsState.value as? UiState.Success)?.data ?: return
        val usedSlots = eggs.map { it.slotIndex }.toSet()
        val freeSlot = (0 until openBeds(profile)).firstOrNull { it !in usedSlots }
        if (freeSlot == null) {
            _statusBanner.value = "No free bed for the egg! Open an egg first."
            _breedFirst.value = null
            return
        }
        if (profile.whiskers < BREED_COST) {
            _statusBanner.value = "Breeding costs $BREED_COST fish bones."
            _breedFirst.value = null
            return
        }
        _breedFirst.value = null
        viewModelScope.launch {
            repository.breedCats(currentUserId, first.id, second.id, freeSlot, BREED_COST)
                .onSuccess { tonic ->
                    audioEngine.playRewardChime()
                    _statusBanner.value = if (tonic) "A tonic-boosted egg is in a bed!" else "A new egg is in a bed!"
                }
                .onFailure { _statusBanner.value = it.message ?: "Breeding failed" }
        }
    }

    // ---------------------------------------------------------------- shop

    private fun freeBed(profile: PlayerProfile): Int? {
        val eggs = (eggsState.value as? UiState.Success)?.data ?: return null
        val used = eggs.map { it.slotIndex }.toSet()
        return (0 until openBeds(profile)).firstOrNull { it !in used }
    }

    /** kind: "fish", "rare" or "epic". */
    fun buyEgg(kind: String) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val slot = freeBed(profile)
        if (slot == null) {
            _statusBanner.value = "No free bed! Open an egg first."
            return
        }
        val (price, premium, floor) = when (kind) {
            "rare" -> Triple(EGG_PRICE_RARE_YARN, true, com.example.game.MutationRarity.RARE)
            "epic" -> Triple(EGG_PRICE_EPIC_YARN, true, com.example.game.MutationRarity.EPIC)
            else -> Triple(EGG_PRICE_FISH, false, null)
        }
        viewModelScope.launch {
            repository.buyEgg(currentUserId, slot, price, premium, floor)
                .onSuccess {
                    audioEngine.playRewardChime()
                    _statusBanner.value = "Egg bought! It is waiting in a bed."
                }
                .onFailure { _statusBanner.value = it.message ?: "Could not buy that" }
        }
    }

    /** Tries a redeem code. [onResult] gets the message to show (the same text also goes to the banner). */
    fun redeemCode(code: String, onResult: (String) -> Unit = {}) {
        viewModelScope.launch {
            repository.redeemCode(code)
                .onSuccess { r ->
                    audioEngine.playRewardChime()
                    val msg = "Code redeemed: +${r.yarn} yarn and +${"%,d".format(r.whiskers)} fish bones!"
                    _statusBanner.value = msg
                    onResult(msg)
                }
                .onFailure {
                    val msg = it.message ?: "That code does not work"
                    _statusBanner.value = msg
                    onResult(msg)
                }
        }
    }

    /** Trades [yarn] yarn for fish bones. */
    fun exchangeYarn(yarn: Long) {
        viewModelScope.launch {
            repository.exchangeYarn(yarn)
                .onSuccess { bones ->
                    audioEngine.playRewardChime()
                    _statusBanner.value = "Traded $yarn yarn for ${"%,d".format(bones)} fish bones."
                }
                .onFailure { _statusBanner.value = it.message ?: "Could not trade" }
        }
    }

    fun buyTonic() {
        viewModelScope.launch {
            repository.buyTonic(TONIC_PRICE_YARN)
                .onSuccess {
                    audioEngine.playRewardChime()
                    _statusBanner.value = "Mutation tonic bought: your next breeding is far likelier to mutate."
                }
                .onFailure { _statusBanner.value = it.message ?: "Could not buy that" }
        }
    }

    fun toggleSoupMode() {
        val next = !_soupModeActive.value
        _soupModeActive.value = next
        _soupSelectedIds.value = emptyList()
    }

    fun toggleSoupCandidate(cat: CatEntity) {
        if (cat.pinned) {
            _statusBanner.value = "Favorited cats won't jump into the Hairball Soup!"
            return
        }
        val current = _soupSelectedIds.value.toMutableList()
        if (cat.id in current) {
            current.remove(cat.id)
        } else if (current.size < 3) {
            current.add(cat.id)
            audioEngine.playMeowChirp()
        }
        _soupSelectedIds.value = current
    }

    fun brewHairballSoup() {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val cats = (catsState.value as? UiState.Success)?.data ?: return
        val eggs = (eggsState.value as? UiState.Success)?.data ?: return

        val chosen = cats.filter { it.id in _soupSelectedIds.value }
        if (chosen.size != 3) {
            _statusBanner.value = "Pick 3 unpinned cats for Hairball Soup!"
            return
        }
        val usedSlots = eggs.map { it.slotIndex }.toSet()
        val freeSlot = (0 until openBeds(profile)).firstOrNull { it !in usedSlots }
        if (freeSlot == null) {
            _statusBanner.value = "No free bed for the Soup Egg!"
            return
        }

        viewModelScope.launch {
            repository.brewHairballSoup(currentUserId, chosen, freeSlot, profile)
                .onSuccess {
                    audioEngine.playRewardChime()
                    _soupModeActive.value = false
                    _soupSelectedIds.value = emptyList()
                    _statusBanner.value = "Brewed a Rare+ Soup Egg!"
                }
                .onFailure { _statusBanner.value = it.message ?: "Failed to brew soup" }
        }
    }

    fun claimDailyReward() {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val eggs = (eggsState.value as? UiState.Success)?.data ?: return
        val todayDay = System.currentTimeMillis() / 86_400_000L
        if (todayDay <= profile.lastDailyClaimDay) {
            _statusBanner.value = "Daily Treats already claimed today!"
            return
        }
        val usedSlots = eggs.map { it.slotIndex }.toSet()
        val freeSlot = (0 until openBeds(profile)).firstOrNull { it !in usedSlots }

        viewModelScope.launch {
            repository.claimDailyReward(currentUserId, profile, todayDay, freeSlot)
                .onSuccess { dayNum ->
                    audioEngine.playRewardChime()
                    _statusBanner.value = "Claimed Day $dayNum Daily Treats!"
                }
                .onFailure { _statusBanner.value = it.message ?: "Could not claim daily reward" }
        }
    }

    // ---------------------------------------------------------------- room

    /** Tap a room variant: buys it first if it costs fish, then puts it on screen. */
    fun selectRoom(roomId: String) {
        viewModelScope.launch {
            repository.selectRoom(roomId)
                .onSuccess { spent ->
                    if (spent > 0L) {
                        audioEngine.playRewardChime()
                        _statusBanner.value = "Room bought!"
                    } else {
                        audioEngine.playMeowChirp()
                    }
                }
                .onFailure { _statusBanner.value = it.message ?: "Could not change the room" }
        }
    }

    fun selectBedLook(slot: Int, id: String) = styleCall("Bed") { repository.setBedLook(slot, id) }

    fun selectCrateLook(id: String) = styleCall("Carrier") { repository.setCrateLook(id) }

    fun selectWall(id: String) = styleCall("Wall") { repository.selectWall(id) }

    fun selectFloor(id: String) = styleCall("Floor") { repository.selectFloor(id) }

    /** [slot]: 0 left, 1 right, 2 wall. A blank [id] empties the spot. */
    fun placeDecor(slot: Int, id: String) = styleCall("Decoration") { repository.placeDecor(slot, id) }

    private fun styleCall(what: String, block: suspend () -> Result<Long>) {
        viewModelScope.launch {
            block()
                .onSuccess { spent ->
                    if (spent > 0L) {
                        audioEngine.playRewardChime()
                        _statusBanner.value = "$what bought!"
                    } else {
                        audioEngine.playMeowChirp()
                    }
                }
                .onFailure { _statusBanner.value = it.message ?: "Could not change that" }
        }
    }

    // ------------------------------------------------------------ carrier / drag

    /** Remembers where a dragged cat was dropped (0..1 across / back-to-front on the floor). */
    fun moveCat(cat: CatEntity, x: Float, y: Float) {
        viewModelScope.launch { repository.moveCat(cat.id, x.toDouble(), y.toDouble()) }
    }

    fun storeCat(cat: CatEntity) {
        val cats = (catsState.value as? UiState.Success)?.data ?: return
        if (cats.count { it.stored } >= Progression.CARRIER_CAPACITY) {
            _statusBanner.value = "Storage is full (${Progression.CARRIER_CAPACITY} cats)!"
            return
        }
        viewModelScope.launch {
            repository.setCatStored(cat.id, true)
                .onSuccess {
                    audioEngine.playMeowChirp()
                    _statusBanner.value = "Stored safely."
                }
                .onFailure { _statusBanner.value = it.message ?: "Could not store the cat" }
        }
    }

    fun releaseCat(cat: CatEntity) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val cats = (catsState.value as? UiState.Success)?.data ?: return
        val inRoom = activeCats(cats).size
        if (inRoom >= profile.nestCapacity) {
            _statusBanner.value = "Room full ($inRoom/${profile.nestCapacity})!"
            return
        }
        viewModelScope.launch {
            repository.setCatStored(cat.id, false)
                .onSuccess { audioEngine.playMeowChirp() }
                .onFailure { _statusBanner.value = it.message ?: "Could not let the cat out" }
        }
    }

    fun showMessage(message: String) {
        _statusBanner.value = message
    }

    /** Claims any seasonal room that is in season right now (e.g. after midnight on a new season). */
    fun refreshSeasonRooms() {
        viewModelScope.launch {
            repository.unlockSeasonRooms().onSuccess { names ->
                if (names.isNotEmpty()) {
                    audioEngine.playRewardChime()
                    _statusBanner.value = "Seasonal room unlocked: ${names.joinToString(", ")}!"
                }
            }
        }
    }

    fun dismissHatchCelebration() {
        _hatchCelebration.value = null
    }

    fun dismissBanner() {
        _statusBanner.value = null
    }

    fun canClaimDaily(profile: PlayerProfile): Boolean {
        val todayDay = System.currentTimeMillis() / 86_400_000L
        return todayDay > profile.lastDailyClaimDay
    }
}
