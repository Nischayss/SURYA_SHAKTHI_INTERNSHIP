package com.suryashakti.solar.utils

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.suryashakti.solar.data.model.EnergyLog
import java.io.File
import java.io.FileOutputStream

object DataExporter {

    fun shareLogsAsCsv(context: Context, logs: List<EnergyLog>) {
        if (logs.isEmpty()) return

        val csvHeader = "Date,Generated (kWh),Consumed (kWh),Battery (%),Weather,Price per Unit,Net Profit/Loss (₹)\n"
        val csvData = StringBuilder(csvHeader)

        for (log in logs) {
            val net = (log.generatedKwh - log.consumedKwh) * log.unitPrice
            csvData.append("${log.date},${log.generatedKwh},${log.consumedKwh},${log.batteryLevel},${log.weatherCondition},${log.unitPrice},${String.format("%.2f", net)}\n")
        }

        try {
            val cachePath = File(context.cacheDir, "exports")
            cachePath.mkdirs()
            val file = File(cachePath, "Solar_Logs_${System.currentTimeMillis()}.csv")
            val stream = FileOutputStream(file)
            stream.write(csvData.toString().toByteArray())
            stream.close()

            val contentUri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share Logs CSV"))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
