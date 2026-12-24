package com.example.util

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import com.example.ui.theme.AppTemplate
import com.example.ui.theme.AppTemplates
import java.util.Calendar
import java.util.Locale

data class DetectedCalendarEvent(
    val eventKey: String,          // unik per tanggal + tema (contoh: "2026-01-01_new_year_gala")
    val title: String,             // contoh: "Tahun Baru Masehi"
    val greeting: String,          // contoh: "Selamat Tahun Baru!"
    val templateId: String,
    val sourceLabel: String        // "Kalender HP" atau "Kalender Hari Besar"
) {
    val template: AppTemplate
        get() = AppTemplates.byId(templateId)
}

/**
 * Mendeteksi hari besar / event khusus pada tanggal hari ini dari:
 * 1. Kalender perangkat (via CalendarContract.Instances jika izin READ_CALENDAR diberikan).
 * 2. Tabel hari besar Indonesia & internasional bawaan (2025–2030) sebagai cadangan offline yang akurat.
 */
object CalendarEventDetector {

    fun hasCalendarPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CALENDAR
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun detectTodayEvent(context: Context): DetectedCalendarEvent? {
        val now = Calendar.getInstance()
        val year = now.get(Calendar.YEAR)
        val month = now.get(Calendar.MONTH) + 1 // 1..12
        val day = now.get(Calendar.DAY_OF_MONTH)
        val dateStamp = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)

        // 1. Cek event aktual dari Kalender HP jika izin sudah diberikan
        if (hasCalendarPermission(context)) {
            val deviceTitles = readTodayDeviceCalendarTitles(context, now)
            for (title in deviceTitles) {
                matchTitleToTheme(title, dateStamp, sourceLabel = "Kalender HP")?.let { return it }
            }
        }

        // 2. Fallback / pelengkap akurat dari kalender hari besar bawaan (offline)
        return detectBuiltInHoliday(year, month, day, dateStamp)
    }

    /**
     * Daftar event mendatang terdekat (untuk pratinjau di layar Pengaturan / Tema).
     */
    fun allSupportedThemesSummary(): List<Pair<String, String>> = listOf(
        "Tahun Baru (1 Jan)" to "new_year_gala",
        "Imlek" to "imlek_royal_lantern",
        "Hari Valentine (14 Feb)" to "valentine_royal",
        "Hari Raya Nyepi" to "nyepi_sacred",
        "Idul Fitri / Lebaran" to "idul_fitri_royal",
        "Idul Adha / Qurban" to "idul_adha_royal",
        "Hari Natal (25 Des)" to "natal_royal_eve"
    )

    private fun readTodayDeviceCalendarTitles(context: Context, now: Calendar): List<String> {
        val start = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val end = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis

        val builder = CalendarContract.Instances.CONTENT_URI.buildUpon()
        ContentUris.appendId(builder, start)
        ContentUris.appendId(builder, end)

        val projection = arrayOf(CalendarContract.Instances.TITLE)
        val titles = mutableListOf<String>()

        runCatching {
            context.contentResolver.query(
                builder.build(),
                projection,
                null,
                null,
                null
            )?.use { cursor ->
                val titleIdx = cursor.getColumnIndex(CalendarContract.Instances.TITLE)
                while (cursor.moveToNext()) {
                    if (titleIdx >= 0) {
                        val t = cursor.getString(titleIdx)?.trim()
                        if (!t.isNullOrBlank()) titles.add(t)
                    }
                }
            }
        }
        return titles
    }

    private fun matchTitleToTheme(
        rawTitle: String,
        dateStamp: String,
        sourceLabel: String
    ): DetectedCalendarEvent? {
        val q = rawTitle.lowercase(Locale.ROOT)
        return when {
            q.contains("idul adha") || q.contains("eid al-adha") || q.contains("eid al adha") ||
                q.contains("qurban") || q.contains("kurban") || q.contains("lebaran haji") ->
                DetectedCalendarEvent(
                    eventKey = "${dateStamp}_idul_adha_royal",
                    title = rawTitle,
                    greeting = "Selamat Hari Raya Idul Adha!",
                    templateId = "idul_adha_royal",
                    sourceLabel = sourceLabel
                )
            q.contains("idul fitri") || q.contains("idulfitri") || q.contains("eid al-fitr") ||
                q.contains("eid al fitr") || q.contains("lebaran") || q.contains("syawal") ->
                DetectedCalendarEvent(
                    eventKey = "${dateStamp}_idul_fitri_royal",
                    title = rawTitle,
                    greeting = "Selamat Hari Raya Idul Fitri! Mohon maaf lahir & batin.",
                    templateId = "idul_fitri_royal",
                    sourceLabel = sourceLabel
                )
            q.contains("nyepi") || q.contains("tahun baru saka") || q.contains("saka new year") ->
                DetectedCalendarEvent(
                    eventKey = "${dateStamp}_nyepi_sacred",
                    title = rawTitle,
                    greeting = "Selamat Hari Raya Nyepi! Damai dan hening menyertai.",
                    templateId = "nyepi_sacred",
                    sourceLabel = sourceLabel
                )
            q.contains("imlek") || q.contains("lunar new year") || q.contains("chinese new year") ->
                DetectedCalendarEvent(
                    eventKey = "${dateStamp}_imlek_royal_lantern",
                    title = rawTitle,
                    greeting = "Gong Xi Fa Cai! Selamat Tahun Baru Imlek.",
                    templateId = "imlek_royal_lantern",
                    sourceLabel = sourceLabel
                )
            q.contains("valentine") || q.contains("kasih sayang") ->
                DetectedCalendarEvent(
                    eventKey = "${dateStamp}_valentine_royal",
                    title = rawTitle,
                    greeting = "Selamat Hari Valentine! Penuh kasih dan kehangatan.",
                    templateId = "valentine_royal",
                    sourceLabel = sourceLabel
                )
            q.contains("natal") || q.contains("christmas") || q.contains("xmas") ->
                DetectedCalendarEvent(
                    eventKey = "${dateStamp}_natal_royal_eve",
                    title = rawTitle,
                    greeting = "Selamat Hari Natal! Damai dan sukacita bersama Anda.",
                    templateId = "natal_royal_eve",
                    sourceLabel = sourceLabel
                )
            q.contains("tahun baru") || q.contains("new year") ->
                DetectedCalendarEvent(
                    eventKey = "${dateStamp}_new_year_gala",
                    title = rawTitle,
                    greeting = "Selamat Tahun Baru! Semoga semakin sukses dan berkah.",
                    templateId = "new_year_gala",
                    sourceLabel = sourceLabel
                )
            else -> null
        }
    }

    private fun detectBuiltInHoliday(
        year: Int,
        month: Int,
        day: Int,
        dateStamp: String
    ): DetectedCalendarEvent? {
        val md = month to day
        // Fixed Gregorian holidays
        when (md) {
            1 to 1 -> return DetectedCalendarEvent(
                eventKey = "${dateStamp}_new_year_gala",
                title = "Tahun Baru Masehi",
                greeting = "Selamat Tahun Baru $year! Semoga semakin sukses dan berkah.",
                templateId = "new_year_gala",
                sourceLabel = "Kalender Hari Besar"
            )
            2 to 14 -> return DetectedCalendarEvent(
                eventKey = "${dateStamp}_valentine_royal",
                title = "Hari Valentine",
                greeting = "Selamat Hari Valentine! Penuh kasih dan kehangatan.",
                templateId = "valentine_royal",
                sourceLabel = "Kalender Hari Besar"
            )
            12 to 25, 12 to 24 -> return DetectedCalendarEvent(
                eventKey = "${dateStamp}_natal_royal_eve",
                title = if (day == 24) "Malam Natal" else "Hari Raya Natal",
                greeting = if (day == 24) "Selamat Malam Natal! Damai menyertai Anda." else "Selamat Hari Natal! Damai dan sukacita bersama Anda.",
                templateId = "natal_royal_eve",
                sourceLabel = "Kalender Hari Besar"
            )
        }

        // Movable Indonesian cultural/religious holidays (2025–2030, +/- hari raya utama)
        val ymd = Triple(year, month, day)
        val imlekDates = setOf(
            Triple(2025, 1, 29), Triple(2026, 2, 17), Triple(2027, 2, 6),
            Triple(2028, 1, 26), Triple(2029, 2, 13), Triple(2030, 2, 3)
        )
        if (ymd in imlekDates) {
            return DetectedCalendarEvent(
                eventKey = "${dateStamp}_imlek_royal_lantern",
                title = "Tahun Baru Imlek",
                greeting = "Gong Xi Fa Cai! Selamat Tahun Baru Imlek.",
                templateId = "imlek_royal_lantern",
                sourceLabel = "Kalender Hari Besar"
            )
        }

        val nyepiDates = setOf(
            Triple(2025, 3, 29), Triple(2026, 3, 19), Triple(2027, 3, 9),
            Triple(2028, 3, 26), Triple(2029, 3, 15), Triple(2030, 3, 5)
        )
        if (ymd in nyepiDates) {
            return DetectedCalendarEvent(
                eventKey = "${dateStamp}_nyepi_sacred",
                title = "Hari Raya Nyepi",
                greeting = "Selamat Hari Raya Nyepi! Damai dan hening menyertai.",
                templateId = "nyepi_sacred",
                sourceLabel = "Kalender Hari Besar"
            )
        }

        val idulFitriDates = setOf(
            Triple(2025, 3, 31), Triple(2025, 4, 1),
            Triple(2026, 3, 20), Triple(2026, 3, 21),
            Triple(2027, 3, 10), Triple(2027, 3, 11),
            Triple(2028, 2, 27), Triple(2028, 2, 28),
            Triple(2029, 2, 14), Triple(2029, 2, 15),
            Triple(2030, 2, 4), Triple(2030, 2, 5)
        )
        if (ymd in idulFitriDates) {
            return DetectedCalendarEvent(
                eventKey = "${dateStamp}_idul_fitri_royal",
                title = "Hari Raya Idul Fitri",
                greeting = "Selamat Hari Raya Idul Fitri! Mohon maaf lahir & batin.",
                templateId = "idul_fitri_royal",
                sourceLabel = "Kalender Hari Besar"
            )
        }

        val idulAdhaDates = setOf(
            Triple(2025, 6, 6), Triple(2025, 6, 7),
            Triple(2026, 5, 27), Triple(2026, 5, 28),
            Triple(2027, 5, 16), Triple(2027, 5, 17),
            Triple(2028, 5, 5), Triple(2028, 5, 6),
            Triple(2029, 4, 24), Triple(2029, 4, 25),
            Triple(2030, 4, 13), Triple(2030, 4, 14)
        )
        if (ymd in idulAdhaDates) {
            return DetectedCalendarEvent(
                eventKey = "${dateStamp}_idul_adha_royal",
                title = "Hari Raya Idul Adha",
                greeting = "Selamat Hari Raya Idul Adha! Penuh keberkahan & keikhlasan.",
                templateId = "idul_adha_royal",
                sourceLabel = "Kalender Hari Besar"
            )
        }

        return null
    }
}
