package com.suryashakti.solar.utils

import android.app.AlertDialog
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.core.content.FileProvider
import com.suryashakti.solar.data.model.EnergyLog
import java.io.File
import java.io.FileOutputStream

object DataExporter {

    /**
     * Shares logs as CSV or PDF. 
     * Kept name for compatibility with existing UI calls.
     */
    fun shareLogsAsCsv(context: Context, logs: List<EnergyLog>) {
        if (logs.isEmpty()) {
            Toast.makeText(context, "No logs available to export.", Toast.LENGTH_SHORT).show()
            return
        }

        val options = arrayOf("Share as CSV", "Share as PDF")
        AlertDialog.Builder(context)
            .setTitle("Export Generation Logs")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> exportToCsv(context, logs)
                    1 -> exportToPdf(context, logs)
                }
            }
            .show()
    }

    private fun exportToCsv(context: Context, logs: List<EnergyLog>) {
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
            // Use UTF-8 for better character support (like ₹)
            stream.write(csvData.toString().toByteArray(Charsets.UTF_8))
            stream.close()

            shareFile(context, file, "text/csv")
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Failed to export CSV: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun exportToPdf(context: Context, logs: List<EnergyLog>) {
        try {
            val pdfDocument = PdfDocument()
            val titlePaint = Paint().apply {
                textSize = 20f
                isFakeBoldText = true
            }
            val headerPaint = Paint().apply {
                textSize = 14f
                isFakeBoldText = true
            }
            val textPaint = Paint().apply {
                textSize = 12f
            }

            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4
            var page = pdfDocument.startPage(pageInfo)
            var canvas = page.canvas

            canvas.drawText("SuryaShakti Solar Performance Report", 50f, 50f, titlePaint)
            
            var yPos = 100f
            val headers = listOf("Date", "Gen", "Cons", "Batt", "Profit")
            val xOffsets = listOf(50f, 150f, 250f, 350f, 450f)

            headers.forEachIndexed { i, h -> canvas.drawText(h, xOffsets[i], yPos, headerPaint) }
            yPos += 30f

            for (log in logs) {
                if (yPos > 800f) {
                    pdfDocument.finishPage(page)
                    page = pdfDocument.startPage(pageInfo)
                    canvas = page.canvas
                    yPos = 50f
                }
                
                val net = (log.generatedKwh - log.consumedKwh) * log.unitPrice
                canvas.drawText(log.date, xOffsets[0], yPos, textPaint)
                canvas.drawText("${log.generatedKwh}", xOffsets[1], yPos, textPaint)
                canvas.drawText("${log.consumedKwh}", xOffsets[2], yPos, textPaint)
                canvas.drawText("${log.batteryLevel.toInt()}%", xOffsets[3], yPos, textPaint)
                canvas.drawText("Rs. ${String.format("%.2f", net)}", xOffsets[4], yPos, textPaint)
                yPos += 25f
            }

            pdfDocument.finishPage(page)

            val cachePath = File(context.cacheDir, "exports")
            cachePath.mkdirs()
            val file = File(cachePath, "Solar_Report_${System.currentTimeMillis()}.pdf")
            val outputStream = FileOutputStream(file)
            pdfDocument.writeTo(outputStream)
            outputStream.close()
            pdfDocument.close()

            shareFile(context, file, "application/pdf")
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Failed to export PDF: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun shareFile(context: Context, file: File, mimeType: String) {
        val contentUri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
        
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, contentUri)
            // ClipData is essential for modern Android file sharing permissions
            clipData = ClipData.newRawUri("", contentUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        
        val chooser = Intent.createChooser(intent, "Share Report")
        // Also grant permission to the chooser itself to ensure it propagates
        chooser.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        
        context.startActivity(chooser)
    }
}
