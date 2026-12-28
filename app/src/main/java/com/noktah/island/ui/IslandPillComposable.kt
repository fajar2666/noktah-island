package com.noktah.island.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
    val TextSecondary = Color(0xFFB4B4BC)
    val Danger = Color(0xFFEF4444)
    val Success = Color(0xFF22C55E)

    // Nuansa Liquid Glass (transparan + kilau atas putih halus)
    val GlassFillTop = Color(0xCC24242A)
    val GlassFillBottom = Color(0xD6121216)
    val GlassRimTop = Color(0x70FFFFFF)
    val GlassRimBottom = Color(0x24FFFFFF)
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
        val progress: Float = 0.56f,
        val elapsedLabel: String = "2:42",
        val remainingLabel: String = "-2:02",
        val isPlaying: Boolean = true,
        val onPrev: (() -> Unit)? = null,
        val onTogglePlay: (() -> Unit)? = null,
        val onNext: (() -> Unit)? = null
    ) : NoktahIslandEvent

    data class SystemStatus(
        val label: String,
        val detail: String,
        val accent: Color = Color.White
    ) : NoktahIslandEvent
}

/** Mengambil huruf pertama secara aman tanpa memotong emoji (mencegah karakter ?) */
private fun safeFirstLetter(raw: String): String? {
    val clean = raw.trim()
    val firstLetter = clean.firstOrNull { it.isLetterOrDigit() }
    return firstLetter?.uppercaseChar()?.toString()
}

@Composable
fun IslandPill(
    event: NoktahIslandEvent,
    modifier: Modifier = Modifier,
    compactWidthDp: Dp = 148.dp,
    compactHeightDp: Dp = 36.dp,
    expandedWidthDp: Dp = 344.dp,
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
            else -> compactWidthDp + 34.dp
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "glass_width"
    )

    val targetHeight by animateDpAsState(
        targetValue = when {
            event is NoktahIslandEvent.Idle -> compactHeightDp
            expanded -> when (event) {
                is NoktahIslandEvent.Media -> 166.dp
                is NoktahIslandEvent.Message -> 122.dp
                is NoktahIslandEvent.Call -> 88.dp
                is NoktahIslandEvent.SystemStatus -> 74.dp
                else -> compactHeightDp
            }
            else -> compactHeightDp + 2.dp
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "glass_height"
    )

    val cornerRadius by animateDpAsState(
        targetValue = if (expanded && event !is NoktahIslandEvent.Idle) 34.dp else 999.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "glass_corner"
    )

    val shape = RoundedCornerShape(cornerRadius)
    val glassBackground = Brush.verticalGradient(
        colors = listOf(NoktahColors.GlassFillTop, NoktahColors.GlassFillBottom)
    )
    val glassBorder = Brush.verticalGradient(
        colors = listOf(NoktahColors.GlassRimTop, NoktahColors.GlassRimBottom)
    )

    Box(
        modifier = modifier
            .width(targetWidth)
            .height(targetHeight)
            .clip(shape)
            .background(brush = glassBackground)
            .border(width = 1.dp, brush = glassBorder, shape = shape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = event !is NoktahIslandEvent.Idle
            ) {
                val next = !expanded
                expanded = next
                onToggleExpand?.invoke(next)
            }
            .padding(horizontal = if (expanded) 18.dp else 12.dp, vertical = if (expanded) 14.dp else 5.dp),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = Pair(event, expanded),
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
            label = "glass_content"
        ) { (currentEvent, isExpanded) ->
            when {
                currentEvent is NoktahIslandEvent.Idle -> IdleGlassContent()
                !isExpanded -> CompactGlassContent(currentEvent)
                else -> ExpandedGlassContent(currentEvent)
            }
        }
    }
}

@Composable
private fun LiquidWaveform(isPlaying: Boolean, barCount: Int = 5) {
    val transition = rememberInfiniteTransition(label = "wave")
    val heights = List(barCount) { idx ->
        transition.animateFloat(
            initialValue = 6f,
            targetValue = if (isPlaying) listOf(18f, 12f, 22f, 15f, 10f)[idx % 5] else 6f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 480 + (idx * 90), easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bar_$idx"
        ).value
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        heights.forEach { h ->
            Box(
                modifier = Modifier
                    .width(2.6.dp)
                    .height(h.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.92f))
            )
        }
    }
}

@Composable
private fun IdleGlassContent() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.75f))
        )
        Text("09:41", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun CompactGlassContent(event: NoktahIslandEvent) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        when (event) {
            is NoktahIslandEvent.Media -> {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.White.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                }
                LiquidWaveform(isPlaying = event.isPlaying, barCount = 5)
            }
            is NoktahIslandEvent.Message -> {
                val letter = safeFirstLetter(event.sender)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier.size(20.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (letter != null) {
                            Text(letter, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Rounded.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                        }
                    }
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = event.sender,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(NoktahColors.Gold))
            }
            is NoktahIslandEvent.Call -> {
                Icon(Icons.Rounded.Call, contentDescription = null, tint = NoktahColors.Success, modifier = Modifier.size(15.dp))
                Text(event.durationLabel, color = NoktahColors.Success, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
            is NoktahIslandEvent.SystemStatus -> {
                Icon(Icons.Rounded.Wifi, contentDescription = null, tint = event.accent, modifier = Modifier.size(15.dp))
                Text(event.label, color = event.accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            }
            NoktahIslandEvent.Idle -> Unit
        }
    }
}

@Composable
private fun ExpandedGlassContent(event: NoktahIslandEvent) {
    when (event) {
        is NoktahIslandEvent.Media -> {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0x55FFFFFF), Color(0x22FFFFFF))
                                )
                            )
                            .border(0.8.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = event.title,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = event.artist,
                            color = Color.White.copy(alpha = 0.68f),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!event.lyricLine.isNullOrBlank()) {
                            Text(
                                text = event.lyricLine,
                                color = Color.White.copy(alpha = 0.92f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    LiquidWaveform(isPlaying = event.isPlaying, barCount = 5)
                }

                Spacer(Modifier.height(12.dp))

                // Progress Bar bergaya Liquid Glass
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(event.elapsedLabel, color = Color.White.copy(alpha = 0.65f), fontSize = 10.sp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.22f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(event.progress.coerceIn(0f, 1f))
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                        )
                    }
                    Text(event.remainingLabel, color = Color.White.copy(alpha = 0.65f), fontSize = 10.sp)
                }

                Spacer(Modifier.height(6.dp))

                // Tombol kontrol media iOS style
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Spacer(Modifier.width(24.dp))
                    IconButton(onClick = { event.onPrev?.invoke() }, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Rounded.FastRewind, contentDescription = "Sebelumnya", tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                    IconButton(onClick = { event.onTogglePlay?.invoke() }, modifier = Modifier.size(42.dp)) {
                        Icon(
                            imageVector = if (event.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Putar atau jeda",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    IconButton(onClick = { event.onNext?.invoke() }, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Rounded.FastForward, contentDescription = "Berikutnya", tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChatBubbleOutline,
                        contentDescription = "Lirik",
                        tint = Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        is NoktahIslandEvent.Message -> {
            val letter = safeFirstLetter(event.sender)
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.SpaceBetween) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                            .border(0.8.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (letter != null) {
                            Text(letter, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Rounded.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = event.sender,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = event.text,
                            color = Color.White.copy(alpha = 0.76f),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(event.timeLabel, color = Color.White.copy(alpha = 0.55f), fontSize = 10.sp)
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassActionButton("Balas Cepat", Color.White, Color.Black, Modifier.weight(1f)) { event.onQuickReply?.invoke() }
                    GlassActionButton("Buka Chat", Color.White.copy(alpha = 0.14f), Color.White, Modifier.weight(1f)) { event.onOpenApp?.invoke() }
                }
            }
        }

        is NoktahIslandEvent.Call -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Panggilan Masuk", color = Color.White.copy(alpha = 0.65f), fontSize = 10.sp)
                    Text(event.caller, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(event.durationLabel, color = NoktahColors.Success, fontSize = 11.sp)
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

        is NoktahIslandEvent.SystemStatus -> {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = event.accent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(event.label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        Text(event.detail, color = Color.White.copy(alpha = 0.68f), fontSize = 11.sp, maxLines = 1)
                    }
                }
                Text("Aktif", color = event.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        NoktahIslandEvent.Idle -> Unit
    }
}

@Composable
private fun GlassActionButton(label: String, bg: Color, fg: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .height(34.dp)
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = fg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}
