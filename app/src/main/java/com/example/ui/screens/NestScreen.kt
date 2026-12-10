package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.HatchOutcome
import com.example.game.CatCatalog
import com.example.game.CatEntity
import com.example.game.EggEntity
import com.example.game.MutationRarity
import com.example.game.PlayerProfile
import com.example.game.UiState
import com.example.ui.components.CatSprite
import com.example.ui.components.CatnipBillIcon
import com.example.ui.components.CurrencyPill
import com.example.ui.components.EggSprite
import com.example.ui.components.EqualizerBars
import com.example.ui.components.SketchyCard
import com.example.ui.components.SketchyCloseButton
import com.example.ui.components.VoidHoleSprite
import com.example.ui.components.WhiskerFeatherIcon
import com.example.ui.theme.GoldCompleted
import com.example.ui.theme.HudPillDark
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.MintProgressFill
import com.example.ui.theme.MintRibbonActive
import com.example.ui.theme.MintRibbonInactive
import com.example.ui.theme.NestBackdropBottom
import com.example.ui.theme.NestBackdropTop
import com.example.ui.theme.NestMoss
import com.example.ui.theme.NestStraw
import com.example.ui.theme.NestStrawDark
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.RarityCursed
import com.example.ui.theme.VoidMagenta
import com.example.ui.theme.VoidPurple
import com.example.viewmodel.GameViewModel

@Composable
fun NestScreen(
    viewModel: GameViewModel,
) {
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val catsState by viewModel.catsState.collectAsStateWithLifecycle()
    val eggsState by viewModel.eggsState.collectAsStateWithLifecycle()
    val nowEpochMs by viewModel.nowEpochMs.collectAsStateWithLifecycle()
    val hatchCelebration by viewModel.hatchCelebration.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val soupModeActive by viewModel.soupModeActive.collectAsStateWithLifecycle()
    val soupSelectedIds by viewModel.soupSelectedIds.collectAsStateWithLifecycle()
    val musicEnabled by viewModel.audioEngine.musicEnabled.collectAsStateWithLifecycle()
    val trackName by viewModel.audioEngine.currentTrackName.collectAsStateWithLifecycle()

    var showGrimoire by remember { mutableStateOf<GrimoireTab?>(null) }
    var showDailyDialog by remember { mutableStateOf(false) }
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
                val cats = (catsState as? UiState.Success)?.data ?: emptyList()
                val eggs = (eggsState as? UiState.Success)?.data ?: emptyList()

                if (profile == null) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MintRibbonInactive)
                    }
                } else {
                    val dailyAvailable = viewModel.canClaimDaily(profile)
                    val claimableCheevoCount = CatCatalog.cheevos.count { cheevo ->
                        cheevo.id !in profile.claimedCheevoIds &&
                            viewModel.computeCheevoProgress(cheevo.id, profile, cats) >= cheevo.target
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding(),
                    ) {
                        // Top HUD Bar
                        TopHudBar(
                            profile = profile,
                            catCount = cats.size,
                            musicEnabled = musicEnabled,
                            trackName = trackName,
                            dailyAvailable = dailyAvailable,
                            onToggleMusic = { viewModel.audioEngine.setMusicEnabled(!musicEnabled) },
                            onNextTrack = { viewModel.audioEngine.nextTrack() },
                            onOpenDaily = { showDailyDialog = true },
                        )

                        // Optional Soup Mode or Feedback Banner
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

                        // Center Hand-Drawn Nest Playfield
                        NestPlayfield(
                            cats = cats,
                            soupModeActive = soupModeActive,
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
                                .padding(horizontal = 10.dp),
                        )

                        // Egg Incubator Tray (up to 4 slots)
                        EggIncubatorBar(
                            eggs = eggs,
                            nowEpochMs = nowEpochMs,
                            nestFull = cats.size >= profile.nestCapacity,
                            onEggTap = { viewModel.onEggTapped(it) },
                            onRushEgg = { viewModel.rushEgg(it) },
                            onLayEgg = { viewModel.layEggNow() },
                        )

                        // Bottom Action Dock
                        BottomActionDock(
                            claimableCheevos = claimableCheevoCount,
                            soupModeActive = soupModeActive,
                            onOpenGrimoire = { showGrimoire = GrimoireTab.SETS },
                            onOpenCheevos = { showGrimoire = GrimoireTab.CHEEVOS },
                            onLayEgg = { viewModel.layEggNow() },
                            onToggleSoup = { viewModel.toggleSoupMode() },
                        )
                    }

                    // Cat Inspector Sheet
                    inspectedCat?.let { cat ->
                        val liveCat = cats.firstOrNull { it.id == cat.id } ?: cat
                        CatInspectorDialog(
                            cat = liveCat,
                            profile = profile,
                            onTogglePin = { viewModel.toggleCatPin(liveCat) },
                            onSacrifice = {
                                viewModel.sacrificeCatToVoid(liveCat)
                                inspectedCat = null
                            },
                            onDismiss = { inspectedCat = null },
                        )
                    }

                    // Grimoire Modal (Sets, Parts, Cheevos, Charms)
                    showGrimoire?.let { tab ->
                        GrimoireModal(
                            profile = profile,
                            cats = cats,
                            viewModel = viewModel,
                            initialTab = tab,
                            onDismiss = { showGrimoire = null },
                        )
                    }

                    // Daily Rewards Modal
                    if (showDailyDialog) {
                        DailyRewardsDialog(
                            profile = profile,
                            canClaim = dailyAvailable,
                            onClaim = { viewModel.claimDailyReward() },
                            onDismiss = { showDailyDialog = false },
                        )
                    }

                    // Hatch Celebration Overlay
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
    trackName: String,
    dailyAvailable: Boolean,
    onToggleMusic: () -> Unit,
    onNextTrack: () -> Unit,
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
            // Left: Currencies (matching Clusterduck screenshot)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CurrencyPill(
                    valueText = "%,d".format(profile.whiskers),
                    iconContent = { WhiskerFeatherIcon() },
                )
                CurrencyPill(
                    valueText = "%,d".format(profile.catnipBills),
                    iconContent = { CatnipBillIcon() },
                )
            }

            // Right: Music Eq, Daily Rewards, Cloud Account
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

                Surface(
                    onClick = onNextTrack,
                    shape = CircleShape,
                    color = ParchmentWarm,
                    border = BorderStroke(2.dp, InkBlack),
                    modifier = Modifier.size(42.dp).testTag("next_track_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.SkipNext, contentDescription = "Next song", tint = InkBlack)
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

        // Second subtle status strip: Nest Capacity + Sync Status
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
                    text = "Nest: $catCount/${profile.nestCapacity} Cats • Hatched: ${profile.totalHatched}",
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
                    text = if (musicEnabled) "\u266A $trackName" else stringResource(R.string.saved_badge),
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

@Composable
private fun NestPlayfield(
    cats: List<CatEntity>,
    soupModeActive: Boolean,
    soupSelectedIds: List<String>,
    onCatTap: (CatEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier) {
        val fieldW = maxWidth
        val fieldH = maxHeight

        // Hand-drawn Cozy Moss & Straw Nest Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.54f
            val rx = size.width * 0.45f
            val ry = size.height * 0.40f

            // Outer moss rim
            drawOval(
                color = NestMoss,
                topLeft = Offset(cx - rx * 1.06f, cy - ry * 1.06f),
                size = Size(rx * 2.12f, ry * 2.12f),
            )
            drawOval(
                color = InkBlack,
                topLeft = Offset(cx - rx * 1.06f, cy - ry * 1.06f),
                size = Size(rx * 2.12f, ry * 2.12f),
                style = Stroke(width = 6f),
            )
            // Warm straw bedding
            drawOval(
                color = NestStrawDark,
                topLeft = Offset(cx - rx * 0.94f, cy - ry * 0.92f),
                size = Size(rx * 1.88f, ry * 1.84f),
            )
            drawOval(
                color = NestStraw,
                topLeft = Offset(cx - rx * 0.84f, cy - ry * 0.80f),
                size = Size(rx * 1.68f, ry * 1.60f),
            )
            drawOval(
                color = InkBlack.copy(alpha = 0.35f),
                topLeft = Offset(cx - rx * 0.84f, cy - ry * 0.80f),
                size = Size(rx * 1.68f, ry * 1.60f),
                style = Stroke(width = 3.5f),
            )
        }

        if (cats.isEmpty()) {
            Column(
                modifier = Modifier.align(Alignment.Center).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Your nest is quiet...",
                    style = MaterialTheme.typography.titleLarge.copy(color = InkBlack),
                )
                Text(
                    text = "Tap Lay Egg below to hatch your first mutated kitty!",
                    style = MaterialTheme.typography.bodyMedium.copy(color = InkCharcoal),
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            val spriteSize = 86.dp
            val density = LocalDensity.current
            val fieldWpx = with(density) { fieldW.toPx() }
            val fieldHpx = with(density) { fieldH.toPx() }
            val spritePx = with(density) { spriteSize.toPx() }
            cats.forEachIndexed { index, cat ->
                WanderingCat(
                    cat = cat,
                    index = index,
                    fieldWpx = fieldWpx,
                    fieldHpx = fieldHpx,
                    spriteSize = spriteSize,
                    spritePx = spritePx,
                    paused = soupModeActive,
                    selectedForSoup = cat.id in soupSelectedIds,
                    onTap = { onCatTap(cat) },
                )
            }
        }
    }
}

/**
 * A cat that strolls around the nest on its own: it picks a spot, walks there with a little hop,
 * faces the direction it is heading, then rests for a moment before wandering again.
 */
@Composable
private fun WanderingCat(
    cat: CatEntity,
    index: Int,
    fieldWpx: Float,
    fieldHpx: Float,
    spriteSize: androidx.compose.ui.unit.Dp,
    spritePx: Float,
    paused: Boolean,
    selectedForSoup: Boolean,
    onTap: () -> Unit,
) {
    val density = LocalDensity.current
    val rarity = MutationRarity.fromRaw(cat.rarity)
    val labelPx = with(density) { 18.dp.toPx() }

    // Nest oval (same proportions as the nest that is drawn behind the cats)
    val nestCx = fieldWpx * 0.5f
    val nestCy = fieldHpx * 0.54f
    val rangeX = fieldWpx * 0.45f * 0.78f
    val rangeY = fieldHpx * 0.40f * 0.70f

    val startX = (fieldWpx - spritePx) * cat.posX.toFloat().coerceIn(0.16f, 0.84f)
    val startY = (fieldHpx - spritePx - labelPx) * cat.posY.toFloat().coerceIn(0.18f, 0.80f)
    val posX = remember(cat.id, fieldWpx.toInt()) { Animatable(startX) }
    val posY = remember(cat.id, fieldHpx.toInt()) { Animatable(startY) }
    var facingLeft by remember(cat.id) { mutableStateOf(index % 2 == 0) }
    var walking by remember(cat.id) { mutableStateOf(false) }

    // Newly hatched cats pop into the nest
    val pop = remember(cat.id) { Animatable(0.2f) }
    LaunchedEffect(cat.id) {
        pop.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMediumLow))
    }

    // Little hop while walking
    val hopTransition = rememberInfiniteTransition(label = "cat_hop_${cat.id}")
    val hop by hopTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(300 + (index % 5) * 25, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "hop",
    )
    val hopDp = with(density) { 7.dp.toPx() }

    LaunchedEffect(cat.id, paused, fieldWpx.toInt(), fieldHpx.toInt()) {
        if (paused || fieldWpx <= 0f || fieldHpx <= 0f) {
            walking = false
            return@LaunchedEffect
        }
        delay(Random.nextLong(200L, 2200L))
        while (true) {
            val angle = Random.nextDouble() * 2.0 * PI
            val radius = kotlin.math.sqrt(Random.nextDouble()).toFloat()
            val targetX = (nestCx + cos(angle).toFloat() * rangeX * radius - spritePx / 2f)
                .coerceIn(0f, (fieldWpx - spritePx).coerceAtLeast(0f))
            val targetY = (nestCy + sin(angle).toFloat() * rangeY * radius - spritePx * 0.6f)
                .coerceIn(0f, (fieldHpx - spritePx - labelPx).coerceAtLeast(0f))
            val dx = targetX - posX.value
            val dy = targetY - posY.value
            if (abs(dx) > 4f) facingLeft = dx < 0f
            val distanceDp = hypot(dx, dy) / density.density
            val durationMs = (distanceDp / 38f * 1000f).toInt().coerceIn(900, 7000)
            walking = true
            val xJob = launch { posX.animateTo(targetX, tween(durationMs, easing = LinearEasing)) }
            val yJob = launch { posY.animateTo(targetY, tween(durationMs, easing = LinearEasing)) }
            xJob.join()
            yJob.join()
            walking = false
            delay(Random.nextLong(1200L, 5200L))
        }
    }

    Column(
        modifier = Modifier
            .offset { IntOffset(posX.value.toInt(), posY.value.toInt()) }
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
            .clickable(onClick = onTap)
            .padding(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.graphicsLayer {
                val p = pop.value
                scaleX = (if (facingLeft) -1f else 1f) * p
                scaleY = p
                translationY = if (walking) -abs(kotlin.math.sin(hop * PI.toFloat())) * hopDp else 0f
            },
        ) {
            CatSprite(
                headId = cat.headId,
                bodyId = cat.bodyId,
                wingId = cat.wingId,
                rarity = rarity,
                size = spriteSize,
                phaseOffsetMs = index * 317,
            )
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
                text = cat.name,
                style = MaterialTheme.typography.labelSmall.copy(color = ParchmentCream, fontSize = 10.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
            )
        }
    }
}

@Composable
private fun EggIncubatorBar(
    eggs: List<EggEntity>,
    nowEpochMs: Long,
    nestFull: Boolean,
    onEggTap: (EggEntity) -> Unit,
    onRushEgg: (EggEntity) -> Unit,
    onLayEgg: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        for (slot in 0 until 4) {
            val egg = eggs.firstOrNull { it.slotIndex == slot }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(94.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(ParchmentWarm.copy(alpha = if (egg != null) 0.94f else 0.35f))
                    .border(2.2.dp, InkBlack, RoundedCornerShape(16.dp))
                    .clickable {
                        if (egg != null) onEggTap(egg) else onLayEgg()
                    }
                    .padding(4.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (egg == null) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Add, contentDescription = "Lay Egg", tint = ParchmentCream)
                        Text(
                            text = "Lay Egg",
                            style = MaterialTheme.typography.labelSmall.copy(color = ParchmentCream),
                        )
                    }
                } else {
                    val remainingMs = (egg.readyAtEpochMs - nowEpochMs).coerceAtLeast(0L)
                    val totalMs = (egg.durationSeconds * 1000L).coerceAtLeast(1000L)
                    val progress = (1f - (remainingMs.toFloat() / totalMs.toFloat())).coerceIn(0f, 1f)
                    val ready = remainingMs == 0L
                    val rarity = MutationRarity.fromRaw(egg.rarity)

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
                                    text = if (nestFull) "Nest full" else stringResource(R.string.hatch_ready),
                                    style = MaterialTheme.typography.labelSmall.copy(color = InkBlack, fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 1.dp),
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
                                    Text(
                                        text = "1B",
                                        style = MaterialTheme.typography.labelSmall.copy(color = InkBlack, fontSize = 10.sp),
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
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

@Composable
private fun BottomActionDock(
    claimableCheevos: Int,
    soupModeActive: Boolean,
    onOpenGrimoire: () -> Unit,
    onOpenCheevos: () -> Unit,
    onLayEgg: () -> Unit,
    onToggleSoup: () -> Unit,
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
            modifier = Modifier.weight(1.1f).testTag("open_grimoire_button"),
        )
        DockButton(
            label = "Lay Egg",
            icon = Icons.Default.AutoAwesome,
            containerColor = GoldCompleted,
            onClick = onLayEgg,
            modifier = Modifier.weight(1f).testTag("lay_egg_button"),
        )
        DockButton(
            label = "Soup",
            icon = Icons.Default.LocalFireDepartment,
            containerColor = if (soupModeActive) VoidPurple else ParchmentCream,
            contentColor = if (soupModeActive) ParchmentCream else InkBlack,
            onClick = onToggleSoup,
            modifier = Modifier.weight(0.95f).testTag("soup_mode_button"),
        )
        Box(modifier = Modifier.weight(0.95f)) {
            DockButton(
                label = "Badges",
                icon = Icons.Default.EmojiEvents,
                containerColor = ParchmentCream,
                onClick = onOpenCheevos,
                modifier = Modifier.fillMaxWidth().testTag("open_cheevos_button"),
            )
            if (claimableCheevos > 0) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = (-2).dp, y = (-4).dp)
                        .clip(CircleShape)
                        .background(RarityCursed)
                        .border(1.5.dp, InkBlack, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "$claimableCheevos",
                        style = MaterialTheme.typography.labelSmall.copy(color = ParchmentCream, fontSize = 10.sp),
                    )
                }
            }
        }
    }
}

@Composable
private fun DockButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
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
private fun CatInspectorDialog(
    cat: CatEntity,
    profile: PlayerProfile,
    onTogglePin: () -> Unit,
    onSacrifice: () -> Unit,
    onDismiss: () -> Unit,
) {
    BackHandler { onDismiss() }
    val rarity = MutationRarity.fromRaw(cat.rarity)
    val head = CatCatalog.getPart(cat.headId)
    val body = CatCatalog.getPart(cat.bodyId)
    val wing = CatCatalog.getPart(cat.wingId)
    val earnedWhiskers = (rarity.whiskerReward * (1.0 + profile.charmWhiskersLevel * 0.15)).toLong()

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
                    Column {
                        Text(cat.name, style = MaterialTheme.typography.titleLarge.copy(color = InkBlack, fontWeight = FontWeight.Bold))
                        Text("Gen #${cat.generation} • ${rarity.label}", style = MaterialTheme.typography.labelLarge.copy(color = rarity.color))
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
                    headId = cat.headId,
                    bodyId = cat.bodyId,
                    wingId = cat.wingId,
                    rarity = rarity,
                    size = 120.dp,
                )

                listOf(head, body, wing).forEach { part ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(ParchmentWarm)
                            .border(1.8.dp, InkBlack, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("${part.slot.label}: ${part.name}", style = MaterialTheme.typography.bodyMedium.copy(color = InkBlack, fontWeight = FontWeight.Bold))
                        Text(part.rarity.label, style = MaterialTheme.typography.labelSmall.copy(color = part.rarity.color, fontWeight = FontWeight.Bold))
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
    val rarity = MutationRarity.fromRaw(cat.rarity)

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
                    text = "IT HATCHED!",
                    style = MaterialTheme.typography.headlineMedium.copy(color = InkBlack, fontWeight = FontWeight.Bold),
                )
                Text(
                    text = "${cat.name} (${rarity.label})",
                    style = MaterialTheme.typography.titleMedium.copy(color = InkCharcoal),
                )

                CatSprite(
                    headId = cat.headId,
                    bodyId = cat.bodyId,
                    wingId = cat.wingId,
                    rarity = rarity,
                    size = 132.dp,
                )

                if (outcome.newlyDiscoveredParts.isNotEmpty()) {
                    Surface(
                        color = MintRibbonActive,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(2.dp, InkBlack),
                    ) {
                        val names = outcome.newlyDiscoveredParts.joinToString(", ") { CatCatalog.getPart(it).name }
                        Text(
                            text = "NEW GRIMOIRE PARTS: $names",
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
                        Text(
                            text = "PROPHECY SET COMPLETE! +${outcome.bonusCatnipBills} Catnip Bills!",
                            style = MaterialTheme.typography.labelLarge.copy(color = InkBlack, fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("hatch_awesome_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MintRibbonInactive, contentColor = InkBlack),
                    border = BorderStroke(2.dp, InkBlack),
                ) {
                    Text("Welcome to the Nest!", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
