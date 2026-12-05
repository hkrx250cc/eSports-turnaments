package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.auth.AuthHelper
import com.example.data.model.AppNotification
import com.example.data.model.AppSettings
import com.example.data.model.FairPlayReport
import com.example.data.model.MatchResult
import com.example.data.model.ReferralRecord
import com.example.data.model.Tournament
import com.example.data.model.TournamentRegistration
import com.example.data.model.TournamentWinner
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.Wallet
import com.example.data.model.WalletTransaction
import com.example.data.model.WithdrawalRequest
import com.example.data.repository.EsportsRepository
import com.example.util.ApkDownloadState
import com.example.util.ApkDownloader
import com.example.util.FeedbackSettings
import com.example.util.HapticsAndSoundManager
import com.example.util.UserPreferencesManager
import com.example.util.unwrapFirestoreMessage
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    private val repository: EsportsRepository,
    private val apkDownloader: ApkDownloader,
    private val prefsManager: UserPreferencesManager,
    private val hapticsAndSound: HapticsAndSoundManager,
    private val firebaseUser: FirebaseUser
) : ViewModel() {

    val currentUserId: String = firebaseUser.uid

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events = _events.asSharedFlow()

    private val _joinSuccessTournament = MutableStateFlow<Tournament?>(null)
    val joinSuccessTournament: StateFlow<Tournament?> = _joinSuccessTournament.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _apkDownloadState = MutableStateFlow<ApkDownloadState>(ApkDownloadState.Idle)
    val apkDownloadState: StateFlow<ApkDownloadState> = _apkDownloadState.asStateFlow()

    private var downloadJob: Job? = null
    private var latestKnownNotificationId: String? = null
    private var initialNotifSyncDone = false

    val feedbackSettings: StateFlow<FeedbackSettings> =
        prefsManager.feedbackSettings
            .stateIn(viewModelScope, SharingStarted.Eagerly, FeedbackSettings())

    init {
        viewModelScope.launch {
            val res = repository.ensureUserSession(firebaseUser)
            res.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Failed to sync profile")
            }
        }
        viewModelScope.launch {
            repository.observeNotifications(currentUserId)
                .catch { error ->
                    if (error is CancellationException) throw error
                }
                .collect { items ->
                    val newest = items.firstOrNull()
                    if (!initialNotifSyncDone) {
                        initialNotifSyncDone = true
                        latestKnownNotificationId = newest?.id
                    } else if (newest != null && newest.id != latestKnownNotificationId) {
                        latestKnownNotificationId = newest.id
                        when (newest.category) {
                            "ROOM_UPDATE" -> hapticsAndSound.triggerRoomUpdate(feedbackSettings.value)
                            "REWARD_APPROVED", "RESULT_ANNOUNCED" -> hapticsAndSound.triggerRewardOrResult(feedbackSettings.value)
                            "REMINDER" -> hapticsAndSound.triggerMatchStarting(feedbackSettings.value)
                            else -> hapticsAndSound.triggerCoinTap(feedbackSettings.value)
                        }
                    }
                }
        }
    }

    private fun <T> Flow<T>.toUiState(tag: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val msg = unwrapFirestoreMessage(error, "Failed to load $tag")
                Log.w("MainVM", "Error observing $tag", firestoreError ?: error)
                emit(UiState.Error(msg))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val userProfile: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).toUiState("profile")

    val isAdmin: StateFlow<Boolean> =
        repository.observeAdminRole(currentUserId)
            .map { role ->
                (role?.active == true) ||
                    (firebaseUser.isEmailVerified && firebaseUser.email == AuthHelper.SUPER_ADMIN_EMAIL)
            }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(firebaseUser.isEmailVerified && firebaseUser.email == AuthHelper.SUPER_ADMIN_EMAIL)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = firebaseUser.isEmailVerified && firebaseUser.email == AuthHelper.SUPER_ADMIN_EMAIL
            )

    val wallet: StateFlow<UiState<Wallet?>> =
        repository.observeWallet(currentUserId).toUiState("wallet")

    val tournaments: StateFlow<UiState<List<Tournament>>> =
        repository.observeTournaments().toUiState("tournaments")

    val myRegistrations: StateFlow<UiState<List<TournamentRegistration>>> =
        repository.observeMyRegistrations(currentUserId).toUiState("registrations")

    val myTransactions: StateFlow<UiState<List<WalletTransaction>>> =
        repository.observeMyTransactions(currentUserId).toUiState("transactions")

    val myWithdrawals: StateFlow<UiState<List<WithdrawalRequest>>> =
        repository.observeMyWithdrawals(currentUserId).toUiState("withdrawals")

    val myReferrals: StateFlow<UiState<List<ReferralRecord>>> =
        repository.observeMyReferrals(currentUserId).toUiState("referrals")

    val notifications: StateFlow<UiState<List<AppNotification>>> =
        repository.observeNotifications(currentUserId).toUiState("notifications")

    val recentWinners: StateFlow<UiState<List<TournamentWinner>>> =
        repository.observeRecentWinners().toUiState("winners")

    val matchResults: StateFlow<UiState<List<MatchResult>>> =
        repository.observeMatchResults().toUiState("results")

    val appSettings: StateFlow<AppSettings> =
        repository.observeAppSettings()
            .catch { error ->
                if (error is CancellationException) throw error
                emit(AppSettings())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = AppSettings()
            )

    val myReports: StateFlow<UiState<List<FairPlayReport>>> =
        repository.observeMyReports(currentUserId).toUiState("reports")

    val joinedTournamentIds: StateFlow<Set<String>> =
        myRegistrations.map { state ->
            if (state is UiState.Success) state.data.map { it.tournamentId }.toSet() else emptySet()
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val unreadUpdateAvailable: StateFlow<Boolean> =
        combine(appSettings) { (settings) ->
            settings.latestVersionCode > 1L && settings.apkDownloadUrl.startsWith("https://")
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), false)

    fun setVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsManager.setVibrationEnabled(enabled)
            if (enabled) hapticsAndSound.triggerCoinTap(FeedbackSettings(vibrationEnabled = true, soundEnabled = false))
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsManager.setSoundEnabled(enabled)
            if (enabled) hapticsAndSound.triggerCoinTap(FeedbackSettings(vibrationEnabled = false, soundEnabled = true))
        }
    }

    fun dismissJoinSuccessDialog() {
        _joinSuccessTournament.value = null
    }

    fun updateProfile(displayName: String, inGameName: String, inGameUid: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updatePlayerGameDetails(displayName, inGameName, inGameUid)
            _isBusy.value = false
            res.fold(
                onSuccess = { _events.tryEmit("Profile saved successfully.") },
                onFailure = { _events.tryEmit(it.localizedMessage ?: "Failed to save profile") }
            )
        }
    }

    fun joinTournament(tournament: Tournament, inGameUid: String, playerName: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.joinTournament(
                tournament = tournament,
                inGameUid = inGameUid,
                playerName = playerName,
                paidContestsEnabled = appSettings.value.paidContestsEnabled
            )
            _isBusy.value = false
            res.fold(
                onSuccess = {
                    hapticsAndSound.triggerJoinMatch(feedbackSettings.value)
                    _joinSuccessTournament.value = tournament
                    _events.tryEmit("Joined ${tournament.title}! Room notifications enabled.")
                },
                onFailure = { _events.tryEmit(it.localizedMessage ?: "Unable to join tournament") }
            )
        }
    }

    fun submitMatchResultFallback(
        tournament: Tournament,
        inGameUid: String,
        playerName: String,
        killCount: Long,
        isWinner: Boolean,
        evidenceNote: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.submitFallbackMatchResult(
                tournament = tournament,
                inGameUid = inGameUid,
                playerName = playerName,
                killCount = killCount,
                isWinner = isWinner,
                evidenceNote = evidenceNote
            )
            _isBusy.value = false
            res.fold(
                onSuccess = {
                    hapticsAndSound.triggerRewardOrResult(feedbackSettings.value)
                    _events.tryEmit("Match result submitted! Admin will verify kills before HKR FF Coins are credited.")
                },
                onFailure = { _events.tryEmit(it.localizedMessage ?: "Failed to submit result") }
            )
        }
    }

    fun requestCoinTopUp(coins: Long, paymentMethod: String, paymentReference: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.submitCoinPurchaseRequest(coins, paymentMethod, paymentReference)
            _isBusy.value = false
            res.fold(
                onSuccess = {
                    hapticsAndSound.triggerCoinTap(feedbackSettings.value)
                    _events.tryEmit("Top-up submitted for gateway/admin verification.")
                },
                onFailure = { _events.tryEmit(it.localizedMessage ?: "Top-up request failed") }
            )
        }
    }

    fun requestWithdrawal(coins: Long, method: String, details: String, playerName: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.submitWithdrawalRequest(
                coins = coins,
                paymentMethod = method,
                paymentDetails = details,
                playerName = playerName,
                paidContestsEnabled = appSettings.value.paidContestsEnabled
            )
            _isBusy.value = false
            res.fold(
                onSuccess = {
                    hapticsAndSound.triggerCoinTap(feedbackSettings.value)
                    _events.tryEmit("Withdrawal request submitted ($coins HKR FF Coins).")
                },
                onFailure = { _events.tryEmit(it.localizedMessage ?: "Withdrawal request failed") }
            )
        }
    }

    fun claimReferral(code: String, playerName: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.claimReferralCode(code, playerName)
            _isBusy.value = false
            res.fold(
                onSuccess = {
                    hapticsAndSound.triggerRewardOrResult(feedbackSettings.value)
                    _events.tryEmit("Referral code submitted for anti-fraud verification (10 Bonus HKR FF Coins).")
                },
                onFailure = { _events.tryEmit(it.localizedMessage ?: "Referral claim failed") }
            )
        }
    }

    fun submitFairPlayReport(reportedUid: String, tournamentId: String, reason: String, details: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.submitFairPlayReport(reportedUid, tournamentId, reason, details)
            _isBusy.value = false
            res.fold(
                onSuccess = { _events.tryEmit("Fair-Play report sent to tournament admins.") },
                onFailure = { _events.tryEmit(it.localizedMessage ?: "Failed to submit report") }
            )
        }
    }

    fun downloadOfficialApk(url: String, versionName: String) {
        if (url.isBlank()) {
            _events.tryEmit("Official APK release URL has not been published by Admin yet.")
            return
        }
        downloadJob?.cancel()
        downloadJob = viewModelScope.launch {
            apkDownloader.startOfficialDownload(url, versionName).collect { state ->
                _apkDownloadState.value = state
                when (state) {
                    is ApkDownloadState.Completed -> _events.tryEmit("Official APK v$versionName downloaded to Downloads.")
                    is ApkDownloadState.Failed -> _events.tryEmit(state.reason)
                    else -> Unit
                }
            }
        }
    }

    fun openDownloadsFolder() {
        try {
            apkDownloader.openDownloadsFolder()
        } catch (_: Exception) {
            _events.tryEmit("Open your device Files/Downloads app to view the downloaded APK.")
        }
    }

    fun openReleasePage(url: String) {
        if (!apkDownloader.openExternalReleaseUrl(url)) {
            _events.tryEmit("Valid HTTPS release URL required.")
        }
    }

    fun emitNotice(message: String) {
        _events.tryEmit(message)
    }
}
