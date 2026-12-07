package nith.daily.myexpensetracker.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import nith.daily.myexpensetracker.data.local.dao.AutoPayDao
import nith.daily.myexpensetracker.data.local.dao.DebtDao
import nith.daily.myexpensetracker.data.local.dao.ExpenseDao
import nith.daily.myexpensetracker.data.local.dao.UserCardDao
import nith.daily.myexpensetracker.data.local.entity.toDomain
import nith.daily.myexpensetracker.data.local.entity.toEntity
import nith.daily.myexpensetracker.data.model.AutoPay
import nith.daily.myexpensetracker.data.model.AutoPayFrequency
import nith.daily.myexpensetracker.data.model.CardType
import nith.daily.myexpensetracker.data.model.DebtItem
import nith.daily.myexpensetracker.data.model.DebtType
import nith.daily.myexpensetracker.data.model.Expense
import nith.daily.myexpensetracker.data.model.ExpenseCategory
import nith.daily.myexpensetracker.data.model.GroceryItem
import nith.daily.myexpensetracker.data.model.UserCard

class ExpenseRepository(
    private val expenseDao: ExpenseDao,
    private val autoPayDao: AutoPayDao,
    private val debtDao: DebtDao,
    private val userCardDao: UserCardDao
) {
    val expenses: Flow<List<Expense>> = expenseDao.getAllExpenses().map { entities ->
        entities.map { it.toDomain() }
    }

    val autoPays: Flow<List<AutoPay>> = autoPayDao.getAllAutoPays().map { entities ->
        entities.map { it.toDomain() }
    }

    val debts: Flow<List<DebtItem>> = debtDao.getAllDebts().map { entities ->
        entities.map { it.toDomain() }
    }

    val userCards: Flow<List<UserCard>> = userCardDao.getAllUserCards().map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun checkAndSeedDatabase() {
        val defaultDebitCard = UserCard(
            id = "card_debit_primary",
            cardHolder = "Alex Morgan",
            cardName = "Primary Salary Debit",
            cardNumberLast4 = "8834",
            cardType = CardType.DEBIT,
            totalLimitOrBalance = 5000.00,
            cardColorIndex = 0,
            isPrimary = true
        )

        val defaultCreditCard = UserCard(
            id = "card_credit_rewards",
            cardHolder = "Alex Morgan",
            cardName = "Sapphire Rewards Credit",
            cardNumberLast4 = "4921",
            cardType = CardType.CREDIT,
            totalLimitOrBalance = 3500.00,
            cardColorIndex = 1,
            isPrimary = false
        )

        if (userCardDao.getCount() == 0) {
            userCardDao.insertAll(listOf(defaultDebitCard.toEntity(), defaultCreditCard.toEntity()))
        }

        if (expenseDao.getCount() == 0) {
            val now = System.currentTimeMillis()
            val oneDayMs = 24 * 60 * 60 * 1000L

            val seedGroceryItems = listOf(
                GroceryItem(name = "Organic Milk 2L", quantity = 2.0, unitPrice = 4.50, gstPercent = 5.0),
                GroceryItem(name = "Whole Wheat Bread", quantity = 1.0, unitPrice = 3.20, gstPercent = 0.0),
                GroceryItem(name = "Fresh Eggs (12 pcs)", quantity = 1.0, unitPrice = 5.80, gstPercent = 5.0),
                GroceryItem(name = "Avocados (3 pack)", quantity = 1.0, unitPrice = 6.99, gstPercent = 5.0)
            )

            val groceryTotal = seedGroceryItems.sumOf { it.totalAmount }

            val seedExpenses = listOf(
                Expense(
                    title = "Supermarket Weekly Grocery",
                    amount = groceryTotal,
                    category = ExpenseCategory.GROCERIES,
                    date = now - (oneDayMs * 1),
                    note = "Includes fresh produce and dairy",
                    isGrocery = true,
                    groceryItems = seedGroceryItems,
                    cardId = defaultDebitCard.id
                ),
                Expense(
                    title = "Italian Bistro Dinner",
                    amount = 68.50,
                    category = ExpenseCategory.FOOD,
                    date = now - (oneDayMs * 2),
                    note = "Dinner with team",
                    cardId = defaultCreditCard.id
                ),
                Expense(
                    title = "Metro Monthly Pass",
                    amount = 45.00,
                    category = ExpenseCategory.TRANSPORT,
                    date = now - (oneDayMs * 4),
                    note = "Public transit pass",
                    cardId = defaultDebitCard.id
                ),
                Expense(
                    title = "Electricity & Water Bill",
                    amount = 124.80,
                    category = ExpenseCategory.UTILITIES,
                    date = now - (oneDayMs * 6),
                    note = "Monthly utility charges",
                    cardId = defaultDebitCard.id
                ),
                Expense(
                    title = "Running Shoes Purchase",
                    amount = 89.99,
                    category = ExpenseCategory.SHOPPING,
                    date = now - (oneDayMs * 8),
                    note = "Sports outlet discount",
                    cardId = defaultCreditCard.id
                ),
                Expense(
                    title = "Dental Checkup & Cleaning",
                    amount = 110.00,
                    category = ExpenseCategory.HEALTH,
                    date = now - (oneDayMs * 10),
                    note = "Routine health checkup",
                    cardId = defaultDebitCard.id
                ),
                Expense(
                    title = "IMAX Movie Tickets",
                    amount = 32.00,
                    category = ExpenseCategory.ENTERTAINMENT,
                    date = now - (oneDayMs * 12),
                    note = "Weekend cinema",
                    cardId = defaultCreditCard.id
                )
            )
            expenseDao.insertAll(seedExpenses.map { it.toEntity() })
        }

        if (autoPayDao.getCount() == 0) {
            val now = System.currentTimeMillis()
            val oneDayMs = 24 * 60 * 60 * 1000L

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
            autoPayDao.insertAll(seedAutoPays.map { it.toEntity() })
        }

        if (debtDao.getCount() == 0) {
            val now = System.currentTimeMillis()
            val oneDayMs = 24 * 60 * 60 * 1000L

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
            debtDao.insertAll(seedDebts.map { it.toEntity() })
        }
    }

    suspend fun saveExpense(expense: Expense) {
        expenseDao.insertExpense(expense.toEntity())
    }

    suspend fun deleteExpense(expenseId: String) {
        expenseDao.deleteExpenseById(expenseId)
    }

    suspend fun saveAutoPay(autoPay: AutoPay) {
        autoPayDao.insertAutoPay(autoPay.toEntity())
    }

    suspend fun deleteAutoPay(autoPayId: String) {
        autoPayDao.deleteAutoPayById(autoPayId)
    }

    suspend fun saveDebt(debt: DebtItem) {
        debtDao.insertDebt(debt.toEntity())
    }

    suspend fun deleteDebt(debtId: String) {
        debtDao.deleteDebtById(debtId)
    }

    suspend fun saveUserCard(card: UserCard) {
        userCardDao.insertOrUpdateUserCard(card.toEntity())
    }

    suspend fun deleteUserCard(cardId: String) {
        userCardDao.deleteUserCardById(cardId)
    }

    suspend fun restoreAllData(
        newCards: List<UserCard>,
        newExpenses: List<Expense>,
        newAutoPays: List<AutoPay>,
        newDebts: List<DebtItem>
    ) {
        userCardDao.deleteAll()
        expenseDao.deleteAll()
        autoPayDao.deleteAll()
        debtDao.deleteAll()

        if (newCards.isNotEmpty()) userCardDao.insertAll(newCards.map { it.toEntity() })
        if (newExpenses.isNotEmpty()) expenseDao.insertAll(newExpenses.map { it.toEntity() })
        if (newAutoPays.isNotEmpty()) autoPayDao.insertAll(newAutoPays.map { it.toEntity() })
        if (newDebts.isNotEmpty()) debtDao.insertAll(newDebts.map { it.toEntity() })
    }
}
