package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.model.AppSettings
import com.example.data.model.FairPlayReport
import com.example.data.model.ReferralRecord
import com.example.data.model.UserProfile
import com.example.data.model.WalletTransaction
import com.example.data.model.WithdrawalRequest
import com.example.ui.components.CrimsonActionButton
import com.example.ui.components.EsportsCard
import com.example.ui.components.GoldOutlineButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusChip
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonPulse
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AdminFinanceTab(
    transactions: List<WalletTransaction>,
    withdrawals: List<WithdrawalRequest>,
    referrals: List<ReferralRecord>,
    onReviewDeposit: (WalletTransaction, Boolean) -> Unit,
    onReviewWithdrawal: (WithdrawalRequest, Boolean, String) -> Unit,
    onReviewReferral: (ReferralRecord, Boolean, String) -> Unit
) {
    val pendingDeposits = transactions.filter { it.type == "DEPOSIT" && it.status == "PENDING_VERIFICATION" }
    val pendingWithdrawals = withdrawals.filter { it.status == "PENDING" }
    val pendingReferrals = referrals.filter { it.status == "PENDING" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(title = "PENDING PAYMENT VERIFICATIONS", subtitle = "${pendingDeposits.size} deposit(s) awaiting approval")
        }
        items(pendingDeposits, key = { "dep_${it.id}" }) { tx ->
            EsportsCard(highlightGold = true) {
                Text("${tx.amount} HKR FF Coins (₹${tx.amount}) • ${tx.paymentMethod}", style = MaterialTheme.typography.titleSmall, color = RadiantGold)
                Text("User: ${tx.userId}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Text("Ref: ${tx.paymentReference}", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GoldPrimaryButton(text = "APPROVE PAYMENT", onClick = { onReviewDeposit(tx, true) }, modifier = Modifier.weight(1f))
                    CrimsonActionButton(text = "REJECT", onClick = { onReviewDeposit(tx, false) }, modifier = Modifier.weight(1f))
                }
            }
        }

        item {
            SectionHeader(title = "PENDING WITHDRAWALS", subtitle = "${pendingWithdrawals.size} request(s)")
        }
        items(pendingWithdrawals, key = { "wd_${it.id}" }) { w ->
            var note by remember(w.id) { mutableStateOf("") }
            EsportsCard(highlightRed = true) {
                Text("${w.playerName} • ${w.coins} HKR FF Coins (₹${w.coins})", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Text("${w.paymentMethod}: ${w.paymentDetails}", style = MaterialTheme.typography.bodySmall, color = ChampionshipGold)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Admin Payout Ref / Note") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GoldPrimaryButton(text = "APPROVE", onClick = { onReviewWithdrawal(w, true, note) }, modifier = Modifier.weight(1f))
                    CrimsonActionButton(text = "REJECT & REFUND", onClick = { onReviewWithdrawal(w, false, note) }, modifier = Modifier.weight(1f))
                }
            }
        }

        item {
            SectionHeader(title = "REFERRAL MANAGEMENT", subtitle = "${pendingReferrals.size} pending anti-fraud check")
        }
        items(pendingReferrals, key = { "ref_${it.id}" }) { r ->
            EsportsCard {
                Text("${r.referredName} used ${r.referralCode} (+10 HKR FF Coins)", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Text("Referrer: ${r.referrerUid}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GoldPrimaryButton(text = "APPROVE (+10)", onClick = { onReviewReferral(r, true, "VERIFIED_DEVICE_UNIQUE") }, modifier = Modifier.weight(1f))
                    CrimsonActionButton(text = "REJECT FRAUD", onClick = { onReviewReferral(r, false, "DUPLICATE_DEVICE_FLAG") }, modifier = Modifier.weight(1f))
                }
            }
        }

        item {
            SectionHeader(title = "ALL TRANSACTIONS", subtitle = "${transactions.size} total ledger entries")
        }
        items(transactions.take(30), key = { "alltx_${it.id}" }) { tx ->
            EsportsCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tx.description, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        Text("${tx.userId} • ${tx.type}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    StatusChip(text = "${tx.amount} • ${tx.status}", containerColor = CarbonElevated, contentColor = RadiantGold)
                }
            }
        }
    }
}

@Composable
fun AdminPlayersTab(
    users: List<UserProfile>,
    reports: List<FairPlayReport>,
    onToggleBlock: (String, Boolean) -> Unit,
    onAdjustCoins: (String, Long, Boolean, String) -> Unit,
    onUpdateReport: (String, String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(title = "PLAYER DIRECTORY & COINS", subtitle = "${users.size} registered mobile players")
        }
        items(users, key = { it.userId }) { u ->
            var coinAmount by remember(u.userId) { mutableStateOf("50") }
            EsportsCard(highlightRed = u.blocked) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${u.displayName} (${u.inGameName.ifBlank { "No IGN" }})", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text(u.email, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Text("Matches: ${u.matchesPlayed} • Kills: ${u.totalKills} • Wins: ${u.totalWins}", style = MaterialTheme.typography.labelSmall, color = ChampionshipGold)
                    }
                    StatusChip(
                        text = if (u.blocked) "BLOCKED" else "ACTIVE",
                        containerColor = if (u.blocked) CrimsonContainer else EmeraldContainer,
                        contentColor = if (u.blocked) CrimsonPulse else EmeraldLive
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = coinAmount,
                        onValueChange = { coinAmount = it.filter { c -> c.isDigit() } },
                        label = { Text("HKR") },
                        singleLine = true,
                        modifier = Modifier.width(96.dp)
                    )
                    GoldPrimaryButton(
                        text = "+ADD",
                        onClick = { onAdjustCoins(u.userId, coinAmount.toLongOrNull() ?: 0L, true, "Admin adjustment") },
                        modifier = Modifier.weight(1f)
                    )
                    GoldOutlineButton(
                        text = "-DEDUCT",
                        onClick = { onAdjustCoins(u.userId, coinAmount.toLongOrNull() ?: 0L, false, "Admin deduction") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                CrimsonActionButton(
                    text = if (u.blocked) "UNBLOCK USER" else "BLOCK USER",
                    onClick = { onToggleBlock(u.userId, !u.blocked) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            SectionHeader(title = "FAIR PLAY REPORTS", subtitle = "${reports.size} report(s)")
        }
        items(reports, key = { it.id }) { rep ->
            EsportsCard {
                Text("Suspect: ${rep.reportedPlayerUid} • ${rep.reason}", style = MaterialTheme.typography.titleSmall, color = CrimsonPulse)
                Text(rep.details, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GoldOutlineButton(text = "REVIEWED", onClick = { onUpdateReport(rep.id, "REVIEWED") }, modifier = Modifier.weight(1f))
                    CrimsonActionButton(text = "ACTION TAKEN", onClick = { onUpdateReport(rep.id, "ACTION_TAKEN") }, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun AdminBroadcastAndApkTab(
    appSettings: AppSettings,
    apkUploadProgress: Int?,
    uploadedApkUrl: String?,
    onSendNotification: (String, String, String) -> Unit,
    onUploadApk: (android.net.Uri, String) -> Unit,
    onSaveSettings: (String, Long, String, String, String, String, Boolean) -> Unit
) {
    var notifTitle by remember { mutableStateOf("") }
    var notifBody by remember { mutableStateOf("") }
    var notifCategory by remember { mutableStateOf("ANNOUNCEMENT") }

    var apkVersion by remember(appSettings.latestApkVersion) { mutableStateOf(appSettings.latestApkVersion) }
    var versionCode by remember(appSettings.latestVersionCode) { mutableStateOf(appSettings.latestVersionCode.toString()) }
    var apkUrl by remember(appSettings.apkDownloadUrl) { mutableStateOf(appSettings.apkDownloadUrl) }
    var releaseNotes by remember(appSettings.releaseNotes) { mutableStateOf(appSettings.releaseNotes) }
    var upiId by remember(appSettings.upiId) { mutableStateOf(appSettings.upiId) }
    var merchantName by remember(appSettings.upiMerchantName) { mutableStateOf(appSettings.upiMerchantName) }
    var paidEnabled by remember(appSettings.paidContestsEnabled) { mutableStateOf(appSettings.paidContestsEnabled) }

    LaunchedEffect(uploadedApkUrl) {
        if (!uploadedApkUrl.isNullOrBlank()) {
            apkUrl = uploadedApkUrl
        }
    }

    val apkPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onUploadApk(uri, apkVersion.ifBlank { "1.0.0" })
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EsportsCard(highlightGold = true) {
                Text("SEND PUSH NOTIFICATION", style = MaterialTheme.typography.titleMedium, color = ChampionshipGold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("ANNOUNCEMENT", "ROOM_UPDATE", "REMINDER", "APP_UPDATE").forEach { cat ->
                        FilterChip(selected = notifCategory == cat, onClick = { notifCategory = cat }, label = { Text(cat) })
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = notifTitle, onValueChange = { notifTitle = it }, label = { Text("Notification Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = notifBody, onValueChange = { notifBody = it }, label = { Text("Message Body") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(10.dp))
                GoldPrimaryButton(
                    text = "SEND TO ALL PLAYERS",
                    icon = Icons.Filled.Notifications,
                    enabled = notifTitle.trim().length >= 2 && notifBody.trim().length >= 2,
                    onClick = {
                        onSendNotification(notifTitle, notifBody, notifCategory)
                        notifTitle = ""
                        notifBody = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            EsportsCard(highlightRed = true) {
                Text("OFFICIAL APK RELEASE & SETTINGS", style = MaterialTheme.typography.titleMedium, color = CrimsonPulse)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = apkVersion, onValueChange = { apkVersion = it }, label = { Text("APK Version") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = versionCode, onValueChange = { versionCode = it.filter { c -> c.isDigit() } }, label = { Text("Version Code") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                GoldOutlineButton(
                    text = "UPLOAD NEW APK TO FIREBASE STORAGE",
                    onClick = { apkPicker.launch(arrayOf("application/vnd.android.package-archive", "*/*")) },
                    modifier = Modifier.fillMaxWidth()
                )
                if (apkUploadProgress != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(progress = { apkUploadProgress / 100f }, modifier = Modifier.fillMaxWidth(), color = ChampionshipGold)
                    Text("Uploading APK: $apkUploadProgress%", style = MaterialTheme.typography.labelSmall, color = RadiantGold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = apkUrl, onValueChange = { apkUrl = it }, label = { Text("Official HTTPS APK Download URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = releaseNotes, onValueChange = { releaseNotes = it }, label = { Text("Release Notes") }, maxLines = 2, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = upiId, onValueChange = { upiId = it }, label = { Text("Official Merchant UPI ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = merchantName, onValueChange = { merchantName = it }, label = { Text("Merchant Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Activate Paid Contests & Withdrawals", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text(
                            "Enable only after Indian legal, platform & payment-webhook compliance review.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AmberWarning
                        )
                    }
                    Switch(checked = paidEnabled, onCheckedChange = { paidEnabled = it })
                }
                Spacer(modifier = Modifier.height(10.dp))
                CrimsonActionButton(
                    text = "SAVE SETTINGS & PUBLISH APK",
                    icon = Icons.Filled.CloudUpload,
                    onClick = {
                        onSaveSettings(
                            apkVersion,
                            versionCode.toLongOrNull() ?: 1L,
                            apkUrl,
                            releaseNotes,
                            upiId,
                            merchantName,
                            paidEnabled
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
