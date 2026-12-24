package com.example.data.repo

import com.example.data.model.SavingsGoalEntity
import com.example.util.Formatters
import com.example.viewmodel.FinancialHealthReport
import com.example.viewmodel.WealthAnalytics
import com.example.viewmodel.WealthSnapshot

/**
 * Antarmuka tunggal asisten keuangan DompetKu.
 * Berjalan 100% OFFLINE di perangkat memakai analisa aturan pintar (bukan AI cloud/Gemini)
 * dengan bahasa Indonesia yang hangat, jelas, dan langsung berbasis data pengguna.
 */
interface AiRepository {
    val isCloudAiConnected: Boolean
    suspend fun askCoach(
        question: String,
        snapshot: WealthSnapshot,
        healthReport: FinancialHealthReport,
        goals: List<SavingsGoalEntity> = emptyList(),
        goldPricePerGram: Long = 1_550_000L
    ): String
}

class LocalRuleBasedAiRepository : AiRepository {
    override val isCloudAiConnected: Boolean = false

    override suspend fun askCoach(
        question: String,
        snapshot: WealthSnapshot,
        healthReport: FinancialHealthReport,
        goals: List<SavingsGoalEntity>,
        goldPricePerGram: Long
    ): String {
        val raw = question.trim()
        val q = raw.lowercase()
        val parsedAmount = parseIndonesianRupiah(q)
        val header = "[Asisten Pintar Offline • DompetKu by.wahyu]\n\n"

        val body = when {
            // 1. Tes kelayakan beli / cek nominal spesifik (misal: "boleh beli 500rb?", "gaji 6jt")
            parsedAmount != null && (q.contains("beli") || q.contains("checkout") || q.contains("worth") || q.contains("layak") || q.contains("harga") || q.contains("promo") || q.contains("diskon")) -> {
                buildPurchaseCheckAdvice(parsedAmount, snapshot)
            }
            parsedAmount != null && (q.contains("gaji") || q.contains("penghasilan") || q.contains("pendapatan") || q.contains("bagi")) -> {
                buildSalarySplitAdvice(parsedAmount, snapshot)
            }
            parsedAmount != null && (q.contains("target") || q.contains("nabung") || q.contains("kumpul")) -> {
                buildSavingTargetAdvice(parsedAmount, snapshot)
            }

            // 2. Pembagian gaji 50/30/20
            q.contains("gaji") || q.contains("bagi") || q.contains("alokasi") || q.contains("50/30") || q.contains("50 30") || q.contains("pos uang") -> {
                val baseIncome = snapshot.monthlyIncome.takeIf { it > 0L } ?: 0L
                if (baseIncome > 0L) {
                    buildSalarySplitAdvice(baseIncome, snapshot)
                } else {
                    "Belum ada pemasukan bulan ini yang tercatat. Coba tulis contoh seperti \"bagi gaji 5jt\" atau catat dulu pemasukan Anda di menu Uang agar pembagian otomatis akurat!"
                }
            }

            // 3. Cek boleh beli umum tanpa angka
            q.contains("boleh beli") || q.contains("layak") || q.contains("checkout") || q.contains("diskon") || q.contains("promo") -> {
                "Sebelum membeli barang yang tidak wajib, pakai 3 aturan aman ini:\n" +
                    "• Aturan 48 Jam: tunda dulu 2 hari. Jika masih terasa penting, baru pertimbangkan.\n" +
                    "• Aturan Kas Aman: pastikan sisa saldo Anda tetap aman untuk kebutuhan sampai akhir bulan.\n" +
                    "• Batas belanja aman hari ini: ${Formatters.rupiah(snapshot.dailySafeBudget)}/hari.\n\n" +
                    "Tips: Coba ketik nominalnya juga, contoh: \"boleh beli 350rb?\" supaya langsung saya hitungkan!"
            }

            // 4. Cara hemat & pengeluaran terbesar
            q.contains("hemat") || q.contains("boros") || q.contains("kurang") || q.contains("irit") || q.contains("bocor") || q.contains("kopi") || q.contains("jajan") -> {
                buildSavingAdvice(snapshot)
            }

            // 5. Batas harian, sisa uang & anggaran
            q.contains("harian") || q.contains("minggu ini") || q.contains("budget") || q.contains("anggaran") || q.contains("sisa") -> {
                val daysLeft = Formatters.daysRemainingInMonth()
                val weeklySafe = snapshot.dailySafeBudget * minOf(7, daysLeft)
                "Sisa waktu bulan ini tinggal $daysLeft hari.\n" +
                    "• Batas belanja aman per hari: ${Formatters.rupiah(snapshot.dailySafeBudget)}\n" +
                    "• Batas aman 7 hari ke depan: ${Formatters.rupiah(weeklySafe)}\n" +
                    "• Pengeluaran bulan ini: ${Formatters.rupiah(snapshot.monthlyExpense)}\n" +
                    "• Sisa selisih arus kas: ${Formatters.rupiah(snapshot.monthlyCashflow)}\n\n" +
                    "Jika belanja harian dijaga di bawah angka aman di atas, Anda bisa menabung minimal 20% bulan ini tanpa stres!"
            }

            // 6. Utang, cicilan, PayLater, pinjol (Avalanche vs Snowball)
            q.contains("utang") || q.contains("hutang") || q.contains("cicil") || q.contains("pinjam") || q.contains("paylater") || q.contains("pinjol") || q.contains("kredit") || q.contains("bunga") -> {
                buildDebtAdvice(snapshot)
            }

            // 7. Investasi, emas, saham, reksa dana, aset
            q.contains("invest") || q.contains("saham") || q.contains("reksa") || q.contains("rdpu") || q.contains("sbn") || q.contains("obligasi") || q.contains("emas") || q.contains("kripto") || q.contains("aset") || q.contains("cuan") || q.contains("rugi") -> {
                buildInvestmentAdvice(snapshot)
            }

            // 8. Dana darurat
            q.contains("darurat") || q.contains("jaga") || q.contains("phk") || q.contains("sakit") || q.contains("aman") -> {
                buildEmergencyAdvice(snapshot)
            }

            // 9. Target menabung / impian
            q.contains("target") || q.contains("goal") || q.contains("impian") || q.contains("rumah") || q.contains("mobil") || q.contains("motor") || q.contains("nikah") || q.contains("umroh") || q.contains("liburan") || q.contains("laptop") -> {
                buildGoalsAdvice(goals, snapshot)
            }

            // 10. Zakat Maal (2,5%)
            q.contains("zakat") || q.contains("maal") || q.contains("nisab") || q.contains("sedekah") || q.contains("infak") -> {
                val netZakatAssets = (snapshot.liquidBalance + snapshot.totalInvestments - snapshot.totalDebts).coerceAtLeast(0L)
                val (nisab, wajib, zakat) = WealthAnalytics.calculateZakatMaal(netZakatAssets, goldPricePerGram)
                val statusText = if (wajib) {
                    "Harta bersih Anda sudah mencapai batas nisab! Perkiraan Zakat Maal (2,5%): ${Formatters.rupiah(zakat)}."
                } else {
                    val kurang = (nisab - netZakatAssets).coerceAtLeast(0L)
                    "Harta bersih Anda belum mencapai nisab (kurang ${Formatters.rupiah(kurang)}). Saat ini belum wajib Zakat Maal, tetapi sedekah sunnah tetap sangat baik."
                }
                "Perhitungan Zakat Maal Offline:\n" +
                    "• Harga emas acuan: ${Formatters.rupiah(goldPricePerGram)}/gram\n" +
                    "• Batas nisab (85 gr emas): ${Formatters.rupiah(nisab)}\n" +
                    "• Harta bersih dihitung: ${Formatters.rupiah(netZakatAssets)}\n\n" +
                    statusText
            }

            // 11. Bebas Finansial / Pensiun Dini (FIRE)
            q.contains("fire") || q.contains("bebas") || q.contains("pensiun") || q.contains("kaya") || q.contains("sultan") || q.contains("miliarder") -> {
                buildFireAdvice(snapshot)
            }

            // 12. Tren 6 bulan & perbandingan
            q.contains("tren") || q.contains("riwayat") || q.contains("bulan lalu") || q.contains("banding") || q.contains("arus kas") || q.contains("cashflow") -> {
                buildTrendAdvice(snapshot)
            }

            // 13. Rencana aksi 30 hari / langkah mulai
            q.contains("rencana") || q.contains("30 hari") || q.contains("langkah") || q.contains("harus apa") || q.contains("mulai") || q.contains("tips") || q.contains("saran") -> {
                buildActionPlanAdvice(snapshot, healthReport)
            }

            // 14. Tambah penghasilan / side hustle / inflasi
            q.contains("penghasilan") || q.contains("sampingan") || q.contains("side hustle") || q.contains("bisnis") || q.contains("inflasi") || q.contains("naik gaji") -> {
                val surplus = snapshot.monthlyCashflow.coerceAtLeast(0L)
                "Menabung itu penting, tetapi menaikkan penghasilan bikin progres jauh lebih cepat!\n\n" +
                    "Ide praktis yang mudah dimulai:\n" +
                    "• Freelance sesuai keahlian (desain, edit video, admin toko online, les privat).\n" +
                    "• Jualan produk digital atau reseller tanpa stok besar (minim risiko modal).\n" +
                    "• Sisihkan minimal 50% dari setiap penghasilan tambahan ke dana darurat / investasi.\n\n" +
                    if (surplus > 0) "Saat ini ada surplus sekitar ${Formatters.rupiah(surplus)}/bulan yang bisa dipakai pelan-pelan sebagai modal belajar skill baru."
                    else "Fokus bereskan dulu pengeluaran agar tidak minus sebelum mengambil modal bisnis."
            }

            // 15. Bantuan / daftar pertanyaan
            q.contains("bantu") || q.contains("bisa apa") || q.contains("fitur") || q.contains("menu") -> {
                "Saya bisa membantu Anda menghitung & menganalisa secara offline:\n" +
                    "• \"Cek skor lengkap\" — rapor kesehatan keuangan 5 pilar\n" +
                    "• \"Gimana cara hemat?\" — cari kebocoran terbesar\n" +
                    "• \"Bagi gaji 6jt\" — alokasi 50/30/20 dalam Rupiah\n" +
                    "• \"Boleh beli 500rb?\" — tes aman sebelum checkout\n" +
                    "• \"Strategi lunasi utang\" — bandingkan Avalanche & Snowball\n" +
                    "• \"Status dana darurat\" — hitung kurangnya berapa rupiah\n" +
                    "• \"Cek target tabungan\" — progres impian Anda\n" +
                    "• \"Analisis tren 6 bln\" — bulan terbaik & terboros\n" +
                    "• \"Cek zakat maal\" & \"Cek progres FIRE\"\n" +
                    "• \"Rencana 30 hari\" — langkah mudah minggu demi minggu"
            }

            // 16. Sapaan & ringkasan lengkap default
            else -> {
                buildFullDiagnosis(snapshot, healthReport)
            }
        }

        return header + body
    }

    private fun buildFullDiagnosis(snapshot: WealthSnapshot, report: FinancialHealthReport): String {
        val weakest = report.pillars.minByOrNull { it.score }
        val strongest = report.pillars.maxByOrNull { it.score }
        val mood = when {
            report.totalScore >= 85 -> "Keren sekali! Keuangan Anda berada di jalur sangat kuat."
            report.totalScore >= 70 -> "Sudah cukup stabil, tinggal dirapikan sedikit lagi supaya makin cepat bertumbuh."
            report.totalScore >= 50 -> "Masih ada beberapa celah yang perlu diperbaiki, tenang—kita bereskan pelan-pelan."
            else -> "Yuk fokus rapikan fondasi dasar dulu supaya tidak merasa tertekan setiap akhir bulan."
        }
        return "$mood\n\n" +
            "Ringkasan Rapor Anda:\n" +
            "• Skor Kesehatan: ${report.totalScore}/100 (${report.grade})\n" +
            "• Kekayaan Bersih: ${Formatters.rupiah(snapshot.netWorth)}\n" +
            "• Arus Kas Bulan Ini: ${Formatters.rupiah(snapshot.monthlyCashflow)} (Saving Rate ${Formatters.percent(snapshot.savingRate)})\n" +
            "• Dana Darurat: ${String.format("%.1f", snapshot.emergencyMonths)} bulan\n" +
            "• Paling Kuat: ${strongest?.title ?: "-"} (${strongest?.score ?: 0}/100)\n" +
            "• Perlu Fokus: ${weakest?.title ?: "-"} (${weakest?.score ?: 0}/100)\n\n" +
            "Langkah paling penting sekarang:\n${report.topAction}"
    }

    private fun buildSavingAdvice(snapshot: WealthSnapshot): String {
        val top3 = snapshot.categoryExpensesThisMonth.entries.take(3)
        if (top3.isEmpty()) {
            return "Belum ada pengeluaran tercatat bulan ini. Mulai catat pengeluaran sekecil apa pun (kopi, parkir, jajan) selama 7 hari agar titik boros langsung kelihatan!"
        }
        val lines = top3.mapIndexed { i, (cat, amt) ->
            val save20 = (amt * 0.2).toLong()
            "${i + 1}. $cat: ${Formatters.rupiah(amt)} (pangkas 20% = hemat ${Formatters.rupiah(save20)}/bln)"
        }.joinToString("\n")
        val totalSave20 = (top3.sumOf { it.value } * 0.2).toLong()
        return "Ini 3 pengeluaran terbesar Anda bulan ini:\n$lines\n\n" +
            "Jika Anda mengurangi 20% saja dari ketiganya:\n" +
            "• Hemat ${Formatters.rupiah(totalSave20)}/bulan\n" +
            "• Hemat ${Formatters.rupiah(totalSave20 * 12)}/tahun!\n\n" +
            "Cara paling mudah: tentukan batas harian ${Formatters.rupiah(snapshot.dailySafeBudget)}/hari dan gunakan metode tunggu 48 jam untuk belanja keinginan."
    }

    private fun buildDebtAdvice(snapshot: WealthSnapshot): String {
        if (snapshot.debts.isEmpty()) {
            return "Alhamdulillah, tidak ada utang aktif yang tercatat! Pertahankan kebiasaan anti-utang konsumtif, dan arahkan seluruh uang lebih ke Dana Darurat atau aset produktif."
        }
        val highestRate = snapshot.debts.maxByOrNull { it.annualInterestRate }!!
        val smallest = snapshot.debts.minByOrNull { it.remainingAmount }!!
        val monthsHigh = WealthAnalytics.estimateDebtPayoffMonths(highestRate)
        val monthsText = if (monthsHigh != null) "sekitar $monthsHigh bulan" else "perlu tambahan bayar di atas bunga"
        return "Total sisa utang Anda: ${Formatters.rupiah(snapshot.totalDebts)}.\n\n" +
            "Ada 2 cara melunasi yang paling ampuh:\n" +
            "1. Metode Avalanche (hemat bunga terbesar)\n" +
            "   Fokus habiskan \"${highestRate.name}\" dulu (bunga ${highestRate.annualInterestRate}%/thn, sisa ${Formatters.rupiah(highestRate.remainingAmount)}, estimasi $monthsText).\n" +
            "2. Metode Snowball (lebih cepat terasa lega)\n" +
            "   Fokus tutup \"${smallest.name}\" dulu karena sisanya paling kecil (${Formatters.rupiah(smallest.remainingAmount)}).\n\n" +
            "Apa pun pilihannya, tetap bayar cicilan minimum di utang lain agar tidak kena denda."
    }

    private fun buildInvestmentAdvice(snapshot: WealthSnapshot): String {
        val gainText = if (snapshot.investmentCost > 0) {
            val pct = (snapshot.investmentProfit.toDouble() / snapshot.investmentCost) * 100.0
            val status = if (snapshot.investmentProfit >= 0) "untung" else "sedang turun"
            "Nilai portofolio Anda ${Formatters.rupiah(snapshot.totalInvestments)} ($status ${Formatters.rupiah(kotlin.math.abs(snapshot.investmentProfit))} / ${Formatters.percent(pct)})."
        } else {
            "Saat ini belum ada aset investasi yang dicatat."
        }
        val emergencyNote = if (snapshot.emergencyMonths < 3.0) {
            "Catatan penting: karena dana darurat baru ${String.format("%.1f", snapshot.emergencyMonths)} bulan, utamakan instrumen aman & mudah dicairkan (Reksa Dana Pasar Uang / Deposito) dulu ya."
        } else {
            "Dana darurat Anda sudah cukup aman (${String.format("%.1f", snapshot.emergencyMonths)} bulan), jadi Anda lebih leluasa membagi ke aset bertumbuh seperti SBN, Emas, atau Reksa Dana Indeks."
        }
        return "$gainText\n\n$emergencyNote\n\n" +
            "Prinsip sederhana biar tenang:\n" +
            "• Pakai uang dingin (bukan uang makan / bayar kontrakan).\n" +
            "• Rutin setiap bulan (DCA) jauh lebih aman daripada menebak harga.\n" +
            "• Jangan taruh semua uang di satu tempat saja."
    }

    private fun buildEmergencyAdvice(snapshot: WealthSnapshot): String {
        val avgMonthly = if (snapshot.monthlyExpense > 0L) snapshot.monthlyExpense
        else snapshot.sixMonthHistory.map { it.expense }.filter { it > 0L }.average().takeIf { !it.isNaN() }?.toLong() ?: 3_000_000L
        val target6 = avgMonthly * 6L
        val target12 = avgMonthly * 12L
        val shortage6 = (target6 - snapshot.liquidBalance.coerceAtLeast(0L)).coerceAtLeast(0L)
        val saveRate = snapshot.monthlyCashflow.coerceAtLeast(0L)
        val etaText = if (shortage6 == 0L) {
            "Selamat! Target dana darurat 6 bulan sudah tercapai!"
        } else if (saveRate > 0L) {
            val months = kotlin.math.ceil(shortage6.toDouble() / saveRate).toInt()
            "Jika rutin menyisihkan ${Formatters.rupiah(saveRate)}/bulan, target 6 bulan tercapai sekitar $months bulan lagi."
        } else {
            "Mulai sisihkan nominal kecil secara rutin setiap gajian agar tabungan cepat terisi."
        }
        return "Status Dana Darurat Anda: ${String.format("%.1f", snapshot.emergencyMonths)} bulan.\n" +
            "• Saldo kas likuid saat ini: ${Formatters.rupiah(snapshot.liquidBalance)}\n" +
            "• Target 6 bulan (single): ${Formatters.rupiah(target6)}\n" +
            "• Target 12 bulan (berkeluarga): ${Formatters.rupiah(target12)}\n" +
            "• Kekurangan ke 6 bulan: ${Formatters.rupiah(shortage6)}\n\n" +
            etaText
    }

    private fun buildGoalsAdvice(goals: List<SavingsGoalEntity>, snapshot: WealthSnapshot): String {
        if (goals.isEmpty()) {
            return "Anda belum membuat target tabungan (misal: HP baru, Dana Nikah, Umroh, atau DP Rumah). Buka menu Kekayaan → Tabungan untuk menambahkan target pertamamu!"
        }
        val lines = goals.take(5).mapIndexed { idx, g ->
            val pct = if (g.targetAmount > 0L) ((g.savedAmount.toDouble() / g.targetAmount) * 100.0).coerceAtMost(100.0) else 0.0
            val sisa = (g.targetAmount - g.savedAmount).coerceAtLeast(0L)
            "${idx + 1}. ${g.name}: ${Formatters.percent(pct)} (kurang ${Formatters.rupiah(sisa)})"
        }.joinToString("\n")
        return "Progres Target Tabungan Anda:\n$lines\n\n" +
            if (snapshot.monthlyCashflow > 0L) "Dengan surplus saat ini (${Formatters.rupiah(snapshot.monthlyCashflow)}/bln), prioritaskan 1–2 target utama dulu agar terasa cepat tercapai."
            else "Rapikan pengeluaran bulanan agar ada ruang rutin untuk mengisi target."
    }

    private fun buildFireAdvice(snapshot: WealthSnapshot): String {
        val monthlyExp = snapshot.monthlyExpense.coerceAtLeast(3_000_000L)
        val result = WealthAnalytics.calculateFire(
            monthlyExpense = monthlyExp,
            currentNetWorth = snapshot.netWorth,
            monthlySaving = snapshot.monthlyCashflow.coerceAtLeast(0L),
            expectedReturnPercent = 8.0
        )
        val eta = result.yearsToFire?.let { String.format("%.1f tahun", it) } ?: "perlu arus kas positif dulu"
        return "Hitungan Bebas Finansial (FIRE — aturan penarikan 4%/tahun):\n" +
            "• Pengeluaran acuan: ${Formatters.rupiah(monthlyExp)}/bulan\n" +
            "• Target FIRE Anda: ${Formatters.rupiah(result.fireNumber)}\n" +
            "• Progres sekarang: ${Formatters.percent(result.currentProgressPct)}\n" +
            "• Perkiraan waktu (return 8%/thn): $eta\n\n" +
            "Semakin hemat gaya hidup & semakin besar yang diinvestasikan, makin cepat Anda bisa pensiun tenang!"
    }

    private fun buildTrendAdvice(snapshot: WealthSnapshot): String {
        val active = snapshot.sixMonthHistory.filter { it.income > 0L || it.expense > 0L }
        if (active.isEmpty()) {
            return "Belum cukup riwayat transaksi untuk melihat tren 6 bulan. Terus catat transaksi setiap minggu supaya perbandingan bulanannya muncul otomatis."
        }
        val best = active.maxByOrNull { it.income - it.expense }
        val highestExp = active.maxByOrNull { it.expense }
        val avgExp = active.map { it.expense }.average().toLong()
        return "Analisis Tren 6 Bulan Terakhir:\n" +
            "• Rata-rata pengeluaran: ${Formatters.rupiah(avgExp)}/bulan\n" +
            "• Bulan paling hemat/surplus: ${best?.label ?: "-"} (${Formatters.rupiah((best?.income ?: 0L) - (best?.expense ?: 0L))})\n" +
            "• Bulan pengeluaran tertinggi: ${highestExp?.label ?: "-"} (${Formatters.rupiah(highestExp?.expense ?: 0L)})\n\n" +
            "Coba perhatikan apa yang terjadi di bulan dengan pengeluaran tertinggi, lalu hindari pola yang sama bulan ini."
    }

    private fun buildActionPlanAdvice(snapshot: WealthSnapshot, report: FinancialHealthReport): String {
        val step1 = if (snapshot.monthlyExpense == 0L) "Minggu 1: Catat semua pengeluaran harian sekecil apa pun selama 7 hari."
        else "Minggu 1: Cek kategori pengeluaran terbesar dan tetapkan batas anggaran realistis."
        val step2 = if (snapshot.emergencyMonths < 3.0) "Minggu 2: Pindahkan dana darurat ke kantong terpisah agar tidak terpakai jajan."
        else "Minggu 2: Tinjau ulang langganan bulanan yang jarang dipakai dan batalkan."
        val step3 = if (snapshot.totalDebts > 0L) "Minggu 3: Siapkan pembayaran ekstra ke utang berbunga tertinggi."
        else "Minggu 3: Sisihkan otomatis dana investasi di tanggal gajian (Pay Yourself First)."
        val step4 = "Minggu 4: Evaluasi ulang skor kesehatan (${report.totalScore}/100) & rayakan progresmu tanpa boros!"
        return "Rencana Mudah 30 Hari Untuk Anda:\n\n$step1\n$step2\n$step3\n$step4"
    }

    private fun buildSalarySplitAdvice(income: Long, snapshot: WealthSnapshot): String {
        val needs = (income * 0.50).toLong()
        val wants = (income * 0.30).toLong()
        val save = (income * 0.20).toLong()
        val charity = (income * 0.025).toLong()
        val compare = if (snapshot.monthlyExpense > 0L) {
            "\n\nSebagai perbandingan, total pengeluaran bulan ini tercatat ${Formatters.rupiah(snapshot.monthlyExpense)}."
        } else ""
        return "Saran Pembagian Uang ${Formatters.rupiah(income)} (Rumus 50/30/20):\n" +
            "• 50% Kebutuhan Wajib (makan, kos, tagihan): ${Formatters.rupiah(needs)}\n" +
            "• 30% Keinginan & Hiburan: ${Formatters.rupiah(wants)}\n" +
            "• 20% Tabungan & Investasi: ${Formatters.rupiah(save)}\n" +
            "• Opsional Sedekah / Berbagi (2,5%): ${Formatters.rupiah(charity)}$compare"
    }

    private fun buildPurchaseCheckAdvice(price: Long, snapshot: WealthSnapshot): String {
        val liquid = snapshot.liquidBalance.coerceAtLeast(0L)
        val pctOfLiquid = if (liquid > 0L) (price.toDouble() / liquid) * 100.0 else 999.0
        val safeVerdict = when {
            price <= snapshot.dailySafeBudget -> "AMAN — masih masuk dalam batas belanja harian Anda!"
            liquid >= price * 3L && snapshot.emergencyMonths >= 3.0 -> "CUKUP AMAN — saldo kas masih lebih dari 3× harga barang ini. Pastikan memang benar-benar dibutuhkan."
            liquid >= price -> "HATI-HATI — uangnya cukup, tapi memakan ${Formatters.percent(pctOfLiquid)} dari saldo kas likuid Anda. Pertimbangkan menunda 48 jam atau menabung dulu."
            else -> "BELUM DISARANKAN — harga barang lebih besar dari saldo kas likuid Anda saat ini (${Formatters.rupiah(liquid)}). Sebaiknya tabung pelan-pelan dan hindari utang konsumtif."
        }
        val daysToSave = if (snapshot.dailySafeBudget > 0L) kotlin.math.ceil(price.toDouble() / snapshot.dailySafeBudget).toInt() else null
        val saveNote = daysToSave?.let { "\nSetara dengan $it hari jatah belanja harian aman Anda." } ?: ""
        return "Tes Kelayakan Beli ${Formatters.rupiah(price)}:\n\n" +
            "Status: $safeVerdict$saveNote\n\n" +
            "Tips: Jika ini bukan kebutuhan mendesak, tunggu 48 jam sebelum checkout ya!"
    }

    private fun buildSavingTargetAdvice(target: Long, snapshot: WealthSnapshot): String {
        val per12 = target / 12L
        val per24 = target / 24L
        val withCurrent = if (snapshot.monthlyCashflow > 0L) {
            val m = kotlin.math.ceil(target.toDouble() / snapshot.monthlyCashflow).toInt()
            "\nDengan surplus saat ini (${Formatters.rupiah(snapshot.monthlyCashflow)}/bln), Anda bisa mencapainya dalam sekitar $m bulan!"
        } else ""
        return "Rencana Menabung Target ${Formatters.rupiah(target)}:\n" +
            "• Jika ingin tercapai 12 bulan: sisihkan ${Formatters.rupiah(per12)}/bulan\n" +
            "• Jika ingin santai 24 bulan: sisihkan ${Formatters.rupiah(per24)}/bulan$withCurrent"
    }

    /**
     * Mengenali angka Rupiah bahasa Indonesia seperti "500rb", "500 ribu", "2,5jt", "10 juta", "150000".
     */
    private fun parseIndonesianRupiah(text: String): Long? {
        val regex = Regex("""(\d+(?:[.,]\d+)?)\s*(jt|juta|rb|ribu|k|miliar|m)?""")
        val matches = regex.findAll(text).toList()
        for (match in matches) {
            val rawNum = match.groupValues[1]
            val unit = match.groupValues[2]
            if (unit.isEmpty() && rawNum.length < 4) continue // skip small counts like "6 bulan" or "50/30"
            val normalized = when {
                unit.isNotEmpty() -> rawNum.replace(',', '.').toDoubleOrNull()
                else -> rawNum.replace(".", "").replace(",", "").toDoubleOrNull()
            } ?: continue
            val multiplier = when (unit) {
                "jt", "juta" -> 1_000_000.0
                "rb", "ribu", "k" -> 1_000.0
                "miliar", "m" -> 1_000_000_000.0
                else -> 1.0
            }
            val result = (normalized * multiplier).toLong()
            if (result >= 1_000L) return result
        }
        return null
    }
}
