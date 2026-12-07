package nith.daily.myexpensetracker.ui

import java.util.Currency
import java.util.Locale

object Utils {
    val currencyCodeRegion: Locale = Locale.forLanguageTag("en-IN")
    val rupeeSymbol: String = Currency.getInstance("INR").symbol?:""
}