package nith.daily.myexpensetracker.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import nith.daily.myexpensetracker.ExpenseTrackerApplication
import nith.daily.myexpensetracker.data.model.AppNotification
import nith.daily.myexpensetracker.data.model.AutoPay
import nith.daily.myexpensetracker.data.model.AutoPayFrequency
import nith.daily.myexpensetracker.data.model.CardType
import nith.daily.myexpensetracker.data.model.DebtItem
import nith.daily.myexpensetracker.data.model.DebtType
import nith.daily.myexpensetracker.data.model.Expense
import nith.daily.myexpensetracker.data.model.ExpenseCategory
import nith.daily.myexpensetracker.data.model.GroceryItem
import nith.daily.myexpensetracker.data.model.NotificationType
import nith.daily.myexpensetracker.data.model.UserCard
import nith.daily.myexpensetracker.data.repository.ExpenseRepository
import nith.daily.myexpensetracker.ui.Utils.rupeeSymbol
import nith.daily.myexpensetracker.ui.state.AppTab
import nith.daily.myexpensetracker.ui.state.ExpenseUiState
import nith.daily.myexpensetracker.ui.state.FilterPeriod
import java.util.Calendar

class ExpenseViewModel @JvmOverloads constructor(
    application: Application? = null,
    customRepository: ExpenseRepository? = null
) : AndroidViewModel(application ?: Application()) {

    private val repository: ExpenseRepository? = customRepository
        ?: (application as? ExpenseTrackerApplication)?.repository

    private val _uiState = MutableStateFlow(ExpenseUiState())
    val uiState: StateFlow<ExpenseUiState> = _uiState.asStateFlow()

    init {
        val repo = repository
        if (repo != null) {
            /*viewModelScope.launch {
                repo.checkAndSeedDatabase()
            }*/

            viewModelScope.launch {
                combine(
                    repo.expenses,
                    repo.autoPays,
                    repo.debts,
                    repo.userCards
                ) { expenses, autoPays, debts, userCards ->
                    _uiState.update {
                        it.copy(
                            expenses = expenses,
                            autoPays = autoPays,
                            debts = debts,
                            userCards = userCards
                        )
                    }
                    checkAndProcessAutoPays()
                }.collect {}
            }
        } else {
//            loadSeedData()
            checkAndProcessAutoPays()
        }
    }

    private fun loadSeedData() {
        val now = System.currentTimeMillis()
        val oneDayMs = 24 * 60 * 60 * 1000L

        val seedGroceryItems = listOf(
            GroceryItem(name = "Organic Milk 2L", quantity = 2.0, unitPrice = 4.50, gstPercent = 5.0),
            GroceryItem(name = "Whole Wheat Bread", quantity = 1.0, unitPrice = 3.20, gstPercent = 0.0),
            GroceryItem(name = "Fresh Eggs (12 pcs)", quantity = 1.0, unitPrice = 5.80, gstPercent = 5.0),
            GroceryItem(name = "Avocados (3 pack)", quantity = 1.0, unitPrice = 6.99, gstPercent = 5.0)
        )

        val groceryTotal = seedGroceryItems.sumOf { it.totalAmount }

        val seedCards = listOf(
            UserCard(
                id = "card_debit_primary",
                cardHolder = "Alex Morgan",
                cardName = "Primary Salary Debit",
                cardNumberLast4 = "8834",
                cardType = CardType.DEBIT,
                totalLimitOrBalance = 5000.00,
                cardColorIndex = 0,
                isPrimary = true
            ),
            UserCard(
                id = "card_credit_rewards",
                cardHolder = "Alex Morgan",
                cardName = "Sapphire Rewards Credit",
                cardNumberLast4 = "4921",
                cardType = CardType.CREDIT,
                totalLimitOrBalance = 3500.00,
                cardColorIndex = 1,
                isPrimary = false
            )
        )

        val seedExpenses = listOf(
            Expense(
                title = "Supermarket Weekly Grocery",
                amount = groceryTotal,
                category = ExpenseCategory.GROCERIES,
                date = now - (oneDayMs * 1),
                note = "Includes fresh produce and dairy",
                isGrocery = true,
                groceryItems = seedGroceryItems,
                cardId = seedCards[0].id
            ),
            Expense(
                title = "Italian Bistro Dinner",
                amount = 68.50,
                category = ExpenseCategory.FOOD,
                date = now - (oneDayMs * 2),
                note = "Dinner with team",
                cardId = seedCards[1].id
            ),
            Expense(
                title = "Metro Monthly Pass",
                amount = 45.00,
                category = ExpenseCategory.TRANSPORT,
                date = now - (oneDayMs * 4),
                note = "Public transit pass",
                cardId = seedCards[0].id
            ),
            Expense(
                title = "Electricity & Water Bill",
                amount = 124.80,
                category = ExpenseCategory.UTILITIES,
                date = now - (oneDayMs * 6),
                note = "Monthly utility charges",
                cardId = seedCards[0].id
            ),
            Expense(
                title = "Running Shoes Purchase",
                amount = 89.99,
                category = ExpenseCategory.SHOPPING,
                date = now - (oneDayMs * 8),
                note = "Sports outlet discount",
                cardId = seedCards[1].id
            ),
            Expense(
                title = "Dental Checkup & Cleaning",
                amount = 110.00,
                category = ExpenseCategory.HEALTH,
                date = now - (oneDayMs * 10),
                note = "Routine health checkup",
                cardId = seedCards[0].id
            ),
            Expense(
                title = "IMAX Movie Tickets",
                amount = 32.00,
                category = ExpenseCategory.ENTERTAINMENT,
                date = now - (oneDayMs * 12),
                note = "Weekend cinema",
                cardId = seedCards[1].id
            )
        )

        val seedAutoPays = listOf(
            AutoPay(
                title = "Fiber Internet Unlimited",
                amount = 65.00,
                category = ExpenseCategory.UTILITIES,
                frequency = AutoPayFrequency.MONTHLY,
                dueDate = now + (oneDayMs * 3),
                isPaid = false,
                provider = "AeroNet Telecom"
            ),
            AutoPay(
                title = "Streaming HD Subscription",
                amount = 15.99,
                category = ExpenseCategory.ENTERTAINMENT,
                frequency = AutoPayFrequency.MONTHLY,
                dueDate = now + (oneDayMs * 7),
                isPaid = true,
                provider = "CineStream"
            ),
            AutoPay(
                title = "Gym & Fitness Membership",
                amount = 49.99,
                category = ExpenseCategory.HEALTH,
                frequency = AutoPayFrequency.MONTHLY,
                dueDate = now + (oneDayMs * 12),
                isPaid = false,
                provider = "FitLife Club"
            )
        )

        val seedDebts = listOf(
            DebtItem(
                personName = "Alex Rivera",
                amount = 150.00,
                type = DebtType.LENT,
                dueDate = now + (oneDayMs * 5),
                note = "Concert ticket prepayment",
                isSettled = false
            ),
            DebtItem(
                personName = "Sarah Chen",
                amount = 42.50,
                type = DebtType.BORROWED,
                dueDate = now + (oneDayMs * 2),
                note = "Shared Uber fare",
                isSettled = false
            ),
            DebtItem(
                personName = "Michael Scott",
                amount = 80.00,
                type = DebtType.LENT,
                dueDate = now - (oneDayMs * 3),
                note = "Office party gift share",
                isSettled = true
            )
        )

        _uiState.update {
            it.copy(
                expenses = seedExpenses,
                autoPays = seedAutoPays,
                debts = seedDebts,
                userCards = seedCards
            )
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun setPeriodFilter(period: FilterPeriod) {
        _uiState.update { it.copy(selectedPeriod = period) }
    }

    fun setCategoryFilter(category: ExpenseCategory?) {
        _uiState.update { it.copy(selectedCategoryFilter = category) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleShowAllTransactions() {
        _uiState.update { it.copy(showAllTransactions = !it.showAllTransactions) }
    }

    fun dismissNotification(notificationId: String) {
        _uiState.update { state ->
            state.copy(notifications = state.notifications.filterNot { it.id == notificationId })
        }
    }

    fun clearAllNotifications() {
        _uiState.update { state ->
            state.copy(notifications = emptyList())
        }
    }

    fun addNotification(notification: AppNotification) {
        _uiState.update { state ->
            if (state.notifications.any { it.title == notification.title && it.message == notification.message }) {
                state
            } else {
                state.copy(notifications = listOf(notification) + state.notifications)
            }
        }
    }

    fun checkAndProcessAutoPays() {
        val currentState = _uiState.value
        val now = System.currentTimeMillis()

        currentState.autoPays.forEach { autoPay ->
            if (!autoPay.isPaid && now >= autoPay.dueDate) {
                val card = currentState.userCards.find { it.id == autoPay.cardId }
                    ?: currentState.primaryCard

                val cardId = card?.id
                val availableBalance = if (card != null) currentState.getAvailableBalanceForCard(card) else Double.MAX_VALUE
                val cardName = card?.cardName ?: "Primary Account"

                if (card != null && availableBalance < autoPay.amount) {
                    val notif = AppNotification(
                        title = "Insufficient Balance Alert",
                        message = "Unable to auto-pay '${autoPay.title}' ($rupeeSymbol${String.format(java.util.Locale.US, "%.2f", autoPay.amount)}). Available balance on $cardName is $rupeeSymbol${String.format(java.util.Locale.US, "%.2f", availableBalance)}.",
                        type = NotificationType.INSUFFICIENT_BALANCE,
                        amountNeeded = autoPay.amount,
                        availableBalance = availableBalance,
                        autoPayId = autoPay.id,
                        cardId = cardId
                    )
                    addNotification(notif)
                } else {
                    val expense = Expense(
                        title = autoPay.title,
                        amount = autoPay.amount,
                        category = autoPay.category,
                        date = autoPay.dueDate,
                        note = "Auto-deducted payment (${autoPay.frequency.label}) via ${autoPay.provider}",
                        cardId = cardId
                    )
                    saveExpense(expense)

                    val cal = Calendar.getInstance().apply { timeInMillis = autoPay.dueDate }
                    when (autoPay.frequency) {
                        AutoPayFrequency.WEEKLY -> cal.add(Calendar.WEEK_OF_YEAR, 1)
                        AutoPayFrequency.MONTHLY -> cal.add(Calendar.MONTH, 1)
                        AutoPayFrequency.YEARLY -> cal.add(Calendar.YEAR, 1)
                    }

                    val updatedAutoPay = autoPay.copy(
                        isPaid = true,
                        dueDate = cal.timeInMillis
                    )
                    saveAutoPay(updatedAutoPay)

                    val notif = AppNotification(
                        title = "Auto-Pay Successful",
                        message = "Successfully deducted $rupeeSymbol${String.format(java.util.Locale.US, "%.2f", autoPay.amount)} for '${autoPay.title}' from $cardName.",
                        type = NotificationType.AUTO_PAY_SUCCESS,
                        autoPayId = autoPay.id,
                        cardId = cardId
                    )
                    addNotification(notif)
                }
            }
        }
    }

    fun toggleAutoPayPaid(autoPayId: String) {
        val currentState = _uiState.value
        val autoPay = currentState.autoPays.find { it.id == autoPayId } ?: return

        if (!autoPay.isPaid) {
            val card = currentState.userCards.find { it.id == autoPay.cardId } ?: currentState.primaryCard
            val availableBalance = if (card != null) currentState.getAvailableBalanceForCard(card) else Double.MAX_VALUE
            val cardName = card?.cardName ?: "Primary Account"

            if (card != null && availableBalance < autoPay.amount) {
                val notif = AppNotification(
                    title = "Insufficient Balance Alert",
                    message = "Cannot mark '${autoPay.title}' as paid. Required $rupeeSymbol${String.format(java.util.Locale.US, "%.2f", autoPay.amount)}, available balance on $cardName is $rupeeSymbol${String.format(java.util.Locale.US, "%.2f", availableBalance)}.",
                    type = NotificationType.INSUFFICIENT_BALANCE,
                    amountNeeded = autoPay.amount,
                    availableBalance = availableBalance,
                    autoPayId = autoPay.id,
                    cardId = card.id
                )
                addNotification(notif)
                return
            }

            val expense = Expense(
                title = autoPay.title,
                amount = autoPay.amount,
                category = autoPay.category,
                date = System.currentTimeMillis(),
                note = "Manual auto-pay deduction (${autoPay.frequency.label}) via ${autoPay.provider}",
                cardId = card?.id
            )
            saveExpense(expense)

            val cal = Calendar.getInstance().apply { timeInMillis = autoPay.dueDate }
            when (autoPay.frequency) {
                AutoPayFrequency.WEEKLY -> cal.add(Calendar.WEEK_OF_YEAR, 1)
                AutoPayFrequency.MONTHLY -> cal.add(Calendar.MONTH, 1)
                AutoPayFrequency.YEARLY -> cal.add(Calendar.YEAR, 1)
            }

            val updatedAutoPay = autoPay.copy(
                isPaid = true,
                dueDate = cal.timeInMillis
            )
            saveAutoPay(updatedAutoPay)

            val notif = AppNotification(
                title = "Auto-Pay Processed",
                message = "Deducted $rupeeSymbol${String.format("%.2f", autoPay.amount)} for '${autoPay.title}' from $cardName.",
                type = NotificationType.AUTO_PAY_SUCCESS,
                autoPayId = autoPay.id
            )
            addNotification(notif)
        } else {
            saveAutoPay(autoPay.copy(isPaid = false))
        }
    }

    fun toggleDebtSettled(debtId: String) {
        val repo = repository
        if (repo != null) {
            val debt = _uiState.value.debts.find { it.id == debtId }
            if (debt != null) {
                viewModelScope.launch {
                    repo.saveDebt(debt.copy(isSettled = !debt.isSettled))
                }
            }
        } else {
            _uiState.update { state ->
                val updated = state.debts.map {
                    if (it.id == debtId) it.copy(isSettled = !it.isSettled) else it
                }
                state.copy(debts = updated)
            }
        }
    }

    fun openAddExpenseSheet() {
        _uiState.update { it.copy(showAddExpenseSheet = true, expenseToEdit = null) }
    }

    fun openEditExpenseSheet(expense: Expense) {
        _uiState.update { it.copy(showAddExpenseSheet = true, expenseToEdit = expense) }
    }

    fun closeAddEditExpenseSheet() {
        _uiState.update { it.copy(showAddExpenseSheet = false, expenseToEdit = null) }
    }

    fun saveExpense(expense: Expense) {
        val repo = repository
        if (repo != null) {
            viewModelScope.launch {
                repo.saveExpense(expense)
            }
            _uiState.update { it.copy(showAddExpenseSheet = false, expenseToEdit = null) }
        } else {
            _uiState.update { state ->
                val existingIndex = state.expenses.indexOfFirst { it.id == expense.id }
                val updatedList = if (existingIndex >= 0) {
                    state.expenses.toMutableList().apply { set(existingIndex, expense) }
                } else {
                    listOf(expense) + state.expenses
                }
                state.copy(
                    expenses = updatedList,
                    showAddExpenseSheet = false,
                    expenseToEdit = null
                )
            }
        }
    }

    fun deleteExpense(expenseId: String) {
        val repo = repository
        if (repo != null) {
            viewModelScope.launch {
                repo.deleteExpense(expenseId)
            }
            _uiState.update { state ->
                state.copy(
                    showAddExpenseSheet = if (state.expenseToEdit?.id == expenseId) false else state.showAddExpenseSheet,
                    expenseToEdit = if (state.expenseToEdit?.id == expenseId) null else state.expenseToEdit
                )
            }
        } else {
            _uiState.update { state ->
                state.copy(
                    expenses = state.expenses.filterNot { it.id == expenseId },
                    showAddExpenseSheet = if (state.expenseToEdit?.id == expenseId) false else state.showAddExpenseSheet,
                    expenseToEdit = if (state.expenseToEdit?.id == expenseId) null else state.expenseToEdit
                )
            }
        }
    }

    fun openAddAutoPayDialog() {
        _uiState.update { it.copy(showAddAutoPayDialog = true, autoPayToEdit = null) }
    }

    fun openEditAutoPayDialog(autoPay: AutoPay) {
        _uiState.update { it.copy(showAddAutoPayDialog = true, autoPayToEdit = autoPay) }
    }

    fun closeAddAutoPayDialog() {
        _uiState.update { it.copy(showAddAutoPayDialog = false, autoPayToEdit = null) }
    }

    fun saveAutoPay(autoPay: AutoPay) {
        val repo = repository
        if (repo != null) {
            viewModelScope.launch {
                repo.saveAutoPay(autoPay)
            }
            _uiState.update { it.copy(showAddAutoPayDialog = false, autoPayToEdit = null) }
        } else {
            _uiState.update { state ->
                val existingIndex = state.autoPays.indexOfFirst { it.id == autoPay.id }
                val updatedList = if (existingIndex >= 0) {
                    state.autoPays.toMutableList().apply { set(existingIndex, autoPay) }
                } else {
                    listOf(autoPay) + state.autoPays
                }
                state.copy(
                    autoPays = updatedList,
                    showAddAutoPayDialog = false,
                    autoPayToEdit = null
                )
            }
        }
    }

    fun addAutoPay(autoPay: AutoPay) {
        saveAutoPay(autoPay)
    }

    fun deleteAutoPay(autoPayId: String) {
        val repo = repository
        if (repo != null) {
            viewModelScope.launch {
                repo.deleteAutoPay(autoPayId)
            }
            _uiState.update { state ->
                state.copy(
                    showAddAutoPayDialog = if (state.autoPayToEdit?.id == autoPayId) false else state.showAddAutoPayDialog,
                    autoPayToEdit = if (state.autoPayToEdit?.id == autoPayId) null else state.autoPayToEdit
                )
            }
        } else {
            _uiState.update { state ->
                state.copy(
                    autoPays = state.autoPays.filterNot { it.id == autoPayId },
                    showAddAutoPayDialog = if (state.autoPayToEdit?.id == autoPayId) false else state.showAddAutoPayDialog,
                    autoPayToEdit = if (state.autoPayToEdit?.id == autoPayId) null else state.autoPayToEdit
                )
            }
        }
    }

    fun openAddDebtDialog() {
        _uiState.update { it.copy(showAddDebtDialog = true, debtToEdit = null) }
    }

    fun openEditDebtDialog(debt: DebtItem) {
        _uiState.update { it.copy(showAddDebtDialog = true, debtToEdit = debt) }
    }

    fun closeAddDebtDialog() {
        _uiState.update { it.copy(showAddDebtDialog = false, debtToEdit = null) }
    }

    fun saveDebt(debt: DebtItem) {
        val repo = repository
        if (repo != null) {
            viewModelScope.launch {
                repo.saveDebt(debt)
            }
            _uiState.update { it.copy(showAddDebtDialog = false, debtToEdit = null) }
        } else {
            _uiState.update { state ->
                val existingIndex = state.debts.indexOfFirst { it.id == debt.id }
                val updatedList = if (existingIndex >= 0) {
                    state.debts.toMutableList().apply { set(existingIndex, debt) }
                } else {
                    listOf(debt) + state.debts
                }
                state.copy(
                    debts = updatedList,
                    showAddDebtDialog = false,
                    debtToEdit = null
                )
            }
        }
    }

    fun addDebt(debt: DebtItem) {
        saveDebt(debt)
    }

    fun deleteDebt(debtId: String) {
        val repo = repository
        if (repo != null) {
            viewModelScope.launch {
                repo.deleteDebt(debtId)
            }
            _uiState.update { state ->
                state.copy(
                    showAddDebtDialog = if (state.debtToEdit?.id == debtId) false else state.showAddDebtDialog,
                    debtToEdit = if (state.debtToEdit?.id == debtId) null else state.debtToEdit
                )
            }
        } else {
            _uiState.update { state ->
                state.copy(
                    debts = state.debts.filterNot { it.id == debtId },
                    showAddDebtDialog = if (state.debtToEdit?.id == debtId) false else state.showAddDebtDialog,
                    debtToEdit = if (state.debtToEdit?.id == debtId) null else state.debtToEdit
                )
            }
        }
    }

    fun openAddCardDialog() {
        _uiState.update { it.copy(showAddEditCardDialog = true, cardToEdit = null) }
    }

    fun openEditCardDialog(card: UserCard) {
        _uiState.update { it.copy(showAddEditCardDialog = true, cardToEdit = card) }
    }

    fun closeAddEditCardDialog() {
        _uiState.update { it.copy(showAddEditCardDialog = false, cardToEdit = null) }
    }

    fun saveUserCard(card: UserCard) {
        val repo = repository
        if (repo != null) {
            viewModelScope.launch {
                repo.saveUserCard(card)
            }
            _uiState.update { it.copy(showAddEditCardDialog = false, cardToEdit = null) }
        } else {
            _uiState.update { state ->
                val existingIndex = state.userCards.indexOfFirst { it.id == card.id }
                val updatedList = if (existingIndex >= 0) {
                    state.userCards.toMutableList().apply { set(existingIndex, card) }
                } else {
                    state.userCards + card
                }
                state.copy(
                    userCards = updatedList,
                    showAddEditCardDialog = false,
                    cardToEdit = null
                )
            }
        }
    }

    fun deleteUserCard(cardId: String) {
        val repo = repository
        if (repo != null) {
            viewModelScope.launch {
                repo.deleteUserCard(cardId)
            }
            _uiState.update { state ->
                state.copy(
                    showAddEditCardDialog = if (state.cardToEdit?.id == cardId) false else state.showAddEditCardDialog,
                    cardToEdit = if (state.cardToEdit?.id == cardId) null else state.cardToEdit
                )
            }
        } else {
            _uiState.update { state ->
                state.copy(
                    userCards = state.userCards.filterNot { it.id == cardId },
                    showAddEditCardDialog = if (state.cardToEdit?.id == cardId) false else state.showAddEditCardDialog,
                    cardToEdit = if (state.cardToEdit?.id == cardId) null else state.cardToEdit
                )
            }
        }
    }

    fun openBackupRestoreDialog() {
        _uiState.update { it.copy(showBackupRestoreDialog = true) }
    }

    fun closeBackupRestoreDialog() {
        _uiState.update { it.copy(showBackupRestoreDialog = false) }
    }

    fun restoreBackupData(
        cards: List<UserCard>,
        expenses: List<Expense>,
        autoPays: List<AutoPay>,
        debts: List<DebtItem>
    ) {
        val repo = repository
        if (repo != null) {
            viewModelScope.launch {
                repo.restoreAllData(cards, expenses, autoPays, debts)
            }
        } else {
            _uiState.update {
                it.copy(
                    userCards = cards,
                    expenses = expenses,
                    autoPays = autoPays,
                    debts = debts
                )
            }
        }
    }

    fun showAddExpenseDialog(show: Boolean) {
        _uiState.update { it.copy(showAddExpenseSheet = show, expenseToEdit = null) }
    }

    fun showAddAutoPayDialog(show: Boolean) {
        _uiState.update { it.copy(showAddAutoPayDialog = show, autoPayToEdit = if (show) it.autoPayToEdit else null) }
    }

    fun showAddDebtDialog(show: Boolean) {
        _uiState.update { it.copy(showAddDebtDialog = show, debtToEdit = if (show) it.debtToEdit else null) }
    }

    fun selectExpenseForDetail(expense: Expense?) {
        _uiState.update { it.copy(selectedExpenseForDetail = expense) }
    }
}
