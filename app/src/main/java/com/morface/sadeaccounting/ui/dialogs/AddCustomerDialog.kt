package com.morface.sadeaccounting.ui.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.window.DialogProperties
import com.morface.sadeaccounting.AccountingAppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCustomerDialog(
    onDismiss: () -> Unit,
    onAddCustomer: (String, String, String, String, String, String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var storeName by remember { mutableStateOf("") }
    var phone1 by remember { mutableStateOf("") }
    var phone2 by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var melliCode by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf(false) }
    var storeNameError by remember { mutableStateOf(false) }

    BasicAlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnClickOutside = false, dismissOnBackPress = true)
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "افزودن مشتری جدید",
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
                    label = { Text("نام مشتری *") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = nameError,
                    supportingText = {
                        if (nameError) {
                            Text("لطفاً نام مشتری را وارد کنید")
                        }
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                // فیلد نام فروشگاه
                OutlinedTextField(
                    value = storeName,
                    onValueChange = {
                        storeName = it
                        storeNameError = false
                    },
                    label = { Text("نام فروشگاه *") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = storeNameError,
                    supportingText = {
                        if (storeNameError) {
                            Text("لطفاً نام فروشگاه را وارد کنید")
                        }
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                // فیلد تلفن
                OutlinedTextField(
                    value = phone1,
                    onValueChange = { phone1 = it },
                    label = { Text("شماره تلفن") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // فیلد تلفن ۲
                OutlinedTextField(
                    value = phone2,
                    onValueChange = { phone2 = it },
                    label = { Text("شماره تلفن") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // فیلد آدرس
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("آدرس") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = false,
                    minLines = 2,
                    maxLines = 4
                )

                Spacer(modifier = Modifier.height(24.dp))

                // فیلد کد ملی
                OutlinedTextField(
                    value = melliCode,
                    onValueChange = { melliCode = it },
                    label = { Text("کد ملی") },
                    modifier = Modifier.fillMaxWidth(),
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
                            if (name.isNotEmpty()) {
                                onAddCustomer(name, storeName, phone1, phone2, address, melliCode)
                            } else {
                                nameError = true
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

@Preview(showBackground = true)
@Composable
fun PreviewAddCustomerDialog() {
    AccountingAppTheme {
        AddCustomerDialog(
            onDismiss = {},
            onAddCustomer = { _, _, _, _, _, _ -> }
        )
    }
}