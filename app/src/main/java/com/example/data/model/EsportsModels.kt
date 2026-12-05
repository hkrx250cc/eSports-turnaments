package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class TournamentMode(val label: String) {
    FULL_MAP("Full Map"),
    CS_HEADSHOT("CS Headshot"),
    CS_BODY_SHOTS("CS Body Shots");

    companion object {
        fun fromRaw(raw: String): TournamentMode =
            entries.firstOrNull { it.name == raw } ?: FULL_MAP
    }
}

enum class TeamFormat(val label: String) {
    SOLO("Solo"),
    DUO("Duo"),
    SQUAD("Squad"),
    ONE_V_ONE("1v1"),
    TWO_V_TWO("2v2");

    companion object {
        fun fromRaw(raw: String): TeamFormat =
            entries.firstOrNull { it.name == raw } ?: SOLO
    }
}

enum class EntryType(val label: String) {
    FREE("Free"),
    PAID("Paid");

    companion object {
        fun fromRaw(raw: String): EntryType =
            entries.firstOrNull { it.name == raw } ?: FREE
    }
}

enum class TournamentStatus(val label: String) {
    UPCOMING("Upcoming"),
    LIVE("Live"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled");

    companion object {
        fun fromRaw(raw: String): TournamentStatus =
            entries.firstOrNull { it.name == raw } ?: UPCOMING
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val inGameName: String = "",
    val inGameUid: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val referralCode: String = "",
    val referredBy: String = "",
    val referralClaimed: Boolean = false,
    val blocked: Boolean = false,
    val devicePlatform: String = "ANDROID_MOBILE",
    val fcmToken: String = "",
    val matchesPlayed: Long = 0L,
    val totalKills: Long = 0L,
    val totalWins: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminRole(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val role: String = "SUPER_ADMIN",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Tournament(
    @DocumentId val id: String = "",
    val title: String = "",
    val gameName: String = "Free Fire MAX",
    val mode: String = TournamentMode.FULL_MAP.name,
    val teamFormat: String = TeamFormat.SOLO.name,
    val entryType: String = EntryType.FREE.name,
    val entryFee: Long = 0L,
    val prizePool: Long = 0L,
    val perKillReward: Long = 10L,
    val winBonus: Long = 20L,
    val maxPlayers: Long = 48L,
    val joinedPlayers: Long = 0L,
    val matchTime: String = "",
    val status: String = TournamentStatus.UPCOMING.name,
    val roomId: String = "",
    val roomPassword: String = "",
    val rulesSummary: String = "",
    val mobileOnly: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TournamentRegistration(
    @DocumentId val id: String = "",
    val tournamentId: String = "",
    val tournamentTitle: String = "",
    val userId: String = "",
    val playerName: String = "",
    val inGameUid: String = "",
    val mode: String = TournamentMode.FULL_MAP.name,
    val entryFeePaid: Long = 0L,
    val killsReported: Long = 0L,
    val verifiedKills: Long = 0L,
    val matchWinner: Boolean = false,
    val killsVerified: Boolean = false,
    val rewardCredited: Long = 0L,
    val status: String = "REGISTERED",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Wallet(
    @DocumentId val id: String = "",
    val userId: String = "",
    val depositBalance: Long = 0L,
    val winningBalance: Long = 0L,
    val bonusBalance: Long = 0L,
    val totalCoins: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WalletTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = "DEPOSIT",
    val amount: Long = 0L,
    val paymentMethod: String = "UPI",
    val paymentReference: String = "",
    val description: String = "",
    val status: String = "PENDING_VERIFICATION",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WithdrawalRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val playerName: String = "",
    val coins: Long = 0L,
    val paymentMethod: String = "UPI",
    val paymentDetails: String = "",
    val status: String = "PENDING",
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReferralRecord(
    @DocumentId val id: String = "",
    val referrerUid: String = "",
    val referredUid: String = "",
    val referredName: String = "",
    val referralCode: String = "",
    val bonusCoins: Long = 10L,
    val status: String = "PENDING",
    val antiFraudFlag: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReferralCodeLookup(
    @DocumentId val id: String = "",
    val code: String = "",
    val ownerUid: String = "",
    val ownerName: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "ANNOUNCEMENT",
    val tournamentId: String = "",
    val targetUserId: String = "ALL",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TournamentWinner(
    @DocumentId val id: String = "",
    val tournamentId: String = "",
    val tournamentTitle: String = "",
    val userId: String = "",
    val winnerName: String = "",
    val mode: String = TournamentMode.FULL_MAP.name,
    val kills: Long = 0L,
    val prizeCoins: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppSettings(
    @DocumentId val id: String = "",
    val latestApkVersion: String = "1.0.0",
    val latestVersionCode: Long = 1L,
    val apkDownloadUrl: String = "",
    val releaseNotes: String = "Official Android mobile release. Fair-play mobile-only verification enabled.",
    val upiId: String = "esportstournament@upi",
    val upiMerchantName: String = "Free Fire Tournament Official",
    val paidContestsEnabled: Boolean = false,
    val complianceNotice: String = "1 Coin = ₹1 display value. Paid contests, gateway payouts & cash redemptions activate only after legal, platform & payment-webhook compliance approval.",
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FairPlayReport(
    @DocumentId val id: String = "",
    val reporterUid: String = "",
    val reportedPlayerUid: String = "",
    val tournamentId: String = "",
    val reason: String = "",
    val details: String = "",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MatchResult(
    @DocumentId val id: String = "",
    val tournamentId: String = "",
    val tournamentTitle: String = "",
    val matchId: String = "",
    val userId: String = "",
    val playerName: String = "",
    val inGameUid: String = "",
    val mode: String = TournamentMode.FULL_MAP.name,
    val killCount: Long = 0L,
    val winLose: String = "LOSE",
    val rewardCoins: Long = 0L,
    val verificationStatus: String = "PENDING_APPROVAL",
    val source: String = "PLAYER_FALLBACK",
    val evidenceNote: String = "",
    val adminNote: String = "",
    val verifiedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
