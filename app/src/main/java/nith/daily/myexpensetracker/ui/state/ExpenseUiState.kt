package nith.daily.myexpensetracker.ui.state

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.ui.graphics.vector.ImageVector
import nith.daily.myexpensetracker.data.model.AppNotification
import nith.daily.myexpensetracker.data.model.AutoPay
import nith.daily.myexpensetracker.data.model.AutoPayFrequency
import nith.daily.myexpensetracker.data.model.CardType
import nith.daily.myexpensetracker.data.model.DebtItem
import nith.daily.myexpensetracker.data.model.DebtType
import nith.daily.myexpensetracker.data.model.Expense
import nith.daily.myexpensetracker.data.model.ExpenseCategory
import nith.daily.myexpensetracker.data.model.UserCard
import nith.daily.myexpensetracker.ui.Utils.currencyCodeRegion
import java.text.SimpleDateFormat
import java.util.Date

enum class AppTab(val title: String, val icon: ImageVector) {
    EXPENSES("Transactions", Icons.AutoMirrored.Filled.ReceiptLong),
    ANALYTICS("Analytics", Icons.Default.PieChart),
    AUTO_PAY("Auto-Pay", Icons.Default.Autorenew),
    DEBTS("Dues & Debts", Icons.Default.AccountBalanceWallet)
}

enum class FilterPeriod(val label: String) {
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
    ALL("All Time")
}

data class ExpenseUiState(
    val expenses: List<Expense> = emptyList(),
    val autoPays: List<AutoPay> = emptyList(),
    val debts: List<DebtItem> = emptyList(),
    val userCards: List<UserCard> = emptyList(),
    val notifications: List<AppNotification> = emptyList(),
    val activeTab: AppTab = AppTab.EXPENSES,
    val selectedPeriod: FilterPeriod = FilterPeriod.MONTHLY,
    val selectedCategoryFilter: ExpenseCategory? = null,
    val searchQuery: String = "",
    val showAllTransactions: Boolean = false,
    val showAddExpenseSheet: Boolean = false,
    val expenseToEdit: Expense? = null,
    val showAddAutoPayDialog: Boolean = false,
    val autoPayToEdit: AutoPay? = null,
    val showAddDebtDialog: Boolean = false,
    val debtToEdit: DebtItem? = null,
    val showAddEditCardDialog: Boolean = false,
    val cardToEdit: UserCard? = null,
    val showBackupRestoreDialog: Boolean = false,
    val selectedExpenseForDetail: Expense? = null
) {
    val primaryCard: UserCard?
        get() = userCards.find { it.isPrimary } ?: userCards.firstOrNull()

    fun getSpentForCard(cardId: String): Double {
        val now = System.currentTimeMillis()
        val thirtyDaysMs = 30 * 24 * 60 * 60 * 1000L
        val isPrimary = primaryCard?.id == cardId
        
        val gross = expenses.filter {
            ((now - it.date) <= thirtyDaysMs) && (it.cardId == cardId || (isPrimary && it.cardId == null)) && !it.isIncome && !it.isRefund
        }.sumOf { it.amount }

        val refundsAndIncomes = expenses.filter {
            ((now - it.date) <= thirtyDaysMs) && (it.cardId == cardId || (isPrimary && it.cardId == null)) && (it.isIncome || it.isRefund)
        }.sumOf { it.amount }

        val paidAutoPays = autoPays.filter {
            it.isPaid && ((now - it.dueDate) <= thirtyDaysMs) && (it.cardId == cardId || (isPrimary && it.cardId == null))
        }.sumOf { it.amount }

        return gross + paidAutoPays - refundsAndIncomes
    }

    fun getAvailableBalanceForCard(card: UserCard): Double {
        return card.totalLimitOrBalance - getSpentForCard(card.id)
    }

    fun getProgressForCard(card: UserCard): Float {
        if (card.totalLimitOrBalance <= 0) return 1.0f
        return (getSpentForCard(card.id) / card.totalLimitOrBalance).coerceIn(0.0, 1.0).toFloat()
    }

    val liquidAvailableBalance: Double
        get() = userCards.filter { it.cardType == CardType.DEBIT || it.cardType == CardType.CASH }
            .sumOf { getAvailableBalanceForCard(it) }

    val creditAvailableBalance: Double
        get() = userCards.filter { it.cardType == CardType.CREDIT }
            .sumOf { getAvailableBalanceForCard(it) }

    val totalAvailableAcrossAllCards: Double
        get() = liquidAvailableBalance

    val totalCardSpent: Double
        get() = userCards.sumOf { getSpentForCard(it.id) }

    val dailySpent: Double
        get() {
            val now = System.currentTimeMillis()
            val oneDayMs = 24 * 60 * 60 * 1000L
            val periodExps = expenses.filter { !it.isIncome && (now - it.date) <= oneDayMs }
            val gross = periodExps.filter { !it.isRefund }.sumOf { it.amount }
            val refunds = periodExps.filter { it.isRefund }.sumOf { it.amount }
            return (gross - refunds).coerceAtLeast(0.0)
        }

    val weeklySpent: Double
        get() {
            val now = System.currentTimeMillis()
            val sevenDaysMs = 7 * 24 * 60 * 60 * 1000L
            val periodExps = expenses.filter { !it.isIncome && (now - it.date) <= sevenDaysMs }
            val gross = periodExps.filter { !it.isRefund }.sumOf { it.amount }
            val refunds = periodExps.filter { it.isRefund }.sumOf { it.amount }
            return (gross - refunds).coerceAtLeast(0.0)
        }

    val monthlySpent: Double
        get() {
            val now = System.currentTimeMillis()
            val thirtyDaysMs = 30 * 24 * 60 * 60 * 1000L
            val periodExps = expenses.filter { !it.isIncome && (now - it.date) <= thirtyDaysMs }
            val gross = periodExps.filter { !it.isRefund }.sumOf { it.amount }
            val refunds = periodExps.filter { it.isRefund }.sumOf { it.amount }
            return (gross - refunds).coerceAtLeast(0.0)
        }

    val totalExpenseAmount: Double
        get() = when (selectedPeriod) {
            FilterPeriod.WEEKLY -> weeklySpent
            FilterPeriod.MONTHLY -> monthlySpent
            FilterPeriod.ALL -> {
                val gross = expenses.filter { !it.isIncome && !it.isRefund }.sumOf { it.amount }
                val refunds = expenses.filter { !it.isIncome && it.isRefund }.sumOf { it.amount }
                (gross - refunds).coerceAtLeast(0.0)
            }
        }

    val totalIncomeAmount: Double
        get() {
            val now = System.currentTimeMillis()
            return when (selectedPeriod) {
                FilterPeriod.WEEKLY -> expenses.filter { it.isIncome && (now - it.date) <= (7 * 24 * 60 * 60 * 1000L) }.sumOf { it.amount }
                FilterPeriod.MONTHLY -> expenses.filter { it.isIncome && (now - it.date) <= (30 * 24 * 60 * 60 * 1000L) }.sumOf { it.amount }
                FilterPeriod.ALL -> expenses.filter { it.isIncome }.sumOf { it.amount }
            }
        }

    val netSavings: Double
        get() = totalIncomeAmount - totalExpenseAmount

    val averageDailyExpense: Double
        get() = when (selectedPeriod) {
            FilterPeriod.WEEKLY -> weeklySpent / 7.0
            FilterPeriod.MONTHLY -> monthlySpent / 30.0
            FilterPeriod.ALL -> {
                val totalDays = if (expenses.isEmpty()) 1.0 else {
                    val minDate = expenses.minOf { it.date }
                    val daysDiff = ((System.currentTimeMillis() - minDate) / (1000.0 * 60 * 60 * 24)).coerceAtLeast(1.0)
                    daysDiff
                }
                expenses.sumOf { if (it.isRefund) -it.amount else it.amount } / totalDays
            }
        }

    val highestSpendingCategory: Pair<ExpenseCategory, Double>?
        get() {
            val currentExpenses = filteredExpenses
            if (currentExpenses.isEmpty()) return null
            val categoryMap = currentExpenses.groupBy { it.category }
                .mapValues { entry -> entry.value.sumOf { if (it.isRefund) -it.amount else it.amount } }
            val maxEntry = categoryMap.maxByOrNull { it.value } ?: return null
            return Pair(maxEntry.key, maxEntry.value)
        }

    val totalGroceryGstPaid: Double
        get() {
            val currentExpenses = filteredExpenses
            return currentExpenses
                .filter { it.isGrocery || it.category == ExpenseCategory.GROCERIES }
                .sumOf { expense ->
                    if (expense.groceryItems.isNotEmpty()) {
                        expense.groceryItems.sumOf { it.gstAmount }
                    } else {
                        expense.amount * (5.0 / 105.0)
                    }
                }
        }

    val totalPendingAutoPayAmount: Double
        get() = autoPays.filter { !it.isPaid }.sumOf { it.amount }

    val totalMonthlyAutoPayCommitment: Double
        get() = autoPays.sumOf { item ->
            when (item.frequency) {
                AutoPayFrequency.WEEKLY -> item.amount * 4.333
                AutoPayFrequency.MONTHLY -> item.amount
                AutoPayFrequency.YEARLY -> item.amount / 12.0
            }
        }

    val autoPayPaidCount: Int
        get() = autoPays.count { it.isPaid }

    val autoPayPendingCount: Int
        get() = autoPays.count { !it.isPaid }

    val totalLentAmount: Double
        get() = debts.filter { it.type == DebtType.LENT && !it.isSettled }.sumOf { it.amount }

    val totalBorrowedAmount: Double
        get() = debts.filter { it.type == DebtType.BORROWED && !it.isSettled }.sumOf { it.amount }

    val totalIOweAmount: Double
        get() = totalBorrowedAmount

    val totalOwedToMeAmount: Double
        get() = totalLentAmount

    val netDebtBalance: Double
        get() = totalOwedToMeAmount - totalIOweAmount

    val totalPendingDues: Double
        get() = totalPendingAutoPayAmount + totalBorrowedAmount

    val filteredTransactions: List<Expense>
        get() {
            val now = System.currentTimeMillis()
            val dateFormat = SimpleDateFormat("MMM dd, yyyy", currencyCodeRegion)
            return expenses.filter { expense ->
                val matchesPeriod = when (selectedPeriod) {
                    FilterPeriod.WEEKLY -> (now - expense.date) <= (7 * 24 * 60 * 60 * 1000L)
                    FilterPeriod.MONTHLY -> (now - expense.date) <= (30 * 24 * 60 * 60 * 1000L)
                    FilterPeriod.ALL -> true
                }
                val matchesCategory = selectedCategoryFilter == null || expense.category == selectedCategoryFilter

                val query = searchQuery.trim()
                val matchesSearch = query.isBlank() ||
                    expense.title.contains(query, ignoreCase = true) ||
                    expense.note.contains(query, ignoreCase = true) ||
                    expense.category.displayName.contains(query, ignoreCase = true) ||
                    dateFormat.format(Date(expense.date)).contains(query, ignoreCase = true) ||
                    expense.groceryItems.any { it.name.contains(query, ignoreCase = true) }

                matchesPeriod && matchesCategory && matchesSearch
            }
        }

    val filteredExpenses: List<Expense>
        get() = filteredTransactions.filter { !it.isIncome }

    val recentTransactions: List<Expense>
        get() {
            if (searchQuery.isNotBlank() || showAllTransactions) {
                return filteredTransactions
            }
            return filteredTransactions.take(5)
        }
}
