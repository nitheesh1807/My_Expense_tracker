package nith.daily.myexpensetracker.data.model

import java.util.UUID

data class GroceryItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val quantity: Double = 1.0,
    val unitOrWeight: String = "1 kg",
    val unitPrice: Double,
    val gstPercent: Double = 5.0
) {
    val basePrice: Double
        get() = quantity * unitPrice

    val gstAmount: Double
        get() = basePrice * (gstPercent / 100.0)

    val totalAmount: Double
        get() = basePrice + gstAmount
}
