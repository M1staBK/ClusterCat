package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.CatCatalog
import com.example.game.CatEntity
import com.example.game.PlayerProfile
import com.example.game.Progression
import com.example.game.RoomVariant
import com.example.game.RoomVariants
import com.example.ui.components.CarrierIcon
import com.example.ui.components.CatSprite
import com.example.ui.components.SketchyCard
import com.example.ui.components.SketchyCloseButton
import com.example.ui.components.WhiskerFeatherIcon
import com.example.ui.theme.GoldCompleted
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.MintRibbonActive
import com.example.ui.theme.MintRibbonInactive
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.ParchmentWarm

/** Pick, buy or admire the room variants. Seasonal rooms unlock by playing in their season. */
@Composable
internal fun RoomsSheet(
    profile: PlayerProfile,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    BackHandler { onDismiss() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color0.copy(alpha = 0.6f))
            .clickable(onClick = onDismiss)
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        SketchyCard(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.92f)
                .clickable(enabled = false, onClick = {}),
            containerColor = ParchmentCream,
            cornerRadius = 22.dp,
            shadowOffset = 5.dp,
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("Rooms", style = MaterialTheme.typography.titleLarge.copy(color = InkBlack, fontWeight = FontWeight.Bold))
                        Text(
                            "Seasonal rooms unlock when you play in their season, and stay yours forever.",
                            style = MaterialTheme.typography.labelSmall.copy(color = InkCharcoal),
                        )
                    }
                    SketchyCloseButton(onClick = onDismiss)
                }
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 170.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(RoomVariants.all, key = { it.id }) { room ->
                        RoomTile(room = room, profile = profile, onClick = { onSelect(room.id) })
                    }
                }
            }
        }
    }
}

private val Color0 = androidx.compose.ui.graphics.Color.Black

@Composable
private fun RoomTile(room: RoomVariant, profile: PlayerProfile, onClick: () -> Unit) {
    val unlocked = RoomVariants.isUnlocked(room, profile)
    val selected = profile.roomId == room.id
    val inSeason = room.season?.containsNow() == true
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .clip(shape)
            .background(ParchmentWarm.copy(alpha = 0.55f))
            .border(if (selected) 3.5.dp else 2.dp, if (selected) GoldCompleted else InkBlack, shape)
            .clickable(onClick = onClick)
            .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(10.dp))) {
            Image(
                painter = painterResource(roomDrawableFor(room.id)),
                contentDescription = room.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            if (!unlocked) Box(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.45f)))
            if (room.season != null) {
                Surface(
                    modifier = Modifier.align(Alignment.TopStart).padding(4.dp),
                    color = if (inSeason) MintRibbonActive else ParchmentCream,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.5.dp, InkBlack),
                ) {
                    Text(
                        if (inSeason) "IN SEASON" else "SEASONAL",
                        style = MaterialTheme.typography.labelSmall.copy(color = InkBlack, fontWeight = FontWeight.Bold, fontSize = 9.sp),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                    )
                }
            }
        }
        Text(room.name, style = MaterialTheme.typography.labelLarge.copy(color = InkBlack, fontWeight = FontWeight.Bold), maxLines = 1)
        when {
            selected -> Text("On screen now", style = MaterialTheme.typography.labelSmall.copy(color = InkCharcoal))
            unlocked -> Text("Tap to use", style = MaterialTheme.typography.labelSmall.copy(color = InkCharcoal))
            room.season != null -> Text(
                if (inSeason) "Opens when you next enter the game" else "Unlocks in ${room.season.label}",
                style = MaterialTheme.typography.labelSmall.copy(color = InkCharcoal),
            )
            else -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                WhiskerFeatherIcon(iconSize = 16.dp)
                Text(
                    "${room.cost}",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = if (profile.whiskers >= room.cost) InkBlack else InkCharcoal,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
        }
    }
}

/** The carrier: cats resting here are out of the room but safe. Tap one to let it out. */
@Composable
internal fun CarrierSheet(
    storedCats: List<CatEntity>,
    roomCount: Int,
    roomCapacity: Int,
    onRelease: (CatEntity) -> Unit,
    onDismiss: () -> Unit,
) {
    BackHandler { onDismiss() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color0.copy(alpha = 0.6f))
            .clickable(onClick = onDismiss)
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        SketchyCard(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .fillMaxHeight(0.92f)
                .clickable(enabled = false, onClick = {}),
            containerColor = ParchmentCream,
            cornerRadius = 22.dp,
            shadowOffset = 5.dp,
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CarrierIcon(iconSize = 44.dp)
                        Column {
                            Text(
                                "Cat Carrier  ${storedCats.size}/${Progression.CARRIER_CAPACITY}",
                                style = MaterialTheme.typography.titleLarge.copy(color = InkBlack, fontWeight = FontWeight.Bold),
                            )
                            Text(
                                "Room: $roomCount/$roomCapacity. Drag a cat onto the carrier to tuck it in.",
                                style = MaterialTheme.typography.labelSmall.copy(color = InkCharcoal),
                            )
                        }
                    }
                    SketchyCloseButton(onClick = onDismiss)
                }
                if (storedCats.isEmpty()) {
                    Text(
                        "Nobody is in the carrier. Cats resting here don't take up room space.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = InkCharcoal),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 110.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(storedCats, key = { it.id }) { cat ->
                            val species = CatCatalog.getCat(cat.speciesId)
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(ParchmentWarm.copy(alpha = 0.55f))
                                    .border(2.dp, InkBlack, RoundedCornerShape(14.dp))
                                    .clickable { onRelease(cat) }
                                    .padding(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                CatSprite(speciesId = cat.speciesId, size = 96.dp, animate = false, showShadow = false)
                                Text(
                                    species.rarity.label,
                                    style = MaterialTheme.typography.labelSmall.copy(color = species.rarity.color, fontWeight = FontWeight.Bold),
                                )
                                Text("Tap to let out", style = MaterialTheme.typography.labelSmall.copy(color = InkCharcoal, fontSize = 9.sp))
                            }
                        }
                    }
                }
            }
        }
    }
}
