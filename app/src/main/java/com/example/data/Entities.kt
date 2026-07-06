package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "customers")
data class Customer(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val mobile: String,
    val address: String,
    val photoPath: String? = null,
    val totalDue: Double = 0.0,
    val totalPurchase: Double = 0.0,
    val totalPaid: Double = 0.0,
    val cylindersTaken: Int = 0,
    val cylindersReturned: Int = 0
)

@Entity(tableName = "stocks")
data class Stock(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val brandName: String,
    val sizeName: String,
    val filledStock: Int = 0,
    val emptyStock: Int = 0,
    val purchasePrice: Double = 0.0,
    val sellingPrice: Double = 0.0
) {
    val totalStock: Int
        get() = filledStock + emptyStock

    val profitPerCylinder: Double
        get() = sellingPrice - purchasePrice
}

@Entity(tableName = "purchases")
data class Purchase(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val brandName: String,
    val sizeName: String,
    val quantity: Int,
    val purchasePrice: Double,
    val supplier: String,
    val date: Long,
    val invoiceNumber: String
)

@Entity(tableName = "sales")
data class Sale(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val brandName: String,
    val sizeName: String,
    val customerId: Int? = null, // null for cash customer
    val customerName: String, // "Cash Customer" or Customer Name
    val quantity: Int,
    val sellingPrice: Double,
    val cashPaid: Double,
    val dueAmount: Double,
    val paymentMethod: String, // "Cash", "bKash", "Nagad", "Due"
    val date: Long,
    val invoiceNumber: String,
    val cylindersReturned: Int = 0 // cylinders returned during this sale transaction
)

@Entity(tableName = "payment_history")
data class PaymentHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerId: Int,
    val customerName: String,
    val amountPaid: Double,
    val date: Long,
    val paymentMethod: String, // "Cash", "bKash", "Nagad"
    val note: String? = null
)

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String, // "Transport", "Labour", "Shop Rent", "Fuel", "Miscellaneous"
    val amount: Double,
    val date: Long,
    val note: String? = null
)

@Entity(tableName = "settings")
data class AppSetting(
    @PrimaryKey val key: String,
    val value: String
)
