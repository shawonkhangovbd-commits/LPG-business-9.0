package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun ReportsScreen(
    viewModel: LpgViewModel,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf("Monthly") }
    val filters = listOf("Daily", "Weekly", "Monthly", "Yearly")

    // Collect updates from sales/purchases/expenses to trigger live report updates
    val sales by viewModel.sales.collectAsStateWithLifecycle()
    val purchases by viewModel.purchases.collectAsStateWithLifecycle()
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()
    val payments by viewModel.paymentHistory.collectAsStateWithLifecycle()

    val reportData = remember(selectedFilter, sales, purchases, expenses, payments) {
        viewModel.getReportData(selectedFilter)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        // Filter Row Selection
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) },
                        modifier = Modifier.weight(1f).testTag("filter_chip_$filter")
                    )
                }
            }
        }

        // Profit & Loss Header Card
        item {
            val isProfit = reportData.netProfit >= 0
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("report_net_profit_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isProfit) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "নীট লাভ / লোকসান (Net Margin)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isProfit) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer
                    )
                    Text(
                        text = "৳ ${String.format("%.1f", reportData.netProfit)}",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Black,
                        color = if (isProfit) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = if (isProfit) "ব্যবসায় লাভ হচ্ছে, বজায় রাখুন!" else "পরিচালনা খরচ নিয়ন্ত্রণে আনুন!",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isProfit) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Native Bar Chart Visualizer
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("আয় ও ব্যয়ের গ্রাফিক্যাল তুলনা", fontWeight = FontWeight.Bold, fontSize = 14.sp)

                    val maxVal = maxOf(reportData.salesTotal, reportData.purchasesTotal + reportData.expensesTotal, 1.0)

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Bar 1: Sales (Earning)
                        BarMetric(
                            title = "মোট বিক্রয় (৳ ${String.format("%.0f", reportData.salesTotal)})",
                            color = MaterialTheme.colorScheme.primary,
                            fraction = (reportData.salesTotal / maxVal).toFloat()
                        )

                        // Bar 2: Purchases (Cost)
                        BarMetric(
                            title = "মোট ক্রয় (৳ ${String.format("%.0f", reportData.purchasesTotal)})",
                            color = MaterialTheme.colorScheme.secondary,
                            fraction = (reportData.purchasesTotal / maxVal).toFloat()
                        )

                        // Bar 3: Expenses (Costs)
                        BarMetric(
                            title = "পরিচালনা ব্যয় (৳ ${String.format("%.0f", reportData.expensesTotal)})",
                            color = MaterialTheme.colorScheme.error,
                            fraction = (reportData.expensesTotal / maxVal).toFloat()
                        )
                    }
                }
            }
        }

        // Financial Ledger List
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("বিস্তারিত বিবরণী (Financial Breakdown)", fontWeight = FontWeight.Bold, fontSize = 14.sp)

                    FinancialReportRow(label = "১. মোট বিক্রয় (Sales)", amount = reportData.salesTotal, color = MaterialTheme.colorScheme.primary)
                    FinancialReportRow(label = "২. কাস্টমার আদায় (Dues Collected)", amount = reportData.duesCollectedTotal, color = Color(0xFF4CAF50))
                    FinancialReportRow(label = "৩. সিলিন্ডার ক্রয় (Purchases)", amount = reportData.purchasesTotal, color = MaterialTheme.colorScheme.secondary)
                    FinancialReportRow(label = "৪. দোকান খরচ (Expenses)", amount = reportData.expensesTotal, color = MaterialTheme.colorScheme.error)
                }
            }
        }

        // Expense breakdown analysis
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("খাতওয়ারী খরচের বিশ্লেষণ", fontWeight = FontWeight.Bold, fontSize = 14.sp)

                    if (reportData.expenseBreakdown.isEmpty()) {
                        Text("এই মেয়াদে কোন খরচ রেকর্ড নেই।", color = MaterialTheme.colorScheme.outline, fontSize = 13.sp)
                    } else {
                        val totalExpenses = reportData.expenseBreakdown.values.sum()
                        reportData.expenseBreakdown.forEach { (category, amount) ->
                            val percent = if (totalExpenses > 0) (amount / totalExpenses * 100).toInt() else 0
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(category, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text("৳ $amount ($percent%)", fontSize = 13.sp, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                                }
                                LinearProgressIndicator(
                                    progress = { (amount / totalExpenses).toFloat() },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                                    color = MaterialTheme.colorScheme.error,
                                    trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BarMetric(
    title: String,
    color: Color,
    fraction: Float
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction = fraction.coerceIn(0.01f, 1f))
                    .clip(RoundedCornerShape(8.dp))
                    .background(color)
            )
        }
    }
}

@Composable
fun FinancialReportRow(
    label: String,
    amount: Double,
    color: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(10.dp).background(color, CircleShape))
            Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text("৳ ${String.format("%.1f", amount)}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}
