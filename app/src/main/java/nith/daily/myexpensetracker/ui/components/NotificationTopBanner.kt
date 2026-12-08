package nith.daily.myexpensetracker.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import nith.daily.myexpensetracker.data.model.AppNotification
import nith.daily.myexpensetracker.data.model.NotificationType
import nith.daily.myexpensetracker.ui.Utils.currencyCodeRegion
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun NotificationTopBanner(
    notifications: List<AppNotification>,
    onDismissNotification: (String) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (notifications.isEmpty()) return

    val unreadNotifications = remember(notifications) { notifications.filter { !it.isRead } }
    val activeList = if (unreadNotifications.isNotEmpty()) unreadNotifications else notifications
    val topAlert = activeList.firstOrNull() ?: return

    var isExpanded by remember { mutableStateOf(false) }
    val timeFormat = remember { SimpleDateFormat("hh:mm a, MMM dd", currencyCodeRegion) }

    val bannerBg = when (topAlert.type) {
        NotificationType.INSUFFICIENT_BALANCE -> MaterialTheme.colorScheme.errorContainer
        NotificationType.AUTO_PAY_SUCCESS -> Color(0xFFE8F5E9)
        NotificationType.AUTO_PAY_DUE_SOON -> Color(0xFFFFF3E0)
        NotificationType.GENERAL -> MaterialTheme.colorScheme.secondaryContainer
    }

    val bannerContentColor = when (topAlert.type) {
        NotificationType.INSUFFICIENT_BALANCE -> MaterialTheme.colorScheme.onErrorContainer
        NotificationType.AUTO_PAY_SUCCESS -> Color(0xFF1B5E20)
        NotificationType.AUTO_PAY_DUE_SOON -> Color(0xFFE65100)
        NotificationType.GENERAL -> MaterialTheme.colorScheme.onSecondaryContainer
    }

    val iconVector = when (topAlert.type) {
        NotificationType.INSUFFICIENT_BALANCE -> Icons.Default.Error
        NotificationType.AUTO_PAY_SUCCESS -> Icons.Default.CheckCircle
        NotificationType.AUTO_PAY_DUE_SOON -> Icons.Default.Warning
        NotificationType.GENERAL -> Icons.Default.Info
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bannerBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Main Banner Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BadgedBox(
                        badge = {
                            if (notifications.size > 1) {
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ) {
                                    Text("${notifications.size}")
                                }
                            }
                        }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(bannerContentColor.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = iconVector,
                                contentDescription = null,
                                tint = bannerContentColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = topAlert.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = bannerContentColor
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = timeFormat.format(Date(topAlert.timestamp)),
                                style = MaterialTheme.typography.labelSmall,
                                color = bannerContentColor.copy(alpha = 0.7f)
                            )
                        }
                        Text(
                            text = topAlert.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = bannerContentColor.copy(alpha = 0.9f),
                            maxLines = if (isExpanded) 10 else 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { isExpanded = !isExpanded },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Expand notifications",
                            tint = bannerContentColor
                        )
                    }

                    IconButton(
                        onClick = { onDismissNotification(topAlert.id) },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Dismiss notification",
                            tint = bannerContentColor
                        )
                    }
                }
            }

            // Expanded List Drawer for Multiple Notifications
            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + slideInVertically(),
                exit = fadeOut() + slideOutVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Notification Center (${notifications.size})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = bannerContentColor
                        )

                        TextButton(
                            onClick = onClearAll,
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = bannerContentColor
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Clear All",
                                style = MaterialTheme.typography.labelSmall,
                                color = bannerContentColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 220.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        notifications.forEach { notification ->
                            val itemBg = when (notification.type) {
                                NotificationType.INSUFFICIENT_BALANCE -> Color(0xFFFFEBEE)
                                NotificationType.AUTO_PAY_SUCCESS -> Color(0xFFF1F8E9)
                                NotificationType.AUTO_PAY_DUE_SOON -> Color(0xFFFFF8E1)
                                NotificationType.GENERAL -> MaterialTheme.colorScheme.surface
                            }

                            val itemContentColor = when (notification.type) {
                                NotificationType.INSUFFICIENT_BALANCE -> Color(0xFFC62828)
                                NotificationType.AUTO_PAY_SUCCESS -> Color(0xFF2E7D32)
                                NotificationType.AUTO_PAY_DUE_SOON -> Color(0xFFEF6C00)
                                NotificationType.GENERAL -> MaterialTheme.colorScheme.onSurface
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = itemBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = notification.title,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = itemContentColor
                                        )
                                        Text(
                                            text = notification.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = itemContentColor.copy(alpha = 0.85f)
                                        )
                                        Text(
                                            text = timeFormat.format(Date(notification.timestamp)),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = itemContentColor.copy(alpha = 0.6f)
                                        )
                                    }

                                    IconButton(
                                        onClick = { onDismissNotification(notification.id) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Remove",
                                            tint = itemContentColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
