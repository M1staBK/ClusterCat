package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.DecorSlot
import com.example.game.PlayerProfile
import com.example.game.RoomCatalog
import com.example.ui.components.RoomBackdrop
import com.example.ui.components.SketchyCloseButton
import com.example.ui.components.WhiskerFeatherIcon
import com.example.ui.theme.GoldCompleted
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.MintRibbonActive
import com.example.ui.theme.MintRibbonInactive
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.ParchmentWarm

private enum class RoomTabKind { THEME, WALL, FLOOR, DECOR }

private class RoomTab(val label: String, val kind: RoomTabKind, val slot: DecorSlot?)

private val roomTabs = listOf(
    RoomTab("Themes", RoomTabKind.THEME, null),
    RoomTab("Walls", RoomTabKind.WALL, null),
    RoomTab("Floors", RoomTabKind.FLOOR, null),
    RoomTab("Windows", RoomTabKind.DECOR, DecorSlot.WINDOW),
    RoomTab("Posters", RoomTabKind.DECOR, DecorSlot.WALL),
    RoomTab("Left", RoomTabKind.DECOR, DecorSlot.LEFT),
    RoomTab("Right", RoomTabKind.DECOR, DecorSlot.RIGHT),
    RoomTab("Rugs", RoomTabKind.DECOR, DecorSlot.RUG),
)

private class RoomTileItem(val id: String, val name: String, val cost: Long)

/**
 * Bottom sheet for decorating the lobby. The room stays visible above it so every change can be
 * seen immediately. Tapping a locked item buys it with Whiskers and places it.
 */
@Composable
fun RoomEditorSheet(
    profile: PlayerProfile,
    onSelectItem: (String) -> Unit,
    onClearSlot: (DecorSlot) -> Unit,
    onDismiss: () -> Unit,
) {
    BackHandler { onDismiss() }
    var tabIndex by remember { mutableStateOf(0) }
    val tab = roomTabs[tabIndex]

    val items: List<RoomTileItem> = when (tab.kind) {
        RoomTabKind.THEME -> RoomCatalog.presets.map { RoomTileItem(it.id, it.name, it.cost) }
        RoomTabKind.WALL -> RoomCatalog.walls.map { RoomTileItem(it.id, it.name, it.cost) }
        RoomTabKind.FLOOR -> RoomCatalog.floors.map { RoomTileItem(it.id, it.name, it.cost) }
        RoomTabKind.DECOR -> RoomCatalog.decor.filter { it.slot == tab.slot }
            .map { RoomTileItem(it.id, it.name, it.cost) }
    }

    fun isEquipped(id: String): Boolean = when (tab.kind) {
        RoomTabKind.THEME -> RoomCatalog.presetDef(id)?.let { preset ->
            profile.wallId == preset.wallId && profile.floorId == preset.floorId && profile.decorIds == preset.decorIds
        } ?: false
        RoomTabKind.WALL -> profile.wallId == id
        RoomTabKind.FLOOR -> profile.floorId == id
        RoomTabKind.DECOR -> id in profile.decorIds
    }

    val slotEmpty = tab.kind == RoomTabKind.DECOR &&
        profile.decorIds.none { RoomCatalog.decorDef(it)?.slot == tab.slot }

    Box(modifier = Modifier.fillMaxSize()) {
        // tapping the room above closes the sheet
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(onClick = onDismiss),
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.46f)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(ParchmentCream)
                .border(3.dp, InkBlack, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .clickable(enabled = false, onClick = {})
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "DECORATE YOUR ROOM",
                        style = MaterialTheme.typography.titleMedium.copy(color = InkBlack, fontWeight = FontWeight.Bold),
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        WhiskerFeatherIcon()
                        Text(
                            text = "%,d  •  tap a locked item to buy it".format(profile.whiskers),
                            style = MaterialTheme.typography.labelSmall.copy(color = InkCharcoal),
                        )
                    }
                }
                SketchyCloseButton(onClick = onDismiss)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                roomTabs.forEachIndexed { i, t ->
                    val selected = i == tabIndex
                    Surface(
                        onClick = { tabIndex = i },
                        shape = RoundedCornerShape(50),
                        color = if (selected) MintRibbonInactive else ParchmentWarm,
                        border = androidx.compose.foundation.BorderStroke(2.dp, InkBlack),
                    ) {
                        Text(
                            text = t.label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = InkBlack,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (tab.kind == RoomTabKind.DECOR) {
                    item(key = "none_${tab.label}") {
                        RoomTile(
                            name = "None",
                            equipped = slotEmpty,
                            locked = false,
                            cost = 0L,
                            canAfford = true,
                            onClick = { tab.slot?.let(onClearSlot) },
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize().background(ParchmentWarm),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("—", style = MaterialTheme.typography.titleLarge.copy(color = InkCharcoal))
                            }
                        }
                    }
                }
                items(items, key = { "${tab.label}_${it.id}" }) { item ->
                    val locked = !RoomCatalog.isUnlocked(item.id, profile)
                    RoomTile(
                        name = item.name,
                        equipped = isEquipped(item.id),
                        locked = locked,
                        cost = item.cost,
                        canAfford = profile.whiskers >= item.cost,
                        onClick = { onSelectItem(item.id) },
                    ) {
                        when (tab.kind) {
                            RoomTabKind.THEME -> RoomCatalog.presetDef(item.id)?.let { preset ->
                                RoomBackdrop(
                                    wallId = preset.wallId,
                                    floorId = preset.floorId,
                                    decorIds = preset.decorIds,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            RoomTabKind.WALL -> RoomBackdrop(
                                wallId = item.id,
                                floorId = profile.floorId,
                                decorIds = emptyList(),
                                modifier = Modifier.fillMaxSize(),
                            )
                            RoomTabKind.FLOOR -> RoomBackdrop(
                                wallId = profile.wallId,
                                floorId = item.id,
                                decorIds = emptyList(),
                                modifier = Modifier.fillMaxSize(),
                            )
                            RoomTabKind.DECOR -> RoomBackdrop(
                                wallId = profile.wallId,
                                floorId = profile.floorId,
                                decorIds = listOf(item.id),
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoomTile(
    name: String,
    equipped: Boolean,
    locked: Boolean,
    cost: Long,
    canAfford: Boolean,
    onClick: () -> Unit,
    preview: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(12.dp))
                .border(
                    width = if (equipped) 4.dp else 2.dp,
                    color = if (equipped) GoldCompleted else InkBlack,
                    shape = RoundedCornerShape(12.dp),
                ),
        ) {
            preview()
            if (locked) {
                Box(
                    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.38f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Default.Lock, contentDescription = "Locked", tint = Color.White, modifier = Modifier.size(22.dp))
                }
                Surface(
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 3.dp),
                    shape = RoundedCornerShape(50),
                    color = if (canAfford) MintRibbonActive else ParchmentWarm,
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, InkBlack),
                ) {
                    Text(
                        text = "$cost W",
                        style = MaterialTheme.typography.labelSmall.copy(color = InkBlack, fontWeight = FontWeight.Bold, fontSize = 10.sp),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                    )
                }
            }
            if (equipped) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = "In use",
                    tint = InkBlack,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(3.dp)
                        .size(18.dp)
                        .background(GoldCompleted, androidx.compose.foundation.shape.CircleShape)
                        .padding(2.dp),
                )
            }
        }
        Text(
            text = name,
            style = MaterialTheme.typography.labelSmall.copy(color = InkBlack, fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
