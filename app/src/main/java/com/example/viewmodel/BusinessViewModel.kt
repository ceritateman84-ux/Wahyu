package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.business.BusinessAnalytics
import com.example.data.business.BusinessDatabase
import com.example.data.business.BusinessPeriod
import com.example.data.business.BusinessProductEntity
import com.example.data.business.BusinessProfileEntity
import com.example.data.business.BusinessRepository
import com.example.data.business.BusinessSnapshot
import com.example.data.business.BusinessTxEntity
import com.example.data.business.BusinessTxType
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BusinessUiState(
    val profile: BusinessProfileEntity = BusinessProfileEntity(),
    val products: List<BusinessProductEntity> = emptyList(),
    val transactions: List<BusinessTxEntity> = emptyList(),
    val period: BusinessPeriod = BusinessPeriod.MONTH,
    val snapshot: BusinessSnapshot = BusinessAnalytics.buildSnapshot(
        BusinessProfileEntity(), emptyList(), emptyList(), BusinessPeriod.MONTH
    ),
    val isReady: Boolean = false
)

class BusinessViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val db = BusinessDatabase.getInstance(application)
    private val repo = BusinessRepository(db)

    private val _period = MutableStateFlow(BusinessPeriod.MONTH)
    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages = _messages.asSharedFlow()

    val uiState: StateFlow<BusinessUiState> = combine(
        repo.profile,
        repo.products,
        repo.transactions,
        _period
    ) { profile, products, txs, period ->
        val safeProfile = profile ?: BusinessProfileEntity()
        BusinessUiState(
            profile = safeProfile,
            products = products,
            transactions = txs,
            period = period,
            snapshot = BusinessAnalytics.buildSnapshot(safeProfile, products, txs, period),
            isReady = true
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BusinessUiState()
    )

    init {
        viewModelScope.launch {
            repo.ensureDefaultProfile()
        }
    }

    fun setPeriod(period: BusinessPeriod) {
        _period.value = period
    }

    fun saveProfile(profile: BusinessProfileEntity) = viewModelScope.launch {
        repo.saveProfile(profile)
        _messages.tryEmit("Profil usaha '${profile.businessName}' disimpan!")
    }

    fun saveProduct(product: BusinessProductEntity) = viewModelScope.launch {
        repo.saveProduct(product)
        _messages.tryEmit("Produk '${product.name}' disimpan.")
    }

    fun deleteProduct(product: BusinessProductEntity) = viewModelScope.launch {
        repo.deleteProduct(product)
        _messages.tryEmit("Produk '${product.name}' dihapus.")
    }

    fun adjustStock(product: BusinessProductEntity, delta: Int) = viewModelScope.launch {
        repo.adjustProductStock(product, delta)
    }

    fun recordTransaction(tx: BusinessTxEntity) = viewModelScope.launch {
        repo.recordTransaction(tx)
        val msg = when (tx.type) {
            BusinessTxType.SALE -> "Penjualan tercatat! Untung kotor dihitung otomatis."
            BusinessTxType.PURCHASE_STOCK -> "Kulakan stok dicatat & stok ditambah."
            BusinessTxType.EXPENSE -> "Beban operasional dicatat."
            BusinessTxType.CAPITAL_IN -> "Modal masuk berhasil dicatat."
            BusinessTxType.OWNER_DRAW -> "Penarikan prive pemilik dicatat."
            else -> "Transaksi usaha disimpan."
        }
        _messages.tryEmit(msg)
    }

    fun markPaid(tx: BusinessTxEntity) = viewModelScope.launch {
        repo.markTransactionPaid(tx)
        _messages.tryEmit("Status transaksi diperbarui menjadi LUNAS.")
    }

    fun deleteTransaction(tx: BusinessTxEntity) = viewModelScope.launch {
        repo.deleteTransaction(tx)
        _messages.tryEmit("Transaksi usaha dihapus & stok dikembalikan.")
    }

    fun loadSampleBusiness() = viewModelScope.launch {
        repo.loadSampleBusinessData()
        _messages.tryEmit("Contoh data usaha berhasil dimuat!")
    }

    fun resetBusinessData() = viewModelScope.launch {
        repo.resetBusinessData()
        _messages.tryEmit("Semua data usaha direset (data pribadi tetap aman).")
    }

    suspend fun getExportCsv(): String = repo.exportBusinessCsv()
}
