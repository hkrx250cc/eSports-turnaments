package com.example.data.integration

import com.example.data.model.MatchResult
import com.example.data.model.Tournament

data class LeaderboardEntry(
    val userId: String,
    val playerName: String,
    val inGameUid: String,
    val verifiedMatches: Int,
    val totalKills: Long,
    val totalWins: Int,
    val totalRewardCoins: Long
)

/**
 * Automatic Kill Count & Match Result Integration Module.
 *
 * - Authorized Game-Data API: Supports HMAC-verified Cloud Function webhook (`ingestMatchResultWebhook`)
 *   for esports telemetry providers. No public Garena Free Fire MAX API key is bundled in the APK.
 * - Fallback Result Verification: When no authorized game-data API feed is connected, players submit
 *   match outcomes (`PENDING_APPROVAL`) or Admins ingest results directly.
 * - Strict Security Rule: Suggested HKR FF Coin rewards are calculated here ONLY as a preview.
 *   Zero coins are ever auto-credited without explicit Admin approval in the Live Result Dashboard.
 */
object ResultIntegrationEngine {
    const val INTEGRATION_NOTICE =
        "Official Garena Free Fire MAX API requires a partner esports webhook key (GAME_DATA_WEBHOOK_SECRET). " +
            "Fallback verified submission & Admin Dashboard approval is active — winning HKR FF Coins are NEVER credited automatically."

    const val DEFAULT_PER_KILL_COINS = 10L
    const val DEFAULT_WIN_BONUS_COINS = 20L

    fun effectivePerKill(tournament: Tournament): Long =
        if (tournament.perKillReward > 0L) tournament.perKillReward else DEFAULT_PER_KILL_COINS

    fun effectiveWinBonus(tournament: Tournament): Long =
        if (tournament.winBonus > 0L) tournament.winBonus else DEFAULT_WIN_BONUS_COINS

    fun computeRewardPreview(
        tournament: Tournament,
        killCount: Long,
        isWinner: Boolean
    ): Long {
        val safeKills = killCount.coerceIn(0L, 100L)
        val perKill = effectivePerKill(tournament)
        val winBonus = effectiveWinBonus(tournament)
        return (safeKills * perKill) + if (isWinner) winBonus else 0L
    }

    fun buildMatchId(tournamentId: String): String =
        "M-${tournamentId.takeLast(6).uppercase()}"

    fun buildLeaderboard(results: List<MatchResult>): List<LeaderboardEntry> {
        val approved = results.filter { it.verificationStatus == "APPROVED" }
        return approved
            .groupBy { it.userId }
            .map { (uid, rows) ->
                val latest = rows.first()
                LeaderboardEntry(
                    userId = uid,
                    playerName = latest.playerName,
                    inGameUid = latest.inGameUid,
                    verifiedMatches = rows.size,
                    totalKills = rows.sumOf { it.killCount },
                    totalWins = rows.count { it.winLose == "WIN" },
                    totalRewardCoins = rows.sumOf { it.rewardCoins }
                )
            }
            .sortedWith(
                compareByDescending<LeaderboardEntry> { it.totalWins }
                    .thenByDescending { it.totalKills }
                    .thenByDescending { it.totalRewardCoins }
            )
    }
}
