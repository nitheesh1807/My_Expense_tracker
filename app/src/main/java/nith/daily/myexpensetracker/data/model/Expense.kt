package nith.daily.myexpensetracker.data.model

import java.util.UUID

enum class TransactionType(val label: String) {
    EXPENSE("Expense"),
    REFUND("Refund"),
    INCOME("Income")
}

data class Expense(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val amount: Double,
    val category: ExpenseCategory,
    val date: Long = System.currentTimeMillis(),
    val note: String = "",
    val isGrocery: Boolean = false,
    val groceryItems: List<GroceryItem> = emptyList(),
    val cardId: String? = null,
    val isRefund: Boolean = false,
    val isIncome: Boolean = false
) {
    val transactionType: TransactionType
        get() = when {
            isIncome -> TransactionType.INCOME
            isRefund -> TransactionType.REFUND
            else -> TransactionType.EXPENSE
        }
}
