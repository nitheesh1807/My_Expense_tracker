package nith.daily.myexpensetracker.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import nith.daily.myexpensetracker.data.local.dao.AutoPayDao
import nith.daily.myexpensetracker.data.local.dao.DebtDao
import nith.daily.myexpensetracker.data.local.dao.ExpenseDao
import nith.daily.myexpensetracker.data.local.dao.UserCardDao
import nith.daily.myexpensetracker.data.local.entity.AutoPayEntity
import nith.daily.myexpensetracker.data.local.entity.DebtEntity
import nith.daily.myexpensetracker.data.local.entity.ExpenseEntity
import nith.daily.myexpensetracker.data.local.entity.UserCardEntity

@Database(
    entities = [
        ExpenseEntity::class,
        AutoPayEntity::class,
        DebtEntity::class,
        UserCardEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun expenseDao(): ExpenseDao
    abstract fun autoPayDao(): AutoPayDao
    abstract fun debtDao(): DebtDao
    abstract fun userCardDao(): UserCardDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE expenses ADD COLUMN isRefund INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE expenses ADD COLUMN isIncome INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "expense_tracker_db"
                )
                .addMigrations(MIGRATION_3_4, MIGRATION_4_5)
                .fallbackToDestructiveMigration(true)
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
