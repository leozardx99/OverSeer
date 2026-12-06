package com.overseer.app

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.content.FileProvider
import com.google.gson.GsonBuilder
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object ExportHelper {

    fun exportToZip(context: Context, items: List<NotificationItem>): File? {
        if (items.isEmpty()) {
            Toast.makeText(context, "Belum ada data notifikasi untuk diekspor.", Toast.LENGTH_SHORT).show()
            return null
        }

        return try {
            val dateStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val zipFile = File(context.cacheDir, "OverSeer_Backup_$dateStamp.zip")

            val gson = GsonBuilder().setPrettyPrinting().create()
            val jsonContent = gson.toJson(items)

            val txtBuilder = StringBuilder()
            val readableFormat = SimpleDateFormat("dd MMM yyyy, HH:mm:ss", Locale.getDefault())
            txtBuilder.append("=== OVERSEER NOTIFICATION LOG ===\n")
            txtBuilder.append("Total Data: ${items.size}\n\n")

            items.forEach { item ->
                val timeStr = readableFormat.format(Date(item.timestamp))
                txtBuilder.append("[$timeStr] ${item.appName} (${item.packageName})\n")
                txtBuilder.append("Judul: ${item.title}\n")
                txtBuilder.append("Pesan: ${item.text}\n")
                txtBuilder.append("----------------------------------------\n")
            }

            ZipOutputStream(BufferedOutputStream(FileOutputStream(zipFile))).use { zos ->
                // File 1: Format JSON
                zos.putNextEntry(ZipEntry("notifications_data.json"))
                zos.write(jsonContent.toByteArray(Charsets.UTF_8))
                zos.closeEntry()

                // File 2: Format Teks Rapi
                zos.putNextEntry(ZipEntry("notifications_readable.txt"))
                zos.write(txtBuilder.toString().toByteArray(Charsets.UTF_8))
                zos.closeEntry()
            }

            zipFile
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Gagal membuat ZIP: ${e.message}", Toast.LENGTH_SHORT).show()
            null
        }
    }

    fun shareZipToWhatsApp(context: Context, items: List<NotificationItem>) {
        val zipFile = exportToZip(context, items) ?: return
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            zipFile
        )

        val waIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/zip"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "Backup Riwayat Notifikasi OverSeer (${items.size} item)")
            setPackage("com.whatsapp")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        try {
            context.startActivity(waIntent)
        } catch (e: Exception) {
            // Fallback ke Share Sheet standar jika WA Business atau WA tidak terdeteksi
            val fallbackIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/zip"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(fallbackIntent, "Bagikan ZIP Notifikasi"))
        }
    }
}
