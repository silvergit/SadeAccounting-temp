package com.morface.sadeaccounting.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.*

@Entity(tableName = "invoices")
data class InvoiceEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val invoiceNumber: String,
    val customerId: String,
    val customerName: String,
    val date: String,
    val dueDate: String,
    val totalAmount: Double,
    val taxAmount: Double = 0.0,
    val discountAmount: Double = 0.0,
    val finalAmount: Double,
    val status: InvoiceStatus,
    val type: InvoiceType,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "invoice_items")
data class InvoiceItemEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val invoiceId: String,
    val productId: String,
    val productName: String,
    val quantity: Int,
    val unitPrice: Double,
    val totalPrice: Double,
    val description: String? = null
)

enum class InvoiceStatus {
    DRAFT,      // پیش‌نویس
    ISSUED,     // صادر شده
    SENT,       // ارسال شده
    PAID,       // پرداخت شده
    OVERDUE,    // معوقه
    CANCELLED   // لغو شده
}

enum class InvoiceType {
    SALE,       // فاکتور فروش
    PURCHASE    // فاکتور خرید
}