package com.morface.sadeaccounting

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.morface.sadeaccounting.ui.screens.CustomerScreen
import com.morface.sadeaccounting.ui.screens.InventoryScreen
import com.morface.sadeaccounting.ui.screens.InvoiceScreen
import com.morface.sadeaccounting.ui.screens.ProductScreen
import com.morface.sadeaccounting.ui.screens.ReportScreen
import com.morface.sadeaccounting.ui.screens.TransactionScreen
import com.morface.sadeaccounting.viewmodel.AccountingViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: AccountingViewModel by viewModels(
        factoryProducer = {
            val application = application as AccountingApplication
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AccountingViewModel(application.repository) as T
                }
            }
        }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AccountingAppTheme {
                AccountingApp(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountingApp(viewModel: AccountingViewModel) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("تراکنش‌ها", "مشتریان", "کالاها", "انبار", "فاکتورها", "گزارشات")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("سیستم حسابداری") }
            )
        },
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, title ->
                    NavigationBarItem(
                        icon = {
                            when (index) {
//                                0 -> Icon(Icons.Default.Payments, title)
                                0 -> Icon(Icons.Default.Info, title)
//                                1 -> Icon(Icons.Default.People, title)
                                1 -> Icon(Icons.Default.Info, title)
                                2 -> Icon(Icons.Default.ShoppingCart, title)
//                                3 -> Icon(Icons.Default.Inventory, title)
                                3 -> Icon(Icons.Default.Info, title)
//                                4 -> Icon(Icons.Default.Receipt, title)
                                4 -> Icon(Icons.Default.Info, title)
//                                5 -> Icon(Icons.Default.Analytics, title)
                                5 -> Icon(Icons.Default.Info, title)
                                else -> Icon(Icons.Default.Info, title)
                            }
                        },
                        label = { Text(title) },
                        selected = selectedTab == index,
                        onClick = { selectedTab = index }
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            when (selectedTab) {
                0 -> TransactionScreen(viewModel)
                1 -> CustomerScreen(viewModel)
                2 -> ProductScreen(viewModel)
                3 -> InventoryScreen(viewModel)
                4 -> InvoiceScreen(viewModel)
                5 -> ReportScreen(viewModel)
            }
        }
    }
}


@Composable
fun AccountingAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(content = content)
}





@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PreviewReportScreen() {
    AccountingAppTheme {
        // برای تست می‌توانید از ViewModel mock استفاده کنید
        ReportScreen(viewModel = androidx.lifecycle.viewmodel.compose.viewModel())
    }
}

