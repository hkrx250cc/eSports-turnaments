package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.example.data.model.FairPlayReport
import com.example.data.model.ReferralRecord
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.ui.components.EmptyArenaState
import com.example.ui.components.EsportsCard
import com.example.ui.components.GoldOutlineButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusChip
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonPulse
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun RewardsScreen(
    userProfileState: UiState<UserProfile?>,
    referralsState: UiState<List<ReferralRecord>>,
    reportsState: UiState<List<FairPlayReport>>,
    onClaimReferral: (String, String) -> Unit,
    onSubmitReport: (String, String, String, String) -> Unit,
    onCopyFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val profile = (userProfileState as? UiState.Success)?.data
    val referrals = (referralsState as? UiState.Success)?.data.orEmpty()
    val reports = (reportsState as? UiState.Success)?.data.orEmpty()

    var referralInput by remember { mutableStateOf("") }
    var showReportDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader(
                title = "REFERRAL DASHBOARD & FAIR PLAY",
                subtitle = "Earn 10 Free HKR FF Coins • Anti-Fraud & Mobile Integrity"
            )
        }

        // Referral Dashboard Summary
        item {
            val approvedCount = referrals.count { it.status == "APPROVED" }
            val pendingCount = referrals.count { it.status == "PENDING" }
            val earnedCoins = referrals.filter { it.status == "APPROVED" }.sumOf { it.bonusCoins }
            EsportsCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text("${referrals.size}", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Text("INVITED", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text("$approvedCount", style = MaterialTheme.typography.titleLarge, color = EmeraldLive)
                        Text("APPROVED", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text("$pendingCount", style = MaterialTheme.typography.titleLarge, color = RadiantGold)
                        Text("PENDING", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text("$earnedCoins", style = MaterialTheme.typography.titleLarge, color = ChampionshipGold)
                        Text("HKR EARNED", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
            }
        }

        // Referral Code Card
        item {
            val myCode = profile?.referralCode.orEmpty()
            EsportsCard(highlightGold = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = ChampionshipGold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("REFER & EARN 10 HKR FF COINS", style = MaterialTheme.typography.titleLarge, color = ChampionshipGold)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Share your unique referral code. After eligible registration & duplicate-account anti-fraud check, both accounts receive 10 Free HKR FF Coins.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ObsidianVoid,
                    border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("YOUR REFERRAL CODE", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Text(
                                text = myCode.ifBlank { "GENERATING..." },
                                style = MaterialTheme.typography.headlineMedium,
                                color = RadiantGold
                            )
                        }
                        Row {
                            IconButton(
                                onClick = {
                                    if (myCode.isNotBlank()) {
                                        clipboard.setText(AnnotatedString(myCode))
                                        onCopyFeedback("Referral code $myCode copied")
                                    }
                                }
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy code", tint = ChampionshipGold)
                            }
                            IconButton(
                                onClick = {
                                    if (myCode.isNotBlank()) {
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(
                                                Intent.EXTRA_TEXT,
                                                "Join Free Fire Tournament (Mobile Only)! Use my referral code $myCode to claim 10 Free HKR FF Coins!"
                                            )
                                        }
                                        context.startActivity(Intent.createChooser(shareIntent, "Share Referral Code"))
                                    }
                                }
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = "Share code", tint = CrimsonPulse)
                            }
                        }
                    }
                }
            }
        }

        // Enter Referral Code (for new users)
        item {
            EsportsCard {
                Text("ENTER A FRIEND'S REFERRAL CODE", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                if (profile?.referredBy?.isNotBlank() == true) {
                    StatusChip(
                        text = if (profile.referralClaimed) {
                            "REFERRED BY ${profile.referredBy} • 10 HKR COINS CREDITED"
                        } else {
                            "SUBMITTED ${profile.referredBy} • ANTI-FRAUD CHECK PENDING"
                        },
                        containerColor = if (profile.referralClaimed) EmeraldContainer else GoldContainer,
                        contentColor = if (profile.referralClaimed) EmeraldLive else RadiantGold
                    )
                } else {
                    OutlinedTextField(
                        value = referralInput,
                        onValueChange = { referralInput = it.uppercase() },
                        label = { Text("Referral Code (e.g. ES7K92AB)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("referral_code_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    GoldPrimaryButton(
                        text = "CLAIM 10 FREE HKR FF COINS",
                        enabled = referralInput.trim().length >= 4,
                        onClick = {
                            onClaimReferral(referralInput, profile?.displayName ?: "Player")
                            referralInput = ""
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "claim_referral_button"
                    )
                }
            }
        }

        // Referral History
        item {
            SectionHeader(title = "REFERRAL HISTORY", subtitle = "${referrals.size} invited player(s)")
        }
        if (referrals.isEmpty()) {
            item {
                EmptyArenaState(
                    icon = Icons.Filled.CardGiftcard,
                    title = "No Referrals Yet",
                    subtitle = "Invite mobile squadmates with your code to earn 10 Bonus Coins each."
                )
            }
        } else {
            items(referrals, key = { it.id }) { r ->
                EsportsCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(r.referredName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text("Code: ${r.referralCode} • +${r.bonusCoins} Coins", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            if (r.antiFraudFlag.isNotBlank()) {
                                Text("Anti-Fraud: ${r.antiFraudFlag}", style = MaterialTheme.typography.labelSmall, color = ChampionshipGold)
                            }
                        }
                        StatusChip(
                            text = r.status,
                            containerColor = when (r.status) {
                                "APPROVED" -> EmeraldContainer
                                "REJECTED" -> CrimsonContainer
                                else -> GoldContainer
                            },
                            contentColor = when (r.status) {
                                "APPROVED" -> EmeraldLive
                                "REJECTED" -> CrimsonPulse
                                else -> RadiantGold
                            }
                        )
                    }
                }
            }
        }

        // Fair Play System
        item {
            SectionHeader(title = "FAIR PLAY SYSTEM", subtitle = "Zero-tolerance mobile integrity rules")
            Spacer(modifier = Modifier.height(8.dp))
            EsportsCard(highlightRed = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Security, contentDescription = null, tint = CrimsonPulse)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("OFFICIAL TOURNAMENT RULES", style = MaterialTheme.typography.titleMedium, color = CrimsonPulse)
                }
                Spacer(modifier = Modifier.height(8.dp))
                val rules = listOf(
                    "NO HACK: Any aimbot, wallhack, script, or modified APK results in permanent ban.",
                    "NO CHEAT: Teaming in solo/1v1 or exploiting map glitches voids all rewards.",
                    "MOBILE PLAYERS ONLY: Android mobile phones only. No PC or emulator players allowed.",
                    "ADMIN VERIFICATION: All kills, CS Body Shots payouts, and match winners are admin-verified."
                )
                rules.forEach { rule ->
                    Text("• $rule", style = MaterialTheme.typography.bodySmall, color = TextSecondary, modifier = Modifier.padding(vertical = 2.dp))
                }
                Spacer(modifier = Modifier.height(12.dp))
                GoldOutlineButton(
                    text = "REPORT SUSPECT PLAYER",
                    onClick = { showReportDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "open_report_player_button"
                )
            }
        }

        if (reports.isNotEmpty()) {
            item {
                SectionHeader(title = "MY FAIR PLAY REPORTS", subtitle = "${reports.size} submitted")
            }
            items(reports, key = { it.id }) { rep ->
                EsportsCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Flag, contentDescription = null, tint = CrimsonPulse, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(rep.reportedPlayerUid, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            }
                            Text(rep.reason, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        StatusChip(
                            text = rep.status,
                            containerColor = CarbonElevated,
                            contentColor = ChampionshipGold
                        )
                    }
                }
            }
        }
    }

    if (showReportDialog) {
        ReportPlayerDialog(
            tournamentId = "GENERAL",
            tournamentTitle = "General Fair Play Violation",
            onDismiss = { showReportDialog = false },
            onSubmit = { suspect, reason, details ->
                onSubmitReport(suspect, "GENERAL", reason, details)
                showReportDialog = false
            }
        )
    }
}
