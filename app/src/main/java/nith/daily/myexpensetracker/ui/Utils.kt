package nith.daily.myexpensetracker.ui

import nith.daily.myexpensetracker.data.model.UserCard
import java.util.Currency
import java.util.Locale

data class ParsedSmsResult(
    val amount: Double?,
    val merchant: String?,
    val cardLast4: String?,
    val timestamp: Long?
)

object Utils {
    val currencyCodeRegion: Locale = Locale.forLanguageTag("en-IN")
    val rupeeSymbol: String = Currency.getInstance("INR").symbol?:""

    fun parseBankSms(smsText: String, userCards: List<UserCard>): ParsedSmsResult {
        var amount: Double? = null
        var merchant: String? = null
        var cardLast4: String? = null
        var timestamp: Long? = null

        val amountRegex = Regex("(?:Rs\\.?|INR|\\u20B9)\\s*([0-9]+(?:\\.[0-9]{1,2})?)", RegexOption.IGNORE_CASE)
        val amountMatch = amountRegex.find(smsText)
        if (amountMatch != null) {
            amount = amountMatch.groupValues[1].toDoubleOrNull()
        }

        val cardRegex = Regex("(?:A/C|Acct|A/c)\\s*\\*?([0-9]{4})|(?:A/c\\s*No\\.?|Account)\\s*\\*?([0-9]{4})", RegexOption.IGNORE_CASE)
        val cardMatch = cardRegex.find(smsText)
        if (cardMatch != null) {
            cardLast4 = cardMatch.groupValues[1].ifBlank { cardMatch.groupValues[2] }
        } else {
            val maskedCardRegex = Regex("[X]+\\s*([0-9]{4})")
            val maskedMatch = maskedCardRegex.find(smsText)
            if (maskedMatch != null) {
                cardLast4 = maskedMatch.groupValues[1]
            }
        }

        val merchantRegex = Regex("(?:To|to)\\s+([A-Za-z0-9\\s&\\.\\-]+?)(?:\\s+On|\\s+on|\\s+UPI|\\s+Ref|\\s+A/C|;|\\bBal\\b|$)", RegexOption.IGNORE_CASE)
        val merchantMatch = merchantRegex.find(smsText)
        if (merchantMatch != null) {
            merchant = merchantMatch.groupValues[1].trim()
        }

        val dateRegex = Regex("([0-9]{2})/([0-9]{2})/([0-9]{2,4})")
        val dateMatch = dateRegex.find(smsText)
        if (dateMatch != null) {
            try {
                val day = dateMatch.groupValues[1].toInt()
                val month = dateMatch.groupValues[2].toInt() - 1
                var year = dateMatch.groupValues[3].toInt()
                if (year < 100) year += 2000
                val cal = java.util.Calendar.getInstance().apply {
                    set(year, month, day, 12, 0, 0)
                }
                timestamp = cal.timeInMillis
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        return ParsedSmsResult(amount, merchant, cardLast4, timestamp)
    }
}