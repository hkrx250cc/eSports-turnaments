package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.model.AppNotification
import com.example.data.model.UiState
import com.example.ui.components.EmptyArenaState
import com.example.ui.components.EsportsCard
import com.example.ui.components.GoldOutlineButton
import com.example.ui.components.StatusChip
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonPulse
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun NotificationsDialog(
    notificationsState: UiState<List<AppNotification>>,
    onDismiss: () -> Unit
) {
    val notifications = (notificationsState as? UiState.Success)?.data.orEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonCard,
        title = {
            Text("ARENA NOTIFICATIONS", style = MaterialTheme.typography.titleLarge, color = ChampionshipGold)
        },
        text = {
            if (notifications.isEmpty()) {
                EmptyArenaState(
                    icon = Icons.Filled.Notifications,
                    title = "No Alerts Yet",
                    subtitle = "Room IDs, passwords, match reminders, and APK updates will appear here."
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(notifications, key = { it.id }) { item ->
                        EsportsCard(
                            highlightRed = item.category == "ROOM_UPDATE",
                            highlightGold = item.category == "APP_UPDATE"
                        ) {
                            StatusChip(
                                text = item.category.replace("_", " "),
                                containerColor = if (item.category == "ROOM_UPDATE") CrimsonContainer else GoldContainer,
                                contentColor = if (item.category == "ROOM_UPDATE") CrimsonPulse else RadiantGold
                            )
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                            Text(
                                text = item.body,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            GoldOutlineButton(text = "CLOSE", onClick = onDismiss)
        }
    )
}
