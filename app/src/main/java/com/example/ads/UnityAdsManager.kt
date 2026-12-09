package com.example.ads

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.unity3d.ads.IUnityAdsInitializationListener
import com.unity3d.ads.IUnityAdsLoadListener
import com.unity3d.ads.IUnityAdsShowListener
import com.unity3d.ads.UnityAds
import com.unity3d.ads.UnityAdsShowOptions
import com.unity3d.ads.metadata.MetaData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicBoolean

data class UnityAdsDiagnostics(
    val isInitialized: Boolean = false,
    val isInitializing: Boolean = false,
    val lastInitStatus: String = "Not initialized",
    val isInterstitialReady: Boolean = false,
    val isRewardedReady: Boolean = false,
    val isBannerLoaded: Boolean = false,
    val bannerStatusLabel: String = "Idle",
    val nonBehavioralConfigured: Boolean = true,
    val lastEventLog: String = "Awaiting initialization"
)

/**
 * Centralized Unity Ads 4.x Manager for Karnataka SSLC Master 2027.
 * Strictly enforces student privacy (non-behavioral / Google Play Families compatible),
 * exact production credentials, frequency limits, duplicate prevention, and zero fake callbacks.
 */
object UnityAdsManager {

    private const val TAG = "UnityAdsManager"

    // Exact production Unity Ads configuration (DO NOT MODIFY)
    const val UNITY_TEST_MODE: Boolean = false
    const val UNITY_GAME_ID: String = "800111836"
    const val REWARDED_PLACEMENT_ID: String = "Rewarded_Android"
    const val INTERSTITIAL_PLACEMENT_ID: String = "Interstitial_Android"
    const val BANNER_PLACEMENT_ID: String = "Banner_Android"

    // Frequency limits:
    // - Post-exam interstitials use 3-minute cooldown; never on launch.
    // - Explicit content-open actions (Model Papers, LBA chapters, PYQ papers) enforce a short anti-spam
    //   frequency guard and strict duplicate-tap prevention so one tap can never trigger multiple ads.
    private const val INTERSTITIAL_COOLDOWN_MS: Long = 180_000L
    internal const val CONTENT_OPEN_COOLDOWN_MS: Long = 15_000L
    private const val CONTENT_TAP_DEBOUNCE_MS: Long = 1_200L
    private const val SHOW_START_TIMEOUT_MS: Long = 4_000L
    private const val MAX_INTERSTITIAL_LOAD_RETRIES: Int = 2
    private const val INTERSTITIAL_PRELOAD_STAGGER_MS: Long = 4_000L
    private const val REWARDED_PRELOAD_STAGGER_MS: Long = 8_000L

    private val mainHandler = Handler(Looper.getMainLooper())
    private val initStarted = AtomicBoolean(false)
    private val isShowingAd = AtomicBoolean(false)
    private val isContentOpenPending = AtomicBoolean(false)
    private val isInterstitialLoading = AtomicBoolean(false)
    private val isRewardedLoading = AtomicBoolean(false)

    @Volatile
    private var lastInterstitialShownAtMs: Long = 0L

    @Volatile
    private var lastContentTapAtMs: Long = 0L

    @Volatile
    private var lastContentTapKey: String? = null

    @Volatile
    private var interstitialLoadRetries: Int = 0

    private var interstitialRetryRunnable: Runnable? = null

    private val _diagnostics = MutableStateFlow(UnityAdsDiagnostics())
    val diagnostics: StateFlow<UnityAdsDiagnostics> = _diagnostics.asStateFlow()

    /**
     * Configures student-safe privacy metadata (COPPA / Google Play Families non-behavioral ads)
     * and initializes Unity Ads SDK once on the Android Main Thread.
     */
    fun initialize(context: Context, privacyConsentGranted: Boolean = true) {
        val appContext = context.applicationContext
        runOnMain {
            applyStudentPrivacyMetadata(appContext, privacyConsentGranted)

            if (UnityAds.isInitialized) {
                _diagnostics.update {
                    it.copy(
                        isInitialized = true,
                        isInitializing = false,
                        lastInitStatus = "SDK Initialized",
                        lastEventLog = "SDK already initialized"
                    )
                }
                scheduleStaggeredPreloads()
                return@runOnMain
            }

            if (!UnityAds.isSupported) {
                Log.w(TAG, "Unity Ads is not supported on this device/runtime.")
                _diagnostics.update {
                    it.copy(
                        isInitialized = false,
                        isInitializing = false,
                        lastInitStatus = "Unsupported runtime",
                        lastEventLog = "Unity Ads not supported on current device"
                    )
                }
                return@runOnMain
            }

            if (!initStarted.compareAndSet(false, true)) {
                Log.d(TAG, "Unity Ads initialization already in progress; skipping duplicate call.")
                return@runOnMain
            }

            _diagnostics.update {
                it.copy(
                    isInitializing = true,
                    lastInitStatus = "Initializing SDK...",
                    lastEventLog = "Starting UnityAds.initialize(gameId=$UNITY_GAME_ID, testMode=$UNITY_TEST_MODE)"
                )
            }

            try {
                UnityAds.initialize(
                    appContext,
                    UNITY_GAME_ID,
                    UNITY_TEST_MODE,
                    object : IUnityAdsInitializationListener {
                        override fun onInitializationComplete() {
                            Log.i(TAG, "Unity Ads initialization complete.")
                            _diagnostics.update {
                                it.copy(
                                    isInitialized = true,
                                    isInitializing = false,
                                    lastInitStatus = "Initialized successfully",
                                    lastEventLog = "SDK initialized; scheduling staggered preloads"
                                )
                            }
                            scheduleStaggeredPreloads()
                        }

                        override fun onInitializationFailed(
                            error: UnityAds.UnityAdsInitializationError?,
                            message: String?
                        ) {
                            initStarted.set(false)
                            val detail = "${error?.name ?: "UNKNOWN"}: ${message ?: "No details"}"
                            Log.e(TAG, "Unity Ads initialization failed: $detail")
                            _diagnostics.update {
                                it.copy(
                                    isInitialized = false,
                                    isInitializing = false,
                                    lastInitStatus = "Initialization failed",
                                    lastEventLog = "Init failed ($detail)"
                                )
                            }
                        }
                    }
                )
            } catch (t: Throwable) {
                initStarted.set(false)
                Log.e(TAG, "Unexpected exception initializing Unity Ads", t)
                _diagnostics.update {
                    it.copy(
                        isInitialized = false,
                        isInitializing = false,
                        lastInitStatus = "Init exception handled safely",
                        lastEventLog = "Handled error: ${t.localizedMessage ?: t.javaClass.simpleName}"
                    )
                }
            }
        }
    }

    /**
     * Staggers interstitial and rewarded ad preloading after SDK initialization so multiple
     * Chromium WebView ad pipelines do not spawn concurrently with the BannerView on cold start.
     */
    private fun scheduleStaggeredPreloads() {
        mainHandler.postDelayed({ preloadInterstitial() }, INTERSTITIAL_PRELOAD_STAGGER_MS)
        mainHandler.postDelayed({ preloadRewarded() }, REWARDED_PRELOAD_STAGGER_MS)
    }

    /**
     * Enforces non-behavioral contextual ads for minor/school student compliance (Google Play Families).
     */
    fun applyStudentPrivacyMetadata(context: Context, consentGranted: Boolean) {
        try {
            val appContext = context.applicationContext
            val userMetaData = MetaData(appContext)
            userMetaData.set("user.nonbehavioral", true)
            userMetaData.commit()

            val privacyMetaData = MetaData(appContext)
            privacyMetaData.set("privacy.mode", "mixed")
            privacyMetaData.set("privacy.consent", consentGranted)
            privacyMetaData.commit()

            val gdprMetaData = MetaData(appContext)
            gdprMetaData.set("gdpr.consent", consentGranted)
            gdprMetaData.commit()

            _diagnostics.update { it.copy(nonBehavioralConfigured = true) }
        } catch (t: Throwable) {
            Log.w(TAG, "Could not commit Unity Ads privacy metadata", t)
        }
    }

    fun preloadInterstitial() {
        runOnMain {
            if (!UnityAds.isInitialized) return@runOnMain
            if (_diagnostics.value.isInterstitialReady || !isInterstitialLoading.compareAndSet(false, true)) return@runOnMain

            interstitialRetryRunnable?.let { mainHandler.removeCallbacks(it) }
            interstitialRetryRunnable = null

            Log.i(TAG, "Interstitial load requested: placement=$INTERSTITIAL_PLACEMENT_ID")
            try {
                UnityAds.load(INTERSTITIAL_PLACEMENT_ID, object : IUnityAdsLoadListener {
                    override fun onUnityAdsAdLoaded(placementId: String) {
                        isInterstitialLoading.set(false)
                        interstitialLoadRetries = 0
                        Log.i(TAG, "Interstitial loaded successfully: placement=$placementId")
                        _diagnostics.update {
                            it.copy(
                                isInterstitialReady = true,
                                lastEventLog = "Interstitial ready ($placementId)"
                            )
                        }
                    }

                    override fun onUnityAdsFailedToLoad(
                        placementId: String,
                        error: UnityAds.UnityAdsLoadError,
                        message: String
                    ) {
                        isInterstitialLoading.set(false)
                        val isNoFill = error == UnityAds.UnityAdsLoadError.NO_FILL ||
                            message.contains("No ad fill", ignoreCase = true)
                        if (isNoFill) {
                            Log.w(TAG, "Interstitial no fill: placement=$placementId, error=${error.name}, message=$message")
                            _diagnostics.update {
                                it.copy(
                                    isInterstitialReady = false,
                                    lastEventLog = "Interstitial no fill ($placementId)"
                                )
                            }
                        } else {
                            Log.e(TAG, "Interstitial failed to load: placement=$placementId, error=${error.name}, message=$message")
                            _diagnostics.update {
                                it.copy(
                                    isInterstitialReady = false,
                                    lastEventLog = "Interstitial load failed (${error.name}): $message"
                                )
                            }
                            scheduleBoundedInterstitialReload()
                        }
                    }
                })
            } catch (t: Throwable) {
                isInterstitialLoading.set(false)
                Log.e(TAG, "Exception loading interstitial ($INTERSTITIAL_PLACEMENT_ID)", t)
                scheduleBoundedInterstitialReload()
            }
        }
    }

    private fun scheduleBoundedInterstitialReload() {
        if (interstitialLoadRetries >= MAX_INTERSTITIAL_LOAD_RETRIES) {
            Log.w(TAG, "Interstitial preload retry limit reached ($MAX_INTERSTITIAL_LOAD_RETRIES); awaiting next open action")
            return
        }
        val delayMs = if (interstitialLoadRetries == 0) 20_000L else 45_000L
        interstitialLoadRetries++
        val runnable = Runnable {
            interstitialRetryRunnable = null
            if (UnityAds.isInitialized && !_diagnostics.value.isInterstitialReady) {
                preloadInterstitial()
            }
        }
        interstitialRetryRunnable = runnable
        mainHandler.postDelayed(runnable, delayMs)
    }

    fun preloadRewarded() {
        runOnMain {
            if (!UnityAds.isInitialized) return@runOnMain
            if (_diagnostics.value.isRewardedReady || !isRewardedLoading.compareAndSet(false, true)) return@runOnMain

            try {
                UnityAds.load(REWARDED_PLACEMENT_ID, object : IUnityAdsLoadListener {
                    override fun onUnityAdsAdLoaded(placementId: String) {
                        isRewardedLoading.set(false)
                        Log.d(TAG, "Rewarded ad loaded: $placementId")
                        _diagnostics.update {
                            it.copy(
                                isRewardedReady = true,
                                lastEventLog = "Rewarded ad ready ($placementId)"
                            )
                        }
                    }

                    override fun onUnityAdsFailedToLoad(
                        placementId: String,
                        error: UnityAds.UnityAdsLoadError,
                        message: String
                    ) {
                        isRewardedLoading.set(false)
                        Log.w(TAG, "Rewarded ad failed to load ($placementId): $error - $message")
                        _diagnostics.update {
                            it.copy(
                                isRewardedReady = false,
                                lastEventLog = "Rewarded unavailable: ${error.name}"
                            )
                        }
                    }
                })
            } catch (t: Throwable) {
                isRewardedLoading.set(false)
                Log.e(TAG, "Exception loading rewarded ad", t)
            }
        }
    }

    fun canShowInterstitialNow(nowMs: Long = System.currentTimeMillis()): Boolean {
        if (!UnityAds.isInitialized) return false
        if (!_diagnostics.value.isInterstitialReady) return false
        if (isShowingAd.get()) return false
        return (nowMs - lastInterstitialShownAtMs) >= INTERSTITIAL_COOLDOWN_MS
    }

    fun canShowContentOpenInterstitialNow(nowMs: Long = System.currentTimeMillis()): Boolean {
        if (!UnityAds.isInitialized) return false
        if (!_diagnostics.value.isInterstitialReady) return false
        if (isShowingAd.get()) return false
        return (nowMs - lastInterstitialShownAtMs) >= CONTENT_OPEN_COOLDOWN_MS
    }

    /**
     * Requests ONE interstitial advertisement before opening a Model Question Paper, LBA chapter
     * material, or PYQ paper.
     *
     * Guarantees:
     * - Prevents duplicate requests from double taps or concurrent opens.
     * - Invokes [onProceed] EXACTLY ONCE on the main thread whether the ad completes, fails,
     *   is not ready, is offline, or times out before starting.
     * - Never blocks student access to educational content.
     */
    fun showContentOpenInterstitial(
        activity: Activity?,
        contentKey: String,
        onProceed: () -> Unit
    ) {
        val now = System.currentTimeMillis()
        if (lastContentTapKey == contentKey && (now - lastContentTapAtMs) < CONTENT_TAP_DEBOUNCE_MS) {
            Log.d(TAG, "Ignoring duplicate tap for contentKey=$contentKey")
            return
        }
        if (!isContentOpenPending.compareAndSet(false, true)) {
            Log.d(TAG, "Content open already in progress; ignoring duplicate request ($contentKey)")
            return
        }
        lastContentTapKey = contentKey
        lastContentTapAtMs = now

        val proceeded = AtomicBoolean(false)
        fun completeOnce(reason: String) {
            if (!proceeded.compareAndSet(false, true)) return
            isContentOpenPending.set(false)
            Log.i(TAG, "Proceeding to educational content ($contentKey): reason=$reason")
            runOnMain(onProceed)
        }

        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            completeOnce("activity_unavailable")
            return
        }

        if (!UnityAds.isInitialized) {
            Log.w(TAG, "Interstitial skipped ($contentKey): Unity Ads SDK not initialized yet")
            initialize(activity.applicationContext)
            completeOnce("sdk_not_initialized")
            return
        }

        if (!_diagnostics.value.isInterstitialReady) {
            Log.i(TAG, "Interstitial not ready for $contentKey; opening content immediately and preloading")
            interstitialLoadRetries = 0
            preloadInterstitial()
            completeOnce("ad_not_ready")
            return
        }

        if ((now - lastInterstitialShownAtMs) < CONTENT_OPEN_COOLDOWN_MS) {
            Log.i(TAG, "Interstitial frequency guard active for $contentKey; opening content immediately")
            completeOnce("frequency_cooldown")
            return
        }

        if (!isShowingAd.compareAndSet(false, true)) {
            Log.w(TAG, "Another ad is currently showing; skipping duplicate interstitial ($contentKey)")
            completeOnce("another_ad_active")
            return
        }

        _diagnostics.update {
            it.copy(
                isInterstitialReady = false,
                lastEventLog = "Requesting interstitial ($INTERSTITIAL_PLACEMENT_ID) for $contentKey"
            )
        }
        Log.i(TAG, "Showing interstitial ($INTERSTITIAL_PLACEMENT_ID) before opening $contentKey")

        val preStartTimeout = Runnable {
            if (!proceeded.get()) {
                Log.w(TAG, "Interstitial start timeout (${SHOW_START_TIMEOUT_MS}ms) for $contentKey; opening content immediately")
                isShowingAd.set(false)
                _diagnostics.update {
                    it.copy(lastEventLog = "Interstitial start timed out ($contentKey); opened content")
                }
                preloadInterstitial()
                completeOnce("show_start_timeout")
            }
        }
        mainHandler.postDelayed(preStartTimeout, SHOW_START_TIMEOUT_MS)

        try {
            UnityAds.show(
                activity,
                INTERSTITIAL_PLACEMENT_ID,
                UnityAdsShowOptions(),
                object : IUnityAdsShowListener {
                    override fun onUnityAdsShowFailure(
                        placementId: String,
                        error: UnityAds.UnityAdsShowError,
                        message: String
                    ) {
                        mainHandler.removeCallbacks(preStartTimeout)
                        isShowingAd.set(false)
                        Log.e(TAG, "Interstitial show failed ($placementId, $contentKey): ${error.name} - $message")
                        _diagnostics.update {
                            it.copy(lastEventLog = "Interstitial show failed (${error.name}): $message")
                        }
                        interstitialLoadRetries = 0
                        preloadInterstitial()
                        completeOnce("show_failure_${error.name}")
                    }

                    override fun onUnityAdsShowStart(placementId: String) {
                        mainHandler.removeCallbacks(preStartTimeout)
                        lastInterstitialShownAtMs = System.currentTimeMillis()
                        Log.i(TAG, "Interstitial started ($placementId) for $contentKey")
                        _diagnostics.update {
                            it.copy(lastEventLog = "Interstitial playing ($placementId)")
                        }
                    }

                    override fun onUnityAdsShowClick(placementId: String) {
                        Log.i(TAG, "Interstitial clicked ($placementId) for $contentKey")
                    }

                    override fun onUnityAdsShowComplete(
                        placementId: String,
                        state: UnityAds.UnityAdsShowCompletionState
                    ) {
                        mainHandler.removeCallbacks(preStartTimeout)
                        isShowingAd.set(false)
                        lastInterstitialShownAtMs = System.currentTimeMillis()
                        Log.i(TAG, "Interstitial completed ($placementId, $contentKey): ${state.name}")
                        _diagnostics.update {
                            it.copy(lastEventLog = "Interstitial completed (${state.name})")
                        }
                        interstitialLoadRetries = 0
                        preloadInterstitial()
                        completeOnce("show_complete_${state.name}")
                    }
                }
            )
        } catch (t: Throwable) {
            mainHandler.removeCallbacks(preStartTimeout)
            isShowingAd.set(false)
            Log.e(TAG, "Exception displaying interstitial ($INTERSTITIAL_PLACEMENT_ID) for $contentKey", t)
            _diagnostics.update {
                it.copy(lastEventLog = "Interstitial exception handled: ${t.localizedMessage ?: t.javaClass.simpleName}")
            }
            interstitialLoadRetries = 0
            preloadInterstitial()
            completeOnce("show_exception")
        }
    }

    private fun runOnMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }

    /**
     * Displays an interstitial ad at natural post-exam / post-practice transitions only.
     * Respects cooldown, never duplicates, and always invokes [onFinished] so the app never blocks.
     */
    fun showInterstitialIfEligible(
        activity: Activity?,
        onFinished: () -> Unit = {}
    ) {
        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            onFinished()
            return
        }
        if (!canShowInterstitialNow()) {
            if (UnityAds.isInitialized && !_diagnostics.value.isInterstitialReady) {
                preloadInterstitial()
            }
            onFinished()
            return
        }
        if (!isShowingAd.compareAndSet(false, true)) {
            onFinished()
            return
        }

        _diagnostics.update { it.copy(isInterstitialReady = false) }
        try {
            UnityAds.show(
                activity,
                INTERSTITIAL_PLACEMENT_ID,
                UnityAdsShowOptions(),
                object : IUnityAdsShowListener {
                    override fun onUnityAdsShowFailure(
                        placementId: String,
                        error: UnityAds.UnityAdsShowError,
                        message: String
                    ) {
                        isShowingAd.set(false)
                        Log.w(TAG, "Interstitial show failed ($placementId): $error - $message")
                        _diagnostics.update {
                            it.copy(lastEventLog = "Interstitial show failed: ${error.name}")
                        }
                        preloadInterstitial()
                        onFinished()
                    }

                    override fun onUnityAdsShowStart(placementId: String) {
                        lastInterstitialShownAtMs = System.currentTimeMillis()
                        Log.d(TAG, "Interstitial started: $placementId")
                        _diagnostics.update { it.copy(lastEventLog = "Interstitial showing") }
                    }

                    override fun onUnityAdsShowClick(placementId: String) {
                        Log.d(TAG, "Interstitial clicked: $placementId")
                    }

                    override fun onUnityAdsShowComplete(
                        placementId: String,
                        state: UnityAds.UnityAdsShowCompletionState
                    ) {
                        isShowingAd.set(false)
                        Log.d(TAG, "Interstitial completed ($placementId): $state")
                        _diagnostics.update {
                            it.copy(lastEventLog = "Interstitial completed (${state.name})")
                        }
                        preloadInterstitial()
                        onFinished()
                    }
                }
            )
        } catch (t: Throwable) {
            isShowingAd.set(false)
            Log.e(TAG, "Exception displaying interstitial", t)
            preloadInterstitial()
            onFinished()
        }
    }

    /**
     * Voluntarily displays Rewarded_Android ad.
     * Reward is granted ONLY inside onUnityAdsShowComplete when state == COMPLETED.
     */
    fun showRewardedAd(
        activity: Activity?,
        onRewardEarned: () -> Unit,
        onUnavailableOrDismissed: (String) -> Unit
    ) {
        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            onUnavailableOrDismissed("Unable to display optional ad right now.")
            return
        }
        if (!UnityAds.isInitialized || !_diagnostics.value.isRewardedReady) {
            preloadRewarded()
            onUnavailableOrDismissed("Optional reward video is not ready yet. Check internet connection and try again shortly.")
            return
        }
        if (!isShowingAd.compareAndSet(false, true)) {
            onUnavailableOrDismissed("Another advertisement is currently active.")
            return
        }

        _diagnostics.update { it.copy(isRewardedReady = false) }
        try {
            UnityAds.show(
                activity,
                REWARDED_PLACEMENT_ID,
                UnityAdsShowOptions(),
                object : IUnityAdsShowListener {
                    override fun onUnityAdsShowFailure(
                        placementId: String,
                        error: UnityAds.UnityAdsShowError,
                        message: String
                    ) {
                        isShowingAd.set(false)
                        Log.w(TAG, "Rewarded show failed ($placementId): $error - $message")
                        _diagnostics.update {
                            it.copy(lastEventLog = "Rewarded show failed: ${error.name}")
                        }
                        preloadRewarded()
                        onUnavailableOrDismissed("Ad could not be displayed right now. All study content remains free to access.")
                    }

                    override fun onUnityAdsShowStart(placementId: String) {
                        Log.d(TAG, "Rewarded started: $placementId")
                        _diagnostics.update { it.copy(lastEventLog = "Rewarded ad playing") }
                    }

                    override fun onUnityAdsShowClick(placementId: String) {
                        Log.d(TAG, "Rewarded clicked: $placementId")
                    }

                    override fun onUnityAdsShowComplete(
                        placementId: String,
                        state: UnityAds.UnityAdsShowCompletionState
                    ) {
                        isShowingAd.set(false)
                        Log.d(TAG, "Rewarded completed ($placementId): $state")
                        _diagnostics.update {
                            it.copy(lastEventLog = "Rewarded finished (${state.name})")
                        }
                        preloadRewarded()
                        if (state == UnityAds.UnityAdsShowCompletionState.COMPLETED) {
                            onRewardEarned()
                        } else {
                            onUnavailableOrDismissed("Video ended before completion. Watch the full video to claim the optional reward.")
                        }
                    }
                }
            )
        } catch (t: Throwable) {
            isShowingAd.set(false)
            Log.e(TAG, "Exception displaying rewarded ad", t)
            preloadRewarded()
            onUnavailableOrDismissed("Ad could not be displayed right now.")
        }
    }

    internal fun onBannerStateChanged(
        loaded: Boolean,
        statusLabel: String,
        logMessage: String
    ) {
        _diagnostics.update {
            it.copy(
                isBannerLoaded = loaded,
                bannerStatusLabel = statusLabel,
                lastEventLog = logMessage
            )
        }
    }
}
