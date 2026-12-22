package com.example.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object Categories {
    val income = listOf(
        "Gaji",
        "Bonus",
        "Side Hustle",
        "Dividen",
        "Investasi",
        "Hadiah",
        "Pemasukan Lain"
    )

    val needs = setOf("Makanan", "Transportasi", "Tagihan", "Kesehatan", "Pendidikan", "Kos / Rumah", "Keluarga")
    val wants = setOf("Belanja", "Hiburan", "Kopi / Nongkrong", "Travel", "Lainnya")
    val savingsInvest = setOf("Tabungan", "Investasi")

    val expense = listOf(
        "Makanan",
        "Transportasi",
        "Kos / Rumah",
        "Tagihan",
        "Belanja",
        "Kopi / Nongkrong",
        "Hiburan",
        "Kesehatan",
        "Pendidikan",
        "Keluarga",
        "Travel",
        "Investasi",
        "Tabungan",
        "Lainnya"
    )

    val allBudgetable = expense

    fun bucketOf(category: String): String = when {
        category in savingsInvest -> "Tabungan & Investasi"
        category in needs -> "Kebutuhan"
        else -> "Keinginan"
    }
}

object Formatters {
    private val indonesiaLocale = Locale("id", "ID")

    fun rupiah(amount: Long, masked: Boolean = false): String {
        if (masked) return "Rp ••••••"
        val nf = NumberFormat.getNumberInstance(indonesiaLocale)
        return if (amount < 0) "-Rp ${nf.format(abs(amount))}" else "Rp ${nf.format(amount)}"
    }

    fun rupiahSigned(amount: Long, isIncome: Boolean, masked: Boolean = false): String {
        if (masked) return if (isIncome) "+Rp ••••" else "-Rp ••••"
        val nf = NumberFormat.getNumberInstance(indonesiaLocale)
        val prefix = if (isIncome) "+" else "-"
        return "${prefix}Rp ${nf.format(abs(amount))}"
    }

    fun rupiahCompact(amount: Long, masked: Boolean = false): String {
        if (masked) return "•••"
        val sign = if (amount < 0) "-" else ""
        val v = abs(amount).toDouble()
        return when {
            v >= 1_000_000_000.0 -> String.format(indonesiaLocale, "%s%.1f M", sign, v / 1_000_000_000.0)
            v >= 1_000_000.0 -> String.format(indonesiaLocale, "%s%.1f jt", sign, v / 1_000_000.0)
            v >= 1_000.0 -> String.format(indonesiaLocale, "%s%.0f rb", sign, v / 1_000.0)
            else -> "$sign${amount.let { abs(it) }}"
        }
    }

    fun percent(value: Double): String =
        String.format(indonesiaLocale, "%.1f%%", value)

    fun dateShort(epochMillis: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", indonesiaLocale)
        return sdf.format(Date(epochMillis))
    }

    fun dateKey(epochMillis: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date(epochMillis))
    }

    fun monthKey(epochMillis: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("yyyy-MM", Locale.US)
        return sdf.format(Date(epochMillis))
    }

    fun monthLabel(monthKey: String): String {
        return try {
            val parts = monthKey.split("-")
            val cal = Calendar.getInstance()
            cal.set(Calendar.YEAR, parts[0].toInt())
            cal.set(Calendar.MONTH, parts[1].toInt() - 1)
            cal.set(Calendar.DAY_OF_MONTH, 1)
            SimpleDateFormat("MMM yyyy", indonesiaLocale).format(cal.time)
        } catch (_: Exception) {
            monthKey
        }
    }

    fun monthLabelShort(monthKey: String): String {
        return try {
            val parts = monthKey.split("-")
            val cal = Calendar.getInstance()
            cal.set(Calendar.YEAR, parts[0].toInt())
            cal.set(Calendar.MONTH, parts[1].toInt() - 1)
            cal.set(Calendar.DAY_OF_MONTH, 1)
            SimpleDateFormat("MMM", indonesiaLocale).format(cal.time)
        } catch (_: Exception) {
            monthKey
        }
    }

    fun lastNMonthKeys(n: Int): List<String> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        val result = mutableListOf<String>()
        for (i in 0 until n) {
            result.add(monthKey(cal.timeInMillis))
            cal.add(Calendar.MONTH, -1)
        }
        return result.reversed()
    }

    fun daysRemainingInMonth(): Int {
        val cal = Calendar.getInstance()
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val today = cal.get(Calendar.DAY_OF_MONTH)
        return (maxDay - today + 1).coerceAtLeast(1)
    }

    fun startOfTodayMillis(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun daysUntil(targetEpochMillis: Long): Int {
        val diff = targetEpochMillis - startOfTodayMillis()
        return (diff / (1000L * 60 * 60 * 24)).toInt()
    }

    fun advanceDate(epochMillis: Long, frequency: String): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = epochMillis
        when (frequency) {
            "daily" -> cal.add(Calendar.DAY_OF_MONTH, 1)
            "weekly" -> cal.add(Calendar.WEEK_OF_YEAR, 1)
            else -> cal.add(Calendar.MONTH, 1)
        }
        return cal.timeInMillis
    }

    fun yesterdayDateKey(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_MONTH, -1)
        return dateKey(cal.timeInMillis)
    }

    fun parseLongInput(raw: String): Long {
        val digits = raw.filter { it.isDigit() }
        return digits.toLongOrNull() ?: 0L
    }

    fun parseDoubleInput(raw: String): Double {
        return raw.replace(",", ".").toDoubleOrNull() ?: 0.0
    }
}
