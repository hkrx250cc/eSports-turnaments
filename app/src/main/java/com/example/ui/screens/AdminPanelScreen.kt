package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.AppSettings
import com.example.data.model.EntryType
import com.example.data.model.FairPlayReport
import com.example.data.model.MatchResult
import com.example.data.model.ReferralRecord
import com.example.data.model.TeamFormat
import com.example.data.model.Tournament
import com.example.data.model.TournamentMode
import com.example.data.model.TournamentRegistration
import com.example.data.model.TournamentStatus
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.WalletTransaction
import com.example.data.model.WithdrawalRequest
import com.example.ui.components.CrimsonActionButton
import com.example.ui.components.EsportsCard
import com.example.ui.components.GoldOutlineButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusChip
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonPulse
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.AdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    adminViewModel: AdminViewModel,
    tournamentsState: UiState<List<Tournament>>,
    allUsersState: UiState<List<UserProfile>>,
    allRegistrationsState: UiState<List<TournamentRegistration>>,
    allResultsState: UiState<List<MatchResult>>,
    allTransactionsState: UiState<List<WalletTransaction>>,
    allWithdrawalsState: UiState<List<WithdrawalRequest>>,
    allReferralsState: UiState<List<ReferralRecord>>,
    allReportsState: UiState<List<FairPlayReport>>,
    appSettings: AppSettings,
    apkUploadProgress: Int?,
    uploadedApkUrl: String?,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Matches", "Results", "Verify", "Finance", "Players", "Broadcast & APK")

    val tournaments = (tournamentsState as? UiState.Success)?.data.orEmpty()
    val users = (allUsersState as? UiState.Success)?.data.orEmpty()
    val registrations = (allRegistrationsState as? UiState.Success)?.data.orEmpty()
    val results = (allResultsState as? UiState.Success)?.data.orEmpty()
    val transactions = (allTransactionsState as? UiState.Success)?.data.orEmpty()
    val withdrawals = (allWithdrawalsState as? UiState.Success)?.data.orEmpty()
    val referrals = (allReferralsState as? UiState.Success)?.data.orEmpty()
    val reports = (allReportsState as? UiState.Success)?.data.orEmpty()

    var editingTournament by remember { mutableStateOf<Tournament?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var roomTargetTournament by remember { mutableStateOf<Tournament?>(null) }
    var addPlayerTarget by remember { mutableStateOf<Tournament?>(null) }

    Scaffold(
        containerColor = ObsidianVoid,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text("ROYAL ADMIN DASHBOARD", style = MaterialTheme.typography.titleLarge, color = RadiantGold)
                            Text("Free Fire Tournament • Golden Eagle Control Center", style = MaterialTheme.typography.labelSmall, color = ChampionshipGold)
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = RadiantGold)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = ObsidianSurface)
                )
                HorizontalDivider(color = ChampionshipGold.copy(alpha = 0.4f), thickness = 1.dp)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ObsidianSurface)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.forEachIndexed { idx, label ->
                    FilterChip(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldContainer,
                            selectedLabelColor = RadiantGold,
                            containerColor = CarbonCard,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedTab == idx,
                            selectedBorderColor = ChampionshipGold,
                            borderColor = CarbonElevated
                        )
                    )
                }
            }

            when (selectedTab) {
                0 -> AdminMatchesTab(
                    tournaments = tournaments,
                    onCreateNew = { showCreateDialog = true },
                    onPublishStarters = { adminViewModel.publishStarterSeason() },
                    onEdit = { editingTournament = it },
                    onDelete = { adminViewModel.deleteTournament(it.id) },
                    onUpdateRoom = { roomTargetTournament = it },
                    onAddPlayer = { addPlayerTarget = it }
                )
                1 -> AdminResultsDashboardTab(
                    results = results,
                    tournaments = tournaments,
                    registrations = registrations,
                    onCreatePendingResult = { tour, reg, kills, isWin, note ->
                        adminViewModel.createPendingResult(tour, reg, kills, isWin, note)
                    },
                    onReviewResult = { res, approve, coins, note ->
                        adminViewModel.reviewMatchResult(res, approve, coins, note)
                    }
                )
                2 -> AdminVerifyTab(
                    tournaments = tournaments,
                    registrations = registrations,
                    onVerify = { reg, tour, kills, winner ->
                        adminViewModel.verifyKillsAndWinner(reg, tour, kills, winner)
                    },
                    onRemovePlayer = { adminViewModel.removeRegistration(it) }
                )
                3 -> AdminFinanceTab(
                    transactions = transactions,
                    withdrawals = withdrawals,
                    referrals = referrals,
                    onReviewDeposit = { tx, ok -> adminViewModel.reviewDeposit(tx, ok) },
                    onReviewWithdrawal = { w, ok, note -> adminViewModel.reviewWithdrawal(w, ok, note) },
                    onReviewReferral = { r, ok, note -> adminViewModel.reviewReferral(r, ok, note) }
                )
                4 -> AdminPlayersTab(
                    users = users,
                    reports = reports,
                    onToggleBlock = { uid, blocked -> adminViewModel.toggleUserBlocked(uid, blocked) },
                    onAdjustCoins = { uid, amt, credit, reason -> adminViewModel.adjustUserCoins(uid, amt, credit, reason) },
                    onUpdateReport = { id, status -> adminViewModel.updateReportStatus(id, status) }
                )
                5 -> AdminBroadcastAndApkTab(
                    appSettings = appSettings,
                    apkUploadProgress = apkUploadProgress,
                    uploadedApkUrl = uploadedApkUrl,
                    onSendNotification = { title, body, cat -> adminViewModel.sendNotification(title, body, cat) },
                    onUploadApk = { uri, ver -> adminViewModel.uploadApkFile(uri, ver) },
                    onSaveSettings = { ver, code, url, notes, upi, merchant, paidEnabled ->
                        adminViewModel.updateAppSettings(ver, code, url, notes, upi, merchant, paidEnabled)
                    }
                )
            }
        }
    }

    if (showCreateDialog || editingTournament != null) {
        TournamentEditorDialog(
            existing = editingTournament,
            onDismiss = {
                showCreateDialog = false
                editingTournament = null
            },
            onSave = { title, game, mode, format, entry, fee, prize, killRew, winBonus, maxP, time, status, rules ->
                adminViewModel.saveTournament(
                    editingTournament?.id, title, game, mode, format, entry,
                    fee, prize, killRew, winBonus, maxP, time, status, rules
                )
                showCreateDialog = false
                editingTournament = null
            }
        )
    }

    roomTargetTournament?.let { t ->
        RoomUpdateDialog(
            tournament = t,
            onDismiss = { roomTargetTournament = null },
            onSave = { roomId, roomPass, matchTime, status ->
                adminViewModel.updateRoomAndNotify(t, roomId, roomPass, matchTime, status)
                roomTargetTournament = null
            }
        )
    }

    addPlayerTarget?.let { t ->
        AddPlayerDialog(
            tournament = t,
            onDismiss = { addPlayerTarget = null },
            onAdd = { uid, name, ignUid ->
                adminViewModel.addPlayerToTournament(t, uid, name, ignUid)
                addPlayerTarget = null
            }
        )
    }
}

@Composable
private fun AdminMatchesTab(
    tournaments: List<Tournament>,
    onCreateNew: () -> Unit,
    onPublishStarters: () -> Unit,
    onEdit: (Tournament) -> Unit,
    onDelete: (Tournament) -> Unit,
    onUpdateRoom: (Tournament) -> Unit,
    onAddPlayer: (Tournament) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                GoldPrimaryButton(
                    text = "CREATE TOURNAMENT",
                    onClick = onCreateNew,
                    icon = Icons.Filled.Add,
                    modifier = Modifier.weight(1f),
                    testTag = "admin_create_tournament_btn"
                )
                GoldOutlineButton(
                    text = "SEED SEASON",
                    onClick = onPublishStarters,
                    modifier = Modifier.weight(1f),
                    testTag = "admin_seed_season_btn"
                )
            }
        }
        items(tournaments, key = { it.id }) { t ->
            EsportsCard(highlightGold = t.status == TournamentStatus.LIVE.name) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(t.title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Text(
                            "${t.gameName} • ${t.mode} • ${t.teamFormat} • ${t.entryFee} Coins",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Text(
                            "Slots: ${t.joinedPlayers}/${t.maxPlayers} • Room: ${t.roomId.ifBlank { "Unset" }}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampionshipGold
                        )
                    }
                    StatusChip(text = t.status, containerColor = CarbonElevated, contentColor = RadiantGold)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    CrimsonActionButton(
                        text = "ROOM & NOTIFY",
                        onClick = { onUpdateRoom(t) },
                        icon = Icons.Filled.NotificationsActive,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { onAddPlayer(t) }) {
                        Icon(Icons.Filled.PersonAdd, contentDescription = "Add Player", tint = EmeraldLive)
                    }
                    IconButton(onClick = { onEdit(t) }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = ChampionshipGold)
                    }
                    IconButton(onClick = { onDelete(t) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = CrimsonPulse)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminVerifyTab(
    tournaments: List<Tournament>,
    registrations: List<TournamentRegistration>,
    onVerify: (TournamentRegistration, Tournament, Long, Boolean) -> Unit,
    onRemovePlayer: (TournamentRegistration) -> Unit
) {
    val tournamentMap = remember(tournaments) { tournaments.associateBy { it.id } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "KILL VERIFICATION & WINNERS",
                subtitle = "Verify kills (CS Body Shots: ₹10/kill + ₹20 win) & declare winners"
            )
        }
        items(registrations, key = { it.id }) { reg ->
            val tour = tournamentMap[reg.tournamentId]
            var killsInput by remember(reg.id, reg.verifiedKills) { mutableStateOf(reg.verifiedKills.toString()) }
            var winnerChecked by remember(reg.id, reg.matchWinner) { mutableStateOf(reg.matchWinner) }

            EsportsCard(highlightGold = reg.killsVerified) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${reg.playerName} (UID: ${reg.inGameUid})", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text(reg.tournamentTitle, style = MaterialTheme.typography.bodySmall, color = ChampionshipGold)
                    }
                    StatusChip(
                        text = if (reg.killsVerified) "CREDITED ${reg.rewardCredited}" else reg.status,
                        containerColor = if (reg.killsVerified) EmeraldContainer else GoldContainer,
                        contentColor = if (reg.killsVerified) EmeraldLive else RadiantGold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = killsInput,
                        onValueChange = { killsInput = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Verified Kills") },
                        singleLine = true,
                        modifier = Modifier.width(120.dp)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Checkbox(checked = winnerChecked, onCheckedChange = { winnerChecked = it })
                        Text("Match Winner", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GoldPrimaryButton(
                        text = "VERIFY & CREDIT",
                        enabled = tour != null,
                        onClick = {
                            if (tour != null) {
                                onVerify(reg, tour, killsInput.toLongOrNull() ?: 0L, winnerChecked)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    GoldOutlineButton(
                        text = "REMOVE",
                        onClick = { onRemovePlayer(reg) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TournamentEditorDialog(
    existing: Tournament?,
    onDismiss: () -> Unit,
    onSave: (String, String, TournamentMode, TeamFormat, EntryType, Long, Long, Long, Long, Long, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var gameName by remember { mutableStateOf(existing?.gameName ?: "Free Fire MAX") }
    var mode by remember { mutableStateOf(existing?.let { TournamentMode.fromRaw(it.mode) } ?: TournamentMode.FULL_MAP) }
    var format by remember { mutableStateOf(existing?.let { TeamFormat.fromRaw(it.teamFormat) } ?: TeamFormat.SOLO) }
    var entryType by remember { mutableStateOf(existing?.let { EntryType.fromRaw(it.entryType) } ?: EntryType.FREE) }
    var entryFee by remember { mutableStateOf((existing?.entryFee ?: 0L).toString()) }
    var prizePool by remember { mutableStateOf((existing?.prizePool ?: 100L).toString()) }
    var perKill by remember { mutableStateOf((existing?.perKillReward ?: 10L).toString()) }
    var winBonus by remember { mutableStateOf((existing?.winBonus ?: 20L).toString()) }
    var maxPlayers by remember { mutableStateOf((existing?.maxPlayers ?: 48L).toString()) }
    var matchTime by remember { mutableStateOf(existing?.matchTime ?: "Today, 9:00 PM IST") }
    var status by remember { mutableStateOf(existing?.status ?: TournamentStatus.UPCOMING.name) }
    var rules by remember { mutableStateOf(existing?.rulesSummary ?: "Mobile players only. No hacks or emulators.") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonCard,
        title = { Text(if (existing == null) "Create Tournament" else "Edit Tournament", color = ChampionshipGold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Tournament Name") }, singleLine = true)
                OutlinedTextField(value = gameName, onValueChange = { gameName = it }, label = { Text("Game Name") }, singleLine = true)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TournamentMode.entries.forEach { m ->
                        FilterChip(selected = mode == m, onClick = { mode = m }, label = { Text(m.label) })
                    }
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TeamFormat.entries.forEach { f ->
                        FilterChip(selected = format == f, onClick = { format = f }, label = { Text(f.label) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    EntryType.entries.forEach { e ->
                        FilterChip(selected = entryType == e, onClick = { entryType = e }, label = { Text(e.label) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = entryFee,
                        onValueChange = { entryFee = it.filter { c -> c.isDigit() } },
                        label = { Text("Fee") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = prizePool,
                        onValueChange = { prizePool = it.filter { c -> c.isDigit() } },
                        label = { Text("Prize") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = perKill,
                        onValueChange = { perKill = it.filter { c -> c.isDigit() } },
                        label = { Text("Per Kill Coins") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = winBonus,
                        onValueChange = { winBonus = it.filter { c -> c.isDigit() } },
                        label = { Text("Win Coins") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = maxPlayers,
                        onValueChange = { maxPlayers = it.filter { c -> c.isDigit() } },
                        label = { Text("Max") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(value = matchTime, onValueChange = { matchTime = it }, label = { Text("Match Time") }, singleLine = true)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TournamentStatus.entries.forEach { st ->
                        FilterChip(selected = status == st.name, onClick = { status = st.name }, label = { Text(st.label) })
                    }
                }
                OutlinedTextField(value = rules, onValueChange = { rules = it }, label = { Text("Rules Summary") }, maxLines = 2)
            }
        },
        confirmButton = {
            GoldPrimaryButton(
                text = "SAVE",
                enabled = title.trim().length >= 3,
                onClick = {
                    onSave(
                        title, gameName, mode, format, entryType,
                        entryFee.toLongOrNull() ?: 0L,
                        prizePool.toLongOrNull() ?: 0L,
                        perKill.toLongOrNull() ?: 10L,
                        winBonus.toLongOrNull() ?: 20L,
                        (maxPlayers.toLongOrNull() ?: 48L).coerceIn(2L, 100L),
                        matchTime, status, rules
                    )
                }
            )
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) } }
    )
}

@Composable
private fun RoomUpdateDialog(
    tournament: Tournament,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var roomId by remember { mutableStateOf(tournament.roomId) }
    var roomPass by remember { mutableStateOf(tournament.roomPassword) }
    var matchTime by remember { mutableStateOf(tournament.matchTime) }
    var status by remember { mutableStateOf(tournament.status) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonCard,
        title = { Text("Update Room & Notify Players", color = CrimsonPulse) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Push notification sent to all registered players of ${tournament.title}.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                OutlinedTextField(value = roomId, onValueChange = { roomId = it }, label = { Text("Room ID") }, singleLine = true)
                OutlinedTextField(value = roomPass, onValueChange = { roomPass = it }, label = { Text("Room Password") }, singleLine = true)
                OutlinedTextField(value = matchTime, onValueChange = { matchTime = it }, label = { Text("Match Time") }, singleLine = true)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TournamentStatus.entries.forEach { st ->
                        FilterChip(selected = status == st.name, onClick = { status = st.name }, label = { Text(st.label) })
                    }
                }
            }
        },
        confirmButton = {
            CrimsonActionButton(
                text = "PUBLISH & NOTIFY",
                enabled = roomId.isNotBlank() && roomPass.isNotBlank(),
                onClick = { onSave(roomId, roomPass, matchTime, status) }
            )
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) } }
    )
}

@Composable
private fun AddPlayerDialog(
    tournament: Tournament,
    onDismiss: () -> Unit,
    onAdd: (String, String, String) -> Unit
) {
    var uid by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var ignUid by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonCard,
        title = { Text("Add Player to ${tournament.title}", color = ChampionshipGold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = uid, onValueChange = { uid = it }, label = { Text("Firebase User UID") }, singleLine = true)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Player Name") }, singleLine = true)
                OutlinedTextField(value = ignUid, onValueChange = { ignUid = it }, label = { Text("In-Game UID") }, singleLine = true)
            }
        },
        confirmButton = {
            GoldPrimaryButton(
                text = "ADD PLAYER",
                enabled = uid.isNotBlank() && name.isNotBlank(),
                onClick = { onAdd(uid, name, ignUid) }
            )
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) } }
    )
}
