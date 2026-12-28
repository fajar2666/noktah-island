package com.noktah.island.service

import android.accessibilityservice.AccessibilityService
import android.app.Notification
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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

/**
 * Penyimpanan event 100% di RAM (tidak pernah ditulis ke disk atau dikirim ke internet).
 */
object IslandStateHolder {
    private val _activeEvent = MutableStateFlow<NoktahIslandEvent>(NoktahIslandEvent.Idle)
    val activeEvent: StateFlow<NoktahIslandEvent> = _activeEvent.asStateFlow()

    private val _config = MutableStateFlow(IslandConfig())
    val config: StateFlow<IslandConfig> = _config.asStateFlow()

    fun emit(event: NoktahIslandEvent) {
        _activeEvent.value = event
    }

    fun updateConfig(newConfig: IslandConfig) {
        _config.value = newConfig
    }

    fun clear() {
        _activeEvent.value = NoktahIslandEvent.Idle
    }
}

/**
 * Lifecycle owner ringan agar Jetpack Compose bisa dirender di atas WindowManager.
 */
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

/**
 * Penggambar overlay pill hitam-emas langsung di sekitar lubang kamera (punch-hole).
 */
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
                        expandedWidthDp = 330.dp,
                        startExpanded = event !is NoktahIslandEvent.Idle
                    )
                }
            }

            runCatching {
                wm.addView(view, lp)
                overlayView = view
                params = lp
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
            overlayView?.let { runCatching { wm.removeView(it) } }
            overlayView = null
            lifecycleOwner?.onDestroy()
            lifecycleOwner = null
        }
    }
}

/**
 * Menangkap notifikasi pesan & panggilan untuk ditampilkan ke Dynamic Island Noktah.
 */
class IslandNotificationService : NotificationListenerService() {
    private var overlayController: IslandOverlayController? = null

    override fun onListenerConnected() {
        super.onListenerConnected()
        overlayController = IslandOverlayController(this, useAccessibilityOverlay = false)
        overlayController?.show()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName == packageName) return
        val extras = sbn.notification.extras
        val title = extras.getString(Notification.EXTRA_TITLE).orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val category = sbn.notification.category

        if (category == Notification.CATEGORY_CALL && title.isNotBlank()) {
            IslandStateHolder.emit(
                NoktahIslandEvent.Call(caller = title, durationLabel = "Berdering")
            )
            overlayController?.show()
            return
        }

        if (title.isNotBlank() || text.isNotBlank()) {
            IslandStateHolder.emit(
                NoktahIslandEvent.Message(
                    sender = title.ifBlank { "Notifikasi" },
                    text = text,
                    onOpenApp = {
                        runCatching { sbn.notification.contentIntent?.send() }
                    }
                )
            )
            overlayController?.show()
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        if (sbn.packageName == packageName) return
        IslandStateHolder.clear()
    }

    override fun onListenerDisconnected() {
        overlayController?.hide()
        super.onListenerDisconnected()
    }
}

/**
 * Menggambar pill di atas status bar & menyembunyikan otomatis saat aplikasi m-banking dibuka.
 */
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
