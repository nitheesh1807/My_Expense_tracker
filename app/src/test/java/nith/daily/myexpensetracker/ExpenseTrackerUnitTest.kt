package nith.daily.myexpensetracker

import nith.daily.myexpensetracker.data.local.entity.toDomain
import nith.daily.myexpensetracker.data.local.entity.toEntity
import nith.daily.myexpensetracker.data.model.AutoPay
import nith.daily.myexpensetracker.data.model.CardType
import nith.daily.myexpensetracker.data.model.DebtItem
import nith.daily.myexpensetracker.data.model.DebtType
import nith.daily.myexpensetracker.data.model.Expense
import nith.daily.myexpensetracker.data.model.ExpenseCategory
import nith.daily.myexpensetracker.data.model.GroceryItem
import nith.daily.myexpensetracker.data.model.UserCard
import nith.daily.myexpensetracker.ui.state.ExpenseUiState
import nith.daily.myexpensetracker.ui.state.FilterPeriod
import nith.daily.myexpensetracker.ui.viewmodel.ExpenseViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpenseTrackerUnitTest {

    @Test
    fun groceryItem_calculations_areAccurate() {
        val item = GroceryItem(
            name = "Basmati Rice 5kg",
            quantity = 2.0,
            unitOrWeight = "5 kg",
            unitPrice = 12.50,
            gstPercent = 5.0
        )

        assertEquals(25.00, item.basePrice, 0.001)
        assertEquals(1.25, item.gstAmount, 0.001)
        assertEquals(26.25, item.totalAmount, 0.001)
    }

    @Test
    fun expenseUiState_analytics_areCalculatedCorrectly() {
        val now = System.currentTimeMillis()
        val oneDayMs = 24 * 60 * 60 * 1000L

        val groceryItems = listOf(
            GroceryItem(name = "Milk", quantity = 2.0, unitPrice = 3.0, gstPercent = 5.0),
            GroceryItem(name = "Rice", quantity = 1.0, unitPrice = 10.0, gstPercent = 12.0)
        )

        val expenses = listOf(
            Expense(
                title = "Grocery Receipt",
                amount = 17.50,
                category = ExpenseCategory.GROCERIES,
                date = now,
                isGrocery = true,
                groceryItems = groceryItems
            ),
            Expense(
                title = "Dinner",
                amount = 40.00,
                category = ExpenseCategory.FOOD,
                date = now - (2 * oneDayMs)
            )
        )

        val autoPays = listOf(
            AutoPay(title = "WiFi", amount = 50.00, category = ExpenseCategory.UTILITIES, dueDate = now, provider = "Net", isPaid = false)
        )

        val debts = listOf(
            DebtItem(personName = "Alex", amount = 30.00, type = DebtType.BORROWED, dueDate = now, isSettled = false)
        )

        val state = ExpenseUiState(
            expenses = expenses,
            autoPays = autoPays,
            debts = debts,
            selectedPeriod = FilterPeriod.WEEKLY
        )

        assertEquals(57.50, state.totalExpenseAmount, 0.001)
        assertEquals(1.50, state.totalGroceryGstPaid, 0.001)
        assertEquals(80.00, state.totalPendingDues, 0.001)
        assertNotNull(state.highestSpendingCategory)
        assertEquals(ExpenseCategory.FOOD, state.highestSpendingCategory?.first)
    }

    @Test
    fun recentTransactions_limitsToTop5ByDefault_andFiltersBySearchQuery() {
        val now = System.currentTimeMillis()
        val expenses = (1..10).map { i ->
            Expense(
                title = "Expense item $i",
                amount = i * 10.0,
                category = ExpenseCategory.FOOD,
                date = now,
                note = if (i == 7) "cinema ticket" else ""
            )
        }

        val state = ExpenseUiState(
            expenses = expenses,
            selectedPeriod = FilterPeriod.ALL,
            showAllTransactions = false
        )

        // By default, shows top 5 items
        assertEquals(5, state.recentTransactions.size)

        // Searching "cinema" finds item 7
        val searchedState = state.copy(searchQuery = "cinema")
        assertEquals(1, searchedState.recentTransactions.size)
        assertEquals("Expense item 7", searchedState.recentTransactions.first().title)

        // Showing all expands to 10
        val showAllState = state.copy(showAllTransactions = true)
        assertEquals(10, showAllState.recentTransactions.size)
    }

    @Test
    fun multiCard_balances_andRefunds_workCorrectly() {
        val now = System.currentTimeMillis()
        val thirtyOneDaysAgo = now - (31 * 24 * 60 * 60 * 1000L)

        val debitCard = UserCard(id = "card_1", cardName = "Debit", cardType = CardType.DEBIT, totalLimitOrBalance = 1000.00, isPrimary = true)
        val creditCard = UserCard(id = "card_2", cardName = "Credit", cardType = CardType.CREDIT, totalLimitOrBalance = 2000.00, isPrimary = false)

        val expenses = listOf(
            Expense(title = "Coffee", amount = 100.00, category = ExpenseCategory.FOOD, date = now, cardId = "card_1"),
            Expense(title = "Old Expense", amount = 300.00, category = ExpenseCategory.FOOD, date = thirtyOneDaysAgo, cardId = "card_1"),
            Expense(title = "Refund Item", amount = 30.00, category = ExpenseCategory.SHOPPING, date = now, cardId = "card_1", isRefund = true),
            Expense(title = "Shopping", amount = 500.00, category = ExpenseCategory.SHOPPING, date = now, cardId = "card_2")
        )

        val state = ExpenseUiState(
            userCards = listOf(debitCard, creditCard),
            expenses = expenses
        )

        assertEquals(70.00, state.getSpentForCard("card_1"), 0.001)
        assertEquals(930.00, state.getAvailableBalanceForCard(debitCard), 0.001)

        assertEquals(500.00, state.getSpentForCard("card_2"), 0.001)
        assertEquals(1500.00, state.getAvailableBalanceForCard(creditCard), 0.001)

        assertEquals(930.00, state.liquidAvailableBalance, 0.001)
        assertEquals(1500.00, state.creditAvailableBalance, 0.001)
    }

    @Test
    fun userCard_entityMapping_isAccurate() {
        val card = UserCard(
            id = "test_card",
            cardHolder = "Jane Doe",
            cardName = "Travel Card",
            cardNumberLast4 = "1234",
            cardType = CardType.CREDIT,
            totalLimitOrBalance = 7500.00,
            cardColorIndex = 2,
            isPrimary = true
        )

        val entity = card.toEntity()
        val mappedBack = entity.toDomain()

        assertEquals(card.id, mappedBack.id)
        assertEquals(card.cardHolder, mappedBack.cardHolder)
        assertEquals(card.cardName, mappedBack.cardName)
        assertEquals(card.cardNumberLast4, mappedBack.cardNumberLast4)
        assertEquals(card.cardType, mappedBack.cardType)
        assertEquals(card.totalLimitOrBalance, mappedBack.totalLimitOrBalance, 0.001)
        assertEquals(card.cardColorIndex, mappedBack.cardColorIndex)
        assertEquals(card.isPrimary, mappedBack.isPrimary)
    }

    @Test
    fun income_and_netSavings_calculationsAreAccurate() {
        val now = System.currentTimeMillis()
        val expenses = listOf(
            Expense(title = "Salary", amount = 3000.0, category = ExpenseCategory.SALARY, date = now, isIncome = true),
            Expense(title = "Rent", amount = 1000.0, category = ExpenseCategory.RENT, date = now),
            Expense(title = "Food", amount = 200.0, category = ExpenseCategory.FOOD, date = now)
        )

        val state = ExpenseUiState(
            expenses = expenses,
            selectedPeriod = FilterPeriod.ALL
        )

        assertEquals(3000.0, state.totalIncomeAmount, 0.001)
        assertEquals(1200.0, state.totalExpenseAmount, 0.001)
        assertEquals(1800.0, state.netSavings, 0.001)
    }

    @Test
    fun expenseViewModel_operations_workCorrectly() {
        val viewModel = ExpenseViewModel()
        val initialCount = viewModel.uiState.value.expenses.size

        val newExpense = Expense(
            title = "Test Fuel",
            amount = 35.00,
            category = ExpenseCategory.TRANSPORT,
            date = System.currentTimeMillis()
        )

        viewModel.saveExpense(newExpense)
        val updatedState = viewModel.uiState.value
        assertEquals(initialCount + 1, updatedState.expenses.size)
        assertTrue(updatedState.expenses.any { it.title == "Test Fuel" })

        if (updatedState.autoPays.isNotEmpty()) {
            val autoPayId = updatedState.autoPays.first().id
            val isPaidInitial = updatedState.autoPays.first().isPaid
            viewModel.toggleAutoPayPaid(autoPayId)
            val afterToggleState = viewModel.uiState.value
            assertEquals(!isPaidInitial, afterToggleState.autoPays.first { it.id == autoPayId }.isPaid)
        }
    }
}
