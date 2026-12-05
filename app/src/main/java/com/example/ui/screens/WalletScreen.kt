package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.AppSettings
import com.example.data.model.UiState
import com.example.data.model.Wallet
import com.example.data.model.WalletTransaction
import com.example.data.model.WithdrawalRequest
import com.example.ui.components.AnimatedGoldCoinBadge
import com.example.ui.components.EmptyArenaState
import com.example.ui.components.EsportsCard
import com.example.ui.components.GoldOutlineButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.HkrGoldCoin3D
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusChip
import com.example.ui.theme.AmberWarning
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
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WalletScreen(
    walletState: UiState<Wallet?>,
    transactionsState: UiState<List<WalletTransaction>>,
    withdrawalsState: UiState<List<WithdrawalRequest>>,
    appSettings: AppSettings,
    playerName: String,
    onRequestTopUp: (Long, String, String) -> Unit,
    onRequestWithdrawal: (Long, String, String, String) -> Unit
) {
    val wallet = (walletState as? UiState.Success)?.data ?: Wallet()
    val transactions = (transactionsState as? UiState.Success)?.data.orEmpty()
    val withdrawals = (withdrawalsState as? UiState.Success)?.data.orEmpty()

    val addPackages = listOf(10L, 20L, 50L, 100L, 200L, 500L, 1000L, 5000L)
    val withdrawTiers = listOf(20L, 50L, 100L, 500L, 1000L, 5000L)

    var selectedTopUpCoins by remember { mutableStateOf<Long?>(null) }
    var selectedWithdrawTier by remember { mutableLongStateOf(20L) }
    var withdrawMethod by remember { mutableStateOf("UPI") }
    var withdrawDetails by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader(
                title = "ROYAL HKR FF COINS VAULT",
                subtitle = "1 HKR FF Coin = ₹1 (Subject to legal & payment-provider approval)"
            )
        }

        // Balance Hero Card with 3D Gold Coin
        item {
            EsportsCard(highlightGold = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("TOTAL HKR FF COINS", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(
                            "${wallet.totalCoins} HKR FF COINS",
                            style = MaterialTheme.typography.headlineLarge,
                            color = RadiantGold
                        )
                        Text(
                            "Display Conversion: ₹${wallet.totalCoins} (1 Coin = ₹1)",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    HkrGoldCoin3D(sizeDp = 64, animateSpin = true)
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ObsidianVoid)
                        .border(1.dp, SlateBorder, RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    BalanceBucket("DEPOSIT", wallet.depositBalance, TextPrimary)
                    BalanceBucket("VERIFIED WINNINGS", wallet.winningBalance, EmeraldLive)
                    BalanceBucket("REFERRAL BONUS", wallet.bonusBalance, ChampionshipGold)
                }
            }
        }

        // Legal / Payment Compliance Gate Banner
        item {
            EsportsCard(highlightRed = !appSettings.paidContestsEnabled) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Gavel,
                        contentDescription = null,
                        tint = if (appSettings.paidContestsEnabled) EmeraldLive else AmberWarning
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (appSettings.paidContestsEnabled) {
                            "PAID ENTRIES & WITHDRAWALS ACTIVE"
                        } else {
                            "COMPLIANCE & GATEWAY REVIEW ACTIVE"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = if (appSettings.paidContestsEnabled) EmeraldLive else AmberWarning
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = appSettings.complianceNotice,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // Add Coins Packages
        item {
            SectionHeader(
                title = "ADD HKR FF COINS",
                subtitle = "UPI • QR Code • Payment Gateway (Verified Webhook / Admin)"
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                maxItemsInEachRow = 4,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                addPackages.forEach { pkg ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CarbonCard,
                        border = BorderStroke(
                            width = 1.2.dp,
                            brush = Brush.verticalGradient(listOf(RadiantGold.copy(alpha = 0.85f), DeepBronzeGold))
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedTopUpCoins = pkg }
                            .testTag("add_coins_$pkg")
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    Brush.verticalGradient(listOf(RoyalDarkGreen, CarbonCard))
                                )
                                .padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            HkrGoldCoin3D(sizeDp = 28, animateSpin = false)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("$pkg", style = MaterialTheme.typography.titleMedium, color = RadiantGold)
                            Text("HKR", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Text("₹$pkg", style = MaterialTheme.typography.labelSmall, color = EmeraldLive)
                        }
                    }
                }
            }
        }

        // Withdrawal System
        item {
            SectionHeader(
                title = "WITHDRAW VERIFIED WINNINGS",
                subtitle = "Eligible verified winnings: ${wallet.winningBalance} HKR FF Coins"
            )
            Spacer(modifier = Modifier.height(8.dp))
            EsportsCard {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    withdrawTiers.forEach { tier ->
                        FilterChip(
                            selected = selectedWithdrawTier == tier,
                            onClick = { selectedWithdrawTier = tier },
                            label = { Text("$tier HKR", style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldContainer,
                                selectedLabelColor = RadiantGold
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("UPI", "BANK_TRANSFER").forEach { method ->
                        FilterChip(
                            selected = withdrawMethod == method,
                            onClick = { withdrawMethod = method },
                            label = { Text(if (method == "UPI") "UPI ID" else "Bank Transfer") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldContainer,
                                selectedLabelColor = RadiantGold
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = withdrawDetails,
                    onValueChange = { withdrawDetails = it },
                    label = {
                        Text(if (withdrawMethod == "UPI") "Your UPI ID (e.g. player@upi)" else "Account No & IFSC")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("withdraw_details_input")
                )
                Spacer(modifier = Modifier.height(12.dp))
                GoldPrimaryButton(
                    text = "REQUEST WITHDRAWAL ($selectedWithdrawTier HKR COINS)",
                    enabled = withdrawDetails.trim().length >= 4 && wallet.winningBalance >= selectedWithdrawTier && appSettings.paidContestsEnabled,
                    onClick = {
                        onRequestWithdrawal(selectedWithdrawTier, withdrawMethod, withdrawDetails, playerName)
                        withdrawDetails = ""
                    },
                    icon = Icons.Filled.Payments,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "submit_withdrawal_button"
                )
                if (!appSettings.paidContestsEnabled) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Withdrawals remain disabled until legal & payment-gateway compliance is enabled by Super Admin.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AmberWarning
                    )
                }
            }
        }

        // Withdrawal Requests Status
        if (withdrawals.isNotEmpty()) {
            item {
                SectionHeader(title = "WITHDRAWAL REQUESTS", subtitle = "Pending / Approved / Rejected")
            }
            items(withdrawals, key = { "wd_${it.id}" }) { w ->
                EsportsCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${w.coins} Coins (₹${w.coins}) • ${w.paymentMethod}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(w.paymentDetails, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            if (w.adminNote.isNotBlank()) {
                                Text("Note: ${w.adminNote}", style = MaterialTheme.typography.bodySmall, color = ChampionshipGold)
                            }
                        }
                        StatusChip(
                            text = w.status,
                            containerColor = when (w.status) {
                                "APPROVED" -> EmeraldContainer
                                "REJECTED" -> CrimsonContainer
                                else -> GoldContainer
                            },
                            contentColor = when (w.status) {
                                "APPROVED" -> EmeraldLive
                                "REJECTED" -> CrimsonPulse
                                else -> RadiantGold
                            }
                        )
                    }
                }
            }
        }

        // Transaction History
        item {
            SectionHeader(title = "TRANSACTION HISTORY", subtitle = "Verified ledger")
        }
        if (transactions.isEmpty()) {
            item {
                EmptyArenaState(
                    icon = Icons.Filled.History,
                    title = "No Transactions Yet",
                    subtitle = "Coin top-ups, match entry fees, and verified winnings appear here."
                )
            }
        } else {
            items(transactions, key = { "tx_${it.id}" }) { tx ->
                EsportsCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tx.description, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text("${tx.type} • ${tx.paymentMethod}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            if (tx.paymentReference.isNotBlank()) {
                                Text("Ref: ${tx.paymentReference}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            val isCredit = tx.type in listOf("DEPOSIT", "WINNING_REWARD", "REFERRAL_BONUS", "ADMIN_CREDIT")
                            Text(
                                text = "${if (isCredit) "+" else "-"}${tx.amount}",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isCredit) EmeraldLive else CrimsonPulse
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            StatusChip(
                                text = tx.status,
                                containerColor = CarbonElevated,
                                contentColor = when (tx.status) {
                                    "APPROVED", "COMPLETED" -> EmeraldLive
                                    "REJECTED" -> CrimsonPulse
                                    else -> AmberWarning
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    selectedTopUpCoins?.let { coins ->
        PaymentVerificationDialog(
            coins = coins,
            upiId = appSettings.upiId,
            merchantName = appSettings.upiMerchantName,
            onDismiss = { selectedTopUpCoins = null },
            onSubmitVerification = { method, reference ->
                onRequestTopUp(coins, method, reference)
                selectedTopUpCoins = null
            }
        )
    }
}

@Composable
private fun BalanceBucket(label: String, coins: Long, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Text("$coins", style = MaterialTheme.typography.titleMedium, color = color)
    }
}

@Composable
private fun PaymentVerificationDialog(
    coins: Long,
    upiId: String,
    merchantName: String,
    onDismiss: () -> Unit,
    onSubmitVerification: (String, String) -> Unit
) {
    val context = LocalContext.current
    var method by remember { mutableStateOf("UPI") }
    var reference by remember { mutableStateOf("") }
    val upiUri = "upi://pay?pa=$upiId&pn=${Uri.encode(merchantName)}&am=$coins&cu=INR&tn=${Uri.encode("FreeFireTournament $coins HKR")}"

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonCard,
        title = {
            Text("Add $coins HKR FF Coins (₹$coins)", style = MaterialTheme.typography.titleLarge, color = ChampionshipGold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("UPI", "QR_CODE", "GATEWAY").forEach { m ->
                        FilterChip(
                            selected = method == m,
                            onClick = { method = m },
                            label = { Text(m.replace("_", " "), style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldContainer,
                                selectedLabelColor = RadiantGold
                            )
                        )
                    }
                }

                if (method == "QR_CODE") {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White,
                        modifier = Modifier
                            .size(148.dp)
                            .align(Alignment.CenterHorizontally)
                    ) {
                        UpiMatrixPreview(seed = "$upiUri|$coins", modifier = Modifier.fillMaxSize().padding(10.dp))
                    }
                    Text(
                        "UPI Payee: $upiId\nAmount: ₹$coins",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                } else if (method == "UPI") {
                    Text("Payee UPI: $upiId ($merchantName)", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                    GoldOutlineButton(
                        text = "OPEN UPI APP",
                        onClick = {
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(upiUri)))
                            } catch (_: Exception) {
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text(
                        "Payment Gateway Checkout: Enter your verified Gateway Order / Payment ID below. Coins are credited only after webhook or admin verification.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                OutlinedTextField(
                    value = reference,
                    onValueChange = { reference = it },
                    label = { Text("UPI UTR / Gateway Payment ID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Security: Coins are never auto-credited from screenshots. Verified payment webhook or Admin approval required.",
                    style = MaterialTheme.typography.bodySmall,
                    color = AmberWarning
                )
            }
        },
        confirmButton = {
            GoldPrimaryButton(
                text = "SUBMIT FOR VERIFICATION",
                enabled = reference.trim().length >= 4,
                onClick = { onSubmitVerification(method, reference) }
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
private fun UpiMatrixPreview(seed: String, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cells = 11
        val cellSize = size.minDimension / cells
        val hash = seed.hashCode()
        for (r in 0 until cells) {
            for (c in 0 until cells) {
                val isFinder = (r < 3 && c < 3) || (r < 3 && c >= cells - 3) || (r >= cells - 3 && c < 3)
                val bit = ((hash ushr ((r * cells + c) % 31)) and 1) == 1
                if (isFinder || bit) {
                    drawRect(
                        color = Color.Black,
                        topLeft = Offset(c * cellSize, r * cellSize),
                        size = Size(cellSize * 0.9f, cellSize * 0.9f)
                    )
                }
            }
        }
    }
}
