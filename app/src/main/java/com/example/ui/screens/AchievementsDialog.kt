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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.AchievementDef
import com.example.game.Achievements
import com.example.game.PlayerProfile
import com.example.ui.components.CurrencyPill
import com.example.ui.components.SketchyCard
import com.example.ui.components.SketchyCloseButton
import com.example.ui.components.YarnIcon
import com.example.ui.theme.GoldCompleted
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.MintProgressFill
import com.example.ui.theme.MintRibbonActive
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.ParchmentWarm

/**
 * The achievements list. Finished ones can be claimed for yarn (the premium currency). Claimable ones
 * come first, then the ones in progress, then the ones already claimed.
 */
@Composable
fun AchievementsDialog(
    profile: PlayerProfile,
    onClaim: (List<String>) -> Unit,
    onDismiss: () -> Unit,
) {
    BackHandler { onDismiss() }

    val sorted = remember(profile) {
        Achievements.all.sortedBy { def ->
            when {
                Achievements.isClaimable(profile, def) -> 0
                Achievements.isClaimed(profile, def) -> 2
                else -> 1
            }
        }
    }
    val claimable = Achievements.claimable(profile)
    val doneCount = Achievements.all.count { Achievements.isClaimed(profile, it) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f))
            .safeDrawingPadding()
            .clickable(onClick = onDismiss)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        SketchyCard(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
                .clickable(enabled = false, onClick = {}),
            containerColor = ParchmentCream,
            cornerRadius = 20.dp,
            shadowOffset = 5.dp,
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ACHIEVEMENTS",
                            style = MaterialTheme.typography.titleLarge.copy(color = InkBlack, fontWeight = FontWeight.Bold),
                        )
                        Text(
                            text = "$doneCount/${Achievements.all.size} claimed",
                            style = MaterialTheme.typography.labelMedium.copy(color = InkCharcoal, fontWeight = FontWeight.Bold),
                        )
                    }
                    CurrencyPill(
                        valueText = "%,d".format(profile.yarn),
                        iconContent = { YarnIcon() },
                    )
                    Spacer(Modifier.width(8.dp))
                    SketchyCloseButton(onClick = onDismiss)
                }

                Spacer(Modifier.height(8.dp))

                Button(
                    onClick = { onClaim(claimable.map { it.id }) },
                    enabled = claimable.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth().height(44.dp).testTag("claim_all_achievements"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldCompleted,
                        contentColor = InkBlack,
                        disabledContainerColor = ParchmentWarm,
                        disabledContentColor = InkCharcoal,
                    ),
                    border = BorderStroke(2.dp, InkBlack),
                ) {
                    Text(
                        text = if (claimable.isEmpty()) "Nothing to claim yet" else "Claim all (+${claimable.sumOf { it.rewardYarn }} yarn)",
                        fontWeight = FontWeight.Bold,
                    )
                }

                Spacer(Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(sorted, key = { it.id }) { def ->
                        AchievementRow(def, profile, onClaim = { onClaim(listOf(def.id)) })
                    }
                }
            }
        }
    }
}

@Composable
private fun AchievementRow(
    def: AchievementDef,
    profile: PlayerProfile,
    onClaim: () -> Unit,
) {
    val progress = def.progress(profile).coerceAtMost(def.goal)
    val claimed = Achievements.isClaimed(profile, def)
    val ready = Achievements.isClaimable(profile, def)
    val fraction = (progress.toFloat() / def.goal.coerceAtLeast(1)).coerceIn(0f, 1f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                when {
                    ready -> GoldCompleted.copy(alpha = 0.30f)
                    claimed -> MintRibbonActive.copy(alpha = 0.45f)
                    else -> ParchmentWarm
                },
            )
            .border(BorderStroke(2.dp, InkBlack), RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = def.name,
                style = MaterialTheme.typography.labelLarge.copy(color = InkBlack, fontWeight = FontWeight.Bold, fontSize = 14.sp),
            )
            Text(
                text = def.description,
                style = MaterialTheme.typography.bodySmall.copy(color = InkCharcoal),
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFD9CFBC))
                        .border(1.5.dp, InkBlack, RoundedCornerShape(50)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction)
                            .height(10.dp)
                            .background(if (claimed || ready) GoldCompleted else MintProgressFill),
                    )
                }
                Text(
                    text = "$progress/${def.goal}",
                    style = MaterialTheme.typography.labelSmall.copy(color = InkBlack, fontWeight = FontWeight.Bold, fontSize = 11.sp),
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "+${def.rewardYarn}",
                    style = MaterialTheme.typography.labelLarge.copy(color = InkBlack, fontWeight = FontWeight.Bold),
                )
                YarnIcon()
            }
            when {
                claimed -> Text(
                    text = "Claimed",
                    style = MaterialTheme.typography.labelSmall.copy(color = InkCharcoal, fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center,
                )
                ready -> Button(
                    onClick = onClaim,
                    modifier = Modifier.height(34.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldCompleted, contentColor = InkBlack),
                    border = BorderStroke(2.dp, InkBlack),
                ) {
                    Text("Claim", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                else -> Text(
                    text = "Locked",
                    style = MaterialTheme.typography.labelSmall.copy(color = InkCharcoal, fontSize = 11.sp),
                )
            }
        }
    }
}
