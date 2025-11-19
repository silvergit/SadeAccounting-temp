package com.morface.sadeaccounting.repository

import com.morface.sadeaccounting.data.*
import com.morface.sadeaccounting.data.entities.CustomerEntity
import com.morface.sadeaccounting.data.entities.InventoryEntity
import com.morface.sadeaccounting.data.entities.InvoiceEntity
import com.morface.sadeaccounting.data.entities.InvoiceItemEntity
import com.morface.sadeaccounting.data.entities.InvoiceStatus
import com.morface.sadeaccounting.data.entities.InvoiceType
import com.morface.sadeaccounting.data.entities.ProductEntity
import com.morface.sadeaccounting.data.entities.TransactionEntity
import kotlinx.coroutines.flow.Flow

class AccountingRepository(private val db: AppDatabase) {

    // Transactions
    fun getAllTransactions(): Flow<List<TransactionEntity>> {
        return db.transactionDao().getAllTransactions()
    }

    suspend fun insertTransaction(transaction: TransactionEntity) {
        db.transactionDao().insertTransaction(transaction)
    }

    suspend fun deleteTransaction(transaction: TransactionEntity) {
        db.transactionDao().deleteTransaction(transaction)
    }

    fun getTotalBalance(): Flow<Double> {
        return db.transactionDao().getTotalBalance()
    }

    // Customers
    fun getAllCustomers(): Flow<List<CustomerEntity>> {
        return db.customerDao().getAllCustomers()
    }

    suspend fun insertCustomer(customer: CustomerEntity) {
        db.customerDao().insertCustomer(customer)
    }

    suspend fun deleteCustomer(customer: CustomerEntity) {
        db.customerDao().deleteCustomer(customer)
    }

    // Products
    fun getAllProducts(): Flow<List<ProductEntity>> {
        return db.productDao().getAllProducts()
    }

    suspend fun insertProduct(product: ProductEntity) {
        db.productDao().insertProduct(product)
    }

    suspend fun deleteProduct(product: ProductEntity) {
        db.productDao().deleteProduct(product)
    }

    // Inventory
    fun getAllInventory(): Flow<List<InventoryEntity>> {
        return db.inventoryDao().getAllInventory()
    }

    suspend fun insertInventory(inventory: InventoryEntity) {
        db.inventoryDao().insertInventory(inventory)
    }

    suspend fun updateInventory(inventory: InventoryEntity) {
        db.inventoryDao().updateInventory(inventory)
    }

    suspend fun getInventoryByProductId(productId: String): InventoryEntity? {
        return db.inventoryDao().getInventoryByProductId(productId)
    }

    // Invoice operations
    fun getAllInvoices(): Flow<List<InvoiceEntity>> {
        return db.invoiceDao().getAllInvoices()
    }

    fun getInvoicesByType(type: InvoiceType): Flow<List<InvoiceEntity>> {
        return db.invoiceDao().getInvoicesByType(type)
    }

    fun getInvoicesByCustomer(customerId: String): Flow<List<InvoiceEntity>> {
        return db.invoiceDao().getInvoicesByCustomer(customerId)
    }

    fun getInvoicesByStatus(status: InvoiceStatus): Flow<List<InvoiceEntity>> {
        return db.invoiceDao().getInvoicesByStatus(status)
    }

    suspend fun insertInvoice(invoice: InvoiceEntity, items: List<InvoiceItemEntity>) {
        db.invoiceDao().insertInvoice(invoice)
        items.forEach { db.invoiceDao().insertInvoiceItem(it) }

        // ایجاد تراکنش خودکار
        val transaction = TransactionEntity(
            amount = if (invoice.type == InvoiceType.SALE) invoice.finalAmount else -invoice.finalAmount,
            description = "فاکتور ${invoice.invoiceNumber} - ${invoice.customerName}",
            date = invoice.date,
            type = if (invoice.type == InvoiceType.SALE) "فروش" else "خرید"
        )
        db.transactionDao().insertTransaction(transaction)

        // به‌روزرسانی موجودی انبار برای فاکتور فروش
        if (invoice.type == InvoiceType.SALE) {
            items.forEach { item ->
                val inventory = db.inventoryDao().getInventoryByProductId(item.productId)
                inventory?.let {
                    it.quantity = maxOf(0, it.quantity - item.quantity)
                    db.inventoryDao().updateInventory(it)
                }
            }
        }
    }

    suspend fun updateInvoice(invoice: InvoiceEntity) {
        db.invoiceDao().updateInvoice(invoice)
    }

    suspend fun deleteInvoice(invoice: InvoiceEntity) {
        db.invoiceDao().deleteInvoiceItems(invoice.id)
        db.invoiceDao().deleteInvoice(invoice)
    }

    fun getInvoiceItems(invoiceId: String): Flow<List<InvoiceItemEntity>> {
        return db.invoiceDao().getInvoiceItems(invoiceId)
    }

    fun getInvoiceCountByType(type: InvoiceType): Flow<Int> {
        return db.invoiceDao().getInvoiceCountByType(type)
    }

    fun getTotalPaidAmountByType(type: InvoiceType): Flow<Double> {
        return db.invoiceDao().getTotalPaidAmountByType(type)
    }
}