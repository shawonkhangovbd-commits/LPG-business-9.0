package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        Customer::class,
        Stock::class,
        Purchase::class,
        Sale::class,
        PaymentHistory::class,
        Expense::class,
        AppSetting::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun lpgDao(): LpgDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "lpg_manager_database"
                )
                    .addCallback(AppDatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database.lpgDao())
                }
            }
        }

        suspend fun populateDatabase(dao: LpgDao) {
            val brands = listOf(
                "Omera", "Bashundhara", "UniGas", "Green LPG", "Fresh LPG",
                "Beximco LPG", "Petromax", "Jamuna LPG", "JMI LPG",
                "Universal LPG", "Sena LPG", "BP LPG", "Orion LPG"
            )
            val sizes = listOf("5.5 KG", "12 KG", "35 KG")

            for (brand in brands) {
                for (size in sizes) {
                    // Create stock entry with initial 10 empty and 10 filled cylinders
                    dao.insertStock(
                        Stock(
                            brandName = brand,
                            sizeName = size,
                            filledStock = 15,
                            emptyStock = 10,
                            purchasePrice = when (size) {
                                "5.5 KG" -> 600.0
                                "12 KG" -> 1100.0
                                else -> 3000.0
                            },
                            sellingPrice = when (size) {
                                "5.5 KG" -> 700.0
                                "12 KG" -> 1250.0
                                else -> 3400.0
                            }
                        )
                    )
                }
            }

            // Create some sample default settings (like security PIN setup)
            dao.insertSetting(AppSetting("app_secured", "false"))
            dao.insertSetting(AppSetting("security_pin", "1234")) // Default PIN
            dao.insertSetting(AppSetting("security_mode", "PIN")) // PIN or PASSWORD
            dao.insertSetting(AppSetting("shop_name", "LPG Trading Center"))
            dao.insertSetting(AppSetting("shop_address", "Dhaka, Bangladesh"))
        }
    }
}
