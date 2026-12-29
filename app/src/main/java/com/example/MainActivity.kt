package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.AudioRecorderManager
import com.example.audio.LullabyAudioPlayer
import com.example.data.local.AppDatabase
import com.example.data.repository.LullabyRepository
import com.example.data.service.MockVoiceService
import com.example.data.service.ElevenLabsVoiceService
import com.example.data.service.VoiceService
import com.example.ui.components.StarryNightBackground
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.screens.VoicesScreen
import com.example.ui.theme.AvayeLallayiTheme
import com.example.ui.theme.LanternGold
import com.example.ui.theme.LanternGoldBright
import com.example.ui.theme.LanternGoldSoft
import com.example.ui.theme.MutedStarlight
import com.example.ui.theme.NightMidnight
import com.example.ui.theme.NightSurface
import com.example.ui.theme.WarmCream
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.LullabyViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )

        val database = AppDatabase.getInstance(applicationContext)
        // Swap MockVoiceService with ElevenLabsVoiceService when ready to connect a live API key.
                val apiKey = BuildConfig.ELEVENLABS_API_KEY
        val voiceService: VoiceService = if (apiKey.isNotBlank()) {
            ElevenLabsVoiceService(applicationContext, apiKey)
        } else {
            MockVoiceService(applicationContext)
        }
        val repository = LullabyRepository(
            context = applicationContext,
            voiceDao = database.voiceProfileDao(),
            lullabyDao = database.lullabyDao(),
            voiceService = voiceService,
        )
        val recorder = AudioRecorderManager(applicationContext)
        val player = LullabyAudioPlayer()

        setContent {
            AvayeLallayiTheme {
                val vm: LullabyViewModel = viewModel(
                    factory = LullabyViewModel.Factory(
                        repository = repository,
                        recorder = recorder,
                        player = player,
                    ),
                )
                AvayeLallayiApp(viewModel = vm)
            }
        }
    }
}

@Composable
private fun AvayeLallayiApp(viewModel: LullabyViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    StarryNightBackground {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentColor = WarmCream,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = NightSurface,
                        contentColor = WarmCream,
                        actionColor = LanternGold,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.padding(bottom = 6.dp),
                    )
                }
            },
            bottomBar = {
                NavigationBar(
                    containerColor = NightMidnight.copy(alpha = 0.96f),
                    contentColor = WarmCream,
                    tonalElevation = 8.dp,
                ) {
                    NavigationBarItem(
                        selected = uiState.currentTab == AppTab.PLAYER,
                        onClick = { viewModel.selectTab(AppTab.PLAYER) },
                        icon = {
                            Icon(
                                imageVector = if (uiState.currentTab == AppTab.PLAYER) {
                                    Icons.Rounded.Bedtime
                                } else {
                                    Icons.Outlined.Bedtime
                                },
                                contentDescription = stringResource(R.string.nav_player),
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(R.string.nav_player),
                                style = MaterialTheme.typography.labelMedium,
                            )
                        },
                        colors = navItemColors(),
                        modifier = Modifier.testTag("nav_tab_player"),
                    )
                    NavigationBarItem(
                        selected = uiState.currentTab == AppTab.VOICES,
                        onClick = { viewModel.selectTab(AppTab.VOICES) },
                        icon = {
                            Icon(
                                imageVector = if (uiState.currentTab == AppTab.VOICES) {
                                    Icons.Rounded.GraphicEq
                                } else {
                                    Icons.Outlined.GraphicEq
                                },
                                contentDescription = stringResource(R.string.nav_voices),
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(R.string.nav_voices),
                                style = MaterialTheme.typography.labelMedium,
                            )
                        },
                        colors = navItemColors(),
                        modifier = Modifier.testTag("nav_tab_voices"),
                    )
                    NavigationBarItem(
                        selected = uiState.currentTab == AppTab.LIBRARY,
                        onClick = { viewModel.selectTab(AppTab.LIBRARY) },
                        icon = {
                            Icon(
                                imageVector = if (uiState.currentTab == AppTab.LIBRARY) {
                                    Icons.Rounded.MenuBook
                                } else {
                                    Icons.Outlined.MenuBook
                                },
                                contentDescription = stringResource(R.string.nav_library),
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(R.string.nav_library),
                                style = MaterialTheme.typography.labelMedium,
                            )
                        },
                        colors = navItemColors(),
                        modifier = Modifier.testTag("nav_tab_library"),
                    )
                }
            },
        ) { innerPadding ->
            Crossfade(
                targetState = uiState.currentTab,
                animationSpec = tween(durationMillis = 240),
                label = "tabCrossfade",
            ) { tab ->
                when (tab) {
                    AppTab.PLAYER -> PlayerScreen(
                        uiState = uiState,
                        onSelectVoice = viewModel::selectVoice,
                        onSelectLullaby = { id -> viewModel.selectLullaby(id, openPlayer = false) },
                        onGenerateAndPlay = viewModel::generateAndPlaySelected,
                        onTogglePlayPause = viewModel::togglePlayPause,
                        onSeekTo = viewModel::seekTo,
                        onToggleLoop = viewModel::toggleLoop,
                        onOpenSleepTimer = { viewModel.setSleepTimerSheetVisible(true) },
                        onDismissSleepTimer = { viewModel.setSleepTimerSheetVisible(false) },
                        onSelectSleepTimer = viewModel::selectSleepTimer,
                        onGoToVoices = { viewModel.selectTab(AppTab.VOICES) },
                        contentPadding = innerPadding,
                    )

                    AppTab.VOICES -> VoicesScreen(
                        uiState = uiState,
                        onBack = { viewModel.selectTab(AppTab.PLAYER) },
                        onStartRecording = viewModel::startRecording,
                        onStopRecording = viewModel::stopRecording,
                        onPermissionDenied = viewModel::onPermissionDeniedMessage,
                        onAudioPicked = viewModel::onAudioFilePicked,
                        onSelectVoice = viewModel::selectVoice,
                        onPreviewVoice = viewModel::previewVoice,
                        onDeleteVoice = viewModel::deleteVoice,
                        onConfirmSaveDraft = viewModel::confirmSaveVoiceDraft,
                        onDismissDraft = viewModel::dismissVoiceDraft,
                        contentPadding = innerPadding,
                    )

                    AppTab.LIBRARY -> LibraryScreen(
                        uiState = uiState,
                        onBack = { viewModel.selectTab(AppTab.PLAYER) },
                        onSearchChange = viewModel::updateSearchQuery,
                        onToggleExpand = viewModel::toggleExpandedLullaby,
                        onUseInPlayer = { id -> viewModel.selectLullaby(id, openPlayer = true) },
                        onOpenAddDialog = { viewModel.setAddLullabyDialogVisible(true) },
                        onDismissAddDialog = { viewModel.setAddLullabyDialogVisible(false) },
                        onSaveCustomLullaby = viewModel::addCustomLullaby,
                        onDeleteLullaby = viewModel::deleteLullaby,
                        contentPadding = innerPadding,
                    )
                }
            }
        }
    }
}

@Composable
private fun navItemColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = LanternGoldBright,
    selectedTextColor = LanternGoldBright,
    indicatorColor = LanternGoldSoft,
    unselectedIconColor = MutedStarlight,
    unselectedTextColor = MutedStarlight,
)
