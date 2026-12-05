package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.BuildConfig
import com.example.R
import com.example.data.model.AppNotification
import com.example.data.model.AppSettings
import com.example.data.model.EntryType
import com.example.data.model.Tournament
import com.example.data.model.TournamentMode
import com.example.data.model.TournamentStatus
import com.example.data.model.TournamentWinner
import com.example.data.model.UiState
import com.example.data.model.Wallet
import com.example.ui.components.AnimatedGoldCoinBadge
import com.example.ui.components.CrimsonActionButton
import com.example.ui.components.EmptyArenaState
import com.example.ui.components.EsportsCard
import com.example.ui.components.FreeFireSafetyStickerBanner
import com.example.ui.components.GamingSticker
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.HkrGoldCoin3D
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusChip
import com.example.ui.components.TournamentCard
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonPulse
import com.example.ui.theme.DeepBronzeGold
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.RoyalDarkGreen
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.ApkDownloadState

@Composable
fun HomeScreen(
    tournamentsState: UiState<List<Tournament>>,
    walletState: UiState<Wallet?>,
    winnersState: UiState<List<TournamentWinner>>,
    notificationsState: UiState<List<AppNotification>>,
    joinedTournamentIds: Set<String>,
    appSettings: AppSettings,
    apkDownloadState: ApkDownloadState,
    onOpenNotifications: () -> Unit,
    onNavigateCategory: (TournamentMode?, EntryType?) -> Unit,
    onNavigateWallet: () -> Unit,
    onNavigateRewards: () -> Unit,
    onOpenTournament: (Tournament) -> Unit,
    onJoinTournament: (Tournament) -> Unit,
    onDownloadApk: () -> Unit,
    onOpenDownloads: () -> Unit
) {
    val totalCoins = (walletState as? UiState.Success)?.data?.totalCoins ?: 0L
    val notifCount = (notificationsState as? UiState.Success)?.data?.size ?: 0
    val allTournaments = (tournamentsState as? UiState.Success)?.data.orEmpty()
    val liveMatches = allTournaments.filter { it.status == TournamentStatus.LIVE.name }
    val upcomingMatches = allTournaments.filter { it.status == TournamentStatus.UPCOMING.name }
    val winners = (winnersState as? UiState.Success)?.data.orEmpty()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    AsyncImage(
                        model = R.drawable.img_user_brand_logo,
                        contentDescription = "Free Fire Tournament Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .border(1.8.dp, RadiantGold, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "FREE FIRE TOURNAMENT",
                            style = MaterialTheme.typography.titleMedium,
                            color = RadiantGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "PLAY • COMPETE • WIN",
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampionshipGold
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AnimatedGoldCoinBadge(
                        coins = totalCoins,
                        modifier = Modifier.testTag("home_wallet_badge"),
                        onClick = onNavigateWallet
                    )
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.testTag("notifications_bell_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (notifCount > 0) {
                                    Badge(containerColor = CrimsonPulse) {
                                        Text("$notifCount", color = TextPrimary)
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = "Notifications",
                                tint = ChampionshipGold
                            )
                        }
                    }
                }
            }
        }

        // Royal Eagle Hero Banner + Official APK Button
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.large)
                    .border(
                        width = 1.5.dp,
                        brush = Brush.horizontalGradient(listOf(DeepBronzeGold, RadiantGold, ChampionshipGold)),
                        shape = MaterialTheme.shapes.large
                    )
            ) {
                AsyncImage(
                    model = R.drawable.img_royal_eagle_hero_1796482301516,
                    contentDescription = "Royal Golden Eagle Championship Arena",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(214.dp)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.25f),
                                    RoyalDarkGreen.copy(alpha = 0.72f),
                                    ObsidianVoid.copy(alpha = 0.94f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .align(Alignment.BottomStart)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusChip(
                            text = "OFFICIAL APK v${appSettings.latestApkVersion}",
                            containerColor = GoldContainer,
                            contentColor = RadiantGold
                        )
                        if (appSettings.latestVersionCode > BuildConfig.VERSION_CODE) {
                            StatusChip(
                                text = "UPDATE AVAILABLE",
                                containerColor = CrimsonContainer,
                                contentColor = CrimsonPulse
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "COMPETE ON MOBILE. WIN REAL REWARDS.",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = appSettings.releaseNotes.ifBlank { "Verified room alerts • Mobile-only anti-cheat" },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    when (apkDownloadState) {
                        is ApkDownloadState.Downloading -> {
                            LinearProgressIndicator(
                                progress = { apkDownloadState.progressPercent / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = ChampionshipGold,
                                trackColor = CarbonElevated
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Downloading Official APK... ${apkDownloadState.progressPercent}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = RadiantGold
                            )
                        }
                        is ApkDownloadState.Completed -> {
                            GoldPrimaryButton(
                                text = "APK DOWNLOADED • OPEN DOWNLOADS",
                                onClick = onOpenDownloads,
                                icon = Icons.Filled.Download,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "open_downloaded_apk_button"
                            )
                        }
                        else -> {
                            CrimsonActionButton(
                                text = "DOWNLOAD APK (v${appSettings.latestApkVersion})",
                                onClick = onDownloadApk,
                                icon = Icons.Filled.Download,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "download_apk_button"
                            )
                        }
                    }
                }
            }
        }

        // Upgraded Free Fire Tournament Safety Shield & Gaming Stickers
        item {
            FreeFireSafetyStickerBanner()
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GamingSticker("ROYAL GOLDEN EAGLE", RadiantGold, GoldContainer, Icons.Filled.Whatshot)
                GamingSticker("10 COINS / KILL • 20 COINS WIN", RadiantGold, GoldContainer, Icons.Filled.EmojiEvents)
                GamingSticker("NO PC PLAYER", CrimsonPulse, CrimsonContainer, Icons.Filled.PhoneAndroid)
                GamingSticker("NO HACKER", CrimsonPulse, CrimsonContainer, Icons.Filled.Security)
                GamingSticker("100% SAFE", EmeraldLive, EmeraldContainer, Icons.Filled.GppGood)
                GamingSticker("HKR FF COINS (1 = ₹1)", RadiantGold, GoldContainer, Icons.Filled.VerifiedUser)
            }
        }

        // Tournament Categories (Full Map, CS Headshot, CS Body Shots, Free, Paid)
        item {
            SectionHeader(
                title = "ARENA MODES",
                subtitle = "Choose your battleground format"
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ModeBannerTile(
                    title = "FULL MAP\nTOURNAMENT",
                    subtitle = "Bermuda • Purgatory • Kalahari",
                    imageRes = R.drawable.img_full_map_logo,
                    accentColor = ChampionshipGold,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_full_map_card"),
                    onClick = { onNavigateCategory(TournamentMode.FULL_MAP, null) }
                )
                ModeBannerTile(
                    title = "CS\nHEADSHOT",
                    subtitle = "1v1 & 2v2 Precision",
                    imageRes = R.drawable.img_cs_headshot_logo,
                    accentColor = CrimsonPulse,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_cs_headshot_card"),
                    onClick = { onNavigateCategory(TournamentMode.CS_HEADSHOT, null) }
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .border(
                        width = 1.5.dp,
                        brush = Brush.horizontalGradient(listOf(CrimsonPulse, RadiantGold, CrimsonPulse)),
                        shape = MaterialTheme.shapes.medium
                    )
                    .testTag("home_cs_body_shots_card")
                    .clickable { onNavigateCategory(TournamentMode.CS_BODY_SHOTS, null) }
            ) {
                AsyncImage(
                    model = R.drawable.img_cs_body_shots_logo,
                    contentDescription = "CS Body Shots 1v1 Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.14f),
                                    Color.Black.copy(alpha = 0.42f),
                                    ObsidianVoid.copy(alpha = 0.92f)
                                )
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    StatusChip(
                        text = "ADMIN VERIFIED",
                        containerColor = CrimsonContainer,
                        contentColor = CrimsonPulse
                    )
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                ) {
                    Text(
                        text = "CS BODY SHOTS (1v1)",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "Per Kill: 10 HKR Coins  •  Win Bonus: 20 HKR Coins (3 kills + win = 50 Coins)",
                        style = MaterialTheme.typography.bodySmall,
                        color = RadiantGold
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                EsportsCard(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_free_tournaments_card"),
                    onClick = { onNavigateCategory(null, EntryType.FREE) }
                ) {
                    Text("FREE TOURNAMENTS", style = MaterialTheme.typography.titleSmall, color = EmeraldLive)
                    Text("Zero entry fee matches", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                EsportsCard(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_paid_tournaments_card"),
                    onClick = { onNavigateCategory(null, EntryType.PAID) }
                ) {
                    Text("PAID TOURNAMENTS", style = MaterialTheme.typography.titleSmall, color = ChampionshipGold)
                    Text("High-stakes prize pools", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        }

        // HKR FF Coins & Refer & Earn Quick Strip
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                EsportsCard(
                    highlightGold = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_wallet_card"),
                    onClick = onNavigateWallet
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("HKR FF COINS", style = MaterialTheme.typography.titleSmall, color = ChampionshipGold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("$totalCoins HKR (₹$totalCoins)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Add / Withdraw", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        HkrGoldCoin3D(sizeDp = 42, animateSpin = true)
                    }
                }
                EsportsCard(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_referral_card"),
                    onClick = onNavigateRewards
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = CrimsonPulse)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("REFER & EARN", style = MaterialTheme.typography.titleSmall, color = CrimsonPulse)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("+10 HKR Coins", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text("Invite mobile players", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        }

        // Live Matches
        item {
            SectionHeader(
                title = "LIVE MATCHES",
                subtitle = "${liveMatches.size} active arena(s)",
                actionLabel = "View All",
                onActionClick = { onNavigateCategory(null, null) }
            )
        }
        if (liveMatches.isEmpty()) {
            item {
                EmptyArenaState(
                    icon = Icons.Filled.SportsEsports,
                    title = "No Live Matches Right Now",
                    subtitle = "Check Upcoming Matches below or wait for Admin room announcements."
                )
            }
        } else {
            items(liveMatches.take(3), key = { "live_${it.id}" }) { tournament ->
                TournamentCard(
                    tournament = tournament,
                    isJoined = tournament.id in joinedTournamentIds,
                    onOpenDetails = { onOpenTournament(tournament) },
                    onJoinClick = { onJoinTournament(tournament) }
                )
            }
        }

        // Upcoming Matches
        item {
            SectionHeader(
                title = "UPCOMING MATCHES",
                subtitle = "${upcomingMatches.size} open for registration",
                actionLabel = "Explore",
                onActionClick = { onNavigateCategory(null, null) }
            )
        }
        if (upcomingMatches.isEmpty()) {
            item {
                EmptyArenaState(
                    icon = Icons.Filled.SportsEsports,
                    title = "No Upcoming Tournaments",
                    subtitle = "Admins can create or publish the official season from the Admin Panel."
                )
            }
        } else {
            items(upcomingMatches.take(4), key = { "up_${it.id}" }) { tournament ->
                TournamentCard(
                    tournament = tournament,
                    isJoined = tournament.id in joinedTournamentIds,
                    onOpenDetails = { onOpenTournament(tournament) },
                    onJoinClick = { onJoinTournament(tournament) }
                )
            }
        }

        // Recent Winners
        item {
            SectionHeader(
                title = "RECENT WINNERS",
                subtitle = "Admin-verified champions"
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (winners.isEmpty()) {
                EmptyArenaState(
                    icon = Icons.Filled.EmojiEvents,
                    title = "Hall of Champions Awaits",
                    subtitle = "Verified tournament winners appear here once matches conclude."
                )
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(winners.take(10), key = { it.id }) { winner ->
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = CarbonCard,
                            border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.55f)),
                            modifier = Modifier.width(210.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = RadiantGold, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = winner.winnerName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = RadiantGold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = winner.tournamentTitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${winner.kills} Kills • +${winner.prizeCoins} HKR FF Coins",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldLive
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeBannerTile(
    title: String,
    subtitle: String,
    imageRes: Int,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(164.dp)
            .clip(MaterialTheme.shapes.medium)
            .border(1.dp, accentColor.copy(alpha = 0.65f), MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = imageRes,
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.12f),
                            Color.Black.copy(alpha = 0.35f),
                            ObsidianVoid.copy(alpha = 0.90f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = accentColor)
        }
    }
}
