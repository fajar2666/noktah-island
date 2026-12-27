package com.noktah.island.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class PermissionStep(
    val id: String,
    val title: String,
    val description: String,
    val isGranted: Boolean,
    val isOptional: Boolean = false,
    val onOpenSetting: () -> Unit
)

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

    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(6f) }
    var pillWidth by remember { mutableFloatStateOf(128f) }
    var pillHeight by remember { mutableFloatStateOf(34f) }
    var bankingPauseEnabled by remember { mutableStateOf(true) }

    val steps = remember(
        hasNotificationAccess,
        hasOverlayPermission,
        hasPostNotification,
        hasAccessibilityEnabled,
        hasBatteryExemption
    ) {
        listOf(
            PermissionStep("notif_access", "Akses Notifikasi", "Membaca pesan, panggilan, OTP, dan musik. Hanya diproses di RAM.", hasNotificationAccess) {
                context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            },
            PermissionStep("overlay", "Tampil di Atas Aplikasi Lain", "Menggambar pill Noktah di sekitar lubang kamera.", hasOverlayPermission) {
                context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}")))
            },
            PermissionStep("post_notif", "Kirim Notifikasi", "Menjaga layanan tetap berjalan stabil di Android 13+.", hasPostNotification) {
                openAppDetails(context)
            },
            PermissionStep("battery", "Kecualikan Optimasi Baterai", "Mencegah sistem mematikan Noktah di Tecno, Infinix, dan Xiaomi.", hasBatteryExemption, isOptional = true) {
                context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
            },
            PermissionStep("accessibility", "Layanan Aksesibilitas", "Meletakkan pill tepat di atas status bar. Tidak membaca isi layar.", hasAccessibilityEnabled, isOptional = true) {
                context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        )
    }

    val completedCount = steps.count { it.isGranted }
    val progress = completedCount.toFloat() / steps.size.toFloat()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NoktahColors.PitchBlack)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Noktah", color = NoktahColors.TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                Text("Lubang kamera yang ikut bekerja", color = NoktahColors.TextSecondary, fontSize = 12.sp)
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(NoktahColors.GoldSoft)
                    .border(1.dp, NoktahColors.Gold.copy(alpha = 0.45f), CircleShape)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text("$completedCount/${steps.size} Izin", color = NoktahColors.Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(NoktahColors.CharcoalSurface)
                .border(1.dp, NoktahColors.SubtleBorder, RoundedCornerShape(24.dp))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("09:41", color = NoktahColors.TextSecondary, fontSize = 11.sp)
                IslandPill(
                    event = NoktahIslandEvent.Media("Lampu Kota", "Noktah Preview", "Kita jalan pelan saja", 0.55f),
                    compactWidthDp = pillWidth.dp,
                    compactHeightDp = pillHeight.dp,
                    expandedWidthDp = 290.dp
                )
                Text("5G 87%", color = NoktahColors.TextSecondary, fontSize = 11.sp)
            }

            Spacer(Modifier.height(14.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onTestIsland(NoktahIslandEvent.Message("Ria", "Aku tunggu di lobi ya, sudah sampai?")) },
                    colors = ButtonDefaults.buttonColors(containerColor = NoktahColors.Gold, contentColor = NoktahColors.PitchBlack),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(4.dp))
                    Text("Coba di Pulau", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { onTestIsland(NoktahIslandEvent.Idle) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Reset Idle", color = NoktahColors.TextPrimary, fontSize = 12.sp)
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(NoktahColors.CharcoalSurface)
                .border(1.dp, NoktahColors.SubtleBorder, RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("Kalibrasi Lubang Kamera", color = NoktahColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            CalibrationSlider("Posisi Horizontal (X)", offsetX, -60f..60f, "${offsetX.toInt()} dp") {
                offsetX = it; onConfigChanged(offsetX.toInt(), offsetY.toInt(), pillWidth.toInt(), pillHeight.toInt())
            }
            CalibrationSlider("Posisi Vertikal (Y)", offsetY, 0f..36f, "${offsetY.toInt()} dp") {
                offsetY = it; onConfigChanged(offsetX.toInt(), offsetY.toInt(), pillWidth.toInt(), pillHeight.toInt())
            }
            CalibrationSlider("Lebar Pill", pillWidth, 96f..180f, "${pillWidth.toInt()} dp") {
                pillWidth = it; onConfigChanged(offsetX.toInt(), offsetY.toInt(), pillWidth.toInt(), pillHeight.toInt())
            }
            CalibrationSlider("Tinggi Pill", pillHeight, 26f..46f, "${pillHeight.toInt()} dp") {
                pillHeight = it; onConfigChanged(offsetX.toInt(), offsetY.toInt(), pillWidth.toInt(), pillHeight.toInt())
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(NoktahColors.CharcoalSurface)
                .border(1.dp, NoktahColors.Gold.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.Security, contentDescription = null, tint = NoktahColors.Gold, modifier = Modifier.size(22.dp))
                Spacer(Modifier.size(10.dp))
                Column {
                    Text("Jeda Otomatis m-Banking", color = NoktahColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text("Sembunyikan pill saat membuka BRImo, BCA, Livin', atau wondr.", color = NoktahColors.TextSecondary, fontSize = 11.sp)
                }
            }
            Switch(
                checked = bankingPauseEnabled,
                onCheckedChange = { bankingPauseEnabled = it; onToggleBankingPause(it) },
                colors = SwitchDefaults.colors(checkedThumbColor = NoktahColors.PitchBlack, checkedTrackColor = NoktahColors.Gold)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(NoktahColors.CharcoalSurface)
                .border(1.dp, NoktahColors.SubtleBorder, RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Langkah Izin", color = NoktahColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("$completedCount dari ${steps.size} aktif", color = NoktahColors.Gold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                color = NoktahColors.Gold,
                trackColor = NoktahColors.SubtleBorder
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationAccess) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(NoktahColors.GoldSoft)
                        .clickable { openAppDetails(context) }
                        .padding(12.dp)
                ) {
                    Text(
                        "Android 13+: Jika izin terkunci, ketuk kotak ini lalu pilih titik tiga (⋮) > Izinkan setelan terbatas.",
                        color = NoktahColors.Gold,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
            }
            steps.forEach { step -> PermissionStepRow(step) }
        }
    }
}

@Composable
private fun CalibrationSlider(label: String, value: Float, range: ClosedFloatingPointRange<Float>, readout: String, onValueChange: (Float) -> Unit) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = NoktahColors.TextSecondary, fontSize = 12.sp)
            Text(readout, color = NoktahColors.Gold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(thumbColor = NoktahColors.Gold, activeTrackColor = NoktahColors.Gold, inactiveTrackColor = NoktahColors.SubtleBorder)
        )
    }
}

@Composable
private fun PermissionStepRow(step: PermissionStep) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF18181C))
            .clickable(onClick = step.onOpenSetting)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(step.title, color = NoktahColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                if (step.isOptional) {
                    Spacer(Modifier.size(6.dp))
                    Text("Opsional", color = NoktahColors.TextSecondary, fontSize = 10.sp)
                }
            }
            Text(step.description, color = NoktahColors.TextSecondary, fontSize = 11.sp)
        }
        Spacer(Modifier.size(8.dp))
        if (step.isGranted) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = "Aktif", tint = NoktahColors.Success, modifier = Modifier.size(22.dp))
        } else {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(NoktahColors.Gold)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text("Buka", color = NoktahColors.PitchBlack, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun openAppDetails(context: Context) {
    context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}")))
}
