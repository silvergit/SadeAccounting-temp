package com.morface.sadeaccounting.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.*

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val price: Double,
    val unit: String,
    val category: String,
    val createdAt: Long = System.currentTimeMillis()
)