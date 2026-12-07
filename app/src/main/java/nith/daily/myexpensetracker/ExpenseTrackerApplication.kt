package nith.daily.myexpensetracker

import android.app.Application
import nith.daily.myexpensetracker.data.local.AppDatabase
import nith.daily.myexpensetracker.data.repository.ExpenseRepository

class ExpenseTrackerApplication : Application() {

    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy {
        ExpenseRepository(
            expenseDao = database.expenseDao(),
            autoPayDao = database.autoPayDao(),
            debtDao = database.debtDao(),
            userCardDao = database.userCardDao()
        )
    }
}
