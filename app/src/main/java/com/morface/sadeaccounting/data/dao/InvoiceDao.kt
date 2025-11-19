package com.morface.sadeaccounting.data.dao

import androidx.room.*
import com.morface.sadeaccounting.data.entities.InvoiceEntity
import com.morface.sadeaccounting.data.entities.InvoiceItemEntity
import com.morface.sadeaccounting.data.entities.InvoiceStatus
import com.morface.sadeaccounting.data.entities.InvoiceType
import kotlinx.coroutines.flow.Flow

@Dao
interface InvoiceDao {

    @Query("SELECT * FROM invoices ORDER BY createdAt DESC")
    fun getAllInvoices(): Flow<List<InvoiceEntity>>

    @Query("SELECT * FROM invoices WHERE type = :type ORDER BY createdAt DESC")
    fun getInvoicesByType(type: InvoiceType): Flow<List<InvoiceEntity>>

    @Query("SELECT * FROM invoices WHERE customerId = :customerId ORDER BY createdAt DESC")
    fun getInvoicesByCustomer(customerId: String): Flow<List<InvoiceEntity>>

    @Query("SELECT * FROM invoices WHERE status = :status ORDER BY createdAt DESC")
    fun getInvoicesByStatus(status: InvoiceStatus): Flow<List<InvoiceEntity>>

    @Insert
    suspend fun insertInvoice(invoice: InvoiceEntity)

    @Update
    suspend fun updateInvoice(invoice: InvoiceEntity)

    @Delete
    suspend fun deleteInvoice(invoice: InvoiceEntity)

    @Query("SELECT * FROM invoice_items WHERE invoiceId = :invoiceId")
    fun getInvoiceItems(invoiceId: String): Flow<List<InvoiceItemEntity>>

    @Insert
    suspend fun insertInvoiceItem(item: InvoiceItemEntity)

    @Delete
    suspend fun deleteInvoiceItem(item: InvoiceItemEntity)

    @Query("DELETE FROM invoice_items WHERE invoiceId = :invoiceId")
    suspend fun deleteInvoiceItems(invoiceId: String)

    @Query("SELECT COUNT(*) FROM invoices WHERE type = :type")
    fun getInvoiceCountByType(type: InvoiceType): Flow<Int>

    @Query("SELECT COALESCE(SUM(finalAmount), 0) FROM invoices WHERE type = :type AND status = 'PAID'")
    fun getTotalPaidAmountByType(type: InvoiceType): Flow<Double>
}