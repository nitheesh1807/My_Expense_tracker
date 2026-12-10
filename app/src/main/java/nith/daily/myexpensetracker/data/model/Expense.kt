package nith.daily.myexpensetracker.data.model

import java.util.UUID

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
    val isRefund: Boolean = false
)
