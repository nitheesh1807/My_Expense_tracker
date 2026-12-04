package nith.daily.myexpensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import nith.daily.myexpensetracker.data.model.AutoPay
import nith.daily.myexpensetracker.data.model.DebtItem
import nith.daily.myexpensetracker.data.model.Expense
import nith.daily.myexpensetracker.data.model.ExpenseCategory
import nith.daily.myexpensetracker.ui.components.AddAutoPayDialog
import nith.daily.myexpensetracker.ui.components.AddDebtDialog
import nith.daily.myexpensetracker.ui.components.AddEditExpenseBottomSheet
import nith.daily.myexpensetracker.ui.components.AnalyticsScreen
import nith.daily.myexpensetracker.ui.components.AutoPayScreen
import nith.daily.myexpensetracker.ui.components.DashboardTopSection
import nith.daily.myexpensetracker.ui.components.DebtTrackerScreen
import nith.daily.myexpensetracker.ui.components.ExpenseListItemCard
import nith.daily.myexpensetracker.ui.state.AppTab
import nith.daily.myexpensetracker.ui.state.ExpenseUiState
import nith.daily.myexpensetracker.ui.state.FilterPeriod
import nith.daily.myexpensetracker.ui.theme.MyExpenseTrackerTheme
import nith.daily.myexpensetracker.ui.viewmodel.ExpenseViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: ExpenseViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyExpenseTrackerTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                ExpenseTrackerApp(
                    uiState = uiState,
                    onSelectTab = viewModel::selectTab,
                    onSelectPeriod = viewModel::setPeriodFilter,
                    onSelectCategory = viewModel::setCategoryFilter,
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
                    onDeleteDebt = viewModel::deleteDebt
                )
            }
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
    onToggleAutoPay: (String) -> Unit,
    onToggleDebt: (String) -> Unit,
    onOpenAddExpense: () -> Unit,
    onOpenEditExpense: (Expense) -> Unit,
    onCloseExpenseSheet: () -> Unit,
    onSaveExpense: (Expense) -> Unit,
    onDeleteExpense: (String) -> Unit,
    onOpenAddAutoPay: () -> Unit = {},
    onOpenEditAutoPay: (AutoPay) -> Unit = {},
    onCloseAddAutoPay: () -> Unit = {},
    onSaveAutoPay: (AutoPay) -> Unit = {},
    onDeleteAutoPay: (String) -> Unit = {},
    onOpenAddDebt: () -> Unit = {},
    onOpenEditDebt: (DebtItem) -> Unit = {},
    onCloseAddDebt: () -> Unit = {},
    onSaveDebt: (DebtItem) -> Unit = {},
    onDeleteDebt: (String) -> Unit = {}
) {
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
                        AppTab.EXPENSES -> "Add Expense"
                        AppTab.AUTO_PAY -> "Add Auto-Pay Bill"
                        AppTab.DEBTS -> "Add Debt Record"
                        AppTab.ANALYTICS -> "Add Expense"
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
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Spacer(modifier = Modifier.height(8.dp))

                        DashboardTopSection(
                            uiState = uiState,
                            onSelectPeriod = onSelectPeriod,
                            onSelectCategory = onSelectCategory
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Recent Transactions",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        ExpenseListSection(
                            expenses = uiState.filteredExpenses,
                            onEditExpense = onOpenEditExpense,
                            onDeleteExpense = onDeleteExpense
                        )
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
                onSaveExpense = onSaveExpense,
                onDeleteExpense = onDeleteExpense,
                onDismiss = onCloseExpenseSheet
            )
        }

        // Add/Edit Auto-Pay Dialog
        if (uiState.showAddAutoPayDialog) {
            AddAutoPayDialog(
                autoPayToEdit = uiState.autoPayToEdit,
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
    }
}

@Composable
fun ExpenseListSection(
    expenses: List<Expense>,
    onEditExpense: (Expense) -> Unit,
    onDeleteExpense: (String) -> Unit
) {
    if (expenses.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 32.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Text(
                text = "No expenses logged for selected filter",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(expenses, key = { it.id }) { expense ->
                ExpenseListItemCard(
                    expense = expense,
                    onEditExpense = onEditExpense,
                    onDeleteExpense = { onDeleteExpense(expense.id) }
                )
            }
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
