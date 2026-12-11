package nith.daily.myexpensetracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import nith.daily.myexpensetracker.data.model.AutoPay
import nith.daily.myexpensetracker.data.model.AutoPayFrequency
import nith.daily.myexpensetracker.data.model.CardType
import nith.daily.myexpensetracker.data.model.DebtItem
import nith.daily.myexpensetracker.data.model.DebtType
import nith.daily.myexpensetracker.data.model.Expense
import nith.daily.myexpensetracker.data.model.ExpenseCategory
import nith.daily.myexpensetracker.data.model.GroceryItem
import nith.daily.myexpensetracker.data.model.UserCard
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val title: String,
    val amount: Double,
    val category: String,
    val date: Long,
    val note: String,
    val isGrocery: Boolean,
    val groceryItemsJson: String,
    val cardId: String? = null,
    val isRefund: Boolean = false,
    val isIncome: Boolean = false
)

@Entity(tableName = "autopays")
data class AutoPayEntity(
    @PrimaryKey val id: String,
    val title: String,
    val amount: Double,
    val category: String,
    val frequency: String,
    val dueDate: Long,
    val isPaid: Boolean,
    val provider: String,
    val cardId: String? = null
)

@Entity(tableName = "debts")
data class DebtEntity(
    @PrimaryKey val id: String,
    val personName: String,
    val amount: Double,
    val type: String,
    val dueDate: Long,
    val note: String,
    val isSettled: Boolean
)

@Entity(tableName = "user_cards")
data class UserCardEntity(
    @PrimaryKey val id: String,
    val cardHolder: String,
    val cardName: String,
    val cardNumberLast4: String,
    val cardType: String = "DEBIT",
    val totalLimitOrBalance: Double,
    val cardColorIndex: Int,
    val isPrimary: Boolean = false
)

// Extension functions for mapping between Entity and Domain models

fun ExpenseEntity.toDomain(): Expense {
    val items = mutableListOf<GroceryItem>()
    if (groceryItemsJson.isNotBlank()) {
        try {
            val jsonArray = JSONArray(groceryItemsJson)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                items.add(
                    GroceryItem(
                        id = obj.optString("id"),
                        name = obj.optString("name"),
                        quantity = obj.optDouble("quantity", 1.0),
                        unitOrWeight = obj.optString("unitOrWeight", "1 kg"),
                        unitPrice = obj.optDouble("unitPrice", 0.0),
                        gstPercent = obj.optDouble("gstPercent", 5.0)
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    val cat = try {
        ExpenseCategory.valueOf(category)
    } catch (e: Exception) {
        ExpenseCategory.OTHERS
    }
    return Expense(
        id = id,
        title = title,
        amount = amount,
        category = cat,
        date = date,
        note = note,
        isGrocery = isGrocery,
        groceryItems = items,
        cardId = cardId,
        isRefund = isRefund,
        isIncome = isIncome
    )
}

fun Expense.toEntity(): ExpenseEntity {
    val jsonArray = JSONArray()
    groceryItems.forEach { item ->
        val obj = JSONObject().apply {
            put("id", item.id)
            put("name", item.name)
            put("quantity", item.quantity)
            put("unitOrWeight", item.unitOrWeight)
            put("unitPrice", item.unitPrice)
            put("gstPercent", item.gstPercent)
        }
        jsonArray.put(obj)
    }
    return ExpenseEntity(
        id = id,
        title = title,
        amount = amount,
        category = category.name,
        date = date,
        note = note,
        isGrocery = isGrocery,
        groceryItemsJson = jsonArray.toString(),
        cardId = cardId,
        isRefund = isRefund,
        isIncome = isIncome
    )
}

fun AutoPayEntity.toDomain(): AutoPay {
    val cat = try {
        ExpenseCategory.valueOf(category)
    } catch (e: Exception) {
        ExpenseCategory.OTHERS
    }
    val freq = try {
        AutoPayFrequency.valueOf(frequency)
    } catch (e: Exception) {
        AutoPayFrequency.MONTHLY
    }
    return AutoPay(
        id = id,
        title = title,
        amount = amount,
        category = cat,
        frequency = freq,
        dueDate = dueDate,
        isPaid = isPaid,
        provider = provider,
        cardId = cardId
    )
}

fun AutoPay.toEntity(): AutoPayEntity {
    return AutoPayEntity(
        id = id,
        title = title,
        amount = amount,
        category = category.name,
        frequency = frequency.name,
        dueDate = dueDate,
        isPaid = isPaid,
        provider = provider,
        cardId = cardId
    )
}

fun DebtEntity.toDomain(): DebtItem {
    val dType = try {
        DebtType.valueOf(type)
    } catch (e: Exception) {
        DebtType.LENT
    }
    return DebtItem(
        id = id,
        personName = personName,
        amount = amount,
        type = dType,
        dueDate = dueDate,
        note = note,
        isSettled = isSettled
    )
}

fun DebtItem.toEntity(): DebtEntity {
    return DebtEntity(
        id = id,
        personName = personName,
        amount = amount,
        type = type.name,
        dueDate = dueDate,
        note = note,
        isSettled = isSettled
    )
}

fun UserCardEntity.toDomain(): UserCard {
    val cType = try {
        CardType.valueOf(cardType)
    } catch (e: Exception) {
        CardType.DEBIT
    }
    return UserCard(
        id = id,
        cardHolder = cardHolder,
        cardName = cardName,
        cardNumberLast4 = cardNumberLast4,
        cardType = cType,
        totalLimitOrBalance = totalLimitOrBalance,
        cardColorIndex = cardColorIndex,
        isPrimary = isPrimary
    )
}

fun UserCard.toEntity(): UserCardEntity {
    return UserCardEntity(
        id = id,
        cardHolder = cardHolder,
        cardName = cardName,
        cardNumberLast4 = cardNumberLast4,
        cardType = cardType.name,
        totalLimitOrBalance = totalLimitOrBalance,
        cardColorIndex = cardColorIndex,
        isPrimary = isPrimary
    )
}
