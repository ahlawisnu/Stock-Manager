package com.toko.stokmanager.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.google.gson.Gson
import com.toko.stokmanager.data.BackupData
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FileHelper {

    private val gson = Gson()

    private fun backupFile(context: Context): File {
        val dir = File(context.cacheDir, "shared").apply { mkdirs() }
        return File(dir, "stokmanager_backup.json")
    }

    /** Menulis backup JSON lalu membagikannya lewat ACTION_SEND. */
    fun shareBackup(context: Context, data: BackupData): Intent {
        val file = backupFile(context)
        file.writeText(gson.toJson(data))
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Backup data Manajemen Stok Toko")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    /** Membaca file backup yang dipilih user dari Uri. */
    fun readBackup(context: Context, uri: android.net.Uri): BackupData? = try {
        val json = context.contentResolver.openInputStream(uri)?.use {
            it.bufferedReader().readText()
        } ?: return null
        gson.fromJson(json, BackupData::class.java)
    } catch (e: Exception) {
        null
    }

    /** Membuat struk teks dan membagikannya. */
    fun shareReceipt(context: Context, text: String): Intent {
        val dir = File(context.cacheDir, "shared").apply { mkdirs() }
        val file = File(dir, "struk_pesanan.txt")
        file.writeText(text)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, text)
            putExtra(Intent.EXTRA_SUBJECT, "Struk Pesanan")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun buildReceipt(
        orderNumber: String,
        customerName: String,
        lines: List<Pair<String, String>>,
        subtotal: String,
        discount: String,
        total: String
    ): String = buildString {
        append("=== MANAJEMEN STOK TOKO ===\n")
        append("No. Pesanan : $orderNumber\n")
        append("Pelanggan   : $customerName\n")
        append("Tanggal     : ${SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault()).format(Date())}\n")
        append("------------------------------\n")
        lines.forEach { (label, value) -> append(label.padEnd(22)).append(value).append('\n') }
        append("------------------------------\n")
        append("Subtotal    : $subtotal\n")
        append("Diskon      : $discount\n")
        append("TOTAL       : $total\n")
        append("==============================\n")
        append("Terima kasih atas kunjungannya!\n")
    }
}