package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.TransactionType
import com.example.ui.components.ByWahyuBadge
import com.example.ui.components.DonutBreakdownChart
import com.example.ui.components.HealthScoreGauge
import com.example.ui.components.MenuFontRole
import com.example.ui.components.SectionCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedPillBar
import com.example.ui.components.StyledMenuHeaderRow
import com.example.ui.theme.AppTemplates
import com.example.ui.theme.DompetKuThemeExtras
import com.example.ui.theme.ThemeMode
import androidx.compose.ui.platform.testTag
import com.example.util.CalendarEventDetector
import com.example.util.Formatters
import com.example.viewmodel.AiChatMessage
import com.example.viewmodel.DompetKuUiState
import com.example.viewmodel.InsightSeverity

@Composable
fun InsightsScreen(
    state: DompetKuUiState,
    chatMessages: List<AiChatMessage>,
    aiLoading: Boolean,
    onAskAi: (String) -> Unit,
    onClearChat: () -> Unit = {},
    onExportCsv: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onEditName: () -> Unit,
    onSetTheme: (ThemeMode) -> Unit,
    onTogglePrivacy: () -> Unit,
    onLoadSampleData: () -> Unit,
    onRequestReset: () -> Unit,
    onOpenThemeStore: () -> Unit,
    onOpenBusiness: () -> Unit = {},
    calendarPermissionGranted: Boolean = false,
    onRequestCalendarPermission: () -> Unit = {},
    onToggleAutoCalendarTheme: (Boolean) -> Unit = {},
    onCheckCalendarEvent: () -> Unit = {},
    notificationPermissionGranted: Boolean = false,
    onRequestNotificationPermission: () -> Unit = {},
    onToggleCalendarNotification: (Boolean) -> Unit = {},
    onTestCalendarNotification: () -> Unit = {}
) {
    var subTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        StyledMenuHeaderRow(
            title = "Analisa & Pengaturan",
            subtitle = "Skor kesehatan, asisten keuangan, laporan & backup",
            menuRole = MenuFontRole.INSIGHTS
        )
        Spacer(Modifier.height(12.dp))
        SegmentedPillBar(
            options = listOf("AI Analisa", "Laporan", "Atur"),
            selectedIndex = subTab,
            onSelect = { subTab = it }
        )
        Spacer(Modifier.height(12.dp))

        when (subTab) {
            0 -> AiAnalysisTab(
                state = state,
                chatMessages = chatMessages,
                aiLoading = aiLoading,
                onAskAi = onAskAi,
                onClearChat = onClearChat
            )
            1 -> ReportsTab(
                state = state,
                onExportCsv = onExportCsv,
                onExportJson = onExportJson
            )
            else -> SettingsTab(
                state = state,
                onEditName = onEditName,
                onSetTheme = onSetTheme,
                onTogglePrivacy = onTogglePrivacy,
                onLoadSampleData = onLoadSampleData,
                onImportJson = onImportJson,
                onRequestReset = onRequestReset,
                onOpenThemeStore = onOpenThemeStore,
                onOpenBusiness = onOpenBusiness,
                calendarPermissionGranted = calendarPermissionGranted,
                onRequestCalendarPermission = onRequestCalendarPermission,
                onToggleAutoCalendarTheme = onToggleAutoCalendarTheme,
                onCheckCalendarEvent = onCheckCalendarEvent,
                notificationPermissionGranted = notificationPermissionGranted,
                onRequestNotificationPermission = onRequestNotificationPermission,
                onToggleCalendarNotification = onToggleCalendarNotification,
                onTestCalendarNotification = onTestCalendarNotification
            )
        }
    }
}

@Composable
private fun AiAnalysisTab(
    state: DompetKuUiState,
    chatMessages: List<AiChatMessage>,
    aiLoading: Boolean,
    onAskAi: (String) -> Unit,
    onClearChat: () -> Unit
) {
    val wealth = DompetKuThemeExtras.wealth
    val report = state.healthReport
    var question by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 84.dp)
    ) {
        // Friendly honest offline status banner
        if (!state.isCloudAiConnected) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Asisten Pintar 100% OFFLINE — bekerja langsung di HP tanpa internet dan tanpa mengirim data Anda ke mana pun. Sudah mendukung 16 topik keuangan & hitung cepat Rupiah!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }

        // Health Score Gauge + 5 Pillars
        item {
            SectionCard {
                SectionHeader("Skor Kesehatan Finansial", "Evaluasi 5 pilar pembangun kekayaan")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    HealthScoreGauge(score = report.totalScore, grade = report.grade, size = 122.dp)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        report.pillars.forEach { pillar ->
                            val c = when {
                                pillar.score >= 80 -> wealth.income
                                pillar.score >= 60 -> wealth.gold
                                else -> wealth.expense
                            }
                            Column {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(pillar.title, style = MaterialTheme.typography.labelSmall)
                                    Text(pillar.detail, style = MaterialTheme.typography.labelSmall, color = c, fontWeight = FontWeight.Bold)
                                }
                                LinearProgressIndicator(
                                    progress = { pillar.score / 100f },
                                    color = c,
                                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(99.dp))
                                )
                            }
                        }
                    }
                }
            }
        }

        // Actionable Insights
        item {
            SectionCard {
                SectionHeader("Insight & Rekomendasi")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    report.insights.forEach { insight ->
                        val (bg, tint, icon) = when (insight.severity) {
                            InsightSeverity.GOOD -> Triple(wealth.income.copy(alpha = 0.1f), wealth.income, Icons.Rounded.CheckCircle)
                            InsightSeverity.WARN -> Triple(wealth.warning.copy(alpha = 0.12f), wealth.warning, Icons.Rounded.WarningAmber)
                            InsightSeverity.BAD -> Triple(wealth.expense.copy(alpha = 0.1f), wealth.expense, Icons.Rounded.ErrorOutline)
                            InsightSeverity.INFO -> Triple(wealth.info.copy(alpha = 0.1f), wealth.info, Icons.Rounded.Lightbulb)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(bg)
                                .padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(insight.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Text(insight.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // Ask Coach Chat Card
        item {
            SectionCard {
                SectionHeader(
                    title = "Asisten Keuangan Offline",
                    subtitle = "16 topik lengkap • bahasa mudah dipahami",
                    trailing = {
                        IconButton(onClick = onClearChat) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteSweep,
                                contentDescription = "Hapus riwayat chat",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val prompts = listOf(
                        "Cek skor lengkap",
                        "Bagi gaji 50/30/20",
                        "Boleh beli 500rb?",
                        "Gimana cara hemat?",
                        "Rencana 30 hari",
                        "Strategi lunasi utang",
                        "Status dana darurat",
                        "Cek target tabungan",
                        "Analisis tren 6 bln",
                        "Cek zakat maal",
                        "Cek progres FIRE",
                        "Tips investasi",
                        "Menu bantuan"
                    )
                    items(prompts) { p ->
                        AssistChip(onClick = { onAskAi(p) }, label = { Text(p) })
                    }
                }
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    chatMessages.takeLast(8).forEach { msg ->
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = if (msg.isUser) Alignment.CenterEnd else Alignment.CenterStart
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (msg.isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.fillMaxWidth(if (msg.isUser) 0.8f else 0.94f)
                            ) {
                                Text(
                                    text = msg.text.replace("**", ""),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (msg.isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
                if (aiLoading) {
                    Spacer(Modifier.height(8.dp))
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = question,
                        onValueChange = { question = it },
                        placeholder = { Text("Mis: bagi gaji 6jt / boleh beli 300rb?") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (question.isNotBlank()) {
                                onAskAi(question)
                                question = ""
                            }
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Kirim pertanyaan", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportsTab(
    state: DompetKuUiState,
    onExportCsv: () -> Unit,
    onExportJson: () -> Unit
) {
    val wealth = DompetKuThemeExtras.wealth
    val masked = state.settings.privacyMode
    var selectedMonth by remember { mutableStateOf(state.availableMonths.firstOrNull() ?: Formatters.monthKey()) }

    val monthTxs = remember(state.transactions, selectedMonth) {
        state.transactions.filter { Formatters.monthKey(it.dateEpochMillis) == selectedMonth && it.type != TransactionType.TRANSFER }
    }
    val inc = monthTxs.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
    val exp = monthTxs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
    val byCat = monthTxs.filter { it.type == TransactionType.EXPENSE }
        .groupBy { it.category }
        .mapValues { (_, list) -> list.sumOf { it.amount } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 84.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.availableMonths) { mk ->
                    FilterChip(
                        selected = selectedMonth == mk,
                        onClick = { selectedMonth = mk },
                        label = { Text(Formatters.monthLabel(mk)) }
                    )
                }
            }
        }
        item {
            SectionCard {
                SectionHeader("Ringkasan ${Formatters.monthLabel(selectedMonth)}")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Pemasukan", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(Formatters.rupiahCompact(inc, masked), style = MaterialTheme.typography.titleMedium, color = wealth.income, fontWeight = FontWeight.Bold)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Pengeluaran", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(Formatters.rupiahCompact(exp, masked), style = MaterialTheme.typography.titleMedium, color = wealth.expense, fontWeight = FontWeight.Bold)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Selisih", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        val diff = inc - exp
                        Text(Formatters.rupiahCompact(diff, masked), style = MaterialTheme.typography.titleMedium, color = if (diff >= 0) wealth.income else wealth.expense, fontWeight = FontWeight.Bold)
                    }
                }
                if (byCat.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    DonutBreakdownChart(data = byCat, centerLabel = "Total", masked = masked)
                }
            }
        }
        item {
            SectionCard {
                SectionHeader("Ekspor & Backup Lokal", "Disimpan aman via pemilih file Android (tanpa izin memori)")
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    FilledTonalButton(onClick = onExportCsv, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Ekspor CSV")
                    }
                    OutlinedButton(onClick = onExportJson, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Backup JSON")
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsTab(
    state: DompetKuUiState,
    onEditName: () -> Unit,
    onSetTheme: (ThemeMode) -> Unit,
    onTogglePrivacy: () -> Unit,
    onLoadSampleData: () -> Unit,
    onImportJson: () -> Unit,
    onRequestReset: () -> Unit,
    onOpenThemeStore: () -> Unit,
    onOpenBusiness: () -> Unit,
    calendarPermissionGranted: Boolean,
    onRequestCalendarPermission: () -> Unit,
    onToggleAutoCalendarTheme: (Boolean) -> Unit,
    onCheckCalendarEvent: () -> Unit,
    notificationPermissionGranted: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onToggleCalendarNotification: (Boolean) -> Unit,
    onTestCalendarNotification: () -> Unit
) {
    val wealth = DompetKuThemeExtras.wealth
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 84.dp)
    ) {
        item {
            SectionCard {
                SectionHeader("Pembukuan Usaha (Terpisah)", "Kelola dagangan, untung/rugi, HPP, stok & tempo")
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Storefront, contentDescription = null, tint = wealth.gold)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Buku Kas & Laba Rugi Usaha", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Database terpisah agar tidak bercampur uang pribadi", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    FilledTonalButton(onClick = onOpenBusiness) { Text("Buka") }
                }
            }
        }
        item {
            SectionCard {
                SectionHeader("Ubah Tampilan (${AppTemplates.all.size} Level)", "Aura makin tebal & elegan • Font mengikuti tema")
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Palette, contentDescription = null, tint = wealth.gold)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${wealth.activeTemplate.name} (Lv.${wealth.activeTemplate.level})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${AppTemplates.all.size}/${AppTemplates.all.size} terbuka gratis • Font: ${wealth.activeTemplate.fontProfile.displayLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilledTonalButton(onClick = onOpenThemeStore) {
                        Text("Buka")
                    }
                }
            }
        }
        item {
            SectionCard {
                SectionHeader(
                    title = "Kalender & Tema Event Otomatis",
                    subtitle = "Deteksi hari besar dari kalender HP atau jadwal offline 2025–2030"
                )
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = if (calendarPermissionGranted) wealth.income else wealth.gold
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (calendarPermissionGranted) "Izin Kalender: Aktif" else "Izin Kalender: Belum diizinkan",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (calendarPermissionGranted) {
                                "Hanya baca event hari ini untuk rekomendasi tema."
                            } else {
                                "Tetap bekerja via jadwal hari besar bawaan (offline)."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    FilledTonalButton(
                        onClick = if (calendarPermissionGranted) onCheckCalendarEvent else onRequestCalendarPermission,
                        modifier = Modifier.testTag("calendar_permission_button")
                    ) {
                        Text(if (calendarPermissionGranted) "Cek Event" else "Izinkan")
                    }
                }
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 10.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Rekomendasi otomatis saat hari besar",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Pasang otomatis 1x saat hari raya, tetap bebas diganti kapan saja.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = state.settings.autoCalendarThemeEnabled,
                        onCheckedChange = onToggleAutoCalendarTheme,
                        modifier = Modifier.testTag("auto_calendar_theme_switch")
                    )
                }
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 10.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = if (notificationPermissionGranted) wealth.income else wealth.gold
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Notifikasi setelah 1 hari acara",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Muncul setelah 1 hari peringatan kalender & hilang otomatis setelah 1 hari.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = state.settings.calendarNotificationEnabled,
                        onCheckedChange = onToggleCalendarNotification,
                        modifier = Modifier.testTag("calendar_notification_switch")
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!notificationPermissionGranted) {
                        FilledTonalButton(
                            onClick = onRequestNotificationPermission,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("notification_permission_button")
                        ) {
                            Text("Izinkan Notif", maxLines = 1)
                        }
                    }
                    OutlinedButton(
                        onClick = onTestCalendarNotification,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("test_calendar_notification_button")
                    ) {
                        Text("Tes Notifikasi", maxLines = 1)
                    }
                }
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CalendarEventDetector.allSupportedThemesSummary()) { (eventName, tplId) ->
                        val tpl = AppTemplates.byId(tplId)
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Text(
                                text = "$eventName • Lv.${tpl.level}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }
        item {
            SectionCard {
                SectionHeader("Preferensi")
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Nama Pengguna", style = MaterialTheme.typography.titleSmall)
                        Text(state.settings.userName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    FilledTonalButton(onClick = onEditName) { Text("Ubah") }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Visibility, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Mode Privasi Saldo", style = MaterialTheme.typography.titleSmall)
                        Text("Sembunyikan nominal uang di layar", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = state.settings.privacyMode, onCheckedChange = { onTogglePrivacy() })
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Text("Tema Tampilan", style = MaterialTheme.typography.titleSmall)
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        ThemeMode.SYSTEM to "Sistem",
                        ThemeMode.LIGHT to "Terang",
                        ThemeMode.DARK to "Gelap"
                    ).forEach { (mode, label) ->
                        FilterChip(
                            selected = state.settings.themeMode == mode,
                            onClick = { onSetTheme(mode) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }
        item {
            SectionCard {
                SectionHeader("Data & Pemulihan")
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    FilledTonalButton(onClick = onImportJson, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Import JSON")
                    }
                    OutlinedButton(onClick = onLoadSampleData, modifier = Modifier.weight(1f)) {
                        Text("Data Contoh")
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onRequestReset,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Reset Semua Data")
                }
            }
        }
        item {
            SectionCard {
                SectionHeader("7 Prinsip Menuju Kaya")
                val principles = listOf(
                    "Bayar diri sendiri dulu: auto-invest minimal 20% saat gajian.",
                    "Bangun dana darurat 6–12 bulan sebelum mengambil risiko besar.",
                    "Hidup di bawah kemampuan & jauhi jebakan inflasi gaya hidup.",
                    "Lunasi utang konsumtif berbunga tinggi dengan strategi Avalanche.",
                    "Beli aset produktif yang menghasilkan arus kas (dividen, kupon, bisnis).",
                    "Tingkatkan penghasilan aktif (skill & side hustle), bukan hanya menghemat.",
                    "Catat setiap rupiah — apa yang diukur akan bertumbuh."
                )
                principles.forEachIndexed { i, p ->
                    Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
                        Text("${i + 1}.", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.width(22.dp))
                        Text(p, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        item {
            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "DompetKu • Aplikasi oleh by.wahyu",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Edisi v9.0 • 21 Tema Gratis + 7 Event Eksklusif",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    ByWahyuBadge()
                }
            }
        }
    }
}
