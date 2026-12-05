package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.integration.ResultIntegrationEngine
import com.example.data.model.EntryType
import com.example.data.model.MatchResult
import com.example.data.model.TeamFormat
import com.example.data.model.Tournament
import com.example.data.model.TournamentMode
import com.example.data.model.TournamentRegistration
import com.example.data.model.TournamentStatus
import com.example.data.model.UiState
import com.example.ui.components.EmptyArenaState
import com.example.ui.components.EsportsCard
import com.example.ui.components.FreeFireSafetyStickerBanner
import com.example.ui.components.GamingSticker
import com.example.ui.components.GoldOutlineButton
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
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun TournamentsScreen(
    tournamentsState: UiState<List<Tournament>>,
    registrationsState: UiState<List<TournamentRegistration>>,
    resultsState: UiState<List<MatchResult>>,
    initialModeFilter: TournamentMode?,
    initialEntryFilter: EntryType?,
    defaultInGameUid: String,
    defaultPlayerName: String,
    onJoinTournament: (Tournament, String, String) -> Unit,
    onSubmitMatchResult: (Tournament, String, String, Long, Boolean, String) -> Unit,
    onReportPlayer: (String, String, String, String) -> Unit,
    onCopyFeedback: (String) -> Unit
) {
    var topSection by remember { mutableIntStateOf(0) } // 0 = Tournaments, 1 = Leaderboard & Results
    var selectedMode by remember(initialModeFilter) { mutableStateOf(initialModeFilter) }
    var selectedEntry by remember(initialEntryFilter) { mutableStateOf(initialEntryFilter) }
    var selectedFormat by remember { mutableStateOf<TeamFormat?>(null) }

    var detailTournament by remember { mutableStateOf<Tournament?>(null) }
    var joinTarget by remember { mutableStateOf<Tournament?>(null) }
    var submitResultTarget by remember { mutableStateOf<Pair<Tournament, TournamentRegistration>?>(null) }
    var reportTargetTournament by remember { mutableStateOf<Tournament?>(null) }

    val tournaments = (tournamentsState as? UiState.Success)?.data.orEmpty()
    val registrations = (registrationsState as? UiState.Success)?.data.orEmpty()
    val results = (resultsState as? UiState.Success)?.data.orEmpty()
    val regMap = remember(registrations) { registrations.associateBy { it.tournamentId } }
    val resultByTournament = remember(results) { results.associateBy { it.tournamentId } }
    val leaderboard = remember(results) { ResultIntegrationEngine.buildLeaderboard(results) }

    val filtered = remember(tournaments, selectedMode, selectedEntry, selectedFormat) {
        tournaments.filter { t ->
            (selectedMode == null || t.mode == selectedMode?.name) &&
                (selectedEntry == null || t.entryType == selectedEntry?.name) &&
                (selectedFormat == null || t.teamFormat == selectedFormat?.name)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = if (topSection == 0) "TOURNAMENTS" else "LEADERBOARD & RESULTS",
                subtitle = if (topSection == 0) {
                    "Full Map • CS Headshot • CS Body Shots (No PC • 100% Safe)"
                } else {
                    "Verified Standings & Match Result History (HKR FF Coins)"
                }
            )
        }

        item {
            FreeFireSafetyStickerBanner()
        }

        // Top Segmented Switch
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                ArenaFilterChip(
                    label = "Tournaments (${filtered.size})",
                    selected = topSection == 0,
                    onClick = { topSection = 0 }
                )
                ArenaFilterChip(
                    label = "Leaderboard & Results (${results.size})",
                    selected = topSection == 1,
                    onClick = { topSection = 1 }
                )
            }
        }

        if (topSection == 0) {
            // Primary Mode Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ArenaFilterChip(
                        label = "All Modes",
                        selected = selectedMode == null,
                        onClick = { selectedMode = null; selectedFormat = null }
                    )
                    TournamentMode.entries.forEach { mode ->
                        ArenaFilterChip(
                            label = mode.label,
                            selected = selectedMode == mode,
                            onClick = {
                                selectedMode = mode
                                selectedFormat = null
                            }
                        )
                    }
                }
            }

            // Sub-Format & Entry Filters
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ArenaFilterChip(
                        label = "All Entry",
                        selected = selectedEntry == null,
                        onClick = { selectedEntry = null }
                    )
                    ArenaFilterChip(
                        label = "Free Entry",
                        selected = selectedEntry == EntryType.FREE,
                        onClick = { selectedEntry = if (selectedEntry == EntryType.FREE) null else EntryType.FREE }
                    )
                    ArenaFilterChip(
                        label = "Paid Entry",
                        selected = selectedEntry == EntryType.PAID,
                        onClick = { selectedEntry = if (selectedEntry == EntryType.PAID) null else EntryType.PAID }
                    )

                    val availableFormats = when (selectedMode) {
                        TournamentMode.FULL_MAP -> listOf(TeamFormat.SOLO, TeamFormat.DUO, TeamFormat.SQUAD)
                        TournamentMode.CS_HEADSHOT -> listOf(TeamFormat.ONE_V_ONE, TeamFormat.TWO_V_TWO)
                        TournamentMode.CS_BODY_SHOTS -> listOf(TeamFormat.ONE_V_ONE)
                        null -> TeamFormat.entries
                    }
                    availableFormats.forEach { fmt ->
                        ArenaFilterChip(
                            label = fmt.label,
                            selected = selectedFormat == fmt,
                            onClick = { selectedFormat = if (selectedFormat == fmt) null else fmt }
                        )
                    }
                }
            }

            // Full Map Official Artwork Banner when Full Map is selected
            if (selectedMode == TournamentMode.FULL_MAP) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(
                                width = 1.5.dp,
                                brush = Brush.horizontalGradient(listOf(DeepBronzeGold, RadiantGold, ChampionshipGold)),
                                shape = RoundedCornerShape(14.dp)
                            )
                    ) {
                        AsyncImage(
                            model = R.drawable.img_full_map_logo,
                            contentDescription = "Full Map Bermuda Purgatory Kalahari Banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.Black.copy(alpha = 0.15f),
                                            ObsidianVoid.copy(alpha = 0.88f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp)
                        ) {
                            StatusChip(
                                text = "BERMUDA • PURGATORY • KALAHARI",
                                containerColor = GoldContainer,
                                contentColor = RadiantGold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "FULL MAP BATTLE ROYALE",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = "Solo • Duo • Squad • Per Kill 10 Coins • Win 20 Coins",
                                style = MaterialTheme.typography.bodySmall,
                                color = ChampionshipGold
                            )
                        }
                    }
                }
            }

            // CS Headshot Official Artwork Banner when CS Headshot is selected
            if (selectedMode == TournamentMode.CS_HEADSHOT) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(
                                width = 1.5.dp,
                                brush = Brush.horizontalGradient(listOf(CrimsonPulse, RadiantGold, CrimsonPulse)),
                                shape = RoundedCornerShape(14.dp)
                            )
                    ) {
                        AsyncImage(
                            model = R.drawable.img_cs_headshot_logo,
                            contentDescription = "CS Headshot 1v1 and 2v2 Banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.Black.copy(alpha = 0.15f),
                                            ObsidianVoid.copy(alpha = 0.88f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp)
                        ) {
                            StatusChip(
                                text = "1v1 • 2v2 PRECISION DUEL",
                                containerColor = CrimsonContainer,
                                contentColor = CrimsonPulse
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "CS HEADSHOT ARENA",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = "1v1 & 2v2 • Per Kill 10 Coins • Win 20 Coins",
                                style = MaterialTheme.typography.bodySmall,
                                color = RadiantGold
                            )
                        }
                    }
                }
            }

            // CS Body Shots Official Artwork Banner + Payout Info when selected
            if (selectedMode == TournamentMode.CS_BODY_SHOTS) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(
                                width = 1.5.dp,
                                brush = Brush.horizontalGradient(listOf(CrimsonPulse, RadiantGold, CrimsonPulse)),
                                shape = RoundedCornerShape(14.dp)
                            )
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
                                            Color.Black.copy(alpha = 0.15f),
                                            ObsidianVoid.copy(alpha = 0.88f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp)
                        ) {
                            StatusChip(
                                text = "1v1 BODY SHOTS DUEL",
                                containerColor = GoldContainer,
                                contentColor = RadiantGold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "CS BODY SHOTS ARENA",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = "Per Kill 10 Coins • Win Bonus 20 Coins • Admin Verified Rewards",
                                style = MaterialTheme.typography.bodySmall,
                                color = RadiantGold
                            )
                        }
                    }
                }
                item {
                    EsportsCard(highlightGold = true) {
                        Text(
                            text = "CS BODY SHOTS PAYOUT ENGINE",
                            style = MaterialTheme.typography.titleMedium,
                            color = ChampionshipGold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "1v1 CS Body Shots • Per Kill: 10 HKR Coins • Win Bonus: 20 HKR Coins\nExample: 3 verified kills + Match Win = 50 HKR FF Coins (₹50). All kills and wins are verified by Admin before crediting.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyArenaState(
                        icon = Icons.Filled.SportsEsports,
                        title = "No Matches Match Filters",
                        subtitle = "Clear filters or check back when an Admin schedules new matches.",
                        actionLabel = "RESET FILTERS",
                        onAction = {
                            selectedMode = null
                            selectedEntry = null
                            selectedFormat = null
                        }
                    )
                }
            } else {
                items(filtered, key = { it.id }) { tournament ->
                    val isJoined = regMap.containsKey(tournament.id)
                    TournamentCard(
                        tournament = tournament,
                        isJoined = isJoined,
                        onOpenDetails = { detailTournament = tournament },
                        onJoinClick = { joinTarget = tournament }
                    )
                }
            }
        } else {
            // LEADERBOARD & RESULT HISTORY TAB
            item {
                EsportsCard(highlightGold = true) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HkrGoldCoin3D(sizeDp = 42, animateSpin = false)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            GamingSticker(text = "VERIFIED RESULTS ENGINE", accentColor = ChampionshipGold, containerColor = GoldContainer)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = ResultIntegrationEngine.INTEGRATION_NOTICE,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            item {
                SectionHeader(
                    title = "AUTOMATIC LEADERBOARD",
                    subtitle = "Ranked automatically from Admin-approved match results"
                )
            }

            if (leaderboard.isEmpty()) {
                item {
                    EmptyArenaState(
                        icon = Icons.Filled.Leaderboard,
                        title = "Leaderboard Updating",
                        subtitle = "Standings populate automatically once Admin approves verified match results."
                    )
                }
            } else {
                itemsIndexed(leaderboard, key = { _, e -> e.userId }) { index, entry ->
                    EsportsCard(highlightGold = index == 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                StatusChip(
                                    text = "#${index + 1}",
                                    containerColor = if (index == 0) GoldContainer else CarbonElevated,
                                    contentColor = if (index == 0) RadiantGold else TextPrimary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(entry.playerName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text(
                                        "UID: ${entry.inGameUid.ifBlank { entry.userId.take(8) }} • ${entry.verifiedMatches} match(es)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("${entry.totalWins} WIN • ${entry.totalKills} KILLS", style = MaterialTheme.typography.labelMedium, color = EmeraldLive)
                                Text("${entry.totalRewardCoins} HKR", style = MaterialTheme.typography.titleSmall, color = RadiantGold, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            item {
                SectionHeader(
                    title = "MATCH RESULT HISTORY",
                    subtitle = "Official API webhook & fallback verified player outcomes"
                )
            }

            if (results.isEmpty()) {
                item {
                    EmptyArenaState(
                        icon = Icons.Filled.EmojiEvents,
                        title = "No Match Results Yet",
                        subtitle = "Submit your match outcome from a joined match or check back after tournament verification."
                    )
                }
            } else {
                items(results, key = { it.id }) { res ->
                    val statusColor = when (res.verificationStatus) {
                        "APPROVED" -> EmeraldLive
                        "REJECTED" -> CrimsonPulse
                        else -> RadiantGold
                    }
                    val statusContainer = when (res.verificationStatus) {
                        "APPROVED" -> EmeraldContainer
                        "REJECTED" -> CrimsonContainer
                        else -> GoldContainer
                    }
                    EsportsCard(highlightGold = res.verificationStatus == "APPROVED") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(res.tournamentTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(
                                    "${res.playerName} • Match ${res.matchId}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ChampionshipGold
                                )
                            }
                            StatusChip(
                                text = res.verificationStatus.replace("_", " "),
                                containerColor = statusContainer,
                                contentColor = statusColor
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Kills: ${res.killCount} • Outcome: ${res.winLose}", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                            Text(
                                "${res.rewardCoins} HKR FF Coins",
                                style = MaterialTheme.typography.labelLarge,
                                color = RadiantGold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Source: ${res.source.replace("_", " ")}${if (res.adminNote.isNotBlank()) " • ${res.adminNote}" else ""}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }

    detailTournament?.let { t ->
        val reg = regMap[t.id]
        val existingResult = resultByTournament[t.id]
        TournamentDetailDialog(
            tournament = t,
            registration = reg,
            existingResult = existingResult,
            onDismiss = { detailTournament = null },
            onJoin = {
                detailTournament = null
                joinTarget = t
            },
            onSubmitResult = {
                if (reg != null) {
                    detailTournament = null
                    submitResultTarget = t to reg
                }
            },
            onReportPlayer = {
                detailTournament = null
                reportTargetTournament = t
            },
            onCopyFeedback = onCopyFeedback
        )
    }

    joinTarget?.let { t ->
        JoinTournamentDialog(
            tournament = t,
            defaultUid = defaultInGameUid,
            defaultName = defaultPlayerName,
            onDismiss = { joinTarget = null },
            onConfirm = { uid, name ->
                onJoinTournament(t, uid, name)
                joinTarget = null
            }
        )
    }

    submitResultTarget?.let { (t, reg) ->
        SubmitMatchResultDialog(
            tournament = t,
            registration = reg,
            onDismiss = { submitResultTarget = null },
            onSubmit = { kills, isWinner, note ->
                onSubmitMatchResult(t, reg.inGameUid, reg.playerName, kills, isWinner, note)
                submitResultTarget = null
            }
        )
    }

    reportTargetTournament?.let { t ->
        ReportPlayerDialog(
            tournamentId = t.id,
            tournamentTitle = t.title,
            onDismiss = { reportTargetTournament = null },
            onSubmit = { suspect, reason, details ->
                onReportPlayer(suspect, t.id, reason, details)
                reportTargetTournament = null
            }
        )
    }
}

@Composable
private fun ArenaFilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = GoldContainer,
            selectedLabelColor = RadiantGold,
            containerColor = CarbonCard,
            labelColor = TextSecondary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            selectedBorderColor = ChampionshipGold,
            borderColor = SlateBorder
        )
    )
}

@Composable
private fun TournamentDetailDialog(
    tournament: Tournament,
    registration: TournamentRegistration?,
    existingResult: MatchResult?,
    onDismiss: () -> Unit,
    onJoin: () -> Unit,
    onSubmitResult: () -> Unit,
    onReportPlayer: () -> Unit,
    onCopyFeedback: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val isJoined = registration != null
    val hasRoom = tournament.roomId.isNotBlank() && tournament.roomPassword.isNotBlank()
    val statusEnum = TournamentStatus.fromRaw(tournament.status)
    val modeEnum = TournamentMode.fromRaw(tournament.mode)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonCard,
        title = {
            Column {
                Text(tournament.title, style = MaterialTheme.typography.headlineMedium, color = ChampionshipGold)
                Text(
                    "${tournament.gameName} • ${modeEnum.label} (${TeamFormat.fromRaw(tournament.teamFormat).label})",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val bannerRes = when (modeEnum) {
                    TournamentMode.FULL_MAP -> R.drawable.img_full_map_logo
                    TournamentMode.CS_HEADSHOT -> R.drawable.img_cs_headshot_logo
                    TournamentMode.CS_BODY_SHOTS -> R.drawable.img_cs_body_shots_logo
                }
                val bannerBorder = when (modeEnum) {
                    TournamentMode.FULL_MAP -> ChampionshipGold.copy(alpha = 0.65f)
                    TournamentMode.CS_HEADSHOT -> CrimsonPulse.copy(alpha = 0.75f)
                    TournamentMode.CS_BODY_SHOTS -> RadiantGold.copy(alpha = 0.75f)
                }
                AsyncImage(
                    model = bannerRes,
                    contentDescription = "${modeEnum.label} Artwork",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, bannerBorder, RoundedCornerShape(10.dp))
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusChip(
                        text = if (tournament.entryFee == 0L) "FREE ENTRY" else "${tournament.entryFee} HKR",
                        containerColor = if (tournament.entryFee == 0L) EmeraldContainer else CrimsonContainer,
                        contentColor = if (tournament.entryFee == 0L) EmeraldLive else CrimsonPulse
                    )
                    StatusChip(
                        text = "PRIZE ${tournament.prizePool} HKR",
                        containerColor = GoldContainer,
                        contentColor = RadiantGold
                    )
                }

                Text("Schedule: ${tournament.matchTime}", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                Text("Slots: ${tournament.joinedPlayers}/${tournament.maxPlayers} players", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)

                val effectiveKillCoins = ResultIntegrationEngine.effectivePerKill(tournament)
                val effectiveWinCoins = ResultIntegrationEngine.effectiveWinBonus(tournament)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ObsidianVoid,
                    border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("REWARD BREAKDOWN", style = MaterialTheme.typography.labelSmall, color = ChampionshipGold)
                        Text(
                            "Per Kill: $effectiveKillCoins HKR Coins • Win Bonus: $effectiveWinCoins HKR Coins",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                        Text(
                            "Admin verifies kills & match winner before crediting HKR FF Coins.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                // Room ID & Password Box
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CarbonElevated,
                    border = BorderStroke(1.dp, if (isJoined && hasRoom) EmeraldLive else SlateBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isJoined && hasRoom) Icons.Filled.LockOpen else Icons.Filled.Lock,
                                contentDescription = null,
                                tint = if (isJoined && hasRoom) EmeraldLive else ChampionshipGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "CUSTOM ROOM CREDENTIALS",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isJoined && hasRoom) EmeraldLive else ChampionshipGold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        if (isJoined && hasRoom) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Room ID: ${tournament.roomId}", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                                IconButton(onClick = {
                                    clipboard.setText(AnnotatedString(tournament.roomId))
                                    onCopyFeedback("Room ID copied")
                                }) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Room ID", tint = ChampionshipGold, modifier = Modifier.size(18.dp))
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Password: ${tournament.roomPassword}", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                                IconButton(onClick = {
                                    clipboard.setText(AnnotatedString(tournament.roomPassword))
                                    onCopyFeedback("Room Password copied")
                                }) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Password", tint = ChampionshipGold, modifier = Modifier.size(18.dp))
                                }
                            }
                        } else if (isJoined) {
                            Text(
                                "You are registered (UID: ${registration?.inGameUid}). Room ID & Password will arrive via alert before match start.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        } else {
                            Text(
                                "Join this tournament to unlock Room ID, Password, and automatic push alerts.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }

                if (isJoined && existingResult != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = GoldContainer,
                        border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                "RESULT STATUS: ${existingResult.verificationStatus.replace("_", " ")}",
                                style = MaterialTheme.typography.labelMedium,
                                color = RadiantGold
                            )
                            Text(
                                "Kills: ${existingResult.killCount} • ${existingResult.winLose} • Reward: ${existingResult.rewardCoins} HKR FF Coins",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                        }
                    }
                } else if (isJoined) {
                    GoldOutlineButton(
                        text = "SUBMIT MATCH RESULT (PENDING ADMIN)",
                        onClick = onSubmitResult,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "submit_match_result_btn"
                    )
                }

                // Fair Play Summary
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = EmeraldLive, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "NO PC PLAYER • NO HACKER • 100% SAFE MOBILE ARENA",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldLive
                    )
                }
                if (tournament.rulesSummary.isNotBlank()) {
                    Text(tournament.rulesSummary, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onReportPlayer) {
                    Icon(Icons.Filled.Flag, contentDescription = null, tint = CrimsonPulse, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Report", color = CrimsonPulse)
                }
                if (!isJoined && statusEnum == TournamentStatus.UPCOMING && tournament.joinedPlayers < tournament.maxPlayers) {
                    GoldPrimaryButton(text = "JOIN", onClick = onJoin)
                } else {
                    GoldOutlineButton(text = "CLOSE", onClick = onDismiss)
                }
            }
        }
    )
}

@Composable
private fun SubmitMatchResultDialog(
    tournament: Tournament,
    registration: TournamentRegistration,
    onDismiss: () -> Unit,
    onSubmit: (Long, Boolean, String) -> Unit
) {
    var killInput by remember { mutableStateOf("0") }
    var isWinner by remember { mutableStateOf(false) }
    var evidenceNote by remember { mutableStateOf("") }

    val kills = killInput.toLongOrNull() ?: 0L
    val rewardPreview = ResultIntegrationEngine.computeRewardPreview(tournament, kills, isWinner)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonCard,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.UploadFile, contentDescription = null, tint = ChampionshipGold)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Submit Fallback Match Result", style = MaterialTheme.typography.titleLarge, color = ChampionshipGold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${tournament.title} • UID: ${registration.inGameUid}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary
                )
                Text(
                    text = ResultIntegrationEngine.INTEGRATION_NOTICE,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                OutlinedTextField(
                    value = killInput,
                    onValueChange = { killInput = it.filter { ch -> ch.isDigit() }.take(3) },
                    label = { Text("Kill Count") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("result_kills_input")
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isWinner, onCheckedChange = { isWinner = it })
                    Text("Match Winner (Booyah! / 1v1 Win)", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                }
                OutlinedTextField(
                    value = evidenceNote,
                    onValueChange = { evidenceNote = it },
                    label = { Text("Result / Screenshot Summary Note") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("result_note_input")
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = GoldContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Estimated Reward: $rewardPreview HKR FF Coins (Status: PENDING APPROVAL until Admin verifies)",
                        style = MaterialTheme.typography.labelSmall,
                        color = RadiantGold,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        },
        confirmButton = {
            GoldPrimaryButton(
                text = "SUBMIT FOR REVIEW",
                enabled = killInput.isNotBlank(),
                onClick = { onSubmit(kills, isWinner, evidenceNote) },
                testTag = "confirm_submit_result_btn"
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

@Composable
private fun JoinTournamentDialog(
    tournament: Tournament,
    defaultUid: String,
    defaultName: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var inGameUid by remember { mutableStateOf(defaultUid) }
    var playerName by remember { mutableStateOf(defaultName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonCard,
        title = {
            Text("Join ${tournament.title}", style = MaterialTheme.typography.titleLarge, color = ChampionshipGold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (tournament.entryFee == 0L) {
                        "Entry: FREE • Android Mobile Only"
                    } else {
                        "Entry Fee: ${tournament.entryFee} HKR FF Coins (₹${tournament.entryFee}) • Android Mobile Only"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = RadiantGold
                )
                OutlinedTextField(
                    value = playerName,
                    onValueChange = { playerName = it },
                    label = { Text("In-Game Name (IGN)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("join_ign_input")
                )
                OutlinedTextField(
                    value = inGameUid,
                    onValueChange = { inGameUid = it },
                    label = { Text("In-Game UID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("join_uid_input")
                )
                Text(
                    text = "Fair Play: Playing on PC/emulator or using hacks results in instant disqualification and account block.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CrimsonPulse
                )
            }
        },
        confirmButton = {
            GoldPrimaryButton(
                text = "CONFIRM JOIN",
                enabled = inGameUid.isNotBlank() && playerName.isNotBlank(),
                onClick = { onConfirm(inGameUid, playerName) },
                testTag = "confirm_join_button"
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

@Composable
fun ReportPlayerDialog(
    tournamentId: String,
    tournamentTitle: String,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String) -> Unit
) {
    var suspectUid by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("Suspected Hack / Aimbot") }
    var details by remember { mutableStateOf("") }
    val reasons = listOf("Suspected Hack / Aimbot", "PC / Emulator Player", "Teaming / Exploiting", "Abusive Behavior")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonCard,
        title = {
            Text("Fair Play Report", style = MaterialTheme.typography.titleLarge, color = CrimsonPulse)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Match: $tournamentTitle", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                OutlinedTextField(
                    value = suspectUid,
                    onValueChange = { suspectUid = it },
                    label = { Text("Suspect Player UID / Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    reasons.forEach { r ->
                        ArenaFilterChip(label = r, selected = reason == r, onClick = { reason = r })
                    }
                }
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text("Incident Details") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            GoldPrimaryButton(
                text = "SUBMIT REPORT",
                enabled = suspectUid.isNotBlank() && details.isNotBlank(),
                onClick = { onSubmit(suspectUid, reason, details) }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
