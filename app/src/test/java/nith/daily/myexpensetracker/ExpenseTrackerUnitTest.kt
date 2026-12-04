package nith.daily.myexpensetracker

import nith.daily.myexpensetracker.data.model.AutoPay
import nith.daily.myexpensetracker.data.model.DebtItem
import nith.daily.myexpensetracker.data.model.DebtType
import nith.daily.myexpensetracker.data.model.Expense
import nith.daily.myexpensetracker.data.model.ExpenseCategory
import nith.daily.myexpensetracker.data.model.GroceryItem
import nith.daily.myexpensetracker.ui.state.ExpenseUiState
import nith.daily.myexpensetracker.ui.state.FilterPeriod
import nith.daily.myexpensetracker.ui.viewmodel.ExpenseViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
        // Subtotal = 6.0 + 10.0 = 16.0
        // GST = 0.30 + 1.20 = 1.50
        // Grand Total = 17.50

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

        val autoPayId = updatedState.autoPays.first().id
        val isPaidInitial = updatedState.autoPays.first().isPaid
        viewModel.toggleAutoPayPaid(autoPayId)
        val afterToggleState = viewModel.uiState.value
        assertEquals(!isPaidInitial, afterToggleState.autoPays.first { it.id == autoPayId }.isPaid)
    }
}
