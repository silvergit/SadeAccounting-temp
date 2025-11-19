package com.morface.sadeaccounting.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import com.morface.sadeaccounting.data.AppDatabase
import com.morface.sadeaccounting.data.entities.InventoryEntity
import com.morface.sadeaccounting.data.entities.ProductEntity
import com.morface.sadeaccounting.repository.AccountingRepository
import com.morface.sadeaccounting.ui.components.EmptyState
import com.morface.sadeaccounting.ui.dialogs.AddProductDialog
import com.morface.sadeaccounting.viewmodel.AccountingViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductScreen(viewModel: AccountingViewModel) {
    val products by viewModel.allProducts.collectAsState(emptyList())
    val inventory by viewModel.allInventory.collectAsState(emptyList())
    var showAddDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("همه") }
    val scope = rememberCoroutineScope()

    // دسته‌بندی‌های منحصربه‌فرد
    val categories = listOf("همه") + products.map { it.category }.distinct()

    // فیلتر کردن کالاها
    val filteredProducts = products.filter { product ->
        val matchesSearch = product.name.contains(searchQuery, ignoreCase = true) ||
                product.category.contains(searchQuery, ignoreCase = true)
        val matchesCategory = selectedCategory == "همه" || product.category == selectedCategory
        matchesSearch && matchesCategory
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true }
            ) {
                Icon(Icons.Default.Add, "افزودن کالا")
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
                label = { Text("جستجوی کالا...") },
                leadingIcon = { Icon(Icons.Default.Search, "جستجو") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                singleLine = true
            )

            // فیلتر دسته‌بندی
            LazyRow(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // آمار سریع
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ProductStatCard(
                    title = "کل کالاها",
                    value = products.size.toString(),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                ProductStatCard(
                    title = "دسته‌بندی",
                    value = categories.size.minus(1).toString(),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                ProductStatCard(
                    title = "کمبود موجودی",
                    value = inventory.count { it.quantity < it.minStock }.toString(),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // عنوان
            Text(
                text = "لیست کالاها",
                modifier = Modifier.padding(horizontal = 16.dp),
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            // لیست کالاها
            if (filteredProducts.isEmpty()) {
                if (searchQuery.isNotEmpty() || selectedCategory != "همه") {
                    EmptyState(
                        message = "کالایی با فیلترهای انتخاب شده یافت نشد",
                        actionMessage = "کالای جدید اضافه کنید یا فیلترها را تغییر دهید",
                        icon = Icons.Default.ShoppingCart
                    )
                } else {
                    EmptyState(
                        message = "کالایی وجود ندارد",
                        actionMessage = "برای افزودن کالای جدید روی + کلیک کنید",
                        icon = Icons.Default.ShoppingCart
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredProducts) { product ->
                        ProductItem(
                            product = product,
                            inventory = inventory.find { it.productId == product.id },
                            onDelete = {
                                scope.launch {
                                    viewModel.deleteProduct(product)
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

    // دیالوگ افزودن کالا
    if (showAddDialog) {
        AddProductDialog(
            onDismiss = { showAddDialog = false },
            onAddProduct = { name, price, unit, category ->
                scope.launch {
                    viewModel.addProduct(name, price, unit, category)
                }
                showAddDialog = false
            }
        )
    }
}

@Composable
fun ProductStatCard(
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
fun ProductItem(
    product: ProductEntity,
    inventory: InventoryEntity?,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
) {
    val currentQuantity = inventory?.quantity ?: 0
    val minStock = inventory?.minStock ?: 5
    val isLowStock = currentQuantity < minStock

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isLowStock) {
                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // ردیف اول: نام و قیمت
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp
                    )
                    Text(
                        text = product.category,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Text(
                    text = "%,.0f تومان".format(product.price),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ردیف دوم: اطلاعات کالا
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // واحد اندازه‌گیری
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
//                        imageVector = Icons.Default.SquareFoot,
                        imageVector = Icons.Default.Info,
                        contentDescription = "واحد",
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = product.unit,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // موجودی
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
//                        imageVector = Icons.Default.Inventory,
                        imageVector = Icons.Default.Info,
                        contentDescription = "موجودی",
                        modifier = Modifier.size(16.dp),
                        tint = if (isLowStock) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isLowStock) {
                            "$currentQuantity (کمبود)"
                        } else {
                            currentQuantity.toString()
                        },
                        fontSize = 14.sp,
                        color = if (isLowStock) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        fontWeight = if (isLowStock) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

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