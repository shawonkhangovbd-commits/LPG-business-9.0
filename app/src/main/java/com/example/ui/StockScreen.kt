package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Stock

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockScreen(
    viewModel: LpgViewModel,
    modifier: Modifier = Modifier
) {
    val stocks by viewModel.stocks.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }

    val filteredStocks = remember(stocks, searchQuery) {
        if (searchQuery.isBlank()) stocks
        else stocks.filter { it.brandName.contains(searchQuery, ignoreCase = true) || it.sizeName.contains(searchQuery) }
    }

    var selectedStockForEdit by remember { mutableStateOf<Stock?>(null) }
    var editPurchasePrice by remember { mutableStateOf("") }
    var editSellingPrice by remember { mutableStateOf("") }
    var editFilledStock by remember { mutableStateOf("") }
    var editEmptyStock by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Search
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("ব্র্যান্ড বা সিলিন্ডার সাইজ দিয়ে খুজুন...") },
            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search icon") },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear search")
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .testTag("stock_search_field"),
            shape = MaterialTheme.shapes.medium
        )

        // Count metrics banner
        val totalFilled = filteredStocks.sumOf { it.filledStock }
        val totalEmpty = filteredStocks.sumOf { it.emptyStock }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("মোট ভর্তি মজুদ", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text("$totalFilled টি", fontSize = 18.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("মোট খালি মজুদ", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("$totalEmpty / টি", fontSize = 18.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Text(
            text = "সিলিন্ডার ইনভেন্টরি তালিকা (${filteredStocks.size})",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(filteredStocks, key = { it.id }) { stock ->
                StockRowItem(
                    stock = stock,
                    onEdit = {
                        selectedStockForEdit = stock
                        editPurchasePrice = stock.purchasePrice.toString()
                        editSellingPrice = stock.sellingPrice.toString()
                        editFilledStock = stock.filledStock.toString()
                        editEmptyStock = stock.emptyStock.toString()
                    }
                )
            }
        }
    }

    // Edit Stock / Price Dialog
    if (selectedStockForEdit != null) {
        val activeStock = selectedStockForEdit!!
        AlertDialog(
            onDismissRequest = { selectedStockForEdit = null },
            title = { Text("${activeStock.brandName} (${activeStock.sizeName}) মূল্য ও স্টক সংশোধন") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = editPurchasePrice,
                        onValueChange = { editPurchasePrice = it },
                        label = { Text("ক্রয় মূল্য (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("edit_purchase_price")
                    )
                    OutlinedTextField(
                        value = editSellingPrice,
                        onValueChange = { editSellingPrice = it },
                        label = { Text("বিক্রয় মূল্য (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("edit_selling_price")
                    )
                    OutlinedTextField(
                        value = editFilledStock,
                        onValueChange = { editFilledStock = it },
                        label = { Text("ভর্তি সিলিন্ডার স্টক পরিমাণ (টি)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("edit_filled_stock")
                    )
                    OutlinedTextField(
                        value = editEmptyStock,
                        onValueChange = { editEmptyStock = it },
                        label = { Text("খালি সিলিন্ডার স্টক পরিমাণ (টি)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("edit_empty_stock")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val pPrice = editPurchasePrice.toDoubleOrNull() ?: activeStock.purchasePrice
                        val sPrice = editSellingPrice.toDoubleOrNull() ?: activeStock.sellingPrice
                        val filled = editFilledStock.toIntOrNull() ?: activeStock.filledStock
                        val empty = editEmptyStock.toIntOrNull() ?: activeStock.emptyStock

                        viewModel.updateStockPrice(
                            activeStock.copy(
                                purchasePrice = pPrice,
                                sellingPrice = sPrice,
                                filledStock = filled,
                                emptyStock = empty
                            )
                        )
                        selectedStockForEdit = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("সংরক্ষণ")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedStockForEdit = null }) {
                    Text("বাতিল")
                }
            }
        )
    }
}

@Composable
fun StockRowItem(
    stock: Stock,
    onEdit: () -> Unit
) {
    val isLowStock = stock.filledStock <= 3

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stock_row_${stock.brandName}_${stock.sizeName}"),
        colors = CardDefaults.cardColors(
            containerColor = if (isLowStock) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)
            else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = if (isLowStock) BorderStroke(1.dp, MaterialTheme.colorScheme.error) else null
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stock.brandName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "সাইজ: ${stock.sizeName}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isLowStock) {
                        SuggestionChip(
                            onClick = {},
                            label = { Text("গ্যাস শেষপ্রায়", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold) },
                            colors = SuggestionChipDefaults.suggestionChipColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                        )
                    }
                    IconButton(onClick = onEdit) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit prices", tint = MaterialTheme.colorScheme.primary)
                    }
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
                        text = "ভর্তি: ${stock.filledStock} টি | খালি: ${stock.emptyStock} টি",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "মোট সাকার সিলিন্ডার: ${stock.totalStock} টি",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "বিক্রয় মূল্য: ৳ ${stock.sellingPrice}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "ক্রয়: ৳ ${stock.purchasePrice} (লাভ: ৳ ${stock.profitPerCylinder}/টি)",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        }
    }
}
