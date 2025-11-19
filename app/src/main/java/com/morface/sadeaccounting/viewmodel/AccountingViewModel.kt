package com.morface.sadeaccounting.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.morface.sadeaccounting.data.entities.CustomerEntity
import com.morface.sadeaccounting.data.entities.InventoryEntity
import com.morface.sadeaccounting.data.entities.InvoiceEntity
import com.morface.sadeaccounting.data.entities.InvoiceItemEntity
import com.morface.sadeaccounting.data.entities.InvoiceStatus
import com.morface.sadeaccounting.data.entities.InvoiceType
import com.morface.sadeaccounting.data.entities.ProductEntity
import com.morface.sadeaccounting.data.entities.TransactionEntity
import com.morface.sadeaccounting.repository.AccountingRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class AccountingViewModel(private val repository: AccountingRepository) : ViewModel() {

    // Transactions
    val allTransactions = repository.getAllTransactions()
    val totalBalance = repository.getTotalBalance()

    // Customers
    val allCustomers = repository.getAllCustomers()

    // Products
    val allProducts = repository.getAllProducts()

    // Inventory
    val allInventory = repository.getAllInventory()

    // Add Transaction
    fun addTransaction(amount: Double, description: String, type: String) {
        viewModelScope.launch {
            val transaction = TransactionEntity(
                amount = if (type == "درآمد") amount else -amount,
                description = description,
                date = getCurrentDate(),
                type = type
            )
            repository.insertTransaction(transaction)
        }
    }

    // Delete Transaction
    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }

    // Add Customer
    fun addCustomer(
        name: String,
        storeName: String,
        phone1: String,
        phone2: String,
        address: String,
        melliCode: String,
    ) {
        viewModelScope.launch {
            val customer = CustomerEntity(
                name = name,
                storeName = storeName,
                phone1 = phone1,
                phone2 = phone2,
                address = address,
                melliCode = melliCode
            )
            repository.insertCustomer(customer)
        }
    }

    // Delete Customer
    fun deleteCustomer(customer: CustomerEntity) {
        viewModelScope.launch {
            repository.deleteCustomer(customer)
        }
    }

    // Add Product
    fun addProduct(name: String, price: Double, unit: String, category: String) {
        viewModelScope.launch {
            val product = ProductEntity(
                name = name,
                price = price,
                unit = unit,
                category = category
            )
            repository.insertProduct(product)

            // Create inventory record
            val inventory = InventoryEntity(
                productId = product.id,
                productName = product.name,
                quantity = 0
            )
            repository.insertInventory(inventory)
        }
    }

    // Delete Product
    fun deleteProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.deleteProduct(product)
        }
    }

    // Update Inventory
    fun updateInventory(productId: String, newQuantity: Int) {
        viewModelScope.launch {
            val inventory = repository.getInventoryByProductId(productId)
            inventory?.let {
                it.quantity = newQuantity
                repository.updateInventory(it)
            }
        }
    }

    // Helper function to get current date
    private fun getCurrentDate(): String {
        return SimpleDateFormat("yyyy/MM/dd - HH:mm", Locale.getDefault()).format(Date())
    }

    // Invoice properties
    val allInvoices = repository.getAllInvoices()
    val saleInvoices = repository.getInvoicesByType(InvoiceType.SALE)
    val purchaseInvoices = repository.getInvoicesByType(InvoiceType.PURCHASE)

    // Invoice functions
    fun createSaleInvoice(
        customerId: String,
        customerName: String,
        items: List<InvoiceItemEntity>,
        taxAmount: Double = 0.0,
        discountAmount: Double = 0.0,
        notes: String? = null,
    ) {
        viewModelScope.launch {
            val totalAmount = items.sumOf { it.totalPrice }
            val finalAmount = totalAmount + taxAmount - discountAmount

            val invoice = InvoiceEntity(
                invoiceNumber = generateInvoiceNumber(InvoiceType.SALE),
                customerId = customerId,
                customerName = customerName,
                date = getCurrentDate(),
                dueDate = getDueDate(30), // 30 روز بعد
                totalAmount = totalAmount,
                taxAmount = taxAmount,
                discountAmount = discountAmount,
                finalAmount = finalAmount,
                status = InvoiceStatus.ISSUED,
                type = InvoiceType.SALE,
                notes = notes
            )

            repository.insertInvoice(invoice, items)
        }
    }

    fun createPurchaseInvoice(
        customerId: String,
        customerName: String,
        items: List<InvoiceItemEntity>,
        taxAmount: Double = 0.0,
        discountAmount: Double = 0.0,
        notes: String? = null,
    ) {
        viewModelScope.launch {
            val totalAmount = items.sumOf { it.totalPrice }
            val finalAmount = totalAmount + taxAmount - discountAmount

            val invoice = InvoiceEntity(
                invoiceNumber = generateInvoiceNumber(InvoiceType.PURCHASE),
                customerId = customerId,
                customerName = customerName,
                date = getCurrentDate(),
                dueDate = getDueDate(30),
                totalAmount = totalAmount,
                taxAmount = taxAmount,
                discountAmount = discountAmount,
                finalAmount = finalAmount,
                status = InvoiceStatus.ISSUED,
                type = InvoiceType.PURCHASE,
                notes = notes
            )

            repository.insertInvoice(invoice, items)
        }
    }

    fun updateInvoiceStatus(invoice: InvoiceEntity, newStatus: InvoiceStatus) {
        viewModelScope.launch {
            val updatedInvoice = invoice.copy(status = newStatus)
            repository.updateInvoice(updatedInvoice)
        }
    }

    fun deleteInvoice(invoice: InvoiceEntity) {
        viewModelScope.launch {
            repository.deleteInvoice(invoice)
        }
    }

    // Helper functions
    private fun generateInvoiceNumber(type: InvoiceType): String {
        val prefix = if (type == InvoiceType.SALE) "F" else "P"
        val timestamp = SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault()).format(Date())
        return "$prefix-$timestamp"
    }

    private fun getDueDate(days: Int): String {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, days)
        return SimpleDateFormat("yyyy/MM/dd", Locale.getDefault()).format(calendar.time)
    }
}