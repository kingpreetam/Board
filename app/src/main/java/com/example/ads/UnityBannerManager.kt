package com.example.ads

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.unity3d.ads.UnityAds
import com.unity3d.services.banners.BannerErrorInfo
import com.unity3d.services.banners.BannerView
import com.unity3d.services.banners.UnityBannerSize
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.lang.ref.WeakReference

enum class BannerLoadStatus {
    IDLE,
    WAITING_FOR_SDK,
    OFFLINE,
    LOADING,
    LOADED,
    SHOWN,
    FAILED
}

data class UnityBannerState(
    val status: BannerLoadStatus = BannerLoadStatus.IDLE,
    val placementId: String = UnityAdsManager.BANNER_PLACEMENT_ID,
    val widthDp: Int = UnityBannerManager.BANNER_WIDTH_DP,
    val heightDp: Int = UnityBannerManager.BANNER_HEIGHT_DP,
    val retryAttempt: Int = 0,
    val maxRetries: Int = UnityBannerManager.MAX_RETRY_ATTEMPTS,
    val lastErrorCode: String? = null,
    val lastErrorMessage: String? = null,
    val isAttached: Boolean = false
) {
    val shouldOccupyLayoutSpace: Boolean
        get() = status == BannerLoadStatus.LOADING ||
            status == BannerLoadStatus.LOADED ||
            status == BannerLoadStatus.SHOWN
}

/**
 * Shared, reusable Unity Banner Ads manager for Karnataka SSLC Master 2027.
 *
 * Fixes all common Android / Jetpack Compose Unity Banner display issues:
 * - Maintains a single BannerView instance per Activity (prevents duplicates and reload spam).
 * - Attaches BannerView to an active Window FrameLayout with exact 320dp x 50dp pixel bounds
 *   BEFORE calling BannerView.load() so the internal ad WebView always has non-zero dimensions.
 * - Marshals all Unity BannerView.IListener callbacks and UI updates onto the Android main thread.
 * - Logs every initialization, load request, success, display, and failure event with placement ID
 *   and exact error info (never hides errors).
 * - Automatically recovers from transient load failures with capped backoff (max 3 retries)
 *   and reloads automatically when network connectivity returns.
 */
object UnityBannerManager {

    private const val TAG = "UnityBannerManager"

    // Exact production Banner Placement ID (mirrors UnityAdsManager)
    const val BANNER_PLACEMENT_ID: String = UnityAdsManager.BANNER_PLACEMENT_ID
    const val BANNER_WIDTH_DP: Int = 320
    const val BANNER_HEIGHT_DP: Int = 50
    const val MAX_RETRY_ATTEMPTS: Int = 3

    private val RETRY_DELAYS_MS = longArrayOf(10_000L, 25_000L, 60_000L)

    private val mainHandler = Handler(Looper.getMainLooper())

    private var activityRef: WeakReference<Activity>? = null
    private var hostContainerRef: WeakReference<FrameLayout>? = null
    private var bannerView: BannerView? = null
    private var pendingRetryRunnable: Runnable? = null
    private var pendingAttachListener: View.OnAttachStateChangeListener? = null

    private var lastKnownOnline: Boolean = true
    private var retryCount: Int = 0

    private var lastFailureAtMs: Long = 0L
    private const val NAV_RECOVERY_COOLDOWN_MS: Long = 60_000L
    internal const val POST_INIT_BANNER_DELAY_MS: Long = 1_500L

    private val _bannerState = MutableStateFlow(UnityBannerState())
    val bannerState: StateFlow<UnityBannerState> = _bannerState.asStateFlow()

    /**
     * Attaches the shared BannerView to [hostContainer] and requests an ad load if needed.
     * Safe to invoke from any thread; executes all view mutations on the Android main thread.
     */
    fun attachAndEnsureLoaded(
        activity: Activity,
        hostContainer: FrameLayout,
        isOnline: Boolean,
        isSdkInitialized: Boolean,
        screenTag: String
    ) {
        runOnMain {
            if (activity.isFinishing || activity.isDestroyed) {
                Log.w(TAG, "Skipping banner attach on finishing/destroyed Activity (screen=$screenTag)")
                return@runOnMain
            }

            hostContainerRef = WeakReference(hostContainer)
            val reconnected = !lastKnownOnline && isOnline
            lastKnownOnline = isOnline

            // If Activity instance changed (e.g., configuration change), destroy stale BannerView
            val currentActivity = activityRef?.get()
            if (bannerView != null && currentActivity !== activity) {
                Log.i(TAG, "Activity changed; recreating shared BannerView cleanly (placement=$BANNER_PLACEMENT_ID)")
                destroyBannerInternal()
            }
            activityRef = WeakReference(activity)

            if (!isOnline) {
                cancelPendingRetry()
                Log.w(TAG, "Banner offline: skipping load request (placement=$BANNER_PLACEMENT_ID, screen=$screenTag)")
                updateState(
                    status = BannerLoadStatus.OFFLINE,
                    errorCode = "NO_INTERNET",
                    errorMessage = "Device is offline; banner will reload automatically when connected.",
                    attached = false
                )
                return@runOnMain
            }

            val sdkReady = isSdkInitialized || UnityAds.isInitialized
            if (!sdkReady) {
                Log.i(
                    TAG,
                    "Banner waiting for Unity Ads SDK initialization (gameId=${UnityAdsManager.UNITY_GAME_ID}, " +
                        "placement=$BANNER_PLACEMENT_ID, testMode=${UnityAdsManager.UNITY_TEST_MODE}, screen=$screenTag)"
                )
                updateState(
                    status = BannerLoadStatus.WAITING_FOR_SDK,
                    errorCode = null,
                    errorMessage = "Waiting for Unity Ads SDK initialization",
                    attached = false
                )
                UnityAdsManager.initialize(activity.applicationContext)
                return@runOnMain
            }

            if (reconnected) {
                Log.i(TAG, "Network reconnected; resetting banner retry counter (placement=$BANNER_PLACEMENT_ID)")
                retryCount = 0
                cancelPendingRetry()
            }

            val view = ensureBannerViewInstance(activity) ?: return@runOnMain
            val attachedOk = attachViewToContainer(activity, view, hostContainer)
            if (!attachedOk) return@runOnMain

            val startOrReuse: () -> Unit = {
                if (!activity.isFinishing && !activity.isDestroyed && hostContainer.isAttachedToWindow) {
                    val currentStatus = _bannerState.value.status
                    when (currentStatus) {
                        BannerLoadStatus.LOADED, BannerLoadStatus.SHOWN -> {
                            view.visibility = View.VISIBLE
                            view.requestLayout()
                            Log.d(TAG, "Reusing already-loaded BannerView on screen=$screenTag (placement=$BANNER_PLACEMENT_ID)")
                        }

                        BannerLoadStatus.LOADING -> {
                            Log.d(TAG, "Banner load already in progress on screen=$screenTag (placement=$BANNER_PLACEMENT_ID)")
                        }

                        BannerLoadStatus.IDLE,
                        BannerLoadStatus.WAITING_FOR_SDK,
                        BannerLoadStatus.OFFLINE,
                        BannerLoadStatus.FAILED -> {
                            if (currentStatus == BannerLoadStatus.FAILED && !reconnected && pendingRetryRunnable != null) {
                                Log.d(TAG, "Banner retry already scheduled; avoiding duplicate request (screen=$screenTag)")
                            } else {
                                val reason = if (retryCount > 0) "auto_retry_${retryCount}_$screenTag" else "screen=$screenTag"
                                requestBannerLoad(view, reason = reason)
                            }
                        }
                    }
                }
            }

            pendingAttachListener?.let { hostContainer.removeOnAttachStateChangeListener(it) }
            pendingAttachListener = null

            if (hostContainer.isAttachedToWindow) {
                hostContainer.post(startOrReuse)
            } else {
                val listener = object : View.OnAttachStateChangeListener {
                    override fun onViewAttachedToWindow(v: View) {
                        v.removeOnAttachStateChangeListener(this)
                        if (pendingAttachListener === this) pendingAttachListener = null
                        v.post(startOrReuse)
                    }

                    override fun onViewDetachedFromWindow(v: View) {
                        v.removeOnAttachStateChangeListener(this)
                        if (pendingAttachListener === this) pendingAttachListener = null
                    }
                }
                pendingAttachListener = listener
                hostContainer.addOnAttachStateChangeListener(listener)
            }
        }
    }

    /**
     * Called when connectivity changes while a banner-eligible screen is active.
     * Handles both mid-session drops and apps launched offline.
     */
    fun onConnectivityChanged(isOnline: Boolean, isSdkInitialized: Boolean, screenTag: String) {
        runOnMain {
            val wasOffline = !lastKnownOnline
            lastKnownOnline = isOnline

            if (!isOnline) {
                cancelPendingRetry()
                if (_bannerState.value.status != BannerLoadStatus.OFFLINE) {
                    Log.w(TAG, "Connectivity lost; pausing banner retries (placement=$BANNER_PLACEMENT_ID, screen=$screenTag)")
                    updateState(
                        status = BannerLoadStatus.OFFLINE,
                        errorCode = "NO_INTERNET",
                        errorMessage = "Internet disconnected",
                        attached = false
                    )
                    UnityAdsManager.onBannerStateChanged(
                        loaded = false,
                        statusLabel = "Offline",
                        logMessage = "Banner paused: device offline ($BANNER_PLACEMENT_ID)"
                    )
                }
                return@runOnMain
            }

            val currentStatus = _bannerState.value.status
            if (wasOffline || currentStatus == BannerLoadStatus.OFFLINE) {
                Log.i(TAG, "Connectivity restored; unlocking banner reload (placement=$BANNER_PLACEMENT_ID, screen=$screenTag)")
                retryCount = 0
                cancelPendingRetry()
                // Reset to IDLE so SharedUnityBannerBar immediately mounts the host and loads
                updateState(
                    status = BannerLoadStatus.IDLE,
                    errorCode = null,
                    errorMessage = null,
                    attached = false
                )
                val activity = activityRef?.get()
                val container = hostContainerRef?.get()
                if (activity != null && container != null && container.isAttachedToWindow) {
                    attachAndEnsureLoaded(
                        activity = activity,
                        hostContainer = container,
                        isOnline = true,
                        isSdkInitialized = isSdkInitialized,
                        screenTag = "$screenTag:reconnected"
                    )
                }
            }
        }
    }

    /**
     * Triggers banner load immediately when Unity Ads SDK finishes initializing.
     */
    fun onSdkInitialized(isOnline: Boolean, screenTag: String) {
        runOnMain {
            if (!isOnline) return@runOnMain
            if (_bannerState.value.status == BannerLoadStatus.WAITING_FOR_SDK) {
                Log.i(TAG, "SDK initialization observed by UnityBannerManager; ready to load Banner (placement=$BANNER_PLACEMENT_ID)")
                updateState(
                    status = BannerLoadStatus.IDLE,
                    errorCode = null,
                    errorMessage = null,
                    attached = false
                )
                val activity = activityRef?.get()
                val container = hostContainerRef?.get()
                if (activity != null && container != null && container.isAttachedToWindow) {
                    attachAndEnsureLoaded(
                        activity = activity,
                        hostContainer = container,
                        isOnline = true,
                        isSdkInitialized = true,
                        screenTag = "$screenTag:sdk_ready"
                    )
                }
            }
        }
    }

    /**
     * Allows a single cooldown-gated recovery attempt when the student navigates to a new eligible screen
     * after previous retries were exhausted.
     */
    fun onScreenNavigated(screenTag: String, isOnline: Boolean, isSdkInitialized: Boolean) {
        runOnMain {
            if (!isOnline || !(isSdkInitialized || UnityAds.isInitialized)) return@runOnMain
            val state = _bannerState.value
            val cooldownElapsed = (System.currentTimeMillis() - lastFailureAtMs) >= NAV_RECOVERY_COOLDOWN_MS
            if (state.status == BannerLoadStatus.FAILED &&
                pendingRetryRunnable == null &&
                cooldownElapsed
            ) {
                Log.i(
                    TAG,
                    "Navigation recovery after cooldown on screen=$screenTag; attempting reload (placement=$BANNER_PLACEMENT_ID)"
                )
                retryCount = if (state.lastErrorCode == "NO_FILL") 0 else (MAX_RETRY_ATTEMPTS - 1)
                updateState(
                    status = BannerLoadStatus.IDLE,
                    errorCode = null,
                    errorMessage = null,
                    attached = false
                )
            }
        }
    }

    /**
     * Detaches the shared BannerView from its current Compose container without destroying it,
     * allowing seamless reuse across screens.
     */
    fun detachFromHost(hostContainer: FrameLayout) {
        runOnMain {
            try {
                bannerView?.let { view ->
                    if (view.parent === hostContainer) {
                        hostContainer.removeView(view)
                        _bannerState.update { it.copy(isAttached = false) }
                        Log.d(TAG, "Detached shared BannerView from host container (kept alive for reuse)")
                    }
                }
            } catch (t: Throwable) {
                Log.e(TAG, "Error detaching BannerView from host container", t)
            }
        }
    }

    /**
     * Permanently destroys the shared BannerView (call on Activity ON_DESTROY to avoid memory leaks).
     */
    fun destroyBanner() {
        runOnMain {
            destroyBannerInternal()
        }
    }

    fun nextRetryDelayMs(attemptIndex: Int): Long? {
        if (attemptIndex < 0 || attemptIndex >= MAX_RETRY_ATTEMPTS) return null
        return RETRY_DELAYS_MS[attemptIndex.coerceIn(0, RETRY_DELAYS_MS.lastIndex)]
    }

    internal fun isNoFillError(errorCode: String?, errorMessage: String?): Boolean {
        val codeMatches = errorCode?.contains("NO_FILL", ignoreCase = true) == true
        val msgMatches = errorMessage?.contains("No ad fill", ignoreCase = true) == true ||
            errorMessage?.contains("NO_FILL", ignoreCase = true) == true
        return codeMatches || msgMatches
    }

    private fun ensureBannerViewInstance(activity: Activity): BannerView? {
        bannerView?.let { return it }

        return try {
            val bannerSize = UnityBannerSize(BANNER_WIDTH_DP, BANNER_HEIGHT_DP)
            Log.i(
                TAG,
                "Banner initialization: creating BannerView(placement=$BANNER_PLACEMENT_ID, " +
                    "size=${bannerSize.width}x${bannerSize.height}dp, gameId=${UnityAdsManager.UNITY_GAME_ID}, " +
                    "testMode=${UnityAdsManager.UNITY_TEST_MODE}, activity=${activity.javaClass.simpleName})"
            )

            val created = BannerView(activity, BANNER_PLACEMENT_ID, bannerSize).apply {
                listener = object : BannerView.IListener {
                    override fun onBannerLoaded(bannerAdView: BannerView?) {
                        runOnMain {
                            cancelPendingRetry()
                            retryCount = 0
                            Log.i(
                                TAG,
                                "Banner successfully loaded: placement=$BANNER_PLACEMENT_ID, " +
                                    "viewSize=${bannerAdView?.width ?: 0}x${bannerAdView?.height ?: 0}px"
                            )
                            bannerAdView?.visibility = View.VISIBLE
                            bannerAdView?.requestLayout()
                            hostContainerRef?.get()?.requestLayout()

                            updateState(
                                status = BannerLoadStatus.LOADED,
                                errorCode = null,
                                errorMessage = null,
                                attached = bannerAdView?.parent != null
                            )
                            UnityAdsManager.onBannerStateChanged(
                                loaded = true,
                                statusLabel = "Loaded ($BANNER_PLACEMENT_ID)",
                                logMessage = "Banner loaded successfully ($BANNER_PLACEMENT_ID)"
                            )
                        }
                    }

                    override fun onBannerShown(bannerAdView: BannerView?) {
                        runOnMain {
                            Log.i(
                                TAG,
                                "Banner displayed: placement=$BANNER_PLACEMENT_ID, " +
                                    "visibility=${bannerAdView?.visibility}, attached=${bannerAdView?.isAttachedToWindow}"
                            )
                            updateState(
                                status = BannerLoadStatus.SHOWN,
                                errorCode = null,
                                errorMessage = null,
                                attached = bannerAdView?.isAttachedToWindow == true
                            )
                            UnityAdsManager.onBannerStateChanged(
                                loaded = true,
                                statusLabel = "Displayed ($BANNER_PLACEMENT_ID)",
                                logMessage = "Banner displayed ($BANNER_PLACEMENT_ID)"
                            )
                        }
                    }

                    override fun onBannerClick(bannerAdView: BannerView?) {
                        runOnMain {
                            Log.i(TAG, "Banner clicked: placement=$BANNER_PLACEMENT_ID")
                        }
                    }

                    override fun onBannerFailedToLoad(bannerAdView: BannerView?, errorInfo: BannerErrorInfo?) {
                        runOnMain {
                            lastFailureAtMs = System.currentTimeMillis()
                            val rawCode = errorInfo?.errorCode?.name ?: "UNKNOWN_ERROR"
                            val message = errorInfo?.errorMessage ?: "Unknown banner load error"
                            val noFill = isNoFillError(rawCode, message)
                            val normalizedCode = if (noFill) "NO_FILL" else rawCode

                            if (noFill) {
                                Log.w(
                                    TAG,
                                    "Banner no ad fill: placement=$BANNER_PLACEMENT_ID, " +
                                        "errorCode=$rawCode, errorMessage=$message (deferring retry until reconnect or navigation cooldown)"
                                )
                            } else {
                                Log.e(
                                    TAG,
                                    "Banner loading failed: placement=$BANNER_PLACEMENT_ID, " +
                                        "errorCode=$rawCode, errorMessage=$message, retryAttempt=$retryCount/$MAX_RETRY_ATTEMPTS"
                                )
                            }

                            updateState(
                                status = BannerLoadStatus.FAILED,
                                errorCode = normalizedCode,
                                errorMessage = message,
                                attached = bannerAdView?.parent != null
                            )
                            UnityAdsManager.onBannerStateChanged(
                                loaded = false,
                                statusLabel = if (noFill) "No fill ($BANNER_PLACEMENT_ID)" else "Failed ($rawCode)",
                                logMessage = if (noFill) {
                                    "Banner no fill ($BANNER_PLACEMENT_ID): $message"
                                } else {
                                    "Banner load failed ($BANNER_PLACEMENT_ID): [$rawCode] $message"
                                }
                            )

                            // Only schedule rapid bounded retries for transient errors, not empty ad inventory (NO_FILL)
                            if (!noFill) {
                                scheduleBoundedRetry(rawCode)
                            }
                        }
                    }

                    override fun onBannerLeftApplication(bannerView: BannerView?) {
                        runOnMain {
                            Log.i(TAG, "Banner left application: placement=$BANNER_PLACEMENT_ID")
                        }
                    }
                }
            }
            bannerView = created
            created
        } catch (t: Throwable) {
            val msg = t.localizedMessage ?: t.javaClass.simpleName
            Log.e(TAG, "Banner initialization failed: placement=$BANNER_PLACEMENT_ID, error=$msg", t)
            updateState(
                status = BannerLoadStatus.FAILED,
                errorCode = "INIT_EXCEPTION",
                errorMessage = msg,
                attached = false
            )
            UnityAdsManager.onBannerStateChanged(
                loaded = false,
                statusLabel = "Init error",
                logMessage = "Banner init exception ($BANNER_PLACEMENT_ID): $msg"
            )
            null
        }
    }

    private fun attachViewToContainer(
        context: Context,
        view: BannerView,
        hostContainer: FrameLayout
    ): Boolean {
        return try {
            val widthPx = dpToPx(context, BANNER_WIDTH_DP)
            val heightPx = dpToPx(context, BANNER_HEIGHT_DP)
            val layoutParams = FrameLayout.LayoutParams(widthPx, heightPx, Gravity.CENTER)

            if (view.parent !== hostContainer) {
                (view.parent as? ViewGroup)?.removeView(view)
                hostContainer.removeAllViews()
                hostContainer.addView(view, layoutParams)
                Log.i(
                    TAG,
                    "Banner attached to container: placement=$BANNER_PLACEMENT_ID, " +
                        "measuredTarget=${widthPx}x${heightPx}px (${BANNER_WIDTH_DP}x${BANNER_HEIGHT_DP}dp)"
                )
            } else {
                view.layoutParams = layoutParams
            }
            view.visibility = View.VISIBLE
            _bannerState.update { it.copy(isAttached = true) }
            true
        } catch (t: Throwable) {
            val msg = t.localizedMessage ?: t.javaClass.simpleName
            Log.e(TAG, "Banner display failed during ViewGroup attachment: placement=$BANNER_PLACEMENT_ID, error=$msg", t)
            updateState(
                status = BannerLoadStatus.FAILED,
                errorCode = "DISPLAY_ATTACH_ERROR",
                errorMessage = msg,
                attached = false
            )
            UnityAdsManager.onBannerStateChanged(
                loaded = false,
                statusLabel = "Display error",
                logMessage = "Banner display failed ($BANNER_PLACEMENT_ID): $msg"
            )
            false
        }
    }

    private fun requestBannerLoad(view: BannerView, reason: String) {
        cancelPendingRetry()
        Log.i(
            TAG,
            "Banner load requested: placement=$BANNER_PLACEMENT_ID, reason=$reason, " +
                "attempt=${retryCount + 1}/$MAX_RETRY_ATTEMPTS"
        )
        updateState(
            status = BannerLoadStatus.LOADING,
            errorCode = null,
            errorMessage = null,
            attached = view.parent != null
        )
        UnityAdsManager.onBannerStateChanged(
            loaded = false,
            statusLabel = "Loading ($BANNER_PLACEMENT_ID)...",
            logMessage = "Banner load requested ($BANNER_PLACEMENT_ID)"
        )
        try {
            view.load()
        } catch (t: Throwable) {
            val msg = t.localizedMessage ?: t.javaClass.simpleName
            Log.e(TAG, "Banner load threw exception: placement=$BANNER_PLACEMENT_ID, error=$msg", t)
            updateState(
                status = BannerLoadStatus.FAILED,
                errorCode = "LOAD_EXCEPTION",
                errorMessage = msg,
                attached = view.parent != null
            )
            UnityAdsManager.onBannerStateChanged(
                loaded = false,
                statusLabel = "Load exception",
                logMessage = "Banner load exception ($BANNER_PLACEMENT_ID): $msg"
            )
            scheduleBoundedRetry("LOAD_EXCEPTION")
        }
    }

    private fun scheduleBoundedRetry(errorCode: String) {
        if (!lastKnownOnline) {
            Log.w(TAG, "Skipping banner retry because device is offline (placement=$BANNER_PLACEMENT_ID)")
            return
        }
        val delayMs = nextRetryDelayMs(retryCount)
        if (delayMs == null) {
            Log.w(
                TAG,
                "Banner retry limit reached ($MAX_RETRY_ATTEMPTS/$MAX_RETRY_ATTEMPTS) after $errorCode; " +
                    "stopping retries until reconnect or navigation (placement=$BANNER_PLACEMENT_ID)"
            )
            return
        }

        retryCount++
        cancelPendingRetry()
        Log.i(
            TAG,
            "Scheduling banner recovery retry #$retryCount/$MAX_RETRY_ATTEMPTS in ${delayMs / 1000}s " +
                "(placement=$BANNER_PLACEMENT_ID, lastError=$errorCode)"
        )
        val runnable = Runnable {
            pendingRetryRunnable = null
            if (!lastKnownOnline || !UnityAds.isInitialized) {
                Log.w(TAG, "Deferred banner retry #$retryCount skipped (online=$lastKnownOnline, sdkInit=${UnityAds.isInitialized})")
                return@Runnable
            }
            Log.i(TAG, "Executing scheduled banner recovery retry #$retryCount/$MAX_RETRY_ATTEMPTS (placement=$BANNER_PLACEMENT_ID)")
            // Transition back to IDLE so SharedUnityBannerBar mounts the 320x50 host and calls attachAndEnsureLoaded
            updateState(
                status = BannerLoadStatus.IDLE,
                errorCode = null,
                errorMessage = null,
                attached = false
            )
            val activity = activityRef?.get()
            val container = hostContainerRef?.get()
            val currentView = bannerView
            if (activity != null &&
                !activity.isFinishing &&
                !activity.isDestroyed &&
                container != null &&
                container.isAttachedToWindow &&
                currentView != null
            ) {
                attachViewToContainer(activity, currentView, container)
                requestBannerLoad(currentView, reason = "auto_retry_$retryCount")
            }
        }
        pendingRetryRunnable = runnable
        mainHandler.postDelayed(runnable, delayMs)
    }

    private fun cancelPendingRetry() {
        pendingRetryRunnable?.let { mainHandler.removeCallbacks(it) }
        pendingRetryRunnable = null
    }

    private fun destroyBannerInternal() {
        cancelPendingRetry()
        try {
            bannerView?.let { view ->
                Log.i(TAG, "Destroying shared BannerView cleanly (placement=$BANNER_PLACEMENT_ID)")
                (view.parent as? ViewGroup)?.removeView(view)
                view.listener = null
                view.destroy()
            }
        } catch (t: Throwable) {
            Log.e(TAG, "Error destroying BannerView", t)
        } finally {
            bannerView = null
            hostContainerRef = null
            activityRef = null
            retryCount = 0
            lastFailureAtMs = 0L
            _bannerState.value = UnityBannerState()
        }
    }

    private fun updateState(
        status: BannerLoadStatus,
        errorCode: String?,
        errorMessage: String?,
        attached: Boolean
    ) {
        _bannerState.update {
            it.copy(
                status = status,
                retryAttempt = retryCount,
                lastErrorCode = errorCode,
                lastErrorMessage = errorMessage,
                isAttached = attached
            )
        }
    }

    private fun dpToPx(context: Context, dp: Int): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp.toFloat(),
            context.resources.displayMetrics
        ).toInt().coerceAtLeast(1)

    private fun runOnMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }
}

/**
 * Shared, non-overlapping bottom Unity Banner Bar docked cleanly outside educational content
 * and above the Bottom Navigation Bar (or above system navigation insets on sub-screens).
 *
 * Mounts the AndroidView host with explicit 320dp x 50dp dimensions while loading/loaded so
 * Unity's BannerView always receives a valid attached Window and measured bounds.
 * Collapses cleanly to 0dp when offline or permanently failed so no blank placeholder appears.
 */
@Composable
fun SharedUnityBannerBar(
    visibleOnCurrentScreen: Boolean,
    screenTag: String,
    isOnline: Boolean,
    applySystemNavBarPadding: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val lifecycleOwner = LocalLifecycleOwner.current
    val adsDiagnostics by UnityAdsManager.diagnostics.collectAsStateWithLifecycle()
    val bannerState by UnityBannerManager.bannerState.collectAsStateWithLifecycle()

    // Ensure proper destruction ONLY when Activity is truly destroyed
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_DESTROY) {
                UnityBannerManager.destroyBanner()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val sdkReady = adsDiagnostics.isInitialized || UnityAds.isInitialized
    var postInitSettled by remember { mutableStateOf(false) }

    // Allow Unity Ads SDK's own startup WebView to settle before creating BannerView's WebView
    LaunchedEffect(sdkReady) {
        if (sdkReady && !postInitSettled) {
            delay(UnityBannerManager.POST_INIT_BANNER_DELAY_MS)
            postInitSettled = true
        }
    }

    // Trigger reload automatically when internet returns, SDK initializes, or user navigates after cooldown
    LaunchedEffect(isOnline, sdkReady, postInitSettled, screenTag, visibleOnCurrentScreen) {
        if (visibleOnCurrentScreen) {
            UnityBannerManager.onConnectivityChanged(isOnline, sdkReady, screenTag)
            if (sdkReady && postInitSettled) {
                UnityBannerManager.onSdkInitialized(isOnline, screenTag)
                UnityBannerManager.onScreenNavigated(screenTag, isOnline, sdkReady)
            }
        }
    }

    if (!visibleOnCurrentScreen || activity == null) {
        return
    }

    // Mount the 320x50 host when ready to load, loading, or displaying; collapse cleanly when offline or failed
    val shouldMountHost = isOnline &&
        sdkReady &&
        postInitSettled &&
        (bannerState.status == BannerLoadStatus.IDLE ||
            bannerState.status == BannerLoadStatus.WAITING_FOR_SDK ||
            bannerState.status == BannerLoadStatus.LOADING ||
            bannerState.status == BannerLoadStatus.LOADED ||
            bannerState.status == BannerLoadStatus.SHOWN)

    if (!shouldMountHost) {
        return
    }

    val hostContainer = remember(activity) {
        FrameLayout(activity).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
    }

    DisposableEffect(hostContainer) {
        onDispose {
            UnityBannerManager.detachFromHost(hostContainer)
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(if (applySystemNavBarPadding) Modifier.navigationBarsPadding() else Modifier)
            .testTag("unity_banner_container"),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .height(UnityBannerManager.BANNER_HEIGHT_DP.dp),
                contentAlignment = Alignment.Center
            ) {
                AndroidView(
                    factory = { hostContainer },
                    update = { container ->
                        val status = bannerState.status
                        if (status == BannerLoadStatus.IDLE ||
                            status == BannerLoadStatus.WAITING_FOR_SDK ||
                            status == BannerLoadStatus.LOADED ||
                            status == BannerLoadStatus.SHOWN
                        ) {
                            UnityBannerManager.attachAndEnsureLoaded(
                                activity = activity,
                                hostContainer = container,
                                isOnline = isOnline,
                                isSdkInitialized = sdkReady,
                                screenTag = screenTag
                            )
                        }
                    },
                    modifier = Modifier
                        .width(UnityBannerManager.BANNER_WIDTH_DP.dp)
                        .height(UnityBannerManager.BANNER_HEIGHT_DP.dp)
                        .testTag("unity_banner_android_view")
                )
            }
        }
    }
}
