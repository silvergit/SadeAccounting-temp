package com.morface.sadeaccounting.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.morface.sadeaccounting.data.entities.InventoryEntity
import com.morface.sadeaccounting.data.entities.TransactionEntity
import com.morface.sadeaccounting.viewmodel.AccountingViewModel

@Composable
fun ReportScreen(viewModel: AccountingViewModel) {
    val transactions by viewModel.allTransactions.collectAsState(emptyList())
    val customers by viewModel.allCustomers.collectAsState(emptyList())
    val products by viewModel.allProducts.collectAsState(emptyList())
    val inventory by viewModel.allInventory.collectAsState(emptyList())

    // محاسبه آمار
    val totalIncome = transactions.filter { it.amount > 0 }.sumOf { it.amount }
    val totalExpense = transactions.filter { it.amount < 0 }.sumOf { it.amount }
    val netProfit = totalIncome + totalExpense
    val transactionCount = transactions.size
    val customerCount = customers.size
    val productCount = products.size
    val lowStockCount = inventory.count { it.quantity < it.minStock }

    // آمار ماهانه (ساده‌سازی شده)
    val monthlyStats = calculateMonthlyStats(transactions)

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {
        // عنوان
        Text(
            text = "گزارشات و آمار",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // کارت‌های آمار اصلی
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ReportStatCard(
                    title = "موجودی کل",
                    value = "%,.0f".format(netProfit),
                    unit = "تومان",
//                    icon = Icons.Default.AccountBalance,
                    icon = Icons.Default.Info,
                    color = if (netProfit >= 0) Color(0xFF4CAF50) else Color(0xFFF44336)
                )
            }
            item {
                ReportStatCard(
                    title = "کل درآمد",
                    value = "%,.0f".format(totalIncome),
                    unit = "تومان",
//                    icon = Icons.Default.TrendingUp,
                    icon = Icons.Default.Info,
                    color = Color(0xFF4CAF50)
                )
            }
            item {
                ReportStatCard(
                    title = "کل هزینه",
                    value = "%,.0f".format(-totalExpense),
                    unit = "تومان",
//                    icon = Icons.Default.TrendingDown,
                    icon = Icons.Default.Info,
                    color = Color(0xFFF44336)
                )
            }
            item {
                ReportStatCard(
                    title = "تراکنش‌ها",
                    value = transactionCount.toString(),
                    unit = "عدد",
//                    icon = Icons.Default.Payments,
                    icon = Icons.Default.Info,
                    color = Color(0xFF2196F3)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ردیف دوم آمار
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ReportStatCard(
                    title = "مشتریان",
                    value = customerCount.toString(),
                    unit = "نفر",
//                    icon = Icons.Default.People,
                    icon = Icons.Default.Info,
                    color = Color(0xFF9C27B0)
                )
            }
            item {
                ReportStatCard(
                    title = "کالاها",
                    value = productCount.toString(),
                    unit = "عدد",
                    icon = Icons.Default.ShoppingCart,
                    color = Color(0xFFFF9800)
                )
            }
            item {
                ReportStatCard(
                    title = "کمبود موجودی",
                    value = lowStockCount.toString(),
                    unit = "کالا",
                    icon = Icons.Default.Warning,
                    color = Color(0xFFF44336)
                )
            }
            item {
                ReportStatCard(
                    title = "سود خالص",
                    value = "%,.0f".format(netProfit),
                    unit = "تومان",
//                    icon = Icons.Default.AttachMoney,
                    icon = Icons.Default.Info,
                    color = if (netProfit >= 0) Color(0xFF4CAF50) else Color(0xFFF44336)
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // بخش آمار ماهانه
        Text(
            text = "آمار ماهانه",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (monthlyStats.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
//                        Icons.Default.BarChart,
                        Icons.Default.Info,
                        contentDescription = "بدون داده",
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "داده‌ای برای نمایش وجود ندارد",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                monthlyStats.take(6).forEach { stat ->
                    MonthlyStatItem(monthlyStat = stat)
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // تراکنش‌های اخیر
        Text(
            text = "تراکنش‌های اخیر",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        val recentTransactions = transactions.take(5)
        if (recentTransactions.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
//                        Icons.Default.Receipt,
                        Icons.Default.Info,
                        contentDescription = "بدون تراکنش",
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "تراکنشی برای نمایش وجود ندارد",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                recentTransactions.forEach { transaction ->
                    RecentTransactionItem(transaction = transaction)
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // خلاصه موجودی انبار
        Text(
            text = "وضعیت انبار",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        val lowStockItems = inventory.filter { it.quantity < it.minStock }.take(5)
        if (lowStockItems.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
//                        Icons.Default.Inventory,
                        Icons.Default.Info,
                        contentDescription = "موجودی خوب",
                        modifier = Modifier.size(48.dp),
                        tint = Color(0xFF4CAF50)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "همه کالاها موجودی کافی دارند",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                lowStockItems.forEach { item ->
                    LowStockItem(inventory = item)
                }
            }
        }
    }
}

@Composable
fun ReportStatCard(
    title: String,
    value: String,
    unit: String,
    icon: ImageVector,
    color: Color
) {
    Card(
        modifier = Modifier.width(160.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )

            Text(
                text = unit,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun MonthlyStatItem(monthlyStat: MonthlyStat) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = monthlyStat.month,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp
                )
                Text(
                    text = "${monthlyStat.transactionCount} تراکنش",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "%,.0f تومان".format(monthlyStat.income),
                    fontSize = 14.sp,
                    color = Color(0xFF4CAF50),
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "%,.0f تومان".format(monthlyStat.expense),
                    fontSize = 14.sp,
                    color = Color(0xFFF44336),
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "%,.0f تومان".format(monthlyStat.profit),
                    fontSize = 16.sp,
                    color = if (monthlyStat.profit >= 0) Color(0xFF4CAF50) else Color(0xFFF44336),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun RecentTransactionItem(transaction: TransactionEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
//                imageVector = if (transaction.amount > 0) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                imageVector = if (transaction.amount > 0) Icons.Default.Info else Icons.Default.Info,
                contentDescription = "نوع تراکنش",
                tint = if (transaction.amount > 0) Color(0xFF4CAF50) else Color(0xFFF44336),
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.description,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = transaction.date,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = "%,.0f تومان".format(transaction.amount),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (transaction.amount > 0) Color(0xFF4CAF50) else Color(0xFFF44336)
            )
        }
    }
}

@Composable
fun LowStockItem(inventory: InventoryEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Warning,
                contentDescription = "کمبود موجودی",
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = inventory.productName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "موجودی: ${inventory.quantity} | حداقل: ${inventory.minStock}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = "کمبود",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// مدل آمار ماهانه
data class MonthlyStat(
    val month: String,
    val income: Double,
    val expense: Double,
    val transactionCount: Int
) {
    val profit: Double get() = income + expense
}

// تابع محاسبه آمار ماهانه
private fun calculateMonthlyStats(transactions: List<TransactionEntity>): List<MonthlyStat> {
    val monthlyMap = mutableMapOf<String, MonthlyStat>()

    transactions.forEach { transaction ->
        // استخراج ماه از تاریخ (فرض: yyyy/MM/dd)
        val month = transaction.date.substring(0, 7) // yyyy/MM

        val current = monthlyMap[month] ?: MonthlyStat(month, 0.0, 0.0, 0)

        val newIncome = current.income + if (transaction.amount > 0) transaction.amount else 0.0
        val newExpense = current.expense + if (transaction.amount < 0) transaction.amount else 0.0
        val newCount = current.transactionCount + 1

        monthlyMap[month] = MonthlyStat(month, newIncome, newExpense, newCount)
    }

    return monthlyMap.values.sortedByDescending { it.month }
}