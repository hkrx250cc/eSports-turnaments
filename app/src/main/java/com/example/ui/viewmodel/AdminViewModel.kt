package com.example.ui.viewmodel

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.EntryType
import com.example.data.model.FairPlayReport
import com.example.data.model.MatchResult
import com.example.data.model.ReferralRecord
import com.example.data.model.TeamFormat
import com.example.data.model.Tournament
import com.example.data.model.TournamentMode
import com.example.data.model.TournamentRegistration
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.WalletTransaction
import com.example.data.model.WithdrawalRequest
import com.example.data.repository.AdminRepository
import com.example.util.unwrapFirestoreMessage
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminViewModel(
    private val adminRepository: AdminRepository
) : ViewModel() {

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events = _events.asSharedFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _apkUploadProgress = MutableStateFlow<Int?>(null)
    val apkUploadProgress: StateFlow<Int?> = _apkUploadProgress.asStateFlow()

    private val _uploadedApkUrl = MutableStateFlow<String?>(null)
    val uploadedApkUrl: StateFlow<String?> = _uploadedApkUrl.asStateFlow()

    private fun <T> Flow<T>.toUiState(tag: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val msg = unwrapFirestoreMessage(error, "Failed to load $tag")
                Log.w("AdminVM", "Error observing $tag", firestoreError ?: error)
                emit(UiState.Error(msg))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val allUsers: StateFlow<UiState<List<UserProfile>>> =
        adminRepository.observeAllUsers().toUiState("users")

    val allRegistrations: StateFlow<UiState<List<TournamentRegistration>>> =
        adminRepository.observeAllRegistrations().toUiState("registrations")

    val allTransactions: StateFlow<UiState<List<WalletTransaction>>> =
        adminRepository.observeAllTransactions().toUiState("transactions")

    val allWithdrawals: StateFlow<UiState<List<WithdrawalRequest>>> =
        adminRepository.observeAllWithdrawals().toUiState("withdrawals")

    val allReferrals: StateFlow<UiState<List<ReferralRecord>>> =
        adminRepository.observeAllReferrals().toUiState("referrals")

    val allReports: StateFlow<UiState<List<FairPlayReport>>> =
        adminRepository.observeAllReports().toUiState("reports")

    val allResults: StateFlow<UiState<List<MatchResult>>> =
        adminRepository.observeAllResults().toUiState("results")

    fun saveTournament(
        existingId: String?,
        title: String,
        gameName: String,
        mode: TournamentMode,
        teamFormat: TeamFormat,
        entryType: EntryType,
        entryFee: Long,
        prizePool: Long,
        perKillReward: Long,
        winBonus: Long,
        maxPlayers: Long,
        matchTime: String,
        status: String,
        rulesSummary: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = adminRepository.createOrUpdateTournament(
                existingId, title, gameName, mode, teamFormat, entryType,
                entryFee, prizePool, perKillReward, winBonus, maxPlayers,
                matchTime, status, rulesSummary
            )
            _isBusy.value = false
            res.fold(
                onSuccess = { _events.tryEmit(if (existingId.isNullOrBlank()) "Tournament created." else "Tournament updated.") },
                onFailure = { _events.tryEmit(it.localizedMessage ?: "Failed to save tournament") }
            )
        }
    }

    fun deleteTournament(tournamentId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = adminRepository.deleteTournament(tournamentId)
            _isBusy.value = false
            res.fold(
                onSuccess = { _events.tryEmit("Tournament deleted.") },
                onFailure = { _events.tryEmit(it.localizedMessage ?: "Delete failed") }
            )
        }
    }

    fun publishStarterSeason() {
        viewModelScope.launch {
            _isBusy.value = true
            val res = adminRepository.publishStarterSeason()
            _isBusy.value = false
            res.fold(
                onSuccess = { _events.tryEmit("Published official Full Map, CS Headshot & CS Body Shots tournaments!") },
                onFailure = { _events.tryEmit(it.localizedMessage ?: "Failed to publish starter season") }
            )
        }
    }

    fun updateRoomAndNotify(
        tournament: Tournament,
        roomId: String,
        roomPassword: String,
        matchTime: String,
        status: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = adminRepository.updateRoomAndNotifyPlayers(tournament, roomId, roomPassword, matchTime, status)
            _isBusy.value = false
            res.fold(
                onSuccess = { count ->
                    _events.tryEmit("Room updated & push alert queued for $count registered player(s).")
                },
                onFailure = { _events.tryEmit(it.localizedMessage ?: "Room update failed") }
            )
        }
    }

    fun addPlayerToTournament(tournament: Tournament, userId: String, playerName: String, inGameUid: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = adminRepository.addPlayerToTournament(tournament, userId, playerName, inGameUid)
            _isBusy.value = false
            res.fold(
                onSuccess = { _events.tryEmit("Player added to ${tournament.title}.") },
                onFailure = { _events.tryEmit(it.localizedMessage ?: "Add player failed") }
            )
        }
    }

    fun removeRegistration(registration: TournamentRegistration) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = adminRepository.removePlayerRegistration(registration)
            _isBusy.value = false
            res.fold(
                onSuccess = { _events.tryEmit("Player removed from tournament.") },
                onFailure = { _events.tryEmit(it.localizedMessage ?: "Remove player failed") }
            )
        }
    }

    fun toggleUserBlocked(userId: String, blocked: Boolean) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = adminRepository.toggleUserBlocked(userId, blocked)
            _isBusy.value = false
            res.fold(
                onSuccess = { _events.tryEmit(if (blocked) "Player blocked." else "Player unblocked.") },
                onFailure = { _events.tryEmit(it.localizedMessage ?: "Action failed") }
            )
        }
    }

    fun adjustUserCoins(userId: String, amount: Long, isCredit: Boolean, reason: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = adminRepository.adjustUserCoins(userId, amount, isCredit, reason)
            _isBusy.value = false
            res.fold(
                onSuccess = { _events.tryEmit(if (isCredit) "Credited $amount Coins." else "Deducted $amount Coins.") },
                onFailure = { _events.tryEmit(it.localizedMessage ?: "Coin adjustment failed") }
            )
        }
    }

    fun verifyKillsAndWinner(
        registration: TournamentRegistration,
        tournament: Tournament,
        verifiedKills: Long,
        matchWinner: Boolean
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = adminRepository.verifyKillsAndDeclareWinner(registration, tournament, verifiedKills, matchWinner)
            _isBusy.value = false
            res.fold(
                onSuccess = { reward ->
                    _events.tryEmit("Verified ${registration.playerName}: $verifiedKills kills, reward ₹$reward ($reward HKR FF Coins) credited.")
                },
                onFailure = { _events.tryEmit(it.localizedMessage ?: "Verification failed") }
            )
        }
    }

    fun createPendingResult(
        tournament: Tournament,
        registration: TournamentRegistration,
        killCount: Long,
        isWinner: Boolean,
        evidenceNote: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = adminRepository.createPendingMatchResult(tournament, registration, killCount, isWinner, evidenceNote)
            _isBusy.value = false
            res.fold(
                onSuccess = { _events.tryEmit("Result logged as PENDING_APPROVAL. Approve in Results Dashboard to credit HKR FF Coins.") },
                onFailure = { _events.tryEmit(it.localizedMessage ?: "Failed to log result") }
            )
        }
    }

    fun reviewMatchResult(
        result: MatchResult,
        approve: Boolean,
        rewardCoins: Long,
        adminNote: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = adminRepository.reviewMatchResult(result, approve, rewardCoins, adminNote)
            _isBusy.value = false
            res.fold(
                onSuccess = {
                    _events.tryEmit(
                        if (approve) "Approved ${result.playerName}: +$rewardCoins HKR FF Coins credited & player notified."
                        else "Rejected result for ${result.playerName}."
                    )
                },
                onFailure = { _events.tryEmit(it.localizedMessage ?: "Result review failed") }
            )
        }
    }

    fun reviewDeposit(tx: WalletTransaction, approve: Boolean) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = adminRepository.reviewDepositTransaction(tx, approve)
            _isBusy.value = false
            res.fold(
                onSuccess = { _events.tryEmit(if (approve) "Payment approved & ${tx.amount} Coins credited." else "Payment rejected.") },
                onFailure = { _events.tryEmit(it.localizedMessage ?: "Payment review failed") }
            )
        }
    }

    fun reviewWithdrawal(w: WithdrawalRequest, approve: Boolean, note: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = adminRepository.reviewWithdrawal(w, approve, note)
            _isBusy.value = false
            res.fold(
                onSuccess = { _events.tryEmit(if (approve) "Withdrawal approved." else "Withdrawal rejected & coins refunded.") },
                onFailure = { _events.tryEmit(it.localizedMessage ?: "Withdrawal review failed") }
            )
        }
    }

    fun reviewReferral(r: ReferralRecord, approve: Boolean, note: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = adminRepository.reviewReferral(r, approve, note)
            _isBusy.value = false
            res.fold(
                onSuccess = { _events.tryEmit(if (approve) "Referral approved (+10 Bonus Coins)." else "Referral rejected.") },
                onFailure = { _events.tryEmit(it.localizedMessage ?: "Referral review failed") }
            )
        }
    }

    fun sendNotification(title: String, body: String, category: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = adminRepository.sendAdminNotification(title, body, category)
            _isBusy.value = false
            res.fold(
                onSuccess = { _events.tryEmit("Notification broadcast published.") },
                onFailure = { _events.tryEmit(it.localizedMessage ?: "Notification failed") }
            )
        }
    }

    fun uploadApkFile(uri: Uri, versionName: String) {
        viewModelScope.launch {
            _apkUploadProgress.value = 0
            val res = adminRepository.uploadApkToStorage(uri, versionName) { pct ->
                _apkUploadProgress.value = pct
            }
            _apkUploadProgress.value = null
            res.fold(
                onSuccess = { url ->
                    _uploadedApkUrl.value = url
                    _events.tryEmit("APK uploaded to Firebase Storage! Save Settings to publish.")
                },
                onFailure = { err ->
                    _events.tryEmit(err.localizedMessage ?: "Storage upload failed. Enable Firebase Storage or paste HTTPS release URL.")
                }
            )
        }
    }

    fun updateAppSettings(
        versionName: String,
        versionCode: Long,
        apkUrl: String,
        releaseNotes: String,
        upiId: String,
        upiMerchantName: String,
        paidContestsEnabled: Boolean
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = adminRepository.updateAppSettings(
                versionName, versionCode, apkUrl, releaseNotes, upiId, upiMerchantName, paidContestsEnabled
            )
            _isBusy.value = false
            res.fold(
                onSuccess = { _events.tryEmit("App settings & APK version updated.") },
                onFailure = { _events.tryEmit(it.localizedMessage ?: "Failed to update settings") }
            )
        }
    }

    fun updateReportStatus(reportId: String, status: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = adminRepository.updateFairPlayReportStatus(reportId, status)
            _isBusy.value = false
            res.fold(
                onSuccess = { _events.tryEmit("Fair-play report marked $status.") },
                onFailure = { _events.tryEmit(it.localizedMessage ?: "Report update failed") }
            )
        }
    }
}
