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
import com.example.game.MutationRarity
import com.example.game.PlayerProfile
import com.example.game.UiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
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
        const val BANNER_MS = 3500L
        const val CELEBRATION_MS = 4500L
    }

    private var nestFullWarned = false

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

        // Status banners fade away on their own after a few seconds
        viewModelScope.launch {
            _statusBanner.collectLatest { message ->
                if (message != null) {
                    delay(BANNER_MS)
                    _statusBanner.value = null
                }
            }
        }

        // Smooth 500ms clock tick for egg countdowns, auto-hatching and auto-breeding
        viewModelScope.launch {
            var ticks = 0
            while (isActive) {
                delay(500L)
                _nowEpochMs.value = System.currentTimeMillis()
                ticks++
                tryAutoHatch()
                if (ticks % 14 == 0) { // Every 7 seconds try a passive egg lay if slots are open
                    tryAutoBreedEgg()
                }
            }
        }
    }

    /** Hatches any finished egg on its own (one per tick) as long as the nest has room. */
    private suspend fun tryAutoHatch() {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val cats = (catsState.value as? UiState.Success)?.data ?: return
        val eggs = (eggsState.value as? UiState.Success)?.data ?: return
        val now = _nowEpochMs.value
        val readyEgg = eggs
            .filter { now >= it.readyAtEpochMs }
            .minByOrNull { it.slotIndex } ?: return

        if (cats.size >= profile.nestCapacity) {
            if (!nestFullWarned) {
                nestFullWarned = true
                _statusBanner.value = "Nest full (${cats.size}/${profile.nestCapacity})! Eggs are waiting. Yeet a cat or upgrade the Cozy Cat Tree."
            }
            return
        }
        nestFullWarned = false

        val maxGen = cats.maxOfOrNull { it.generation } ?: 1
        repository.hatchEgg(currentUserId, readyEgg, profile, maxGen)
            .onSuccess { outcome -> announceHatch(outcome) }
            .onFailure { Log.w(TAG, "Auto-hatch skipped: ${it.message}") }
    }

    private fun announceHatch(outcome: HatchOutcome) {
        audioEngine.playHatchPop()
        val rarity = MutationRarity.fromRaw(outcome.cat.rarity)
        val special = outcome.newlyCompletedSetIds.isNotEmpty() || rarity.rank >= MutationRarity.RARE.rank
        if (special) {
            _hatchCelebration.value = outcome
            viewModelScope.launch {
                delay(CELEBRATION_MS)
                if (_hatchCelebration.value === outcome) _hatchCelebration.value = null
            }
        } else {
            val extra = if (outcome.newlyDiscoveredParts.isNotEmpty()) {
                " (+${outcome.newlyDiscoveredParts.size} new part${if (outcome.newlyDiscoveredParts.size > 1) "s" else ""})"
            } else ""
            _statusBanner.value = "Hatched ${outcome.cat.name}!$extra"
        }
    }

    private suspend fun tryAutoBreedEgg() {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val cats = (catsState.value as? UiState.Success)?.data ?: return
        val eggs = (eggsState.value as? UiState.Success)?.data ?: return
        if (cats.isEmpty() || eggs.size >= MAX_EGG_SLOTS) return

        val usedSlots = eggs.map { it.slotIndex }.toSet()
        val freeSlot = (0 until MAX_EGG_SLOTS).firstOrNull { it !in usedSlots } ?: return
        val traits = CatGenetics.breedEgg(
            nestCats = cats,
            mutationLevel = profile.charmMutationLevel,
            speedLevel = profile.charmSpeedLevel,
        )
        repository.spawnEgg(currentUserId, freeSlot, traits)
    }

    fun layEggNow() {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val cats = (catsState.value as? UiState.Success)?.data ?: return
        val eggs = (eggsState.value as? UiState.Success)?.data ?: return

        val usedSlots = eggs.map { it.slotIndex }.toSet()
        val freeSlot = (0 until MAX_EGG_SLOTS).firstOrNull { it !in usedSlots }
        if (freeSlot == null) {
            _statusBanner.value = "Egg nest is full! Hatch an egg first."
            return
        }

        audioEngine.playEggTap()
        viewModelScope.launch {
            val traits = CatGenetics.breedEgg(
                nestCats = cats,
                mutationLevel = profile.charmMutationLevel,
                speedLevel = profile.charmSpeedLevel,
            )
            repository.spawnEgg(currentUserId, freeSlot, traits)
                .onFailure { _statusBanner.value = it.message ?: "Failed to lay egg" }
        }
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

        if (cats.size >= profile.nestCapacity) {
            _statusBanner.value = "Nest full (${cats.size}/${profile.nestCapacity})! Yeet a cat into The Void or upgrade Cozy Cat Tree."
            return
        }

        val maxGen = cats.maxOfOrNull { it.generation } ?: 1
        viewModelScope.launch {
            repository.hatchEgg(currentUserId, egg, profile, maxGen)
                .onSuccess { outcome -> announceHatch(outcome) }
                .onFailure { _statusBanner.value = it.message ?: "Could not hatch egg" }
        }
    }

    fun rushEgg(egg: EggEntity) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        if (profile.catnipBills < 1L) {
            _statusBanner.value = "Need 1 Catnip Bill to instant-hatch!"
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

    fun sacrificeCatToVoid(cat: CatEntity) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        if (cat.pinned) {
            _statusBanner.value = "${cat.name} is Favorited! Unpin first before sacrificing."
            return
        }
        viewModelScope.launch {
            repository.sacrificeCat(currentUserId, cat, profile)
                .onSuccess { whiskers ->
                    audioEngine.playVoidWhoosh()
                    _statusBanner.value = "${cat.name} entered The Void (+$whiskers Whiskers)"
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

    fun claimCheevo(cheevoId: String) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.claimCheevo(currentUserId, cheevoId, profile)
                .onSuccess {
                    audioEngine.playRewardChime()
                    _statusBanner.value = "Badge claimed!"
                }
                .onFailure { _statusBanner.value = it.message ?: "Failed to claim badge" }
        }
    }

    fun upgradeCharm(charmId: String) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.upgradeCharm(currentUserId, charmId, profile)
                .onSuccess {
                    audioEngine.playRewardChime()
                    _statusBanner.value = "Charm upgraded!"
                }
                .onFailure { _statusBanner.value = it.message ?: "Could not upgrade charm" }
        }
    }

    fun dismissHatchCelebration() {
        _hatchCelebration.value = null
    }

    fun dismissBanner() {
        _statusBanner.value = null
    }

    fun computeCheevoProgress(cheevoId: String, profile: PlayerProfile, cats: List<CatEntity>): Int {
        val discoveredSet = profile.discoveredPartIds.toSet()
        val completedSetsCount = CatCatalog.sets.count { set ->
            set.headId in discoveredSet && set.bodyId in discoveredSet && set.wingId in discoveredSet
        }
        val hasHighRarity = cats.any {
            val r = MutationRarity.fromRaw(it.rarity)
            r == MutationRarity.LEGENDARY || r == MutationRarity.CURSED
        } || profile.discoveredPartIds.any { partId ->
            val r = CatCatalog.getPart(partId).rarity
            r == MutationRarity.LEGENDARY || r == MutationRarity.CURSED
        }
        return when (cheevoId) {
            "hatch_1", "hatch_10", "hatch_30", "hatch_100" -> profile.totalHatched
            "void_5", "void_20" -> profile.totalSacrificed
            "parts_6", "parts_18", "parts_36", "parts_48" -> profile.discoveredPartIds.distinct().size
            "set_1", "set_5", "set_10", "set_20" -> completedSetsCount
            "rarity_legendary" -> if (hasHighRarity) 1 else 0
            "streak_3" -> profile.dailyStreak
            else -> 0
        }
    }

    fun canClaimDaily(profile: PlayerProfile): Boolean {
        val todayDay = System.currentTimeMillis() / 86_400_000L
        return todayDay > profile.lastDailyClaimDay
    }
}
