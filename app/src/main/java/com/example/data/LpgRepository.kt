package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class LpgRepository(private val dao: LpgDao) {

    val allCustomers: Flow<List<Customer>> = dao.getAllCustomers()
    val allStocks: Flow<List<Stock>> = dao.getAllStocks()
    val allPurchases: Flow<List<Purchase>> = dao.getAllPurchases()
    val allSales: Flow<List<Sale>> = dao.getAllSales()
    val allExpenses: Flow<List<Expense>> = dao.getAllExpenses()
    val allPaymentHistory: Flow<List<PaymentHistory>> = dao.getAllPaymentHistory()

    fun getCustomerById(id: Int): Flow<Customer?> = dao.getCustomerByIdFlow(id)
    fun getPaymentsByCustomer(customerId: Int): Flow<List<PaymentHistory>> = dao.getPaymentHistoryByCustomer(customerId)
    fun getSetting(key: String): Flow<AppSetting?> = dao.observeSetting(key)

    // --- CUSTOMERS ---
    suspend fun insertCustomer(customer: Customer): Long = dao.insertCustomer(customer)
    suspend fun updateCustomer(customer: Customer) = dao.updateCustomer(customer)
    suspend fun deleteCustomer(customer: Customer) = dao.deleteCustomer(customer)

    // --- STOCKS ---
    suspend fun updateStock(stock: Stock) = dao.updateStock(stock)

    // --- PURCHASES ---
    suspend fun recordPurchase(purchase: Purchase) {
        // Record purchase
        dao.insertPurchase(purchase)

        // Update Stock: increase filled stock, update purchase price
        val existingStock = dao.getStock(purchase.brandName, purchase.sizeName)
        if (existingStock != null) {
            val updatedStock = existingStock.copy(
                filledStock = existingStock.filledStock + purchase.quantity,
                // Optional: Reduce empty stock if we swapped them
                emptyStock = maxOf(0, existingStock.emptyStock - purchase.quantity),
                purchasePrice = purchase.purchasePrice
            )
            dao.updateStock(updatedStock)
        } else {
            // If somehow doesn't exist, create it
            dao.insertStock(
                Stock(
                    brandName = purchase.brandName,
                    sizeName = purchase.sizeName,
                    filledStock = purchase.quantity,
                    emptyStock = 0,
                    purchasePrice = purchase.purchasePrice,
                    sellingPrice = purchase.purchasePrice * 1.15
                )
            )
        }
    }

    suspend fun deletePurchase(purchaseId: Int, brand: String, size: String, quantity: Int) {
        dao.deletePurchaseById(purchaseId)
        // Revert stock
        val stock = dao.getStock(brand, size)
        if (stock != null) {
            dao.updateStock(
                stock.copy(
                    filledStock = maxOf(0, stock.filledStock - quantity),
                    emptyStock = stock.emptyStock + quantity
                )
            )
        }
    }

    // --- SALES ---
    suspend fun recordSale(sale: Sale) {
        // Record sale
        dao.insertSale(sale)

        // Update stock: decrease filled stock, increase empty stock by returned cylinders
        val existingStock = dao.getStock(sale.brandName, sale.sizeName)
        if (existingStock != null) {
            val updatedStock = existingStock.copy(
                filledStock = maxOf(0, existingStock.filledStock - sale.quantity),
                emptyStock = existingStock.emptyStock + sale.cylindersReturned
            )
            dao.updateStock(updatedStock)
        }

        // Update Customer stats if it's a registered customer
        if (sale.customerId != null) {
            val customer = dao.getCustomerById(sale.customerId)
            if (customer != null) {
                val totalSaleValue = sale.quantity * sale.sellingPrice
                val updatedCustomer = customer.copy(
                    totalPurchase = customer.totalPurchase + totalSaleValue,
                    totalPaid = customer.totalPaid + sale.cashPaid,
                    totalDue = customer.totalDue + sale.dueAmount,
                    cylindersTaken = customer.cylindersTaken + sale.quantity,
                    cylindersReturned = customer.cylindersReturned + sale.cylindersReturned
                )
                dao.updateCustomer(updatedCustomer)
            }
        }
    }

    suspend fun deleteSale(saleId: Int, brand: String, size: String, quantity: Int, cylindersReturned: Int, customerId: Int?, saleAmount: Double, cashPaid: Double, dueAmount: Double) {
        dao.deleteSaleById(saleId)
        // Revert Stock
        val stock = dao.getStock(brand, size)
        if (stock != null) {
            dao.updateStock(
                stock.copy(
                    filledStock = stock.filledStock + quantity,
                    emptyStock = maxOf(0, stock.emptyStock - cylindersReturned)
                )
            )
        }
        // Revert Customer stats
        if (customerId != null) {
            val customer = dao.getCustomerById(customerId)
            if (customer != null) {
                dao.updateCustomer(
                    customer.copy(
                        totalPurchase = maxOf(0.0, customer.totalPurchase - saleAmount),
                        totalPaid = maxOf(0.0, customer.totalPaid - cashPaid),
                        totalDue = maxOf(0.0, customer.totalDue - dueAmount),
                        cylindersTaken = maxOf(0, customer.cylindersTaken - quantity),
                        cylindersReturned = maxOf(0, customer.cylindersReturned - cylindersReturned)
                    )
                )
            }
        }
    }

    // --- DUE PAYMENTS ---
    suspend fun recordPayment(payment: PaymentHistory) {
        dao.insertPayment(payment)

        // Update customer
        val customer = dao.getCustomerById(payment.customerId)
        if (customer != null) {
            val updatedCustomer = customer.copy(
                totalPaid = customer.totalPaid + payment.amountPaid,
                totalDue = maxOf(0.0, customer.totalDue - payment.amountPaid)
            )
            dao.updateCustomer(updatedCustomer)
        }
    }

    suspend fun deletePayment(paymentId: Int, customerId: Int, amount: Double) {
        dao.deletePaymentHistoryById(paymentId)
        val customer = dao.getCustomerById(customerId)
        if (customer != null) {
            dao.updateCustomer(
                customer.copy(
                    totalPaid = maxOf(0.0, customer.totalPaid - amount),
                    totalDue = customer.totalDue + amount
                )
            )
        }
    }

    // --- EXPENSES ---
    suspend fun recordExpense(expense: Expense) = dao.insertExpense(expense)
    suspend fun deleteExpense(expense: Expense) = dao.deleteExpense(expense)

    // --- SETTINGS ---
    suspend fun updateSetting(key: String, value: String) {
        dao.insertSetting(AppSetting(key, value))
    }

    suspend fun getSettingValue(key: String): String? {
        return dao.getSetting(key)?.value
    }
}
