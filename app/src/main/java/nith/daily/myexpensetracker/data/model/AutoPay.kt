package nith.daily.myexpensetracker.data.model

import java.util.UUID

enum class AutoPayFrequency(val label: String) {
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
    YEARLY("Yearly")
}

data class AutoPay(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val amount: Double,
    val category: ExpenseCategory,
    val frequency: AutoPayFrequency = AutoPayFrequency.MONTHLY,
    val dueDate: Long,
    val isPaid: Boolean = false,
    val provider: String,
    val cardId: String? = null
)
