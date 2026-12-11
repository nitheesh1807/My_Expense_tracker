package nith.daily.myexpensetracker.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import nith.daily.myexpensetracker.ui.theme.CategoryEntertainmentColor
import nith.daily.myexpensetracker.ui.theme.CategoryFoodColor
import nith.daily.myexpensetracker.ui.theme.CategoryGroceriesColor
import nith.daily.myexpensetracker.ui.theme.CategoryHealthColor
import nith.daily.myexpensetracker.ui.theme.CategoryOthersColor
import nith.daily.myexpensetracker.ui.theme.CategoryRentColor
import nith.daily.myexpensetracker.ui.theme.CategoryShoppingColor
import nith.daily.myexpensetracker.ui.theme.CategoryTransportColor
import nith.daily.myexpensetracker.ui.theme.CategoryUtilitiesColor

enum class ExpenseCategory(
    val displayName: String,
    val icon: ImageVector,
    val color: Color
) {
    FOOD("Food", Icons.Default.Restaurant, CategoryFoodColor),
    TRANSPORT("Transport", Icons.Default.DirectionsBus, CategoryTransportColor),
    GROCERIES("Groceries", Icons.Default.ShoppingCart, CategoryGroceriesColor),
    UTILITIES("Utilities", Icons.Default.Bolt, CategoryUtilitiesColor),
    SHOPPING("Shopping", Icons.Default.ShoppingBag, CategoryShoppingColor),
    HEALTH("Health", Icons.Default.LocalHospital, CategoryHealthColor),
    ENTERTAINMENT("Entertainment", Icons.Default.Movie, CategoryEntertainmentColor),
    RENT("Rent", Icons.Default.Home, CategoryRentColor),
    OTHERS("Others", Icons.Default.MoreHoriz, CategoryOthersColor),
    SALARY("Salary", Icons.Default.MoreHoriz, Color(0xFF2E7D32)),
    FREELANCE("Freelance", Icons.Default.MoreHoriz, Color(0xFF00838F)),
    INVESTMENT("Investment", Icons.Default.MoreHoriz, Color(0xFF1565C0)),
    GIFT("Gift", Icons.Default.MoreHoriz, Color(0xFF6A1B9A)),
    REPAYMENT("Repayment", Icons.Default.MoreHoriz, Color(0xFFAD1457)),
    OTHER_INCOME("Other Income", Icons.Default.MoreHoriz, Color(0xFF37474F));

    val isIncomeCategory: Boolean
        get() = this in listOf(SALARY, FREELANCE, INVESTMENT, GIFT, REPAYMENT, OTHER_INCOME)
}
