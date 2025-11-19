package com.morface.sadeaccounting.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.*

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val storeName: String,
    val phone1: String,
    val phone2: String,
    val address: String,
    val melliCode: String,
    val balance: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis()
)