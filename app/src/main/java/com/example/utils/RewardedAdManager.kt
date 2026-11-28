package com.example.utils

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import com.example.R
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface RewardedAdStatus {
    data object Idle : RewardedAdStatus
    data object Loading : RewardedAdStatus
    data object Ready : RewardedAdStatus
    data class Error(val message: String) : RewardedAdStatus
}

object RewardedAdManager {
    private const val TAG = "RewardedAdManager"

    private var isSdkInitialized = false
    private var rewardedAd: RewardedAd? = null
    private var showAfterLoad = false
    private var pendingActivity: Activity? = null
    private var pendingRewardCallback: ((amount: Int, type: String) -> Unit)? = null
    private var pendingMessageCallback: ((String) -> Unit)? = null

    private val _status = MutableStateFlow<RewardedAdStatus>(RewardedAdStatus.Idle)
    val status: StateFlow<RewardedAdStatus> = _status.asStateFlow()

    fun initialize(context: Context) {
        val appContext = context.applicationContext
        if (!isSdkInitialized) {
            isSdkInitialized = true
            MobileAds.initialize(appContext) {
                Log.d(TAG, "MobileAds initialized")
            }
        }
        loadAd(appContext)
    }

    fun loadAd(context: Context) {
        val appContext = context.applicationContext
        if (rewardedAd != null) {
            _status.value = RewardedAdStatus.Ready
            return
        }
        if (_status.value == RewardedAdStatus.Loading) return

        val adUnitId = appContext.getString(R.string.admob_rewarded_ad_unit_id)
        _status.value = RewardedAdStatus.Loading

        val request = AdRequest.Builder().build()
        RewardedAd.load(
            appContext,
            adUnitId,
            request,
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    Log.d(TAG, "Rewarded ad loaded successfully")
                    rewardedAd = ad
                    _status.value = RewardedAdStatus.Ready

                    val activity = pendingActivity
                    if (showAfterLoad && activity != null && !activity.isFinishing && !activity.isDestroyed) {
                        val onReward = pendingRewardCallback
                        val onMsg = pendingMessageCallback
                        clearPendingShow()
                        if (onReward != null && onMsg != null) {
                            showLoadedAd(activity, onReward, onMsg)
                        }
                    }
                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    Log.w(TAG, "Rewarded ad failed to load: ${loadAdError.message}")
                    rewardedAd = null
                    _status.value = RewardedAdStatus.Error(
                        loadAdError.message.ifBlank { "Unable to load rewarded ad right now." }
                    )
                    if (showAfterLoad) {
                        pendingMessageCallback?.invoke("Rewarded ad unavailable: ${loadAdError.message}")
                        clearPendingShow()
                    }
                }
            }
        )
    }

    fun showOrLoadAndShow(
        context: Context,
        onRewardEarned: (amount: Int, type: String) -> Unit,
        onMessage: (String) -> Unit
    ) {
        val activity = context.findActivity()
        if (activity == null) {
            onMessage("Unable to display ad from current context")
            return
        }

        val currentAd = rewardedAd
        if (currentAd != null) {
            showLoadedAd(activity, onRewardEarned, onMessage)
        } else {
            showAfterLoad = true
            pendingActivity = activity
            pendingRewardCallback = onRewardEarned
            pendingMessageCallback = onMessage
            onMessage("Loading rewarded ad...")
            loadAd(activity.applicationContext)
        }
    }

    private fun showLoadedAd(
        activity: Activity,
        onRewardEarned: (amount: Int, type: String) -> Unit,
        onMessage: (String) -> Unit
    ) {
        val ad = rewardedAd ?: return
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                Log.d(TAG, "Rewarded ad shown")
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                Log.w(TAG, "Failed to show rewarded ad: ${adError.message}")
                rewardedAd = null
                _status.value = RewardedAdStatus.Error(adError.message)
                onMessage("Could not display ad: ${adError.message}")
                loadAd(activity.applicationContext)
            }

            override fun onAdDismissedFullScreenContent() {
                Log.d(TAG, "Rewarded ad dismissed")
                rewardedAd = null
                _status.value = RewardedAdStatus.Idle
                loadAd(activity.applicationContext)
            }
        }

        ad.show(activity) { rewardItem ->
            Log.d(TAG, "User earned reward: ${rewardItem.amount} ${rewardItem.type}")
            onRewardEarned(rewardItem.amount, rewardItem.type)
        }
    }

    private fun clearPendingShow() {
        showAfterLoad = false
        pendingActivity = null
        pendingRewardCallback = null
        pendingMessageCallback = null
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
