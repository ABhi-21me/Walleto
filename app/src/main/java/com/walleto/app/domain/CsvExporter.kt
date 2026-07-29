package com.walleto.app.domain

import android.content.Context
import android.net.Uri
import com.walleto.app.data.local.entity.TransactionEntity
import java.io.OutputStreamWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CsvExporter {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

    fun generateCsvContent(transactions: List<TransactionEntity>): String {
        val sb = StringBuilder()
        sb.appendLine("Date,Merchant,Amount,Category,Type,CaptureMethod,AutoPredicted")
        
        transactions.forEach { tx ->
            val date = dateFormat.format(Date(tx.dateMillis))
            val merchant = tx.merchantName.replace(",", ";") // escape commas
            sb.appendLine("$date,$merchant,${tx.amount},${tx.category},${tx.type},${tx.captureMethod},${tx.isAutoPredicted}")
        }
        return sb.toString()
    }

    fun writeCsvToUri(context: Context, uri: Uri, transactions: List<TransactionEntity>): Boolean {
        return try {
            val csvContent = generateCsvContent(transactions)
            context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                OutputStreamWriter(outputStream, Charsets.UTF_8).use { writer ->
                    writer.write(csvContent)
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}

