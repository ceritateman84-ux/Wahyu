package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.DompetKuDatabase
import com.example.data.model.AssetEntity
import com.example.data.model.BudgetEntity
import com.example.data.model.ChallengeEntity
import com.example.data.model.DebtEntity
import com.example.data.model.RecurringRuleEntity
import com.example.data.model.SavingsGoalEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.WalletEntity
import com.example.data.prefs.UserPreferences
import com.example.data.prefs.UserSettings
import com.example.data.repo.AiRepository
import com.example.data.repo.FinanceRepository
import com.example.data.repo.LocalRuleBasedAiRepository
import com.example.ui.theme.ThemeMode
import com.example.util.Formatters
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AiChatMessage(
    val id: Long = System.nanoTime(),
    val isUser: Boolean,
    val text: String
)

data class DompetKuUiState(
    val settings: UserSettings = UserSettings(),
    val wallets: List<WalletEntity> = emptyList(),
    val transactions: List<TransactionEntity> = emptyList(),
    val recurringRules: List<RecurringRuleEntity> = emptyList(),
    val goals: List<SavingsGoalEntity> = emptyList(),
    val budgets: List<BudgetEntity> = emptyList(),
    val assets: List<AssetEntity> = emptyList(),
    val debts: List<DebtEntity> = emptyList(),
    val challenges: List<ChallengeEntity> = emptyList(),
    val snapshot: WealthSnapshot = WealthAnalytics.buildSnapshot(emptyList(), emptyList(), emptyList(), emptyList(), emptyList()),
    val healthReport: FinancialHealthReport = WealthAnalytics.evaluateHealth(
        WealthAnalytics.buildSnapshot(emptyList(), emptyList(), emptyList(), emptyList(), emptyList()),
        emptyList()
    ),
    val availableMonths: List<String> = listOf(Formatters.monthKey()),
    val isCloudAiConnected: Boolean = false,
    val isInitialized: Boolean = false
)

class DompetKuViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val db = DompetKuDatabase.getInstance(application)
    private val repo = FinanceRepository(db)
    private val prefs = UserPreferences(application)
    private val aiRepo: AiRepository = LocalRuleBasedAiRepository()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages = _messages.asSharedFlow()

    private val _chatMessages = MutableStateFlow(
        listOf(
            AiChatMessage(
                isUser = false,
                text = "[Asisten Pintar Offline • DompetKu by.wahyu]\n\n" +
                    "Halo! Saya asisten keuangan offline yang siap membantu dengan bahasa sederhana — tanpa internet!\n\n" +
                    "Contoh yang bisa Anda ketik:\n" +
                    "• \"Cek skor lengkap\"\n" +
                    "• \"Bagi gaji 6jt\"\n" +
                    "• \"Boleh beli 500rb?\"\n" +
                    "• \"Rencana 30 hari\"\n" +
                    "• \"Strategi lunasi utang\""
            )
        )
    )
    val chatMessages: StateFlow<List<AiChatMessage>> = _chatMessages.asStateFlow()

    private val _aiLoading = MutableStateFlow(false)
    val aiLoading: StateFlow<Boolean> = _aiLoading.asStateFlow()

    private val _debtStrategy = MutableStateFlow("avalanche")
    val debtStrategy: StateFlow<String> = _debtStrategy.asStateFlow()

    private val coreDataFlow = combine(
        repo.wallets,
        repo.transactions,
        repo.goals,
        repo.assets,
        repo.debts
    ) { wallets, txs, goals, assets, debts ->
        CoreBundle(wallets, txs, goals, assets, debts)
    }

    private val extraDataFlow = combine(
        repo.budgets,
        repo.recurringRules,
        repo.challenges,
        prefs.settingsFlow
    ) { budgets, rules, challenges, settings ->
        ExtraBundle(budgets, rules, challenges, settings)
    }

    val uiState: StateFlow<DompetKuUiState> = combine(coreDataFlow, extraDataFlow) { core, extra ->
        val snapshot = WealthAnalytics.buildSnapshot(
            wallets = core.wallets,
            transactions = core.txs,
            goals = core.goals,
            assets = core.assets,
            debts = core.debts
        )
        val health = WealthAnalytics.evaluateHealth(snapshot, extra.budgets)
        val months = (core.txs.map { Formatters.monthKey(it.dateEpochMillis) } + Formatters.monthKey())
            .distinct()
            .sortedDescending()

        DompetKuUiState(
            settings = extra.settings,
            wallets = core.wallets,
            transactions = core.txs,
            recurringRules = extra.rules,
            goals = core.goals,
            budgets = extra.budgets,
            assets = core.assets,
            debts = core.debts,
            challenges = extra.challenges,
            snapshot = snapshot,
            healthReport = health,
            availableMonths = months,
            isCloudAiConnected = aiRepo.isCloudAiConnected,
            isInitialized = true
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DompetKuUiState()
    )

    init {
        viewModelScope.launch {
            repo.ensureDefaultData()
            val posted = repo.processDueRecurringRules()
            if (posted > 0) {
                _messages.tryEmit("$posted transaksi berulang berhasil dicatat otomatis.")
            }
        }
    }

    // Settings
    fun updateUserName(name: String) = viewModelScope.launch {
        prefs.setUserName(name)
        _messages.tryEmit("Nama diperbarui!")
    }

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch {
        prefs.setThemeMode(mode)
    }

    fun togglePrivacyMode() = viewModelScope.launch {
        prefs.setPrivacyMode(!uiState.value.settings.privacyMode)
    }

    fun updateGoldPrice(price: Long) = viewModelScope.launch {
        prefs.setGoldPricePerGram(price)
        _messages.tryEmit("Harga emas acuan nisab diperbarui.")
    }

    fun setDebtStrategy(strategy: String) {
        _debtStrategy.value = strategy
    }

    // 28-Level Templates (semua terbuka gratis otomatis, pilihan tersimpan aman saat Reset Semua Data)
    private val _todayCalendarEvent = MutableStateFlow<com.example.util.DetectedCalendarEvent?>(null)
    val todayCalendarEvent: StateFlow<com.example.util.DetectedCalendarEvent?> = _todayCalendarEvent.asStateFlow()

    fun selectTemplate(templateId: String) = viewModelScope.launch {
        val tpl = com.example.ui.theme.AppTemplates.byId(templateId)
        val todayEvt = _todayCalendarEvent.value
        if (tpl.isExclusiveCalendarEvent && todayEvt?.templateId != tpl.id) {
            _messages.tryEmit("Tema eksklusif '${tpl.name}' terkunci. Terbuka otomatis 1 hari saat ${tpl.calendarEventLabel}.")
            return@launch
        }
        prefs.setActiveTemplate(templateId)
        _messages.tryEmit(
            if (tpl.isExclusiveCalendarEvent) "Tema eksklusif '${tpl.name}' aktif untuk peringatan hari ini!"
            else "Tampilan '${tpl.name}' (Lv.${tpl.level}) aktif!"
        )
    }

    fun setAutoCalendarThemeEnabled(enabled: Boolean) = viewModelScope.launch {
        prefs.setAutoCalendarThemeEnabled(enabled)
        _messages.tryEmit(
            if (enabled) "Rekomendasi tema event kalender diaktifkan."
            else "Rekomendasi tema event otomatis dimatikan."
        )
        if (enabled) checkAndApplyTodayCalendarEvent(forceApply = false)
    }

    fun setCalendarNotificationEnabled(enabled: Boolean) = viewModelScope.launch {
        val appContext = getApplication<Application>()
        prefs.setCalendarNotificationEnabled(enabled)
        if (!enabled) {
            com.example.util.CalendarNotificationHelper.cancelShowAlarm(appContext)
            com.example.util.CalendarNotificationHelper.cancelAfterEventNotification(appContext)
            prefs.dismissPostEventNotification(markHandledKey = null)
            _messages.tryEmit("Notifikasi acara kalender dimatikan.")
        } else {
            _messages.tryEmit("Notifikasi aktif: muncul setelah 1 hari acara & hilang otomatis dalam 1 hari.")
            checkAndApplyTodayCalendarEvent(forceApply = false)
        }
    }

    fun testAfterEventNotification() = viewModelScope.launch {
        val appContext = getApplication<Application>()
        val settings = prefs.settingsFlow.first()
        val now = System.currentTimeMillis()
        val expiresAt = now + com.example.util.CalendarNotificationHelper.ONE_DAY_MILLIS
        val title = _todayCalendarEvent.value?.title
            ?: settings.trackedEventTitle.ifBlank { "Acara Kalender" }
        val testKey = "preview_${now / 60_000L}"
        prefs.markPostEventNotificationShown(
            eventKey = testKey,
            eventTitle = title,
            shownAtMillis = now,
            expiresAtMillis = expiresAt
        )
        val shown = com.example.util.CalendarNotificationHelper.showAfterEventNotification(
            context = appContext,
            eventKey = testKey,
            eventTitle = title,
            preEventTemplateId = settings.preEventTemplateId,
            expiresAtMillis = expiresAt
        )
        _messages.tryEmit(
            if (shown) "Notifikasi uji dikirim! Otomatis hilang setelah 1 hari."
            else "Pengingat tampil di Beranda (izinkan notifikasi agar muncul di bar atas). Otomatis hilang 1 hari."
        )
    }

    fun restorePreEventThemeFromNotice() = viewModelScope.launch {
        val appContext = getApplication<Application>()
        val settings = prefs.settingsFlow.first()
        val preName = settings.preEventTemplateId
            .takeIf { it in com.example.ui.theme.AppTemplates.allIds }
            ?.let { com.example.ui.theme.AppTemplates.byId(it).name }
        com.example.util.CalendarNotificationHelper.cancelAfterEventNotification(appContext)
        prefs.restorePreEventTemplateAndDismiss()
        _messages.tryEmit(
            if (preName != null) "Kembali ke tema awal '$preName'."
            else "Pengingat kalender ditutup."
        )
    }

    fun dismissPostEventNotice() = viewModelScope.launch {
        val appContext = getApplication<Application>()
        com.example.util.CalendarNotificationHelper.cancelAfterEventNotification(appContext)
        prefs.dismissPostEventNotification()
        _messages.tryEmit("Notifikasi kalender ditutup.")
    }

    fun checkAndApplyTodayCalendarEvent(forceApply: Boolean = false) = viewModelScope.launch {
        val appContext = getApplication<Application>()
        val now = System.currentTimeMillis()
        var currentSettings = prefs.settingsFlow.first()

        // 1. Hapus otomatis notifikasi pasca-acara jika sudah tampil selama 1 hari (24 jam),
        //    atau sinkronkan ulang (mis. setelah izin notifikasi baru saja diberikan).
        if (currentSettings.postEventNotifEventKey.isNotBlank()) {
            if (now >= currentSettings.postEventNotifExpiresAtMillis) {
                com.example.util.CalendarNotificationHelper.cancelAfterEventNotification(appContext)
                prefs.dismissPostEventNotification(markHandledKey = currentSettings.postEventNotifEventKey)
                currentSettings = prefs.settingsFlow.first()
            } else if (currentSettings.calendarNotificationEnabled) {
                com.example.util.CalendarNotificationHelper.showAfterEventNotification(
                    context = appContext,
                    eventKey = currentSettings.postEventNotifEventKey,
                    eventTitle = currentSettings.postEventNotifTitle.ifBlank { "Acara Kalender" },
                    preEventTemplateId = currentSettings.preEventTemplateId,
                    expiresAtMillis = currentSettings.postEventNotifExpiresAtMillis
                )
            }
        }

        // 2. Jika acara kalender sebelumnya sudah diperingati selama 1 hari, tampilkan notifikasi kalender
        if (currentSettings.calendarNotificationEnabled &&
            currentSettings.trackedEventKey.isNotBlank() &&
            currentSettings.trackedEventStartMillis > 0L &&
            currentSettings.handledAfterEventKey != currentSettings.trackedEventKey &&
            currentSettings.postEventNotifEventKey != currentSettings.trackedEventKey
        ) {
            val triggerAt = currentSettings.trackedEventStartMillis +
                com.example.util.CalendarNotificationHelper.ONE_DAY_MILLIS
            if (now >= triggerAt) {
                val expiresAt = now + com.example.util.CalendarNotificationHelper.ONE_DAY_MILLIS
                prefs.markPostEventNotificationShown(
                    eventKey = currentSettings.trackedEventKey,
                    eventTitle = currentSettings.trackedEventTitle.ifBlank { "Acara Kalender" },
                    shownAtMillis = now,
                    expiresAtMillis = expiresAt
                )
                com.example.util.CalendarNotificationHelper.showAfterEventNotification(
                    context = appContext,
                    eventKey = currentSettings.trackedEventKey,
                    eventTitle = currentSettings.trackedEventTitle.ifBlank { "Acara Kalender" },
                    preEventTemplateId = currentSettings.preEventTemplateId,
                    expiresAtMillis = expiresAt
                )
                currentSettings = prefs.settingsFlow.first()
            } else {
                com.example.util.CalendarNotificationHelper.scheduleShowAlarm(
                    context = appContext,
                    eventKey = currentSettings.trackedEventKey,
                    eventTitle = currentSettings.trackedEventTitle.ifBlank { "Acara Kalender" },
                    preEventTemplateId = currentSettings.preEventTemplateId,
                    triggerAtMillis = triggerAt
                )
            }
        }

        // 3. Deteksi acara hari ini dari Kalender HP / jadwal offline
        val detected = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            com.example.util.CalendarEventDetector.detectTodayEvent(appContext)
        }
        _todayCalendarEvent.value = detected

        // 3b. Kunci & kembalikan otomatis jika sedang memakai tema acara kalender yang harinya SUDAH berakhir!
        val activeTemplateNow = com.example.ui.theme.AppTemplates.byId(currentSettings.activeTemplateId)
        if (activeTemplateNow.isExclusiveCalendarEvent && detected?.templateId != activeTemplateNow.id) {
            val safeFallbackId = currentSettings.preEventTemplateId
                .takeIf {
                    it in com.example.ui.theme.AppTemplates.allIds &&
                        !com.example.ui.theme.AppTemplates.byId(it).isExclusiveCalendarEvent
                }
                ?: com.example.ui.theme.AppTemplates.DEFAULT_ID
            prefs.revertExpiredEventTheme(safeFallbackId)
            val fallbackName = com.example.ui.theme.AppTemplates.byId(safeFallbackId).name
            _messages.tryEmit("Peringatan '${activeTemplateNow.name}' telah berakhir. Tema eksklusif dikunci kembali & tampilan beralih ke '$fallbackName'.")
        }

        if (detected != null) {
            val refreshedBeforeApply = prefs.settingsFlow.first()
            val shouldAutoApply = forceApply || (
                refreshedBeforeApply.autoCalendarThemeEnabled &&
                    refreshedBeforeApply.lastAutoAppliedEventKey != detected.eventKey
                )
            if (shouldAutoApply) {
                prefs.applyAutoEventTemplate(
                    eventKey = detected.eventKey,
                    eventTitle = detected.title,
                    templateId = detected.templateId,
                    startMillis = now
                )
                _messages.tryEmit("${detected.greeting} Tema eksklusif '${detected.template.name}' terbuka otomatis 1 hari!")
            } else if (refreshedBeforeApply.trackedEventKey != detected.eventKey) {
                prefs.recordTrackedCalendarEvent(
                    eventKey = detected.eventKey,
                    eventTitle = detected.title,
                    templateId = detected.templateId,
                    startMillis = now
                )
            }

            // Jadwalkan notifikasi setelah 1 hari memperingati acara (tanpa menggeser waktu mulai asli)
            val refreshed = prefs.settingsFlow.first()
            if (refreshed.calendarNotificationEnabled &&
                refreshed.trackedEventKey == detected.eventKey &&
                refreshed.handledAfterEventKey != detected.eventKey &&
                refreshed.postEventNotifEventKey != detected.eventKey
            ) {
                val startMs = refreshed.trackedEventStartMillis.takeIf { it > 0L } ?: now
                com.example.util.CalendarNotificationHelper.scheduleShowAlarm(
                    context = appContext,
                    eventKey = detected.eventKey,
                    eventTitle = detected.title,
                    preEventTemplateId = refreshed.preEventTemplateId,
                    triggerAtMillis = startMs + com.example.util.CalendarNotificationHelper.ONE_DAY_MILLIS
                )
            }
        }
    }

    // Wallets
    fun saveWallet(wallet: WalletEntity) = viewModelScope.launch {
        repo.saveWallet(wallet)
        _messages.tryEmit("Kantong '${wallet.name}' disimpan.")
    }

    fun deleteWallet(wallet: WalletEntity) = viewModelScope.launch {
        repo.deleteWallet(wallet)
        _messages.tryEmit("Kantong '${wallet.name}' dihapus.")
    }

    // Transactions
    fun addTransaction(
        type: String,
        amount: Long,
        category: String,
        walletId: Long,
        toWalletId: Long? = null,
        dateEpochMillis: Long,
        note: String,
        recurringFreq: String? = null
    ) = viewModelScope.launch {
        repo.addTransaction(type, amount, category, walletId, toWalletId, dateEpochMillis, note, recurringFreq)
        _messages.tryEmit(
            when {
                type == "transfer" -> "Transfer berhasil dicatat!"
                recurringFreq != null -> "Transaksi & jadwal berulang disimpan!"
                else -> "Transaksi disimpan!"
            }
        )
    }

    fun updateTransaction(tx: TransactionEntity) = viewModelScope.launch {
        repo.updateTransaction(tx)
        _messages.tryEmit("Transaksi diperbarui.")
    }

    fun deleteTransaction(tx: TransactionEntity) = viewModelScope.launch {
        repo.deleteTransaction(tx)
        _messages.tryEmit("Transaksi dihapus & saldo disesuaikan.")
    }

    fun toggleRecurringRule(rule: RecurringRuleEntity) = viewModelScope.launch {
        repo.toggleRecurringRule(rule)
    }

    fun deleteRecurringRule(rule: RecurringRuleEntity) = viewModelScope.launch {
        repo.deleteRecurringRule(rule)
        _messages.tryEmit("Jadwal berulang dihapus.")
    }

    // Goals
    fun saveGoal(goal: SavingsGoalEntity) = viewModelScope.launch {
        repo.saveGoal(goal)
        _messages.tryEmit("Goal '${goal.name}' disimpan.")
    }

    fun adjustGoalSaved(goal: SavingsGoalEntity, delta: Long, linkedWalletId: Long? = null) = viewModelScope.launch {
        repo.adjustGoalSaved(goal, delta, linkedWalletId)
        _messages.tryEmit(if (delta >= 0) "Setoran ke '${goal.name}' berhasil!" else "Penarikan dari '${goal.name}' berhasil.")
    }

    fun deleteGoal(goal: SavingsGoalEntity) = viewModelScope.launch {
        repo.deleteGoal(goal)
        _messages.tryEmit("Goal dihapus.")
    }

    // Budgets
    fun saveBudget(category: String, limit: Long) = viewModelScope.launch {
        repo.saveBudget(category, limit)
        _messages.tryEmit("Anggaran '$category' disimpan.")
    }

    fun deleteBudget(category: String) = viewModelScope.launch {
        repo.deleteBudget(category)
        _messages.tryEmit("Anggaran '$category' dihapus.")
    }

    // Assets
    fun saveAsset(asset: AssetEntity) = viewModelScope.launch {
        repo.saveAsset(asset)
        _messages.tryEmit("Aset '${asset.name}' disimpan.")
    }

    fun deleteAsset(asset: AssetEntity) = viewModelScope.launch {
        repo.deleteAsset(asset)
        _messages.tryEmit("Aset dihapus.")
    }

    // Debts
    fun saveDebt(debt: DebtEntity) = viewModelScope.launch {
        repo.saveDebt(debt)
        _messages.tryEmit("Utang '${debt.name}' disimpan.")
    }

    fun payDebt(debt: DebtEntity, amount: Long, walletId: Long?) = viewModelScope.launch {
        repo.payDebt(debt, amount, walletId)
        _messages.tryEmit("Pembayaran '${debt.name}' dicatat!")
    }

    fun deleteDebt(debt: DebtEntity) = viewModelScope.launch {
        repo.deleteDebt(debt)
        _messages.tryEmit("Data utang dihapus.")
    }

    // Challenges
    fun saveChallenge(challenge: ChallengeEntity) = viewModelScope.launch {
        repo.saveChallenge(challenge)
        _messages.tryEmit("Tantangan '${challenge.title}' ditambahkan!")
    }

    fun checkInChallenge(challenge: ChallengeEntity) = viewModelScope.launch {
        val checked = repo.checkInChallenge(challenge)
        if (checked) {
            _messages.tryEmit("Check-in berhasil! Pertahankan streak Anda 🔥")
        } else {
            _messages.tryEmit("Anda sudah check-in hari ini.")
        }
    }

    fun deleteChallenge(challenge: ChallengeEntity) = viewModelScope.launch {
        repo.deleteChallenge(challenge)
        _messages.tryEmit("Tantangan dihapus.")
    }

    // AI Coach (100% Offline, bahasa Indonesia mudah dipahami)
    fun askAiCoach(question: String) {
        val q = question.trim()
        if (q.isEmpty()) return
        viewModelScope.launch {
            _chatMessages.value = _chatMessages.value + AiChatMessage(isUser = true, text = q)
            _aiLoading.value = true
            val current = uiState.value
            val reply = aiRepo.askCoach(
                question = q,
                snapshot = current.snapshot,
                healthReport = current.healthReport,
                goals = current.goals,
                goldPricePerGram = current.settings.goldPricePerGram
            )
            _chatMessages.value = _chatMessages.value + AiChatMessage(isUser = false, text = reply)
            _aiLoading.value = false
        }
    }

    fun clearAiChat() {
        _chatMessages.value = listOf(
            AiChatMessage(
                isUser = false,
                text = "[Asisten Pintar Offline • DompetKu by.wahyu]\n\n" +
                    "Riwayat chat dibersihkan. Yuk tanya lagi soal keuangan Anda — misalnya \"cek skor lengkap\", \"bagi gaji 5jt\", atau \"boleh beli 300rb?\""
            )
        )
        _messages.tryEmit("Riwayat chat asisten dibersihkan.")
    }

    // Sample & Backup & Export
    fun loadSampleData() = viewModelScope.launch {
        repo.loadSampleWealthData()
        _messages.tryEmit("Data contoh berhasil dimuat!")
    }

    fun resetAllData() = viewModelScope.launch {
        repo.resetAllData()
        _messages.tryEmit("Data keuangan direset. Koleksi tampilan Anda tetap tersimpan!")
    }

    suspend fun getExportCsv(): String = repo.exportTransactionsCsv()
    suspend fun getBackupJson(): String = repo.exportBackupJson()

    fun restoreFromJson(json: String) = viewModelScope.launch {
        val result = repo.importBackupJson(json)
        result.onSuccess { _messages.tryEmit(it) }
            .onFailure { _messages.tryEmit("Gagal memulihkan backup: file JSON tidak valid.") }
    }

    fun notifyMessage(msg: String) {
        _messages.tryEmit(msg)
    }

    private data class CoreBundle(
        val wallets: List<WalletEntity>,
        val txs: List<TransactionEntity>,
        val goals: List<SavingsGoalEntity>,
        val assets: List<AssetEntity>,
        val debts: List<DebtEntity>
    )

    private data class ExtraBundle(
        val budgets: List<BudgetEntity>,
        val rules: List<RecurringRuleEntity>,
        val challenges: List<ChallengeEntity>,
        val settings: UserSettings
    )
}
