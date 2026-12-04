package nith.daily.myexpensetracker.data.model

import java.util.UUID

enum class DebtType(val label: String) {
    LENT("Lent"),
    BORROWED("Borrowed")
}

data class DebtItem(
    val id: String = UUID.randomUUID().toString(),
    val personName: String,
    val amount: Double,
    val type: DebtType,
    val dueDate: Long,
    val note: String = "",
    val isSettled: Boolean = false
)
