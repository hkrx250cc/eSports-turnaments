package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.auth.AuthHelper
import com.example.data.model.AdminRole
import com.example.data.integration.ResultIntegrationEngine
import com.example.data.model.AppNotification
import com.example.data.model.AppSettings
import com.example.data.model.FairPlayReport
import com.example.data.model.MatchResult
import com.example.data.model.ReferralCodeLookup
import com.example.data.model.ReferralRecord
import com.example.data.model.Tournament
import com.example.data.model.TournamentRegistration
import com.example.data.model.TournamentWinner
import com.example.data.model.UserProfile
import com.example.data.model.Wallet
import com.example.data.model.WalletTransaction
import com.example.data.model.WithdrawalRequest
import com.example.fcm.EsportsMessagingService
import com.example.util.OperationType
import com.example.util.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest
import java.util.UUID

class EsportsRepository(
    val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Google Sign-In required before accessing Firestore.")

    private fun generateReferralCode(uid: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(uid.toByteArray())
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val suffix = (0 until 6).joinToString("") { idx ->
            val byteVal = digest[idx].toInt() and 0xFF
            alphabet[byteVal % alphabet.length].toString()
        }
        return "ES$suffix"
    }

    suspend fun ensureUserSession(firebaseUser: FirebaseUser): Result<Unit> {
        val uid = firebaseUser.uid
        return try {
            val userRef = db.collection("users").document(uid)
            val walletRef = db.collection("wallets").document(uid)
            val userSnap = userRef.get().await()

            if (!userSnap.exists()) {
                val referralCode = generateReferralCode(uid)
                val codeRef = db.collection("referral_codes").document(referralCode)
                val displayName = (firebaseUser.displayName?.takeIf { it.isNotBlank() } ?: "Esports Player")
                    .take(60)
                val email = (firebaseUser.email ?: "").take(120)
                val photoUrl = (firebaseUser.photoUrl?.toString() ?: "").take(500)

                val batch = db.batch()
                val userPayload = mapOf(
                    "userId" to uid,
                    "displayName" to displayName,
                    "inGameName" to displayName.take(30),
                    "inGameUid" to "",
                    "email" to email,
                    "photoUrl" to photoUrl,
                    "referralCode" to referralCode,
                    "referredBy" to "",
                    "referralClaimed" to false,
                    "blocked" to false,
                    "devicePlatform" to "ANDROID_MOBILE",
                    "fcmToken" to "",
                    "matchesPlayed" to 0L,
                    "totalKills" to 0L,
                    "totalWins" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(userRef, userPayload)

                val walletPayload = mapOf(
                    "userId" to uid,
                    "depositBalance" to 0L,
                    "winningBalance" to 0L,
                    "bonusBalance" to 0L,
                    "totalCoins" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(walletRef, walletPayload)

                val codePayload = mapOf(
                    "code" to referralCode,
                    "ownerUid" to uid,
                    "ownerName" to displayName,
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                batch.set(codeRef, codePayload)
                batch.commit().await()
            } else if (!walletRef.get().await().exists()) {
                walletRef.set(
                    mapOf(
                        "userId" to uid,
                        "depositBalance" to 0L,
                        "winningBalance" to 0L,
                        "bonusBalance" to 0L,
                        "totalCoins" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            if (firebaseUser.isEmailVerified &&
                firebaseUser.email.equals(AuthHelper.SUPER_ADMIN_EMAIL, ignoreCase = false)
            ) {
                val adminRef = db.collection("admins").document(uid)
                if (!adminRef.get().await().exists()) {
                    adminRef.set(
                        mapOf(
                            "userId" to uid,
                            "email" to AuthHelper.SUPER_ADMIN_EMAIL,
                            "role" to "SUPER_ADMIN",
                            "active" to true,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
                val settingsRef = db.collection("app_settings").document("global")
                if (!settingsRef.get().await().exists()) {
                    settingsRef.set(
                        mapOf(
                            "latestApkVersion" to "1.0.0",
                            "latestVersionCode" to 1L,
                            "apkDownloadUrl" to "",
                            "releaseNotes" to "Official Android mobile release. Anti-cheat & Fair Play rules active.",
                            "upiId" to "esportstournament@upi",
                            "upiMerchantName" to "Free Fire Tournament Official",
                            "paidContestsEnabled" to false,
                            "complianceNotice" to "1 Coin = ₹1 display value. Paid contests & cash redemptions activate only after legal, platform & payment-webhook compliance verification.",
                            "updatedBy" to uid,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            try {
                val token = FirebaseMessaging.getInstance().token.await()
                if (token.isNotBlank()) {
                    userRef.update(
                        mapOf(
                            "fcmToken" to token.take(350),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
                FirebaseMessaging.getInstance().subscribeToTopic("all_players")
            } catch (_: Exception) {
                // FCM token registration may be unavailable in offline/headless environments
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid")
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> =
        db.collection("users").document(userId).snapshots().map { snap ->
            snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }

    fun observeAdminRole(userId: String): Flow<AdminRole?> =
        db.collection("admins").document(userId).snapshots().map { snap ->
            snap.toObject(AdminRole::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }

    fun observeWallet(userId: String): Flow<Wallet?> =
        db.collection("wallets").document(userId).snapshots().map { snap ->
            snap.toObject(Wallet::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }

    fun observeTournaments(): Flow<List<Tournament>> =
        db.collection("tournaments").snapshots().map { snap ->
            snap.toObjects(Tournament::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }

    fun observeMyRegistrations(userId: String): Flow<List<TournamentRegistration>> =
        db.collection("registrations").whereEqualTo("userId", userId).snapshots().map { snap ->
            snap.toObjects(TournamentRegistration::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }

    fun observeMyTransactions(userId: String): Flow<List<WalletTransaction>> =
        db.collection("transactions").whereEqualTo("userId", userId).snapshots().map { snap ->
            snap.toObjects(WalletTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }

    fun observeMyWithdrawals(userId: String): Flow<List<WithdrawalRequest>> =
        db.collection("withdrawals").whereEqualTo("userId", userId).snapshots().map { snap ->
            snap.toObjects(WithdrawalRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }

    fun observeMyReferrals(userId: String): Flow<List<ReferralRecord>> =
        db.collection("referrals").whereEqualTo("referrerUid", userId).snapshots().map { snap ->
            snap.toObjects(ReferralRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }

    fun observeNotifications(userId: String): Flow<List<AppNotification>> =
        db.collection("notifications").whereIn("targetUserId", listOf(userId, "ALL")).snapshots().map { snap ->
            snap.toObjects(AppNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }

    fun observeRecentWinners(): Flow<List<TournamentWinner>> =
        db.collection("winners").snapshots().map { snap ->
            snap.toObjects(TournamentWinner::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }

    fun observeAppSettings(): Flow<AppSettings> =
        db.collection("app_settings").document("global").snapshots().map { snap ->
            snap.toObject(AppSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: AppSettings()
        }

    fun observeMyReports(userId: String): Flow<List<FairPlayReport>> =
        db.collection("fair_play_reports").whereEqualTo("reporterUid", userId).snapshots().map { snap ->
            snap.toObjects(FairPlayReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }

    fun observeMatchResults(): Flow<List<MatchResult>> =
        db.collection("results").snapshots().map { snap ->
            snap.toObjects(MatchResult::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }

    suspend fun updatePlayerGameDetails(displayName: String, inGameName: String, inGameUid: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            require(displayName.trim().length in 1..60) { "Player name must be 1-60 characters." }
            require(inGameName.trim().length <= 40) { "In-game name max 40 characters." }
            require(inGameUid.trim().length <= 40) { "In-game UID max 40 characters." }

            db.collection("users").document(uid).update(
                mapOf(
                    "displayName" to displayName.trim(),
                    "inGameName" to inGameName.trim(),
                    "inGameUid" to inGameUid.trim(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinTournament(
        tournament: Tournament,
        inGameUid: String,
        playerName: String,
        paidContestsEnabled: Boolean
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val regId = "${tournament.id}_$uid"
        return try {
            require(inGameUid.trim().length in 1..40) { "Enter your valid Mobile Game UID (1-40 chars)." }
            require(playerName.trim().length in 1..60) { "Player name required." }
            if (tournament.entryFee > 0L && !paidContestsEnabled) {
                return Result.failure(
                    IllegalStateException("Paid entry contests are locked pending legal, platform & payment-webhook compliance approval.")
                )
            }

            db.runTransaction { tx ->
                val tourRef = db.collection("tournaments").document(tournament.id)
                val regRef = db.collection("registrations").document(regId)
                val walletRef = db.collection("wallets").document(uid)

                val tourSnap = tx.get(tourRef)
                val regSnap = tx.get(regRef)
                val walletSnap = tx.get(walletRef)

                if (!tourSnap.exists()) throw IllegalStateException("Tournament not found.")
                if (regSnap.exists()) throw IllegalStateException("You already joined this tournament.")

                val status = tourSnap.getString("status") ?: "UPCOMING"
                val joined = tourSnap.getLong("joinedPlayers") ?: 0L
                val max = tourSnap.getLong("maxPlayers") ?: 0L
                val fee = tourSnap.getLong("entryFee") ?: 0L

                if (status != "UPCOMING") throw IllegalStateException("Registration closed for this match.")
                if (joined >= max) throw IllegalStateException("Tournament slots are full.")

                if (fee > 0L) {
                    val dep = walletSnap.getLong("depositBalance") ?: 0L
                    val win = walletSnap.getLong("winningBalance") ?: 0L
                    val bon = walletSnap.getLong("bonusBalance") ?: 0L
                    val total = dep + win + bon
                    if (total < fee) throw IllegalStateException("Insufficient coins. Required: $fee Coins.")

                    var rem = fee
                    val depUsed = minOf(dep, rem)
                    rem -= depUsed
                    val bonUsed = minOf(bon, rem)
                    rem -= bonUsed
                    val winUsed = minOf(win, rem)
                    rem -= winUsed
                    if (rem > 0L) throw IllegalStateException("Insufficient balance.")
                    val newDep = dep - depUsed
                    val newBon = bon - bonUsed
                    val newWin = win - winUsed
                    val newTotal = newDep + newBon + newWin

                    tx.update(
                        walletRef,
                        mapOf(
                            "depositBalance" to newDep,
                            "bonusBalance" to newBon,
                            "winningBalance" to newWin,
                            "totalCoins" to newTotal,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )

                    val txRef = db.collection("transactions").document("tx_${UUID.randomUUID().toString().replace("-", "").take(16)}")
                    tx.set(
                        txRef,
                        mapOf(
                            "userId" to uid,
                            "type" to "ENTRY_FEE",
                            "amount" to fee,
                            "paymentMethod" to "WALLET",
                            "paymentReference" to tournament.id,
                            "description" to "Entry fee: ${tournament.title}",
                            "status" to "COMPLETED",
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                tx.set(
                    regRef,
                    mapOf(
                        "tournamentId" to tournament.id,
                        "tournamentTitle" to tournament.title,
                        "userId" to uid,
                        "playerName" to playerName.trim(),
                        "inGameUid" to inGameUid.trim(),
                        "mode" to tournament.mode,
                        "entryFeePaid" to fee,
                        "killsReported" to 0L,
                        "verifiedKills" to 0L,
                        "matchWinner" to false,
                        "killsVerified" to false,
                        "rewardCredited" to 0L,
                        "status" to "REGISTERED",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                tx.update(
                    tourRef,
                    mapOf(
                        "joinedPlayers" to joined + 1L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()

            try {
                EsportsMessagingService.subscribeTournamentTopic(tournament.id)
            } catch (_: Exception) {
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "registrations/$regId")
            Result.failure(e)
        }
    }

    suspend fun submitCoinPurchaseRequest(
        coins: Long,
        paymentMethod: String,
        paymentReference: String
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val txId = "dep_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        return try {
            require(coins in listOf(10L, 20L, 50L, 100L, 200L, 500L, 1000L, 5000L)) {
                "Select a valid coin package."
            }
            require(paymentMethod in listOf("UPI", "QR_CODE", "GATEWAY")) {
                "Invalid payment method."
            }
            require(paymentReference.trim().length in 4..120) {
                "Enter a valid UPI UTR / Gateway Transaction Reference (4-120 chars)."
            }

            db.collection("transactions").document(txId).set(
                mapOf(
                    "userId" to uid,
                    "type" to "DEPOSIT",
                    "amount" to coins,
                    "paymentMethod" to paymentMethod,
                    "paymentReference" to paymentReference.trim(),
                    "description" to "Coin top-up ($coins Coins) awaiting verified webhook/admin approval",
                    "status" to "PENDING_VERIFICATION",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "transactions/$txId")
            Result.failure(e)
        }
    }

    suspend fun submitWithdrawalRequest(
        coins: Long,
        paymentMethod: String,
        paymentDetails: String,
        playerName: String,
        paidContestsEnabled: Boolean
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        if (!paidContestsEnabled) {
            return Result.failure(
                IllegalStateException("Cash withdrawals activate only after legal, platform & payment-gateway compliance approval.")
            )
        }
        val wid = "wd_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        return try {
            require(coins in listOf(20L, 50L, 100L, 500L, 1000L, 5000L)) {
                "Select a supported withdrawal tier (20, 50, 100, 500, 1000, or 5000 Coins)."
            }
            require(paymentMethod in listOf("UPI", "BANK_TRANSFER")) { "Select UPI or Bank Transfer." }
            require(paymentDetails.trim().length in 4..140) { "Enter valid UPI ID or Bank details (4-140 chars)." }

            db.runTransaction { tx ->
                val walletRef = db.collection("wallets").document(uid)
                val walletSnap = tx.get(walletRef)
                val dep = walletSnap.getLong("depositBalance") ?: 0L
                val win = walletSnap.getLong("winningBalance") ?: 0L
                val bon = walletSnap.getLong("bonusBalance") ?: 0L

                if (win < coins) {
                    throw IllegalStateException("Only verified winnings can be withdrawn. Available winnings: $win Coins.")
                }

                val newWin = win - coins
                tx.update(
                    walletRef,
                    mapOf(
                        "winningBalance" to newWin,
                        "totalCoins" to (dep + bon + newWin),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                val wRef = db.collection("withdrawals").document(wid)
                tx.set(
                    wRef,
                    mapOf(
                        "userId" to uid,
                        "playerName" to playerName.ifBlank { "Player" }.take(60),
                        "coins" to coins,
                        "paymentMethod" to paymentMethod,
                        "paymentDetails" to paymentDetails.trim(),
                        "status" to "PENDING",
                        "adminNote" to "",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                val txRef = db.collection("transactions").document("tx_$wid")
                tx.set(
                    txRef,
                    mapOf(
                        "userId" to uid,
                        "type" to "WITHDRAWAL",
                        "amount" to coins,
                        "paymentMethod" to "WALLET",
                        "paymentReference" to wid,
                        "description" to "Withdrawal request: $coins Coins via $paymentMethod",
                        "status" to "PENDING_VERIFICATION",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "withdrawals/$wid")
            Result.failure(e)
        }
    }

    suspend fun claimReferralCode(rawCode: String, playerName: String): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val code = rawCode.trim().uppercase()
        return try {
            require(code.length in 4..16 && code.matches(Regex("^[A-Z0-9]+$"))) {
                "Enter a valid alphanumeric referral code."
            }
            val userSnap = db.collection("users").document(uid).get().await()
            if (userSnap.getString("referredBy")?.isNotBlank() == true) {
                return Result.failure(IllegalStateException("One referral code allowed per account."))
            }
            if (userSnap.getString("referralCode") == code) {
                return Result.failure(IllegalStateException("Self-referral is blocked by anti-fraud policy."))
            }

            val codeSnap = db.collection("referral_codes").document(code).get().await()
            if (!codeSnap.exists()) {
                return Result.failure(IllegalStateException("Referral code not found."))
            }
            val lookup = codeSnap.toObject(ReferralCodeLookup::class.java)
                ?: return Result.failure(IllegalStateException("Invalid referral code."))
            if (!lookup.active || lookup.ownerUid == uid) {
                return Result.failure(IllegalStateException("Referral code cannot be redeemed on this account."))
            }

            val refSnap = db.collection("referrals").document(uid).get().await()
            if (refSnap.exists()) {
                return Result.failure(IllegalStateException("Referral reward already submitted for this account."))
            }

            val batch = db.batch()
            batch.set(
                db.collection("referrals").document(uid),
                mapOf(
                    "referrerUid" to lookup.ownerUid,
                    "referredUid" to uid,
                    "referredName" to playerName.ifBlank { "Player" }.take(60),
                    "referralCode" to code,
                    "bonusCoins" to 10L,
                    "status" to "PENDING",
                    "antiFraudFlag" to "PENDING_ADMIN_CHECK",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "referredBy" to code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "referrals/$uid")
            Result.failure(e)
        }
    }

    suspend fun submitFairPlayReport(
        reportedPlayerUid: String,
        tournamentId: String,
        reason: String,
        details: String
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val reportId = "rep_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        return try {
            require(reportedPlayerUid.trim().length in 2..128) { "Enter suspect Player UID or IGN." }
            require(reason.trim().length in 3..80) { "Select a violation reason." }
            require(details.trim().length in 3..400) { "Provide match details (3-400 chars)." }

            db.collection("fair_play_reports").document(reportId).set(
                mapOf(
                    "reporterUid" to uid,
                    "reportedPlayerUid" to reportedPlayerUid.trim(),
                    "tournamentId" to tournamentId.trim().ifBlank { "GENERAL" },
                    "reason" to reason.trim(),
                    "details" to details.trim(),
                    "status" to "OPEN",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "fair_play_reports/$reportId")
            Result.failure(e)
        }
    }

    suspend fun submitFallbackMatchResult(
        tournament: Tournament,
        inGameUid: String,
        playerName: String,
        killCount: Long,
        isWinner: Boolean,
        evidenceNote: String
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val resultId = "${tournament.id}_$uid"
        return try {
            require(killCount in 0L..100L) { "Kill count must be between 0 and 100." }
            require(inGameUid.trim().length in 1..40) { "In-game UID required." }
            val existingResult = db.collection("results").document(resultId).get().await()
            if (existingResult.exists()) {
                return Result.failure(IllegalStateException("Result already submitted for this match. Awaiting or completed verification."))
            }

            val previewReward = ResultIntegrationEngine.computeRewardPreview(tournament, killCount, isWinner)
            val batch = db.batch()
            batch.set(
                db.collection("results").document(resultId),
                mapOf(
                    "tournamentId" to tournament.id,
                    "tournamentTitle" to tournament.title,
                    "matchId" to ResultIntegrationEngine.buildMatchId(tournament.id),
                    "userId" to uid,
                    "playerName" to playerName.trim().ifBlank { "Player" }.take(60),
                    "inGameUid" to inGameUid.trim().take(40),
                    "mode" to tournament.mode,
                    "killCount" to killCount,
                    "winLose" to if (isWinner) "WIN" else "LOSE",
                    "rewardCoins" to previewReward,
                    "verificationStatus" to "PENDING_APPROVAL",
                    "source" to "PLAYER_FALLBACK",
                    "evidenceNote" to evidenceNote.trim().take(300),
                    "adminNote" to "",
                    "verifiedBy" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val regRef = db.collection("registrations").document(resultId)
            batch.update(
                regRef,
                mapOf(
                    "killsReported" to killCount,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "results/$resultId")
            Result.failure(e)
        }
    }
}
