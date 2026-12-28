package com.noktah.island.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Palet Resmi Noktah v2 — Liquid Glass Midnight Navy
private object GlassPalette {
    val NavyBgTop = Color(0xFF101933)
    val NavyBgMid = Color(0xFF090D19)
    val NavyBgBottom = Color(0xFF05070E)
    val IceBlue = Color(0xFF83E6FF)
    val Lavender = Color(0xFFB8A8FF)
    val GlassTop = Color(0x88212C4A)
    val GlassBottom = Color(0x66121728)
    val GlassRimTop = Color(0x55FFFFFF)
    val GlassRimBottom = Color(0x14FFFFFF)
    val SoftText = Color(0xB3E8EEF9)
    val MutedText = Color(0x80B7C3DB)
}

private enum class NoktahTab(val label: String, val icon: ImageVector) {
    BERANDA("Beranda", Icons.Rounded.Home),
    SALAT("Salat", Icons.Rounded.Bedtime),
    TAMPILAN("Tampilan", Icons.Rounded.Palette),
    AIR("Air", Icons.Rounded.WaterDrop),
    LAINNYA("Lainnya", Icons.Rounded.MoreHoriz)
}

private enum class PreviewScenario(val label: String) {
    MUSIK("Musik"),
    PESAN("Pesan"),
    PANGGILAN("Panggilan"),
    SALAT("Salat"),
    RAMADAN("Ramadan"),
    AIR("Minum Air"),
    OTP("OTP"),
    WIFI("Wi-Fi"),
    IDLE("Idle")
}

private data class CitySchedule(
    val name: String,
    val tz: String,
    val imsak: String,
    val subuh: String,
    val dzuhur: String,
    val ashar: String,
    val maghrib: String,
    val isya: String
)

private val indonesianCities = listOf(
    CitySchedule("Kolaka", "WITA", "04:28", "04:38", "12:04", "15:24", "18:10", "19:21"),
    CitySchedule("Kendari", "WITA", "04:24", "04:34", "12:00", "15:20", "18:06", "19:17"),
    CitySchedule("Makassar", "WITA", "04:36", "04:46", "12:12", "15:32", "18:18", "19:29"),
    CitySchedule("Jakarta", "WIB", "04:30", "04:40", "11:58", "15:18", "18:02", "19:14"),
    CitySchedule("Surabaya", "WIB", "04:08", "04:18", "11:36", "14:56", "17:40", "18:52"),
    CitySchedule("Bandung", "WIB", "04:26", "04:36", "11:54", "15:14", "17:58", "19:10"),
    CitySchedule("Yogyakarta", "WIB", "04:14", "04:24", "11:42", "15:02", "17:46", "18:58")
)

private data class PermissionStep(
    val title: String,
    val description: String,
    val isGranted: Boolean,
    val onOpenSetting: () -> Unit
)

@Composable
private fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Int = 24,
    accentBorder: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.verticalGradient(listOf(GlassPalette.GlassTop, GlassPalette.GlassBottom))
            )
            .border(
                width = 0.9.dp,
                brush = Brush.verticalGradient(
                    if (accentBorder) listOf(GlassPalette.IceBlue.copy(alpha = 0.65f), GlassPalette.Lavender.copy(alpha = 0.25f))
                    else listOf(GlassPalette.GlassRimTop, GlassPalette.GlassRimBottom)
                ),
                shape = shape
            )
            .padding(16.dp),
        content = content
    )
}

@Composable
fun NoktahHomeScreen(
    hasNotificationAccess: Boolean,
    hasOverlayPermission: Boolean,
    hasPostNotification: Boolean,
    hasAccessibilityEnabled: Boolean,
    hasBatteryExemption: Boolean,
    onTestIsland: (NoktahIslandEvent) -> Unit,
    onConfigChanged: (offsetX: Int, offsetY: Int, widthDp: Int, heightDp: Int) -> Unit,
    onToggleBankingPause: (Boolean) -> Unit
) {
    val context = LocalContext.current

    var activeTab by remember { mutableStateOf(NoktahTab.BERANDA) }
    var islandEnabled by remember { mutableStateOf(true) }
    var scenario by remember { mutableStateOf(PreviewScenario.MUSIK) }

    // Tampilan & Kalibrasi
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(6f) }
    var pillWidth by remember { mutableFloatStateOf(148f) }
    var pillHeight by remember { mutableFloatStateOf(36f) }
    var opacityPercent by remember { mutableFloatStateOf(86f) }
    var glowStrength by remember { mutableFloatStateOf(60f) }
    var selectedStyle by remember { mutableIntStateOf(0) }
    var showLyrics by remember { mutableStateOf(true) }

    // Modul Beranda
    var enableCall by remember { mutableStateOf(true) }
    var enableMessage by remember { mutableStateOf(true) }
    var enableOtp by remember { mutableStateOf(true) }
    var enableMedia by remember { mutableStateOf(true) }
    var enableBattery by remember { mutableStateOf(true) }
    var bankingPauseEnabled by remember { mutableStateOf(true) }

    // Salat & Ramadan Mode (sesuai keputusan: otomatis tapi bisa dimatikan manual, semua waktu salat)
    var selectedCityIdx by remember { mutableIntStateOf(0) }
    val city = indonesianCities[selectedCityIdx]
    var allPrayerReminder by remember { mutableStateOf(true) }
    var ramadanAutoMode by remember { mutableStateOf(true) }
    var ramadanManualEnabled by remember { mutableStateOf(true) }

    // Minum Air (sesuai keputusan: sebelum & sesudah waktu puasa saat Ramadan)
    var waterMl by remember { mutableIntStateOf(1000) }
    val waterTargetMl = 2000
    var waterIntervalHours by remember { mutableFloatStateOf(2f) }
    var waterReminderActive by remember { mutableStateOf(true) }

    val previewEvent = remember(scenario, showLyrics, city, waterMl) {
        when (scenario) {
            PreviewScenario.MUSIK -> NoktahIslandEvent.Media(
                title = "Midnight City",
                artist = "Music Player • Preview",
                lyricLine = if (showLyrics) "Waiting in a car..." else null,
                progress = 0.56f,
                elapsedLabel = "2:42",
                remainingLabel = "-2:02",
                isPlaying = true
            )
            PreviewScenario.PESAN -> NoktahIslandEvent.Message("Ria", "Aku tunggu di lobi ya, sudah sampai?")
            PreviewScenario.PANGGILAN -> NoktahIslandEvent.Call("Ibu", "02:47")
            PreviewScenario.SALAT -> NoktahIslandEvent.SystemStatus(
                "Maghrib • ${city.name}",
                "${city.maghrib} ${city.tz} (01:25:40 lagi)",
                GlassPalette.IceBlue
            )
            PreviewScenario.RAMADAN -> NoktahIslandEvent.SystemStatus(
                "Menuju Berbuka",
                "00:29:59 • Selamat Berbuka Puasa!",
                GlassPalette.Lavender
            )
            PreviewScenario.AIR -> NoktahIslandEvent.SystemStatus(
                "Waktunya minum air!",
                "${waterMl / 250} / ${waterTargetMl / 250} gelas hari ini",
                GlassPalette.IceBlue
            )
            PreviewScenario.OTP -> NoktahIslandEvent.SystemStatus("Kode OTP • Bank", "482913 — sekali ketuk salin", Color.White)
            PreviewScenario.WIFI -> NoktahIslandEvent.SystemStatus("Wi-Fi", "Tersambung ke jaringan", GlassPalette.IceBlue)
            PreviewScenario.IDLE -> NoktahIslandEvent.Idle
        }
    }

    val permissionSteps = remember(
        hasNotificationAccess,
        hasOverlayPermission,
        hasPostNotification,
        hasAccessibilityEnabled,
        hasBatteryExemption
    ) {
        listOf(
            PermissionStep("Akses Notifikasi", "Membaca notifikasi yang diizinkan. 100% di RAM.", hasNotificationAccess) {
                context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            },
            PermissionStep("Tampil di Atas Aplikasi Lain", "Memunculkan Island di atas aplikasi lain.", hasOverlayPermission) {
                context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}")))
            },
            PermissionStep("Izin Notifikasi", "Menampilkan notifikasi layanan & pengingat.", hasPostNotification) {
                openAppDetails(context)
            },
            PermissionStep("Baterai Tanpa Batasan", "Menjaga Island & jadwal salat tetap akurat.", hasBatteryExemption) {
                context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
            },
            PermissionStep("Aksesibilitas (Opsional)", "Meletakkan pill tepat di atas status bar. Tidak membaca layar.", hasAccessibilityEnabled) {
                context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        )
    }
    val completedCount = permissionSteps.count { it.isGranted }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(GlassPalette.NavyBgTop, GlassPalette.NavyBgMid, GlassPalette.NavyBgBottom)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (activeTab == NoktahTab.BERANDA) "NOKTAH" else activeTab.label,
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = when (activeTab) {
                            NoktahTab.BERANDA -> "Your Screen. Your Island."
                            NoktahTab.SALAT -> "Jadwal ${city.name} (${city.tz}) • Metode Kemenag"
                            NoktahTab.TAMPILAN -> "Kustomisasi Liquid Glass"
                            NoktahTab.AIR -> "Target harian ${waterTargetMl / 250} gelas (${waterTargetMl} ml)"
                            NoktahTab.LAINNYA -> "Izin, Privasi & Informasi"
                        },
                        color = GlassPalette.IceBlue.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                when (activeTab) {
                    NoktahTab.BERANDA -> Switch(
                        checked = islandEnabled,
                        onCheckedChange = {
                            islandEnabled = it
                            if (!it) onTestIsland(NoktahIslandEvent.Idle)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = GlassPalette.NavyBgMid,
                            checkedTrackColor = GlassPalette.IceBlue,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = Color(0x44324163)
                        )
                    )
                    NoktahTab.LAINNYA -> Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(GlassPalette.IceBlue.copy(alpha = 0.16f))
                            .border(0.8.dp, GlassPalette.IceBlue.copy(alpha = 0.5f), CircleShape)
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text("$completedCount/${permissionSteps.size}", color = GlassPalette.IceBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    else -> Unit
                }
            }

            // Tab Contents
            when (activeTab) {
                NoktahTab.BERANDA -> {
                    // Live Preview Box
                    LiquidGlassCard(accentBorder = true) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("09:41", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = if (islandEnabled) "ISLAND ACTIVE" else "PAUSED",
                                color = if (islandEnabled) GlassPalette.IceBlue else GlassPalette.MutedText,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Text("5G 89%", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
                        }
                        Spacer(Modifier.height(10.dp))
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            IslandPill(
                                event = if (islandEnabled) previewEvent else NoktahIslandEvent.Idle,
                                compactWidthDp = pillWidth.dp,
                                compactHeightDp = pillHeight.dp,
                                expandedWidthDp = 308.dp
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Ketuk Island di atas untuk simulasi buka/tutup",
                            color = GlassPalette.MutedText,
                            fontSize = 11.sp,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }

                    // Chip skenario
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PreviewScenario.entries.forEach { item ->
                            val active = scenario == item
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (active) GlassPalette.IceBlue else Color(0x551F2A44))
                                    .border(
                                        0.8.dp,
                                        if (active) GlassPalette.IceBlue else Color(0x33FFFFFF),
                                        CircleShape
                                    )
                                    .clickable { scenario = item }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    item.label,
                                    color = if (active) GlassPalette.NavyBgMid else Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }

                    // Action Row
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(listOf(GlassPalette.IceBlue, GlassPalette.Lavender))
                                )
                                .clickable {
                                    islandEnabled = true
                                    onTestIsland(previewEvent)
                                },
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = GlassPalette.NavyBgMid, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Coba di Island", color = GlassPalette.NavyBgMid, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color(0x551F2A44))
                                .border(0.8.dp, Color(0x44FFFFFF), CircleShape)
                                .clickable { onTestIsland(NoktahIslandEvent.Idle) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Tutup", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }

                    SectionHeading("Modul Utama")
                    LiquidGlassCard {
                        GlassToggle(Icons.Rounded.Call, "Panggilan Masuk", "Durasi berjalan & tombol angkat/tolak", enableCall) { enableCall = it }
                        ThinGlassDivider()
                        GlassToggle(Icons.Rounded.ChatBubbleOutline, "Notifikasi & Pesan", "Balas cepat chat dari Island", enableMessage) { enableMessage = it }
                        ThinGlassDivider()
                        GlassToggle(Icons.Rounded.MusicNote, "Pemutar Musik", "Sampul album, waveform & lirik lokal", enableMedia) { enableMedia = it }
                        ThinGlassDivider()
                        GlassToggle(Icons.Rounded.Key, "Kode OTP", "Tampil jelas & diproses lokal di RAM", enableOtp) { enableOtp = it }
                        ThinGlassDivider()
                        GlassToggle(Icons.Rounded.BatterySaver, "Baterai & Wi-Fi", "Status cas, baterai lemah & koneksi", enableBattery) { enableBattery = it }
                    }
                }

                NoktahTab.SALAT -> {
                    // Countdown Next Prayer
                    LiquidGlassCard(accentBorder = true) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Waktu Salat Berikutnya", color = GlassPalette.IceBlue, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            Text("Aktif", color = NoktahColors.Success, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("Maghrib • ${city.maghrib} ${city.tz}", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        Text("01:25:40 menuju waktu salat", color = GlassPalette.Lavender, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(GlassPalette.IceBlue.copy(alpha = 0.18f))
                                .border(0.8.dp, GlassPalette.IceBlue.copy(alpha = 0.45f), CircleShape)
                                .clickable {
                                    onTestIsland(
                                        NoktahIslandEvent.SystemStatus(
                                            "Maghrib • ${city.name}",
                                            "${city.maghrib} ${city.tz} (01:25:40)",
                                            GlassPalette.IceBlue
                                        )
                                    )
                                }
                                .padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = GlassPalette.IceBlue, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Simulasi di Island", color = GlassPalette.IceBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Pilih Kota
                    SectionHeading("Kota Tempat Tinggal")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        indonesianCities.forEachIndexed { idx, item ->
                            val selected = selectedCityIdx == idx
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (selected) GlassPalette.IceBlue else Color(0x551F2A44))
                                    .border(0.8.dp, if (selected) GlassPalette.IceBlue else Color(0x33FFFFFF), CircleShape)
                                    .clickable { selectedCityIdx = idx }
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = if (selected) GlassPalette.NavyBgMid else GlassPalette.IceBlue,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(item.name, color = if (selected) GlassPalette.NavyBgMid else Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    // Jadwal 5 waktu + Imsak
                    LiquidGlassCard {
                        PrayerRow("Imsak", city.imsak, city.tz, GlassPalette.Lavender)
                        ThinGlassDivider()
                        PrayerRow("Subuh", city.subuh, city.tz)
                        ThinGlassDivider()
                        PrayerRow("Dzuhur", city.dzuhur, city.tz)
                        ThinGlassDivider()
                        PrayerRow("Ashar", city.ashar, city.tz)
                        ThinGlassDivider()
                        PrayerRow("Maghrib", city.maghrib, city.tz, GlassPalette.IceBlue)
                        ThinGlassDivider()
                        PrayerRow("Isya", city.isya, city.tz)
                    }

                    // Pengaturan Salat & Ramadan Mode
                    SectionHeading("Ramadan Mode & Pengingat")
                    LiquidGlassCard {
                        GlassToggle(
                            Icons.Rounded.Bedtime,
                            "Pengingat Semua Waktu Salat",
                            "Muncul di Island pada Subuh, Dzuhur, Ashar, Maghrib & Isya.",
                            allPrayerReminder
                        ) { allPrayerReminder = it }
                        ThinGlassDivider()
                        GlassToggle(
                            Icons.Rounded.Bedtime,
                            "Ramadan Mode Otomatis",
                            "Otomatis aktif saat Ramadan (bisa dimatikan manual).",
                            ramadanAutoMode
                        ) { ramadanAutoMode = it }
                        if (ramadanAutoMode) {
                            ThinGlassDivider()
                            GlassToggle(
                                Icons.Rounded.CheckCircle,
                                "Status Ramadan Mode",
                                "Countdown berbuka 30 menit + sapaan Maghrib.",
                                ramadanManualEnabled
                            ) { ramadanManualEnabled = it }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(GlassPalette.Lavender.copy(alpha = 0.16f))
                                .border(0.8.dp, GlassPalette.Lavender.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                .clickable {
                                    onTestIsland(
                                        NoktahIslandEvent.SystemStatus(
                                            "Selamat Berbuka Puasa!",
                                            "Alhamdulillah, waktu Maghrib telah tiba.",
                                            GlassPalette.Lavender
                                        )
                                    )
                                }
                                .padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Coba Sapaan Berbuka di Island", color = GlassPalette.Lavender, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                NoktahTab.TAMPILAN -> {
                    SectionHeading("Gaya Island")
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Liquid Glass", "Ice Glow", "Minimal").forEachIndexed { idx, label ->
                            val selected = selectedStyle == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (selected) GlassPalette.IceBlue else Color(0x551F2A44))
                                    .border(0.8.dp, if (selected) GlassPalette.IceBlue else Color(0x33FFFFFF), RoundedCornerShape(14.dp))
                                    .clickable { selectedStyle = idx }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label, color = if (selected) GlassPalette.NavyBgMid else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }

                    SectionHeading("Ukuran & Posisi")
                    LiquidGlassCard {
                        GlassSlider("Posisi Horizontal (X)", offsetX, -60f..60f, "${offsetX.toInt()} dp") {
                            offsetX = it
                            onConfigChanged(offsetX.toInt(), offsetY.toInt(), pillWidth.toInt(), pillHeight.toInt())
                        }
                        GlassSlider("Posisi Vertikal (Y)", offsetY, 0f..36f, "${offsetY.toInt()} dp") {
                            offsetY = it
                            onConfigChanged(offsetX.toInt(), offsetY.toInt(), pillWidth.toInt(), pillHeight.toInt())
                        }
                        GlassSlider("Lebar Island", pillWidth, 96f..190f, "${pillWidth.toInt()} dp") {
                            pillWidth = it
                            onConfigChanged(offsetX.toInt(), offsetY.toInt(), pillWidth.toInt(), pillHeight.toInt())
                        }
                        GlassSlider("Tinggi Island", pillHeight, 26f..48f, "${pillHeight.toInt()} dp") {
                            pillHeight = it
                            onConfigChanged(offsetX.toInt(), offsetY.toInt(), pillWidth.toInt(), pillHeight.toInt())
                        }
                    }

                    SectionHeading("Efek Kaca & Musik")
                    LiquidGlassCard {
                        GlassSlider("Transparansi Kaca", opacityPercent, 45f..100f, "${opacityPercent.toInt()}%") { opacityPercent = it }
                        GlassSlider("Intensitas Glow", glowStrength, 0f..100f, "${glowStrength.toInt()}%") { glowStrength = it }
                        ThinGlassDivider()
                        GlassToggle(Icons.Rounded.MusicNote, "Tampilkan Lirik Lagu", "Metadata dari pemutar lokal (tanpa internet)", showLyrics) { showLyrics = it }
                    }
                }

                NoktahTab.AIR -> {
                    val glasses = waterMl / 250
                    val maxGlasses = waterTargetMl / 250
                    val progress = (waterMl.toFloat() / waterTargetMl.toFloat()).coerceIn(0f, 1f)

                    LiquidGlassCard(accentBorder = true) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Pengingat Minum Air", color = GlassPalette.IceBlue, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Icon(
                                Icons.Rounded.Refresh,
                                contentDescription = "Reset",
                                tint = GlassPalette.MutedText,
                                modifier = Modifier.size(18.dp).clickable { waterMl = 0 }
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("$glasses / $maxGlasses Gelas", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                        Text("$waterMl ml dari target $waterTargetMl ml", color = GlassPalette.SoftText, fontSize = 12.sp)
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                            color = GlassPalette.IceBlue,
                            trackColor = Color(0x33FFFFFF)
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(150, 250, 350).forEach { ml ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(GlassPalette.IceBlue.copy(alpha = 0.16f))
                                        .border(0.8.dp, GlassPalette.IceBlue.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                        .clickable { waterMl = (waterMl + ml).coerceAtMost(4000) }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("+$ml ml", color = GlassPalette.IceBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    LiquidGlassCard {
                        GlassToggle(
                            Icons.Rounded.WaterDrop,
                            "Pengingat Air Aktif",
                            "Saat Ramadan: otomatis aktif sebelum & sesudah waktu puasa.",
                            waterReminderActive
                        ) { waterReminderActive = it }
                        ThinGlassDivider()
                        GlassSlider("Interval Pengingat", waterIntervalHours, 1f..4f, "Setiap ${waterIntervalHours.toInt()} jam") { waterIntervalHours = it }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(GlassPalette.IceBlue)
                                .clickable {
                                    onTestIsland(
                                        NoktahIslandEvent.SystemStatus(
                                            "Waktunya minum air!",
                                            "$glasses / $maxGlasses gelas hari ini",
                                            GlassPalette.IceBlue
                                        )
                                    )
                                }
                                .padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Coba Pengingat Minum di Island", color = GlassPalette.NavyBgMid, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                NoktahTab.LAINNYA -> {
                    LiquidGlassCard(accentBorder = true) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Pusat Izin", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("$completedCount/${permissionSteps.size} aktif", color = GlassPalette.IceBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { completedCount.toFloat() / permissionSteps.size.toFloat() },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                            color = GlassPalette.IceBlue,
                            trackColor = Color(0x33FFFFFF)
                        )
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationAccess) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Android 13+: Jika izin terkunci, buka Setelan Aplikasi → titik tiga (⋮) → Izinkan setelan terbatas.",
                                color = GlassPalette.Lavender,
                                fontSize = 11.sp
                            )
                        }
                    }

                    permissionSteps.forEach { step ->
                        LiquidGlassCard(cornerRadius = 18) {
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable(onClick = step.onOpenSetting),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(step.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Text(step.description, color = GlassPalette.MutedText, fontSize = 11.sp)
                                }
                                Spacer(Modifier.width(8.dp))
                                if (step.isGranted) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Aktif", tint = NoktahColors.Success, modifier = Modifier.size(22.dp))
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(GlassPalette.IceBlue)
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text("Buka", color = GlassPalette.NavyBgMid, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    SectionHeading("Keamanan & Privasi")
                    LiquidGlassCard {
                        GlassToggle(
                            Icons.Rounded.Security,
                            "Jeda Otomatis m-Banking",
                            "Sembunyikan Island di BRImo, BCA, Livin', wondr & Jago.",
                            bankingPauseEnabled
                        ) {
                            bankingPauseEnabled = it
                            onToggleBankingPause(it)
                        }
                        ThinGlassDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Rounded.AccessibilityNew, contentDescription = null, tint = GlassPalette.IceBlue, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Buka Pintasan Jeda Aksesibilitas", color = GlassPalette.IceBlue, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    LiquidGlassCard(cornerRadius = 18) {
                        Text("Noktah v0.2.0 • Liquid Glass", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Your Screen. Your Island. Semua notifikasi & OTP hanya diproses di RAM, tidak disimpan dan tidak dikirim ke server.", color = GlassPalette.MutedText, fontSize = 11.sp, lineHeight = 16.sp)
                    }
                }
            }
        }

        // Floating Liquid Glass Bottom Nav Bar (5 Tab)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 12.dp, vertical = 14.dp)
                .fillMaxWidth()
                .height(64.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(Brush.verticalGradient(listOf(Color(0xD81D2742), Color(0xD80E1424))))
                .border(1.dp, Brush.verticalGradient(listOf(Color(0x66FFFFFF), Color(0x18FFFFFF))), RoundedCornerShape(32.dp))
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            NoktahTab.entries.forEach { tab ->
                val active = activeTab == tab
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(if (active) GlassPalette.IceBlue.copy(alpha = 0.20f) else Color.Transparent)
                        .clickable { activeTab = tab },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = if (active) GlassPalette.IceBlue else Color.White.copy(alpha = 0.55f),
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = tab.label,
                        color = if (active) GlassPalette.IceBlue else Color.White.copy(alpha = 0.55f),
                        fontSize = 10.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeading(text: String) {
    Text(
        text = text,
        color = GlassPalette.SoftText,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 4.dp, top = 2.dp)
    )
}

@Composable
private fun ThinGlassDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
            .height(0.6.dp)
            .background(Color.White.copy(alpha = 0.12f))
    )
}

@Composable
private fun PrayerRow(name: String, time: String, tz: String, accent: Color = Color.White) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Text("$time $tz", color = accent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun GlassToggle(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(GlassPalette.IceBlue.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = GlassPalette.IceBlue, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = GlassPalette.MutedText, fontSize = 11.sp, lineHeight = 14.sp)
            }
        }
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = GlassPalette.NavyBgMid,
                checkedTrackColor = GlassPalette.IceBlue,
                uncheckedThumbColor = Color.White.copy(alpha = 0.7f),
                uncheckedTrackColor = Color(0x44324163)
            )
        )
    }
}

@Composable
private fun GlassSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    readout: String,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.padding(vertical = 2.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = GlassPalette.SoftText, fontSize = 12.sp)
            Text(readout, color = GlassPalette.IceBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = GlassPalette.IceBlue,
                activeTrackColor = GlassPalette.IceBlue,
                inactiveTrackColor = Color(0x33FFFFFF)
            )
        )
    }
}

private fun openAppDetails(context: Context) {
    context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}")))
}
