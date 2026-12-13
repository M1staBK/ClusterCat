package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.CatCatalog
import com.example.game.PlayerProfile
import com.example.ui.components.YarnIcon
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

@Composable
fun DailyRewardsDialog(
    profile: PlayerProfile,
    canClaim: Boolean,
    onClaim: () -> Unit,
    onDismiss: () -> Unit,
) {
    BackHandler { onDismiss() }
    val activeDayNumber = if (canClaim) ((profile.dailyStreak) % 7) + 1 else (((profile.dailyStreak - 1).coerceAtLeast(0)) % 7) + 1

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .clickable(onClick = onDismiss)
            .padding(18.dp),
        contentAlignment = Alignment.Center,
    ) {
        SketchyCard(
            modifier = Modifier
                .widthIn(max = 460.dp)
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
                    Text(
                        text = stringResource(R.string.daily_rewards_title),
                        style = MaterialTheme.typography.headlineMedium.copy(color = InkBlack, fontWeight = FontWeight.Bold),
                    )
                    SketchyCloseButton(onClick = onDismiss)
                }

                Text(
                    text = "Current Streak: ${profile.dailyStreak} days • Come back daily for bonus Yarn!",
                    style = MaterialTheme.typography.bodyMedium.copy(color = InkCharcoal),
                    textAlign = TextAlign.Center,
                )

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(CatCatalog.dailyRewards, key = { it.day }) { reward ->
                        val isCurrent = reward.day == activeDayNumber
                        val isPast = reward.day < activeDayNumber || (reward.day == activeDayNumber && !canClaim)
                        val bg = when {
                            isCurrent && canClaim -> MintRibbonActive
                            isPast -> GoldCompleted.copy(alpha = 0.35f)
                            else -> ParchmentWarm
                        }

                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(bg)
                                .border(2.dp, InkBlack, RoundedCornerShape(12.dp))
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = reward.label,
                                style = MaterialTheme.typography.labelLarge.copy(color = InkBlack, fontWeight = FontWeight.Bold),
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                WhiskerFeatherIcon()
                                Text("+${reward.whiskers}", style = MaterialTheme.typography.labelSmall.copy(color = InkBlack))
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                YarnIcon()
                                Text("+${reward.yarn}", style = MaterialTheme.typography.labelSmall.copy(color = InkBlack))
                            }
                            if (reward.grantsMysteryEgg) {
                                Text(
                                    text = "+Epic Egg!",
                                    style = MaterialTheme.typography.labelSmall.copy(color = InkBlack, fontWeight = FontWeight.Bold),
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = onClaim,
                    enabled = canClaim,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("claim_daily_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (canClaim) GoldCompleted else ParchmentWarm,
                        contentColor = InkBlack,
                    ),
                    border = BorderStroke(2.5.dp, InkBlack),
                ) {
                    Text(
                        text = if (canClaim) "CLAIM TODAY'S TREATS!" else "ALREADY CLAIMED TODAY",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
    }
}
