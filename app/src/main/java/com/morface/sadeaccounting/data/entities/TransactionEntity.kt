package com.morface.sadeaccounting.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.*

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val amount: Double,
    val description: String,
    val date: String,
    val type: String,
    val customerId: String? = null,
    val productId: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)