package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.CatEntity
import com.example.game.PlayerProfile
import com.example.game.Progression
import com.example.game.RoomVariant
import com.example.game.RoomVariants
import com.example.ui.components.CatSprite
import com.example.ui.components.SketchyCard
import com.example.ui.components.SketchyCloseButton
import com.example.ui.components.WhiskerFeatherIcon
import com.example.ui.components.YarnIcon
import com.example.ui.theme.GoldCompleted
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.MintRibbonActive
import com.example.ui.theme.MintRibbonInactive
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.ParchmentWarm

/** Shared frame for the full-height panels. */
@Composable
private fun SheetFrame(
    title: String,
    subtitle: String,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    BackHandler { onDismiss() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .clickable(onClick = onDismiss)
            .padding(14.dp),
        contentAlignment = Alignment.Center,
    ) {
        SketchyCard(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .fillMaxHeight(0.86f)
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleLarge.copy(color = InkBlack, fontWeight = FontWeight.Bold))
                        Text(subtitle, style = MaterialTheme.typography.labelSmall.copy(color = InkCharcoal))
                    }
                    SketchyCloseButton(onClick = onDismiss)
                }
                content()
            }
        }
    }
}

@Composable
private fun PriceTag(price: Long, premium: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        if (premium) YarnIcon(iconSize = 18.dp) else WhiskerFeatherIcon(iconSize = 18.dp)
        Text("$price", style = MaterialTheme.typography.labelLarge.copy(color = InkBlack, fontWeight = FontWeight.Bold))
    }
}

// ---------------------------------------------------------------------------- the den

/** The Den: pick which room you are in. Rooms you do not own yet are bought in the shop. */
@Composable
internal fun DenSheet(
    profile: PlayerProfile,
    onSelect: (String) -> Unit,
    onOpenShop: () -> Unit,
    onDismiss: () -> Unit,
) {
    SheetFrame(
        title = "The Den",
        subtitle = "Seasonal rooms unlock when you play in their season, and stay yours forever.",
        onDismiss = onDismiss,
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(RoomVariants.all, key = { it.id }) { room ->
                RoomTile(
                    room = room,
                    profile = profile,
                    onClick = {
                        if (RoomVariants.isUnlocked(room, profile)) onSelect(room.id) else if (room.season == null) onOpenShop()
                    },
                )
            }
        }
    }
}

@Composable
private fun RoomTile(room: RoomVariant, profile: PlayerProfile, onClick: () -> Unit) {
    val unlocked = RoomVariants.isUnlocked(room, profile)
    val selected = profile.roomId == room.id
    val inSeason = room.season?.containsNow() == true
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MintRibbonActive else ParchmentWarm,
        border = BorderStroke(if (selected) 3.dp else 2.dp, InkBlack),
    ) {
        Column(modifier = Modifier.padding(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(modifier = Modifier.fillMaxWidth().aspectRatio(1.25f).clip(RoundedCornerShape(10.dp))) {
                Image(
                    painter = painterResource(roomDrawableFor(room.id)),
                    contentDescription = room.name,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize(),
                )
                if (!unlocked) Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)))
                if (room.season != null) {
                    Surface(
                        modifier = Modifier.align(Alignment.TopStart).padding(4.dp),
                        shape = RoundedCornerShape(50),
                        color = if (inSeason) GoldCompleted else ParchmentCream,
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
                selected -> Text("In this room", style = MaterialTheme.typography.labelSmall.copy(color = InkBlack))
                unlocked -> Text("Tap to move in", style = MaterialTheme.typography.labelSmall.copy(color = InkCharcoal))
                room.season != null -> Text(
                    "Unlocks in ${room.season.label.substringBefore(" (")}",
                    style = MaterialTheme.typography.labelSmall.copy(color = InkCharcoal),
                )
                else -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PriceTag(room.cost, room.premium)
                    Text("in the Shop", style = MaterialTheme.typography.labelSmall.copy(color = InkCharcoal))
                }
            }
        }
    }
}

// --------------------------------------------------------------------------- storage

/** The storage crate: five spots to keep cats out of the room (and out of your breeding). */
@Composable
internal fun StorageSheet(
    storedCats: List<CatEntity>,
    roomCount: Int,
    roomCapacity: Int,
    onRelease: (CatEntity) -> Unit,
    onDismiss: () -> Unit,
) {
    SheetFrame(
        title = "Storage ${storedCats.size}/${Progression.CARRIER_CAPACITY}",
        subtitle = "Stored cats stay put and are never used for breeding. Room: $roomCount/$roomCapacity. Tap a cat to let it out.",
        onDismiss = onDismiss,
    ) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (slot in 0 until Progression.CARRIER_CAPACITY) {
                val cat = storedCats.getOrNull(slot)
                Surface(
                    modifier = Modifier.fillMaxWidth().then(if (cat != null) Modifier.clickable { onRelease(cat) } else Modifier),
                    shape = RoundedCornerShape(14.dp),
                    color = if (cat != null) ParchmentWarm else ParchmentCream,
                    border = BorderStroke(2.dp, InkBlack),
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (cat != null) {
                            CatSprite(
                                speciesId = cat.speciesId,
                                size = 84.dp,
                                animate = false,
                                showShadow = false,
                                headId = cat.headPart,
                                tailId = cat.tailPart,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    partsTitle(cat),
                                    style = MaterialTheme.typography.titleSmall.copy(color = InkBlack, fontWeight = FontWeight.Bold),
                                )
                                Text(partsLine(cat), style = MaterialTheme.typography.labelSmall.copy(color = InkCharcoal))
                            }
                            Text("LET OUT", style = MaterialTheme.typography.labelMedium.copy(color = InkBlack, fontWeight = FontWeight.Bold))
                        } else {
                            Box(modifier = Modifier.size(84.dp, 60.dp), contentAlignment = Alignment.Center) {
                                Text("empty", style = MaterialTheme.typography.labelMedium.copy(color = InkCharcoal))
                            }
                            Text(
                                "Drag a cat onto the crate, or use Store in its info card.",
                                style = MaterialTheme.typography.labelSmall.copy(color = InkCharcoal),
                            )
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------------------------------- shop

/** The shop: eggs, mutation tonics and rooms. Fish bones are the everyday money, yarn is the premium one. */
@Composable
internal fun ShopSheet(
    profile: PlayerProfile,
    onBuyEgg: (String) -> Unit,
    onBuyTonic: () -> Unit,
    onBuyRoom: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    SheetFrame(
        title = "Shop",
        subtitle = "Fish bones for everyday things. Yarn for the special stuff.",
        onDismiss = onDismiss,
    ) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Eggs go straight into a free bed", style = MaterialTheme.typography.labelLarge.copy(color = InkBlack, fontWeight = FontWeight.Bold))
            ShopRow("Cat egg", "A pure cat of any set.", 80L, false, profile, onClick = { onBuyEgg("fish") })
            ShopRow("Rare egg", "Guaranteed Rare or better.", 6L, true, profile, onClick = { onBuyEgg("rare") })
            ShopRow("Epic egg", "Guaranteed Epic or better.", 12L, true, profile, onClick = { onBuyEgg("epic") })
            Text("Breeding", style = MaterialTheme.typography.labelLarge.copy(color = InkBlack, fontWeight = FontWeight.Bold))
            ShopRow(
                "Mutation tonic",
                "Next breeding: 40% chance per part to mutate into a set neither parent has. You own ${profile.tonics}.",
                3L, true, profile, onClick = onBuyTonic,
            )
            Text("Rooms", style = MaterialTheme.typography.labelLarge.copy(color = InkBlack, fontWeight = FontWeight.Bold))
            for (room in RoomVariants.all) {
                if (room.season != null || room.cost == 0L) continue
                val owned = RoomVariants.isUnlocked(room, profile)
                ShopRow(
                    room.name, room.blurb, room.cost, room.premium, profile,
                    owned = owned,
                    onClick = { onBuyRoom(room.id) },
                )
            }
        }
    }
}

@Composable
private fun ShopRow(
    name: String,
    blurb: String,
    price: Long,
    premium: Boolean,
    profile: PlayerProfile,
    owned: Boolean = false,
    onClick: () -> Unit,
) {
    val canPay = if (premium) profile.yarn >= price else profile.whiskers >= price
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = ParchmentWarm,
        border = BorderStroke(2.dp, InkBlack),
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleSmall.copy(color = InkBlack, fontWeight = FontWeight.Bold))
                Text(blurb, style = MaterialTheme.typography.labelSmall.copy(color = InkCharcoal))
            }
            if (owned) {
                Text("OWNED", style = MaterialTheme.typography.labelMedium.copy(color = InkBlack, fontWeight = FontWeight.Bold))
            } else {
                Button(
                    onClick = onClick,
                    enabled = canPay,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldCompleted, contentColor = InkBlack),
                    border = BorderStroke(2.dp, InkBlack),
                ) {
                    PriceTag(price, premium)
                }
            }
        }
    }
}

// -------------------------------------------------------------------------- settings

@Composable
internal fun SettingsDialog(
    musicEnabled: Boolean,
    sfxEnabled: Boolean,
    nowPlaying: String,
    onToggleMusic: () -> Unit,
    onToggleSfx: () -> Unit,
    onDismiss: () -> Unit,
) {
    BackHandler { onDismiss() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .clickable(onClick = onDismiss)
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        SketchyCard(
            modifier = Modifier.fillMaxWidth(0.92f).clickable(enabled = false, onClick = {}),
            containerColor = ParchmentCream,
            cornerRadius = 22.dp,
            shadowOffset = 5.dp,
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Settings", style = MaterialTheme.typography.titleLarge.copy(color = InkBlack, fontWeight = FontWeight.Bold))
                    SketchyCloseButton(onClick = onDismiss)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Music", style = MaterialTheme.typography.titleSmall.copy(color = InkBlack, fontWeight = FontWeight.Bold))
                        Text(
                            if (musicEnabled && nowPlaying.isNotEmpty()) "Now playing: $nowPlaying" else "Original songs made by the game",
                            style = MaterialTheme.typography.labelSmall.copy(color = InkCharcoal),
                        )
                    }
                    Switch(checked = musicEnabled, onCheckedChange = { onToggleMusic() })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Sound effects", style = MaterialTheme.typography.titleSmall.copy(color = InkBlack, fontWeight = FontWeight.Bold))
                    Switch(checked = sfxEnabled, onCheckedChange = { onToggleSfx() })
                }
                Text(
                    "Your game is saved on this device.",
                    style = MaterialTheme.typography.labelSmall.copy(color = InkCharcoal),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
