package com.kelaskita.app.util

import android.app.Activity
import android.app.DownloadManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

val LocaleIndonesia: Locale = Locale("id", "ID")

fun Context.findActivity(): Activity? {
    var ctx: Context = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

fun Context.toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

/** Membuka file/URL dengan aplikasi bawaan (PDF viewer, Office, browser) – bukan WebView. */
fun Context.openUrl(url: String) {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: ActivityNotFoundException) {
        toast("Tidak ada aplikasi untuk membuka file ini")
    }
}

fun Context.openWhatsApp(number: String?, message: String) {
    val digits = number.orEmpty().filter { it.isDigit() }
    if (digits.isEmpty()) {
        toast("Nomor WhatsApp admin belum diatur")
        return
    }
    val intl = if (digits.startsWith("0")) "62" + digits.drop(1) else digits
    openUrl("https://wa.me/$intl?text=${Uri.encode(message)}")
}

fun Context.downloadFile(url: String, title: String) {
    try {
        val ext = url.substringBefore('?').substringAfterLast('.', "").take(5)
        val safeTitle = title.replace(Regex("[^A-Za-z0-9._ -]"), "_")
        val fileName = if (ext.isNotEmpty()) "$safeTitle.$ext" else safeTitle
        val request = DownloadManager.Request(Uri.parse(url))
            .setTitle(title)
            .setDescription("Mengunduh materi Kelas Kita")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "KelasKita/$fileName")
        (getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
        toast("Mengunduh \"$title\" ke folder Download/KelasKita")
    } catch (e: Exception) {
        toast("Gagal mengunduh: ${e.message}")
    }
}

/** URI sementara (FileProvider) untuk menampung hasil foto kamera. */
fun Context.createImageUri(): Uri {
    val dir = File(cacheDir, "images").apply { mkdirs() }
    val file = File.createTempFile("foto_", ".jpg", dir)
    return FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
}

fun todayIndonesian(): String = SimpleDateFormat("EEEE, d MMMM yyyy", LocaleIndonesia).format(Date())

val DAYS_ID = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu")

/** Index hari ini pada [DAYS_ID] (Minggu -> Senin). */
fun todayIndex(): Int = when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
    Calendar.TUESDAY -> 1
    Calendar.WEDNESDAY -> 2
    Calendar.THURSDAY -> 3
    Calendar.FRIDAY -> 4
    Calendar.SATURDAY -> 5
    else -> 0
}

fun formatNilai(value: Double?): String =
    value?.let { if (it % 1.0 == 0.0) it.toInt().toString() else String.format(Locale.US, "%.1f", it) } ?: "-"

/** "2026-12-16 23:59:00" -> "16 Des 2026, 23:59" */
fun formatTanggal(raw: String?): String {
    if (raw.isNullOrBlank()) return "-"
    return runCatching {
        val parsed = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).parse(raw)!!
        SimpleDateFormat("d MMM yyyy, HH:mm", LocaleIndonesia).format(parsed)
    }.getOrDefault(raw)
}
