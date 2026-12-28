package com.noktah.island

import android.Manifest
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.noktah.island.service.IslandOverlayController
import com.noktah.island.service.IslandStateHolder
import com.noktah.island.ui.NoktahColors
import com.noktah.island.ui.NoktahHomeScreen
import com.noktah.island.ui.NoktahIslandEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

val Context.noktahDataStore: DataStore<Preferences> by preferencesDataStore(name = "noktah_config")

data class IslandConfig(
    val offsetX: Int = 0,
    val offsetY: Int = 6,
    val widthDp: Int = 128,
    val heightDp: Int = 34,
    val bankingPauseEnabled: Boolean = true
)

class IslandConfigStore(private val context: Context) {
    private object Keys {
        val OFFSET_X = intPreferencesKey("offset_x")
        val OFFSET_Y = intPreferencesKey("offset_y")
        val WIDTH_DP = intPreferencesKey("width_dp")
        val HEIGHT_DP = intPreferencesKey("height_dp")
        val BANKING_PAUSE = booleanPreferencesKey("banking_pause_enabled")
    }

    val configFlow: Flow<IslandConfig> = context.noktahDataStore.data.map { prefs ->
        IslandConfig(
            offsetX = prefs[Keys.OFFSET_X] ?: 0,
            offsetY = prefs[Keys.OFFSET_Y] ?: 6,
            widthDp = prefs[Keys.WIDTH_DP] ?: 128,
            heightDp = prefs[Keys.HEIGHT_DP] ?: 34,
            bankingPauseEnabled = prefs[Keys.BANKING_PAUSE] ?: true
        )
    }

    suspend fun saveCalibration(offsetX: Int, offsetY: Int, widthDp: Int, heightDp: Int) {
        context.noktahDataStore.edit { prefs ->
            prefs[Keys.OFFSET_X] = offsetX
            prefs[Keys.OFFSET_Y] = offsetY
            prefs[Keys.WIDTH_DP] = widthDp
            prefs[Keys.HEIGHT_DP] = heightDp
        }
    }

    suspend fun setBankingPause(enabled: Boolean) {
        context.noktahDataStore.edit { prefs ->
            prefs[Keys.BANKING_PAUSE] = enabled
        }
    }
}

object PermissionChecker {
    fun hasNotificationAccess(context: Context): Boolean =
        NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)

    fun hasOverlayPermission(context: Context): Boolean =
        Settings.canDrawOverlays(context)

    fun hasPostNotification(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else true

    fun hasBatteryExemption(context: Context): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    fun hasAccessibilityEnabled(context: Context): Boolean {
        val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        val enabledServices = am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
        return enabledServices.any { it.resolveInfo.serviceInfo.packageName == context.packageName }
    }
}

class MainActivity : ComponentActivity() {
    private lateinit var configStore: IslandConfigStore
    private lateinit var previewOverlay: IslandOverlayController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configStore = IslandConfigStore(applicationContext)
        previewOverlay = IslandOverlayController(applicationContext, useAccessibilityOverlay = false)

        setContent {
            val colorScheme = darkColorScheme(
                primary = NoktahColors.Gold,
                onPrimary = NoktahColors.PitchBlack,
                background = NoktahColors.PitchBlack,
                surface = NoktahColors.CharcoalSurface,
                onBackground = NoktahColors.TextPrimary,
                onSurface = NoktahColors.TextPrimary
            )

            MaterialTheme(colorScheme = colorScheme) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding(),
                    color = NoktahColors.PitchBlack
                ) {
                    val scope = rememberCoroutineScope()
                    val lifecycleOwner = LocalLifecycleOwner.current

                    var notifAccess by remember { mutableStateOf(PermissionChecker.hasNotificationAccess(this)) }
                    var overlay by remember { mutableStateOf(PermissionChecker.hasOverlayPermission(this)) }
                    var postNotif by remember { mutableStateOf(PermissionChecker.hasPostNotification(this)) }
                    var battery by remember { mutableStateOf(PermissionChecker.hasBatteryExemption(this)) }
                    var accessibility by remember { mutableStateOf(PermissionChecker.hasAccessibilityEnabled(this)) }

                    DisposableEffect(lifecycleOwner) {
                        val observer = LifecycleEventObserver { _, event ->
                            if (event == Lifecycle.Event.ON_RESUME) {
                                notifAccess = PermissionChecker.hasNotificationAccess(this@MainActivity)
                                overlay = PermissionChecker.hasOverlayPermission(this@MainActivity)
                                postNotif = PermissionChecker.hasPostNotification(this@MainActivity)
                                battery = PermissionChecker.hasBatteryExemption(this@MainActivity)
                                accessibility = PermissionChecker.hasAccessibilityEnabled(this@MainActivity)
                            }
                        }
                        lifecycleOwner.lifecycle.addObserver(observer)
                        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                    }

                    NoktahHomeScreen(
                        hasNotificationAccess = notifAccess,
                        hasOverlayPermission = overlay,
                        hasPostNotification = postNotif,
                        hasAccessibilityEnabled = accessibility,
                        hasBatteryExemption = battery,
                        onTestIsland = { testEvent: NoktahIslandEvent ->
                            IslandStateHolder.emit(testEvent)
                            if (testEvent is NoktahIslandEvent.Idle) {
                                previewOverlay.setVisible(false)
                            } else {
                                previewOverlay.show()
                            }
                        },
                        onConfigChanged = { x, y, w, h ->
                            val updated = IslandStateHolder.config.value.copy(
                                offsetX = x,
                                offsetY = y,
                                widthDp = w,
                                heightDp = h
                            )
                            IslandStateHolder.updateConfig(updated)
                            previewOverlay.updatePosition(updated)
                            scope.launch { configStore.saveCalibration(x, y, w, h) }
                        },
                        onToggleBankingPause = { enabled ->
                            val updated = IslandStateHolder.config.value.copy(bankingPauseEnabled = enabled)
                            IslandStateHolder.updateConfig(updated)
                            scope.launch { configStore.setBankingPause(enabled) }
                        }
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        previewOverlay.hide()
        super.onDestroy()
    }
}
