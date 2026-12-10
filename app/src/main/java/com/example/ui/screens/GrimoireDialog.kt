package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.game.CatCatalog
import com.example.game.CatEntity
import com.example.game.CatPart
import com.example.game.PartSlot
import com.example.game.PlayerProfile
import com.example.game.ProphecySet
import com.example.ui.components.CatHeadPortrait
import com.example.ui.components.CatSprite
import com.example.ui.components.CatnipBillIcon
import com.example.ui.components.CurrencyPill
import com.example.ui.components.GrimoireBookmarkTab
import com.example.ui.components.SetStatusPill
import com.example.ui.components.SketchyCard
import com.example.ui.components.SketchyCloseButton
import com.example.ui.components.WhiskerFeatherIcon
import com.example.ui.theme.GoldCompleted
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.MintProgressFill
import com.example.ui.theme.MintRibbonActive
import com.example.ui.theme.MintRibbonInactive
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.ParchmentWarm
import com.example.viewmodel.GameViewModel

enum class GrimoireTab(val index: Int) {
    SETS(0),
    PARTS(1),
    CHEEVOS(2),
    CHARMS(3),
}

@Composable
fun GrimoireModal(
    profile: PlayerProfile,
    cats: List<CatEntity>,
    viewModel: GameViewModel,
    initialTab: GrimoireTab = GrimoireTab.SETS,
    onDismiss: () -> Unit,
) {
    BackHandler { onDismiss() }

    var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }
    var inspectedSet by remember { mutableStateOf<ProphecySet?>(null) }
    var showInfoTip by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f))
            .safeDrawingPadding()
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 580.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top Currency Bar matching screenshot
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CurrencyPill(
                    valueText = "%,d".format(profile.whiskers),
                    iconContent = { WhiskerFeatherIcon() },
                )
                Spacer(modifier = Modifier.width(10.dp))
                CurrencyPill(
                    valueText = "%,d".format(profile.catnipBills),
                    iconContent = { CatnipBillIcon() },
                    showPlus = false,
                )
            }

            // Bookmark Ribbon Tabs + Close Button Row overlapping top of Torn Paper Sheet
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                // Mint Bookmark Tabs sticking out the top
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 10.dp, end = 58.dp)
                        .zIndex(4f),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    GrimoireBookmarkTab(
                        label = stringResource(R.string.tab_sets),
                        selected = selectedTab == GrimoireTab.SETS,
                        onClick = { selectedTab = GrimoireTab.SETS },
                        modifier = Modifier.weight(1f).testTag("grimoire_tab_sets"),
                    )
                    GrimoireBookmarkTab(
                        label = stringResource(R.string.tab_parts),
                        selected = selectedTab == GrimoireTab.PARTS,
                        onClick = { selectedTab = GrimoireTab.PARTS },
                        modifier = Modifier.weight(1f).testTag("grimoire_tab_parts"),
                    )
                    GrimoireBookmarkTab(
                        label = stringResource(R.string.tab_cheevos),
                        selected = selectedTab == GrimoireTab.CHEEVOS,
                        onClick = { selectedTab = GrimoireTab.CHEEVOS },
                        modifier = Modifier.weight(1f).testTag("grimoire_tab_cheevos"),
                    )
                    GrimoireBookmarkTab(
                        label = stringResource(R.string.tab_charms),
                        selected = selectedTab == GrimoireTab.CHARMS,
                        onClick = { selectedTab = GrimoireTab.CHARMS },
                        modifier = Modifier.weight(1f).testTag("grimoire_tab_charms"),
                    )
                }

                // Top-Right Hand-Drawn Close Button ("X")
                SketchyCloseButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 6.dp, end = 4.dp)
                        .zIndex(3f)
                        .testTag("grimoire_close_button"),
                )

                // Torn-Paper Grimoire Page Container
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 46.dp)
                        .zIndex(2f)
                        .drawBehind {
                            val w = size.width
                            val h = size.height
                            val deckle = Path().apply {
                                moveTo(12f, 0f)
                                lineTo(w * 0.18f, 3f)
                                lineTo(w * 0.35f, -2f)
                                lineTo(w * 0.54f, 4f)
                                lineTo(w * 0.72f, -1f)
                                lineTo(w - 14f, 2f)
                                lineTo(w, 16f)
                                lineTo(w - 3f, h * 0.4f)
                                lineTo(w + 2f, h * 0.7f)
                                lineTo(w - 4f, h - 14f)
                                lineTo(w - 18f, h)
                                lineTo(w * 0.65f, h - 4f)
                                lineTo(w * 0.35f, h + 3f)
                                lineTo(14f, h - 2f)
                                lineTo(2f, h - 16f)
                                lineTo(-2f, h * 0.55f)
                                lineTo(4f, h * 0.25f)
                                close()
                            }
                            drawPath(deckle, ParchmentCream)
                            drawPath(
                                deckle,
                                InkBlack,
                                style = Stroke(width = 7f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                            )
                        }
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                ) {
                    when (selectedTab) {
                        GrimoireTab.SETS -> SetsTabContent(
                            profile = profile,
                            showInfoTip = showInfoTip,
                            onToggleInfo = { showInfoTip = !showInfoTip },
                            onSelectSet = { inspectedSet = it },
                        )

                        GrimoireTab.PARTS -> PartsTabContent(profile = profile)

                        GrimoireTab.CHEEVOS -> CheevosTabContent(
                            profile = profile,
                            cats = cats,
                            viewModel = viewModel,
                        )

                        GrimoireTab.CHARMS -> CharmsTabContent(
                            profile = profile,
                            viewModel = viewModel,
                        )
                    }
                }
            }
        }

        // Set Detail Inspection Overlay
        inspectedSet?.let { set ->
            SetDetailDialog(
                set = set,
                discoveredPartIds = profile.discoveredPartIds.toSet(),
                onDismiss = { inspectedSet = null },
            )
        }
    }
}

@Composable
private fun SetsTabContent(
    profile: PlayerProfile,
    showInfoTip: Boolean,
    onToggleInfo: () -> Unit,
    onSelectSet: (ProphecySet) -> Unit,
) {
    val discoveredSet = remember(profile.discoveredPartIds) { profile.discoveredPartIds.toSet() }
    val completedSets = CatCatalog.sets.count {
        it.headId in discoveredSet && it.bodyId in discoveredSet && it.wingId in discoveredSet
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.grimoire_title),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = InkBlack,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(R.string.grimoire_subtitle),
                    style = MaterialTheme.typography.bodyMedium.copy(color = InkCharcoal),
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "$completedSets/${CatCatalog.sets.size} Sets Completed",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = InkCharcoal,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
            IconButton(
                onClick = onToggleInfo,
                modifier = Modifier.align(Alignment.TopEnd),
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "How Sets work",
                    tint = InkBlack,
                )
            }
        }

        if (showInfoTip) {
            SketchyCard(
                containerColor = MintRibbonActive,
                cornerRadius = 12.dp,
                shadowOffset = 2.dp,
                modifier = Modifier.padding(vertical = 6.dp),
            ) {
                Text(
                    text = "Each Prophecy Set has a matching Head, Body, and Wing/Tail. Hatch new eggs or brew Hairball Soup to discover all 3 parts and earn Catnip Bills!",
                    style = MaterialTheme.typography.bodyMedium.copy(color = InkBlack),
                    modifier = Modifier.padding(10.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(CatCatalog.sets, key = { it.id }) { set ->
                val count = listOf(set.headId, set.bodyId, set.wingId).count { it in discoveredSet }
                val completed = count == 3
                val headDiscovered = set.headId in discoveredSet

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectSet(set) }
                        .padding(2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (completed) GoldCompleted.copy(alpha = 0.22f) else ParchmentWarm)
                            .border(2.2.dp, InkBlack, RoundedCornerShape(14.dp))
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            CatHeadPortrait(
                                headId = set.signatureHeadId,
                                discovered = headDiscovered || count > 0,
                                setCompleted = completed,
                                size = 62.dp,
                            )
                            SetStatusPill(discovered = count, total = 3)
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = set.name,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = InkBlack,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun PartsTabContent(profile: PlayerProfile) {
    val discoveredSet = remember(profile.discoveredPartIds) { profile.discoveredPartIds.toSet() }
    var filterIndex by remember { mutableIntStateOf(0) }
    val filteredParts = remember(filterIndex) {
        when (filterIndex) {
            1 -> CatCatalog.heads
            2 -> CatCatalog.bodies
            3 -> CatCatalog.wings
            else -> CatCatalog.parts
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "MUTATED PARTS (${discoveredSet.size}/${CatCatalog.parts.size})",
            style = MaterialTheme.typography.titleLarge.copy(color = InkBlack, fontWeight = FontWeight.Bold),
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf("All", "Heads", "Bodies", "Wings").forEachIndexed { idx, label ->
                FilterChip(
                    selected = filterIndex == idx,
                    onClick = { filterIndex = idx },
                    label = { Text(label, maxLines = 1, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MintRibbonInactive,
                        selectedLabelColor = InkBlack,
                    ),
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 12.dp),
        ) {
            items(filteredParts, key = { it.id }) { part ->
                PartEncyclopediaRow(part = part, discovered = part.id in discoveredSet)
            }
        }
    }
}

@Composable
private fun PartEncyclopediaRow(part: CatPart, discovered: Boolean) {
    SketchyCard(
        containerColor = if (discovered) ParchmentWarm else ParchmentWarm.copy(alpha = 0.55f),
        cornerRadius = 14.dp,
        shadowOffset = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(part.rarity.color.copy(alpha = if (discovered) 0.25f else 0.10f))
                    .border(2.dp, InkBlack, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (discovered) {
                    val previewHead = if (part.slot == PartSlot.HEAD) part.id else "head_classic"
                    val previewBody = if (part.slot == PartSlot.BODY) part.id else "body_loaf"
                    val previewWing = if (part.slot == PartSlot.WING) part.id else "wing_fluffy_tail"
                    CatSprite(
                        headId = previewHead,
                        bodyId = previewBody,
                        wingId = previewWing,
                        rarity = part.rarity,
                        size = 48.dp,
                        animate = false,
                    )
                } else {
                    Icon(Icons.Default.Lock, contentDescription = "Locked", tint = InkCharcoal)
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = if (discovered) part.name else "??? (${part.slot.label})",
                        style = MaterialTheme.typography.titleMedium.copy(color = InkBlack, fontWeight = FontWeight.Bold),
                    )
                    Surface(
                        color = part.rarity.color.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.2.dp, InkBlack),
                    ) {
                        Text(
                            text = part.rarity.label,
                            style = MaterialTheme.typography.labelSmall.copy(color = InkBlack),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
                Text(
                    text = if (discovered) part.flavor else "Hatch strange eggs to unlock this mutation.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = InkCharcoal),
                )
            }
        }
    }
}

@Composable
private fun CheevosTabContent(
    profile: PlayerProfile,
    cats: List<CatEntity>,
    viewModel: GameViewModel,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "ACHIEVEMENT BADGES",
            style = MaterialTheme.typography.titleLarge.copy(color = InkBlack, fontWeight = FontWeight.Bold),
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        Text(
            text = "Earn Catnip Bills & Whiskers for weird milestones.",
            style = MaterialTheme.typography.bodyMedium.copy(color = InkCharcoal),
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        Spacer(modifier = Modifier.height(10.dp))
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 12.dp),
        ) {
            items(CatCatalog.cheevos, key = { it.id }) { cheevo ->
                val progress = viewModel.computeCheevoProgress(cheevo.id, profile, cats)
                val claimed = cheevo.id in profile.claimedCheevoIds
                val readyToClaim = !claimed && progress >= cheevo.target
                val frac = (progress.toFloat() / cheevo.target.toFloat()).coerceIn(0f, 1f)

                SketchyCard(
                    containerColor = when {
                        claimed -> GoldCompleted.copy(alpha = 0.25f)
                        readyToClaim -> MintRibbonActive
                        else -> ParchmentWarm
                    },
                    cornerRadius = 14.dp,
                    shadowOffset = 2.dp,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(if (claimed || readyToClaim) GoldCompleted else ParchmentCream)
                                .border(2.dp, InkBlack, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (claimed) Icons.Default.Star else Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = InkBlack,
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = cheevo.title,
                                style = MaterialTheme.typography.titleMedium.copy(color = InkBlack, fontWeight = FontWeight.Bold),
                            )
                            Text(
                                text = cheevo.description,
                                style = MaterialTheme.typography.bodyMedium.copy(color = InkCharcoal),
                            )
                            LinearProgressIndicator(
                                progress = { frac },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                                color = MintProgressFill,
                                trackColor = ParchmentCream,
                            )
                            Text(
                                text = "${progress.coerceAtMost(cheevo.target)}/${cheevo.target} • Reward: +${cheevo.rewardBills} Bills, +${cheevo.rewardWhiskers} Whiskers",
                                style = MaterialTheme.typography.labelSmall.copy(color = InkCharcoal),
                            )
                        }
                        if (readyToClaim) {
                            Button(
                                onClick = { viewModel.claimCheevo(cheevo.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldCompleted, contentColor = InkBlack),
                                border = BorderStroke(2.dp, InkBlack),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Text("CLAIM", fontWeight = FontWeight.Bold)
                            }
                        } else if (claimed) {
                            Text(
                                text = "BADGE\nEARNED",
                                style = MaterialTheme.typography.labelSmall.copy(color = InkBlack, fontWeight = FontWeight.Bold),
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CharmsTabContent(
    profile: PlayerProfile,
    viewModel: GameViewModel,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "NEST CHARMS",
            style = MaterialTheme.typography.titleLarge.copy(color = InkBlack, fontWeight = FontWeight.Bold),
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        Text(
            text = "Spend Whiskers to upgrade your nest powers.",
            style = MaterialTheme.typography.bodyMedium.copy(color = InkCharcoal),
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        Spacer(modifier = Modifier.height(10.dp))
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 12.dp),
        ) {
            items(CatCatalog.charms, key = { it.id }) { charm ->
                val level = when (charm.id) {
                    "mutation" -> profile.charmMutationLevel
                    "speed" -> profile.charmSpeedLevel
                    "capacity" -> profile.charmCapacityLevel
                    else -> profile.charmWhiskersLevel
                }
                val maxed = level >= charm.maxLevel
                val cost = charm.baseCostWhiskers * (level + 1)
                val affordable = profile.whiskers >= cost

                SketchyCard(
                    containerColor = ParchmentWarm,
                    cornerRadius = 14.dp,
                    shadowOffset = 2.dp,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "${charm.title} (Lv.$level/${charm.maxLevel})",
                                style = MaterialTheme.typography.titleMedium.copy(color = InkBlack, fontWeight = FontWeight.Bold),
                            )
                            Text(
                                text = charm.description,
                                style = MaterialTheme.typography.bodyMedium.copy(color = InkCharcoal),
                            )
                        }
                        Button(
                            onClick = { viewModel.upgradeCharm(charm.id) },
                            enabled = !maxed && affordable,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (maxed) GoldCompleted else MintRibbonInactive,
                                contentColor = InkBlack,
                            ),
                            border = BorderStroke(2.dp, InkBlack),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = if (maxed) "MAX" else "$cost W",
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SetDetailDialog(
    set: ProphecySet,
    discoveredPartIds: Set<String>,
    onDismiss: () -> Unit,
) {
    BackHandler { onDismiss() }
    val parts = listOf(
        CatCatalog.getPart(set.headId),
        CatCatalog.getPart(set.bodyId),
        CatCatalog.getPart(set.wingId),
    )
    val complete = parts.all { it.id in discoveredPartIds }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable(onClick = onDismiss)
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        SketchyCard(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .clickable(enabled = false, onClick = {}),
            containerColor = ParchmentCream,
            cornerRadius = 20.dp,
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
                    Text(
                        text = set.name,
                        style = MaterialTheme.typography.titleLarge.copy(color = InkBlack, fontWeight = FontWeight.Bold),
                    )
                    SketchyCloseButton(onClick = onDismiss)
                }

                CatSprite(
                    headId = set.headId,
                    bodyId = set.bodyId,
                    wingId = set.wingId,
                    rarity = parts.maxBy { it.rarity.rank }.rarity,
                    size = 112.dp,
                )

                Text(
                    text = set.subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(color = InkCharcoal),
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = if (complete) "Set Complete! (+${set.rewardBills} Bills earned)" else "Complete Set Reward: +${set.rewardBills} Catnip Bills",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = if (complete) InkBlack else InkCharcoal,
                        fontWeight = FontWeight.Bold,
                    ),
                )

                parts.forEach { part ->
                    val unlocked = part.id in discoveredPartIds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (unlocked) MintRibbonActive else ParchmentWarm)
                            .border(1.8.dp, InkBlack, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${part.slot.label}: ${if (unlocked) part.name else "???"}",
                            style = MaterialTheme.typography.bodyMedium.copy(color = InkBlack, fontWeight = FontWeight.Bold),
                        )
                        Text(
                            text = if (unlocked) "Discovered" else part.rarity.label,
                            style = MaterialTheme.typography.labelSmall.copy(color = InkCharcoal),
                        )
                    }
                }
            }
        }
    }
}
