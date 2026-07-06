package com.example.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class LpgViewModel(private val repository: LpgRepository) : ViewModel() {

    // Navigation State
    var currentScreen by mutableStateOf("dashboard")
    var selectedCustomerId by mutableStateOf<Int?>(null)

    // Security PIN login state
    var isAppLocked by mutableStateOf(false)
    var isPinSetupRequired by mutableStateOf(false)
    var securityPin by mutableStateOf("1234")
    var shopName by mutableStateOf("LPG Trading Center")
    var shopAddress by mutableStateOf("Dhaka, Bangladesh")

    // Database Flows
    val customers = repository.allCustomers.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val stocks = repository.allStocks.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val purchases = repository.allPurchases.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val sales = repository.allSales.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val expenses = repository.allExpenses.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val paymentHistory = repository.allPaymentHistory.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Load security settings and shop details
        viewModelScope.launch {
            repository.getSetting("app_secured").collectLatest { setting ->
                isAppLocked = setting?.value == "true"
            }
        }
        viewModelScope.launch {
            repository.getSetting("security_pin").collectLatest { setting ->
                if (setting != null) {
                    securityPin = setting.value
                } else {
                    isPinSetupRequired = true
                }
            }
        }
        viewModelScope.launch {
            repository.getSetting("shop_name").collectLatest { setting ->
                if (setting != null) shopName = setting.value
            }
        }
        viewModelScope.launch {
            repository.getSetting("shop_address").collectLatest { setting ->
                if (setting != null) shopAddress = setting.value
            }
        }
    }

    // --- SECURITY ACTIONS ---
    fun unlockApp(enteredPin: String): Boolean {
        return if (enteredPin == securityPin) {
            isAppLocked = false
            true
        } else {
            false
        }
    }

    fun updateSecuritySettings(secured: Boolean, pin: String) {
        viewModelScope.launch {
            repository.updateSetting("app_secured", secured.toString())
            repository.updateSetting("security_pin", pin)
            securityPin = pin
        }
    }

    fun updateShopDetails(name: String, address: String) {
        viewModelScope.launch {
            repository.updateSetting("shop_name", name)
            repository.updateSetting("shop_address", address)
            shopName = name
            shopAddress = address
        }
    }

    // --- SEARCH / FILTER STATES ---
    var searchQuery by mutableStateOf("")

    // Filtered lists based on search
    val filteredCustomers = snapshotFlow { searchQuery }
        .combine(customers) { query, list ->
            if (query.isBlank()) list
            else list.filter {
                it.name.contains(query, ignoreCase = true) || it.mobile.contains(query)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredSales = snapshotFlow { searchQuery }
        .combine(sales) { query, list ->
            if (query.isBlank()) list
            else list.filter {
                it.customerName.contains(query, ignoreCase = true) ||
                it.invoiceNumber.contains(query, ignoreCase = true) ||
                it.brandName.contains(query, ignoreCase = true)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- CORE DATABASE WRITING METHODS ---
    fun addCustomer(name: String, mobile: String, address: String) {
        viewModelScope.launch {
            repository.insertCustomer(Customer(name = name, mobile = mobile, address = address))
        }
    }

    fun updateCustomer(customer: Customer) {
        viewModelScope.launch {
            repository.updateCustomer(customer)
        }
    }

    fun deleteCustomer(customer: Customer) {
        viewModelScope.launch {
            repository.deleteCustomer(customer)
        }
    }

    fun addSale(
        brandName: String,
        sizeName: String,
        customerId: Int?,
        customerName: String,
        quantity: Int,
        sellingPrice: Double,
        cashPaid: Double,
        dueAmount: Double,
        paymentMethod: String,
        cylindersReturned: Int
    ) {
        viewModelScope.launch {
            val invoiceNo = "INV-${System.currentTimeMillis() % 1000000}"
            val sale = Sale(
                brandName = brandName,
                sizeName = sizeName,
                customerId = customerId,
                customerName = customerName,
                quantity = quantity,
                sellingPrice = sellingPrice,
                cashPaid = cashPaid,
                dueAmount = dueAmount,
                paymentMethod = paymentMethod,
                date = System.currentTimeMillis(),
                invoiceNumber = invoiceNo,
                cylindersReturned = cylindersReturned
            )
            repository.recordSale(sale)
        }
    }

    fun deleteSale(sale: Sale) {
        viewModelScope.launch {
            val saleAmount = sale.quantity * sale.sellingPrice
            repository.deleteSale(
                saleId = sale.id,
                brand = sale.brandName,
                size = sale.sizeName,
                quantity = sale.quantity,
                cylindersReturned = sale.cylindersReturned,
                customerId = sale.customerId,
                saleAmount = saleAmount,
                cashPaid = sale.cashPaid,
                dueAmount = sale.dueAmount
            )
        }
    }

    fun addPurchase(
        brandName: String,
        sizeName: String,
        quantity: Int,
        purchasePrice: Double,
        supplier: String
    ) {
        viewModelScope.launch {
            val invoiceNo = "PUR-${System.currentTimeMillis() % 1000000}"
            val purchase = Purchase(
                brandName = brandName,
                sizeName = sizeName,
                quantity = quantity,
                purchasePrice = purchasePrice,
                supplier = supplier,
                date = System.currentTimeMillis(),
                invoiceNumber = invoiceNo
            )
            repository.recordPurchase(purchase)
        }
    }

    fun deletePurchase(purchase: Purchase) {
        viewModelScope.launch {
            repository.deletePurchase(
                purchaseId = purchase.id,
                brand = purchase.brandName,
                size = purchase.sizeName,
                quantity = purchase.quantity
            )
        }
    }

    fun payDue(customerId: Int, amount: Double, paymentMethod: String, note: String?) {
        viewModelScope.launch {
            val customer = customers.value.find { it.id == customerId }
            val cName = customer?.name ?: "Unknown Customer"
            val payment = PaymentHistory(
                customerId = customerId,
                customerName = cName,
                amountPaid = amount,
                date = System.currentTimeMillis(),
                paymentMethod = paymentMethod,
                note = note
            )
            repository.recordPayment(payment)
        }
    }

    fun deletePayment(payment: PaymentHistory) {
        viewModelScope.launch {
            repository.deletePayment(payment.id, payment.customerId, payment.amountPaid)
        }
    }

    fun addExpense(category: String, amount: Double, note: String?) {
        viewModelScope.launch {
            val expense = Expense(
                category = category,
                amount = amount,
                date = System.currentTimeMillis(),
                note = note
            )
            repository.recordExpense(expense)
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            repository.deleteExpense(expense)
        }
    }

    fun updateStockPrice(stock: Stock) {
        viewModelScope.launch {
            repository.updateStock(stock)
        }
    }

    fun getCustomerById(id: Int): Flow<Customer?> = repository.getCustomerById(id)

    // --- REVENUE / DASHBOARD METRICS CALCULATION ---
    // Help functions for dates
    private fun isSameDay(timestamp1: Long, timestamp2: Long): Boolean {
        val fmt = SimpleDateFormat("yyyyMMdd", Locale.US)
        return fmt.format(Date(timestamp1)) == fmt.format(Date(timestamp2))
    }

    private fun isWithinPastDays(timestamp: Long, days: Int): Boolean {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -days)
        return timestamp >= cal.timeInMillis
    }

    // Live dashboard metrics derived from existing lists!
    val todaySales = sales.map { list ->
        list.filter { isSameDay(it.date, System.currentTimeMillis()) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayPurchases = purchases.map { list ->
        list.filter { isSameDay(it.date, System.currentTimeMillis()) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayExpenses = expenses.map { list ->
        list.filter { isSameDay(it.date, System.currentTimeMillis()) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todaySalesSum = todaySales.map { list ->
        list.sumOf { it.quantity * it.sellingPrice }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val todayProfitSum = combine(todaySales, stocks) { sList, stockList ->
        sList.sumOf { sale ->
            val matchingStock = stockList.find { it.brandName == sale.brandName && it.sizeName == sale.sizeName }
            val purchasePrice = matchingStock?.purchasePrice ?: (sale.sellingPrice * 0.85) // Fallback 15% margin
            sale.quantity * (sale.sellingPrice - purchasePrice)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val todayExpenseSum = todayExpenses.map { list ->
        list.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val todayDueSum = todaySales.map { list ->
        list.sumOf { it.dueAmount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalDues = customers.map { list ->
        list.sumOf { it.totalDue }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalCylinderStocks = stocks.map { list ->
        var filled = 0
        var empty = 0
        list.forEach {
            filled += it.filledStock
            empty += it.emptyStock
        }
        Pair(filled, empty)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Pair(0, 0))

    // Cash = Total cash accumulated from sales paid in cash minus expenses
    val totalCashSum = combine(sales, paymentHistory, expenses) { sList, pList, eList ->
        val salesCash = sList.sumOf { it.cashPaid }
        val duesCollected = pList.sumOf { it.amountPaid }
        val expensesPaid = eList.sumOf { it.amount }
        maxOf(0.0, (salesCash + duesCollected) - expensesPaid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Alerts
    val lowStockAlerts = stocks.map { list ->
        list.filter { it.filledStock <= 3 }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- REPORT GENERATORS ---
    fun getReportData(filter: String): ReportData {
        val now = System.currentTimeMillis()
        val limit = when (filter) {
            "Daily" -> 1
            "Weekly" -> 7
            "Monthly" -> 30
            "Yearly" -> 365
            else -> 30
        }

        val rSales = sales.value.filter { isWithinPastDays(it.date, limit) }
        val rPurchases = purchases.value.filter { isWithinPastDays(it.date, limit) }
        val rExpenses = expenses.value.filter { isWithinPastDays(it.date, limit) }
        val rPayments = paymentHistory.value.filter { isWithinPastDays(it.date, limit) }

        val totalSales = rSales.sumOf { it.quantity * it.sellingPrice }
        val totalPurchases = rPurchases.sumOf { it.quantity * it.purchasePrice }
        val totalExpenses = rExpenses.sumOf { it.amount }
        val totalDuesCollected = rPayments.sumOf { it.amountPaid }

        val totalProfit = rSales.sumOf { sale ->
            val matchingStock = stocks.value.find { it.brandName == sale.brandName && it.sizeName == sale.sizeName }
            val purchasePrice = matchingStock?.purchasePrice ?: (sale.sellingPrice * 0.85)
            sale.quantity * (sale.sellingPrice - purchasePrice)
        }

        // Category breakdown for expenses
        val expenseBreakdown = rExpenses.groupBy { it.category }
            .mapValues { entry -> entry.value.sumOf { it.amount } }

        return ReportData(
            salesTotal = totalSales,
            purchasesTotal = totalPurchases,
            expensesTotal = totalExpenses,
            duesCollectedTotal = totalDuesCollected,
            netProfit = totalProfit - totalExpenses,
            expenseBreakdown = expenseBreakdown
        )
    }

    // --- BACKUP & RESTORE DATA MODEL ---
    fun exportBackupJson(): String {
        // A simple human-readable backup format
        val sb = java.lang.StringBuilder()
        sb.append("LPG_BACKUP_VERSION_9.0\n")
        sb.append("CUSTOMERS:\n")
        customers.value.forEach {
            sb.append("${it.name}|${it.mobile}|${it.address}|${it.totalDue}|${it.totalPurchase}|${it.totalPaid}|${it.cylindersTaken}|${it.cylindersReturned}\n")
        }
        sb.append("STOCKS:\n")
        stocks.value.forEach {
            sb.append("${it.brandName}|${it.sizeName}|${it.filledStock}|${it.emptyStock}|${it.purchasePrice}|${it.sellingPrice}\n")
        }
        sb.append("EXPENSES:\n")
        expenses.value.forEach {
            sb.append("${it.category}|${it.amount}|${it.date}|${it.note}\n")
        }
        return sb.toString()
    }

    fun importBackupJson(backupContent: String): Boolean {
        try {
            if (!backupContent.startsWith("LPG_BACKUP_VERSION_9.0")) return false
            val lines = backupContent.split("\n")
            var currentSection = ""
            viewModelScope.launch {
                for (line in lines) {
                    if (line.isBlank()) continue
                    if (line == "CUSTOMERS:") {
                        currentSection = "CUSTOMERS"
                        continue
                    }
                    if (line == "STOCKS:") {
                        currentSection = "STOCKS"
                        continue
                    }
                    if (line == "EXPENSES:") {
                        currentSection = "EXPENSES"
                        continue
                    }

                    val parts = line.split("|")
                    if (parts.size < 2) continue

                    when (currentSection) {
                        "CUSTOMERS" -> {
                            if (parts.size >= 8) {
                                repository.insertCustomer(
                                    Customer(
                                        name = parts[0],
                                        mobile = parts[1],
                                        address = parts[2],
                                        totalDue = parts[3].toDoubleOrNull() ?: 0.0,
                                        totalPurchase = parts[4].toDoubleOrNull() ?: 0.0,
                                        totalPaid = parts[5].toDoubleOrNull() ?: 0.0,
                                        cylindersTaken = parts[6].toIntOrNull() ?: 0,
                                        cylindersReturned = parts[7].toIntOrNull() ?: 0
                                    )
                                )
                            }
                        }
                        "STOCKS" -> {
                            if (parts.size >= 6) {
                                val bName = parts[0]
                                val sName = parts[1]
                                val filled = parts[2].toIntOrNull() ?: 0
                                val empty = parts[3].toIntOrNull() ?: 0
                                val pPrice = parts[4].toDoubleOrNull() ?: 0.0
                                val sPrice = parts[5].toDoubleOrNull() ?: 0.0

                                val existing = stocks.value.find { it.brandName == bName && it.sizeName == sName }
                                if (existing != null) {
                                    repository.updateStock(
                                        existing.copy(
                                            filledStock = filled,
                                            emptyStock = empty,
                                            purchasePrice = pPrice,
                                            sellingPrice = sPrice
                                        )
                                    )
                                } else {
                                    repository.updateStock(
                                        Stock(
                                            brandName = bName,
                                            sizeName = sName,
                                            filledStock = filled,
                                            emptyStock = empty,
                                            purchasePrice = pPrice,
                                            sellingPrice = sPrice
                                        )
                                    )
                                }
                            }
                        }
                        "EXPENSES" -> {
                            if (parts.size >= 4) {
                                repository.recordExpense(
                                    Expense(
                                        category = parts[0],
                                        amount = parts[1].toDoubleOrNull() ?: 0.0,
                                        date = parts[2].toLongOrNull() ?: System.currentTimeMillis(),
                                        note = parts[3]
                                    )
                                )
                            }
                        }
                    }
                }
            }
            return true
        } catch (e: Exception) {
            return false
        }
    }
}

data class ReportData(
    val salesTotal: Double,
    val purchasesTotal: Double,
    val expensesTotal: Double,
    val duesCollectedTotal: Double,
    val netProfit: Double,
    val expenseBreakdown: Map<String, Double>
)
