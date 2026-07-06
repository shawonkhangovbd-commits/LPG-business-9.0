package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.BorderStroke
import com.example.data.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Customer
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomersScreen(
    viewModel: LpgViewModel,
    modifier: Modifier = Modifier
) {
    val filteredCustomers by viewModel.filteredCustomers.collectAsStateWithLifecycle()
    val selectedId = viewModel.selectedCustomerId

    if (selectedId != null) {
        CustomerDetailView(
            customerId = selectedId,
            viewModel = viewModel,
            onBack = { viewModel.selectedCustomerId = null }
        )
    } else {
        CustomerListView(
            customersList = filteredCustomers,
            viewModel = viewModel
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerListView(
    customersList: List<Customer>,
    viewModel: LpgViewModel
) {
    var showAddDialog by remember { mutableStateOf(false) }

    // Form inputs
    var name by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_customer_fab")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Customer")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Search field
            OutlinedTextField(
                value = viewModel.searchQuery,
                onValueChange = { viewModel.searchQuery = it },
                placeholder = { Text("কাস্টমার নাম বা মোবাইল নং দিয়ে খুজুন...") },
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
                    .testTag("customer_search_field"),
                shape = MaterialTheme.shapes.medium
            )

            Text(
                text = "মোট কাস্টমার তালিকা (${customersList.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            if (customersList.isEmpty()) {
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
                            imageVector = Icons.Default.PeopleOutline,
                            contentDescription = "No Customers",
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            text = "কোন কাস্টমার পাওয়া যায়নি",
                            color = MaterialTheme.colorScheme.outline,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 10.dp)
                ) {
                    items(customersList, key = { it.id }) { customer ->
                        CustomerRowItem(
                            customer = customer,
                            onClick = { viewModel.selectedCustomerId = customer.id }
                        )
                    }
                }
            }
        }

        // Add Customer Dialog
        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("নতুন কাস্টমার যোগ করুন") },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("কাস্টমার নাম *") },
                            modifier = Modifier.fillMaxWidth().testTag("customer_name_input")
                        )
                        OutlinedTextField(
                            value = mobile,
                            onValueChange = { mobile = it },
                            label = { Text("মোবাইল নাম্বার *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth().testTag("customer_mobile_input")
                        )
                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text("ঠিকানা") },
                            modifier = Modifier.fillMaxWidth().testTag("customer_address_input")
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (name.isNotBlank() && mobile.isNotBlank()) {
                                viewModel.addCustomer(name = name, mobile = mobile, address = address)
                                name = ""
                                mobile = ""
                                address = ""
                                showAddDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text("সংরক্ষণ করুন")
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
fun CustomerRowItem(
    customer: Customer,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("customer_row_${customer.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Circular Avatar Placeholder
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = customer.name.take(1).uppercase(),
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 18.sp
                    )
                }

                Column {
                    Text(
                        text = customer.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = customer.mobile,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                if (customer.totalDue > 0) {
                    Text(
                        text = "বাকি: ৳ ${customer.totalDue}",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                } else {
                    Text(
                        text = "পরিশোধিত",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
                Text(
                    text = "সিলিন্ডার জমা: ${customer.cylindersTaken - customer.cylindersReturned} টি",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDetailView(
    customerId: Int,
    viewModel: LpgViewModel,
    onBack: () -> Unit
) {
    val customerFlow = remember(customerId) { viewModel.getCustomerById(customerId) }
    val customer by customerFlow.collectAsStateWithLifecycle(initialValue = null)

    val allSales by viewModel.sales.collectAsStateWithLifecycle()
    val allPayments by viewModel.paymentHistory.collectAsStateWithLifecycle()

    val customerSales = remember(customerId, allSales) {
        allSales.filter { it.customerId == customerId }
    }
    val customerPayments = remember(customerId, allPayments) {
        allPayments.filter { it.customerId == customerId }
    }

    var showPayDueDialog by remember { mutableStateOf(false) }
    var payAmountStr by remember { mutableStateOf("") }
    var payMethod by remember { mutableStateOf("Cash") }
    var payNote by remember { mutableStateOf("") }

    if (customer == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val currentCustomer = customer!!

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(currentCustomer.name) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            // Customer Stats Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "মোবাইল: ${currentCustomer.mobile}",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "ঠিকানা: ${currentCustomer.address.ifBlank { "Unspecified" }}",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Button(
                                onClick = {
                                    payAmountStr = currentCustomer.totalDue.toString()
                                    showPayDueDialog = true
                                },
                                enabled = currentCustomer.totalDue > 0,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Text("বাকি আদায়")
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Divider()
                        Spacer(modifier = Modifier.height(16.dp))

                        Row(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("মোট ক্রয়", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                                Text("৳ ${currentCustomer.totalPurchase}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("মোট পরিশোধ", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                                Text("৳ ${currentCustomer.totalPaid}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("মোট বাকি", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                                Text(
                                    "৳ ${currentCustomer.totalDue}",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Text(
                                text = "নেওয়া সিলিন্ডার: ${currentCustomer.cylindersTaken} টি",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "ফেরত সিলিন্ডার: ${currentCustomer.cylindersReturned} টি",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Ledger Transaction list section
            item {
                Text(
                    text = "লেনদেন ইতিহাস (Ledger Records)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (customerSales.isEmpty() && customerPayments.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("কোন লেনদেন সম্পন্ন হয়নি", color = MaterialTheme.colorScheme.outline)
                    }
                }
            } else {
                // Combine and sort transactions chronologically
                val transactions = (customerSales.map { it to "SALE" } + customerPayments.map { it to "PAYMENT" })
                    .sortedByDescending {
                        val t1 = it.first
                        if (t1 is Sale) t1.date else (t1 as com.example.data.PaymentHistory).date
                    }

                items(transactions) { pair ->
                    val transObj = pair.first
                    val transType = pair.second

                    if (transType == "SALE" && transObj is Sale) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(imageVector = Icons.Default.ShoppingCart, contentDescription = "Sale Icon", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                        Text("গ্যাস বিক্রয়", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                    Text("${transObj.brandName} (${transObj.sizeName}) x ${transObj.quantity} টি", fontSize = 12.sp)
                                    val dateStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(transObj.date))
                                    Text(dateStr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text("৳ ${transObj.quantity * transObj.sellingPrice}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("নগদ পরিশোধ: ৳ ${transObj.cashPaid}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                    if (transObj.dueAmount > 0) {
                                        Text("বাকি: ৳ ${transObj.dueAmount}", fontSize = 11.sp, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    } else if (transType == "PAYMENT" && transObj is com.example.data.PaymentHistory) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Payment Icon", tint = Color(0xFF4CAF50), modifier = Modifier.size(16.dp))
                                        Text("বাকি পরিশোধ", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                    Text("পদ্ধতি: ${transObj.paymentMethod}", fontSize = 12.sp)
                                    if (!transObj.note.isNullOrBlank()) {
                                        Text("নোট: ${transObj.note}", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                                    }
                                    val dateStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(transObj.date))
                                    Text(dateStr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                                }

                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("৳ ${transObj.amountPaid}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF4CAF50))
                                    IconButton(onClick = { viewModel.deletePayment(transObj) }) {
                                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete payment", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Collect Dues Dialog
        if (showPayDueDialog) {
            AlertDialog(
                onDismissRequest = { showPayDueDialog = false },
                title = { Text("বাকি আদায়ের পেমেন্ট রিসিভ") },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = payAmountStr,
                            onValueChange = { payAmountStr = it },
                            label = { Text("আদায়কৃত টাকা (৳) *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth().testTag("due_pay_amount_input")
                        )

                        // Payment methods dropdown/selection
                        var expandedMethod by remember { mutableStateOf(false) }
                        val paymentMethods = listOf("Cash", "bKash", "Nagad", "Rocket", "Bank")
                        ExposedDropdownMenuBox(
                            expanded = expandedMethod,
                            onExpandedChange = { expandedMethod = !expandedMethod }
                        ) {
                            OutlinedTextField(
                                value = payMethod,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("পেমেন্ট পদ্ধতি") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedMethod) },
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = expandedMethod,
                                onDismissRequest = { expandedMethod = false }
                            ) {
                                paymentMethods.forEach { method ->
                                        DropdownMenuItem(
                                            text = { Text(method) },
                                            onClick = {
                                                payMethod = method
                                                expandedMethod = false
                                            }
                                        )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = payNote,
                            onValueChange = { payNote = it },
                            label = { Text("নোট/বিবরণ") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val amount = payAmountStr.toDoubleOrNull() ?: 0.0
                            if (amount > 0) {
                                viewModel.payDue(
                                    customerId = currentCustomer.id,
                                    amount = amount,
                                    paymentMethod = payMethod,
                                    note = payNote.ifBlank { null }
                                )
                                payAmountStr = ""
                                payNote = ""
                                showPayDueDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text("নিশ্চিত আদায় করুন")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showPayDueDialog = false }) {
                        Text("বাতিল")
                    }
                }
            )
        }
    }
}
