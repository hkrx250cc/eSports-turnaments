package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.BuildConfig
import com.example.R
import com.example.data.model.AppSettings
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.ui.components.CrimsonActionButton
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
import com.example.util.ApkDownloadState
import com.example.util.FeedbackSettings

@Composable
fun ProfileScreen(
    userProfileState: UiState<UserProfile?>,
    isEmailVerified: Boolean,
    isAdmin: Boolean,
    appSettings: AppSettings,
    apkDownloadState: ApkDownloadState,
    feedbackSettings: FeedbackSettings,
    onSetVibration: (Boolean) -> Unit,
    onSetSound: (Boolean) -> Unit,
    onSaveProfile: (String, String, String) -> Unit,
    onOpenAdminPanel: () -> Unit,
    onDownloadApk: () -> Unit,
    onOpenDownloads: () -> Unit,
    onSignOut: () -> Unit,
    onCopyFeedback: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val profile = (userProfileState as? UiState.Success)?.data

    var displayName by remember { mutableStateOf("") }
    var inGameName by remember { mutableStateOf("") }
    var inGameUid by remember { mutableStateOf("") }

    LaunchedEffect(profile?.userId, profile?.displayName, profile?.inGameName, profile?.inGameUid) {
        if (profile != null) {
            displayName = profile.displayName
            inGameName = profile.inGameName
            inGameUid = profile.inGameUid
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader(title = "PLAYER PROFILE", subtitle = "Verified Google & Mobile Account")
        }

        // Player Identity Card
        item {
            EsportsCard(highlightGold = true) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    if (!profile?.photoUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = profile?.photoUrl,
                            contentDescription = "Player avatar",
                            contentScale = ContentScale.Crop,
                            placeholder = painterResource(id = R.drawable.img_user_brand_logo),
                            error = painterResource(id = R.drawable.img_user_brand_logo),
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .border(2.dp, ChampionshipGold, CircleShape)
                        )
                    } else {
                        Icon(
                            Icons.Filled.Person,
                            contentDescription = "Player avatar",
                            tint = ChampionshipGold,
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(CarbonElevated)
                                .padding(14.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile?.displayName ?: "Esports Player",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = profile?.email.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusChip(
                                text = "REF: ${profile?.referralCode.orEmpty()}",
                                containerColor = GoldContainer,
                                contentColor = RadiantGold
                            )
                            if (profile?.blocked == true) {
                                StatusChip(
                                    text = "BLOCKED",
                                    containerColor = CrimsonContainer,
                                    contentColor = CrimsonPulse
                                )
                            } else {
                                StatusChip(
                                    text = if (isEmailVerified) "ACCOUNT VERIFIED" else "PENDING VERIFY",
                                    containerColor = if (isEmailVerified) EmeraldContainer else GoldContainer,
                                    contentColor = if (isEmailVerified) EmeraldLive else RadiantGold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "UID: ${profile?.userId.orEmpty()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {
                        val uid = profile?.userId.orEmpty()
                        if (uid.isNotBlank()) {
                            clipboard.setText(AnnotatedString(uid))
                            onCopyFeedback("User ID copied")
                        }
                    }) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = "Copy UID", tint = ChampionshipGold, modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatBox("MATCHES", "${profile?.matchesPlayed ?: 0}")
                    StatBox("KILLS", "${profile?.totalKills ?: 0}")
                    StatBox("WINS", "${profile?.totalWins ?: 0}")
                }
            }
        }

        // Authorized Admin Panel Access
        if (isAdmin) {
            item {
                EsportsCard(highlightRed = true) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = CrimsonPulse)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("AUTHORIZED SUPER ADMIN", style = MaterialTheme.typography.titleMedium, color = CrimsonPulse)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Server-verified role active. Manage tournaments, Room IDs, kill verification, withdrawals, referrals & APK releases.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    CrimsonActionButton(
                        text = "OPEN ADMIN PANEL",
                        onClick = onOpenAdminPanel,
                        icon = Icons.Filled.AdminPanelSettings,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "open_admin_panel_button"
                    )
                }
            }
        }

        // Edit In-Game Details
        item {
            EsportsCard {
                Text("PLAYER & GAME IDENTITY", style = MaterialTheme.typography.titleMedium, color = ChampionshipGold)
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = inGameName,
                    onValueChange = { inGameName = it },
                    label = { Text("In-Game Name (IGN)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = inGameUid,
                    onValueChange = { inGameUid = it },
                    label = { Text("In-Game UID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                GoldPrimaryButton(
                    text = "SAVE PLAYER DETAILS",
                    onClick = { onSaveProfile(displayName, inGameName, inGameUid) },
                    enabled = displayName.trim().isNotEmpty(),
                    icon = Icons.Filled.Save,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "save_profile_button"
                )
            }
        }

        // Account Verification & Haptics / Sound Controls
        item {
            EsportsCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = EmeraldLive)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("ACCOUNT VERIFICATION & FEEDBACK", style = MaterialTheme.typography.titleMedium, color = ChampionshipGold)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Google Account: ${if (isEmailVerified) "Verified" else "Unverified"} • Platform: Android Mobile Only (No PC)",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Vibration, contentDescription = null, tint = ChampionshipGold, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Match & Alert Vibration", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text("Join match, room ID, match start & reward alerts", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                    Switch(
                        checked = feedbackSettings.vibrationEnabled,
                        onCheckedChange = onSetVibration,
                        modifier = Modifier.testTag("vibration_toggle_switch")
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.VolumeUp, contentDescription = null, tint = CrimsonPulse, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Gaming Sound Effects", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text("Optional confirmation & HKR FF Coin chimes", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                    Switch(
                        checked = feedbackSettings.soundEnabled,
                        onCheckedChange = onSetSound,
                        modifier = Modifier.testTag("sound_toggle_switch")
                    )
                }
            }
        }

        // Official APK Download Section
        item {
            EsportsCard {
                Text("OFFICIAL ANDROID APK", style = MaterialTheme.typography.titleMedium, color = ChampionshipGold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Installed: v${BuildConfig.VERSION_NAME} • Latest: v${appSettings.latestApkVersion}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                when (apkDownloadState) {
                    is ApkDownloadState.Downloading -> {
                        LinearProgressIndicator(
                            progress = { apkDownloadState.progressPercent / 100f },
                            modifier = Modifier.fillMaxWidth(),
                            color = ChampionshipGold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Downloading ${apkDownloadState.progressPercent}%...", style = MaterialTheme.typography.labelSmall, color = RadiantGold)
                    }
                    is ApkDownloadState.Completed -> {
                        GoldPrimaryButton(
                            text = "OPEN DOWNLOADED APK",
                            onClick = onOpenDownloads,
                            icon = Icons.Filled.Download,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    else -> {
                        GoldOutlineButton(
                            text = "DOWNLOAD OFFICIAL APK (v${appSettings.latestApkVersion})",
                            onClick = onDownloadApk,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "profile_download_apk_button"
                        )
                    }
                }
            }
        }

        // Sign Out
        item {
            GoldOutlineButton(
                text = "SIGN OUT",
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth(),
                testTag = "sign_out_button"
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StatBox(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineMedium, color = RadiantGold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}
