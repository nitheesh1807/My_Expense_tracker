package nith.daily.myexpensetracker

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import nith.daily.myexpensetracker.data.backup.BackupManager
import nith.daily.myexpensetracker.data.model.AutoPay
import nith.daily.myexpensetracker.data.model.DebtItem
import nith.daily.myexpensetracker.data.model.Expense
import nith.daily.myexpensetracker.data.model.ExpenseCategory
import nith.daily.myexpensetracker.data.model.UserCard
import nith.daily.myexpensetracker.ui.components.AddAutoPayDialog
import nith.daily.myexpensetracker.ui.components.AddDebtDialog
import nith.daily.myexpensetracker.ui.components.AddEditCardDialog
import nith.daily.myexpensetracker.ui.components.AddEditExpenseBottomSheet
import nith.daily.myexpensetracker.ui.components.AnalyticsScreen
import nith.daily.myexpensetracker.ui.components.AutoPayScreen
import nith.daily.myexpensetracker.ui.components.BackupRestoreDialog
import nith.daily.myexpensetracker.ui.components.DashboardTopSection
import nith.daily.myexpensetracker.ui.components.DebtTrackerScreen
import nith.daily.myexpensetracker.ui.components.ExpenseListItemCard
import nith.daily.myexpensetracker.ui.components.TransactionSearchBar
import nith.daily.myexpensetracker.ui.state.AppTab
import nith.daily.myexpensetracker.ui.state.ExpenseUiState
import nith.daily.myexpensetracker.ui.state.FilterPeriod
import nith.daily.myexpensetracker.ui.theme.MyExpenseTrackerTheme
import nith.daily.myexpensetracker.ui.viewmodel.ExpenseViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {
    private val viewModel: ExpenseViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createNotificationChannel()
        enableEdgeToEdge()
        setContent {
            MyExpenseTrackerTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                ExpenseTrackerApp(
                    uiState = uiState,
                    onSelectTab = viewModel::selectTab,
                    onSelectPeriod = viewModel::setPeriodFilter,
                    onSelectCategory = viewModel::setCategoryFilter,
                    onSearchQueryChange = viewModel::setSearchQuery,
                    onToggleShowAllTransactions = viewModel::toggleShowAllTransactions,
                    onToggleAutoPay = viewModel::toggleAutoPayPaid,
                    onToggleDebt = viewModel::toggleDebtSettled,
                    onOpenAddExpense = viewModel::openAddExpenseSheet,
                    onOpenEditExpense = viewModel::openEditExpenseSheet,
                    onCloseExpenseSheet = viewModel::closeAddEditExpenseSheet,
                    onSaveExpense = viewModel::saveExpense,
                    onDeleteExpense = viewModel::deleteExpense,
                    onOpenAddAutoPay = viewModel::openAddAutoPayDialog,
                    onOpenEditAutoPay = viewModel::openEditAutoPayDialog,
                    onCloseAddAutoPay = viewModel::closeAddAutoPayDialog,
                    onSaveAutoPay = viewModel::saveAutoPay,
                    onDeleteAutoPay = viewModel::deleteAutoPay,
                    onOpenAddDebt = viewModel::openAddDebtDialog,
                    onOpenEditDebt = viewModel::openEditDebtDialog,
                    onCloseAddDebt = viewModel::closeAddDebtDialog,
                    onSaveDebt = viewModel::saveDebt,
                    onDeleteDebt = viewModel::deleteDebt,
                    onOpenAddCard = viewModel::openAddCardDialog,
                    onOpenEditCard = viewModel::openEditCardDialog,
                    onCloseAddEditCard = viewModel::closeAddEditCardDialog,
                    onSaveCard = viewModel::saveUserCard,
                    onDeleteCard = viewModel::deleteUserCard,
                    onOpenBackupRestore = viewModel::openBackupRestoreDialog,
                    onCloseBackupRestore = viewModel::closeBackupRestoreDialog,
                    onRestoreData = viewModel::restoreBackupData,
                    onDismissNotification = viewModel::dismissNotification,
                    onClearAllNotifications = viewModel::clearAllNotifications
                )
            }
        }
    }

    private fun createNotificationChannel() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val name = "Auto-Pay & Financial Alerts"
            val descriptionText = "Notifications for auto-pay deductions and insufficient balance alerts"
            val importance = android.app.NotificationManager.IMPORTANCE_HIGH
            val channel = android.app.NotificationChannel("auto_pay_alerts", name, importance).apply {
                description = descriptionText
            }
            val notificationManager: android.app.NotificationManager =
                getSystemService(android.content.Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseTrackerApp(
    uiState: ExpenseUiState,
    onSelectTab: (AppTab) -> Unit,
    onSelectPeriod: (FilterPeriod) -> Unit,
    onSelectCategory: (ExpenseCategory?) -> Unit,
    onSearchQueryChange: (String) -> Unit = {},
    onToggleShowAllTransactions: () -> Unit = {},
    onToggleAutoPay: (String) -> Unit = {},
    onToggleDebt: (String) -> Unit = {},
    onOpenAddExpense: () -> Unit = {},
    onOpenEditExpense: (Expense) -> Unit = {},
    onCloseExpenseSheet: () -> Unit = {},
    onSaveExpense: (Expense) -> Unit = {},
    onDeleteExpense: (String) -> Unit = {},
    onOpenAddAutoPay: () -> Unit = {},
    onOpenEditAutoPay: (AutoPay) -> Unit = {},
    onCloseAddAutoPay: () -> Unit = {},
    onSaveAutoPay: (AutoPay) -> Unit = {},
    onDeleteAutoPay: (String) -> Unit = {},
    onOpenAddDebt: () -> Unit = {},
    onOpenEditDebt: (DebtItem) -> Unit = {},
    onCloseAddDebt: () -> Unit = {},
    onSaveDebt: (DebtItem) -> Unit = {},
    onDeleteDebt: (String) -> Unit = {},
    onOpenAddCard: () -> Unit = {},
    onOpenEditCard: (UserCard) -> Unit = {},
    onCloseAddEditCard: () -> Unit = {},
    onSaveCard: (UserCard) -> Unit = {},
    onDeleteCard: (String) -> Unit = {},
    onOpenBackupRestore: () -> Unit = {},
    onCloseBackupRestore: () -> Unit = {},
    onRestoreData: (List<UserCard>, List<Expense>, List<AutoPay>, List<DebtItem>) -> Unit = { _, _, _, _ -> },
    onDismissNotification: (String) -> Unit = {},
    onClearAllNotifications: () -> Unit = {}
) {
    val context = LocalContext.current

    // Activity Result Launcher for Exporting Backup JSON File (supports device or Google Drive)
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            try {
                val json = BackupManager.createBackupJson(uiState)
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    outputStream.write(json.toByteArray())
                }
                Toast.makeText(context, "Backup exported successfully!", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Export failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    // Activity Result Launcher for Importing Backup JSON File (supports device or Google Drive)
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            try {
                val json = context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    inputStream.bufferedReader().use { it.readText() }
                }
                if (!json.isNullOrBlank()) {
                    val parsed = BackupManager.parseBackupJson(json)
                    onRestoreData(
                        parsed.userCards,
                        parsed.expenses,
                        parsed.autoPays,
                        parsed.debts
                    )
                    Toast.makeText(
                        context,
                        "Restored ${parsed.expenses.size} expenses & ${parsed.userCards.size} cards!",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Import failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Personal Expense Tracker",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Smart Financial Dashboard",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenBackupRestore) {
                        Icon(
                            imageVector = Icons.Default.CloudSync,
                            contentDescription = "Backup & Cloud Storage",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar {
                AppTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = uiState.activeTab == tab,
                        onClick = { onSelectTab(tab) },
                        icon = { Icon(tab.icon, contentDescription = tab.title) },
                        label = { Text(tab.title) }
                    )
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    when (uiState.activeTab) {
                        AppTab.EXPENSES -> onOpenAddExpense()
                        AppTab.AUTO_PAY -> onOpenAddAutoPay()
                        AppTab.DEBTS -> onOpenAddDebt()
                        AppTab.ANALYTICS -> onOpenAddExpense()
                    }
                },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = when (uiState.activeTab) {
                        AppTab.EXPENSES -> stringResource(R.string.add_expense_text)
                        AppTab.AUTO_PAY -> stringResource(R.string.add_auto_pay_bill_text)
                        AppTab.DEBTS -> stringResource(R.string.add_debt_record_text)
                        AppTab.ANALYTICS -> stringResource(R.string.add_expense_text)
                    }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (uiState.activeTab) {
                AppTab.EXPENSES -> {
                    // Unified single LazyColumn for full screen smooth scrolling!
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Spacer(modifier = Modifier.height(8.dp))

                            DashboardTopSection(
                                uiState = uiState,
                                onSelectPeriod = onSelectPeriod,
                                onSelectCategory = onSelectCategory,
                                onAddCard = onOpenAddCard,
                                onEditCard = onOpenEditCard,
                                onDeleteCard = onDeleteCard,
                                onDismissNotification = onDismissNotification,
                                onClearAllNotifications = onClearAllNotifications
                            )
                        }

                        // Search Bar
                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            TransactionSearchBar(
                                searchQuery = uiState.searchQuery,
                                onSearchQueryChange = onSearchQueryChange
                            )
                        }

                        // Recent Transactions Header Row
                        item {
                            Spacer(modifier = Modifier.height(2.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = stringResource(R.string.recent_transactions_text),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (uiState.searchQuery.isNotBlank()) {
                                            "Showing ${uiState.recentTransactions.size} matches"
                                        } else {
                                            "Showing ${uiState.recentTransactions.size} of ${uiState.filteredExpenses.size}"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                if (uiState.filteredExpenses.size > 5 && uiState.searchQuery.isBlank()) {
                                    TextButton(onClick = onToggleShowAllTransactions) {
                                        Text(
                                            text = if (uiState.showAllTransactions) "Show Less" else "See All (${uiState.filteredExpenses.size})",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                        }

                        if (uiState.recentTransactions.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (uiState.searchQuery.isNotBlank()) {
                                            "No transactions found matching '${uiState.searchQuery}'"
                                        } else {
                                            "No expenses logged for selected filter"
                                        },
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                            }
                        } else {
                            items(uiState.recentTransactions, key = { it.id }) { expense ->
                                ExpenseListItemCard(
                                    expense = expense,
                                    onEditExpense = onOpenEditExpense,
                                    onDeleteExpense = { onDeleteExpense(expense.id) }
                                )
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(88.dp))
                        }
                    }
                }

                AppTab.AUTO_PAY -> AutoPayScreen(
                    uiState = uiState,
                    onToggleAutoPay = onToggleAutoPay,
                    onOpenAddAutoPay = onOpenAddAutoPay,
                    onOpenEditAutoPay = onOpenEditAutoPay,
                    onDeleteAutoPay = onDeleteAutoPay
                )

                AppTab.DEBTS -> DebtTrackerScreen(
                    uiState = uiState,
                    onToggleDebt = onToggleDebt,
                    onOpenAddDebt = onOpenAddDebt,
                    onOpenEditDebt = onOpenEditDebt,
                    onDeleteDebt = onDeleteDebt
                )

                AppTab.ANALYTICS -> AnalyticsScreen(
                    uiState = uiState,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Add/Edit Expense Bottom Sheet
        if (uiState.showAddExpenseSheet) {
            AddEditExpenseBottomSheet(
                expenseToEdit = uiState.expenseToEdit,
                userCards = uiState.userCards,
                onSaveExpense = onSaveExpense,
                onDeleteExpense = onDeleteExpense,
                onDismiss = onCloseExpenseSheet
            )
        }

        // Add/Edit Auto-Pay Dialog
        if (uiState.showAddAutoPayDialog) {
            AddAutoPayDialog(
                autoPayToEdit = uiState.autoPayToEdit,
                userCards = uiState.userCards,
                onSaveAutoPay = onSaveAutoPay,
                onDeleteAutoPay = onDeleteAutoPay,
                onDismiss = onCloseAddAutoPay
            )
        }

        // Add/Edit Debt Dialog
        if (uiState.showAddDebtDialog) {
            AddDebtDialog(
                debtToEdit = uiState.debtToEdit,
                onSaveDebt = onSaveDebt,
                onDeleteDebt = onDeleteDebt,
                onDismiss = onCloseAddDebt
            )
        }

        // Add / Edit Card & Limit Dialog
        if (uiState.showAddEditCardDialog) {
            AddEditCardDialog(
                cardToEdit = uiState.cardToEdit,
                onSaveCard = onSaveCard,
                onDeleteCard = onDeleteCard,
                onDismiss = onCloseAddEditCard
            )
        }

        // Backup & Restore Dialog
        if (uiState.showBackupRestoreDialog) {
            val formattedDate = LocalDate.now()
                .format(DateTimeFormatter.ofPattern("dd_MMM"))
            BackupRestoreDialog(
                uiState = uiState,
                onExportBackup = { exportLauncher.launch("expense_backup_${formattedDate}.json") },
                onImportBackup = { importLauncher.launch("*/*") },
                onDismiss = onCloseBackupRestore
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ExpenseTrackerAppPreview() {
    MyExpenseTrackerTheme {
        ExpenseTrackerApp(
            uiState = ExpenseUiState(),
            onSelectTab = {},
            onSelectPeriod = {},
            onSelectCategory = {},
            onToggleAutoPay = {},
            onToggleDebt = {},
            onOpenAddExpense = {},
            onOpenEditExpense = {},
            onCloseExpenseSheet = {},
            onSaveExpense = {},
            onDeleteExpense = {}
        )
    }
}
