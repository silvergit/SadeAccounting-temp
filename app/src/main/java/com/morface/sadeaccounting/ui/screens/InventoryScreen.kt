package com.morface.sadeaccounting.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.morface.sadeaccounting.data.entities.InventoryEntity
import com.morface.sadeaccounting.ui.components.EmptyState
import com.morface.sadeaccounting.viewmodel.AccountingViewModel
import kotlinx.coroutines.launch

@Composable
fun InventoryScreen(viewModel: AccountingViewModel) {
    val inventory by viewModel.allInventory.collectAsState(emptyList())
    var searchQuery by remember { mutableStateOf("") }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var selectedInventory by remember { mutableStateOf<InventoryEntity?>(null) }
    val scope = rememberCoroutineScope()

    // فیلتر کردن موجودی
    val filteredInventory = inventory.filter { item ->
        item.productName.contains(searchQuery, ignoreCase = true)
    }

    // محاسبه آمار
    val totalProducts = inventory.size
    val lowStockCount = inventory.count { it.quantity < it.minStock }
    val outOfStockCount = inventory.count { it.quantity == 0 }
    val totalQuantity = inventory.sumOf { it.quantity }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // نوار جستجو
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("جستجوی کالا در انبار...") },
            leadingIcon = { Icon(Icons.Default.Search, "جستجو") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // آمار سریع
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            InventoryStatCard(
                title = "کل کالاها",
                value = totalProducts.toString(),
//                icon = Icons.Default.Apps,
                icon = Icons.Default.Info,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            InventoryStatCard(
                title = "موجودی کل",
                value = totalQuantity.toString(),
//                icon = Icons.Default.Inventory,
                icon = Icons.Default.Info,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            InventoryStatCard(
                title = "کمبود",
                value = lowStockCount.toString(),
                icon = Icons.Default.Warning,
                modifier = Modifier.weight(1f),
                isWarning = lowStockCount > 0
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // هشدار کمبود موجودی
        if (lowStockCount > 0) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = "هشدار",
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "$lowStockCount کالا در وضعیت کمبود موجودی است",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // عنوان
        Text(
            text = "مدیریت موجودی انبار",
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(8.dp))

        // لیست موجودی
        if (filteredInventory.isEmpty()) {
            if (searchQuery.isNotEmpty()) {
                EmptyState(
                    message = "کالایی با مشخصات جستجو شده یافت نشد",
                    actionMessage = "عبارت جستجو را تغییر دهید",
//                    icon = Icons.Default.Inventory2
                    icon = Icons.Default.Info
                )
            } else {
                EmptyState(
                    message = "هیچ کالایی در انبار ثبت نشده است",
                    actionMessage = "به بخش کالاها بروید و کالا اضافه کنید",
//                    icon = Icons.Default.Inventory2
                    icon = Icons.Default.Info
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredInventory) { item ->
                    InventoryItem(
                        inventory = item,
                        onUpdate = {
                            selectedInventory = item
                            showUpdateDialog = true
                        }
                    )
                }
            }
        }
    }

    // دیالوگ به‌روزرسانی موجودی
    if (showUpdateDialog && selectedInventory != null) {
        UpdateInventoryDialog(
            inventory = selectedInventory!!,
            onDismiss = {
                showUpdateDialog = false
                selectedInventory = null
            },
            onUpdate = { newQuantity ->
                scope.launch {
                    viewModel.updateInventory(selectedInventory!!.productId, newQuantity)
                }
                showUpdateDialog = false
                selectedInventory = null
            }
        )
    }
}

@Composable
fun InventoryStatCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    isWarning: Boolean = false,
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
                tint = if (isWarning) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                }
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
                    fontWeight = FontWeight.Bold,
                    color = if (isWarning) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryItem(
    inventory: InventoryEntity,
    onUpdate: () -> Unit,
) {
    val isLowStock = inventory.quantity < inventory.minStock
    val isOutOfStock = inventory.quantity == 0

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isOutOfStock -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                isLowStock -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.1f)
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // اطلاعات کالا
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = inventory.productName,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                // وضعیت موجودی
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
//                        imageVector = Icons.Default.Inventory2,
                        imageVector = Icons.Default.Info,
                        contentDescription = "موجودی",
                        modifier = Modifier.size(16.dp),
                        tint = when {
                            isOutOfStock -> MaterialTheme.colorScheme.error
                            isLowStock -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.primary
                        }
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = when {
                            isOutOfStock -> "ناموجود"
                            isLowStock -> "${inventory.quantity} (کمبود)"
                            else -> inventory.quantity.toString()
                        },
                        fontSize = 14.sp,
                        color = when {
                            isOutOfStock -> MaterialTheme.colorScheme.error
                            isLowStock -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        fontWeight = if (isLowStock || isOutOfStock) FontWeight.Bold else FontWeight.Normal
                    )
                }

                // حداقل موجودی
                Text(
                    text = "حداقل: ${inventory.minStock}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // دکمه به‌روزرسانی
            Button(
                onClick = onUpdate,
                colors = ButtonDefaults.buttonColors(
                    containerColor = when {
                        isOutOfStock -> MaterialTheme.colorScheme.error
                        isLowStock -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.primary
                    }
                )
            ) {
                Icon(Icons.Default.Edit, "ویرایش", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("ویرایش")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateInventoryDialog(
    inventory: InventoryEntity,
    onDismiss: () -> Unit,
    onUpdate: (Int) -> Unit,
) {
    var newQuantity by remember { mutableStateOf(inventory.quantity.toString()) }
    var newMinStock by remember { mutableStateOf(inventory.minStock.toString()) }
    var quantityError by remember { mutableStateOf(false) }
    var minStockError by remember { mutableStateOf(false) }

    BasicAlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnClickOutside = false, dismissOnBackPress = true)
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "به‌روزرسانی موجودی",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Text(
                    text = inventory.productName,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // فیلد موجودی جدید
                OutlinedTextField(
                    value = newQuantity,
                    onValueChange = {
                        if (it.matches(Regex("^\\d*$")) || it.isEmpty()) {
                            newQuantity = it
                            quantityError = false
                        }
                    },
                    label = { Text("موجودی جدید *") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = quantityError,
                    supportingText = {
                        if (quantityError) {
                            Text("لطفاً مقدار معتبر وارد کنید")
                        }
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                // فیلد حداقل موجودی
                OutlinedTextField(
                    value = newMinStock,
                    onValueChange = {
                        if (it.matches(Regex("^\\d*$")) || it.isEmpty()) {
                            newMinStock = it
                            minStockError = false
                        }
                    },
                    label = { Text("حداقل موجودی *") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = minStockError,
                    supportingText = {
                        if (minStockError) {
                            Text("لطفاً مقدار معتبر وارد کنید")
                        }
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // دکمه‌های action
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("لغو")
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            val quantityValue = newQuantity.toIntOrNull()
                            val minStockValue = newMinStock.toIntOrNull()

                            // بررسی خطاها
                            when {
                                quantityValue == null -> {
                                    quantityError = true
                                }

                                minStockValue == null -> {
                                    minStockError = true
                                }

                                else -> {
                                    // هیچ خطایی وجود ندارد، می‌توانیم به‌روزرسانی کنیم
                                    onUpdate(quantityValue) // اینجا quantityValue قطعاً non-null است
                                }
                            }
                        }
                    ) {
                        Text("ذخیره")
                    }
                }
            }
        }
    }
}