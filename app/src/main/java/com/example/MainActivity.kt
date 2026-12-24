package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.business.BusinessProductEntity
import com.example.data.business.BusinessTxType
import com.example.data.model.AssetEntity
import com.example.data.model.DebtEntity
import com.example.data.model.SavingsGoalEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.WalletEntity
import com.example.ui.components.ThemeAmbientBackground
import com.example.ui.dialogs.AssetFormSheet
import com.example.ui.dialogs.BudgetDialog
import com.example.ui.dialogs.BusinessProductSheet
import com.example.ui.dialogs.BusinessProfileDialog
import com.example.ui.dialogs.BusinessTransactionSheet
import com.example.ui.dialogs.ChallengeDialog
import com.example.ui.dialogs.ConfirmBusinessResetDialog
import com.example.ui.dialogs.ConfirmResetDialog
import com.example.ui.dialogs.DebtFormSheet
import com.example.ui.dialogs.EditNameDialog
import com.example.ui.dialogs.GoalAdjustDialog
import com.example.ui.dialogs.GoalFormSheet
import com.example.ui.dialogs.PayDebtDialog
import com.example.ui.dialogs.TransactionFormSheet
import com.example.ui.dialogs.WalletFormSheet
import com.example.ui.screens.BusinessScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.MoneyScreen
import com.example.ui.screens.PlanScreen
import com.example.ui.screens.ThemeStoreScreen
import com.example.ui.screens.WealthScreen
import com.example.ui.theme.AppTemplates
import com.example.ui.theme.DompetKuTheme
import com.example.ui.theme.ThemeMode
import com.example.util.CalendarEventDetector
import com.example.util.CalendarNotificationHelper
import com.example.viewmodel.BusinessViewModel
import com.example.viewmodel.DompetKuViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class AppTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    DASHBOARD("Beranda", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard, "nav_dashboard"),
    MONEY("Uang", Icons.Rounded.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "nav_money"),
    WEALTH("Kekayaan", Icons.Rounded.Savings, Icons.Outlined.Savings, "nav_wealth"),
    PLAN("Rencana", Icons.Rounded.EventNote, Icons.Outlined.EventNote, "nav_plan"),
    INSIGHTS("Analisa", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_insights")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DompetKuApp()
        }
    }
}

@Composable
private fun DompetKuApp(
    vm: DompetKuViewModel = viewModel(),
    businessVm: BusinessViewModel = viewModel()
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val businessState by businessVm.uiState.collectAsStateWithLifecycle()
    val chatMessages by vm.chatMessages.collectAsStateWithLifecycle()
    val aiLoading by vm.aiLoading.collectAsStateWithLifecycle()
    val debtStrategy by vm.debtStrategy.collectAsStateWithLifecycle()
    val todayCalendarEvent by vm.todayCalendarEvent.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var calendarPermissionGranted by remember {
        mutableStateOf(CalendarEventDetector.hasCalendarPermission(context))
    }
    var showCalendarRationale by remember {
        mutableStateOf(!calendarPermissionGranted)
    }
    val calendarPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        calendarPermissionGranted = granted
        showCalendarRationale = false
        if (granted) {
            vm.checkAndApplyTodayCalendarEvent(forceApply = false)
            vm.notifyMessage("Izin kalender aktif! Hari besar akan otomatis direkomendasikan.")
        } else {
            vm.notifyMessage("Izin kalender dilewati. Jadwal hari besar offline tetap aktif.")
        }
    }

    var notificationPermissionGranted by remember {
        mutableStateOf(CalendarNotificationHelper.hasNotificationPermission(context))
    }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationPermissionGranted = granted
        if (granted) {
            vm.notifyMessage("Izin notifikasi aktif! Notifikasi kalender muncul setelah 1 hari acara & hilang otomatis dalam 1 hari.")
            vm.checkAndApplyTodayCalendarEvent(forceApply = false)
        } else {
            vm.notifyMessage("Izin notifikasi dilewati. Pengingat tetap tampil di Beranda selama 1 hari.")
        }
    }

    val activeTemplate = remember(state.settings.activeTemplateId) {
        AppTemplates.byId(state.settings.activeTemplateId)
    }

    LaunchedEffect(Unit) {
        vm.checkAndApplyTodayCalendarEvent(forceApply = false)
    }
    LaunchedEffect(Unit) {
        vm.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }
    LaunchedEffect(Unit) {
        businessVm.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // SAF Launchers (zero broad storage permissions — Play-policy compliant)
    val csvExportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val csv = vm.getExportCsv()
                runCatching {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { it.write(csv.toByteArray(Charsets.UTF_8)) }
                    }
                }.onSuccess { vm.notifyMessage("CSV transaksi berhasil diekspor!") }
                    .onFailure { vm.notifyMessage("Gagal mengekspor CSV.") }
            }
        }
    }

    val jsonExportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = vm.getBackupJson()
                runCatching {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray(Charsets.UTF_8)) }
                    }
                }.onSuccess { vm.notifyMessage("Backup JSON berhasil disimpan!") }
                    .onFailure { vm.notifyMessage("Gagal menyimpan backup JSON.") }
            }
        }
    }

    val jsonImportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val content = runCatching {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    }
                }.getOrNull()
                if (!content.isNullOrBlank()) {
                    vm.restoreFromJson(content)
                } else {
                    vm.notifyMessage("File backup kosong atau tidak terbaca.")
                }
            }
        }
    }

    val businessCsvExportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val csv = businessVm.getExportCsv()
                runCatching {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { it.write(csv.toByteArray(Charsets.UTF_8)) }
                    }
                }.onSuccess { vm.notifyMessage("Laporan CSV usaha berhasil diekspor!") }
                    .onFailure { vm.notifyMessage("Gagal mengekspor CSV usaha.") }
            }
        }
    }

    var currentTab by remember { mutableStateOf(AppTab.DASHBOARD) }
    var showThemeStore by remember { mutableStateOf(false) }
    var showBusinessMode by remember { mutableStateOf(false) }

    // Back handler exits ThemeStore / BusinessMode first, then returns to dashboard from secondary tabs
    BackHandler(enabled = showThemeStore || showBusinessMode || currentTab != AppTab.DASHBOARD) {
        when {
            showThemeStore -> showThemeStore = false
            showBusinessMode -> showBusinessMode = false
            else -> currentTab = AppTab.DASHBOARD
        }
    }

    // Modal sheet / dialog states
    var showTxSheet by remember { mutableStateOf(false) }
    var editingTx by remember { mutableStateOf<TransactionEntity?>(null) }
    var startTxTransfer by remember { mutableStateOf(false) }

    var showWalletSheet by remember { mutableStateOf(false) }
    var editingWallet by remember { mutableStateOf<WalletEntity?>(null) }

    var showGoalSheet by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<SavingsGoalEntity?>(null) }
    var adjustingGoal by remember { mutableStateOf<Pair<SavingsGoalEntity, Boolean>?>(null) }

    var showAssetSheet by remember { mutableStateOf(false) }
    var editingAsset by remember { mutableStateOf<AssetEntity?>(null) }

    var showDebtSheet by remember { mutableStateOf(false) }
    var editingDebt by remember { mutableStateOf<DebtEntity?>(null) }
    var payingDebt by remember { mutableStateOf<DebtEntity?>(null) }

    var showBudgetDialog by remember { mutableStateOf(false) }
    var showChallengeDialog by remember { mutableStateOf(false) }
    var showEditNameDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }

    // Business modal states (completely isolated from personal mode)
    var showBusinessProfileDialog by remember { mutableStateOf(false) }
    var showBusinessProductSheet by remember { mutableStateOf(false) }
    var editingBusinessProduct by remember { mutableStateOf<BusinessProductEntity?>(null) }
    var showBusinessTxSheet by remember { mutableStateOf(false) }
    var businessTxInitialType by remember { mutableStateOf(BusinessTxType.SALE) }
    var showBusinessResetDialog by remember { mutableStateOf(false) }

    DompetKuTheme(themeMode = state.settings.themeMode, template = activeTemplate) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                floatingActionButton = {
                    if (!showThemeStore && !showBusinessMode && (currentTab == AppTab.DASHBOARD || currentTab == AppTab.MONEY)) {
                        FloatingActionButton(
                            onClick = {
                                editingTx = null
                                startTxTransfer = false
                                showTxSheet = true
                            },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.testTag("fab_add_transaction")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Tambah transaksi")
                        }
                    }
                },
                bottomBar = {
                    if (!useRail && !showThemeStore && !showBusinessMode) {
                        NavigationBar(
                            windowInsets = WindowInsets.navigationBars,
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                            tonalElevation = 0.dp
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            tab.label,
                                            maxLines = 1,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = if (selected) activeTemplate.fontProfile.headlineFamily else activeTemplate.fontProfile.bodyFamily
                                            )
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag(tab.tag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize()) {
                    // Full-app 100% offline ambient effects scaling from Level 1 -> Level 28 (Constellation Celestial)!
                    ThemeAmbientBackground(template = activeTemplate)

                    if (showThemeStore) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            ThemeStoreScreen(
                                activeTemplateId = state.settings.activeTemplateId,
                                todayEvent = todayCalendarEvent,
                                onBack = { showThemeStore = false },
                                onSelectTemplate = { tpl -> vm.selectTemplate(tpl.id) }
                            )
                        }
                    } else if (showBusinessMode) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            BusinessScreen(
                                state = businessState,
                                onBack = { showBusinessMode = false },
                                onSetPeriod = businessVm::setPeriod,
                                onOpenProfile = { showBusinessProfileDialog = true },
                                onAddTransaction = { type ->
                                    businessTxInitialType = type
                                    showBusinessTxSheet = true
                                },
                                onDeleteTransaction = businessVm::deleteTransaction,
                                onMarkPaid = businessVm::markPaid,
                                onAddProduct = {
                                    editingBusinessProduct = null
                                    showBusinessProductSheet = true
                                },
                                onEditProduct = { p ->
                                    editingBusinessProduct = p
                                    showBusinessProductSheet = true
                                },
                                onDeleteProduct = businessVm::deleteProduct,
                                onAdjustStock = businessVm::adjustStock,
                                onLoadSample = businessVm::loadSampleBusiness,
                                onExportCsv = { businessCsvExportLauncher.launch("dompetku_usaha_laporan.csv") },
                                onRequestReset = { showBusinessResetDialog = true }
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            if (useRail) {
                                NavigationRail(
                                    containerColor = Color.Transparent,
                                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                                ) {
                                    AppTab.entries.forEach { tab ->
                                        val selected = currentTab == tab
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = { currentTab = tab },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label
                                                )
                                            },
                                            label = {
                                                Text(
                                                    tab.label,
                                                    maxLines = 1,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = if (selected) activeTemplate.fontProfile.headlineFamily else activeTemplate.fontProfile.bodyFamily
                                                    )
                                                )
                                            },
                                            colors = NavigationRailItemDefaults.colors(
                                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                            ),
                                            modifier = Modifier.testTag(tab.tag)
                                        )
                                    }
                                }
                            }
                            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                                Crossfade(targetState = currentTab, label = "tab_crossfade") { tab ->
                                    when (tab) {
                                        AppTab.DASHBOARD -> DashboardScreen(
                                            state = state,
                                            onTogglePrivacy = vm::togglePrivacyMode,
                                            onToggleTheme = {
                                                val next = if (state.settings.themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
                                                vm.setThemeMode(next)
                                            },
                                            onLoadSampleData = vm::loadSampleData,
                                            onEditTransaction = {
                                                editingTx = it
                                                startTxTransfer = false
                                                showTxSheet = true
                                            },
                                            onNavigateToMoney = { currentTab = AppTab.MONEY },
                                            onNavigateToInsights = { currentTab = AppTab.INSIGHTS },
                                            onNavigateToWealth = { currentTab = AppTab.WEALTH },
                                            onOpenThemeStore = { showThemeStore = true },
                                            onAddTransaction = {
                                                editingTx = null
                                                startTxTransfer = false
                                                showTxSheet = true
                                            },
                                            onTransfer = {
                                                editingTx = null
                                                startTxTransfer = true
                                                showTxSheet = true
                                            },
                                            onOpenBusiness = { showBusinessMode = true },
                                            todayEvent = todayCalendarEvent,
                                            onApplyEventTheme = { tplId -> vm.selectTemplate(tplId) },
                                            onRestorePreEventTheme = vm::restorePreEventThemeFromNotice,
                                            onDismissPostEventNotice = vm::dismissPostEventNotice
                                        )

                                        AppTab.MONEY -> MoneyScreen(
                                            state = state,
                                            onAddTransaction = {
                                                editingTx = null
                                                startTxTransfer = false
                                                showTxSheet = true
                                            },
                                            onEditTransaction = {
                                                editingTx = it
                                                startTxTransfer = false
                                                showTxSheet = true
                                            },
                                            onToggleRecurring = vm::toggleRecurringRule,
                                            onDeleteRecurring = vm::deleteRecurringRule,
                                            onAddWallet = {
                                                editingWallet = null
                                                showWalletSheet = true
                                            },
                                            onEditWallet = {
                                                editingWallet = it
                                                showWalletSheet = true
                                            },
                                            onDeleteWallet = vm::deleteWallet,
                                            onTransfer = {
                                                editingTx = null
                                                startTxTransfer = true
                                                showTxSheet = true
                                            }
                                        )

                                        AppTab.WEALTH -> WealthScreen(
                                            state = state,
                                            debtStrategy = debtStrategy,
                                            onChangeDebtStrategy = vm::setDebtStrategy,
                                            onAddGoal = { editingGoal = null; showGoalSheet = true },
                                            onEditGoal = { editingGoal = it; showGoalSheet = true },
                                            onAdjustGoal = { g, isDep -> adjustingGoal = g to isDep },
                                            onDeleteGoal = vm::deleteGoal,
                                            onAddAsset = { editingAsset = null; showAssetSheet = true },
                                            onEditAsset = { editingAsset = it; showAssetSheet = true },
                                            onDeleteAsset = vm::deleteAsset,
                                            onAddDebt = { editingDebt = null; showDebtSheet = true },
                                            onEditDebt = { editingDebt = it; showDebtSheet = true },
                                            onPayDebt = { payingDebt = it },
                                            onDeleteDebt = vm::deleteDebt
                                        )

                                        AppTab.PLAN -> PlanScreen(
                                            state = state,
                                            onAddBudget = { showBudgetDialog = true },
                                            onDeleteBudget = vm::deleteBudget,
                                            onCheckInChallenge = vm::checkInChallenge,
                                            onAddChallenge = { showChallengeDialog = true },
                                            onDeleteChallenge = vm::deleteChallenge,
                                            onUpdateGoldPrice = vm::updateGoldPrice
                                        )

                                        AppTab.INSIGHTS -> InsightsScreen(
                                            state = state,
                                            chatMessages = chatMessages,
                                            aiLoading = aiLoading,
                                            onAskAi = vm::askAiCoach,
                                            onClearChat = vm::clearAiChat,
                                            onExportCsv = { csvExportLauncher.launch("dompetku_transaksi.csv") },
                                            onExportJson = { jsonExportLauncher.launch("dompetku_backup.json") },
                                            onImportJson = { jsonImportLauncher.launch(arrayOf("application/json", "*/*")) },
                                            onEditName = { showEditNameDialog = true },
                                            onSetTheme = vm::setThemeMode,
                                            onTogglePrivacy = vm::togglePrivacyMode,
                                            onLoadSampleData = vm::loadSampleData,
                                            onRequestReset = { showResetDialog = true },
                                            onOpenThemeStore = { showThemeStore = true },
                                            onOpenBusiness = { showBusinessMode = true },
                                            calendarPermissionGranted = calendarPermissionGranted,
                                            onRequestCalendarPermission = {
                                                calendarPermissionLauncher.launch(Manifest.permission.READ_CALENDAR)
                                            },
                                            onToggleAutoCalendarTheme = vm::setAutoCalendarThemeEnabled,
                                            onCheckCalendarEvent = {
                                                vm.checkAndApplyTodayCalendarEvent(forceApply = true)
                                            },
                                            notificationPermissionGranted = notificationPermissionGranted,
                                            onRequestNotificationPermission = {
                                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                                } else {
                                                    notificationPermissionGranted = CalendarNotificationHelper.hasNotificationPermission(context)
                                                }
                                            },
                                            onToggleCalendarNotification = { enabled ->
                                                vm.setCalendarNotificationEnabled(enabled)
                                                if (enabled && !notificationPermissionGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                                }
                                            },
                                            onTestCalendarNotification = {
                                                if (!notificationPermissionGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                                }
                                                vm.testAfterEventNotification()
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Modals & Dialogs
            if (showTxSheet) {
                TransactionFormSheet(
                    wallets = state.wallets,
                    initialTx = editingTx,
                    initialTransferMode = startTxTransfer,
                    onDismiss = { showTxSheet = false },
                    onSave = vm::addTransaction,
                    onUpdate = vm::updateTransaction,
                    onDelete = vm::deleteTransaction
                )
            }
            if (showWalletSheet) {
                WalletFormSheet(
                    initialWallet = editingWallet,
                    onDismiss = { showWalletSheet = false },
                    onSave = vm::saveWallet
                )
            }
            if (showGoalSheet) {
                GoalFormSheet(
                    initialGoal = editingGoal,
                    onDismiss = { showGoalSheet = false },
                    onSave = vm::saveGoal
                )
            }
            adjustingGoal?.let { (goal, isDeposit) ->
                GoalAdjustDialog(
                    goal = goal,
                    isDeposit = isDeposit,
                    wallets = state.wallets,
                    onDismiss = { adjustingGoal = null },
                    onConfirm = { delta, walletId -> vm.adjustGoalSaved(goal, delta, walletId) }
                )
            }
            if (showAssetSheet) {
                AssetFormSheet(
                    initialAsset = editingAsset,
                    onDismiss = { showAssetSheet = false },
                    onSave = vm::saveAsset
                )
            }
            if (showDebtSheet) {
                DebtFormSheet(
                    initialDebt = editingDebt,
                    onDismiss = { showDebtSheet = false },
                    onSave = vm::saveDebt
                )
            }
            payingDebt?.let { debt ->
                PayDebtDialog(
                    debt = debt,
                    wallets = state.wallets,
                    onDismiss = { payingDebt = null },
                    onConfirm = { amount, walletId -> vm.payDebt(debt, amount, walletId) }
                )
            }
            if (showBudgetDialog) {
                BudgetDialog(
                    onDismiss = { showBudgetDialog = false },
                    onSave = vm::saveBudget
                )
            }
            if (showChallengeDialog) {
                ChallengeDialog(
                    onDismiss = { showChallengeDialog = false },
                    onSave = vm::saveChallenge
                )
            }
            if (showEditNameDialog) {
                EditNameDialog(
                    currentName = state.settings.userName,
                    onDismiss = { showEditNameDialog = false },
                    onSave = vm::updateUserName
                )
            }
            if (showResetDialog) {
                ConfirmResetDialog(
                    onDismiss = { showResetDialog = false },
                    onConfirm = vm::resetAllData
                )
            }
            // Isolated Business Mode Dialogs
            if (showBusinessProfileDialog) {
                BusinessProfileDialog(
                    current = businessState.profile,
                    onDismiss = { showBusinessProfileDialog = false },
                    onSave = businessVm::saveProfile
                )
            }
            if (showBusinessProductSheet) {
                BusinessProductSheet(
                    initial = editingBusinessProduct,
                    onDismiss = { showBusinessProductSheet = false },
                    onSave = businessVm::saveProduct
                )
            }
            if (showBusinessTxSheet) {
                BusinessTransactionSheet(
                    initialType = businessTxInitialType,
                    products = businessState.products,
                    onDismiss = { showBusinessTxSheet = false },
                    onSave = businessVm::recordTransaction
                )
            }
            if (showBusinessResetDialog) {
                ConfirmBusinessResetDialog(
                    onDismiss = { showBusinessResetDialog = false },
                    onConfirm = businessVm::resetBusinessData
                )
            }
            if (showCalendarRationale && !calendarPermissionGranted) {
                AlertDialog(
                    onDismissRequest = { showCalendarRationale = false },
                    title = { Text("Izinkan Akses Kalender?") },
                    text = {
                        Text(
                            "DompetKu hanya membaca event hari ini untuk merekomendasikan tema otomatis saat hari besar seperti Tahun Baru, Imlek, Valentine, Nyepi, Idul Fitri, Idul Adha, dan Natal. Anda tetap bebas mengganti tema kapan saja."
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                showCalendarRationale = false
                                calendarPermissionLauncher.launch(Manifest.permission.READ_CALENDAR)
                            },
                            modifier = Modifier.testTag("calendar_rationale_allow")
                        ) {
                            Text("Izinkan")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { showCalendarRationale = false },
                            modifier = Modifier.testTag("calendar_rationale_skip")
                        ) {
                            Text("Nanti Saja")
                        }
                    }
                )
            }
        }
    }
}
