package com.noktah.island.service

import android.accessibilityservice.AccessibilityService
import android.app.Notification
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.noktah.island.IslandConfig
import com.noktah.island.ui.IslandPill
import com.noktah.island.ui.NoktahIslandEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Pengaturan perilaku & tampilan kaca real-time yang langsung mengontrol Dynamic Island asli */
data class IslandRuntimePrefs(
    val enableCall: Boolean = true,
    val enableMessage: Boolean = true,
    val enableOtp: Boolean = true,
    val enableMedia: Boolean = true,
    val enableSystem: Boolean = true,
    val hideMessageContent: Boolean = false,
    val autoHideSeconds: Int = 6,
    val glassOpacity: Float = 0.86f,
    val glowStrength: Float = 0.60f,
    val styleIndex: Int = 0 // 0 = Liquid Glass, 1 = Ice Glow, 2 = Minimal
)

object IslandStateHolder {
    private val _activeEvent = MutableStateFlow<NoktahIslandEvent>(NoktahIslandEvent.Idle)
    val activeEvent: StateFlow<NoktahIslandEvent> = _activeEvent.asStateFlow()

    private val _config = MutableStateFlow(IslandConfig())
    val config: StateFlow<IslandConfig> = _config.asStateFlow()

    private val _runtimePrefs = MutableStateFlow(IslandRuntimePrefs())
    val runtimePrefs: StateFlow<IslandRuntimePrefs> = _runtimePrefs.asStateFlow()

    private val mainHandler = Handler(Looper.getMainLooper())
    private var autoHideRunnable: Runnable? = null

    fun emit(event: NoktahIslandEvent, autoHide: Boolean = true) {
        _activeEvent.value = event
        autoHideRunnable?.let { mainHandler.removeCallbacks(it) }

        if (autoHide && event !is NoktahIslandEvent.Idle && event !is NoktahIslandEvent.Call && event !is NoktahIslandEvent.Media) {
            val delayMs = (_runtimePrefs.value.autoHideSeconds.coerceIn(2, 20)) * 1000L
            val runnable = Runnable { _activeEvent.value = NoktahIslandEvent.Idle }
            autoHideRunnable = runnable
            mainHandler.postDelayed(runnable, delayMs)
        }
    }

    fun updateConfig(newConfig: IslandConfig) { _config.value = newConfig }
    fun updateRuntimePrefs(prefs: IslandRuntimePrefs) { _runtimePrefs.value = prefs }
    fun clear() {
        autoHideRunnable?.let { mainHandler.removeCallbacks(it) }
        _activeEvent.value = NoktahIslandEvent.Idle
    }
}

private object OverlaySingleton {
    var activeView: View? = null
}

private class OverlayLifecycleOwner : LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner {
    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry

    fun onCreate() {
        savedStateController.performRestore(null)
        lifecycleRegistry.currentState = Lifecycle.State.RESUMED
    }

    fun onDestroy() {
        lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
        store.clear()
    }
}

class IslandOverlayController(
    private val context: Context,
    private val useAccessibilityOverlay: Boolean
) {
    private val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val mainHandler = Handler(Looper.getMainLooper())
    private var overlayView: ComposeView? = null
    private var lifecycleOwner: OverlayLifecycleOwner? = null
    private var params: WindowManager.LayoutParams? = null

    private fun dpToPx(dp: Int): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp.toFloat(),
            context.resources.displayMetrics
        ).toInt()

    fun show() {
        mainHandler.post {
            if (overlayView != null) {
                updatePosition(IslandStateHolder.config.value)
                overlayView?.visibility = View.VISIBLE
                return@post
            }
            if (OverlaySingleton.activeView != null) return@post
            if (!useAccessibilityOverlay && !Settings.canDrawOverlays(context)) return@post

            val owner = OverlayLifecycleOwner().also { it.onCreate() }
            lifecycleOwner = owner

            val cfg = IslandStateHolder.config.value
            val overlayType = if (useAccessibilityOverlay) {
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY
            } else {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            }

            val lp = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                overlayType,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                x = dpToPx(cfg.offsetX)
                y = dpToPx(cfg.offsetY)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    layoutInDisplayCutoutMode =
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            }

            val view = ComposeView(context).apply {
                setViewTreeLifecycleOwner(owner)
                setViewTreeViewModelStoreOwner(owner)
                setViewTreeSavedStateRegistryOwner(owner)
                setContent {
                    val event by IslandStateHolder.activeEvent.collectAsState()
                    val currentCfg by IslandStateHolder.config.collectAsState()
                    IslandPill(
                        event = event,
                        compactWidthDp = currentCfg.widthDp.dp,
                        compactHeightDp = currentCfg.heightDp.dp,
                        expandedWidthDp = 344.dp,
                        startExpanded = event !is NoktahIslandEvent.Idle
                    )
                }
            }

            runCatching {
                wm.addView(view, lp)
                overlayView = view
                params = lp
                OverlaySingleton.activeView = view
            }
        }
    }

    fun updatePosition(cfg: IslandConfig) {
        mainHandler.post {
            val view = overlayView ?: return@post
            val lp = params ?: return@post
            lp.x = dpToPx(cfg.offsetX)
            lp.y = dpToPx(cfg.offsetY)
            runCatching { wm.updateViewLayout(view, lp) }
        }
    }

    fun setVisible(visible: Boolean) {
        mainHandler.post {
            overlayView?.visibility = if (visible) View.VISIBLE else View.GONE
        }
    }

    fun hide() {
        mainHandler.post {
            overlayView?.let { v ->
                if (OverlaySingleton.activeView === v) OverlaySingleton.activeView = null
                runCatching { wm.removeView(v) }
            }
            overlayView = null
            lifecycleOwner?.onDestroy()
            lifecycleOwner = null
        }
    }
}

class IslandNotificationService : NotificationListenerService() {
    private var overlayController: IslandOverlayController? = null
    private val otpRegex = Regex("""\b\d{4,8}\b""")
    private val otpKeywords = listOf("otp", "kode", "code", "verifikasi", "verification", "pin", "sandi")

    override fun onListenerConnected() {
        super.onListenerConnected()
        overlayController = IslandOverlayController(this, useAccessibilityOverlay = false)
        overlayController?.show()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName == packageName) return

        val prefs = IslandStateHolder.runtimePrefs.value
        val notification = sbn.notification
        val extras = notification.extras
        val title = extras.getString(Notification.EXTRA_TITLE).orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val category = notification.category

        // 1. Panggilan masuk asli
        if (category == Notification.CATEGORY_CALL && title.isNotBlank()) {
            if (!prefs.enableCall) return
            IslandStateHolder.emit(
                NoktahIslandEvent.Call(
                    caller = title,
                    durationLabel = "Berdering",
                    onAnswer = { runCatching { notification.contentIntent?.send() } }
                ),
                autoHide = false
            )
            overlayController?.show()
            return
        }

        // 2. Musik / Media asli (Spotify, YouTube Music, dll.)
        if (category == Notification.CATEGORY_TRANSPORT || extras.containsKey(Notification.EXTRA_MEDIA_SESSION)) {
            if (!prefs.enableMedia) return
            val artist = text.ifBlank { "Pemutar Media" }
            IslandStateHolder.emit(
                NoktahIslandEvent.Media(
                    title = title.ifBlank { "Sedang Diputar" },
                    artist = artist,
                    isPlaying = true,
                    onTogglePlay = { runCatching { notification.contentIntent?.send() } }
                ),
                autoHide = false
            )
            overlayController?.show()
            return
        }

        // 3. Deteksi OTP asli + sekali ketuk salin ke clipboard
        val combinedLower = "$title $text".lowercase()
        val hasOtpKeyword = otpKeywords.any { it in combinedLower }
        val otpMatch = if (hasOtpKeyword) otpRegex.find(text)?.value else null
        if (otpMatch != null && prefs.enableOtp) {
            IslandStateHolder.emit(
                NoktahIslandEvent.SystemStatus(
                    label = "OTP • $otpMatch",
                    detail = "Ketuk Island untuk salin kode",
                    accent = Color(0xFF83E6FF)
                ),
                autoHide = true
            )
            copyOtpToClipboard(otpMatch)
            overlayController?.show()
            return
        }

        // 4. Pesan & notifikasi umum (hormati toggle sembunyikan isi pesan)
        if ((title.isNotBlank() || text.isNotBlank()) && prefs.enableMessage) {
            val safeBody = if (prefs.hideMessageContent) "Pesan baru masuk" else text
            IslandStateHolder.emit(
                NoktahIslandEvent.Message(
                    sender = title.ifBlank { "Notifikasi" },
                    text = safeBody,
                    onOpenApp = { runCatching { notification.contentIntent?.send() } }
                ),
                autoHide = true
            )
            overlayController?.show()
        }
    }

    private fun copyOtpToClipboard(code: String) {
        Handler(Looper.getMainLooper()).post {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("OTP Noktah", code))
            Toast.makeText(this, "Kode OTP $code disalin", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        if (sbn.packageName == packageName) return
        val current = IslandStateHolder.activeEvent.value
        if (current !is NoktahIslandEvent.Idle) {
            IslandStateHolder.clear()
        }
    }

    override fun onListenerDisconnected() {
        overlayController?.hide()
        super.onListenerDisconnected()
    }
}

class IslandAccessibilityService : AccessibilityService() {
    private var overlayController: IslandOverlayController? = null

    private val bankingPackages = setOf(
        "id.co.bri.brimo",
        "com.bca",
        "id.bmri.livin",
        "id.bni.wondr",
        "src.com.bni",
        "com.jago.digitalBanking"
    )

    override fun onServiceConnected() {
        super.onServiceConnected()
        overlayController = IslandOverlayController(this, useAccessibilityOverlay = true)
        overlayController?.show()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        val cfg = IslandStateHolder.config.value

        if (cfg.bankingPauseEnabled && pkg in bankingPackages) {
            overlayController?.setVisible(false)
        } else {
            overlayController?.setVisible(true)
        }
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        overlayController?.hide()
        super.onDestroy()
    }
}
