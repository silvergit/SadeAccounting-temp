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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.morface.sadeaccounting.AccountingAppTheme
import com.morface.sadeaccounting.data.entities.CustomerEntity
import com.morface.sadeaccounting.ui.dialogs.AddCustomerDialog
import com.morface.sadeaccounting.viewmodel.AccountingViewModel
import kotlinx.coroutines.launch
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.ui.platform.LocalContext
import com.morface.sadeaccounting.ui.components.EmptyState
import androidx.core.net.toUri

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerScreen(viewModel: AccountingViewModel) {
    val customers by viewModel.allCustomers.collectAsState(emptyList())
    var showAddDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    // فیلتر کردن مشتریان بر اساس جستجو
    val filteredCustomers = customers.filter { customer ->
        customer.name.contains(searchQuery, ignoreCase = true) ||
                customer.phone1.contains(searchQuery, ignoreCase = true) ||
                customer.address.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true }
            ) {
//                Icon(Icons.Default.PersonAdd, "افزودن مشتری")
                Icon(Icons.Default.Person, "افزودن مشتری")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // نوار جستجو
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("جستجوی مشتری...") },
                leadingIcon = { Icon(Icons.Default.Search, "جستجو") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                singleLine = true
            )

            // آمار سریع
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                CustomerStatCard(
                    title = "کل مشتریان",
                    value = customers.size.toString(),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                CustomerStatCard(
                    title = "بدهکار",
                    value = customers.count { it.balance < 0 }.toString(),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                CustomerStatCard(
                    title = "طلبکار",
                    value = customers.count { it.balance > 0 }.toString(),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // عنوان
            Text(
                text = "لیست مشتریان",
                modifier = Modifier.padding(horizontal = 16.dp),
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            // لیست مشتریان
            if (filteredCustomers.isEmpty()) {
                if (searchQuery.isNotEmpty()) {
                    EmptyState(
                        message = "مشتریی با مشخصات جستجو شده یافت نشد",
                        actionMessage = "مشتری جدید اضافه کنید یا عبارت جستجو را تغییر دهید",
                        icon = Icons.Default.ShoppingCart
                    )
                } else {
                    EmptyState(
                        message = "مشتریی وجود ندارد",
                        actionMessage = "برای افزودن مشتری جدید روی + کلیک کنید",
                        icon = Icons.Default.ShoppingCart
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    items(filteredCustomers) { customer ->
                        CustomerItem(
                            customer = customer,
                            onDelete = {
                                scope.launch {
                                    viewModel.deleteCustomer(customer)
                                }
                            },
                            onEdit = {
                                // بعداً پیاده‌سازی می‌شود
                            }
                        )
                    }
                }
            }
        }
    }

    // دیالوگ افزودن مشتری
    if (showAddDialog) {
        AddCustomerDialog(
            onDismiss = { showAddDialog = false },
            onAddCustomer = { name, storeName, phone1, phone2, address, melliCode ->
                scope.launch {
                    viewModel.addCustomer(
                        name = name,
                        storeName = storeName,
                        phone1 = phone1,
                        phone2 = phone2,
                        address = address,
                        melliCode = melliCode
                    )
                }
                showAddDialog = false
            }
        )
    }
}

@Composable
fun CustomerStatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerItem(
    customer: CustomerEntity,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
) {

    val context = LocalContext.current

    // تابع برای باز کردن dialer
    fun dialPhoneNumber(phoneNumber: String) {
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = "tel:$phoneNumber".toUri()
        }
        context.startActivity(intent)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp, 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // ردیف اول: نام و موجودی
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = customer.name,
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp,
                    )

                    Text(
                        text = customer.melliCode.ifEmpty { "کد ملی ثبت نشده" },
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                // نمایش موجودی
                Text(
                    text = "%,.0f تومان".format(customer.balance),
                    fontWeight = FontWeight.Bold,
                    color = when {
                        customer.balance > 0 -> MaterialTheme.colorScheme.primary
                        customer.balance < 0 -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ردیف سوم: اطلاعات تماس (نسخه پیشرفته)
            Row {
                // تلفن اول
                if (customer.phone1.isNotEmpty()) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { dialPhoneNumber(customer.phone1) },
                        color = MaterialTheme.colorScheme.surface,
//                        shape = MaterialTheme.shapes.small
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = "تلفن",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = customer.phone1,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }

                // تلفن دوم
                if (customer.phone2.isNotEmpty()) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { dialPhoneNumber(customer.phone2) },
                        color = MaterialTheme.colorScheme.surface,
//                        shape = MaterialTheme.shapes.small
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = "تلفن دوم",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = customer.phone2,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Spacer(modifier = Modifier.height(4.dp))


            // ردیف سوم: آدرس
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "آدرس",
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = customer.address.ifEmpty { "آدرس ثبت نشده" },
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // دکمه‌های action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                // دکمه ویرایش
                TextButton(
                    onClick = onEdit,
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "ویرایش",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("ویرایش")
                }

                // دکمه حذف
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

// Preview

@Preview(showBackground = true, device = "spec:width=411dp,height=891dp")
@Composable
fun CustomerItemPreview() {
    AccountingAppTheme {

        LazyColumn {
            items(items = sampleCustomers, key = { it.id }) { item ->
                CustomerItem(
                    customer = CustomerEntity(
                        id = item.id,
                        name = item.name,
                        storeName = item.storeName,
                        phone1 = item.phone1,
                        phone2 = item.phone2,
                        address = item.address,
                        melliCode = item.melliCode,
                        balance = item.balance
                    ),
                    onDelete = {},
                    onEdit = {}
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CustomerStatCardPreview() {
    AccountingAppTheme {
        Row(modifier = Modifier.padding(16.dp)) {
            CustomerStatCard(
                title = "کل مشتریان",
                value = "۱۲",
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            CustomerStatCard(
                title = "بدهکار",
                value = "۳",
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            CustomerStatCard(
                title = "طلبکار",
                value = "۷",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EmptyStatePreview() {
    AccountingAppTheme {
        Column {
            EmptyState(
                message = "مشتریی وجود ندارد",
                actionMessage = "برای افزودن مشتری جدید روی + کلیک کنید",
                icon = Icons.Default.ShoppingCart
            )

            Spacer(modifier = Modifier.height(16.dp))

            EmptyState(
                message = "مشتریی با مشخصات جستجو شده یافت نشد",
                actionMessage = "مشتری جدید اضافه کنید یا عبارت جستجو را تغییر دهید",
                icon = Icons.Default.Search
            )
        }
    }
}

// داده‌های نمونه برای پریویو
private val sampleCustomers = listOf(
    CustomerEntity(
        id = 1.toString(),
        name = "علی محمدی",
        storeName = "فروشگاه مرکزی",
        phone1 = "09123456789",
        phone2 = "02144556677",
        address = "تهران، خیابان ولیعصر، پلاک ۱۲۳",
        melliCode = "0012345678",
        balance = 1500000.0
    ),
    CustomerEntity(
        id = 2.toString(),
        name = "رضا کریمی",
        storeName = "مغازه رضا",
        phone1 = "09351112233",
        phone2 = "02155667788",
        address = "تهران، خیابان جمهوری",
        melliCode = "0022334455",
        balance = -500000.0
    ),
    CustomerEntity(
        id = 3.toString(),
        name = "سارا احمدی",
        storeName = "سوپرمارکت بهار",
        phone1 = "09145556677",
        phone2 = "02177889900",
        address = "تهران، میدان ونک، بلوار میرداماد",
        melliCode = "0033445566",
        balance = 2500000.0
    ),
    CustomerEntity(
        id = 4.toString(),
        name = "محمد حسینی",
        storeName = "",
        phone1 = "09217778899",
        phone2 = "",
        address = "کرج، بلوار مطهری",
        melliCode = "0044556677",
        balance = 0.0
    )
)