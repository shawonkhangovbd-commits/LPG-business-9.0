package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.data.AppDatabase
import com.example.data.LpgRepository
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Setup Room Database and Repository asynchronously using Lifecycle Scope
        val database = AppDatabase.getDatabase(applicationContext, lifecycleScope)
        val repository = LpgRepository(database.lpgDao())

        // Create ViewModel
        val viewModel = ViewModelProvider(
            this,
            LpgViewModelFactory(repository)
        )[LpgViewModel::class.java]

        setContent {
            MyApplicationTheme {
                MainAppContainer(viewModel = viewModel)
            }
        }
    }
}

class LpgViewModelFactory(private val repository: LpgRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LpgViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LpgViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

@Composable
fun MainAppContainer(viewModel: LpgViewModel) {
    var isUnlocked by remember { mutableStateOf(!viewModel.isAppLocked) }

    // Synchronize lock state changes from VM settings
    LaunchedEffect(viewModel.isAppLocked) {
        isUnlocked = !viewModel.isAppLocked
    }

    if (!isUnlocked) {
        PinLockScreen(
            viewModel = viewModel,
            onUnlocked = { isUnlocked = true }
        )
    } else {
        AppNavigationShell(viewModel = viewModel)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigationShell(viewModel: LpgViewModel) {
    var showMoreBottomSheet by remember { mutableStateOf(false) }

    // Screen headers mapping
    val screenTitle = when (viewModel.currentScreen) {
        "dashboard" -> "ড্যাশবোর্ড (Dashboard)"
        "sales" -> "গ্যাস বিক্রয় (Sales)"
        "purchases" -> "সিলিন্ডার ক্রয় (Purchases)"
        "customers" -> "কাস্টমার ডিরেক্টরি"
        "dues" -> "বাকির খাতা (Due Book)"
        "stock" -> "সিলিন্ডার স্টক (Inventory)"
        "expenses" -> "দোকান খরচ (Expenses)"
        "reports" -> "ব্যবসায় রিপোর্ট (Reports)"
        "settings" -> "সেটিংস (Settings)"
        else -> "LPG Business Manager"
    }

    val isSubScreen = viewModel.currentScreen in listOf("purchases", "stock", "expenses", "reports")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = screenTitle,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    if (isSubScreen || (viewModel.currentScreen == "customers" && viewModel.selectedCustomerId != null)) {
                        IconButton(
                            onClick = {
                                if (viewModel.currentScreen == "customers" && viewModel.selectedCustomerId != null) {
                                    viewModel.selectedCustomerId = null
                                } else {
                                    viewModel.currentScreen = "dashboard"
                                }
                            }
                        ) {
                            Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    // Reset lock button quick-action
                    IconButton(
                        onClick = {
                            viewModel.isAppLocked = true
                        }
                    ) {
                        Icon(imageVector = Icons.Default.Lock, contentDescription = "Quick Lock", tint = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier.testTag("app_bottom_bar")
            ) {
                NavigationBarItem(
                    selected = viewModel.currentScreen == "dashboard" && !isSubScreen,
                    onClick = {
                        viewModel.currentScreen = "dashboard"
                        viewModel.selectedCustomerId = null
                    },
                    icon = { Icon(imageVector = Icons.Default.Dashboard, contentDescription = "Dashboard") },
                    label = { Text("ড্যাশবোর্ড") },
                    modifier = Modifier.testTag("nav_dashboard")
                )
                NavigationBarItem(
                    selected = viewModel.currentScreen == "sales",
                    onClick = { viewModel.currentScreen = "sales" },
                    icon = { Icon(imageVector = Icons.Default.ShoppingCart, contentDescription = "Sales") },
                    label = { Text("বিক্রয়") },
                    modifier = Modifier.testTag("nav_sales")
                )
                NavigationBarItem(
                    selected = viewModel.currentScreen == "customers",
                    onClick = { viewModel.currentScreen = "customers" },
                    icon = { Icon(imageVector = Icons.Default.People, contentDescription = "Customers") },
                    label = { Text("কাস্টমার") },
                    modifier = Modifier.testTag("nav_customers")
                )
                NavigationBarItem(
                    selected = viewModel.currentScreen == "dues",
                    onClick = { viewModel.currentScreen = "dues" },
                    icon = { Icon(imageVector = Icons.Default.AccessTime, contentDescription = "Dues") },
                    label = { Text("বাকি") },
                    modifier = Modifier.testTag("nav_dues")
                )
                NavigationBarItem(
                    selected = isSubScreen || viewModel.currentScreen == "settings",
                    onClick = { showMoreBottomSheet = true },
                    icon = { Icon(imageVector = Icons.Default.MoreHoriz, contentDescription = "More") },
                    label = { Text("মেনু") },
                    modifier = Modifier.testTag("nav_more")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (viewModel.currentScreen) {
                "dashboard" -> DashboardScreen(viewModel = viewModel, modifier = Modifier.padding(innerPadding))
                "sales" -> SalesScreen(viewModel = viewModel, modifier = Modifier.padding(innerPadding))
                "customers" -> CustomersScreen(viewModel = viewModel, modifier = Modifier.padding(innerPadding))
                "dues" -> DuesScreen(viewModel = viewModel, modifier = Modifier.padding(innerPadding))
                "stock" -> StockScreen(viewModel = viewModel, modifier = Modifier.padding(innerPadding))
                "purchases" -> PurchasesScreen(viewModel = viewModel, modifier = Modifier.padding(innerPadding))
                "expenses" -> ExpensesScreen(viewModel = viewModel, modifier = Modifier.padding(innerPadding))
                "reports" -> ReportsScreen(viewModel = viewModel, modifier = Modifier.padding(innerPadding))
                "settings" -> SettingsScreen(viewModel = viewModel, modifier = Modifier.padding(innerPadding))
                else -> DashboardScreen(viewModel = viewModel, modifier = Modifier.padding(innerPadding))
            }
        }
    }

    // Modal Sheet showing all features
    if (showMoreBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMoreBottomSheet = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "অন্যান্য অপশনসমূহ (More Menus)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BottomSheetMenuItem(
                        title = "সিলিন্ডার স্টক",
                        icon = Icons.Default.Storage,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            viewModel.currentScreen = "stock"
                            showMoreBottomSheet = false
                        }
                    )
                    BottomSheetMenuItem(
                        title = "সিলিন্ডার ক্রয়",
                        icon = Icons.Default.AddBusiness,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            viewModel.currentScreen = "purchases"
                            showMoreBottomSheet = false
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BottomSheetMenuItem(
                        title = "দোকান খরচ",
                        icon = Icons.Default.ReceiptLong,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            viewModel.currentScreen = "expenses"
                            showMoreBottomSheet = false
                        }
                    )
                    BottomSheetMenuItem(
                        title = "ব্যবসায় রিপোর্ট",
                        icon = Icons.Default.BarChart,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            viewModel.currentScreen = "reports"
                            showMoreBottomSheet = false
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BottomSheetMenuItem(
                        title = "অ্যাপ সেটিংস",
                        icon = Icons.Default.Settings,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            viewModel.currentScreen = "settings"
                            showMoreBottomSheet = false
                        }
                    )
                    // Spacer helper to keep grid balanced
                    Box(modifier = Modifier.weight(1f))
                }
                
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun BottomSheetMenuItem(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(80.dp)
            .clickable(onClick = onClick)
            .testTag("more_menu_$title"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
