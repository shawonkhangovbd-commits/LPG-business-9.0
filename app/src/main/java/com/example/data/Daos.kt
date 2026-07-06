package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface LpgDao {

    // --- CUSTOMERS ---
    @Query("SELECT * FROM customers ORDER BY name ASC")
    fun getAllCustomers(): Flow<List<Customer>>

    @Query("SELECT * FROM customers WHERE id = :id")
    fun getCustomerByIdFlow(id: Int): Flow<Customer?>

    @Query("SELECT * FROM customers WHERE id = :id")
    suspend fun getCustomerById(id: Int): Customer?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: Customer): Long

    @Update
    suspend fun updateCustomer(customer: Customer)

    @Delete
    suspend fun deleteCustomer(customer: Customer)

    // --- STOCKS ---
    @Query("SELECT * FROM stocks ORDER BY brandName ASC, sizeName ASC")
    fun getAllStocks(): Flow<List<Stock>>

    @Query("SELECT * FROM stocks WHERE brandName = :brandName AND sizeName = :sizeName LIMIT 1")
    suspend fun getStock(brandName: String, sizeName: String): Stock?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStock(stock: Stock): Long

    @Update
    suspend fun updateStock(stock: Stock)

    // --- PURCHASES ---
    @Query("SELECT * FROM purchases ORDER BY date DESC")
    fun getAllPurchases(): Flow<List<Purchase>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchase(purchase: Purchase): Long

    @Query("DELETE FROM purchases WHERE id = :id")
    suspend fun deletePurchaseById(id: Int)

    // --- SALES ---
    @Query("SELECT * FROM sales ORDER BY date DESC")
    fun getAllSales(): Flow<List<Sale>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSale(sale: Sale): Long

    @Query("DELETE FROM sales WHERE id = :id")
    suspend fun deleteSaleById(id: Int)

    // --- PAYMENT HISTORY ---
    @Query("SELECT * FROM payment_history ORDER BY date DESC")
    fun getAllPaymentHistory(): Flow<List<PaymentHistory>>

    @Query("SELECT * FROM payment_history WHERE customerId = :customerId ORDER BY date DESC")
    fun getPaymentHistoryByCustomer(customerId: Int): Flow<List<PaymentHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(paymentHistory: PaymentHistory): Long

    @Query("DELETE FROM payment_history WHERE id = :id")
    suspend fun deletePaymentHistoryById(id: Int)

    // --- EXPENSES ---
    @Query("SELECT * FROM expenses ORDER BY date DESC")
    fun getAllExpenses(): Flow<List<Expense>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: Expense): Long

    @Delete
    suspend fun deleteExpense(expense: Expense)

    // --- SETTINGS ---
    @Query("SELECT * FROM settings WHERE `key` = :key LIMIT 1")
    suspend fun getSetting(key: String): AppSetting?

    @Query("SELECT * FROM settings WHERE `key` = :key LIMIT 1")
    fun observeSetting(key: String): Flow<AppSetting?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSetting(setting: AppSetting)
}
