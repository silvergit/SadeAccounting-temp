package com.morface.sadeaccounting.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.morface.sadeaccounting.data.entities.*
import com.morface.sadeaccounting.ui.components.EmptyState
import com.morface.sadeaccounting.viewmodel.AccountingViewModel
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoiceScreen(viewModel: AccountingViewModel) {
    var selectedTab by remember { mutableStateOf(0) }
    val invoiceTabs = listOf("همه فاکتورها", "فروش", "خرید")
    var showCreateDialog by remember { mutableStateOf(false) }

    val allInvoices by viewModel.allInvoices.collectAsState(emptyList())
    val saleInvoices by viewModel.saleInvoices.collectAsState(emptyList())
    val purchaseInvoices by viewModel.purchaseInvoices.collectAsState(emptyList())
    val customers by viewModel.allCustomers.collectAsState(emptyList())
    val products by viewModel.allProducts.collectAsState(emptyList())

    val currentInvoices = when (selectedTab) {
        0 -> allInvoices
        1 -> saleInvoices
        2 -> purchaseInvoices
        else -> allInvoices
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true }
            ) {
//                Icon(Icons.Default.Receipt, "صدور فاکتور جدید")
                Icon(Icons.Default.Info, "صدور فاکتور جدید")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // تب‌های فاکتور
            TabRow(selectedTabIndex = selectedTab) {
                invoiceTabs.forEachIndexed { index, title ->
                    Tab(
                        text = { Text(title) },
                        selected = selectedTab == index,
                        onClick = { selectedTab = index }
                    )
                }
            }

            // آمار سریع
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                InvoiceStatCard(
                    title = "کل فاکتورها",
                    value = allInvoices.size.toString(),
//                    icon = Icons.Default.Receipt,
                    icon = Icons.Default.Info,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                InvoiceStatCard(
                    title = "فروش",
                    value = saleInvoices.size.toString(),
//                    icon = Icons.Default.TrendingUp,
                    icon = Icons.Default.Info,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                InvoiceStatCard(
                    title = "خرید",
                    value = purchaseInvoices.size.toString(),
//                    icon = Icons.Default.TrendingDown,
                    icon = Icons.Default.Info,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // لیست فاکتورها
            if (currentInvoices.isEmpty()) {
                EmptyState(
                    message = when (selectedTab) {
                        0 -> "فاکتوری وجود ندارد"
                        1 -> "فاکتور فروشی وجود ندارد"
                        2 -> "فاکتور خریدی وجود ندارد"
                        else -> "فاکتوری وجود ندارد"
                    },
                    actionMessage = "برای صدور فاکتور جدید روی + کلیک کنید",
//                    icon = Icons.Default.Receipt
                    icon = Icons.Default.Info
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(currentInvoices) { invoice ->
                        InvoiceItem(
                            invoice = invoice,
                            onView = {
                                // مشاهده جزئیات فاکتور
                            },
                            onEdit = {
                                // ویرایش فاکتور
                            },
                            onDelete = {
                                viewModel.deleteInvoice(invoice)
                            },
                            onStatusChange = { newStatus ->
                                viewModel.updateInvoiceStatus(invoice, newStatus)
                            }
                        )
                    }
                }
            }
        }
    }

    // دیالوگ ایجاد فاکتور
    if (showCreateDialog) {
        CreateInvoiceDialog(
            customers = customers,
            products = products,
            onDismiss = { showCreateDialog = false },
            onCreateInvoice = { invoiceType, customerId, customerName, items, tax, discount, notes ->
                when (invoiceType) {
                    InvoiceType.SALE -> viewModel.createSaleInvoice(
                        customerId, customerName, items, tax, discount, notes
                    )
                    InvoiceType.PURCHASE -> viewModel.createPurchaseInvoice(
                        customerId, customerName, items, tax, discount, notes
                    )
                }
            }
        )
    }
}

@Composable
fun InvoiceStatCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoiceItem(
    invoice: InvoiceEntity,
    onView: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onStatusChange: (InvoiceStatus) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // ردیف اول: شماره فاکتور و مبلغ
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "فاکتور ${invoice.invoiceNumber}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = invoice.customerName,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "%,.0f تومان".format(invoice.finalAmount),
                    fontWeight = FontWeight.Bold,
                    color = if (invoice.type == InvoiceType.SALE)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ردیف دوم: تاریخ و وضعیت
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = invoice.date,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // وضعیت فاکتور
                StatusChip(status = invoice.status)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // دکمه‌های action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // دکمه تغییر وضعیت
                StatusDropdown(
                    currentStatus = invoice.status,
                    onStatusChange = onStatusChange
                )

                // دکمه‌های action
                Row {
                    TextButton(onClick = onView) {
                        Text("مشاهده")
                    }
                    TextButton(onClick = onEdit) {
                        Text("ویرایش")
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "حذف",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatusChip(status: InvoiceStatus) {
    val (text, color) = when (status) {
        InvoiceStatus.DRAFT -> "پیش‌نویس" to MaterialTheme.colorScheme.outline
        InvoiceStatus.ISSUED -> "صادر شده" to MaterialTheme.colorScheme.primary
        InvoiceStatus.SENT -> "ارسال شده" to MaterialTheme.colorScheme.secondary
        InvoiceStatus.PAID -> "پرداخت شده" to Color(0xFF4CAF50)
        InvoiceStatus.OVERDUE -> "معوقه" to MaterialTheme.colorScheme.error
        InvoiceStatus.CANCELLED -> "لغو شده" to MaterialTheme.colorScheme.error
    }

    Surface(
        color = color.copy(alpha = 0.1f),
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun StatusDropdown(
    currentStatus: InvoiceStatus,
    onStatusChange: (InvoiceStatus) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Button(
            onClick = { expanded = true },
            colors = ButtonDefaults.buttonColors(
                containerColor = when (currentStatus) {
                    InvoiceStatus.PAID -> Color(0xFF4CAF50)
                    InvoiceStatus.OVERDUE -> MaterialTheme.colorScheme.error
                    InvoiceStatus.CANCELLED -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.primary
                }
            )
        ) {
            Text("تغییر وضعیت")
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            InvoiceStatus.entries.forEach { status ->
                DropdownMenuItem(
                    text = { Text(getStatusText(status)) },
                    onClick = {
                        onStatusChange(status)
                        expanded = false
                    }
                )
            }
        }
    }
}

private fun getStatusText(status: InvoiceStatus): String {
    return when (status) {
        InvoiceStatus.DRAFT -> "پیش‌نویس"
        InvoiceStatus.ISSUED -> "صادر شده"
        InvoiceStatus.SENT -> "ارسال شده"
        InvoiceStatus.PAID -> "پرداخت شده"
        InvoiceStatus.OVERDUE -> "معوقه"
        InvoiceStatus.CANCELLED -> "لغو شده"
    }
}

// دیالوگ ایجاد فاکتور (ساده‌شده)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateInvoiceDialog(
    customers: List<CustomerEntity>,
    products: List<ProductEntity>,
    onDismiss: () -> Unit,
    onCreateInvoice: (InvoiceType, String, String, List<InvoiceItemEntity>, Double, Double, String?) -> Unit
) {
    // پیاده‌سازی ساده برای شروع
    AlertDialog(
        onDismissRequest = onDismiss
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "ایجاد فاکتور جدید",
                    style = MaterialTheme.typography.headlineSmall
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "این بخش نیاز به پیاده‌سازی کامل دارد",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("بستن")
                    }
                }
            }
        }
    }
}