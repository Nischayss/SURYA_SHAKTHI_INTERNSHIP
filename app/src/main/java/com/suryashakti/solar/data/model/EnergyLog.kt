package com.suryashakti.solar.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Ignore

@Entity(tableName = "energy_logs", indices = [Index(value = ["date"], unique = true)])
data class EnergyLog(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val date: String,           // yyyy-MM-dd
    val generatedKwh: Float,
    val consumedKwh: Float,
    val batteryLevel: Float,    // 0–100
    val weatherCondition: String?,
    val unitPrice: Float        // Price per unit at the time of logging
) {
    val overGeneration: Boolean get() = (generatedKwh - consumedKwh) > 0
    val netSavings: Float get() = (generatedKwh - consumedKwh) * unitPrice
}
