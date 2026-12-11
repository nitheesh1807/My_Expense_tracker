package nith.daily.myexpensetracker.data.backup

import nith.daily.myexpensetracker.data.model.AutoPay
import nith.daily.myexpensetracker.data.model.AutoPayFrequency
import nith.daily.myexpensetracker.data.model.CardType
import nith.daily.myexpensetracker.data.model.DebtItem
import nith.daily.myexpensetracker.data.model.DebtType
import nith.daily.myexpensetracker.data.model.Expense
import nith.daily.myexpensetracker.data.model.ExpenseCategory
import nith.daily.myexpensetracker.data.model.GroceryItem
import nith.daily.myexpensetracker.data.model.UserCard
import nith.daily.myexpensetracker.ui.state.ExpenseUiState
import org.json.JSONArray
import org.json.JSONObject

data class ParsedBackup(
    val userCards: List<UserCard>,
    val expenses: List<Expense>,
    val autoPays: List<AutoPay>,
    val debts: List<DebtItem>
)

object BackupManager {

    fun createBackupJson(uiState: ExpenseUiState): String {
        val root = JSONObject()
        root.put("version", 1)
        root.put("timestamp", System.currentTimeMillis())

        // Cards Array
        val cardsArray = JSONArray()
        uiState.userCards.forEach { card ->
            val obj = JSONObject().apply {
                put("id", card.id)
                put("cardHolder", card.cardHolder)
                put("cardName", card.cardName)
                put("cardNumberLast4", card.cardNumberLast4)
                put("cardType", card.cardType.name)
                put("totalLimitOrBalance", card.totalLimitOrBalance)
                put("cardColorIndex", card.cardColorIndex)
                put("isPrimary", card.isPrimary)
            }
            cardsArray.put(obj)
        }
        root.put("userCards", cardsArray)

        // Expenses Array
        val expensesArray = JSONArray()
        uiState.expenses.forEach { exp ->
            val obj = JSONObject().apply {
                put("id", exp.id)
                put("title", exp.title)
                put("amount", exp.amount)
                put("category", exp.category.name)
                put("date", exp.date)
                put("note", exp.note)
                put("isGrocery", exp.isGrocery)
                put("isRefund", exp.isRefund)
                put("isIncome", exp.isIncome)
                put("cardId", exp.cardId ?: "")

                val groceryArray = JSONArray()
                exp.groceryItems.forEach { item ->
                    val gObj = JSONObject().apply {
                        put("id", item.id)
                        put("name", item.name)
                        put("quantity", item.quantity)
                        put("unitOrWeight", item.unitOrWeight)
                        put("unitPrice", item.unitPrice)
                        put("gstPercent", item.gstPercent)
                    }
                    groceryArray.put(gObj)
                }
                put("groceryItems", groceryArray)
            }
            expensesArray.put(obj)
        }
        root.put("expenses", expensesArray)

        // AutoPays Array
        val autoPaysArray = JSONArray()
        uiState.autoPays.forEach { ap ->
            val obj = JSONObject().apply {
                put("id", ap.id)
                put("title", ap.title)
                put("amount", ap.amount)
                put("category", ap.category.name)
                put("frequency", ap.frequency.name)
                put("dueDate", ap.dueDate)
                put("isPaid", ap.isPaid)
                put("provider", ap.provider)
            }
            autoPaysArray.put(obj)
        }
        root.put("autoPays", autoPaysArray)

        // Debts Array
        val debtsArray = JSONArray()
        uiState.debts.forEach { debt ->
            val obj = JSONObject().apply {
                put("id", debt.id)
                put("personName", debt.personName)
                put("amount", debt.amount)
                put("type", debt.type.name)
                put("dueDate", debt.dueDate)
                put("note", debt.note)
                put("isSettled", debt.isSettled)
            }
            debtsArray.put(obj)
        }
        root.put("debts", debtsArray)

        return root.toString(2)
    }

    fun parseBackupJson(jsonString: String): ParsedBackup {
        val root = JSONObject(jsonString)

        val cardsList = mutableListOf<UserCard>()
        if (root.has("userCards")) {
            val arr = root.getJSONArray("userCards")
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                cardsList.add(
                    UserCard(
                        id = obj.optString("id"),
                        cardHolder = obj.optString("cardHolder", "Alex Morgan"),
                        cardName = obj.optString("cardName", "Primary Card"),
                        cardNumberLast4 = obj.optString("cardNumberLast4", "1234"),
                        cardType = try { CardType.valueOf(obj.optString("cardType", "DEBIT")) } catch (e: Exception) { CardType.DEBIT },
                        totalLimitOrBalance = obj.optDouble("totalLimitOrBalance", 5000.0),
                        cardColorIndex = obj.optInt("cardColorIndex", 0),
                        isPrimary = obj.optBoolean("isPrimary", false)
                    )
                )
            }
        }

        val expensesList = mutableListOf<Expense>()
        if (root.has("expenses")) {
            val arr = root.getJSONArray("expenses")
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val groceryList = mutableListOf<GroceryItem>()
                if (obj.has("groceryItems")) {
                    val gArr = obj.getJSONArray("groceryItems")
                    for (j in 0 until gArr.length()) {
                        val gObj = gArr.getJSONObject(j)
                        groceryList.add(
                            GroceryItem(
                                id = gObj.optString("id"),
                                name = gObj.optString("name"),
                                quantity = gObj.optDouble("quantity", 1.0),
                                unitOrWeight = gObj.optString("unitOrWeight", "1 kg"),
                                unitPrice = gObj.optDouble("unitPrice", 0.0),
                                gstPercent = gObj.optDouble("gstPercent", 5.0)
                            )
                        )
                    }
                }
                val cardIdVal = obj.optString("cardId").ifBlank { null }
                expensesList.add(
                    Expense(
                        id = obj.optString("id"),
                        title = obj.optString("title"),
                        amount = obj.optDouble("amount", 0.0),
                        category = try { ExpenseCategory.valueOf(obj.optString("category", "OTHERS")) } catch (e: Exception) { ExpenseCategory.OTHERS },
                        date = obj.optLong("date", System.currentTimeMillis()),
                        note = obj.optString("note", ""),
                        isGrocery = obj.optBoolean("isGrocery", false),
                        isRefund = obj.optBoolean("isRefund", false),
                        isIncome = obj.optBoolean("isIncome", false),
                        groceryItems = groceryList,
                        cardId = cardIdVal
                    )
                )
            }
        }

        val autoPaysList = mutableListOf<AutoPay>()
        if (root.has("autoPays")) {
            val arr = root.getJSONArray("autoPays")
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                autoPaysList.add(
                    AutoPay(
                        id = obj.optString("id"),
                        title = obj.optString("title"),
                        amount = obj.optDouble("amount", 0.0),
                        category = try { ExpenseCategory.valueOf(obj.optString("category", "OTHERS")) } catch (e: Exception) { ExpenseCategory.OTHERS },
                        frequency = try { AutoPayFrequency.valueOf(obj.optString("frequency", "MONTHLY")) } catch (e: Exception) { AutoPayFrequency.MONTHLY },
                        dueDate = obj.optLong("dueDate", System.currentTimeMillis()),
                        isPaid = obj.optBoolean("isPaid", false),
                        provider = obj.optString("provider", "")
                    )
                )
            }
        }

        val debtsList = mutableListOf<DebtItem>()
        if (root.has("debts")) {
            val arr = root.getJSONArray("debts")
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                debtsList.add(
                    DebtItem(
                        id = obj.optString("id"),
                        personName = obj.optString("personName"),
                        amount = obj.optDouble("amount", 0.0),
                        type = try { DebtType.valueOf(obj.optString("type", "LENT")) } catch (e: Exception) { DebtType.LENT },
                        dueDate = obj.optLong("dueDate", System.currentTimeMillis()),
                        note = obj.optString("note", ""),
                        isSettled = obj.optBoolean("isSettled", false)
                    )
                )
            }
        }

        return ParsedBackup(
            userCards = cardsList,
            expenses = expensesList,
            autoPays = autoPaysList,
            debts = debtsList
        )
    }
}
