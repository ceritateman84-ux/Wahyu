package com.example.data.repo

import com.example.util.Formatters
import com.example.viewmodel.FinancialHealthReport
import com.example.viewmodel.WealthSnapshot

/**
 * Single AI gateway interface for DompetKu.
 * Since Firebase setup was declined, this is backed by LocalRuleBasedAiRepository
 * providing clearly labeled local rule-based / placeholder responses.
 */
interface AiRepository {
    val isCloudAiConnected: Boolean
    suspend fun askCoach(
        question: String,
        snapshot: WealthSnapshot,
        healthReport: FinancialHealthReport
    ): String
}

class LocalRuleBasedAiRepository : AiRepository {
    override val isCloudAiConnected: Boolean = false

    override suspend fun askCoach(
        question: String,
        snapshot: WealthSnapshot,
        healthReport: FinancialHealthReport
    ): String {
        val q = question.lowercase().trim()
        val header = "[Analisa Lokal / Placeholder — bukan Gemini AI]\n\n"

        val body = when {
            q.contains("hemat") || q.contains("boros") || q.contains("kurang") -> {
                val topCat = snapshot.categoryExpensesThisMonth.maxByOrNull { it.value }
                if (topCat != null) {
                    val potHemat = (topCat.value * 0.2).toLong()
                    "Pengeluaran terbesar Anda bulan ini adalah **${topCat.key}** sebesar ${Formatters.rupiah(topCat.value)}.\n\n" +
                        "Langkah konkret:\n" +
                        "• Pangkas 20% kategori ${topCat.key} → hemat ${Formatters.rupiah(potHemat)}/bulan (${Formatters.rupiah(potHemat * 12)}/tahun).\n" +
                        "• Terapkan aturan tunggu 48 jam sebelum belanja non-kebutuhan.\n" +
                        "• Batas belanja harian aman Anda saat ini: ${Formatters.rupiah(snapshot.dailySafeBudget)}/hari."
                } else {
                    "Belum ada pengeluaran tercatat bulan ini. Mulailah mencatat setiap transaksi kecil agar kebocoran uang (latte factor) langsung terlihat."
                }
            }

            q.contains("utang") || q.contains("cicil") || q.contains("pinjam") || q.contains("paylater") -> {
                val topDebt = snapshot.debts.maxByOrNull { it.annualInterestRate }
                if (topDebt != null) {
                    "Total sisa utang Anda saat ini: ${Formatters.rupiah(snapshot.totalDebts)}.\n\n" +
                        "Rekomendasi Strategi **Avalanche** (hemat bunga paling maksimal):\n" +
                        "• Prioritaskan melunasi **${topDebt.name}** dulu (bunga ${topDebt.annualInterestRate}%/thn, sisa ${Formatters.rupiah(topDebt.remainingAmount)}).\n" +
                        "• Tetap bayar cicilan minimum untuk utang lainnya, lalu lempar seluruh sisa cashflow ke utang berbunga tertinggi."
                } else {
                    "Mantap! Tidak ada utang aktif yang tercatat. Pertahankan kondisi bebas utang konsumtif dan alihkan seluruh surplus ke aset produktif."
                }
            }

            q.contains("invest") || q.contains("saham") || q.contains("reksa") || q.contains("emas") || q.contains("aset") -> {
                val gainText = if (snapshot.investmentCost > 0) {
                    val pct = (snapshot.investmentProfit.toDouble() / snapshot.investmentCost) * 100.0
                    "Nilai portofolio Anda ${Formatters.rupiah(snapshot.totalInvestments)} (untung/rugi: ${Formatters.rupiah(snapshot.investmentProfit)} / ${Formatters.percent(pct)})."
                } else {
                    "Anda belum mencatat aset investasi."
                }
                "$gainText\n\n" +
                    "Prinsip alokasi menuju kaya:\n" +
                    "1. Amankan Dana Darurat (6× pengeluaran bulanan) di instrumen likuid (RDPU/Deposito).\n" +
                    "2. Investasikan otomatis 20–30% penghasilan setiap tanggal gajian (Pay Yourself First).\n" +
                    "3. Diversifikasi antara aset defensif (SBN/Emas) dan aset bertumbuh (Reksa Dana Indeks/Saham blue-chip)."
            }

            q.contains("fire") || q.contains("bebas") || q.contains("pensiun") || q.contains("kaya") -> {
                val monthlyExp = snapshot.monthlyExpense.coerceAtLeast(3_000_000L)
                val fireNumber = monthlyExp * 12L * 25L
                val progress = if (fireNumber > 0) (snapshot.netWorth.coerceAtLeast(0L).toDouble() / fireNumber) * 100.0 else 0.0
                "Dengan asumsi pengeluaran ${Formatters.rupiah(monthlyExp)}/bulan dan aturan penarikan aman 4%, **Target Bebas Finansial (FIRE)** Anda sekitar ${Formatters.rupiah(fireNumber)}.\n\n" +
                    "• Kekayaan bersih saat ini: ${Formatters.rupiah(snapshot.netWorth)} (${Formatters.percent(progress)} tercapai).\n" +
                    "• Saving Rate bulan ini: ${Formatters.percent(snapshot.savingRate)}. Semakin tinggi saving rate (target ≥ 30–50%), semakin cepat Anda pensiun dini!\n" +
                    "• Buka menu **Rencana → Kalkulator FIRE** untuk simulasi tahun tercapai."
            }

            q.contains("darurat") || q.contains("tabung") -> {
                "Runway dana likuid Anda saat ini sekitar **${String.format("%.1f", snapshot.emergencyMonths)} bulan** dari rata-rata pengeluaran bulanan.\n\n" +
                    "Target ideal: 6 bulan (single) atau 9–12 bulan (berkeluarga). Simpan di rekening terpisah / Reksa Dana Pasar Uang agar mudah dicairkan tapi tetap bertumbuh."
            }

            else -> {
                "Ringkasan cepat kondisi finansial Anda:\n" +
                    "• **Skor Kesehatan**: ${healthReport.totalScore}/100 (${healthReport.grade})\n" +
                    "• **Kekayaan Bersih**: ${Formatters.rupiah(snapshot.netWorth)}\n" +
                    "• **Arus Kas Bulan Ini**: ${Formatters.rupiah(snapshot.monthlyCashflow)} (Saving Rate ${Formatters.percent(snapshot.savingRate)})\n" +
                    "• **Runway Dana Darurat**: ${String.format("%.1f", snapshot.emergencyMonths)} bulan\n\n" +
                    "Fokus utama minggu ini: ${healthReport.topAction}"
            }
        }

        return header + body
    }
}
