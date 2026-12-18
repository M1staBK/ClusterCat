package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.HatchOutcome
import com.example.game.Achievements
import com.example.game.CatCatalog
import com.example.game.SetTiers
import com.example.game.CatEntity
import com.example.game.EggEntity
import com.example.game.PlayerProfile
import com.example.game.Progression
import com.example.game.RoomStyles
import com.example.game.UiState
import com.example.ui.components.CarrierIcon
import com.example.ui.components.CatSprite
import com.example.ui.components.catFinish
import com.example.ui.components.SketchyCard
import com.example.ui.components.SketchyCloseButton
import com.example.ui.components.VoidHoleSprite
import com.example.ui.components.WhiskerFeatherIcon
import com.example.ui.components.YarnIcon
import com.example.ui.theme.GoldCompleted
import com.example.ui.theme.HudPillDark
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.MintProgressFill
import com.example.ui.theme.MintRibbonActive
import com.example.ui.theme.MintRibbonInactive
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.RarityCursed
import com.example.ui.theme.RarityEpic
import com.example.ui.theme.VoidPurple
import com.example.viewmodel.GameViewModel

/** "Head: Sir Biscuit / Body: ..." helpers shared with the storage sheet. */
internal fun partsTitle(cat: CatEntity): String =
    if (cat.isPure) CatCatalog.getCat(cat.bodyPart).name else "Hybrid ${CatCatalog.getCat(cat.bodyPart).name}"

internal fun partsLine(cat: CatEntity): String =
    "Head ${CatCatalog.getCat(cat.headPart).name} - Body ${CatCatalog.getCat(cat.bodyPart).name} - Tail ${CatCatalog.getCat(cat.tailPart).name}" +
        if (cat.mutant) " (mutant)" else ""

@Composable
fun NestScreen(
    viewModel: GameViewModel,
) {
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val catsState by viewModel.catsState.collectAsStateWithLifecycle()
    val eggsState by viewModel.eggsState.collectAsStateWithLifecycle()
    val nowEpochMs by viewModel.nowEpochMs.collectAsStateWithLifecycle()
    val nextLayAtMs by viewModel.nextLayAtMs.collectAsStateWithLifecycle()
    val hatchCelebration by viewModel.hatchCelebration.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    // messages (bought something, cat went through the flap, ...) fade away after 2 seconds
    androidx.compose.runtime.LaunchedEffect(statusBanner) {
        if (statusBanner != null) {
            kotlinx.coroutines.delay(2000L)
            viewModel.dismissBanner()
        }
    }
    val soupModeActive by viewModel.soupModeActive.collectAsStateWithLifecycle()
    val soupSelectedIds by viewModel.soupSelectedIds.collectAsStateWithLifecycle()
    val breedFirst by viewModel.breedFirst.collectAsStateWithLifecycle()
    val musicEnabled by viewModel.audioEngine.musicEnabled.collectAsStateWithLifecycle()
    val sfxEnabled by viewModel.audioEngine.sfxEnabled.collectAsStateWithLifecycle()
    val musicVolume by viewModel.audioEngine.musicVolume.collectAsStateWithLifecycle()
    val sfxVolume by viewModel.audioEngine.sfxVolume.collectAsStateWithLifecycle()
    val nowPlaying by viewModel.audioEngine.nowPlaying.collectAsStateWithLifecycle()
    val currentTrack by viewModel.audioEngine.currentTrackIndex.collectAsStateWithLifecycle()
    val shuffle by viewModel.audioEngine.shuffleEnabled.collectAsStateWithLifecycle()

    var showGrimoire by remember { mutableStateOf(false) }
    var showDen by remember { mutableStateOf(false) }
    var bedSheetSlot by remember { mutableStateOf<Int?>(null) }
    var showCrateSheet by remember { mutableStateOf(false) }
    var showShop by remember { mutableStateOf(false) }
    var showStorage by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showDailyDialog by remember { mutableStateOf(false) }
    var decorSlot by remember { mutableStateOf<Int?>(null) }
    var rushPending by remember { mutableStateOf<EggEntity?>(null) }
    var inspectedCat by remember { mutableStateOf<CatEntity?>(null) }

    val load = remember { androidx.compose.animation.core.Animatable(0f) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        load.animateTo(1f, androidx.compose.animation.core.tween(2200))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1E2826))
    ) {
        when (val pState = profileState) {
            is UiState.Loading -> Unit

            is UiState.Error -> {
                Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    SketchyCard(containerColor = ParchmentCream) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text("Oops! Could not load your room", style = MaterialTheme.typography.titleLarge)
                            Text(pState.message, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                        }
                    }
                }
            }

            is UiState.Success -> {
                val profile = pState.data
                val allCats = (catsState as? UiState.Success)?.data ?: emptyList()
                val eggs = (eggsState as? UiState.Success)?.data ?: emptyList()

                if (profile == null) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MintRibbonInactive)
                    }
                } else {
                    val dailyAvailable = viewModel.canClaimDaily(profile)
                    val level = Progression.level(profile)
                    val bedsOpen = Progression.bedsUnlocked(level)
                    val roomCats = allCats.filter { !it.stored }
                    val storedCats = allCats.filter { it.stored }
                    val pureFound = profile.discoveredCatIds.size

                    // the whole screen is the room; everything else floats on top of it
                    RoomPlayfield(
                        roomId = profile.roomId,
                        wall = RoomStyles.activeWall(profile),
                        floor = RoomStyles.activeFloor(profile),
                        decor = profile.decor,
                        onDecorTap = { decorSlot = it },
                        cats = roomCats,
                        eggs = eggs,
                        bedsOpen = bedsOpen,
                        nowEpochMs = nowEpochMs,
                        nextLayAtMs = nextLayAtMs,
                        soupSelectedIds = soupSelectedIds,
                        breedFirstId = breedFirst?.id,
                        storedCount = storedCats.size,
                        onCrateTap = { showStorage = true },
                        onCatTap = { cat ->
                            when {
                                breedFirst != null -> viewModel.breedWith(cat)
                                soupModeActive -> viewModel.toggleSoupCandidate(cat)
                                else -> {
                                    viewModel.audioEngine.playMeowChirp()
                                    inspectedCat = cat
                                }
                            }
                        },
                        onCatDrop = { cat, x, y -> viewModel.moveCat(cat, x, y) },
                        onCatToCarrier = { viewModel.storeCat(it) },
                        onCatToVoid = { viewModel.sacrificeCatToVoid(it) },
                        onCatLaidEgg = { id, slot -> viewModel.catLaidEgg(id, slot) },
                        bedLooks = profile.bedLooks,
                        crateLook = profile.crateLook,
                        onBedLongPress = { bedSheetSlot = it },
                        onCrateLongPress = { showCrateSheet = true },
                        onEggTap = { viewModel.onEggTapped(it) },
                        onRushEgg = { rushPending = it },
                        onEmptyBedTap = { slot, open ->
                            if (open) {
                                viewModel.layEggNow()
                            } else {
                                viewModel.showMessage("This bed opens at level ${Progression.bedUnlockLevels[slot]}.")
                            }
                        },
                    )

                    if (roomCats.isEmpty() && eggs.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Surface(
                                color = ParchmentCream.copy(alpha = 0.92f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(2.dp, InkBlack),
                            ) {
                                Text(
                                    text = "Your room is quiet... tap a bed to get an egg!",
                                    style = MaterialTheme.typography.titleMedium.copy(color = InkBlack),
                                    modifier = Modifier.padding(14.dp),
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }

                    RoomHud(
                        profile = profile,
                        catCount = roomCats.size,
                        found = pureFound,
                        total = CatCatalog.cats.size,
                        level = level,
                        levelProgress = Progression.progress(profile),
                        dailyAvailable = dailyAvailable,
                        soupModeActive = soupModeActive,
                        onOpenShop = { showShop = true },
                        onOpenDaily = { showDailyDialog = true },
                        onOpenSettings = { showSettings = true },
                        onOpenGrimoire = { showGrimoire = true },
                        achievementReady = Achievements.claimable(profile).isNotEmpty(),
                        onOpenDen = {
                            viewModel.refreshSeasonRooms()
                            showDen = true
                        },
                        onToggleSoup = {
                            viewModel.cancelBreeding()
                            viewModel.toggleSoupMode()
                        },
                    )

                    // banners float under the HUD
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(top = 176.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        AnimatedVisibility(visible = soupModeActive || breedFirst != null || statusBanner != null) {
                            if (soupModeActive) {
                                SoupModeBanner(
                                    selectedCount = soupSelectedIds.size,
                                    onBrew = { viewModel.brewHairballSoup() },
                                    onCancel = { viewModel.toggleSoupMode() },
                                )
                            } else if (breedFirst != null) {
                                Surface(
                                    modifier = Modifier.widthIn(max = 380.dp),
                                    color = RarityEpic,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(2.dp, InkBlack),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = "Tap a partner for ${CatCatalog.getCat(breedFirst!!.bodyPart).name} (${GameViewModel.BREED_COST} fish bones)",
                                            style = MaterialTheme.typography.labelLarge.copy(color = Color.White, fontWeight = FontWeight.Bold),
                                            modifier = Modifier.weight(1f, fill = false),
                                        )
                                        Button(
                                            onClick = { viewModel.cancelBreeding() },
                                            colors = ButtonDefaults.buttonColors(containerColor = ParchmentCream, contentColor = InkBlack),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                        ) { Text("Cancel") }
                                    }
                                }
                            } else if (statusBanner != null) {
                                Surface(
                                    modifier = Modifier
                                        .widthIn(max = 380.dp)
                                        .clickable { viewModel.dismissBanner() },
                                    color = MintRibbonActive,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(2.dp, InkBlack),
                                ) {
                                    Text(
                                        text = statusBanner ?: "",
                                        style = MaterialTheme.typography.labelLarge.copy(color = InkBlack),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    }

                    inspectedCat?.let { cat ->
                        val liveCat = allCats.firstOrNull { it.id == cat.id }
                        if (liveCat == null || liveCat.stored) {
                            inspectedCat = null
                        } else {
                            CatInspectorDialog(
                                cat = liveCat,
                                onTogglePin = { viewModel.toggleCatPin(liveCat) },
                                onSacrifice = {
                                    viewModel.sacrificeCatToVoid(liveCat)
                                    inspectedCat = null
                                },
                                onStore = {
                                    viewModel.storeCat(liveCat)
                                    inspectedCat = null
                                },
                                onBreed = {
                                    viewModel.startBreeding(liveCat)
                                    inspectedCat = null
                                },
                                onDismiss = { inspectedCat = null },
                            )
                        }
                    }

                    if (showGrimoire) {
                        GrimoireModal(
                            profile = profile,
                            onClaimAchievements = { viewModel.claimAchievements(it) },
                            onDismiss = { showGrimoire = false },
                        )
                    }

                    bedSheetSlot?.let { slot ->
                        BedSheet(
                            slot = slot,
                            profile = profile,
                            onPick = { viewModel.selectBedLook(slot, it) },
                            onDismiss = { bedSheetSlot = null },
                        )
                    }
                    if (showCrateSheet) {
                        CrateSheet(
                            profile = profile,
                            onPick = { viewModel.selectCrateLook(it) },
                            onDismiss = { showCrateSheet = false },
                        )
                    }

                    if (showDen) {
                        DenSheet(
                            profile = profile,
                            onSelectRoom = { viewModel.selectRoom(it) },
                            onSelectWall = { viewModel.selectWall(it) },
                            onSelectFloor = { viewModel.selectFloor(it) },
                            onDismiss = { showDen = false },
                        )
                    }

                    rushPending?.let { egg ->
                        val cost = 1 + egg.rarity.rank
                        androidx.compose.material3.AlertDialog(
                            onDismissRequest = { rushPending = null },
                            title = { Text("Finish this egg now?") },
                            text = { Text("Skipping the wait costs $cost yarn. The ${egg.rarity.label.lowercase()} egg will be ready to open right away.") },
                            confirmButton = {
                                androidx.compose.material3.TextButton(onClick = { viewModel.rushEgg(egg); rushPending = null }) { Text("Spend $cost yarn") }
                            },
                            dismissButton = {
                                androidx.compose.material3.TextButton(onClick = { rushPending = null }) { Text("Keep waiting") }
                            },
                        )
                    }
                    decorSlot?.let { slot ->
                        DecorPicker(
                            slot = slot,
                            profile = profile,
                            onPick = { viewModel.placeDecor(slot, it) },
                            onDismiss = { decorSlot = null },
                        )
                    }

                    if (showShop) {
                        ShopSheet(
                            profile = profile,
                            onBuyEgg = { viewModel.buyEgg(it) },
                            onBuyTonic = { viewModel.buyTonic() },
                            onExchange = { viewModel.exchangeYarn(it) },
                            onBuyRoom = { viewModel.selectRoom(it) },
                            onDismiss = { showShop = false },
                        )
                    }

                    if (showStorage) {
                        StorageSheet(
                            storedCats = storedCats,
                            roomCount = roomCats.size,
                            roomCapacity = profile.nestCapacity,
                            onRelease = { viewModel.releaseCat(it) },
                            onDismiss = { showStorage = false },
                        )
                    }

                    if (showSettings) {
                        SettingsDialog(
                            musicEnabled = musicEnabled,
                            sfxEnabled = sfxEnabled,
                            nowPlaying = nowPlaying,
                            musicVolume = musicVolume,
                            sfxVolume = sfxVolume,
                            onMusicVolume = { viewModel.audioEngine.setMusicVolume(it) },
                            onSfxVolume = { viewModel.audioEngine.setSfxVolume(it) },
                            trackNames = viewModel.audioEngine.trackNames,
                            currentTrack = currentTrack,
                            shuffle = shuffle,
                            onSelectTrack = { viewModel.audioEngine.selectTrack(it) },
                            onToggleShuffle = { viewModel.audioEngine.setShuffle(!shuffle) },
                            onToggleMusic = { viewModel.audioEngine.setMusicEnabled(!musicEnabled) },
                            onToggleSfx = { viewModel.audioEngine.setSfxEnabled(!sfxEnabled) },
                            onRedeem = { code, done -> viewModel.redeemCode(code, done) },
                            onDismiss = { showSettings = false },
                        )
                    }

                    if (showDailyDialog) {
                        DailyRewardsDialog(
                            profile = profile,
                            canClaim = dailyAvailable,
                            onClaim = { viewModel.claimDailyReward() },
                            onDismiss = { showDailyDialog = false },
                        )
                    }

                    AnimatedVisibility(
                        visible = hatchCelebration != null,
                        enter = fadeIn() + scaleIn(initialScale = 0.85f),
                        exit = fadeOut() + scaleOut(targetScale = 0.9f),
                    ) {
                        hatchCelebration?.let { outcome ->
                            val liveCat = allCats.firstOrNull { it.id == outcome.cat.id } ?: outcome.cat
                            HatchCelebrationDialog(
                                outcome = outcome,
                                favorited = liveCat.pinned,
                                onFavorite = { viewModel.toggleCatPin(liveCat) },
                                onSacrifice = {
                                    viewModel.sacrificeCatToVoid(liveCat)
                                    viewModel.dismissHatchCelebration()
                                },
                                onDismiss = { viewModel.dismissHatchCelebration() },
                            )
                        }
                    }
                }
            }
        }
        if (load.value < 1f || profileState is UiState.Loading) CatLoadingScreen(load.value)
    }
}

// ------------------------------------------------------------------------ HUD

@Composable
private fun DarkPill(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = HudPillDark.copy(alpha = 0.92f),
        border = BorderStroke(2.dp, Color(0xFF5B534A)),
    ) { content() }
}

@Composable
private fun RoundHudButton(
    icon: ImageVector,
    description: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: Boolean = false,
) {
    Box(modifier = modifier) {
        Surface(
            onClick = onClick,
            modifier = Modifier.size(46.dp),
            shape = CircleShape,
            color = color,
            border = BorderStroke(2.5.dp, InkBlack),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = description, tint = InkBlack, modifier = Modifier.size(24.dp))
            }
        }
        if (badge) {
            Box(
                modifier = Modifier
                    .size(13.dp)
                    .align(Alignment.TopEnd)
                    .clip(CircleShape)
                    .background(RarityCursed)
                    .border(1.5.dp, InkBlack, CircleShape)
            )
        }
    }
}

@Composable
private fun WideHudButton(
    label: String,
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: Boolean = false,
) {
  Box(modifier = modifier.height(44.dp)) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(14.dp),
        color = if (active) VoidPurple else HudPillDark.copy(alpha = 0.92f),
        border = BorderStroke(2.dp, if (active) MintRibbonInactive else Color(0xFF5B534A)),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = ParchmentCream, modifier = Modifier.size(20.dp))
            Text(
                "  $label",
                style = MaterialTheme.typography.labelLarge.copy(color = ParchmentCream, fontWeight = FontWeight.Bold, fontSize = 12.sp),
                maxLines = 1,
            )
        }
    }
    if (badge) {
        Box(
            modifier = Modifier
                .size(13.dp)
                .align(Alignment.TopEnd)
                .clip(CircleShape)
                .background(RarityCursed)
                .border(1.5.dp, InkBlack, CircleShape)
        )
    }
  }
}

/**
 * Portrait HUD: money and round buttons on top, counters and level under that, and the three big
 * buttons (Grimoire, The Den, Soup) below. The middle of the top stays free for the ceiling fan.
 */
@Composable
private fun RoomHud(
    profile: PlayerProfile,
    catCount: Int,
    found: Int,
    total: Int,
    level: Int,
    levelProgress: Float,
    dailyAvailable: Boolean,
    soupModeActive: Boolean,
    onOpenShop: () -> Unit,
    onOpenDaily: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenGrimoire: () -> Unit,
    achievementReady: Boolean,
    onOpenDen: () -> Unit,
    onToggleSoup: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(start = 10.dp, end = 10.dp, top = 16.dp, bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                DarkPill {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        WhiskerFeatherIcon(iconSize = 22.dp)
                        Text("%,d".format(profile.whiskers), style = MaterialTheme.typography.labelLarge.copy(color = Color.White, fontWeight = FontWeight.Bold))
                    }
                }
                DarkPill {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        YarnIcon(iconSize = 22.dp)
                        Text("%,d".format(profile.yarn), style = MaterialTheme.typography.labelLarge.copy(color = Color.White, fontWeight = FontWeight.Bold))
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundHudButton(Icons.Default.ShoppingCart, "Shop", MintRibbonInactive, onOpenShop, Modifier.testTag("open_shop_button"))
                RoundHudButton(
                    Icons.Default.CardGiftcard, "Daily treats",
                    if (dailyAvailable) GoldCompleted else MintRibbonInactive,
                    onOpenDaily,
                    Modifier.testTag("daily_rewards_button"),
                    badge = dailyAvailable,
                )
                RoundHudButton(Icons.Default.Settings, "Settings", ParchmentCream, onOpenSettings, Modifier.testTag("settings_button"))
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DarkPill(Modifier.weight(1.25f)) {
                Text(
                    "Cats: $catCount/${profile.nestCapacity}  |  Found: $found/$total",
                    style = MaterialTheme.typography.labelMedium.copy(color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    maxLines = 1,
                )
            }
            DarkPill(Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text("Lv $level", style = MaterialTheme.typography.labelMedium.copy(color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(7.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF3A3632)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(levelProgress.coerceIn(0.04f, 1f))
                                .height(7.dp)
                                .background(MintProgressFill)
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            WideHudButton("GRIMOIRE", Icons.Default.Book, false, onOpenGrimoire, Modifier.weight(1f).testTag("open_grimoire_button"), badge = achievementReady)
            WideHudButton("THE DEN", Icons.Default.Home, false, onOpenDen, Modifier.weight(1f).testTag("open_room_button"))
            WideHudButton("SOUP", Icons.Default.LocalFireDepartment, soupModeActive, onToggleSoup, Modifier.weight(1f).testTag("soup_mode_button"))
        }
    }
}

@Composable
private fun SoupModeBanner(
    selectedCount: Int,
    onBrew: () -> Unit,
    onCancel: () -> Unit,
) {
    SketchyCard(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
        containerColor = VoidPurple,
        borderColor = InkBlack,
        cornerRadius = 14.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "HAIRBALL SOUP ($selectedCount/3 Cats)",
                    style = MaterialTheme.typography.titleMedium.copy(color = ParchmentCream, fontWeight = FontWeight.Bold),
                )
                Text(
                    text = "Tap 3 unpinned cats to brew a Rare+ Mystery Egg!",
                    style = MaterialTheme.typography.labelSmall.copy(color = MintRibbonActive),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(
                    onClick = onBrew,
                    enabled = selectedCount == 3,
                    colors = ButtonDefaults.buttonColors(containerColor = GoldCompleted, contentColor = InkBlack),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                ) {
                    Text("BREW", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onCancel,
                    colors = ButtonDefaults.buttonColors(containerColor = ParchmentCream, contentColor = InkBlack),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text("Cancel")
                }
            }
        }
    }
}

@Composable
private fun PartChip(label: String, speciesId: String) {
    val sp = CatCatalog.getCat(speciesId)
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = ParchmentWarm,
        border = BorderStroke(1.5.dp, InkBlack),
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelSmall.copy(color = InkCharcoal, fontSize = 9.sp))
            Text(sp.name, style = MaterialTheme.typography.labelMedium.copy(color = sp.rarity.color, fontWeight = FontWeight.Bold), maxLines = 1)
        }
    }
}

@Composable
private fun PartChips(cat: CatEntity) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        PartChip("HEAD", cat.headPart)
        PartChip("BODY", cat.bodyPart)
        PartChip("TAIL", cat.tailPart)
    }
}

@Composable
private fun CatInspectorDialog(
    cat: CatEntity,
    onTogglePin: () -> Unit,
    onSacrifice: () -> Unit,
    onStore: () -> Unit,
    onBreed: () -> Unit,
    onDismiss: () -> Unit,
) {
    BackHandler { onDismiss() }
    val species = CatCatalog.getCat(cat.bodyPart)
    val set = CatCatalog.getSet(species.setId)
    val topRarity = listOf(cat.headPart, cat.bodyPart, cat.tailPart).map { CatCatalog.getCat(it).rarity }.maxByOrNull { it.ordinal } ?: species.rarity
    val earnedWhiskers = topRarity.whiskerReward

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .clickable(onClick = onDismiss)
            .padding(12.dp),
        contentAlignment = Alignment.Center,
    ) {
        SketchyCard(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .clickable(enabled = false, onClick = {}),
            containerColor = ParchmentCream,
            cornerRadius = 22.dp,
            shadowOffset = 5.dp,
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(partsTitle(cat), style = MaterialTheme.typography.titleLarge.copy(color = InkBlack, fontWeight = FontWeight.Bold))
                        Text(
                            when {
                                cat.mutant -> "MUTANT hybrid"
                                cat.isPure -> "${set.name} - ${species.rarity.label}" + if (cat.finish > 0) " - ${SetTiers.label(cat.finish)}" else ""
                                else -> "Hybrid cat" + if (cat.finish > 0) " - ${SetTiers.label(cat.finish)}" else ""
                            },
                            style = MaterialTheme.typography.labelLarge.copy(color = if (cat.mutant) RarityEpic else topRarity.color),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconButton(onClick = onTogglePin) {
                            Icon(
                                imageVector = if (cat.pinned) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorite Cat",
                                tint = if (cat.pinned) RarityCursed else InkBlack,
                            )
                        }
                        SketchyCloseButton(onClick = onDismiss)
                    }
                }

                CatSprite(
                    speciesId = cat.speciesId,
                    size = 130.dp,
                    headId = cat.headPart,
                    tailId = cat.tailPart,
                    modifier = Modifier.catFinish(cat.finish),
                )

                PartChips(cat)

                Text(
                    text = species.flavor,
                    style = MaterialTheme.typography.bodyMedium.copy(color = InkCharcoal),
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "Hatched #${cat.generation}",
                    style = MaterialTheme.typography.labelSmall.copy(color = InkCharcoal),
                )

                Button(
                    onClick = onBreed,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("breed_cat_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RarityEpic, contentColor = Color.White),
                    border = BorderStroke(2.dp, InkBlack),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(20.dp))
                        Text(text = "Breed (${GameViewModel.BREED_COST} fish bones)", fontWeight = FontWeight.Bold)
                    }
                }

                Button(
                    onClick = onStore,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("store_cat_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MintRibbonInactive, contentColor = InkBlack),
                    border = BorderStroke(2.dp, InkBlack),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CarrierIcon(iconSize = 26.dp)
                        Text(text = "Put in storage", fontWeight = FontWeight.Bold)
                    }
                }

            }
        }
    }
}

/**
 * The reveal screen: a spotlight on a pedestal, the three parts in circles, the set banner, and
 * Sacrifice / Favorite / Keep it at the bottom.
 */
@Composable
private fun HatchCelebrationDialog(
    outcome: HatchOutcome,
    favorited: Boolean,
    onFavorite: () -> Unit,
    onSacrifice: () -> Unit,
    onDismiss: () -> Unit,
) {
    BackHandler { onDismiss() }
    val cat = outcome.cat
    var dragOffset by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    var dragging by remember { mutableStateOf(false) }
    var overVoid by remember { mutableStateOf(false) }
    var partsTop by remember { mutableStateOf(0f) }
    var voidBounds by remember { mutableStateOf(androidx.compose.ui.geometry.Rect.Zero) }
    val canRelease = !cat.pinned && !favorited
    val species = CatCatalog.getCat(cat.bodyPart)
    val set = CatCatalog.getSet(species.setId)
    val rarity = listOf(cat.headPart, cat.bodyPart, cat.tailPart).map { CatCatalog.getCat(it).rarity }.maxByOrNull { it.rank } ?: species.rarity
    val title = when {
        outcome.mutant -> "A MUTATION!"
        outcome.isHybrid -> "You hatched a hybrid!"
        outcome.isNewSpecies && cat.finish == SetTiers.HOLO -> "NEW HOLO CAT!"
        outcome.isNewSpecies && cat.finish == SetTiers.GILDED -> "NEW GILDED CAT!"
        outcome.isNewSpecies -> "NEW CAT FOUND!"
        cat.finish == SetTiers.HOLO -> "A Holo cat hatched!"
        cat.finish == SetTiers.GILDED -> "A Gilded cat hatched!"
        else -> "It hatched!"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(enabled = false, onClick = {}),
    ) {
        // the spotlight cone and the pedestal
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width; val h = size.height
            val cone = androidx.compose.ui.graphics.Path().apply {
                moveTo(w * 0.40f, 0f); lineTo(w * 0.60f, 0f); lineTo(w * 0.86f, h * 0.60f); lineTo(w * 0.14f, h * 0.60f); close()
            }
            drawPath(cone, Brush.verticalGradient(listOf(rarity.color.copy(alpha = 0.55f), rarity.color.copy(alpha = 0.10f)), 0f, h * 0.6f))
            drawOval(Color(0xFF1E1A1A), androidx.compose.ui.geometry.Offset(w * 0.04f, partsTop - h * 0.115f), androidx.compose.ui.geometry.Size(w * 0.92f, h * 0.20f))
            drawOval(Color.White, androidx.compose.ui.geometry.Offset(w * 0.17f, partsTop - h * 0.08f), androidx.compose.ui.geometry.Size(w * 0.66f, h * 0.15f))
            drawOval(Color(0xFFB0B0B0), androidx.compose.ui.geometry.Offset(w * 0.28f, partsTop - h * 0.035f), androidx.compose.ui.geometry.Size(w * 0.44f, h * 0.05f))
        }
        Column(
            modifier = Modifier.fillMaxSize().statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(24.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium.copy(color = if (outcome.mutant) RarityEpic else GoldCompleted, fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Spacer(Modifier.fillMaxWidth().weight(1.05f))
            // the three parts
            Surface(
                modifier = Modifier.padding(horizontal = 16.dp).onGloballyPositioned { partsTop = it.boundsInRoot().top },
                shape = RoundedCornerShape(36.dp),
                color = Color(0xFF3A3322).copy(alpha = 0.9f),
                border = BorderStroke(2.dp, Color(0xFF8A7440)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    PartCircle("Head", cat.headPart, cat.speciesId, cat.headPart, cat.tailPart, 0, cat.finish)
                    PartCircle("Body", cat.bodyPart, cat.speciesId, cat.headPart, cat.tailPart, 1, cat.finish)
                    PartCircle("Tail", cat.tailPart, cat.speciesId, cat.headPart, cat.tailPart, 2, cat.finish)
                }
            }
            Spacer(Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = rarity.color.copy(alpha = 0.9f),
                border = BorderStroke(2.dp, Color.Black),
            ) {
                Text(
                    text = if (cat.isPure) "${set.name} - ${rarity.label}" else "Hybrid - ${rarity.label}",
                    style = MaterialTheme.typography.labelLarge.copy(color = Color.White, fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (cat.isPure) "You hatched a ${species.name}!" else "You hatched a ${partsTitle(cat)}!",
                style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Text(
                text = if (cat.isPure) species.flavor else "Only a cat with the same head, body and tail counts for your Grimoire. Keep breeding to complete a set!",
                style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFFBFBAB0)),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
            )
            if (outcome.isNewSpecies) {
                Text(
                    if (cat.finish == 0) "Added to your Cat Grimoire!" else "Added to your ${SetTiers.label(cat.finish)} collection!",
                    style = MaterialTheme.typography.labelLarge.copy(color = MintRibbonInactive, fontWeight = FontWeight.Bold))
            }
            if (outcome.newlyCompletedSetIds.isNotEmpty()) {
                val names = outcome.newlyCompletedSetIds.joinToString(", ") { CatCatalog.getSet(it).name }
                val round = when (outcome.completedFinish) { SetTiers.HOLO -> "HOLO SET COMPLETE"; SetTiers.GILDED -> "GILDED SET COMPLETE"; else -> "SET COMPLETE" }
                Text(
                    "$round: $names! +${outcome.bonusYarn} yarn",
                    style = MaterialTheme.typography.labelLarge.copy(color = GoldCompleted, fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center,
                )
                if (outcome.startedRoundSetIds.isNotEmpty()) {
                    val next = if (outcome.completedFinish == SetTiers.PLAIN) "Holo" else "Gilded"
                    Text(
                        "$names is now $next! New cats from it hatch $next.",
                        style = MaterialTheme.typography.labelMedium.copy(color = MintRibbonInactive, fontWeight = FontWeight.Bold),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp),
                    )
                }
            }
            Spacer(Modifier.weight(0.45f))
            // bottom bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shape = RoundedCornerShape(topStart = 60.dp, topEnd = 60.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(start = 22.dp, end = 22.dp, top = 18.dp, bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .onGloballyPositioned { voidBounds = it.boundsInRoot() }
                            .clickable(enabled = !cat.pinned && !favorited, onClick = onSacrifice)
                            .testTag("yeet_void_button"),
                    ) {
                        VoidHoleSprite(size = 76.dp, modifier = Modifier.scale(if (overVoid) 1.3f else 1f))
                        Text(if (overVoid) "Let go!" else "Sacrifice?", style = MaterialTheme.typography.titleMedium.copy(color = if (favorited) Color.Gray else InkBlack, fontWeight = FontWeight.Bold))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.Bottom) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable(onClick = onFavorite)) {
                            Box(
                                modifier = Modifier.size(62.dp).clip(CircleShape).background(Color(0xFFE6E6E6)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (favorited) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Favorite",
                                    tint = if (favorited) RarityCursed else InkBlack,
                                    modifier = Modifier.size(34.dp),
                                )
                            }
                            Text("Favorite?", style = MaterialTheme.typography.titleMedium.copy(color = InkBlack, fontWeight = FontWeight.Bold))
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable(onClick = onDismiss).testTag("hatch_awesome_button"),
                        ) {
                            Box(
                                modifier = Modifier.size(74.dp).clip(CircleShape).background(MintRibbonInactive).border(3.dp, InkBlack, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Keep it", tint = InkBlack, modifier = Modifier.size(40.dp))
                            }
                            Text("Keep it!", style = MaterialTheme.typography.titleMedium.copy(color = InkBlack, fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }

        // the new cat stands in the spotlight, centred on the pedestal; drag it onto the void to let it go
        androidx.compose.foundation.layout.BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val density = androidx.compose.ui.platform.LocalDensity.current
            // as big as fits between the title and the parts card
            val roomAbove = with(density) { partsTop.toDp() } - 100.dp
            val catDp = (roomAbove / 0.66f).coerceIn(150.dp, 270.dp)
            val catPx = with(density) { catDp.toPx() }
            val homeX = (with(density) { maxWidth.toPx() } - catPx) / 2f
            val homeY = partsTop - catPx * 0.72f
            val settle by androidx.compose.animation.core.animateFloatAsState(
                targetValue = if (dragging) 1f else 0f,
                animationSpec = androidx.compose.animation.core.tween(150),
                label = "catLift",
            )
            Box(
                modifier = Modifier
                    .offset { androidx.compose.ui.unit.IntOffset((homeX + dragOffset.x).toInt(), (homeY + dragOffset.y).toInt()) }
                    .size(catDp)
                    .graphicsLayer { scaleX = 1f + 0.08f * settle; scaleY = 1f + 0.08f * settle }
                    .pointerInput(canRelease) {
                        detectDragGestures(
                            onDragStart = { dragging = true },
                            onDrag = { change, amount ->
                                change.consume()
                                dragOffset += amount
                                val centre = androidx.compose.ui.geometry.Offset(homeX + dragOffset.x + catPx / 2f, homeY + dragOffset.y + catPx / 2f)
                                overVoid = canRelease && voidBounds.inflate(30f).contains(centre)
                            },
                            onDragEnd = {
                                val release = overVoid && canRelease
                                dragging = false
                                overVoid = false
                                dragOffset = androidx.compose.ui.geometry.Offset.Zero
                                if (release) onSacrifice()
                            },
                            onDragCancel = {
                                dragging = false
                                overVoid = false
                                dragOffset = androidx.compose.ui.geometry.Offset.Zero
                            },
                        )
                    },
            ) {
                CatSprite(
                    speciesId = cat.speciesId,
                    size = catDp,
                    headId = cat.headPart,
                    tailId = cat.tailPart,
                    pose = null,
                )
            }
        }
    }
}

/** A round badge showing one part of the cat (what it is, and which species it came from). */
@Composable
private fun PartCircle(label: String, partId: String, bodyId: String, headId: String, tailId: String, which: Int, finish: Int = 0) {
    val sp = CatCatalog.getCat(partId)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.size(70.dp).clip(CircleShape).background(Color.White).border(3.dp, sp.rarity.color, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            // the whole cat of that species, zoomed in on the part
            CatSprite(
                speciesId = partId,
                size = 120.dp,
                animate = false,
                showShadow = false,
                showHalo = false,
                modifier = Modifier.catFinish(finish).graphicsLayer {
                    scaleX = 0.9f; scaleY = 0.9f
                    translationX = when (which) { 0 -> 10f; 1 -> 0f; else -> -14f }
                    translationY = when (which) { 0 -> 8f; 1 -> 6f; else -> 10f }
                },
            )
        }
        Text(sp.name, style = MaterialTheme.typography.labelSmall.copy(color = sp.rarity.color, fontWeight = FontWeight.Bold), maxLines = 1)
        Text(label, style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFFBFBAB0), fontSize = 9.sp))
    }
}
