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
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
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

private enum class NoktahTab(val label: String, val icon: ImageVector) {
    BERANDA("Beranda", Icons.Rounded.Home),
    TAMPILAN("Tampilan", Icons.Rounded.Palette),
    PERILAKU("Perilaku", Icons.Rounded.Tune),
    IZIN("Izin", Icons.Rounded.VerifiedUser)
}

private enum class PreviewScenario(val label: String) {
    PANGGILAN("Panggilan"),
    PESAN("Pesan"),
    OTP("Kode OTP"),
    MUSIK("Musik"),
    WIFI("Wi-Fi"),
    KUNCI("Kunci"),
    IDLE("Idle")
}

private data class PermissionStep(
    val title: String,
    val description: String,
    val isGranted: Boolean,
    val isOptional: Boolean = false,
    val onOpenSetting: () -> Unit
)

/** Kartu Liquid Glass standar yang dipakai di seluruh layar Noktah */
@Composable
private fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Int = 24,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0x99242833), Color(0x8814161D))
                )
            )
            .border(
                width = 0.9.dp,
                brush = Brush.verticalGradient(
                    listOf(Color(0x52FFFFFF), Color(0x14FFFFFF))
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
    var islandMasterEnabled by remember { mutableStateOf(true) }
    var scenario by remember { mutableStateOf(PreviewScenario.MUSIK) }

    // Kalibrasi
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(6f) }
    var pillWidth by remember { mutableFloatStateOf(148f) }
    var pillHeight by remember { mutableFloatStateOf(36f) }

    // Toggle fitur
    var enableCall by remember { mutableStateOf(true) }
    var enableMessage by remember { mutableStateOf(true) }
    var enableOtp by remember { mutableStateOf(true) }
    var enableMedia by remember { mutableStateOf(true) }
    var enableWifi by remember { mutableStateOf(true) }
    var enableBattery by remember { mutableStateOf(true) }
    var enableLockAnim by remember { mutableStateOf(true) }
    var showLyrics by remember { mutableStateOf(true) }
    var bankingPauseEnabled by remember { mutableStateOf(true) }
    var hideContent by remember { mutableStateOf(false) }
    var autoExpandSec by remember { mutableFloatStateOf(6f) }
    var selectedStyle by remember { mutableIntStateOf(0) }

    val previewEvent = remember(scenario, showLyrics) {
        when (scenario) {
            PreviewScenario.PANGGILAN -> NoktahIslandEvent.Call("Ibu", "02:47")
            PreviewScenario.PESAN -> NoktahIslandEvent.Message("Ria", "Aku tunggu di lobi ya, sudah sampai?")
            PreviewScenario.OTP -> NoktahIslandEvent.SystemStatus("Kode OTP • Bank", "482913 — ketuk untuk salin", Color.White)
            PreviewScenario.MUSIK -> NoktahIslandEvent.Media(
                title = "Biarkan Berlalu",
                artist = "Hello",
                lyricLine = if (showLyrics) "Wo-oh-oh-oh-oh" else null,
                progress = 0.56f,
                elapsedLabel = "2:42",
                remainingLabel = "-2:02",
                isPlaying = true
            )
            PreviewScenario.WIFI -> NoktahIslandEvent.SystemStatus("Wi-Fi", "Tersambung ke jaringan", Color(0xFF93C5FD))
            PreviewScenario.KUNCI -> NoktahIslandEvent.SystemStatus("Layar Terkunci", "Animasi gembok aktif", Color.White)
            PreviewScenario.IDLE -> NoktahIslandEvent.Idle
        }
    }

    val steps = remember(
        hasNotificationAccess,
        hasOverlayPermission,
        hasPostNotification,
        hasAccessibilityEnabled,
        hasBatteryExemption
    ) {
        listOf(
            PermissionStep(
                "Akses Notifikasi",
                "Membaca pesan, panggilan, OTP, dan musik. Hanya di RAM.",
                hasNotificationAccess
            ) { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) },
            PermissionStep(
                "Tampil di Atas Aplikasi Lain",
                "Menggambar pill Liquid Glass di sekitar lubang kamera.",
                hasOverlayPermission
            ) {
                context.startActivity(
                    Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
                )
            },
            PermissionStep(
                "Kirim Notifikasi",
                "Menjaga layanan tetap aktif di Android 13+.",
                hasPostNotification
            ) { openAppDetails(context) },
            PermissionStep(
                "Baterai Tanpa Batasan",
                "Mencegah sistem mematikan Noktah di Infinix, Tecno & Xiaomi.",
                hasBatteryExemption,
                isOptional = true
            ) { context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) },
            PermissionStep(
                "Aksesibilitas",
                "Meletakkan pill tepat di atas status bar. Tidak membaca isi layar.",
                hasAccessibilityEnabled,
                isOptional = true
            ) { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        )
    }
    val completedCount = steps.count { it.isGranted }

    // Latar belakang Liquid Glass gelap berkilau lembut
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF141926), Color(0xFF0A0C11), Color(0xFF06070A))
                )
            )
    ) {
        // Konten utama dengan ruang bawah untuk Floating Nav Bar
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (activeTab == NoktahTab.BERANDA) "Noktah" else activeTab.label,
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (islandMasterEnabled) "Liquid Glass aktif" else "Pulau dijeda",
                        color = Color.White.copy(alpha = 0.62f),
                        fontSize = 12.sp
                    )
                }

                if (activeTab == NoktahTab.BERANDA) {
                    Switch(
                        checked = islandMasterEnabled,
                        onCheckedChange = {
                            islandMasterEnabled = it
                            if (!it) onTestIsland(NoktahIslandEvent.Idle)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.Black,
                            checkedTrackColor = Color.White,
                            uncheckedThumbColor = Color.White.copy(alpha = 0.7f),
                            uncheckedTrackColor = Color(0x55333A4A)
                        )
                    )
                } else if (activeTab == NoktahTab.IZIN) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0x33FFFFFF))
                            .border(0.8.dp, Color(0x66FFFFFF), CircleShape)
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text("$completedCount/${steps.size}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Kartu Preview HP di Beranda & Tampilan
            if (activeTab == NoktahTab.BERANDA || activeTab == NoktahTab.TAMPILAN) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF1F2A44), Color(0xFF151924), Color(0xFF282032))
                            )
                        )
                        .border(
                            1.dp,
                            Brush.verticalGradient(listOf(Color(0x66FFFFFF), Color(0x18FFFFFF))),
                            RoundedCornerShape(28.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("09:41", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black)
                            )
                            Text("5G 89%", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
                        }

                        Spacer(Modifier.height(10.dp))

                        IslandPill(
                            event = if (islandMasterEnabled) previewEvent else NoktahIslandEvent.Idle,
                            compactWidthDp = pillWidth.dp,
                            compactHeightDp = pillHeight.dp,
                            expandedWidthDp = 310.dp
                        )

                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = if (islandMasterEnabled) "Ketuk pulau di atas untuk membuka" else "Aktifkan sakelar di kanan atas",
                            color = Color.White.copy(alpha = 0.58f),
                            fontSize = 11.sp
                        )
                    }
                }

                // Chip skenario geser horizontal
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
                                .background(if (active) Color.White else Color(0x66222631))
                                .border(0.8.dp, if (active) Color.White else Color(0x33FFFFFF), CircleShape)
                                .clickable { scenario = item }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = item.label,
                                color = if (active) Color.Black else Color.White.copy(alpha = 0.86f),
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }

                // Tombol Coba di Pulau + Tutup
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable {
                                islandMasterEnabled = true
                                onTestIsland(previewEvent)
                            },
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Coba di pulau", color = Color.Black, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(0x66242834))
                            .border(0.8.dp, Color(0x44FFFFFF), CircleShape)
                            .clickable { onTestIsland(NoktahIslandEvent.Idle) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tutup", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // ISI TAB
            when (activeTab) {
                NoktahTab.BERANDA -> {
                    SectionLabel("Yang masuk pulau")
                    GlassCard {
                        GlassToggleRow(Icons.Rounded.Call, "Panggilan", "Durasi berjalan, tombol angkat & tolak", enableCall) { enableCall = it }
                        GlassDivider()
                        GlassToggleRow(Icons.Rounded.ChatBubbleOutline, "Pesan", "Nama, foto, dan isi pesan", enableMessage) { enableMessage = it }
                        GlassDivider()
                        GlassToggleRow(Icons.Rounded.Key, "Kode OTP", "Tampil besar, sekali ketuk tersalin", enableOtp) { enableOtp = it }
                        GlassDivider()
                        GlassToggleRow(Icons.Rounded.MusicNote, "Musik & Lirik", "Sampul album, waveform, dan lirik lokal", enableMedia) { enableMedia = it }
                    }

                    SectionLabel("Kejadian sistem")
                    GlassCard {
                        GlassToggleRow(Icons.Rounded.Wifi, "Wi-Fi & Bluetooth", "Muncul singkat saat tersambung", enableWifi) { enableWifi = it }
                        GlassDivider()
                        GlassToggleRow(Icons.Rounded.BatterySaver, "Mengisi Daya", "Persentase baterai & pengingat lemah", enableBattery) { enableBattery = it }
                        GlassDivider()
                        GlassToggleRow(Icons.Rounded.Lock, "Gembok Layar Kunci", "Animasi gembok saat HP dibuka", enableLockAnim) { enableLockAnim = it }
                    }
                }

                NoktahTab.TAMPILAN -> {
                    SectionLabel("Gaya pulau")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Liquid Glass", "Gelap AMOLED", "Minimal").forEachIndexed { idx, name ->
                            val selected = selectedStyle == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (selected) Color.White else Color(0x66222631))
                                    .border(0.8.dp, if (selected) Color.White else Color(0x33FFFFFF), RoundedCornerShape(14.dp))
                                    .clickable { selectedStyle = idx }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    name,
                                    color = if (selected) Color.Black else Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    SectionLabel("Kalibrasi lubang kamera")
                    GlassCard {
                        GlassSlider("Posisi Horizontal (X)", offsetX, -60f..60f, "${offsetX.toInt()} dp") {
                            offsetX = it
                            onConfigChanged(offsetX.toInt(), offsetY.toInt(), pillWidth.toInt(), pillHeight.toInt())
                        }
                        GlassSlider("Posisi Vertikal (Y)", offsetY, 0f..36f, "${offsetY.toInt()} dp") {
                            offsetY = it
                            onConfigChanged(offsetX.toInt(), offsetY.toInt(), pillWidth.toInt(), pillHeight.toInt())
                        }
                        GlassSlider("Lebar Pill", pillWidth, 96f..190f, "${pillWidth.toInt()} dp") {
                            pillWidth = it
                            onConfigChanged(offsetX.toInt(), offsetY.toInt(), pillWidth.toInt(), pillHeight.toInt())
                        }
                        GlassSlider("Tinggi Pill", pillHeight, 26f..48f, "${pillHeight.toInt()} dp") {
                            pillHeight = it
                            onConfigChanged(offsetX.toInt(), offsetY.toInt(), pillWidth.toInt(), pillHeight.toInt())
                        }
                    }

                    SectionLabel("Pulau musik")
                    GlassCard {
                        GlassToggleRow(Icons.Rounded.MusicNote, "Tampilkan lirik", "Mengambil metadata dari pemutar lokal", showLyrics) { showLyrics = it }
                    }
                }

                NoktahTab.PERILAKU -> {
                    SectionLabel("Durasi & tampilan")
                    GlassCard {
                        GlassSlider("Lama terbuka otomatis", autoExpandSec, 2f..15f, "${autoExpandSec.toInt()} detik") { autoExpandSec = it }
                    }

                    SectionLabel("Keamanan m-Banking")
                    GlassCard {
                        GlassToggleRow(
                            Icons.Rounded.Security,
                            "Jeda otomatis m-Banking",
                            "Sembunyikan pill saat membuka BRImo, BCA, Livin', atau wondr.",
                            bankingPauseEnabled
                        ) {
                            bankingPauseEnabled = it
                            onToggleBankingPause(it)
                        }
                    }

                    SectionLabel("Privasi")
                    GlassCard {
                        GlassToggleRow(
                            Icons.Rounded.Lock,
                            "Sembunyikan isi pesan",
                            "Hanya tampilkan nama pengirim di layar.",
                            hideContent
                        ) { hideContent = it }
                    }
                }

                NoktahTab.IZIN -> {
                    GlassCard {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Status Izin", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("$completedCount dari ${steps.size} siap", color = Color.White.copy(alpha = 0.78f), fontSize = 12.sp)
                        }
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { completedCount.toFloat() / steps.size.toFloat() },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                            color = Color.White,
                            trackColor = Color(0x33FFFFFF)
                        )
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationAccess) {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                "Android 13+: Jika izin terkunci, buka Setelan Aplikasi → titik tiga (⋮) → Izinkan setelan terbatas.",
                                color = Color(0xFFE8C964),
                                fontSize = 11.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    steps.forEach { step ->
                        GlassCard(cornerRadius = 20) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = step.onOpenSetting),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(step.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                    Text(step.description, color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp)
                                }
                                Spacer(Modifier.width(10.dp))
                                if (step.isGranted) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Aktif", tint = NoktahColors.Success, modifier = Modifier.size(22.dp))
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(Color.White)
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text("Buka", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    GlassCard(cornerRadius = 20) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Rounded.AccessibilityNew, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Jeda Aksesibilitas untuk m-banking", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Floating Liquid Glass Bottom Navigation Bar (4 Tab)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 18.dp, vertical = 14.dp)
                .fillMaxWidth()
                .height(64.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(
                    Brush.verticalGradient(listOf(Color(0xCC252936), Color(0xCC13151C)))
                )
                .border(
                    1.dp,
                    Brush.verticalGradient(listOf(Color(0x66FFFFFF), Color(0x1CFFFFFF))),
                    RoundedCornerShape(32.dp)
                )
                .padding(horizontal = 8.dp),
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
                        .background(if (active) Color(0x30FFFFFF) else Color.Transparent)
                        .clickable { activeTab = tab },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = if (active) Color.White else Color.White.copy(alpha = 0.55f),
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = tab.label,
                        color = if (active) Color.White else Color.White.copy(alpha = 0.55f),
                        fontSize = 10.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        color = Color.White.copy(alpha = 0.65f),
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 4.dp, top = 2.dp)
    )
}

@Composable
private fun GlassDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
            .height(0.6.dp)
            .background(Color.White.copy(alpha = 0.12f))
    )
}

@Composable
private fun GlassToggleRow(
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
                    .background(Color.White.copy(alpha = 0.10f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = Color.White.copy(alpha = 0.62f), fontSize = 11.sp, lineHeight = 14.sp)
            }
        }
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = Color.White,
                uncheckedThumbColor = Color.White.copy(alpha = 0.7f),
                uncheckedTrackColor = Color(0x55333A4A)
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
            Text(label, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
            Text(readout, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = Color.White,
                inactiveTrackColor = Color.White.copy(alpha = 0.22f)
            )
        )
    }
}

private fun openAppDetails(context: Context) {
    context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}")))
}
