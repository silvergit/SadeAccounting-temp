package com.morface.sadeaccounting.ui.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.morface.sadeaccounting.AccountingAppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductDialog(
    onDismiss: () -> Unit,
    onAddProduct: (String, Double, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("عدد") }
    var category by remember { mutableStateOf("آرایشی") }
    var nameError by remember { mutableStateOf(false) }
    var priceError by remember { mutableStateOf(false) }

    // لیست واحدهای پیش‌فرض
    val units = listOf("عدد", "کیلوگرم", "گرم", "لیتر", "متر", "بسته", "کارتن")
    // لیست دسته‌بندی‌های پیش‌فرض
    val categories = listOf("آرایشی", "پوستی", "مویی", "بهداشتی", "رنگ", "ابزار")

    BasicAlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnClickOutside = false, dismissOnBackPress = true)

    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "افزودن کالای جدید",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // فیلد نام
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        nameError = false
                    },
                    label = { Text("نام کالا *") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = nameError,
                    supportingText = {
                        if (nameError) {
                            Text("لطفاً نام کالا را وارد کنید")
                        }
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                // فیلد قیمت
                OutlinedTextField(
                    value = price,
                    onValueChange = {
                        if (it.matches(Regex("^\\d*\\.?\\d*$")) || it.isEmpty()) {
                            price = it
                            priceError = false
                        }
                    },
                    label = { Text("قیمت (تومان) *") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = priceError,
                    supportingText = {
                        if (priceError) {
                            Text("لطفاً قیمت معتبر وارد کنید")
                        }
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                // انتخاب واحد
                Column {
                    Text(
                        text = "واحد اندازه‌گیری:",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(units) { unitItem ->
                            FilterChip(
                                selected = unit == unitItem,
                                onClick = { unit = unitItem },
                                label = { Text(unitItem) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // انتخاب دسته‌بندی
                Column {
                    Text(
                        text = "دسته‌بندی:",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories) { categoryItem ->
                            FilterChip(
                                selected = category == categoryItem,
                                onClick = { category = categoryItem },
                                label = { Text(categoryItem) }
                            )
                        }
                    }
                }

                // امکان وارد کردن دسته‌بندی دلخواه
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = if (category in categories) "" else category,
                    onValueChange = { category = it },
                    label = { Text("دسته‌بندی دلخواه") },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("یا دسته‌بندی جدید وارد کنید...") }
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
                            val priceValue = price.toDoubleOrNull()

                            // بررسی خطاها
                            when {
                                name.isEmpty() -> {
                                    nameError = true
                                }

                                priceValue == null || priceValue <= 0 -> {
                                    priceError = true
                                }

                                else -> {
                                    // هیچ خطایی وجود ندارد، می‌توانیم اضافه کنیم
                                    onAddProduct(name, priceValue, unit, category)
                                }
                            }
                        }
                    ) {
                        Text("افزودن")
                    }
                }
            }
        }
    }
}

// Preview

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PreviewAddProductDialog_DarkMode() {
    AccountingAppTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            AddProductDialog(
                onDismiss = {},
                onAddProduct = { name, price, unit, category ->
                    println("کالای جدید: $name, قیمت: $price, واحد: $unit, دسته: $category")
                }
            )
        }
    }
}

