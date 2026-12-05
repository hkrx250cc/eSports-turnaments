package com.example.data.repository

import android.net.Uri
import com.example.data.integration.ResultIntegrationEngine
import com.example.data.model.EntryType
import com.example.data.model.FairPlayReport
import com.example.data.model.MatchResult
import com.example.data.model.ReferralRecord
import com.example.data.model.TeamFormat
import com.example.data.model.Tournament
import com.example.data.model.TournamentMode
import com.example.data.model.TournamentRegistration
import com.example.data.model.UserProfile
import com.example.data.model.WalletTransaction
import com.example.data.model.WithdrawalRequest
import com.example.util.OperationType
import com.example.util.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class AdminRepository(
    private val db: FirebaseFirestore,
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()
) {
    private val auth = Firebase.auth

    private fun requireAdminUid(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Admin must be signed in.")

    fun observeAllUsers(): Flow<List<UserProfile>> =
        db.collection("users").snapshots().map { snap ->
            snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }

    fun observeAllRegistrations(): Flow<List<TournamentRegistration>> =
        db.collection("registrations").snapshots().map { snap ->
            snap.toObjects(TournamentRegistration::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }

    fun observeAllTransactions(): Flow<List<WalletTransaction>> =
        db.collection("transactions").snapshots().map { snap ->
            snap.toObjects(WalletTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }

    fun observeAllWithdrawals(): Flow<List<WithdrawalRequest>> =
        db.collection("withdrawals").snapshots().map { snap ->
            snap.toObjects(WithdrawalRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }

    fun observeAllReferrals(): Flow<List<ReferralRecord>> =
        db.collection("referrals").snapshots().map { snap ->
            snap.toObjects(ReferralRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }

    fun observeAllReports(): Flow<List<FairPlayReport>> =
        db.collection("fair_play_reports").snapshots().map { snap ->
            snap.toObjects(FairPlayReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }

    fun observeAllResults(): Flow<List<MatchResult>> =
        db.collection("results").snapshots().map { snap ->
            snap.toObjects(MatchResult::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }

    suspend fun createOrUpdateTournament(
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
    ): Result<Unit> {
        val adminUid = try { requireAdminUid() } catch (e: Exception) { return Result.failure(e) }
        val docId = existingId?.takeIf { it.isNotBlank() }
            ?: "tour_${UUID.randomUUID().toString().replace("-", "").take(14)}"
        return try {
            require(title.trim().length in 3..80) { "Title must be 3-80 characters." }
            require(gameName.trim().length in 2..50) { "Game name must be 2-50 characters." }
            require(maxPlayers in 2..100) { "Max players must be 2-100." }
            val safeFee = if (entryType == EntryType.FREE) 0L else entryFee.coerceAtLeast(1L)

            val docRef = db.collection("tournaments").document(docId)
            if (existingId.isNullOrBlank()) {
                docRef.set(
                    mapOf(
                        "title" to title.trim(),
                        "gameName" to gameName.trim(),
                        "mode" to mode.name,
                        "teamFormat" to teamFormat.name,
                        "entryType" to entryType.name,
                        "entryFee" to safeFee,
                        "prizePool" to prizePool.coerceAtLeast(0L),
                        "perKillReward" to perKillReward.coerceAtLeast(0L),
                        "winBonus" to winBonus.coerceAtLeast(0L),
                        "maxPlayers" to maxPlayers,
                        "joinedPlayers" to 0L,
                        "matchTime" to matchTime.trim().ifBlank { "Today, 8:00 PM IST" },
                        "status" to status,
                        "roomId" to "",
                        "roomPassword" to "",
                        "rulesSummary" to rulesSummary.trim().ifBlank { "Mobile players only. No hacks/emulators." },
                        "mobileOnly" to true,
                        "createdBy" to adminUid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "title" to title.trim(),
                        "gameName" to gameName.trim(),
                        "mode" to mode.name,
                        "teamFormat" to teamFormat.name,
                        "entryType" to entryType.name,
                        "entryFee" to safeFee,
                        "prizePool" to prizePool.coerceAtLeast(0L),
                        "perKillReward" to perKillReward.coerceAtLeast(0L),
                        "winBonus" to winBonus.coerceAtLeast(0L),
                        "maxPlayers" to maxPlayers,
                        "matchTime" to matchTime.trim(),
                        "status" to status,
                        "rulesSummary" to rulesSummary.trim(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()

                val regs = db.collection("registrations")
                    .whereEqualTo("tournamentId", docId)
                    .get()
                    .await()
                val targetUids = regs.documents.mapNotNull { it.getString("userId") }.distinct()
                if (targetUids.isNotEmpty()) {
                    val batch = db.batch()
                    targetUids.forEach { targetUid ->
                        val nRef = db.collection("notifications").document("notif_${UUID.randomUUID().toString().replace("-", "").take(14)}")
                        batch.set(
                            nRef,
                            mapOf(
                                "title" to "MATCH DETAILS UPDATED!",
                                "body" to "${title.trim()} • Time: ${matchTime.trim()} • Status: $status",
                                "category" to "ROOM_UPDATE",
                                "tournamentId" to docId,
                                "targetUserId" to targetUid,
                                "createdBy" to adminUid,
                                "createdAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                    batch.commit().await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "tournaments/$docId")
            Result.failure(e)
        }
    }

    suspend fun deleteTournament(tournamentId: String): Result<Unit> {
        return try {
            requireAdminUid()
            db.collection("tournaments").document(tournamentId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "tournaments/$tournamentId")
            Result.failure(e)
        }
    }

    suspend fun publishStarterSeason(): Result<Unit> {
        val adminUid = try { requireAdminUid() } catch (e: Exception) { return Result.failure(e) }
        return try {
            val batch = db.batch()
            val starters = listOf(
                Triple("starter_fullmap_solo", "Bermuda Solo Showdown", listOf(TournamentMode.FULL_MAP.name, TeamFormat.SOLO.name, EntryType.FREE.name, 0L, 250L, 10L, 20L, 48L, "UPCOMING")),
                Triple("starter_fullmap_duo", "Purgatory Duo Cup", listOf(TournamentMode.FULL_MAP.name, TeamFormat.DUO.name, EntryType.PAID.name, 20L, 600L, 10L, 20L, 48L, "UPCOMING")),
                Triple("starter_fullmap_squad", "Grand Squad Championship", listOf(TournamentMode.FULL_MAP.name, TeamFormat.SQUAD.name, EntryType.PAID.name, 50L, 1500L, 10L, 20L, 48L, "LIVE")),
                Triple("starter_cs_headshot_1v1", "1v1 CS Headshot Duel", listOf(TournamentMode.CS_HEADSHOT.name, TeamFormat.ONE_V_ONE.name, EntryType.FREE.name, 0L, 100L, 10L, 20L, 2L, "UPCOMING")),
                Triple("starter_cs_headshot_2v2", "2v2 CS Headshot Masters", listOf(TournamentMode.CS_HEADSHOT.name, TeamFormat.TWO_V_TWO.name, EntryType.PAID.name, 30L, 200L, 10L, 20L, 4L, "UPCOMING")),
                Triple("starter_cs_bodyshots_1v1", "1v1 CS Body Shots Arena", listOf(TournamentMode.CS_BODY_SHOTS.name, TeamFormat.ONE_V_ONE.name, EntryType.PAID.name, 20L, 150L, 10L, 20L, 2L, "UPCOMING"))
            )
            starters.forEachIndexed { idx, (id, title, cfg) ->
                batch.set(
                    db.collection("tournaments").document(id),
                    mapOf(
                        "title" to title,
                        "gameName" to "Free Fire MAX",
                        "mode" to cfg[0],
                        "teamFormat" to cfg[1],
                        "entryType" to cfg[2],
                        "entryFee" to cfg[3],
                        "prizePool" to cfg[4],
                        "perKillReward" to cfg[5],
                        "winBonus" to cfg[6],
                        "maxPlayers" to cfg[7],
                        "joinedPlayers" to 0L,
                        "matchTime" to "Today, ${7 + idx}:00 PM IST",
                        "status" to cfg[8],
                        "roomId" to "",
                        "roomPassword" to "",
                        "rulesSummary" to "Android Mobile only. No hacks, no emulators, no team-up. Admin verification required.",
                        "mobileOnly" to true,
                        "createdBy" to adminUid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "tournaments/starter")
            Result.failure(e)
        }
    }

    suspend fun updateRoomAndNotifyPlayers(
        tournament: Tournament,
        roomId: String,
        roomPassword: String,
        matchTime: String,
        status: String
    ): Result<Int> {
        val adminUid = try { requireAdminUid() } catch (e: Exception) { return Result.failure(e) }
        return try {
            db.collection("tournaments").document(tournament.id).update(
                mapOf(
                    "roomId" to roomId.trim().take(40),
                    "roomPassword" to roomPassword.trim().take(40),
                    "matchTime" to matchTime.trim().take(60),
                    "status" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val regs = db.collection("registrations")
                .whereEqualTo("tournamentId", tournament.id)
                .get()
                .await()

            val body = "Tournament: ${tournament.gameName} (${tournament.title})\nRoom ID: ${roomId.trim()}\nPassword: ${roomPassword.trim()}\nJOIN NOW!"
            val batch = db.batch()
            val targetUids = regs.documents.mapNotNull { it.getString("userId") }.distinct()

            if (targetUids.isEmpty()) {
                val nRef = db.collection("notifications").document("notif_${UUID.randomUUID().toString().replace("-", "").take(14)}")
                batch.set(
                    nRef,
                    mapOf(
                        "title" to "TOURNAMENT ROOM UPDATED!",
                        "body" to body,
                        "category" to "ROOM_UPDATE",
                        "tournamentId" to tournament.id,
                        "targetUserId" to "ALL",
                        "createdBy" to adminUid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                targetUids.forEach { targetUid ->
                    val nRef = db.collection("notifications").document("notif_${UUID.randomUUID().toString().replace("-", "").take(14)}")
                    batch.set(
                        nRef,
                        mapOf(
                            "title" to "TOURNAMENT ROOM UPDATED!",
                            "body" to body,
                            "category" to "ROOM_UPDATE",
                            "tournamentId" to tournament.id,
                            "targetUserId" to targetUid,
                            "createdBy" to adminUid,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            batch.commit().await()
            Result.success(targetUids.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "tournaments/${tournament.id}")
            Result.failure(e)
        }
    }

    suspend fun addPlayerToTournament(
        tournament: Tournament,
        userId: String,
        playerName: String,
        inGameUid: String
    ): Result<Unit> {
        try { requireAdminUid() } catch (e: Exception) { return Result.failure(e) }
        val regId = "${tournament.id}_$userId"
        return try {
            db.runTransaction { tx ->
                val tourRef = db.collection("tournaments").document(tournament.id)
                val regRef = db.collection("registrations").document(regId)
                val tourSnap = tx.get(tourRef)
                val joined = tourSnap.getLong("joinedPlayers") ?: 0L
                val max = tourSnap.getLong("maxPlayers") ?: 0L
                if (tx.get(regRef).exists()) throw IllegalStateException("Player already registered.")
                if (joined >= max) throw IllegalStateException("Tournament is full.")

                tx.set(
                    regRef,
                    mapOf(
                        "tournamentId" to tournament.id,
                        "tournamentTitle" to tournament.title,
                        "userId" to userId.trim(),
                        "playerName" to playerName.trim().ifBlank { "Player" },
                        "inGameUid" to inGameUid.trim().ifBlank { "ADMIN_ADDED" },
                        "mode" to tournament.mode,
                        "entryFeePaid" to 0L,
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
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "registrations/$regId")
            Result.failure(e)
        }
    }

    suspend fun removePlayerRegistration(registration: TournamentRegistration): Result<Unit> {
        try { requireAdminUid() } catch (e: Exception) { return Result.failure(e) }
        return try {
            db.runTransaction { tx ->
                val tourRef = db.collection("tournaments").document(registration.tournamentId)
                val regRef = db.collection("registrations").document(registration.id)
                val tourSnap = tx.get(tourRef)
                val joined = (tourSnap.getLong("joinedPlayers") ?: 0L).coerceAtLeast(1L)
                tx.delete(regRef)
                if (tourSnap.exists()) {
                    tx.update(
                        tourRef,
                        mapOf(
                            "joinedPlayers" to (joined - 1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "registrations/${registration.id}")
            Result.failure(e)
        }
    }

    suspend fun toggleUserBlocked(userId: String, blocked: Boolean): Result<Unit> {
        return try {
            requireAdminUid()
            db.collection("users").document(userId).update(
                mapOf(
                    "blocked" to blocked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$userId")
            Result.failure(e)
        }
    }

    suspend fun adjustUserCoins(userId: String, deltaCoins: Long, isCredit: Boolean, reason: String): Result<Unit> {
        try { requireAdminUid() } catch (e: Exception) { return Result.failure(e) }
        return try {
            require(deltaCoins > 0L) { "Coin amount must be positive." }
            db.runTransaction { tx ->
                val walletRef = db.collection("wallets").document(userId)
                val walletSnap = tx.get(walletRef)
                val dep = walletSnap.getLong("depositBalance") ?: 0L
                val win = walletSnap.getLong("winningBalance") ?: 0L
                val bon = walletSnap.getLong("bonusBalance") ?: 0L

                val newDep = if (isCredit) dep + deltaCoins else (dep - deltaCoins).coerceAtLeast(0L)
                var remainingDebit = if (isCredit) 0L else (deltaCoins - dep).coerceAtLeast(0L)
                val newBon = if (isCredit) bon else (bon - remainingDebit).coerceAtLeast(0L)
                if (!isCredit) remainingDebit = (remainingDebit - bon).coerceAtLeast(0L)
                val newWin = if (isCredit) win else (win - remainingDebit).coerceAtLeast(0L)
                val newTotal = newDep + newBon + newWin

                if (walletSnap.exists()) {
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
                } else {
                    tx.set(
                        walletRef,
                        mapOf(
                            "userId" to userId,
                            "depositBalance" to newDep,
                            "bonusBalance" to newBon,
                            "winningBalance" to newWin,
                            "totalCoins" to newTotal,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                val txRef = db.collection("transactions").document("adm_${UUID.randomUUID().toString().replace("-", "").take(14)}")
                tx.set(
                    txRef,
                    mapOf(
                        "userId" to userId,
                        "type" to if (isCredit) "ADMIN_CREDIT" else "ADMIN_DEBIT",
                        "amount" to deltaCoins,
                        "paymentMethod" to "SYSTEM",
                        "paymentReference" to "ADMIN_PANEL",
                        "description" to reason.ifBlank { if (isCredit) "Admin coin credit" else "Admin coin deduction" }.take(200),
                        "status" to "COMPLETED",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "wallets/$userId")
            Result.failure(e)
        }
    }

    suspend fun verifyKillsAndDeclareWinner(
        registration: TournamentRegistration,
        tournament: Tournament,
        verifiedKills: Long,
        matchWinner: Boolean
    ): Result<Long> {
        val adminUid = try { requireAdminUid() } catch (e: Exception) { return Result.failure(e) }
        return try {
            require(verifiedKills in 0..100) { "Verified kills must be 0-100." }
            val calculatedReward = ResultIntegrationEngine.computeRewardPreview(tournament, verifiedKills, matchWinner)
            val resultId = "${tournament.id}_${registration.userId}"

            db.runTransaction { tx ->
                val regRef = db.collection("registrations").document(registration.id)
                val resRef = db.collection("results").document(resultId)
                val userRef = db.collection("users").document(registration.userId)
                val walletRef = db.collection("wallets").document(registration.userId)

                val regSnap = tx.get(regRef)
                val alreadyCredited = regSnap.getLong("rewardCredited") ?: 0L
                val deltaReward = (calculatedReward - alreadyCredited).coerceAtLeast(0L)

                val userSnap = tx.get(userRef)
                val walletSnap = tx.get(walletRef)
                val resSnap = tx.get(resRef)

                tx.update(
                    regRef,
                    mapOf(
                        "verifiedKills" to verifiedKills,
                        "matchWinner" to matchWinner,
                        "killsVerified" to true,
                        "rewardCredited" to calculatedReward,
                        "status" to "VERIFIED",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                val resultPayload = hashMapOf<String, Any>(
                    "tournamentId" to tournament.id,
                    "tournamentTitle" to tournament.title,
                    "matchId" to ResultIntegrationEngine.buildMatchId(tournament.id),
                    "userId" to registration.userId,
                    "playerName" to registration.playerName,
                    "inGameUid" to registration.inGameUid,
                    "mode" to tournament.mode,
                    "killCount" to verifiedKills,
                    "winLose" to if (matchWinner) "WIN" else "LOSE",
                    "rewardCoins" to calculatedReward,
                    "verificationStatus" to "APPROVED",
                    "source" to "ADMIN_ENTRY",
                    "evidenceNote" to "Verified in Admin Verification Console",
                    "adminNote" to "Approved by Admin",
                    "verifiedBy" to adminUid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (resSnap.exists()) {
                    tx.update(resRef, resultPayload)
                } else {
                    resultPayload["createdAt"] = FieldValue.serverTimestamp()
                    tx.set(resRef, resultPayload)
                }

                if (userSnap.exists() && !registration.killsVerified) {
                    val prevPlayed = userSnap.getLong("matchesPlayed") ?: 0L
                    val prevKills = userSnap.getLong("totalKills") ?: 0L
                    val prevWins = userSnap.getLong("totalWins") ?: 0L
                    tx.update(
                        userRef,
                        mapOf(
                            "matchesPlayed" to prevPlayed + 1L,
                            "totalKills" to prevKills + verifiedKills,
                            "totalWins" to prevWins + (if (matchWinner) 1L else 0L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                if (deltaReward > 0L && walletSnap.exists()) {
                    val dep = walletSnap.getLong("depositBalance") ?: 0L
                    val win = walletSnap.getLong("winningBalance") ?: 0L
                    val bon = walletSnap.getLong("bonusBalance") ?: 0L
                    val newWin = win + deltaReward
                    tx.update(
                        walletRef,
                        mapOf(
                            "winningBalance" to newWin,
                            "totalCoins" to (dep + bon + newWin),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    val txRef = db.collection("transactions").document("win_${UUID.randomUUID().toString().replace("-", "").take(14)}")
                    tx.set(
                        txRef,
                        mapOf(
                            "userId" to registration.userId,
                            "type" to "WINNING_REWARD",
                            "amount" to deltaReward,
                            "paymentMethod" to "SYSTEM",
                            "paymentReference" to tournament.id,
                            "description" to "Verified reward: ${tournament.title} ($verifiedKills kills${if (matchWinner) " + WIN" else ""})",
                            "status" to "COMPLETED",
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                if (matchWinner) {
                    val winRef = db.collection("winners").document("${tournament.id}_${registration.userId}")
                    tx.set(
                        winRef,
                        mapOf(
                            "tournamentId" to tournament.id,
                            "tournamentTitle" to tournament.title,
                            "userId" to registration.userId,
                            "winnerName" to registration.playerName,
                            "mode" to tournament.mode,
                            "kills" to verifiedKills,
                            "prizeCoins" to calculatedReward,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                val notifRef = db.collection("notifications").document("rew_${UUID.randomUUID().toString().replace("-", "").take(14)}")
                tx.set(
                    notifRef,
                    mapOf(
                        "title" to "REWARD APPROVED! +$calculatedReward HKR FF COINS",
                        "body" to "${tournament.title}: $verifiedKills verified kills${if (matchWinner) " + Match Win" else ""}. Credited to your HKR FF wallet.",
                        "category" to "REWARD_APPROVED",
                        "tournamentId" to tournament.id,
                        "targetUserId" to registration.userId,
                        "createdBy" to adminUid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()

            Result.success(calculatedReward)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "registrations/${registration.id}")
            Result.failure(e)
        }
    }

    suspend fun createPendingMatchResult(
        tournament: Tournament,
        registration: TournamentRegistration,
        killCount: Long,
        isWinner: Boolean,
        evidenceNote: String
    ): Result<Unit> {
        try { requireAdminUid() } catch (e: Exception) { return Result.failure(e) }
        val resultId = "${tournament.id}_${registration.userId}"
        return try {
            require(killCount in 0..100) { "Kill count must be 0-100." }
            val suggested = ResultIntegrationEngine.computeRewardPreview(tournament, killCount, isWinner)
            db.collection("results").document(resultId).set(
                mapOf(
                    "tournamentId" to tournament.id,
                    "tournamentTitle" to tournament.title,
                    "matchId" to ResultIntegrationEngine.buildMatchId(tournament.id),
                    "userId" to registration.userId,
                    "playerName" to registration.playerName,
                    "inGameUid" to registration.inGameUid,
                    "mode" to tournament.mode,
                    "killCount" to killCount,
                    "winLose" to if (isWinner) "WIN" else "LOSE",
                    "rewardCoins" to suggested,
                    "verificationStatus" to "PENDING_APPROVAL",
                    "source" to "ADMIN_ENTRY",
                    "evidenceNote" to evidenceNote.trim().ifBlank { "Pending Admin approval" }.take(300),
                    "adminNote" to "",
                    "verifiedBy" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "results/$resultId")
            Result.failure(e)
        }
    }

    suspend fun reviewMatchResult(
        result: MatchResult,
        approve: Boolean,
        rewardCoins: Long,
        adminNote: String
    ): Result<Unit> {
        val adminUid = try { requireAdminUid() } catch (e: Exception) { return Result.failure(e) }
        return try {
            val safeCoins = rewardCoins.coerceIn(0L, 500000L)
            val isWinner = result.winLose == "WIN"
            val regId = "${result.tournamentId}_${result.userId}"

            db.runTransaction { tx ->
                val resRef = db.collection("results").document(result.id)
                val regRef = db.collection("registrations").document(regId)
                val userRef = db.collection("users").document(result.userId)
                val walletRef = db.collection("wallets").document(result.userId)

                val resSnap = tx.get(resRef)
                val currentStatus = resSnap.getString("verificationStatus") ?: "PENDING_APPROVAL"
                if (currentStatus == "APPROVED") {
                    throw IllegalStateException("Result already approved and coins credited.")
                }

                val regSnap = tx.get(regRef)
                val userSnap = tx.get(userRef)
                val walletSnap = tx.get(walletRef)

                tx.update(
                    resRef,
                    mapOf(
                        "verificationStatus" to if (approve) "APPROVED" else "REJECTED",
                        "rewardCoins" to if (approve) safeCoins else 0L,
                        "adminNote" to adminNote.trim().ifBlank { if (approve) "Approved by Admin" else "Rejected by Admin" }.take(200),
                        "verifiedBy" to adminUid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                if (regSnap.exists()) {
                    tx.update(
                        regRef,
                        mapOf(
                            "verifiedKills" to if (approve) result.killCount else 0L,
                            "matchWinner" to (approve && isWinner),
                            "killsVerified" to approve,
                            "rewardCredited" to if (approve) safeCoins else 0L,
                            "status" to if (approve) "VERIFIED" else "REJECTED",
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                if (approve) {
                    if (userSnap.exists()) {
                        val prevPlayed = userSnap.getLong("matchesPlayed") ?: 0L
                        val prevKills = userSnap.getLong("totalKills") ?: 0L
                        val prevWins = userSnap.getLong("totalWins") ?: 0L
                        tx.update(
                            userRef,
                            mapOf(
                                "matchesPlayed" to prevPlayed + 1L,
                                "totalKills" to prevKills + result.killCount,
                                "totalWins" to prevWins + (if (isWinner) 1L else 0L),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }

                    if (safeCoins > 0L && walletSnap.exists()) {
                        val dep = walletSnap.getLong("depositBalance") ?: 0L
                        val win = walletSnap.getLong("winningBalance") ?: 0L
                        val bon = walletSnap.getLong("bonusBalance") ?: 0L
                        val newWin = win + safeCoins
                        tx.update(
                            walletRef,
                            mapOf(
                                "winningBalance" to newWin,
                                "totalCoins" to (dep + bon + newWin),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                        val txRef = db.collection("transactions").document("win_${UUID.randomUUID().toString().replace("-", "").take(14)}")
                        tx.set(
                            txRef,
                            mapOf(
                                "userId" to result.userId,
                                "type" to "WINNING_REWARD",
                                "amount" to safeCoins,
                                "paymentMethod" to "SYSTEM",
                                "paymentReference" to result.matchId,
                                "description" to "Approved result ${result.matchId}: ${result.killCount} kills (${result.winLose})",
                                "status" to "COMPLETED",
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }

                    if (isWinner) {
                        val winRef = db.collection("winners").document(regId)
                        tx.set(
                            winRef,
                            mapOf(
                                "tournamentId" to result.tournamentId,
                                "tournamentTitle" to result.tournamentTitle,
                                "userId" to result.userId,
                                "winnerName" to result.playerName,
                                "mode" to result.mode,
                                "kills" to result.killCount,
                                "prizeCoins" to safeCoins,
                                "createdAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }

                val notifRef = db.collection("notifications").document("res_${UUID.randomUUID().toString().replace("-", "").take(14)}")
                tx.set(
                    notifRef,
                    mapOf(
                        "title" to if (approve) "REWARD APPROVED! +$safeCoins HKR FF COINS" else "MATCH RESULT REJECTED",
                        "body" to if (approve) {
                            "${result.tournamentTitle} (${result.matchId}): ${result.killCount} kills verified. +$safeCoins HKR FF Coins credited!"
                        } else {
                            "${result.tournamentTitle} (${result.matchId}): ${adminNote.ifBlank { "Result rejected after admin review." }}"
                        },
                        "category" to if (approve) "REWARD_APPROVED" else "RESULT_ANNOUNCED",
                        "tournamentId" to result.tournamentId,
                        "targetUserId" to result.userId,
                        "createdBy" to adminUid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "results/${result.id}")
            Result.failure(e)
        }
    }

    suspend fun reviewDepositTransaction(transaction: WalletTransaction, approve: Boolean): Result<Unit> {
        try { requireAdminUid() } catch (e: Exception) { return Result.failure(e) }
        return try {
            db.runTransaction { tx ->
                val txRef = db.collection("transactions").document(transaction.id)
                val txSnap = tx.get(txRef)
                val currentStatus = txSnap.getString("status") ?: ""
                if (currentStatus != "PENDING_VERIFICATION") {
                    throw IllegalStateException("Transaction already processed ($currentStatus).")
                }

                tx.update(
                    txRef,
                    mapOf(
                        "status" to if (approve) "APPROVED" else "REJECTED",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                if (approve) {
                    val walletRef = db.collection("wallets").document(transaction.userId)
                    val walletSnap = tx.get(walletRef)
                    val dep = walletSnap.getLong("depositBalance") ?: 0L
                    val win = walletSnap.getLong("winningBalance") ?: 0L
                    val bon = walletSnap.getLong("bonusBalance") ?: 0L
                    val newDep = dep + transaction.amount
                    tx.update(
                        walletRef,
                        mapOf(
                            "depositBalance" to newDep,
                            "totalCoins" to (newDep + win + bon),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "transactions/${transaction.id}")
            Result.failure(e)
        }
    }

    suspend fun reviewWithdrawal(withdrawal: WithdrawalRequest, approve: Boolean, note: String): Result<Unit> {
        try { requireAdminUid() } catch (e: Exception) { return Result.failure(e) }
        return try {
            db.runTransaction { tx ->
                val wRef = db.collection("withdrawals").document(withdrawal.id)
                val wSnap = tx.get(wRef)
                if (wSnap.getString("status") != "PENDING") {
                    throw IllegalStateException("Withdrawal already reviewed.")
                }

                tx.update(
                    wRef,
                    mapOf(
                        "status" to if (approve) "APPROVED" else "REJECTED",
                        "adminNote" to note.trim().take(200),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                val ledgerRef = db.collection("transactions").document("tx_${withdrawal.id}")
                if (tx.get(ledgerRef).exists()) {
                    tx.update(
                        ledgerRef,
                        mapOf(
                            "status" to if (approve) "APPROVED" else "REJECTED",
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                if (!approve) {
                    val walletRef = db.collection("wallets").document(withdrawal.userId)
                    val walletSnap = tx.get(walletRef)
                    val dep = walletSnap.getLong("depositBalance") ?: 0L
                    val win = walletSnap.getLong("winningBalance") ?: 0L
                    val bon = walletSnap.getLong("bonusBalance") ?: 0L
                    val refundedWin = win + withdrawal.coins
                    tx.update(
                        walletRef,
                        mapOf(
                            "winningBalance" to refundedWin,
                            "totalCoins" to (dep + bon + refundedWin),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "withdrawals/${withdrawal.id}")
            Result.failure(e)
        }
    }

    suspend fun reviewReferral(referral: ReferralRecord, approve: Boolean, antiFraudNote: String): Result<Unit> {
        try { requireAdminUid() } catch (e: Exception) { return Result.failure(e) }
        return try {
            db.runTransaction { tx ->
                val refDoc = db.collection("referrals").document(referral.id)
                val refSnap = tx.get(refDoc)
                if (refSnap.getString("status") != "PENDING") {
                    throw IllegalStateException("Referral already reviewed.")
                }

                tx.update(
                    refDoc,
                    mapOf(
                        "status" to if (approve) "APPROVED" else "REJECTED",
                        "antiFraudFlag" to antiFraudNote.ifBlank { if (approve) "VERIFIED_CLEAN" else "FLAGGED" }.take(120),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                if (approve) {
                    val referrerWalletRef = db.collection("wallets").document(referral.referrerUid)
                    val referredWalletRef = db.collection("wallets").document(referral.referredUid)
                    val referredUserRef = db.collection("users").document(referral.referredUid)

                    val rWalletSnap = tx.get(referrerWalletRef)
                    val dWalletSnap = tx.get(referredWalletRef)

                    if (rWalletSnap.exists()) {
                        val dep = rWalletSnap.getLong("depositBalance") ?: 0L
                        val win = rWalletSnap.getLong("winningBalance") ?: 0L
                        val bon = (rWalletSnap.getLong("bonusBalance") ?: 0L) + referral.bonusCoins
                        tx.update(referrerWalletRef, mapOf("bonusBalance" to bon, "totalCoins" to (dep + win + bon), "updatedAt" to FieldValue.serverTimestamp()))
                    }
                    if (dWalletSnap.exists()) {
                        val dep = dWalletSnap.getLong("depositBalance") ?: 0L
                        val win = dWalletSnap.getLong("winningBalance") ?: 0L
                        val bon = (dWalletSnap.getLong("bonusBalance") ?: 0L) + referral.bonusCoins
                        tx.update(referredWalletRef, mapOf("bonusBalance" to bon, "totalCoins" to (dep + win + bon), "updatedAt" to FieldValue.serverTimestamp()))
                    }
                    tx.update(referredUserRef, mapOf("referralClaimed" to true, "updatedAt" to FieldValue.serverTimestamp()))

                    val txRef = db.collection("transactions").document("ref_${UUID.randomUUID().toString().replace("-", "").take(14)}")
                    tx.set(
                        txRef,
                        mapOf(
                            "userId" to referral.referrerUid,
                            "type" to "REFERRAL_BONUS",
                            "amount" to referral.bonusCoins,
                            "paymentMethod" to "SYSTEM",
                            "paymentReference" to referral.referralCode,
                            "description" to "Verified referral bonus (${referral.referredName})",
                            "status" to "COMPLETED",
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "referrals/${referral.id}")
            Result.failure(e)
        }
    }

    suspend fun sendAdminNotification(
        title: String,
        body: String,
        category: String,
        targetUserId: String = "ALL",
        tournamentId: String = ""
    ): Result<Unit> {
        val adminUid = try { requireAdminUid() } catch (e: Exception) { return Result.failure(e) }
        val nid = "notif_${UUID.randomUUID().toString().replace("-", "").take(14)}"
        return try {
            require(title.trim().length in 2..100) { "Title must be 2-100 chars." }
            require(body.trim().length in 2..500) { "Message must be 2-500 chars." }
            val payload = mapOf(
                "title" to title.trim(),
                "body" to body.trim(),
                "category" to category,
                "tournamentId" to tournamentId.trim(),
                "targetUserId" to targetUserId.trim().ifBlank { "ALL" },
                "createdBy" to adminUid,
                "createdAt" to FieldValue.serverTimestamp()
            )
            db.collection("notifications").document(nid).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "notifications/$nid")
            Result.failure(e)
        }
    }

    suspend fun uploadApkToStorage(
        apkUri: Uri,
        versionName: String,
        onProgress: (Int) -> Unit
    ): Result<String> {
        try { requireAdminUid() } catch (e: Exception) { return Result.failure(e) }
        return try {
            val safeVer = versionName.trim().replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val ref = storage.reference.child("releases/Free_Fire_Tournament_v$safeVer.apk")
            val task = ref.putFile(apkUri)
            task.addOnProgressListener { snap ->
                if (snap.totalByteCount > 0) {
                    onProgress(((snap.bytesTransferred * 100L) / snap.totalByteCount).toInt().coerceIn(0, 100))
                }
            }
            task.await()
            val url = ref.downloadUrl.await().toString()
            Result.success(url)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateAppSettings(
        latestApkVersion: String,
        latestVersionCode: Long,
        apkDownloadUrl: String,
        releaseNotes: String,
        upiId: String,
        upiMerchantName: String,
        paidContestsEnabled: Boolean
    ): Result<Unit> {
        val adminUid = try { requireAdminUid() } catch (e: Exception) { return Result.failure(e) }
        return try {
            db.collection("app_settings").document("global").set(
                mapOf(
                    "latestApkVersion" to latestApkVersion.trim().ifBlank { "1.0.0" }.take(30),
                    "latestVersionCode" to latestVersionCode.coerceAtLeast(1L),
                    "apkDownloadUrl" to apkDownloadUrl.trim().take(500),
                    "releaseNotes" to releaseNotes.trim().take(500),
                    "upiId" to upiId.trim().take(80),
                    "upiMerchantName" to upiMerchantName.trim().take(80),
                    "paidContestsEnabled" to paidContestsEnabled,
                    "complianceNotice" to "1 Coin = ₹1 display value. Paid contests & cash redemptions activate only after legal, platform & payment-webhook compliance verification.",
                    "updatedBy" to adminUid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "app_settings/global")
            Result.failure(e)
        }
    }

    suspend fun updateFairPlayReportStatus(reportId: String, status: String): Result<Unit> {
        return try {
            requireAdminUid()
            db.collection("fair_play_reports").document(reportId).update(
                mapOf(
                    "status" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "fair_play_reports/$reportId")
            Result.failure(e)
        }
    }
}
