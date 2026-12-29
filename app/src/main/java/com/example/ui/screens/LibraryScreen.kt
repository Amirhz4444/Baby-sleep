package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Lullaby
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
import com.example.ui.theme.WarmRose
import com.example.ui.viewmodel.LullabyUiState

@Composable
fun LibraryScreen(
    uiState: LullabyUiState,
    onBack: () -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleExpand: (String) -> Unit,
    onUseInPlayer: (String) -> Unit,
    onOpenAddDialog: () -> Unit,
    onDismissAddDialog: () -> Unit,
    onSaveCustomLullaby: (title: String, lyrics: String) -> Unit,
    onDeleteLullaby: (Lullaby) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    var pendingDelete by remember { mutableStateOf<Lullaby?>(null) }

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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column {
                    Text(
                        text = stringResource(R.string.library_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = WarmCream,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.library_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedStarlight,
                    )
                }
            }

            // Search input
            item {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchChange,
                    singleLine = true,
                    placeholder = { Text(stringResource(R.string.search_lullaby_placeholder)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = LanternGold,
                        )
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LanternGold,
                        unfocusedBorderColor = NightSurfaceBorder,
                        focusedContainerColor = NightSurface,
                        unfocusedContainerColor = NightSurface,
                        focusedTextColor = WarmCream,
                        unfocusedTextColor = WarmCream,
                        focusedPlaceholderColor = MutedStarlight,
                        unfocusedPlaceholderColor = MutedStarlight,
                        cursorColor = LanternGold,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Add custom lullaby primary button
            item {
                Button(
                    onClick = onOpenAddDialog,
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LanternGold,
                        contentColor = NightMidnight,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("add_lullaby_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.btn_add_lullaby),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }

            val itemsList = uiState.filteredLullabies
            if (itemsList.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = NightSurface,
                        border = BorderStroke(1.dp, NightSurfaceBorder),
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = MutedStarlight,
                                modifier = Modifier.size(40.dp),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "لالایی با این عبارت پیدا نشد.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = SoftCream,
                            )
                        }
                    }
                }
            } else {
                items(itemsList, key = { it.id }) { lullaby ->
                    val isSelected = lullaby.id == uiState.selectedLullaby?.id
                    val isExpanded = lullaby.id == uiState.expandedLullabyId
                    LullabyCard(
                        lullaby = lullaby,
                        isSelected = isSelected,
                        isExpanded = isExpanded,
                        onToggleExpand = { onToggleExpand(lullaby.id) },
                        onUseInPlayer = { onUseInPlayer(lullaby.id) },
                        onDelete = { pendingDelete = lullaby },
                    )
                }
            }
        }
    }

    if (uiState.showAddLullabyDialog) {
        AddLullabyDialog(
            onSave = onSaveCustomLullaby,
            onDismiss = onDismissAddDialog,
        )
    }

    val deleteTarget = pendingDelete
    if (deleteTarget != null) {
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = NightSurface,
            titleContentColor = WarmCream,
            textContentColor = SoftCream,
            title = { Text(stringResource(R.string.confirm_delete_title)) },
            text = { Text("لالایی «${deleteTarget.title}» حذف شود؟") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteLullaby(deleteTarget)
                        pendingDelete = null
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
                TextButton(onClick = { pendingDelete = null }) {
                    Text(stringResource(R.string.btn_cancel), color = SoftCream)
                }
            },
        )
    }
}

@Composable
private fun LullabyCard(
    lullaby: Lullaby,
    isSelected: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onUseInPlayer: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        onClick = onToggleExpand,
        shape = RoundedCornerShape(22.dp),
        color = if (isSelected) LanternGoldSoft.copy(alpha = 0.72f) else NightSurface,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) LanternGold else NightSurfaceBorder,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) LanternGold else NightSurfaceHigh),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = if (isSelected) NightMidnight else LanternGold,
                        modifier = Modifier.size(24.dp),
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = lullaby.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isSelected) LanternGoldBright else WarmCream,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = LanternGold,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SoftBadge(
                            text = if (lullaby.isCustom) {
                                stringResource(R.string.lullaby_custom_badge)
                            } else {
                                stringResource(R.string.lullaby_traditional_badge)
                            },
                            containerColor = if (lullaby.isCustom) TranquilTealContainer else NightSurfaceHigh,
                            contentColor = if (lullaby.isCustom) TranquilTeal else SoftCream,
                        )
                    }
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = SoftCream,
                    modifier = Modifier.size(24.dp),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Preview snippet when collapsed
            if (!isExpanded) {
                Text(
                    text = lullaby.lyrics.lines().take(2).joinToString(" / "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedStarlight,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Full lyrics when expanded
            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 6.dp)) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = NightSurfaceHigh.copy(alpha = 0.7f),
                    ) {
                        Text(
                            text = lullaby.lyrics,
                            style = MaterialTheme.typography.bodyLarge,
                            color = WarmCream,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = onUseInPlayer,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) LanternGold else NightSurfaceHigh,
                        contentColor = if (isSelected) NightMidnight else WarmCream,
                    ),
                    modifier = Modifier.height(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.btn_use_in_player),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                if (lullaby.isCustom) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_item),
                            tint = WarmRose,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AddLullabyDialog(
    onSave: (title: String, lyrics: String) -> Unit,
    onDismiss: () -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var lyrics by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NightSurface,
        titleContentColor = WarmCream,
        textContentColor = SoftCream,
        title = {
            Text(
                text = stringResource(R.string.dialog_add_lullaby_title),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    singleLine = true,
                    label = { Text(stringResource(R.string.lullaby_title_label)) },
                    placeholder = { Text(stringResource(R.string.lullaby_title_placeholder)) },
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
                OutlinedTextField(
                    value = lyrics,
                    onValueChange = { lyrics = it },
                    minLines = 5,
                    maxLines = 8,
                    label = { Text(stringResource(R.string.lullaby_lyrics_label)) },
                    placeholder = { Text(stringResource(R.string.lullaby_lyrics_placeholder)) },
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
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, lyrics) },
                enabled = title.isNotBlank() && lyrics.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LanternGold,
                    contentColor = NightMidnight,
                ),
            ) {
                Text(stringResource(R.string.btn_save_lullaby))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.btn_cancel), color = SoftCream)
            }
        },
    )
}
