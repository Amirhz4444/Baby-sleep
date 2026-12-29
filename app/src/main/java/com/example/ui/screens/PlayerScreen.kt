package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Lullaby
import com.example.data.model.VoiceProfile
import com.example.ui.components.AnimatedAudioWaveform
import com.example.ui.components.GlowingMoonArtwork
import com.example.ui.components.SoftBadge
import com.example.ui.theme.LanternGold
import com.example.ui.theme.LanternGoldBright
import com.example.ui.theme.LanternGoldSoft
import com.example.ui.theme.MutedStarlight
import com.example.ui.theme.NightMidnight
import com.example.ui.theme.NightSurface
import com.example.ui.theme.NightSurfaceBorder
import com.example.ui.theme.NightSurfaceHigh
import com.example.ui.theme.SoftCream
import com.example.ui.theme.TranquilTeal
import com.example.ui.theme.TranquilTealContainer
import com.example.ui.theme.WarmCream
import com.example.ui.viewmodel.LullabyUiState
import com.example.util.formatDurationPersian
import com.example.util.formatSleepTimerPersian

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    uiState: LullabyUiState,
    onSelectVoice: (String) -> Unit,
    onSelectLullaby: (String) -> Unit,
    onGenerateAndPlay: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleLoop: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onDismissSleepTimer: () -> Unit,
    onSelectSleepTimer: (Int?) -> Unit,
    onGoToVoices: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val selectedVoice = uiState.selectedVoice
    val selectedLullaby = uiState.selectedLullaby
    val playback = uiState.playback
    val isPlaying = playback.isPlaying && !playback.isPreviewPlaying
    val isLoaded = uiState.isCurrentSelectionLoaded

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(contentPadding)
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Header bar with Persian greeting & mock mode badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bedtime,
                            contentDescription = null,
                            tint = LanternGold,
                            modifier = Modifier.size(24.dp),
                        )
                        Text(
                            text = stringResource(R.string.player_greeting),
                            style = MaterialTheme.typography.headlineSmall,
                            color = WarmCream,
                        )
                    }
                    Text(
                        text = stringResource(R.string.app_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedStarlight,
                    )
                }

                SoftBadge(
                    text = if (isPlaying) {
                        stringResource(R.string.now_playing_label)
                    } else {
                        stringResource(R.string.ready_to_play_label)
                    },
                    containerColor = if (isPlaying) TranquilTealContainer else LanternGoldSoft,
                    contentColor = if (isPlaying) TranquilTeal else LanternGoldBright,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Glowing Moon centerpiece
            GlowingMoonArtwork(
                isPlaying = isPlaying,
                size = 188.dp,
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Current title & selected voice
            Text(
                text = selectedLullaby?.title ?: "یک لالایی انتخاب کنید",
                style = MaterialTheme.typography.headlineMedium,
                color = WarmCream,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.RecordVoiceOver,
                    contentDescription = null,
                    tint = LanternGold,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = selectedVoice?.name ?: stringResource(R.string.empty_voices_hint),
                    style = MaterialTheme.typography.bodyLarge,
                    color = LanternGoldBright,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            AnimatedAudioWaveform(
                isActive = isPlaying,
                amplitude = if (isPlaying) 0.78f else 0.18f,
                barCount = 20,
                maxHeight = 32.dp,
                barColor = LanternGold,
                inactiveColor = NightSurfaceHigh,
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Subtle notice explaining simulated voice mode clearly
            Surface(
                shape = RoundedCornerShape(50),
                color = NightSurfaceHigh.copy(alpha = 0.75f),
                border = BorderStroke(1.dp, NightSurfaceBorder),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = LanternGold,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = stringResource(R.string.playing_audio_source_note),
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftCream,
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Primary CTA: Build & Play Lullaby
            Button(
                onClick = onGenerateAndPlay,
                enabled = !uiState.isGenerating,
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LanternGold,
                    contentColor = NightMidnight,
                    disabledContainerColor = LanternGoldSoft,
                    disabledContentColor = LanternGoldBright,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .testTag("generate_play_button"),
            ) {
                if (uiState.isGenerating) {
                    CircularProgressIndicator(
                        color = LanternGoldBright,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.btn_generating),
                        style = MaterialTheme.typography.titleMedium,
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.btn_generate_and_play),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Player Controls Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                color = NightSurface.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, NightSurfaceBorder),
                tonalElevation = 4.dp,
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Progress slider
                    val duration = playback.durationMs.coerceAtLeast(1_000L)
                    val sliderValue = if (isLoaded) {
                        (playback.currentPositionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
                    } else {
                        0f
                    }

                    Slider(
                        value = sliderValue,
                        onValueChange = { frac ->
                            if (isLoaded) {
                                onSeekTo((frac * duration).toLong())
                            }
                        },
                        enabled = isLoaded,
                        colors = SliderDefaults.colors(
                            thumbColor = LanternGoldBright,
                            activeTrackColor = LanternGold,
                            inactiveTrackColor = NightSurfaceHigh,
                            disabledThumbColor = MutedStarlight,
                            disabledActiveTrackColor = NightSurfaceBorder,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = formatDurationPersian(if (isLoaded) playback.currentPositionMs else 0L),
                            style = MaterialTheme.typography.labelMedium,
                            color = SoftCream,
                        )
                        Text(
                            text = formatDurationPersian(if (isLoaded) playback.durationMs else 0L),
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedStarlight,
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Big accessible Play/Pause, Loop & Sleep Timer buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Loop toggle button
                        PlayerControlTile(
                            icon = Icons.Rounded.Repeat,
                            label = stringResource(R.string.btn_loop),
                            isActive = playback.isLooping,
                            activeColor = LanternGold,
                            activeContainer = LanternGoldSoft,
                            onClick = onToggleLoop,
                            testTag = "loop_toggle_button",
                            contentDescription = stringResource(R.string.cd_loop),
                        )

                        // Central Play / Pause button
                        Surface(
                            onClick = onTogglePlayPause,
                            shape = CircleShape,
                            color = LanternGold,
                            contentColor = NightMidnight,
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .size(72.dp)
                                .testTag("play_pause_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = stringResource(R.string.cd_play_pause),
                                    modifier = Modifier.size(38.dp),
                                )
                            }
                        }

                        // Sleep timer button
                        val timerLabel = if (playback.sleepTimerMinutes != null) {
                            formatSleepTimerPersian(playback.sleepRemainingMs)
                        } else {
                            stringResource(R.string.btn_timer)
                        }
                        PlayerControlTile(
                            icon = Icons.Rounded.Timer,
                            label = timerLabel,
                            isActive = playback.sleepTimerMinutes != null,
                            activeColor = TranquilTeal,
                            activeContainer = TranquilTealContainer,
                            onClick = onOpenSleepTimer,
                            testTag = "sleep_timer_button",
                            contentDescription = stringResource(R.string.cd_timer),
                        )
                    }

                    // Active sleep timer subtle banner
                    AnimatedVisibility(
                        visible = playback.sleepTimerMinutes != null,
                        enter = fadeIn(),
                        exit = fadeOut(),
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(top = 12.dp)
                                .clip(RoundedCornerShape(50))
                                .background(TranquilTealContainer)
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Bedtime,
                                contentDescription = null,
                                tint = TranquilTeal,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = stringResource(R.string.timer_remaining_prefix) +
                                    formatSleepTimerPersian(playback.sleepRemainingMs),
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmCream,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Voice quick selector
            SectionHeader(
                title = stringResource(R.string.player_section_voice),
                actionLabel = "مدیریت صداها",
                onAction = onGoToVoices,
            )
            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(uiState.voices, key = { it.id }) { voice ->
                    VoiceQuickChip(
                        voice = voice,
                        selected = voice.id == selectedVoice?.id,
                        onClick = { onSelectVoice(voice.id) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Lullaby quick selector
            SectionHeader(
                title = stringResource(R.string.player_section_lullaby),
                actionLabel = null,
                onAction = null,
            )
            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(uiState.lullabies, key = { it.id }) { lullaby ->
                    LullabyQuickChip(
                        lullaby = lullaby,
                        selected = lullaby.id == selectedLullaby?.id,
                        onClick = { onSelectLullaby(lullaby.id) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Readable Lyrics Card
            if (selectedLullaby != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = NightSurface.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, NightSurfaceBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MenuBook,
                                contentDescription = null,
                                tint = LanternGold,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "${stringResource(R.string.lyrics_heading)} — ${selectedLullaby.title}",
                                style = MaterialTheme.typography.titleMedium,
                                color = LanternGoldBright,
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = selectedLullaby.lyrics,
                            style = MaterialTheme.typography.bodyLarge,
                            color = WarmCream,
                            textAlign = TextAlign.Start,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }

    if (uiState.showSleepTimerSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onDismissSleepTimer,
            sheetState = sheetState,
            containerColor = NightSurface,
            contentColor = WarmCream,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = LanternGold,
                        modifier = Modifier.size(26.dp),
                    )
                    Text(
                        text = stringResource(R.string.btn_timer),
                        style = MaterialTheme.typography.headlineSmall,
                        color = WarmCream,
                    )
                }
                Text(
                    text = "صدا در ۱۰ ثانیه پایانی به نرمی کم و سپس متوقف می‌شود.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedStarlight,
                )
                Spacer(modifier = Modifier.height(4.dp))

                val options: List<Pair<Int?, String>> = listOf(
                    null to stringResource(R.string.timer_off),
                    15 to stringResource(R.string.timer_15),
                    30 to stringResource(R.string.timer_30),
                    60 to stringResource(R.string.timer_60),
                )
                options.forEach { (minutes, label) ->
                    val isSelected = playback.sleepTimerMinutes == minutes
                    Surface(
                        onClick = { onSelectSleepTimer(minutes) },
                        shape = RoundedCornerShape(18.dp),
                        color = if (isSelected) TranquilTealContainer else NightSurfaceHigh,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) TranquilTeal else NightSurfaceBorder,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isSelected) TranquilTeal else WarmCream,
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = TranquilTeal,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerControlTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isActive: Boolean,
    activeColor: androidx.compose.ui.graphics.Color,
    activeContainer: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    testTag: String,
    contentDescription: String,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (isActive) activeContainer else NightSurfaceHigh,
        border = BorderStroke(
            width = 1.dp,
            color = if (isActive) activeColor.copy(alpha = 0.65f) else NightSurfaceBorder,
        ),
        modifier = Modifier
            .widthIn(min = 90.dp)
            .heightIn(min = 60.dp)
            .testTag(testTag),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (isActive) activeColor else SoftCream,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (isActive) activeColor else SoftCream,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String?,
    onAction: (() -> Unit)?,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = WarmCream,
        )
        if (actionLabel != null && onAction != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelMedium,
                color = LanternGold,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
private fun VoiceQuickChip(
    voice: VoiceProfile,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (selected) LanternGoldSoft else NightSurface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) LanternGold else NightSurfaceBorder,
        ),
        modifier = Modifier.heightIn(min = 52.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = stringResource(R.string.cd_select_voice),
                tint = if (selected) LanternGoldBright else MutedStarlight,
                modifier = Modifier.size(18.dp),
            )
            Column {
                Text(
                    text = voice.name,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) LanternGoldBright else WarmCream,
                    maxLines = 1,
                )
                Text(
                    text = voice.roleLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) SoftCream else MutedStarlight,
                )
            }
        }
    }
}

@Composable
private fun LullabyQuickChip(
    lullaby: Lullaby,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (selected) LanternGoldSoft else NightSurface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) LanternGold else NightSurfaceBorder,
        ),
        modifier = Modifier.heightIn(min = 52.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = stringResource(R.string.cd_select_lullaby),
                tint = if (selected) LanternGoldBright else MutedStarlight,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = lullaby.title,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) LanternGoldBright else WarmCream,
                maxLines = 1,
            )
        }
    }
}
