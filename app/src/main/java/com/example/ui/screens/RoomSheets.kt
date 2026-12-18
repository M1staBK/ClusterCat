package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.BedLooks
import com.example.game.CatEntity
import com.example.game.CrateLooks
import com.example.game.PlayerProfile
import com.example.game.Progression
import com.example.game.RoomStyles
import com.example.game.RoomVariant
import com.example.game.RoomVariants
import com.example.game.YarnExchange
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

/** The Den: pick a room theme, or mix your own wall and floor one by one. */
@Composable
internal fun DenSheet(
    profile: PlayerProfile,
    onSelectRoom: (String) -> Unit,
    onSelectWall: (String) -> Unit,
    onSelectFloor: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var tab by remember { mutableIntStateOf(0) }
    val wall = RoomStyles.activeWall(profile)
    val floor = RoomStyles.activeFloor(profile)
    SheetFrame(
        title = "The Den",
        subtitle = if (PAINTED_ROOMS) "Pick a room to move into. Everything you buy stays yours." else "Pick a theme, or mix a wall and a floor yourself. Everything you buy stays yours.",
        onDismiss = onDismiss,
    ) {
        if (!PAINTED_ROOMS) Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            listOf("Themes", "Walls", "Floors").forEachIndexed { i, label ->
                Surface(
                    modifier = Modifier.weight(1f).clickable { tab = i },
                    shape = RoundedCornerShape(12.dp),
                    color = if (tab == i) MintRibbonInactive else ParchmentWarm,
                    border = BorderStroke(2.dp, InkBlack),
                ) {
                    Text(
                        label,
                        modifier = Modifier.padding(vertical = 8.dp).fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelLarge.copy(color = InkBlack, fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            when (tab) {
                0 -> items(RoomVariants.all, key = { "t_" + it.id }) { room ->
                    val unlocked = RoomVariants.isUnlocked(room, profile)
                    val inSeason = room.season?.containsNow() == true
                    StyleTile(
                        name = room.name,
                        selected = profile.roomId == room.id && profile.wallId.isEmpty() && profile.floorId.isEmpty(),
                        owned = unlocked,
                        price = room.cost,
                        premium = room.premium,
                        note = when {
                            unlocked -> "Tap to move in"
                            room.season != null -> "Unlocks in ${room.season.label.substringBefore(" (")}"
                            else -> ""
                        },
                        badge = if (room.season != null) (if (inSeason) "IN SEASON" else "SEASONAL") else null,
                        onClick = { if (unlocked || room.season == null) onSelectRoom(room.id) },
                    ) {
                        val ctx = androidx.compose.ui.platform.LocalContext.current
                        val rid = remember(room.id) { ctx.resources.getIdentifier("room_${room.id}", "drawable", ctx.packageName) }
                        if (PAINTED_ROOMS && rid != 0) {
                            androidx.compose.foundation.Image(
                                painter = androidx.compose.ui.res.painterResource(rid),
                                contentDescription = room.name,
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                alignment = androidx.compose.ui.BiasAlignment(0f, -0.05f),
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            Canvas(Modifier.fillMaxSize()) {
                                val s = size.width / RW
                                scale(s, Offset.Zero) {
                                    translate(0f, -300f) {
                                        clipRect(0f, 300f, RW, 1100f) {
                                            drawRoomStatic(
                                                RoomStyles.wall(room.wallId) ?: RoomStyles.walls.first(),
                                                RoomStyles.floor(room.floorId) ?: RoomStyles.floors.first(),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> items(RoomStyles.walls, key = { "w_" + it.id }) { w ->
                    StyleTile(
                        name = w.name,
                        selected = wall.id == w.id,
                        owned = RoomStyles.ownsWall(w, profile),
                        price = w.cost,
                        premium = w.premium,
                        note = "",
                        onClick = { onSelectWall(w.id) },
                    ) {
                        Canvas(Modifier.fillMaxSize()) {
                            val s = size.width / 560f
                            scale(s, Offset.Zero) {
                                translate(-56f, -200f) { clipRect(56f, 200f, 616f, 650f) { drawWall(w) } }
                            }
                        }
                    }
                }
                else -> items(RoomStyles.floors, key = { "f_" + it.id }) { f ->
                    StyleTile(
                        name = f.name,
                        selected = floor.id == f.id,
                        owned = RoomStyles.ownsFloor(f, profile),
                        price = f.cost,
                        premium = f.premium,
                        note = "",
                        onClick = { onSelectFloor(f.id) },
                    ) {
                        Canvas(Modifier.fillMaxSize()) {
                            val s = size.width / 560f
                            scale(s, Offset.Zero) {
                                translate(-56f, -700f) { clipRect(56f, 700f, 616f, 1150f) { drawFloor(f) } }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** One card in the Den or the decoration picker. */
@Composable
private fun StyleTile(
    name: String,
    selected: Boolean,
    owned: Boolean,
    price: Long,
    premium: Boolean,
    note: String,
    badge: String? = null,
    onClick: () -> Unit,
    thumb: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MintRibbonActive else ParchmentWarm,
        border = BorderStroke(if (selected) 3.dp else 2.dp, InkBlack),
    ) {
        Column(modifier = Modifier.padding(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(modifier = Modifier.fillMaxWidth().aspectRatio(1.1f).clip(RoundedCornerShape(10.dp))) {
                thumb()
                if (!owned) Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)))
                if (badge != null) {
                    Surface(
                        modifier = Modifier.align(Alignment.TopStart).padding(4.dp),
                        shape = RoundedCornerShape(50),
                        color = GoldCompleted,
                        border = BorderStroke(1.5.dp, InkBlack),
                    ) {
                        Text(
                            badge,
                            style = MaterialTheme.typography.labelSmall.copy(color = InkBlack, fontWeight = FontWeight.Bold, fontSize = 9.sp),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                        )
                    }
                }
            }
            Text(name, style = MaterialTheme.typography.labelLarge.copy(color = InkBlack, fontWeight = FontWeight.Bold), maxLines = 1)
            when {
                selected -> Text("In use", style = MaterialTheme.typography.labelSmall.copy(color = InkBlack))
                owned -> Text(note.ifEmpty { "Tap to use" }, style = MaterialTheme.typography.labelSmall.copy(color = InkCharcoal))
                price > 0L -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PriceTag(price, premium)
                    Text("tap to buy", style = MaterialTheme.typography.labelSmall.copy(color = InkCharcoal))
                }
                else -> Text(note, style = MaterialTheme.typography.labelSmall.copy(color = InkCharcoal))
            }
        }
    }
}

// ------------------------------------------------------------------------ decoration picker

/** Choose what stands in one decoration spot. [slot]: 0 left, 1 right, 2 wall. */
@Composable
internal fun DecorPicker(
    slot: Int,
    profile: PlayerProfile,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val spotName = when (slot) { 0 -> "left spot"; 1 -> "right spot"; else -> "wall" }
    val bonus = RoomStyles.hatchBonusPct(profile.decor)
    SheetFrame(
        title = "Decorate: $spotName",
        subtitle = "Eggs hatch $bonus% faster right now. Three from the same set add +${RoomStyles.SET_BONUS_PCT}% more. Cats play with some of them.",
        onDismiss = onDismiss,
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "none") {
                StyleTile(
                    name = "Nothing",
                    selected = profile.decor.getOrElse(slot) { "" }.isEmpty(),
                    owned = true,
                    price = 0L,
                    premium = false,
                    note = "Leave it empty",
                    onClick = { onPick("") },
                ) { Box(Modifier.fillMaxSize().background(Color(0xFF3A3632))) }
            }
            items(RoomStyles.decor.filter { it.onWall == (slot == 2) }, key = { it.id }) { d ->
                val inOtherSpot = profile.decor.withIndex().any { (i, v) -> i != slot && v == d.id }
                StyleTile(
                    name = d.name,
                    selected = profile.decor.getOrElse(slot) { "" } == d.id,
                    owned = RoomStyles.ownsDecor(d, profile),
                    price = d.cost,
                    premium = d.premium,
                    note = (if (inOtherSpot) "In the other spot. " else "") + "${d.set} set, -${d.bonusPct}% hatch time" + (if (d.playable) ", cats play" else ""),
                    onClick = { onPick(d.id) },
                ) {
                    Canvas(Modifier.fillMaxSize().background(Color(0xFF4A423C))) {
                        if (d.onWall) {
                            if (d.id == "lights") {
                                val s = size.width / RW
                                scale(s, Offset.Zero) { translate(0f, 40f) { drawDecor(d.id, 0f, 120f, 7f, "x") } }
                            } else {
                                val s = size.width / (if (d.id == "fan") 560f else 280f)
                                translate(size.width / 2f, size.height / 2f) { scale(s, Offset.Zero) { drawDecor(d.id, 0f, 0f, 7f, "x") } }
                            }
                        } else {
                            val s = size.height / 270f
                            translate(size.width / 2f, size.height * 0.92f) { scale(s, Offset.Zero) { drawDecor(d.id, 0f, 0f, 7f, "x") } }
                        }
                    }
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
    onExchange: (Long) -> Unit,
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
            Text("Trade yarn for fish bones", style = MaterialTheme.typography.labelLarge.copy(color = InkBlack, fontWeight = FontWeight.Bold))
            for (yarn in listOf(1L, 5L, 10L)) {
                ShopRow(
                    "%,d fish bones".format(yarn * YarnExchange.BONES_PER_YARN),
                    "$yarn yarn at ${YarnExchange.BONES_PER_YARN} bones each. A little is lost in the swap.",
                    yarn, true, profile, onClick = { onExchange(yarn) },
                )
            }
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
    musicVolume: Float,
    sfxVolume: Float,
    onMusicVolume: (Float) -> Unit,
    onSfxVolume: (Float) -> Unit,
    trackNames: List<String>,
    currentTrack: Int,
    shuffle: Boolean,
    onSelectTrack: (Int) -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleSfx: () -> Unit,
    onRedeem: (String, (String) -> Unit) -> Unit,
    onDismiss: () -> Unit,
) {
    BackHandler { onDismiss() }
    var code by remember { mutableStateOf("") }
    var codeMessage by remember { mutableStateOf("") }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .imePadding()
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
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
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
                Text("Music volume  ${(musicVolume * 100).toInt()}%", style = MaterialTheme.typography.labelLarge.copy(color = InkBlack, fontWeight = FontWeight.Bold))
                androidx.compose.material3.Slider(value = musicVolume, onValueChange = onMusicVolume, valueRange = 0f..1f)
                Text("Effects volume  ${(sfxVolume * 100).toInt()}%", style = MaterialTheme.typography.labelLarge.copy(color = InkBlack, fontWeight = FontWeight.Bold))
                androidx.compose.material3.Slider(value = sfxVolume, onValueChange = onSfxVolume, valueRange = 0f..1f)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Shuffle songs", style = MaterialTheme.typography.titleSmall.copy(color = InkBlack, fontWeight = FontWeight.Bold))
                    Switch(checked = shuffle, onCheckedChange = { onToggleShuffle() })
                }
                Text("Songs", style = MaterialTheme.typography.labelLarge.copy(color = InkBlack, fontWeight = FontWeight.Bold))
                Column(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    trackNames.forEachIndexed { i, name ->
                        val playing = musicEnabled && i == currentTrack
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable { onSelectTrack(i) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (playing) MintRibbonActive else ParchmentWarm,
                            border = BorderStroke(if (playing) 2.5.dp else 1.5.dp, InkBlack),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(if (playing) "\u25B6" else "\u266A", style = MaterialTheme.typography.labelLarge.copy(color = InkBlack))
                                Text(name, style = MaterialTheme.typography.labelLarge.copy(color = InkBlack, fontWeight = if (playing) FontWeight.Bold else FontWeight.Normal))
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Sound effects", style = MaterialTheme.typography.titleSmall.copy(color = InkBlack, fontWeight = FontWeight.Bold))
                    Switch(checked = sfxEnabled, onCheckedChange = { onToggleSfx() })
                }
                Text("Redeem code", style = MaterialTheme.typography.labelLarge.copy(color = InkBlack, fontWeight = FontWeight.Bold))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it.take(24); codeMessage = "" },
                        modifier = Modifier.weight(1f).testTag("redeem_code_field"),
                        singleLine = true,
                        placeholder = { Text("Enter a code") },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = {
                            onRedeem(code) { codeMessage = it }
                        }),
                    )
                    Button(
                        onClick = { onRedeem(code) { codeMessage = it } },
                        enabled = code.isNotBlank(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldCompleted, contentColor = InkBlack),
                        border = BorderStroke(2.dp, InkBlack),
                        modifier = Modifier.testTag("redeem_code_button"),
                    ) { Text("Redeem", fontWeight = FontWeight.Bold) }
                }
                if (codeMessage.isNotEmpty()) {
                    Text(codeMessage, style = MaterialTheme.typography.labelMedium.copy(color = InkBlack, fontWeight = FontWeight.Bold))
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

// ------------------------------------------------------------------------ bed and carrier looks

/** Hold a bed: pick another look for it, or buy a new one. */
@Composable
internal fun BedSheet(
    slot: Int,
    profile: PlayerProfile,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val current = profile.bedLooks.getOrElse(slot) { BedLooks.defaults[slot] }
    SheetFrame(
        title = "Bed ${slot + 1}",
        subtitle = "Pick how this bed looks. What you buy stays yours and works on every bed.",
        onDismiss = onDismiss,
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(BedLooks.all, key = { it.id }) { look ->
                StyleTile(
                    name = look.name,
                    selected = current == look.id,
                    owned = BedLooks.owns(look, profile),
                    price = look.cost,
                    premium = look.premium,
                    note = "",
                    onClick = { onPick(look.id) },
                ) {
                    Box(Modifier.fillMaxSize().background(Color(0xFFD9CDB8)), contentAlignment = Alignment.Center) {
                        com.example.ui.screens.BedSprite(
                            look = look,
                            locked = false,
                            modifier = Modifier.fillMaxWidth(0.8f).aspectRatio(1f / 0.62f),
                        )
                    }
                }
            }
        }
    }
}

/** Hold the carrier: dye it another colour, or buy a new one. */
@Composable
internal fun CrateSheet(
    profile: PlayerProfile,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val rid = remember(profile.roomId) { ctx.resources.getIdentifier("crate_${profile.roomId}", "drawable", ctx.packageName) }
    SheetFrame(
        title = "Cat carrier",
        subtitle = "Pick a colour for the storage carrier. What you buy stays yours.",
        onDismiss = onDismiss,
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(CrateLooks.all, key = { it.id }) { look ->
                StyleTile(
                    name = look.name,
                    selected = profile.crateLook == look.id,
                    owned = CrateLooks.owns(look, profile),
                    price = look.cost,
                    premium = look.premium,
                    note = "",
                    onClick = { onPick(look.id) },
                ) {
                    Box(Modifier.fillMaxSize().background(Color(0xFFD9CDB8)), contentAlignment = Alignment.Center) {
                        if (rid != 0) {
                            androidx.compose.foundation.Image(
                                painter = androidx.compose.ui.res.painterResource(rid),
                                contentDescription = look.name,
                                colorFilter = if (look.id == "orig") null else dyeFilter(look.tint),
                                modifier = Modifier.fillMaxWidth(0.9f),
                            )
                        }
                    }
                }
            }
        }
    }
}
