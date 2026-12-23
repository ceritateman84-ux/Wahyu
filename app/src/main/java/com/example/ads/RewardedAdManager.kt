package com.example.ads

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.R
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface RewardedAdStatus {
    data object Idle : RewardedAdStatus
    data object Loading : RewardedAdStatus
    data object Ready : RewardedAdStatus
    data class Error(val message: String) : RewardedAdStatus
}

/**
 * Pengelola iklan Rewarded Google AdMob untuk membuka 12 tampilan/tema DompetKu.
 *
 * LOKASI ID IKLAN:
 * - App ID: res/values/strings.xml -> @string/admob_app_id
 * - Rewarded Ad Unit ID: res/values/strings.xml -> @string/admob_rewarded_theme_id
 */
class RewardedAdManager(private val appContext: Context) {
    private val tag = "RewardedAdManager"
    private val mainHandler = Handler(Looper.getMainLooper())
    private val initScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var rewardedAd: RewardedAd? = null
    @Volatile
    private var isInitialized = false

    private val _status = MutableStateFlow<RewardedAdStatus>(RewardedAdStatus.Idle)
    val status: StateFlow<RewardedAdStatus> = _status.asStateFlow()

    val adUnitId: String
        get() = appContext.getString(R.string.admob_rewarded_theme_id)

    fun initialize() {
        if (isInitialized) return
        initScope.launch {
            runCatching {
                MobileAds.initialize(appContext) {
                    isInitialized = true
                    mainHandler.post { loadAd() }
                }
            }.onFailure { err ->
                Log.e(tag, "Gagal inisialisasi MobileAds", err)
                _status.value = RewardedAdStatus.Error("SDK iklan tidak tersedia di perangkat ini.")
            }
        }
    }

    fun loadAd() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            mainHandler.post { loadAd() }
            return
        }
        if (rewardedAd != null) {
            _status.value = RewardedAdStatus.Ready
            return
        }
        if (_status.value is RewardedAdStatus.Loading) return
        _status.value = RewardedAdStatus.Loading

        runCatching {
            val request = AdRequest.Builder().build()
            RewardedAd.load(
                appContext,
                adUnitId,
                request,
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        rewardedAd = ad
                        _status.value = RewardedAdStatus.Ready
                        Log.d(tag, "Rewarded ad berhasil dimuat.")
                    }

                    override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                        rewardedAd = null
                        Log.w(tag, "Rewarded ad gagal dimuat: ${loadAdError.message}")
                        _status.value = RewardedAdStatus.Error(
                            "Iklan belum dapat dimuat. Pastikan koneksi internet aktif lalu coba lagi."
                        )
                    }
                }
            )
        }.onFailure { err ->
            rewardedAd = null
            Log.e(tag, "Exception saat memuat rewarded ad", err)
            _status.value = RewardedAdStatus.Error("Iklan gagal dimuat. Coba beberapa saat lagi.")
        }
    }

    fun showAd(
        activity: Activity,
        onEarnedReward: () -> Unit,
        onUnavailable: (String) -> Unit,
        onDismissedWithoutReward: () -> Unit = {}
    ) {
        val ad = rewardedAd
        if (ad == null) {
            loadAd()
            onUnavailable("Iklan sedang disiapkan atau koneksi offline. Coba lagi sebentar lagi.")
            return
        }

        var earned = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                loadAd()
                if (!earned) {
                    onDismissedWithoutReward()
                }
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                rewardedAd = null
                Log.w(tag, "Rewarded ad gagal ditampilkan: ${adError.message}")
                _status.value = RewardedAdStatus.Error("Gagal menampilkan iklan. Silakan muat ulang.")
                loadAd()
                onUnavailable("Gagal menampilkan iklan. Silakan coba lagi.")
            }
        }

        ad.show(activity) { _ ->
            earned = true
            onEarnedReward()
        }
    }
}

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
