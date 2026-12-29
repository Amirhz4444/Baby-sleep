package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.VoiceProfile
import com.example.data.model.VoiceSourceType
import com.example.ui.components.AnimatedAudioWaveform
import com.example.ui.components.SoftBadge
import com.example.ui.theme.LanternGold
import com.example.ui.theme.LanternGoldBright
import com.example.ui.theme.LanternGoldSoft
import com.example.ui.theme.MutedStarlight
import com.example.ui.theme.NightMidnight
import com.example.ui.theme.NightNavy
import com.example.ui.theme.NightSurface
import com.example.ui.theme.NightSurfaceBorder
import com.example.ui.theme.NightSurfaceHigh
import com.example.ui.theme.SoftCream
import com.example.ui.theme.TranquilTeal
import com.example.ui.theme.TranquilTealContainer
import com.example.ui.theme.WarmCream
import com.example.ui.theme.WarmRose
import com.example.ui.theme.WarmRoseContainer
import com.example.ui.viewmodel.LullabyUiState
import com.example.util.formatDurationPersian

@Composable
fun VoicesScreen(
    uiState: LullabyUiState,
    onBack: () -> Unit,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onPermissionDenied: () -> Unit,
    onAudioPicked: (android.net.Uri) -> Unit,
    onSelectVoice: (String) -> Unit,
    onPreviewVoice: (VoiceProfile) -> Unit,
    onDeleteVoice: (VoiceProfile) -> Unit,
    onConfirmSaveDraft: (name: String, role: String) -> Unit,
    onDismissDraft: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var pendingDeleteVoice by remember { mutableStateOf<VoiceProfile?>(null) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            onStartRecording()
        } else {
            onPermissionDenied()
        }
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            onAudioPicked(uri)
        }
    }

    val heroPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_night)
    } else {
        null
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = contentPadding.calculateTopPadding() + 10.dp,
                bottom = contentPadding.calculateBottomPadding() + 28.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Illustrated Header Banner
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = NightSurface,
                    border = BorderStroke(1.dp, NightSurfaceBorder),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(148.dp),
                    ) {
                        AsyncImage(
                            model = R.drawable.img_hero_night,
                            contentDescription = null,
                            placeholder = heroPreview,
                            error = heroPreview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            NightMidnight.copy(alpha = 0.25f),
                                            NightMidnight.copy(alpha = 0.86f),
                                            NightMidnight.copy(alpha = 0.94f),
                                        ),
                                    ),
                                ),
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = stringResource(R.string.voices_title),
                                style = MaterialTheme.typography.headlineMedium,
                                color = WarmCream,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.voices_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = SoftCream,
                            )
                        }
                    }
                }
            }

            // Recording Studio & Sample Script Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = NightSurface.copy(alpha = 0.95f),
                    border = BorderStroke(
                        width = if (uiState.isRecording) 1.5.dp else 1.dp,
                        color = if (uiState.isRecording) WarmRose else NightSurfaceBorder,
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        // Highlighted Persian sample script for reading aloud
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = NightSurfaceHigh,
                            border = BorderStroke(1.dp, LanternGold.copy(alpha = 0.35f)),
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = stringResource(R.string.sample_script_title),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = LanternGoldBright,
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "«${stringResource(R.string.sample_script_body)}»",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = WarmCream,
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = stringResource(R.string.sample_script_tip),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedStarlight,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Live waveform & timer
                        AnimatedAudioWaveform(
                            isActive = uiState.isRecording,
                            amplitude = if (uiState.isRecording) uiState.recordingAmplitude else 0.14f,
                            barCount = 22,
                            maxHeight = 48.dp,
                            barColor = if (uiState.isRecording) WarmRose else LanternGold,
                            inactiveColor = NightSurfaceHigh,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = formatDurationPersian(uiState.recordingElapsedMs),
                            style = MaterialTheme.typography.headlineMedium,
                            color = if (uiState.isRecording) WarmRose else SoftCream,
                        )
                        if (uiState.isRecording) {
                            Text(
                                text = stringResource(R.string.recording_in_progress),
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmRose,
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        val recordBg by animateColorAsState(
                            targetValue = if (uiState.isRecording) WarmRose else LanternGold,
                            label = "recordBg",
                        )

                        Button(
                            onClick = {
                                if (uiState.isRecording) {
                                    onStopRecording()
                                } else {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO,
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        onStartRecording()
                                    } else {
                                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            },
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = recordBg,
                                contentColor = NightMidnight,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(58.dp)
                                .testTag("record_voice_button"),
                        ) {
                            Icon(
                                imageVector = if (uiState.isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (uiState.isRecording) {
                                    stringResource(R.string.btn_stop_recording)
                                } else {
                                    stringResource(R.string.btn_record_voice)
                                },
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = {
                                audioPickerLauncher.launch(
                                    arrayOf("audio/mpeg", "audio/wav", "audio/x-wav", "audio/*"),
                                )
                            },
                            enabled = !uiState.isRecording,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, NightSurfaceBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = WarmCream,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("upload_audio_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.UploadFile,
                                contentDescription = null,
                                tint = LanternGold,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.btn_upload_audio),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }

            // Section Heading: Saved Voices
            item {
                Text(
                    text = "لیست صداهای ذخیره‌شده (${uiState.voices.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = WarmCream,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }

            // Saved Voices List
            items(uiState.voices, key = { it.id }) { profile ->
                val isSelected = profile.id == uiState.selectedVoice?.id
                val isPreviewing = uiState.playback.isPreviewPlaying &&
                    uiState.playback.previewVoiceId == profile.id
                VoiceProfileCard(
                    profile = profile,
                    isSelected = isSelected,
                    isPreviewing = isPreviewing,
                    onSelect = { onSelectVoice(profile.id) },
                    onPreview = { onPreviewVoice(profile) },
                    onDelete = { pendingDeleteVoice = profile },
                )
            }
        }
    }

    // Dialog to name and save recorded/uploaded voice
    val draft = uiState.pendingVoiceDraft
    if (draft != null) {
        SaveVoiceDialog(
            suggestedName = draft.suggestedName,
            durationMs = draft.durationMs,
            isCloning = uiState.isCloningVoice,
            onSave = onConfirmSaveDraft,
            onDismiss = {
                if (!uiState.isCloningVoice) onDismissDraft()
            },
        )
    }

    // Confirm delete dialog
    val toDelete = pendingDeleteVoice
    if (toDelete != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteVoice = null },
            containerColor = NightSurface,
            titleContentColor = WarmCream,
            textContentColor = SoftCream,
            title = { Text(stringResource(R.string.confirm_delete_title)) },
            text = { Text("آیا مطمئن هستید که می‌خواهید «${toDelete.name}» از لیست صداها حذف شود؟") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteVoice(toDelete)
                        pendingDeleteVoice = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WarmRose,
                        contentColor = NightMidnight,
                    ),
                ) {
                    Text(stringResource(R.string.confirm_delete_btn))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteVoice = null }) {
                    Text(stringResource(R.string.btn_cancel), color = SoftCream)
                }
            },
        )
    }
}

@Composable
private fun VoiceProfileCard(
    profile: VoiceProfile,
    isSelected: Boolean,
    isPreviewing: Boolean,
    onSelect: () -> Unit,
    onPreview: () -> Unit,
    onDelete: () -> Unit,
) {
    val sourceLabel = when (profile.source) {
        VoiceSourceType.MIC -> stringResource(R.string.voice_source_mic)
        VoiceSourceType.UPLOAD -> stringResource(R.string.voice_source_upload)
        VoiceSourceType.PRESET -> stringResource(R.string.voice_source_preset)
    }

    Surface(
        onClick = onSelect,
        shape = RoundedCornerShape(22.dp),
        color = if (isSelected) LanternGoldSoft.copy(alpha = 0.85f) else NightSurface,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) LanternGold else NightSurfaceBorder,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Avatar medallion
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) LanternGold else NightSurfaceHigh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isSelected) Icons.Rounded.GraphicEq else Icons.Rounded.RecordVoiceOver,
                    contentDescription = null,
                    tint = if (isSelected) NightMidnight else LanternGold,
                    modifier = Modifier.size(26.dp),
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = profile.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isSelected) LanternGoldBright else WarmCream,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = stringResource(R.string.voice_active_badge),
                            tint = LanternGold,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SoftBadge(
                        text = profile.roleLabel,
                        containerColor = NightSurfaceHigh,
                        contentColor = SoftCream,
                    )
                    SoftBadge(
                        text = sourceLabel,
                        containerColor = if (profile.isPreset) TranquilTealContainer else WarmRoseContainer,
                        contentColor = if (profile.isPreset) TranquilTeal else WarmCream,
                    )
                    if (profile.durationMs > 0L) {
                        Text(
                            text = formatDurationPersian(profile.durationMs),
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedStarlight,
                        )
                    }
                }
            }

            // Preview audio button (full 48dp touch target)
            IconButton(onClick = onPreview) {
                Icon(
                    imageVector = if (isPreviewing) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(R.string.cd_preview_voice),
                    tint = if (isPreviewing) WarmRose else LanternGold,
                    modifier = Modifier.size(26.dp),
                )
            }

            if (!profile.isPreset) {
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete_item),
                        tint = WarmRose,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SaveVoiceDialog(
    suggestedName: String,
    durationMs: Long,
    isCloning: Boolean,
    onSave: (name: String, role: String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf(suggestedName) }
    val roles = listOf(
        stringResource(R.string.role_mother),
        stringResource(R.string.role_grandmother),
        stringResource(R.string.role_father),
        stringResource(R.string.role_other),
    )
    var selectedRole by remember { mutableStateOf(roles.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NightSurface,
        titleContentColor = WarmCream,
        textContentColor = SoftCream,
        title = {
            Text(
                text = stringResource(R.string.dialog_name_voice_title),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (durationMs > 0L) {
                    Text(
                        text = "مدت نمونه صوتی: ${formatDurationPersian(durationMs)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TranquilTeal,
                    )
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    enabled = !isCloning,
                    singleLine = true,
                    label = { Text(stringResource(R.string.voice_name_label)) },
                    placeholder = { Text(stringResource(R.string.voice_name_placeholder)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LanternGold,
                        unfocusedBorderColor = NightSurfaceBorder,
                        focusedTextColor = WarmCream,
                        unfocusedTextColor = WarmCream,
                        focusedLabelColor = LanternGold,
                        unfocusedLabelColor = MutedStarlight,
                        cursorColor = LanternGold,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                Text(
                    text = stringResource(R.string.voice_role_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = SoftCream,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    roles.forEach { role ->
                        val active = role == selectedRole
                        Surface(
                            onClick = { if (!isCloning) selectedRole = role },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) LanternGoldSoft else NightSurfaceHigh,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (active) LanternGold else NightSurfaceBorder,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = role,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) LanternGoldBright else SoftCream,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 4.dp),
                                )
                            }
                        }
                    }
                }

                if (isCloning) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CircularProgressIndicator(
                            color = LanternGold,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = stringResource(R.string.cloning_in_progress),
                            style = MaterialTheme.typography.bodyMedium,
                            color = LanternGoldBright,
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, selectedRole) },
                enabled = !isCloning && name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LanternGold,
                    contentColor = NightMidnight,
                ),
            ) {
                Text(stringResource(R.string.btn_save_voice))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isCloning,
            ) {
                Text(stringResource(R.string.btn_cancel), color = SoftCream)
            }
        },
    )
}
