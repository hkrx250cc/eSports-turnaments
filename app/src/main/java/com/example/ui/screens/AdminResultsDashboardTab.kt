package com.example.ui.screens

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
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.integration.ResultIntegrationEngine
import com.example.data.model.MatchResult
import com.example.data.model.Tournament
import com.example.data.model.TournamentRegistration
import com.example.ui.components.CrimsonActionButton
import com.example.ui.components.EmptyArenaState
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
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AdminResultsDashboardTab(
    results: List<MatchResult>,
    tournaments: List<Tournament>,
    registrations: List<TournamentRegistration>,
    onCreatePendingResult: (Tournament, TournamentRegistration, Long, Boolean, String) -> Unit,
    onReviewResult: (MatchResult, Boolean, Long, String) -> Unit
) {
    var filterStatus by remember { mutableStateOf("ALL") }
    var showLogDialog by remember { mutableStateOf(false) }

    val pendingCount = results.count { it.verificationStatus == "PENDING_APPROVAL" }
    val approvedCount = results.count { it.verificationStatus == "APPROVED" }
    val rejectedCount = results.count { it.verificationStatus == "REJECTED" }

    val visibleResults = remember(results, filterStatus) {
        if (filterStatus == "ALL") results else results.filter { it.verificationStatus == filterStatus }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "LIVE RESULT DASHBOARD",
                subtitle = "Zero auto-credit: Admin MUST approve each result before HKR FF Coins are credited"
            )
        }

        item {
            EsportsCard(highlightGold = true) {
                Text(
                    text = ResultIntegrationEngine.INTEGRATION_NOTICE,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusChip(
                        text = "PENDING: $pendingCount",
                        containerColor = GoldContainer,
                        contentColor = RadiantGold
                    )
                    StatusChip(
                        text = "APPROVED: $approvedCount",
                        containerColor = EmeraldContainer,
                        contentColor = EmeraldLive
                    )
                    StatusChip(
                        text = "REJECTED: $rejectedCount",
                        containerColor = CrimsonContainer,
                        contentColor = CrimsonPulse
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                GoldPrimaryButton(
                    text = "LOG MATCH RESULT (PENDING)",
                    icon = Icons.Filled.AddTask,
                    enabled = tournaments.isNotEmpty() && registrations.isNotEmpty(),
                    onClick = { showLogDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "admin_log_pending_result_btn"
                )
            }
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("ALL", "PENDING_APPROVAL", "APPROVED", "REJECTED").forEach { st ->
                    FilterChip(
                        selected = filterStatus == st,
                        onClick = { filterStatus = st },
                        label = { Text(st.replace("_", " ")) }
                    )
                }
            }
        }

        if (visibleResults.isEmpty()) {
            item {
                EmptyArenaState(
                    icon = Icons.Filled.Verified,
                    title = "No Match Results In Filter",
                    subtitle = "Incoming webhook telemetry, player fallback submissions, and admin-logged outcomes appear here as PENDING APPROVAL."
                )
            }
        } else {
            items(visibleResults, key = { it.id }) { res ->
                var rewardInput by remember(res.id, res.rewardCoins) {
                    mutableStateOf(res.rewardCoins.toString())
                }
                var adminNoteInput by remember(res.id, res.adminNote) {
                    mutableStateOf(res.adminNote)
                }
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
                val isApproved = res.verificationStatus == "APPROVED"
                val isRejected = res.verificationStatus == "REJECTED"

                EsportsCard(
                    highlightGold = res.verificationStatus == "PENDING_APPROVAL",
                    highlightRed = isRejected
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(res.playerName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                text = "Player ID: ${res.userId.take(12)} • UID: ${res.inGameUid.ifBlank { "N/A" }}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        StatusChip(
                            text = res.verificationStatus.replace("_", " "),
                            containerColor = statusContainer,
                            contentColor = statusColor
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${res.tournamentTitle} • Match ID: ${res.matchId}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ChampionshipGold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Kill Count: ${res.killCount} • Outcome: ${res.winLose}",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (res.winLose == "WIN") EmeraldLive else TextPrimary
                        )
                        StatusChip(
                            text = res.source.replace("_", " "),
                            containerColor = CarbonElevated,
                            contentColor = TextSecondary
                        )
                    }
                    if (res.evidenceNote.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Evidence: ${res.evidenceNote}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = rewardInput,
                            onValueChange = { rewardInput = it.filter { ch -> ch.isDigit() }.take(6) },
                            label = { Text("Reward HKR Coins") },
                            enabled = !isApproved,
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = adminNoteInput,
                            onValueChange = { adminNoteInput = it },
                            label = { Text("Admin Note") },
                            enabled = !isApproved,
                            singleLine = true,
                            modifier = Modifier.weight(1.2f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GoldPrimaryButton(
                            text = if (isApproved) "APPROVED" else "APPROVE",
                            icon = Icons.Filled.Check,
                            enabled = !isApproved,
                            onClick = {
                                val coins = rewardInput.toLongOrNull() ?: res.rewardCoins
                                onReviewResult(res, true, coins, adminNoteInput)
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "approve_result_btn_${res.id}"
                        )
                        CrimsonActionButton(
                            text = if (isRejected) "REJECTED" else "REJECT",
                            icon = Icons.Filled.Close,
                            enabled = !isApproved && !isRejected,
                            onClick = {
                                val coins = rewardInput.toLongOrNull() ?: 0L
                                onReviewResult(res, false, coins, adminNoteInput)
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "reject_result_btn_${res.id}"
                        )
                    }
                }
            }
        }
    }

    if (showLogDialog) {
        LogPendingResultDialog(
            tournaments = tournaments,
            registrations = registrations,
            onDismiss = { showLogDialog = false },
            onSubmit = { t, r, kills, isWin, note ->
                onCreatePendingResult(t, r, kills, isWin, note)
                showLogDialog = false
            }
        )
    }
}

@Composable
private fun LogPendingResultDialog(
    tournaments: List<Tournament>,
    registrations: List<TournamentRegistration>,
    onDismiss: () -> Unit,
    onSubmit: (Tournament, TournamentRegistration, Long, Boolean, String) -> Unit
) {
    val tournamentMap = remember(tournaments) { tournaments.associateBy { it.id } }
    var selectedReg by remember { mutableStateOf(registrations.firstOrNull()) }
    var killInput by remember { mutableStateOf("0") }
    var isWinner by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf("") }

    val selectedTournament = selectedReg?.let { tournamentMap[it.tournamentId] }
    val kills = killInput.toLongOrNull() ?: 0L
    val preview = if (selectedTournament != null) {
        ResultIntegrationEngine.computeRewardPreview(selectedTournament, kills, isWinner)
    } else 0L

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonCard,
        title = { Text("Log Pending Match Result", color = ChampionshipGold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Select registered player:", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    registrations.take(20).forEach { reg ->
                        FilterChip(
                            selected = selectedReg?.id == reg.id,
                            onClick = { selectedReg = reg },
                            label = { Text("${reg.playerName} (${reg.tournamentTitle.take(12)})") }
                        )
                    }
                }
                OutlinedTextField(
                    value = killInput,
                    onValueChange = { killInput = it.filter { ch -> ch.isDigit() }.take(3) },
                    label = { Text("Kill Count") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isWinner, onCheckedChange = { isWinner = it })
                    Text("Match Winner (WIN)", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Verification Reference / Note") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Calculated Preview: $preview HKR FF Coins (Saved as PENDING_APPROVAL until approved).",
                    style = MaterialTheme.typography.labelSmall,
                    color = RadiantGold
                )
            }
        },
        confirmButton = {
            GoldPrimaryButton(
                text = "SAVE PENDING",
                enabled = selectedReg != null && selectedTournament != null,
                onClick = {
                    val reg = selectedReg
                    val tour = selectedTournament
                    if (reg != null && tour != null) {
                        onSubmit(tour, reg, kills, isWinner, note)
                    }
                }
            )
        },
        dismissButton = {
            GoldOutlineButton(text = "CANCEL", onClick = onDismiss)
        }
    )
}
