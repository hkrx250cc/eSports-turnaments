package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.TeamFormat
import com.example.data.model.Tournament
import com.example.data.model.TournamentMode
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.CrimsonPulse
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun JoinSuccessCelebrationDialog(
    tournament: Tournament,
    onViewDetails: () -> Unit,
    onDismiss: () -> Unit
) {
    val scaleAnim = remember { Animatable(0.4f) }
    val alphaAnim = remember { Animatable(0f) }

    LaunchedEffect(tournament.id) {
        scaleAnim.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
        alphaAnim.animateTo(1f, animationSpec = tween(260, easing = FastOutSlowInEasing))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonCard,
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.scale(scaleAnim.value)
                ) {
                    HkrGoldCoin3D(sizeDp = 54, animateSpin = true)
                    Spacer(modifier = Modifier.width(10.dp))
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Join Successful",
                        tint = EmeraldLive,
                        modifier = Modifier.size(44.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                GamingSticker(
                    text = "SLOT CONFIRMED • BOOYAH!",
                    accentColor = EmeraldLive,
                    containerColor = EmeraldContainer
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "JOIN SUCCESSFUL!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = RadiantGold,
                    textAlign = TextAlign.Center
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = tournament.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "${tournament.gameName} • ${TournamentMode.fromRaw(tournament.mode).label} (${TeamFormat.fromRaw(tournament.teamFormat).label})",
                    style = MaterialTheme.typography.bodySmall,
                    color = ChampionshipGold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CarbonElevated,
                    border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Match Time: ${tournament.matchTime}", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        Text(
                            text = if (tournament.entryFee == 0L) "Entry: FREE MATCH" else "Entry Deducted: ${tournament.entryFee} HKR FF Coins",
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldLive
                        )
                        Text("Prize Pool: ${tournament.prizePool} HKR FF Coins", style = MaterialTheme.typography.bodySmall, color = RadiantGold)
                        if (tournament.roomId.isNotBlank() && tournament.roomPassword.isNotBlank()) {
                            Text("Room ID: ${tournament.roomId} • Pass: ${tournament.roomPassword}", style = MaterialTheme.typography.labelMedium, color = EmeraldLive)
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = ChampionshipGold, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Push alert enabled for Room ID & Password.", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = GoldContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = CrimsonPulse, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "NO PC PLAYER • NO HACKER • 100% SAFE",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrimsonPulse
                        )
                    }
                }
            }
        },
        confirmButton = {
            GoldPrimaryButton(text = "MATCH DETAILS", onClick = onViewDetails, testTag = "join_success_details_btn")
        },
        dismissButton = {
            GoldOutlineButton(text = "DONE", onClick = onDismiss)
        }
    )
}
