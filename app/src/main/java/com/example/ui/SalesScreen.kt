package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.data.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Customer
import com.example.data.Sale
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalesScreen(
    viewModel: LpgViewModel,
    modifier: Modifier = Modifier
) {
    val customers by viewModel.customers.collectAsStateWithLifecycle()
    val stocks by viewModel.stocks.collectAsStateWithLifecycle()
    val filteredSales by viewModel.filteredSales.collectAsStateWithLifecycle()

    var showAddDialog by remember { mutableStateOf(false) }

    // Dropdown list options
    val brands = listOf(
        "Omera", "Bashundhara", "UniGas", "Green LPG", "Fresh LPG",
        "Beximco LPG", "Petromax", "Jamuna LPG", "JMI LPG",
        "Universal LPG", "Sena LPG", "BP LPG", "Orion LPG"
    )
    val sizes = listOf("5.5 KG", "12 KG", "35 KG")

    // Form inputs
    var selectedBrand by remember { mutableStateOf(brands[0]) }
    var selectedSize by remember { mutableStateOf(sizes[1]) } // Default 12 KG
    var selectedCustomer by remember { mutableStateOf<Customer?>(null) } // null means Cash Customer
    var quantityStr by remember { mutableStateOf("1") }
    var sellingPriceStr by remember { mutableStateOf("") }
    var cashPaidStr by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("Cash") }
    var cylindersReturnedStr by remember { mutableStateOf("1") } // swap 1 for 1 by default

    // Set prices dynamically when Brand or Size changes
    LaunchedEffect(selectedBrand, selectedSize, stocks) {
        val stockItem = stocks.find { it.brandName == selectedBrand && it.sizeName == selectedSize }
        if (stockItem != null) {
            sellingPriceStr = stockItem.sellingPrice.toString()
            cashPaidStr = (stockItem.sellingPrice * (quantityStr.toDoubleOrNull() ?: 1.0)).toString()
        }
    }

    // Auto-update cashPaid when quantity or price changes (unless edited manually)
    LaunchedEffect(quantityStr, sellingPriceStr) {
        val qty = quantityStr.toDoubleOrNull() ?: 1.0
        val price = sellingPriceStr.toDoubleOrNull() ?: 0.0
        cashPaidStr = (qty * price).toString()
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_sale_fab")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Sale")
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Search Bar
            OutlinedTextField(
                value = viewModel.searchQuery,
                onValueChange = { viewModel.searchQuery = it },
                placeholder = { Text("কাস্টমার, ব্র্যান্ড বা ইনভয়েস নং খুজুন...") },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search icon") },
                trailingIcon = {
                    if (viewModel.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.searchQuery = "" }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .testTag("sales_search_field"),
                shape = MaterialTheme.shapes.medium
            )

            // Sales Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "সাম্প্রতিক বিক্রয়সমূহ (${filteredSales.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (filteredSales.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = "No Sales",
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            text = "কোন বিক্রয় রেকর্ড নেই",
                            color = MaterialTheme.colorScheme.outline,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 10.dp)
                ) {
                    items(filteredSales, key = { sale: Sale -> sale.id }) { sale ->
                        SaleItemRow(sale = sale, onDelete = { viewModel.deleteSale(sale) })
                    }
                }
            }
        }

        // Add Sale Dialog
        if (showAddDialog) {
            val stockItem = stocks.find { it.brandName == selectedBrand && it.sizeName == selectedSize }
            val availableStock = stockItem?.filledStock ?: 0

            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("নতুন বিক্রয় যোগ করুন") },
                text = {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            // Brand selection
                            var brandExpanded by remember { mutableStateOf(false) }
                            ExposedDropdownMenuBox(
                                expanded = brandExpanded,
                                onExpandedChange = { brandExpanded = !brandExpanded }
                            ) {
                                OutlinedTextField(
                                    value = selectedBrand,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("ব্র্যান্ড") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = brandExpanded) },
                                    modifier = Modifier
                                        .menuAnchor()
                                        .fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = brandExpanded,
                                    onDismissRequest = { brandExpanded = false }
                                ) {
                                    brands.forEach { brand ->
                                        DropdownMenuItem(
                                            text = { Text(brand) },
                                            onClick = {
                                                selectedBrand = brand
                                                brandExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            // Size selection
                            var sizeExpanded by remember { mutableStateOf(false) }
                            ExposedDropdownMenuBox(
                                expanded = sizeExpanded,
                                onExpandedChange = { sizeExpanded = !sizeExpanded }
                            ) {
                                OutlinedTextField(
                                    value = selectedSize,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("সাইজ") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sizeExpanded) },
                                    modifier = Modifier
                                        .menuAnchor()
                                        .fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = sizeExpanded,
                                    onDismissRequest = { sizeExpanded = false }
                                ) {
                                    sizes.forEach { size ->
                                        DropdownMenuItem(
                                            text = { Text(size) },
                                            onClick = {
                                                selectedSize = size
                                                sizeExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Stock Availability Notice
                        item {
                            Text(
                                text = "মজুদ ভর্তি সিলিন্ডার: $availableStock টি",
                                color = if (availableStock <= 3) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }

                        item {
                            // Customer selection
                            var customerExpanded by remember { mutableStateOf(false) }
                            ExposedDropdownMenuBox(
                                expanded = customerExpanded,
                                onExpandedChange = { customerExpanded = !customerExpanded }
                            ) {
                                OutlinedTextField(
                                    value = selectedCustomer?.name ?: "নগদ কাস্টমার (Cash Customer)",
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("ক্রেতা / কাস্টমার") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = customerExpanded) },
                                    modifier = Modifier
                                        .menuAnchor()
                                        .fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = customerExpanded,
                                    onDismissRequest = { customerExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("নগদ কাস্টমার (Cash Customer)") },
                                        onClick = {
                                            selectedCustomer = null
                                            customerExpanded = false
                                        }
                                    )
                                    customers.forEach { customer ->
                                        DropdownMenuItem(
                                            text = { Text("${customer.name} (${customer.mobile})") },
                                            onClick = {
                                                selectedCustomer = customer
                                                customerExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            OutlinedTextField(
                                value = quantityStr,
                                onValueChange = { quantityStr = it },
                                label = { Text("পরিমাণ (টি)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        item {
                            OutlinedTextField(
                                value = sellingPriceStr,
                                onValueChange = { sellingPriceStr = it },
                                label = { Text("বিক্রয় মূল্য (প্রতি সিলিন্ডার ৳)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        item {
                            OutlinedTextField(
                                value = cashPaidStr,
                                onValueChange = { cashPaidStr = it },
                                label = { Text("পরিশোধিত টাকা (৳)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        item {
                            OutlinedTextField(
                                value = cylindersReturnedStr,
                                onValueChange = { cylindersReturnedStr = it },
                                label = { Text("ফেরত দেওয়া খালি সিলিন্ডার (টি)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        item {
                            // Payment Method selection
                            var paymentMethodExpanded by remember { mutableStateOf(false) }
                            val paymentMethods = listOf("Cash", "bKash", "Nagad", "Rocket", "Bank")
                            ExposedDropdownMenuBox(
                                expanded = paymentMethodExpanded,
                                onExpandedChange = { paymentMethodExpanded = !paymentMethodExpanded }
                            ) {
                                OutlinedTextField(
                                    value = paymentMethod,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("পেমেন্ট পদ্ধতি") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = paymentMethodExpanded) },
                                    modifier = Modifier
                                        .menuAnchor()
                                        .fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = paymentMethodExpanded,
                                    onDismissRequest = { paymentMethodExpanded = false }
                                ) {
                                    paymentMethods.forEach { method ->
                                        DropdownMenuItem(
                                            text = { Text(method) },
                                            onClick = {
                                                paymentMethod = method
                                                paymentMethodExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val qty = quantityStr.toIntOrNull() ?: 1
                            val price = sellingPriceStr.toDoubleOrNull() ?: 0.0
                            val cash = cashPaidStr.toDoubleOrNull() ?: 0.0
                            val retCyl = cylindersReturnedStr.toIntOrNull() ?: 0

                            val totalValue = qty * price
                            val due = maxOf(0.0, totalValue - cash)

                            if (qty > availableStock) {
                                // Optional Stock warning block
                            }

                            viewModel.addSale(
                                brandName = selectedBrand,
                                sizeName = selectedSize,
                                customerId = selectedCustomer?.id,
                                customerName = selectedCustomer?.name ?: "Cash Customer",
                                quantity = qty,
                                sellingPrice = price,
                                cashPaid = cash,
                                dueAmount = due,
                                paymentMethod = if (due > 0 && cash == 0.0) "Due" else paymentMethod,
                                cylindersReturned = retCyl
                            )
                            showAddDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text("সাবমিট")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("বাতিল")
                    }
                }
            )
        }
    }
}

@Composable
fun SaleItemRow(
    sale: Sale,
    onDelete: () -> Unit
) {
    var showConfirmDelete by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sale_item_card_${sale.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = sale.customerName,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "ইনভয়েস: ${sale.invoiceNumber}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
                IconButton(onClick = { showConfirmDelete = true }) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Sale",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "${sale.brandName} - ${sale.sizeName}",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "পরিমাণ: ${sale.quantity} টি | ফেরত: ${sale.cylindersReturned} টি",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "মোট: ৳ ${sale.quantity * sale.sellingPrice}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    if (sale.dueAmount > 0) {
                        Text(
                            text = "বাকি: ৳ ${sale.dueAmount}",
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    } else {
                        Text(
                            text = "পরিশোধিত",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val dateStr = remember(sale.date) {
                    SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault()).format(Date(sale.date))
                }
                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )

                SuggestionChip(
                    onClick = { },
                    label = { Text(sale.paymentMethod) }
                )
            }
        }
    }

    if (showConfirmDelete) {
        AlertDialog(
            onDismissRequest = { showConfirmDelete = false },
            title = { Text("বিক্রয় রেকর্ড মুছুন?") },
            text = { Text("আপনি কি নিশ্চিতভাবে এই বিক্রয় রেকর্ডটি মুছে ফেলতে চান? এতে সিলিন্ডারের স্টক ও কাস্টমারের বাকি পুনরায় সমন্বয় করা হবে।") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete()
                        showConfirmDelete = false
                    }
                ) {
                    Text("মুছে ফেলুন", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDelete = false }) {
                    Text("বাতিল")
                }
            }
        )
    }
}
