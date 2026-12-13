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
import com.example.game.DecorSlot
import com.example.game.EggEntity
import com.example.game.PlayerProfile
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

    private companion object {
        const val TAG = "ClustercatVM"
        const val STOP_TIMEOUT_MS = 5000L
        const val MAX_EGG_SLOTS = 4
        /** A new egg is laid by itself this often while there is a free slot. */
        const val AUTO_LAY_INTERVAL_MS = 12_000L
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

    init {
        viewModelScope.launch {
            repository.ensureStarterNest(currentUserId, displayName)
                .onFailure { err ->
                    _statusBanner.value = err.message ?: "Could not initialize starter nest"
                }
        }

        // 500ms clock tick for egg countdowns. Eggs are laid by themselves, but they are
        // NEVER opened by themselves: a ready egg waits until the player taps it.
        viewModelScope.launch {
            while (isActive) {
                delay(500L)
                val now = System.currentTimeMillis()
                _nowEpochMs.value = now
                autoLayTick(now)
            }
        }
    }

    private suspend fun autoLayTick(now: Long) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val cats = (catsState.value as? UiState.Success)?.data ?: return
        val eggs = (eggsState.value as? UiState.Success)?.data ?: return
        if (profile.id.isEmpty()) return

        val usedSlots = eggs.map { it.slotIndex }.toSet()
        val freeSlot = (0 until MAX_EGG_SLOTS).firstOrNull { it !in usedSlots }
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

    /** Optional shortcut: tap an empty egg slot to lay an egg right now instead of waiting. */
    fun layEggNow() {
        val cats = (catsState.value as? UiState.Success)?.data ?: return
        val eggs = (eggsState.value as? UiState.Success)?.data ?: return

        val usedSlots = eggs.map { it.slotIndex }.toSet()
        val freeSlot = (0 until MAX_EGG_SLOTS).firstOrNull { it !in usedSlots }
        if (freeSlot == null) {
            _statusBanner.value = "All egg slots are full! Open an egg first."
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
            audioEngine.playEggTap()
            viewModelScope.launch {
                repository.warmEgg(currentUserId, egg, reduceMs = 1500L)
            }
            return
        }

        if (cats.count { !it.inStorage } + 3 > profile.nestCapacity) {
            _statusBanner.value = "Make room for the three new cats! Use the Carry Box or The Void."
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
        if (profile.yarn < 1L) {
            _statusBanner.value = "Need 1 Yarn to finish an egg right now!"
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

    fun setCatStored(cat: CatEntity, stored: Boolean) {
        viewModelScope.launch {
            repository.setCatStored(cat, stored)
                .onSuccess { _statusBanner.value = if (stored) "${CatCatalog.getCat(cat.speciesId).name} moved into the Carry Box." else "${CatCatalog.getCat(cat.speciesId).name} returned to the room." }
                .onFailure { _statusBanner.value = it.message ?: "Could not move cat" }
        }
    }

    fun sacrificeCatToVoid(cat: CatEntity) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val catName = CatCatalog.getCat(cat.speciesId).name
        if (cat.pinned) {
            _statusBanner.value = "$catName is Favorited! Unpin first before sacrificing."
            return
        }
        viewModelScope.launch {
            repository.sacrificeCat(currentUserId, cat, profile)
                .onSuccess { whiskers ->
                    audioEngine.playVoidWhoosh()
                    _statusBanner.value = "$catName entered The Void (+$whiskers Whiskers)"
                }
                .onFailure { _statusBanner.value = it.message ?: "Failed to sacrifice cat" }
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
        val freeSlot = (0 until MAX_EGG_SLOTS).firstOrNull { it !in usedSlots }
        if (freeSlot == null) {
            _statusBanner.value = "No free egg slot for the Soup Egg!"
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
        val freeSlot = (0 until MAX_EGG_SLOTS).firstOrNull { it !in usedSlots }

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

    /** Tap an item in the Room editor: buys it first if it is still locked, then places it. */
    fun selectRoomItem(itemId: String) {
        viewModelScope.launch {
            repository.selectRoomItem(itemId)
                .onSuccess { spent ->
                    if (spent > 0L) {
                        audioEngine.playRewardChime()
                        _statusBanner.value = "Bought for $spent Whiskers!"
                    } else {
                        audioEngine.playMeowChirp()
                    }
                }
                .onFailure { _statusBanner.value = it.message ?: "Could not change the room" }
        }
    }

    fun clearDecorSlot(slot: DecorSlot) {
        viewModelScope.launch {
            repository.clearDecorSlot(slot)
                .onFailure { _statusBanner.value = it.message ?: "Could not change the room" }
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
