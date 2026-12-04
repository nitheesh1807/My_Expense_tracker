# Project Plan

Personal Expense Tracker Android app built with Jetpack Compose and Material 3 design.
Color Motif: Light-green financial theme, with category-specific colors (e.g. Red for Food, Blue for Transport, Green for Groceries, Yellow for Utilities, etc.).
Key Features:
1. Home Dashboard: 'Total Spent' summary card at the top, scrollable recent transaction list, daily expense tracking.
2. Floating Action Button (FAB): Opens a Material 3 BottomSheet / screen to add or edit expense records.
3. Itemized Grocery Expenses: When adding/editing grocery items, allow itemized breakdown (item name, weight/quantity, item cost, GST amount -> auto-calculates total amount).
4. Analytics & Charts: Weekly basis and Monthly basis charts (expense breakdown, trends, category distribution).
5. Auto-pay Management: Set up and manage recurring / auto-pay expenses with automatic status updates.
6. Dues & Debt Tracker: Track amounts pending to pay / due amounts per person (who owes whom, due dates, settled status).
7. Full CRUD (Add/Edit/Delete) for expenses, categories, grocery items, auto-pays, and dues.

## Project Brief

# Project Brief: Personal Expense Tracker App

## Features
1. **Dashboard & Transaction Management**: Home screen featuring a "Total Spent" summary card, scrollable recent transactions list, daily expense tracking, and full CRUD (Add/Edit/Delete) capabilities for expenses and categories via Material 3 BottomSheet workflows.
2. **Itemized Grocery Expense Builder**: Dedicated itemized breakdown for grocery entries allowing entry of item name, quantity/weight, item cost, and GST calculation with automatic total calculation.
3. **Analytics & Category Breakdown**: Interactive weekly and monthly expense charts showcasing spending trends, category distributions, and category-specific color coding (e.g., Red for Food, Blue for Transport, Green for Groceries, Yellow for Utilities).
4. **Auto-Pay & Recurring Expenses**: Setup and status management for recurring payments with automated status updates.
5. **Dues & Debt Tracker**: Per-person debt and loan tracker monitoring pending amounts, due dates, and settlement statuses.

## High-Level Tech Stack
* **Language**: Kotlin
* **UI Framework**: Jetpack Compose with Material 3 (light-green financial motif)
* **Navigation & Adaptive Strategy**: Jetpack Navigation 3 (state-driven) and Compose Material Adaptive library (`androidx.compose.material3.adaptive`)
* **Architecture & State**: MVVM with Android Architecture Components (ViewModel, Kotlin Coroutines, StateFlow)

## Implementation Steps
**Total Duration:** 18h 21m 26s

### Task_1_DataModelsAndTheme: Setup application theme (Material 3 light-green financial color motif), data models (Expense, Category, GroceryItem, AutoPay, DebtItem), and ViewModel state management.
- **Status:** COMPLETED
- **Updates:** Defined Material 3 light-green financial theme with category colors, data models for Expense, GroceryItem, AutoPay, DebtItem, ViewModel state management with seed data, and initial dashboard scaffold.
- **Acceptance Criteria:**
  - Light-green financial Material 3 theme defined
  - Data models and ViewModel state structured for expenses, groceries, auto-pays, and debt items
  - Project builds successfully

### Task_2_DashboardAndExpenseManagement: Implement Dashboard screen with Total Spent summary card, recent transactions list, and Material 3 BottomSheet workflow for Add/Edit/Delete expenses with category-specific colors.
- **Status:** COMPLETED
- **Updates:** Dashboard screen implemented with Total Spent card, daily/weekly/monthly breakdown pills, category spending summary bar, category filter chips with category colors (Red for Food, Blue for Transport, Green for Groceries, Yellow for Utilities), scrollable transaction list, and M3 ModalBottomSheet for Add/Edit/Delete expense workflow.
- **Acceptance Criteria:**
  - Total Spent summary card and scrollable recent transaction list implemented
  - Add/Edit/Delete expense BottomSheet working with category color indicators (Red for Food, Blue for Transport, Green for Groceries, Yellow for Utilities)
  - State flows update UI dynamically

### Task_3_GroceryBuilderAndAnalytics: Build Itemized Grocery Builder screen/modal (entry for item name, quantity/weight, cost, GST calculation, auto sum) and Weekly/Monthly expense breakdown analytics charts.
- **Status:** COMPLETED
- **Updates:** Implemented Itemized Grocery Builder Modal with auto GST calculation, weight/qty entry, line item management, and auto-sum expense calculation. Created AnalyticsScreen with Weekly vs Monthly toggle, Compose Canvas bar chart and donut chart with category colors, and summary stat cards. Integrated 4-tab bottom navigation (Transactions, Analytics, Auto-Pay, Dues).
- **Acceptance Criteria:**
  - Grocery builder calculates GST and auto sum total for itemized items correctly
  - Weekly and Monthly charts render category breakdown visually
  - Navigation seamlessly connects dashboard and grocery/analytics views

### Task_4_AutoPayAndDebtTracker: Build Auto-Pay payment management screen and Per-person Dues & Debt tracker screen with pending amounts, due dates, and settlement status toggle.
- **Status:** COMPLETED
- **Updates:** Implemented AutoPayScreen and DebtTrackerScreen with overview summary cards, status badges, settlement toggles, action dialogs, and integrated state management. Unit tests passed and debug build succeeded.
- **Acceptance Criteria:**
  - Auto-pay recurring payments list and status management functional
  - Per-person debt and loan pending tracker created with due dates and settlement status toggling
  - All navigation paths integrated
- **Duration:** 18h 21m 26s

### Task_5_RunAndVerify: Run and verify application stability, ensure light-green UI consistency, test full expense lifecycle, confirm alignment with user requirements, report critical UI issues, and confirm app does not crash.
- **Status:** IN_PROGRESS
- **Acceptance Criteria:**
  - build pass
  - app does not crash
  - make sure all existing tests pass
  - critic_agent verifies application stability, full feature set functionality, and UI alignment
- **StartTime:** 2026-12-04 11:17:05 IST

