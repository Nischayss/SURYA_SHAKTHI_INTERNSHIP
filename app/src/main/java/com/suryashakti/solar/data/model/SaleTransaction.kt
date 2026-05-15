package com.suryashakti.solar.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sale_transactions")
data class SaleTransaction(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val date: String,
    val kwhSold: Float,
    val pricePerUnit: Float
) {
    val totalAmount: Float get() = kwhSold * pricePerUnit
}
