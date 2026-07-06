package com.example.ui

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: LpgViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    var shopNameInput by remember { mutableStateOf(viewModel.shopName) }
    var shopAddressInput by remember { mutableStateOf(viewModel.shopAddress) }

    var enablePinLock by remember { mutableStateOf(viewModel.isAppLocked) }
    var pinCodeInput by remember { mutableStateOf(viewModel.securityPin) }

    var restoreTextInput by remember { mutableStateOf("") }
    var showRestoreSuccess by remember { mutableStateOf(false) }

    // Synchronize UI switch toggling with VM state changes
    LaunchedEffect(viewModel.isAppLocked) {
        enablePinLock = viewModel.isAppLocked
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        // Section 1: Business profile configuration
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Storefront, contentDescription = "Shop Profile", tint = MaterialTheme.colorScheme.primary)
                        Text("দোকান ও ব্যবসা প্রোফাইল", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }

                    OutlinedTextField(
                        value = shopNameInput,
                        onValueChange = { shopNameInput = it },
                        label = { Text("দোকানের নাম (Shop Name)") },
                        modifier = Modifier.fillMaxWidth().testTag("settings_shop_name_input")
                    )

                    OutlinedTextField(
                        value = shopAddressInput,
                        onValueChange = { shopAddressInput = it },
                        label = { Text("ঠিকানা (Address)") },
                        modifier = Modifier.fillMaxWidth().testTag("settings_shop_address_input")
                    )

                    Button(
                        onClick = {
                            viewModel.updateShopDetails(shopNameInput, shopAddressInput)
                            Toast.makeText(context, "দোকানের প্রোফাইল সফলভাবে সংরক্ষিত হয়েছে!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.align(Alignment.End).height(44.dp).testTag("settings_save_shop_button")
                    ) {
                        Text("সংরক্ষণ করুন")
                    }
                }
            }
        }

        // Section 2: Security & App Lock (PIN Setup)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Lock, contentDescription = "Security", tint = MaterialTheme.colorScheme.primary)
                            Text("অ্যাপ পিন লক (PIN Security)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }

                        Switch(
                            checked = enablePinLock,
                            onCheckedChange = { isChecked ->
                                enablePinLock = isChecked
                                viewModel.updateSecuritySettings(isChecked, pinCodeInput)
                                val msg = if (isChecked) "অ্যাপ লক সক্রিয় করা হয়েছে!" else "অ্যাপ লক নিষ্ক্রিয় করা হয়েছে!"
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.testTag("settings_lock_switch")
                        )
                    }

                    AnimatedVisibility(visible = enablePinLock) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = pinCodeInput,
                                onValueChange = { if (it.length <= 4) pinCodeInput = it },
                                label = { Text("৪ ডিজিটের নিরাপত্তা পিন সেট করুন") },
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                    keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("settings_pin_input")
                            )

                            Button(
                                onClick = {
                                    if (pinCodeInput.length == 4) {
                                        viewModel.updateSecuritySettings(true, pinCodeInput)
                                        Toast.makeText(context, "নিরাপত্তা পিন সফলভাবে আপডেট হয়েছে!", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, "৪ সংখ্যার পিন প্রদান করুন!", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.align(Alignment.End).height(44.dp).testTag("settings_save_pin_button")
                            ) {
                                Text("পিন আপডেট")
                            }
                        }
                    }
                }
            }
        }

        // Section 3: Local Backup & Recovery (Offline State Copy-Paste)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.CloudUpload, contentDescription = "Backup", tint = MaterialTheme.colorScheme.primary)
                        Text("লোকাল ডাটা ব্যাকআপ ও রিস্টোর", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }

                    Text(
                        text = "যেহেতু এই অ্যাপটি সম্পূর্ণ অফলাইন, আপনার ডাটা সুরক্ষিত রাখতে ব্যাকআপ কপি করুন এবং সেটি যেকোনো নোটপ্যাড বা ফাইলে পেস্ট করে সংরক্ষণ করুন। পরবর্তীতে রিস্টোর বক্সে কোডটি পেস্ট করে সাবমিট করলেই কাস্টমার ও স্টকের হিসাব ফিরে আসবে।",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val backupText = viewModel.exportBackupJson()
                                clipboardManager.setText(AnnotatedString(backupText))
                                Toast.makeText(context, "ব্যাকআপ ডাটা কপি করা হয়েছে! দয়া করে এটি কোথাও পেস্ট করে রাখুন।", Toast.LENGTH_LONG).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            modifier = Modifier.weight(1f).height(44.dp).testTag("settings_backup_button")
                        ) {
                            Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ব্যাকআপ কপি")
                        }
                    }

                    Divider(modifier = Modifier.padding(vertical = 4.dp))

                    Text(
                        text = "ডাটা পুনরুদ্ধার / রিস্টোর",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )

                    OutlinedTextField(
                        value = restoreTextInput,
                        onValueChange = { restoreTextInput = it },
                        label = { Text("পূর্বের ব্যাকআপ কোড এখানে পেস্ট করুন") },
                        modifier = Modifier.fillMaxWidth().height(120.dp).testTag("settings_restore_text_input"),
                        maxLines = 5
                    )

                    Button(
                        onClick = {
                            if (restoreTextInput.isNotBlank()) {
                                val success = viewModel.importBackupJson(restoreTextInput)
                                if (success) {
                                    showRestoreSuccess = true
                                    restoreTextInput = ""
                                } else {
                                    Toast.makeText(context, "ত্রুটি! অকার্যকর ব্যাকআপ কোড। সঠিক কোড পেস্ট করুন।", Toast.LENGTH_LONG).show()
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth().height(44.dp).testTag("settings_restore_button")
                    ) {
                        Icon(imageVector = Icons.Default.SettingsBackupRestore, contentDescription = "Restore", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("রিস্টোর সম্পন্ন করুন")
                    }
                }
            }
        }
    }

    if (showRestoreSuccess) {
        AlertDialog(
            onDismissRequest = { showRestoreSuccess = false },
            title = { Text("সফল রিস্টোর!") },
            text = { Text("অভিনন্দন! আপনার ব্যাকআপ ডাটা সফলভাবে রিস্টোর হয়েছে এবং স্টক, কাস্টমার এবং সমস্ত রেকর্ড পুনরায় আপডেট করা হয়েছে।") },
            confirmButton = {
                Button(onClick = { showRestoreSuccess = false }) {
                    Text("ঠিক আছে")
                }
            }
        )
    }
}
