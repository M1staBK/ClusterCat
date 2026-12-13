package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.HatchOutcome
import com.example.game.CatCatalog
import com.example.game.CatEntity
import com.example.game.PlayerProfile
import com.example.game.Progression
import com.example.game.UiState
import com.example.ui.components.CarrierIcon
import com.example.ui.components.CatFaceIcon
import com.example.ui.components.CatSprite
import com.example.ui.components.CurrencyPill
import com.example.ui.components.EqualizerBars
import com.example.ui.components.SketchyCard
import com.example.ui.components.SketchyCloseButton
import com.example.ui.components.VoidHoleSprite
import com.example.ui.components.WhiskerFeatherIcon
import com.example.ui.components.YarnIcon
import com.example.ui.theme.GoldCompleted
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.MintProgressFill
import com.example.ui.theme.MintRibbonActive
import com.example.ui.theme.MintRibbonInactive
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.RarityCursed
import com.example.ui.theme.VoidPurple
import com.example.viewmodel.GameViewModel

/** Size of the hot corner (top right) where a dragged cat is dropped into the carrier. */
private const val CARRIER_ZONE_DP = 120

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
    val soupModeActive by viewModel.soupModeActive.collectAsStateWithLifecycle()
    val soupSelectedIds by viewModel.soupSelectedIds.collectAsStateWithLifecycle()
    val musicEnabled by viewModel.audioEngine.musicEnabled.collectAsStateWithLifecycle()

    var showGrimoire by remember { mutableStateOf(false) }
    var showRooms by remember { mutableStateOf(false) }
    var showCarrier by remember { mutableStateOf(false) }
    var showDailyDialog by remember { mutableStateOf(false) }
    var inspectedCat by remember { mutableStateOf<CatEntity?>(null) }
    var carrierHot by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1E2826))
    ) {
        when (val pState = profileState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        CircularProgressIndicator(color = MintRibbonInactive)
                        Text(
                            text = "Warming up your cat room...",
                            style = MaterialTheme.typography.titleMedium.copy(color = ParchmentCream),
                        )
                    }
                }
            }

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

                    // the whole screen is the room; everything else floats on top of it
                    RoomPlayfield(
                        roomId = profile.roomId,
                        cats = roomCats,
                        eggs = eggs,
                        bedsOpen = bedsOpen,
                        nowEpochMs = nowEpochMs,
                        nextLayAtMs = nextLayAtMs,
                        soupSelectedIds = soupSelectedIds,
                        carrierZoneDp = CARRIER_ZONE_DP,
                        onCarrierHot = { carrierHot = it },
                        onCatTap = { cat ->
                            if (soupModeActive) {
                                viewModel.toggleSoupCandidate(cat)
                            } else {
                                viewModel.audioEngine.playMeowChirp()
                                inspectedCat = cat
                            }
                        },
                        onCatDrop = { cat, x, y -> viewModel.moveCat(cat, x, y) },
                        onCatToCarrier = { viewModel.storeCat(it) },
                        onEggTap = { viewModel.onEggTapped(it) },
                        onRushEgg = { viewModel.rushEgg(it) },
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
                        level = level,
                        levelProgress = Progression.progress(profile),
                        carrierCount = storedCats.size,
                        carrierHot = carrierHot,
                        musicEnabled = musicEnabled,
                        dailyAvailable = dailyAvailable,
                        soupModeActive = soupModeActive,
                        onToggleMusic = { viewModel.audioEngine.setMusicEnabled(!musicEnabled) },
                        onOpenDaily = { showDailyDialog = true },
                        onOpenGrimoire = { showGrimoire = true },
                        onOpenRooms = {
                            viewModel.refreshSeasonRooms()
                            showRooms = true
                        },
                        onToggleSoup = { viewModel.toggleSoupMode() },
                        onOpenCarrier = { showCarrier = true },
                    )

                    // banners float under the top-centre of the screen
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(top = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        AnimatedVisibility(visible = soupModeActive || statusBanner != null) {
                            if (soupModeActive) {
                                SoupModeBanner(
                                    selectedCount = soupSelectedIds.size,
                                    onBrew = { viewModel.brewHairballSoup() },
                                    onCancel = { viewModel.toggleSoupMode() },
                                )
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
                                onDismiss = { inspectedCat = null },
                            )
                        }
                    }

                    if (showGrimoire) {
                        GrimoireModal(
                            profile = profile,
                            onDismiss = { showGrimoire = false },
                        )
                    }

                    if (showRooms) {
                        RoomsSheet(
                            profile = profile,
                            onSelect = { viewModel.selectRoom(it) },
                            onDismiss = { showRooms = false },
                        )
                    }

                    if (showCarrier) {
                        CarrierSheet(
                            storedCats = storedCats,
                            roomCount = roomCats.size,
                            roomCapacity = profile.nestCapacity,
                            onRelease = { viewModel.releaseCat(it) },
                            onDismiss = { showCarrier = false },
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
                            HatchCelebrationDialog(
                                outcome = outcome,
                                onDismiss = { viewModel.dismissHatchCelebration() },
                            )
                        }
                    }
                }
            }
        }
    }
}

/** One small square button in the top-left row (icon + tiny label). */
@Composable
private fun HudTile(
    label: String,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: Boolean = false,
    icon: @Composable () -> Unit,
) {
    Box(modifier = modifier) {
        Surface(
            onClick = onClick,
            modifier = Modifier.size(width = 52.dp, height = 54.dp),
            shape = RoundedCornerShape(14.dp),
            color = containerColor,
            border = BorderStroke(2.5.dp, InkBlack),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(modifier = Modifier.size(24.dp), contentAlignment = Alignment.Center) { icon() }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(color = InkBlack, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                    maxLines = 1,
                )
            }
        }
        if (badge) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .align(Alignment.TopEnd)
                    .clip(CircleShape)
                    .background(RarityCursed)
                    .border(1.5.dp, InkBlack, CircleShape)
            )
        }
    }
}

/**
 * Everything that used to live at the bottom is up here now: counter, level and the buttons on
 * the left, currencies and the cat carrier on the right.
 */
@Composable
private fun RoomHud(
    profile: PlayerProfile,
    catCount: Int,
    level: Int,
    levelProgress: Float,
    carrierCount: Int,
    carrierHot: Boolean,
    musicEnabled: Boolean,
    dailyAvailable: Boolean,
    soupModeActive: Boolean,
    onToggleMusic: () -> Unit,
    onOpenDaily: () -> Unit,
    onOpenGrimoire: () -> Unit,
    onOpenRooms: () -> Unit,
    onToggleSoup: () -> Unit,
    onOpenCarrier: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Column(
            modifier = Modifier.align(Alignment.TopStart),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // cat counter + level
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ParchmentCream,
                border = BorderStroke(2.5.dp, InkBlack),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CatFaceIcon(iconSize = 30.dp, tint = Color.White)
                        Text(
                            "$catCount/${profile.nestCapacity}",
                            style = MaterialTheme.typography.titleMedium.copy(color = InkBlack, fontWeight = FontWeight.Bold, fontSize = 17.sp),
                        )
                    }
                    Column(
                        modifier = Modifier.width(66.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            "Level $level",
                            style = MaterialTheme.typography.labelMedium.copy(color = InkBlack, fontWeight = FontWeight.Bold),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(ParchmentWarm)
                                .border(1.5.dp, InkBlack, RoundedCornerShape(50)),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(levelProgress.coerceIn(0.04f, 1f))
                                    .height(8.dp)
                                    .background(MintProgressFill)
                            )
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                HudTile(
                    label = "Music",
                    containerColor = if (musicEnabled) MintRibbonInactive else ParchmentWarm,
                    onClick = onToggleMusic,
                    modifier = Modifier.testTag("music_toggle_button"),
                ) { EqualizerBars(active = musicEnabled) }
                HudTile(
                    label = "Daily",
                    containerColor = if (dailyAvailable) GoldCompleted else ParchmentWarm,
                    onClick = onOpenDaily,
                    badge = dailyAvailable,
                    modifier = Modifier.testTag("daily_rewards_button"),
                ) { Icon(Icons.Default.CardGiftcard, contentDescription = "Daily Treats", tint = InkBlack) }
                HudTile(
                    label = "Book",
                    containerColor = MintRibbonInactive,
                    onClick = onOpenGrimoire,
                    modifier = Modifier.testTag("open_grimoire_button"),
                ) { Icon(Icons.Default.Book, contentDescription = "Grimoire", tint = InkBlack) }
                HudTile(
                    label = "Rooms",
                    containerColor = GoldCompleted,
                    onClick = onOpenRooms,
                    modifier = Modifier.testTag("open_room_button"),
                ) { Icon(Icons.Default.Palette, contentDescription = "Rooms", tint = InkBlack) }
                HudTile(
                    label = "Soup",
                    containerColor = if (soupModeActive) VoidPurple else ParchmentCream,
                    onClick = onToggleSoup,
                    modifier = Modifier.testTag("soup_mode_button"),
                ) {
                    Icon(
                        Icons.Default.LocalFireDepartment,
                        contentDescription = "Soup",
                        tint = if (soupModeActive) ParchmentCream else InkBlack,
                    )
                }
            }
        }

        Row(
            modifier = Modifier.align(Alignment.TopEnd),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.End) {
                CurrencyPill(
                    valueText = "%,d".format(profile.whiskers),
                    iconContent = { WhiskerFeatherIcon() },
                )
                CurrencyPill(
                    valueText = "%,d".format(profile.yarn),
                    iconContent = { YarnIcon() },
                )
            }

            // the cat carrier: tap to open, or drop a dragged cat on it
            val hotScale by animateFloatAsState(if (carrierHot) 1.18f else 1f, label = "carrierHot")
            Box(modifier = Modifier.scale(hotScale)) {
                Surface(
                    onClick = onOpenCarrier,
                    modifier = Modifier.size(64.dp).testTag("open_carrier_button"),
                    shape = RoundedCornerShape(16.dp),
                    color = if (carrierHot) GoldCompleted else ParchmentCream,
                    border = BorderStroke(if (carrierHot) 4.dp else 2.5.dp, InkBlack),
                ) {
                    Box(contentAlignment = Alignment.Center) { CarrierIcon(iconSize = 46.dp) }
                }
                if (carrierCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(MintRibbonActive)
                            .border(1.5.dp, InkBlack, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("$carrierCount", style = MaterialTheme.typography.labelSmall.copy(color = InkBlack, fontWeight = FontWeight.Bold, fontSize = 10.sp))
                    }
                }
            }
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
private fun CatInspectorDialog(
    cat: CatEntity,
    onTogglePin: () -> Unit,
    onSacrifice: () -> Unit,
    onStore: () -> Unit,
    onDismiss: () -> Unit,
) {
    BackHandler { onDismiss() }
    val species = CatCatalog.getCat(cat.speciesId)
    val set = CatCatalog.getSet(species.setId)
    val earnedWhiskers = species.rarity.whiskerReward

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
                        Text(species.name, style = MaterialTheme.typography.titleLarge.copy(color = InkBlack, fontWeight = FontWeight.Bold))
                        Text(
                            "${set.name} • ${species.rarity.label}",
                            style = MaterialTheme.typography.labelLarge.copy(color = species.rarity.color),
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
                )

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
                        Text(text = "Tuck into the carrier", fontWeight = FontWeight.Bold)
                    }
                }

                Button(
                    onClick = onSacrifice,
                    enabled = !cat.pinned,
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("yeet_void_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (cat.pinned) ParchmentWarm else VoidPurple,
                        contentColor = if (cat.pinned) InkCharcoal else ParchmentCream,
                    ),
                    border = BorderStroke(2.dp, InkBlack),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        VoidHoleSprite(size = 28.dp)
                        Text(
                            text = if (cat.pinned) "Favorited (Protected)" else "Yeet into The Void (+$earnedWhiskers fish)",
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HatchCelebrationDialog(
    outcome: HatchOutcome,
    onDismiss: () -> Unit,
) {
    BackHandler { onDismiss() }
    val cat = outcome.cat
    val species = CatCatalog.getCat(cat.speciesId)
    val set = CatCatalog.getSet(species.setId)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f))
            .clickable(onClick = onDismiss)
            .padding(12.dp),
        contentAlignment = Alignment.Center,
    ) {
        SketchyCard(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .clickable(enabled = false, onClick = {}),
            containerColor = ParchmentCream,
            cornerRadius = 24.dp,
            shadowOffset = 6.dp,
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = if (outcome.isNewSpecies) "NEW CAT FOUND!" else "IT HATCHED!",
                    style = MaterialTheme.typography.headlineMedium.copy(color = InkBlack, fontWeight = FontWeight.Bold),
                )
                Text(
                    text = "${species.name} (${species.rarity.label})",
                    style = MaterialTheme.typography.titleMedium.copy(color = InkCharcoal),
                )

                CatSprite(
                    speciesId = cat.speciesId,
                    size = 140.dp,
                )

                Text(
                    text = "${set.name} set",
                    style = MaterialTheme.typography.labelLarge.copy(color = InkCharcoal, fontWeight = FontWeight.Bold),
                )
                Text(
                    text = species.flavor,
                    style = MaterialTheme.typography.bodyMedium.copy(color = InkCharcoal),
                    textAlign = TextAlign.Center,
                )

                if (outcome.isNewSpecies) {
                    Surface(
                        color = MintRibbonActive,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(2.dp, InkBlack),
                    ) {
                        Text(
                            text = "Added to your Cat Grimoire!",
                            style = MaterialTheme.typography.labelLarge.copy(color = InkBlack),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                if (outcome.newlyCompletedSetIds.isNotEmpty()) {
                    Surface(
                        color = GoldCompleted,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(2.dp, InkBlack),
                    ) {
                        val names = outcome.newlyCompletedSetIds.joinToString(", ") { CatCatalog.getSet(it).name }
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "SET COMPLETE: $names! +${outcome.bonusYarn}",
                                style = MaterialTheme.typography.labelLarge.copy(color = InkBlack, fontWeight = FontWeight.Bold),
                                textAlign = TextAlign.Center,
                            )
                            YarnIcon()
                        }
                    }
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("hatch_awesome_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MintRibbonInactive, contentColor = InkBlack),
                    border = BorderStroke(2.dp, InkBlack),
                ) {
                    Text("Welcome to the room!", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
