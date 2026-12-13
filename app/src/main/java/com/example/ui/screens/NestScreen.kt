package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.HatchOutcome
import com.example.game.CatCatalog
import com.example.game.CatEntity
import com.example.game.EggEntity
import com.example.game.PlayerProfile
import com.example.game.UiState
import com.example.ui.components.CatSprite
import com.example.ui.components.CurrencyPill
import com.example.ui.components.EggSprite
import com.example.ui.components.EqualizerBars
import com.example.ui.components.RoomBackdrop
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
import com.example.ui.theme.NestBackdropBottom
import com.example.ui.theme.NestBackdropTop
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.RarityCursed
import com.example.ui.theme.VoidMagenta
import com.example.ui.theme.VoidPurple
import com.example.viewmodel.GameViewModel

private const val EGG_SLOTS = 4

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
    var showRoomEditor by remember { mutableStateOf(false) }
    var showDailyDialog by remember { mutableStateOf(false) }
    var showStorage by remember { mutableStateOf(false) }
    var inspectedCat by remember { mutableStateOf<CatEntity?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NestBackdropTop, NestBackdropBottom)))
    ) {
        when (val pState = profileState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        CircularProgressIndicator(color = MintRibbonInactive)
                        Text(
                            text = "Warming up your cat nest...",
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
                            Text("Oops! Could not load your nest", style = MaterialTheme.typography.titleLarge)
                            Text(pState.message, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                        }
                    }
                }
            }

            is UiState.Success -> {
                val profile = pState.data
                val allCats = (catsState as? UiState.Success)?.data ?: emptyList()
                val cats = allCats.filterNot { it.inStorage }
                val storedCats = allCats.filter { it.inStorage }
                val eggs = (eggsState as? UiState.Success)?.data ?: emptyList()

                if (profile == null) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MintRibbonInactive)
                    }
                } else {
                    val dailyAvailable = viewModel.canClaimDaily(profile)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding(),
                    ) {
                        TopHudBar(
                            profile = profile,
                            catCount = cats.size,
                            musicEnabled = musicEnabled,
                            dailyAvailable = dailyAvailable,
                            onToggleMusic = { viewModel.audioEngine.setMusicEnabled(!musicEnabled) },
                            onOpenDaily = { showDailyDialog = true },
                        )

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
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 4.dp)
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

                        // The lobby room, with your own wallpaper, floor and furniture
                        RoomPlayfield(
                            profile = profile,
                            cats = cats,
                            soupSelectedIds = soupSelectedIds,
                            onCatTap = { cat ->
                                if (soupModeActive) {
                                    viewModel.toggleSoupCandidate(cat)
                                } else {
                                    viewModel.audioEngine.playMeowChirp()
                                    inspectedCat = cat
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        )

                        // Eggs are laid automatically but only open when you tap them
                        EggIncubatorBar(
                            eggs = eggs,
                            nowEpochMs = nowEpochMs,
                            nextLayAtMs = nextLayAtMs,
                            onEggTap = { viewModel.onEggTapped(it) },
                            onRushEgg = { viewModel.rushEgg(it) },
                            onLayEgg = { viewModel.layEggNow() },
                        )

                        BottomActionDock(
                            soupModeActive = soupModeActive,
                            onOpenGrimoire = { showGrimoire = true },
                            onOpenRoom = { showRoomEditor = true },
                            onToggleSoup = { viewModel.toggleSoupMode() },
                            onOpenStorage = { showStorage = true },
                            storedCount = storedCats.size,
                        )
                    }

                    inspectedCat?.let { cat ->
                        val liveCat = cats.firstOrNull { it.id == cat.id } ?: cat
                        CatInspectorDialog(
                            cat = liveCat,
                            onTogglePin = { viewModel.toggleCatPin(liveCat) },
                            onSacrifice = {
                                viewModel.sacrificeCatToVoid(liveCat)
                                inspectedCat = null
                            },
                            onStore = { viewModel.setCatStored(liveCat, true); inspectedCat = null },
                            onDismiss = { inspectedCat = null },
                        )
                    }

                    if (showStorage) {
                        CarryBoxDialog(
                            cats = storedCats,
                            onRelease = { viewModel.setCatStored(it, false) },
                            onDismiss = { showStorage = false },
                        )
                    }

                    if (showGrimoire) {
                        GrimoireModal(
                            profile = profile,
                            onDismiss = { showGrimoire = false },
                        )
                    }

                    if (showRoomEditor) {
                        RoomEditorSheet(
                            profile = profile,
                            onSelectItem = { viewModel.selectRoomItem(it) },
                            onClearSlot = { viewModel.clearDecorSlot(it) },
                            onDismiss = { showRoomEditor = false },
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

@Composable
private fun TopHudBar(
    profile: PlayerProfile,
    catCount: Int,
    musicEnabled: Boolean,
    dailyAvailable: Boolean,
    onToggleMusic: () -> Unit,
    onOpenDaily: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CurrencyPill(
                    valueText = "%,d".format(profile.whiskers),
                    iconContent = { WhiskerFeatherIcon() },
                )
                CurrencyPill(
                    valueText = "%,d".format(profile.yarn),
                    iconContent = { YarnIcon() },
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    onClick = onToggleMusic,
                    shape = CircleShape,
                    color = if (musicEnabled) MintRibbonInactive else ParchmentWarm,
                    border = BorderStroke(2.dp, InkBlack),
                    modifier = Modifier.size(42.dp).testTag("music_toggle_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        EqualizerBars(active = musicEnabled)
                    }
                }

                Box {
                    Surface(
                        onClick = onOpenDaily,
                        shape = CircleShape,
                        color = if (dailyAvailable) GoldCompleted else ParchmentWarm,
                        border = BorderStroke(2.dp, InkBlack),
                        modifier = Modifier.size(42.dp).testTag("daily_rewards_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.CardGiftcard, contentDescription = "Daily Treats", tint = InkBlack)
                        }
                    }
                    if (dailyAvailable) {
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
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                color = HudPillDark.copy(alpha = 0.8f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.5.dp, InkBlack),
            ) {
                Text(
                    text = "Cats: $catCount/${profile.nestCapacity} • Found: ${profile.discoveredCatIds.size}/${CatCatalog.cats.size}",
                    style = MaterialTheme.typography.labelSmall.copy(color = ParchmentCream),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
            Surface(
                color = HudPillDark.copy(alpha = 0.8f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.5.dp, InkBlack),
            ) {
                Text(
                    text = stringResource(R.string.saved_badge),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MintProgressFill,
                    ),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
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

/**
 * The lobby: a cozy room (wallpaper, floor, window, furniture all chosen in the Room editor)
 * with the player's cats wandering on the floor. Cats lower on the floor are drawn bigger and in
 * front, which gives the little room some depth.
 */
@Composable
private fun RoomPlayfield(
    profile: PlayerProfile,
    cats: List<CatEntity>,
    soupSelectedIds: List<String>,
    onCatTap: (CatEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .border(3.5.dp, InkBlack, shape),
    ) {
        RoomBackdrop(
            wallId = profile.wallId,
            floorId = profile.floorId,
            decorIds = profile.decorIds,
            modifier = Modifier.fillMaxSize(),
        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val fieldW = maxWidth
            val fieldH = maxHeight
            val floorTop = fieldH * 0.40f

            if (cats.isEmpty()) {
                Column(
                    modifier = Modifier.align(Alignment.Center).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Surface(
                        color = ParchmentCream.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(2.dp, InkBlack),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "Your room is quiet...",
                                style = MaterialTheme.typography.titleLarge.copy(color = InkBlack),
                            )
                            Text(
                                text = "Open an egg below to meet your first cat!",
                                style = MaterialTheme.typography.bodyMedium.copy(color = InkCharcoal),
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            } else {
                val drawOrder = cats.sortedBy { it.posY }
                drawOrder.forEachIndexed { index, cat ->
                    key(cat.id) {
                        val species = CatCatalog.getCat(cat.speciesId)
                        val selectedForSoup = cat.id in soupSelectedIds
                        val normX = cat.posX.toFloat().coerceIn(0.03f, 0.97f)
                        val normY = cat.posY.toFloat().coerceIn(0f, 1f)
                        val wanderTransition = rememberInfiniteTransition(label = "cat_wander_${cat.id}")
                        val wander by wanderTransition.animateFloat(
                            initialValue = 0f,
                            targetValue = 1f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(durationMillis = 5200 + (index % 5) * 630, easing = androidx.compose.animation.core.LinearEasing),
                                repeatMode = RepeatMode.Reverse,
                            ),
                            label = "wander_${cat.id}",
                        )
                        val phase = wander * (2f * PI.toFloat()) + index * 1.7f
                        val sleeping = wander < 0.16f
                        val inCradle = normX in 0.30f..0.70f && normY in 0.40f..0.72f
                        val playingInCradle = inCradle && wander in 0.34f..0.78f
                        val roamX = if (sleeping) 0f else sin(phase) * 0.035f
                        val roamY = if (sleeping) 0f else cos(phase * 0.8f) * 0.022f
                        val sprite = 68.dp + 28.dp * normY
                        val minTop = floorTop - sprite * 0.55f
                        val maxTop = fieldH - sprite - 22.dp
                        val xDp = (fieldW - sprite) * (normX + roamX).coerceIn(0.02f, 0.96f)
                        val yDp = minTop + (maxTop - minTop) * (normY + roamY).coerceIn(0.02f, 0.98f)

                        Column(
                            modifier = Modifier
                                .offset(x = xDp, y = yDp)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(16.dp))
                                .then(
                                    if (selectedForSoup) {
                                        Modifier
                                            .background(VoidMagenta.copy(alpha = 0.35f))
                                            .border(2.5.dp, GoldCompleted, RoundedCornerShape(16.dp))
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable { onCatTap(cat) }
                                .padding(2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box {
                                CatSprite(
                                    speciesId = cat.speciesId,
                                    modifier = Modifier.graphicsLayer(rotationZ = if (playingInCradle) sin(phase) * 4.5f else 0f),
                                    size = sprite,
                                    phaseOffsetMs = index * 317,
                                )
                                if (sleeping) {
                                    Text("zZ", modifier = Modifier.align(Alignment.TopEnd).padding(end = 7.dp), color = ParchmentCream, fontWeight = FontWeight.ExtraBold)
                                } else if (playingInCradle) {
                                    Text("♥", modifier = Modifier.align(Alignment.TopEnd).padding(end = 7.dp), color = GoldCompleted, fontWeight = FontWeight.ExtraBold)
                                } else if (wander in 0.58f..0.78f) {
                                    Text("✦", modifier = Modifier.align(Alignment.TopEnd).padding(end = 7.dp), color = GoldCompleted, fontWeight = FontWeight.ExtraBold)
                                }
                                if (cat.pinned) {
                                    Icon(
                                        imageVector = Icons.Default.Favorite,
                                        contentDescription = "Favorited",
                                        tint = RarityCursed,
                                        modifier = Modifier
                                            .size(18.dp)
                                            .align(Alignment.TopEnd)
                                            .background(ParchmentCream, CircleShape)
                                            .padding(2.dp),
                                    )
                                }
                            }
                            Surface(
                                color = HudPillDark.copy(alpha = 0.78f),
                                shape = RoundedCornerShape(50),
                            ) {
                                Text(
                                    text = species.name,
                                    style = MaterialTheme.typography.labelSmall.copy(color = ParchmentCream, fontSize = 10.sp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EggIncubatorBar(
    eggs: List<EggEntity>,
    nowEpochMs: Long,
    nextLayAtMs: Long,
    onEggTap: (EggEntity) -> Unit,
    onRushEgg: (EggEntity) -> Unit,
    onLayEgg: () -> Unit,
) {
    val firstFreeSlot = (0 until EGG_SLOTS).firstOrNull { slot -> eggs.none { it.slotIndex == slot } }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        for (slot in 0 until EGG_SLOTS) {
            val egg = eggs.firstOrNull { it.slotIndex == slot }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(94.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(ParchmentWarm.copy(alpha = if (egg != null) 0.95f else 0.35f))
                    .border(2.2.dp, InkBlack, RoundedCornerShape(16.dp))
                    .clickable {
                        if (egg != null) onEggTap(egg) else onLayEgg()
                    }
                    .padding(4.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (egg == null) {
                    val waitSeconds = ((nextLayAtMs - nowEpochMs).coerceAtLeast(0L) / 1000L) + 1L
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Add, contentDescription = "Lay egg now", tint = ParchmentCream)
                        Text(
                            text = if (slot == firstFreeSlot) "Egg in ${waitSeconds}s" else "Empty",
                            style = MaterialTheme.typography.labelSmall.copy(color = ParchmentCream),
                            maxLines = 1,
                        )
                    }
                } else {
                    val remainingMs = (egg.readyAtEpochMs - nowEpochMs).coerceAtLeast(0L)
                    val totalMs = (egg.durationSeconds * 1000L).coerceAtLeast(1000L)
                    val progress = (1f - (remainingMs.toFloat() / totalMs.toFloat())).coerceIn(0f, 1f)
                    val ready = remainingMs == 0L
                    val rarity = CatCatalog.getCat(egg.speciesId).rarity

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        EggSprite(
                            rarity = rarity,
                            progress = progress,
                            ready = ready,
                            soupBoosted = egg.soupBoosted,
                            size = 52.dp,
                        )
                        if (ready) {
                            Surface(
                                color = GoldCompleted,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.5.dp, InkBlack),
                            ) {
                                Text(
                                    text = stringResource(R.string.hatch_ready),
                                    style = MaterialTheme.typography.labelSmall.copy(color = InkBlack, fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 1.dp),
                                    maxLines = 1,
                                )
                            }
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "${(remainingMs / 1000L) + 1}s",
                                    style = MaterialTheme.typography.labelSmall.copy(color = InkBlack, fontWeight = FontWeight.Bold),
                                )
                                Surface(
                                    onClick = { onRushEgg(egg) },
                                    color = MintRibbonInactive,
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(1.2.dp, InkBlack),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(1.dp),
                                    ) {
                                        YarnIcon(iconSize = 12.dp)
                                        Text(
                                            text = "1",
                                            style = MaterialTheme.typography.labelSmall.copy(color = InkBlack, fontSize = 10.sp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomActionDock(
    soupModeActive: Boolean,
    onOpenGrimoire: () -> Unit,
    onOpenRoom: () -> Unit,
    onToggleSoup: () -> Unit,
    onOpenStorage: () -> Unit,
    storedCount: Int,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        DockButton(
            label = "Grimoire",
            icon = Icons.Default.Book,
            containerColor = MintRibbonInactive,
            onClick = onOpenGrimoire,
            modifier = Modifier.weight(1f).testTag("open_grimoire_button"),
        )
        DockButton(
            label = "Room",
            icon = Icons.Default.Palette,
            containerColor = GoldCompleted,
            onClick = onOpenRoom,
            modifier = Modifier.weight(1f).testTag("open_room_button"),
        )
        DockButton(
            label = "Box $storedCount",
            icon = Icons.Default.Inventory2,
            containerColor = ParchmentCream,
            onClick = onOpenStorage,
            modifier = Modifier.weight(1f).testTag("open_storage_button"),
        )
        DockButton(
            label = "Soup",
            icon = Icons.Default.LocalFireDepartment,
            containerColor = if (soupModeActive) VoidPurple else ParchmentCream,
            contentColor = if (soupModeActive) ParchmentCream else InkBlack,
            onClick = onToggleSoup,
            modifier = Modifier.weight(1f).testTag("soup_mode_button"),
        )
    }
}

@Composable
private fun DockButton(
    label: String,
    icon: ImageVector,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentColor: Color = InkBlack,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(54.dp),
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(2.5.dp, InkBlack),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(icon, contentDescription = label, tint = contentColor, modifier = Modifier.size(20.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(color = contentColor, fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CarryBoxDialog(
    cats: List<CatEntity>,
    onRelease: (CatEntity) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ParchmentCream,
            border = BorderStroke(3.dp, InkBlack),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("CARRY BOX", style = MaterialTheme.typography.titleLarge.copy(color = InkBlack, fontWeight = FontWeight.Bold))
                        Text("Stored cats rest here until you bring them back.", style = MaterialTheme.typography.labelSmall.copy(color = InkCharcoal))
                    }
                    SketchyCloseButton(onClick = onDismiss)
                }
                if (cats.isEmpty()) {
                    Text("Your box is empty. Tap a cat in the room and choose ‘Put in Carry Box’.", color = InkCharcoal, textAlign = TextAlign.Center, modifier = Modifier.padding(18.dp))
                } else {
                    androidx.compose.foundation.lazy.LazyColumn(modifier = Modifier.heightIn(max = 380.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(cats, key = { it.id }) { cat ->
                            val species = CatCatalog.getCat(cat.speciesId)
                            Surface(color = ParchmentWarm, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.5.dp, InkBlack), onClick = { onRelease(cat) }) {
                                Row(modifier = Modifier.fillMaxWidth().padding(6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    CatSprite(speciesId = cat.speciesId, size = 54.dp, animate = false)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(species.name, color = InkBlack, fontWeight = FontWeight.Bold)
                                        Text("${CatCatalog.getSet(species.setId).name} • Gen ${cat.generation}", color = InkCharcoal, style = MaterialTheme.typography.labelSmall)
                                    }
                                    Text("RETURN", color = InkBlack, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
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
            .padding(20.dp),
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
                modifier = Modifier.padding(18.dp),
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
                    size = 150.dp,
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
                    enabled = !cat.pinned,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MintRibbonInactive, contentColor = InkBlack),
                    border = BorderStroke(2.dp, InkBlack),
                ) { Text("Put in Carry Box", fontWeight = FontWeight.Bold) }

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
                            text = if (cat.pinned) "Favorited (Protected)" else "Yeet into The Void (+$earnedWhiskers W)",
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
            .padding(20.dp),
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
                modifier = Modifier.padding(22.dp),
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

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                    outcome.spawnedCats.forEachIndexed { i, hatchCat ->
                        CatSprite(
                            speciesId = hatchCat.speciesId,
                            size = if (outcome.spawnedCats.size > 1) 92.dp else 150.dp,
                            phaseOffsetMs = i * 420,
                        )
                    }
                }
                Text("A whole set joined your room!", style = MaterialTheme.typography.labelLarge.copy(color = InkCharcoal, fontWeight = FontWeight.Bold))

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
