package com.noktah.island.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object NoktahColors {
    val PitchBlack = Color(0xFF000000)
    val CharcoalSurface = Color(0xFF121214)
    val SubtleBorder = Color(0xFF26262A)
    val Gold = Color(0xFFD4AF37)
    val GoldSoft = Color(0x26D4AF37)
    val TextPrimary = Color(0xFFF5F5F7)
    val TextSecondary = Color(0xFFA1A1AA)
    val Danger = Color(0xFFEF4444)
    val Success = Color(0xFF22C55E)
}

sealed interface NoktahIslandEvent {
    data object Idle : NoktahIslandEvent
    data class Message(
        val sender: String,
        val text: String,
        val timeLabel: String = "Baru saja",
        val onQuickReply: (() -> Unit)? = null,
        val onOpenApp: (() -> Unit)? = null
    ) : NoktahIslandEvent
    data class Call(
        val caller: String,
        val durationLabel: String = "00:00",
        val onAnswer: (() -> Unit)? = null,
        val onDecline: (() -> Unit)? = null
    ) : NoktahIslandEvent
    data class Media(
        val title: String,
        val artist: String,
        val lyricLine: String? = null,
        val progress: Float = 0.45f,
        val isPlaying: Boolean = true,
        val onTogglePlay: (() -> Unit)? = null,
        val onNext: (() -> Unit)? = null
    ) : NoktahIslandEvent
    data class SystemStatus(
        val label: String,
        val detail: String,
        val accent: Color = NoktahColors.Gold
    ) : NoktahIslandEvent
}

@Composable
fun IslandPill(
    event: NoktahIslandEvent,
    modifier: Modifier = Modifier,
    compactWidthDp: Dp = 128.dp,
    compactHeightDp: Dp = 34.dp,
    expandedWidthDp: Dp = 336.dp,
    startExpanded: Boolean = false,
    onToggleExpand: ((Boolean) -> Unit)? = null
) {
    var expanded by remember(event) {
        mutableStateOf(startExpanded && event !is NoktahIslandEvent.Idle)
    }

    val targetWidth by animateDpAsState(
        targetValue = when {
            event is NoktahIslandEvent.Idle -> compactWidthDp
            expanded -> expandedWidthDp
            else -> compactWidthDp + 44.dp
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "noktah_width"
    )

    val targetHeight by animateDpAsState(
        targetValue = when {
            event is NoktahIslandEvent.Idle -> compactHeightDp
            expanded -> when (event) {
                is NoktahIslandEvent.Message -> 124.dp
                is NoktahIslandEvent.Call -> 88.dp
                is NoktahIslandEvent.Media -> 126.dp
                is NoktahIslandEvent.SystemStatus -> 72.dp
                else -> compactHeightDp
            }
            else -> compactHeightDp + 2.dp
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "noktah_height"
    )

    val cornerRadius by animateDpAsState(
        targetValue = if (expanded && event !is NoktahIslandEvent.Idle) 28.dp else 999.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "noktah_corner"
    )

    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .width(targetWidth)
            .height(targetHeight)
            .clip(shape)
            .background(NoktahColors.PitchBlack)
            .border(
                width = 1.dp,
                color = if (expanded) NoktahColors.Gold.copy(alpha = 0.45f) else NoktahColors.SubtleBorder,
                shape = shape
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = event !is NoktahIslandEvent.Idle
            ) {
                val next = !expanded
                expanded = next
                onToggleExpand?.invoke(next)
            }
            .padding(horizontal = 14.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = Pair(event, expanded),
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "noktah_content"
        ) { (currentEvent, isExpanded) ->
            when {
                currentEvent is NoktahIslandEvent.Idle -> IdlePillContent()
                !isExpanded -> CompactPillContent(currentEvent)
                else -> ExpandedPillContent(currentEvent)
            }
        }
    }
}

@Composable
private fun IdlePillContent() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(NoktahColors.Gold))
        Text("09:41", color = NoktahColors.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun CompactPillContent(event: NoktahIslandEvent) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        when (event) {
            is NoktahIslandEvent.Message -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(18.dp).clip(CircleShape).background(NoktahColors.GoldSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(event.sender.take(1).uppercase(), color = NoktahColors.Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(event.sender, color = NoktahColors.TextPrimary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(72.dp))
                }
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(NoktahColors.Gold))
            }
            is NoktahIslandEvent.Call -> {
                Icon(Icons.Rounded.Call, contentDescription = null, tint = NoktahColors.Success, modifier = Modifier.size(16.dp))
                Text(event.durationLabel, color = NoktahColors.Success, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
            is NoktahIslandEvent.Media -> {
                Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = NoktahColors.Gold, modifier = Modifier.size(15.dp))
                Text(event.lyricLine ?: event.title, color = NoktahColors.TextPrimary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(96.dp))
            }
            is NoktahIslandEvent.SystemStatus -> {
                Icon(Icons.Rounded.Wifi, contentDescription = null, tint = event.accent, modifier = Modifier.size(15.dp))
                Text(event.label, color = event.accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
            NoktahIslandEvent.Idle -> Unit
        }
    }
}

@Composable
private fun ExpandedPillContent(event: NoktahIslandEvent) {
    when (event) {
        is NoktahIslandEvent.Message -> {
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalArrangement = Arrangement.SpaceBetween) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(34.dp).clip(CircleShape).background(NoktahColors.GoldSoft).border(1.dp, NoktahColors.Gold.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(event.sender.take(1).uppercase(), color = NoktahColors.Gold, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(event.sender, color = NoktahColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(event.text, color = NoktahColors.TextSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Text(event.timeLabel, color = NoktahColors.TextSecondary, fontSize = 10.sp)
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PillActionButton("Balas Cepat", NoktahColors.Gold, NoktahColors.PitchBlack, Modifier.weight(1f)) { event.onQuickReply?.invoke() }
                    PillActionButton("Buka Chat", NoktahColors.CharcoalSurface, NoktahColors.TextPrimary, Modifier.weight(1f)) { event.onOpenApp?.invoke() }
                }
            }
        }
        is NoktahIslandEvent.Call -> {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Panggilan Masuk", color = NoktahColors.Gold, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                    Text(event.caller, color = NoktahColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(event.durationLabel, color = NoktahColors.TextSecondary, fontSize = 11.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconButton(onClick = { event.onDecline?.invoke() }, modifier = Modifier.size(40.dp).clip(CircleShape).background(NoktahColors.Danger)) {
                        Icon(Icons.Rounded.CallEnd, contentDescription = "Tolak", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = { event.onAnswer?.invoke() }, modifier = Modifier.size(40.dp).clip(CircleShape).background(NoktahColors.Success)) {
                        Icon(Icons.Rounded.Call, contentDescription = "Angkat", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
        is NoktahIslandEvent.Media -> {
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalArrangement = Arrangement.SpaceBetween) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(42.dp).clip(RoundedCornerShape(10.dp)).background(NoktahColors.GoldSoft).border(1.dp, NoktahColors.Gold.copy(alpha = 0.4f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = NoktahColors.Gold, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(event.title, color = NoktahColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(event.lyricLine ?: event.artist, color = NoktahColors.Gold, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    IconButton(onClick = { event.onTogglePlay?.invoke() }) {
                        Icon(if (event.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "Putar atau jeda", tint = NoktahColors.TextPrimary)
                    }
                    IconButton(onClick = { event.onNext?.invoke() }) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = "Berikutnya", tint = NoktahColors.TextSecondary)
                    }
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { event.progress.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                    color = NoktahColors.Gold,
                    trackColor = NoktahColors.SubtleBorder
                )
            }
        }
        is NoktahIslandEvent.SystemStatus -> {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = event.accent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(event.label, color = NoktahColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(event.detail, color = NoktahColors.TextSecondary, fontSize = 11.sp)
                    }
                }
                Text("Aktif", color = event.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        NoktahIslandEvent.Idle -> Unit
    }
}

@Composable
private fun PillActionButton(label: String, containerColor: Color, contentColor: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(modifier = modifier.height(34.dp).clip(RoundedCornerShape(12.dp)).background(containerColor).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Text(label, color = contentColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
