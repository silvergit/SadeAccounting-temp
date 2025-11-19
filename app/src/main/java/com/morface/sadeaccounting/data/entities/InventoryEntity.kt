package com.morface.sadeaccounting.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "inventory")
data class InventoryEntity(
    @PrimaryKey val productId: String,
    val productName: String,
    var quantity: Int,
    val minStock: Int = 5
)