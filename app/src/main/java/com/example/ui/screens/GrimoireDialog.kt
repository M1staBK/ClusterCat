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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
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
import com.example.game.Achievements
import com.example.game.CatCatalog
import com.example.game.CatDef
import com.example.game.CatSetDef
import com.example.game.PlayerProfile
import com.example.game.SetTiers
import com.example.ui.components.CatHeadPortrait
import com.example.ui.components.CatSprite
import com.example.ui.components.catFinish
import com.example.ui.components.CurrencyPill
import com.example.ui.components.GrimoireBookmarkTab
import com.example.ui.components.SetStatusPill
import com.example.ui.components.SketchyCard
import com.example.ui.components.SketchyCloseButton
import com.example.ui.components.WhiskerFeatherIcon
import com.example.ui.components.YarnIcon
import com.example.ui.theme.GoldCompleted
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.MintRibbonActive
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.ParchmentWarm

private enum class GrimoireTab { SETS, CATS, TROPHIES }

@Composable
fun GrimoireModal(
    profile: PlayerProfile,
    onClaimAchievements: (List<String>) -> Unit,
    onDismiss: () -> Unit,
) {
    BackHandler { onDismiss() }

    var selectedTab by remember { mutableStateOf(GrimoireTab.SETS) }
    var inspectedSet by remember { mutableStateOf<CatSetDef?>(null) }
    var showInfoTip by remember { mutableStateOf(false) }
    val discovered = remember(profile.discoveredCatIds) { profile.discoveredCatIds.toSet() }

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
                    valueText = "%,d".format(profile.yarn),
                    iconContent = { YarnIcon() },
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 64.dp)
                        .zIndex(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    GrimoireBookmarkTab(
                        label = stringResource(R.string.tab_sets),
                        selected = selectedTab == GrimoireTab.SETS,
                        onClick = { selectedTab = GrimoireTab.SETS },
                        modifier = Modifier.weight(1f).testTag("grimoire_tab_sets"),
                    )
                    GrimoireBookmarkTab(
                        label = stringResource(R.string.tab_cats),
                        selected = selectedTab == GrimoireTab.CATS,
                        onClick = { selectedTab = GrimoireTab.CATS },
                        modifier = Modifier.weight(1f).testTag("grimoire_tab_cats"),
                    )
                    GrimoireBookmarkTab(
                        label = if (Achievements.claimable(profile).isNotEmpty()) "Trophies •" else "Trophies",
                        selected = selectedTab == GrimoireTab.TROPHIES,
                        onClick = { selectedTab = GrimoireTab.TROPHIES },
                        modifier = Modifier.weight(1f).testTag("grimoire_tab_trophies"),
                    )
                }

                SketchyCloseButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 6.dp, end = 4.dp)
                        .zIndex(3f)
                        .testTag("grimoire_close_button"),
                )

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

                        GrimoireTab.CATS -> CatsTabContent(discovered = discovered)

                        GrimoireTab.TROPHIES -> AchievementsTabContent(
                            profile = profile,
                            onClaim = onClaimAchievements,
                        )
                    }
                }
            }
        }

        inspectedSet?.let { set ->
            SetDetailDialog(
                set = set,
                profile = profile,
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
    onSelectSet: (CatSetDef) -> Unit,
) {
    val completedSets = SetTiers.setsDone(profile, SetTiers.PLAIN)
    val holoSets = SetTiers.setsDone(profile, SetTiers.HOLO)
    val gildedSets = SetTiers.setsDone(profile, SetTiers.GILDED)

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
                    text = "$completedSets/${CatCatalog.sets.size} Sets Completed  |  Holo $holoSets  |  Gilded $gildedSets",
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
                    text = "Every set is a genre with 6 cats. Find them all to earn Yarn. Then the set turns Holo: every cat of it now hatches Holo, and finding all 6 again pays more Yarn. After that the set turns Gilded for the biggest reward. Cats in your room make eggs from their own sets more likely!",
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
                val round = SetTiers.activeFinish(set, profile)
                val count = SetTiers.countFound(set, profile, round)
                val completed = SetTiers.isDone(set, profile, SetTiers.PLAIN)
                val mastered = SetTiers.isMastered(set, profile)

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
                                speciesId = set.signatureCatId,
                                discovered = count > 0,
                                setCompleted = completed,
                                size = 68.dp,
                            )
                            SetStatusPill(discovered = count, total = set.catIds.size)
                            Text(
                                text = if (mastered) "MASTERED" else if (round == 0) "Normal" else SetTiers.label(round).uppercase() + " round",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = when {
                                        mastered || round == SetTiers.GILDED -> Color(0xFFB07A00)
                                        round == SetTiers.HOLO -> Color(0xFF7A3FD0)
                                        else -> InkCharcoal
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                ),
                            )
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

/** Every cat in the game grouped by set. Undiscovered cats show up as shadows. */
@Composable
private fun CatsTabContent(discovered: Set<String>) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "ALL CATS (${discovered.size}/${CatCatalog.cats.size})",
            style = MaterialTheme.typography.titleLarge.copy(color = InkBlack, fontWeight = FontWeight.Bold),
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        Spacer(modifier = Modifier.height(6.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CatCatalog.sets.forEach { set ->
                item(key = "header_${set.id}", span = { GridItemSpan(maxLineSpan) }) {
                    val count = set.catIds.count { it in discovered }
                    Text(
                        text = "${set.name}  $count/${set.catIds.size}",
                        style = MaterialTheme.typography.titleMedium.copy(color = InkBlack, fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
                items(set.catIds, key = { "cat_$it" }) { id ->
                    CatCollectionTile(def = CatCatalog.getCat(id), found = id in discovered)
                }
            }
        }
    }
}

@Composable
private fun CatCollectionTile(def: CatDef, found: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (found) def.rarity.color.copy(alpha = 0.18f) else ParchmentWarm.copy(alpha = 0.6f))
            .border(2.dp, InkBlack, RoundedCornerShape(12.dp))
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CatSprite(
            speciesId = def.id,
            size = 76.dp,
            animate = false,
            silhouette = !found,
            showShadow = false,
        )
        Text(
            text = if (found) def.name else "???",
            style = MaterialTheme.typography.labelSmall.copy(color = InkBlack, fontWeight = FontWeight.Bold, fontSize = 11.sp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = def.rarity.label,
            style = MaterialTheme.typography.labelSmall.copy(color = def.rarity.color, fontSize = 10.sp),
            maxLines = 1,
        )
    }
}

@Composable
private fun SetDetailDialog(
    set: CatSetDef,
    profile: PlayerProfile,
    onDismiss: () -> Unit,
) {
    BackHandler { onDismiss() }
    val activeRound = SetTiers.activeFinish(set, profile)
    var shownRound by remember { mutableStateOf(activeRound) }
    val discovered = remember(profile.discoveredCatIds, profile.discoveredHoloIds, profile.discoveredGildedIds, shownRound) {
        SetTiers.found(profile, shownRound)
    }
    // a round that has not started yet shows nothing found
    val locked = shownRound > activeRound
    val count = if (locked) 0 else set.catIds.count { it in discovered }
    val complete = !locked && count == set.catIds.size

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable(onClick = onDismiss)
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        SketchyCard(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .clickable(enabled = false, onClick = {}),
            containerColor = ParchmentCream,
            cornerRadius = 20.dp,
            shadowOffset = 5.dp,
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = set.name,
                        style = MaterialTheme.typography.titleLarge.copy(color = InkBlack, fontWeight = FontWeight.Bold),
                        modifier = Modifier.weight(1f),
                    )
                    SketchyCloseButton(onClick = onDismiss)
                }

                Text(
                    text = set.subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(color = InkCharcoal),
                    textAlign = TextAlign.Center,
                )

                // Normal / Holo / Gilded rounds of this set
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(SetTiers.PLAIN, SetTiers.HOLO, SetTiers.GILDED).forEach { round ->
                        val selected = round == shownRound
                        val tint = when (round) { SetTiers.HOLO -> Color(0xFFB28CFF); SetTiers.GILDED -> Color(0xFFFFD54A); else -> MintRibbonActive }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) tint else ParchmentWarm)
                                .border(BorderStroke(if (selected) 2.5.dp else 1.5.dp, InkBlack), RoundedCornerShape(50))
                                .clickable { shownRound = round }
                                .padding(vertical = 5.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            val done = SetTiers.isDone(set, profile, round)
                            Text(
                                text = SetTiers.label(round) + if (done) " ✓" else "",
                                style = MaterialTheme.typography.labelMedium.copy(color = InkBlack, fontWeight = FontWeight.Bold, fontSize = 12.sp),
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = when {
                            locked -> "Finish the ${SetTiers.label(shownRound - 1)} round first • Reward: +${SetTiers.rewardYarn(set, shownRound)}"
                            complete -> "${SetTiers.label(shownRound)} round complete!"
                            else -> "$count/${set.catIds.size} found • Reward: +${SetTiers.rewardYarn(set, shownRound)}"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(color = InkBlack, fontWeight = FontWeight.Bold),
                    )
                    YarnIcon()
                }

                // 3 cats per row
                set.catIds.chunked(3).forEach { rowIds ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        rowIds.forEach { id ->
                            val def = CatCatalog.getCat(id)
                            val found = !locked && id in discovered
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (found) MintRibbonActive.copy(alpha = 0.7f) else ParchmentWarm)
                                    .border(BorderStroke(2.dp, InkBlack), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 2.dp, vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                CatSprite(
                                    speciesId = id,
                                    size = 90.dp,
                                    animate = false,
                                    silhouette = !found,
                                    showShadow = false,
                                    modifier = if (found) Modifier.catFinish(shownRound) else Modifier,
                                )
                                Text(
                                    text = if (found) def.name else "???",
                                    style = MaterialTheme.typography.labelSmall.copy(color = InkBlack, fontWeight = FontWeight.Bold, fontSize = 11.sp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = def.rarity.label,
                                    style = MaterialTheme.typography.labelSmall.copy(color = InkCharcoal, fontSize = 10.sp),
                                )
                            }
                        }
                        repeat(3 - rowIds.size) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}
