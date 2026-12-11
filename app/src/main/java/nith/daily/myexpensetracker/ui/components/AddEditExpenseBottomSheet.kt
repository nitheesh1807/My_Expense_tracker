package nith.daily.myexpensetracker.ui.components

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import nith.daily.myexpensetracker.data.model.Expense
import nith.daily.myexpensetracker.data.model.ExpenseCategory
import nith.daily.myexpensetracker.data.model.GroceryItem
import nith.daily.myexpensetracker.data.model.TransactionType
import nith.daily.myexpensetracker.data.model.UserCard
import nith.daily.myexpensetracker.ui.Utils.currencyCodeRegion
import nith.daily.myexpensetracker.ui.Utils.rupeeSymbol
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditExpenseBottomSheet(
    expenseToEdit: Expense?,
    userCards: List<UserCard> = emptyList(),
    onSaveExpense: (Expense) -> Unit,
    onDeleteExpense: (String) -> Unit,
    onDismiss: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
) {
    val context = LocalContext.current
    val dateFormat = remember { SimpleDateFormat("MMM dd, yyyy", currencyCodeRegion) }
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(currencyCodeRegion) }

    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ExpenseCategory.FOOD) }
    var selectedCardId by remember { mutableStateOf<String?>(null) }
    var selectedDate by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var note by remember { mutableStateOf("") }
    var isGrocery by remember { mutableStateOf(false) }
    var selectedType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var groceryItems by remember { mutableStateOf<List<GroceryItem>>(emptyList()) }
    var showGroceryBuilder by remember { mutableStateOf(false) }
    var isError by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    LaunchedEffect(expenseToEdit, userCards) {
        if (expenseToEdit != null) {
            title = expenseToEdit.title
            amountText = if (expenseToEdit.amount > 0) expenseToEdit.amount.toString() else ""
            selectedCategory = expenseToEdit.category
            selectedCardId = expenseToEdit.cardId ?: userCards.find { it.isPrimary }?.id ?: userCards.firstOrNull()?.id
            selectedDate = expenseToEdit.date
            note = expenseToEdit.note
            isGrocery = expenseToEdit.isGrocery
            selectedType = when {
                expenseToEdit.isIncome -> TransactionType.INCOME
                expenseToEdit.isRefund -> TransactionType.REFUND
                else -> TransactionType.EXPENSE
            }
            groceryItems = expenseToEdit.groceryItems
        } else {
            title = ""
            amountText = ""
            selectedCategory = ExpenseCategory.FOOD
            selectedCardId = userCards.find { it.isPrimary }?.id ?: userCards.firstOrNull()?.id
            selectedDate = System.currentTimeMillis()
            note = ""
            isGrocery = false
            selectedType = TransactionType.EXPENSE
            groceryItems = emptyList()
        }
        isError = false
    }

    // DatePicker Dialog Setup
    val calendar = Calendar.getInstance().apply { timeInMillis = selectedDate }
    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val newCal = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month)
                set(Calendar.DAY_OF_MONTH, dayOfMonth)
            }
            selectedDate = newCal.timeInMillis
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (expenseToEdit != null) "Edit Transaction" else "Add New Transaction",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                if (expenseToEdit != null) {
                    IconButton(
                        onClick = { showDeleteConfirmDialog = true }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Transaction",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            // Bank SMS Auto-Fill Card
            var smsInputText by remember { mutableStateOf("") }
            var showSmsParser by remember { mutableStateOf(false) }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Message,
                                contentDescription = "SMS Auto-Fill",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Auto-Fill from Bank SMS",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        TextButton(onClick = { showSmsParser = !showSmsParser }) {
                            Text(if (showSmsParser) "Hide" else "Paste SMS")
                        }
                    }

                    if (showSmsParser) {
                        OutlinedTextField(
                            value = smsInputText,
                            onValueChange = { smsInputText = it },
                            placeholder = { Text("Paste bank debit SMS here...") },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3,
                            shape = RoundedCornerShape(12.dp)
                        )

                        Button(
                            onClick = {
                                if (smsInputText.isNotBlank()) {
                                    val parsed = nith.daily.myexpensetracker.ui.Utils.parseBankSms(smsInputText, userCards)
                                    parsed.amount?.let { amt ->
                                        amountText = String.format(currencyCodeRegion, "%.2f", amt)
                                    }
                                    parsed.merchant?.let { merch ->
                                        if (merch.isNotBlank()) title = merch
                                    }
                                    parsed.cardLast4?.let { last4 ->
                                        val matchedCard = userCards.find { it.cardNumberLast4 == last4 }
                                        if (matchedCard != null) {
                                            selectedCardId = matchedCard.id
                                        }
                                    }
                                    parsed.timestamp?.let { ts ->
                                        selectedDate = ts
                                    }
                                    smsInputText = ""
                                    showSmsParser = false
                                }
                            },
                            modifier = Modifier.align(Alignment.End),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Extract & Fill", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Transaction Type Selector (Expense, Refund, Income)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TransactionType.entries.forEach { type ->
                    val isSelected = selectedType == type
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedType = type
                            if (type == TransactionType.INCOME && !selectedCategory.isIncomeCategory) {
                                selectedCategory = ExpenseCategory.SALARY
                            } else if (type != TransactionType.INCOME && selectedCategory.isIncomeCategory) {
                                selectedCategory = ExpenseCategory.FOOD
                            }
                        },
                        label = {
                            Text(
                                text = type.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = when (type) {
                                TransactionType.INCOME -> Color(0xFF2E7D32).copy(alpha = 0.25f)
                                TransactionType.REFUND -> MaterialTheme.colorScheme.tertiaryContainer
                                TransactionType.EXPENSE -> MaterialTheme.colorScheme.primaryContainer
                            },
                            selectedLabelColor = when (type) {
                                TransactionType.INCOME -> Color(0xFF2E7D32)
                                TransactionType.REFUND -> MaterialTheme.colorScheme.onTertiaryContainer
                                TransactionType.EXPENSE -> MaterialTheme.colorScheme.onPrimaryContainer
                            }
                        )
                    )
                }
            }

            // Title Input
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    if (isError && it.isNotBlank()) isError = false
                },
                label = { Text("Expense Title *") },
                placeholder = { Text("e.g., Grocery Shopping, Bus Fare") },
                isError = isError && title.isBlank(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            // Amount Input
            OutlinedTextField(
                value = amountText,
                onValueChange = {
                    amountText = it
                    if (isError && it.isNotBlank()) isError = false
                },
                label = { Text("Amount ($rupeeSymbol) *") },
                placeholder = { Text("0.00") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = isError && (amountText.toDoubleOrNull() == null || amountText.toDoubleOrNull()!! <= 0),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            // Payment Card / Account Selector
            if (userCards.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Paid With (Card / Account)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        userCards.forEach { card ->
                            val isSelected = selectedCardId == card.id
                            Surface(
                                onClick = { selectedCardId = card.id },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(12.dp)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CreditCard,
                                        contentDescription = card.cardName,
                                        tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${card.cardName} (•••• ${card.cardNumberLast4})",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Category Selector (Scrollable Row)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val displayCategories = ExpenseCategory.entries.filter { if (selectedType == TransactionType.INCOME) it.isIncomeCategory else !it.isIncomeCategory }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    displayCategories.forEach { category ->
                        val isSelected = selectedCategory == category
                        Surface(
                            onClick = {
                                selectedCategory = category
                                if (category == ExpenseCategory.GROCERIES) {
                                    isGrocery = true
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) category.color else category.color.copy(alpha = 0.12f),
                            contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) category.color else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(12.dp)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = category.icon,
                                    contentDescription = category.displayName,
                                    tint = if (isSelected) Color.White else category.color,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = category.displayName,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Date Picker Field
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Date",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    onClick = { datePickerDialog.show() },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = "Select Date",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = dateFormat.format(Date(selectedDate)),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Text(
                            text = "Change",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Note Input
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (Optional)") },
                placeholder = { Text("Add any extra notes or memo") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            // Grocery Expense Switch & Itemized Builder Launcher
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(ExpenseCategory.GROCERIES.color.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ShoppingCart,
                                    contentDescription = "Grocery Tag",
                                    tint = ExpenseCategory.GROCERIES.color,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Grocery Expense?",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Tag transaction as grocery receipt",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Switch(
                            checked = isGrocery || selectedCategory == ExpenseCategory.GROCERIES,
                            onCheckedChange = {
                                isGrocery = it
                                if (it && selectedCategory != ExpenseCategory.GROCERIES) {
                                    selectedCategory = ExpenseCategory.GROCERIES
                                }
                            }
                        )
                    }

                    // Show Grocery Builder Launcher Button if Grocery is enabled
                    if (isGrocery || selectedCategory == ExpenseCategory.GROCERIES) {
                        Surface(
                            onClick = { showGroceryBuilder = true },
                            shape = RoundedCornerShape(12.dp),
                            color = ExpenseCategory.GROCERIES.color.copy(alpha = 0.15f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                                        contentDescription = "Grocery Receipt",
                                        tint = ExpenseCategory.GROCERIES.color,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            text = if (groceryItems.isEmpty()) "Open Itemized Grocery Builder" else "Itemized Receipt (${groceryItems.size} items)",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = ExpenseCategory.GROCERIES.color
                                        )
                                        Text(
                                            text = if (groceryItems.isEmpty()) "Calculate GST & itemize purchases" else "Itemized Total: ${currencyFormat.format(groceryItems.sumOf { it.totalAmount })}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Text(
                                    text = if (groceryItems.isEmpty()) "Build" else "Edit Items",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = ExpenseCategory.GROCERIES.color
                                )
                            }
                        }
                    }
                }
            }

            if (isError) {
                Text(
                    text = "Please enter a valid title and positive amount",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
            }

            // Buttons: Cancel & Save
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Cancel")
                }

                Button(
                    onClick = {
                        val parsedAmount = amountText.toDoubleOrNull()
                        if (title.isBlank() || parsedAmount == null || parsedAmount <= 0) {
                            isError = true
                        } else {
                            val savedExpense = Expense(
                                id = expenseToEdit?.id ?: UUID.randomUUID().toString(),
                                title = title.trim(),
                                amount = parsedAmount,
                                category = selectedCategory,
                                date = selectedDate,
                                note = note.trim(),
                                isGrocery = isGrocery || selectedCategory == ExpenseCategory.GROCERIES || groceryItems.isNotEmpty(),
                                groceryItems = groceryItems,
                                cardId = selectedCardId,
                                isRefund = selectedType == TransactionType.REFUND,
                                isIncome = selectedType == TransactionType.INCOME
                            )
                            onSaveExpense(savedExpense)
                            onDismiss()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (expenseToEdit != null) "Update" else "Save",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    // Grocery Builder Sub-Sheet
    if (showGroceryBuilder) {
        GroceryBuilderBottomSheet(
            initialItems = groceryItems,
            onSaveGroceryList = { updatedItems, grandTotal ->
                groceryItems = updatedItems
                isGrocery = true
                if (selectedCategory != ExpenseCategory.GROCERIES) {
                    selectedCategory = ExpenseCategory.GROCERIES
                }
                amountText = String.format(currencyCodeRegion, "%.2f", grandTotal)
                if (title.isBlank()) {
                    title = "Grocery Receipt"
                }
            },
            onDismiss = { showGroceryBuilder = false }
        )
    }

    // Delete Confirmation Prompt
    if (showDeleteConfirmDialog && expenseToEdit != null) {
        DeleteConfirmationDialog(
            title = "Delete Expense?",
            message = "Are you sure you want to delete '${expenseToEdit.title}'? This action cannot be undone.",
            onConfirmDelete = {
                onDeleteExpense(expenseToEdit.id)
                onDismiss()
            },
            onDismiss = { showDeleteConfirmDialog = false }
        )
    }
}
