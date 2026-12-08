package nith.daily.myexpensetracker.data.model

import java.util.UUID

enum class NotificationType(val label: String) {
    INSUFFICIENT_BALANCE("Insufficient Balance"),
    AUTO_PAY_SUCCESS("Auto-Pay Processed"),
    AUTO_PAY_DUE_SOON("Bill Due Soon"),
    GENERAL("Alert")
}

data class AppNotification(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val type: NotificationType = NotificationType.INSUFFICIENT_BALANCE,
    val isRead: Boolean = false,
    val amountNeeded: Double? = null,
    val availableBalance: Double? = null,
    val autoPayId: String? = null,
    val cardId: String? = null
)
