package nith.daily.myexpensetracker.data.model

import java.util.UUID

enum class CardType(val label: String) {
    DEBIT("Debit Card"),
    CREDIT("Credit Card"),
    CASH("Cash / Wallet")
}

data class UserCard(
    val id: String = UUID.randomUUID().toString(),
    val cardHolder: String = "Alex Morgan",
    val cardName: String = "Primary Cash Card",
    val cardNumberLast4: String = "8834",
    val cardType: CardType = CardType.DEBIT,
    val totalLimitOrBalance: Double = 5000.00,
    val cardColorIndex: Int = 0,
    val isPrimary: Boolean = false
)
