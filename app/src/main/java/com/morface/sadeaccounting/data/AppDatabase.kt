package com.morface.sadeaccounting.data

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import com.morface.sadeaccounting.data.dao.CustomerDao
import com.morface.sadeaccounting.data.dao.InventoryDao
import com.morface.sadeaccounting.data.dao.InvoiceDao
import com.morface.sadeaccounting.data.dao.ProductDao
import com.morface.sadeaccounting.data.dao.TransactionDao
import com.morface.sadeaccounting.data.entities.CustomerEntity
import com.morface.sadeaccounting.data.entities.InventoryEntity
import com.morface.sadeaccounting.data.entities.InvoiceEntity
import com.morface.sadeaccounting.data.entities.InvoiceItemEntity
import com.morface.sadeaccounting.data.entities.ProductEntity
import com.morface.sadeaccounting.data.entities.TransactionEntity

@Database(
    entities = [
        TransactionEntity::class,
        CustomerEntity::class,
        ProductEntity::class,
        InventoryEntity::class,
        InvoiceEntity::class,
        InvoiceItemEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun customerDao(): CustomerDao
    abstract fun productDao(): ProductDao
    abstract fun inventoryDao(): InventoryDao
    abstract fun invoiceDao(): InvoiceDao

    companion object {
        @Volatile
        private var Instance: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context,
                    AppDatabase::class.java,
                    "accounting_database"
                )
                    .fallbackToDestructiveMigration(false)
                    .build()
                    .also { Instance = it }
            }
        }
    }
}