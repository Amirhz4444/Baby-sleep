package com.example.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioRecorderManager
import com.example.audio.LullabyAudioPlayer
import com.example.audio.PlayerPlaybackState
import com.example.data.model.Lullaby
import com.example.data.model.VoiceProfile
import com.example.data.model.VoiceSourceType
import com.example.data.repository.LullabyRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

enum class AppTab {
    PLAYER,
    VOICES,
    LIBRARY,
}

data class PendingVoiceDraft(
    val file: File,
    val sourceType: VoiceSourceType,
    val durationMs: Long,
    val suggestedName: String = "",
)

data class LullabyUiState(
    val currentTab: AppTab = AppTab.PLAYER,
    val voices: List<VoiceProfile> = emptyList(),
    val lullabies: List<Lullaby> = emptyList(),
    val selectedVoiceId: String? = null,
    val selectedLullabyId: String? = null,
    val generatedForVoiceId: String? = null,
    val generatedForLullabyId: String? = null,
    val isGenerating: Boolean = false,
    val isCloningVoice: Boolean = false,
    val isSimulatedAudio: Boolean = true,
    val searchQuery: String = "",
    val pendingVoiceDraft: PendingVoiceDraft? = null,
    val showAddLullabyDialog: Boolean = false,
    val showSleepTimerSheet: Boolean = false,
    val playback: PlayerPlaybackState = PlayerPlaybackState(),
    val isRecording: Boolean = false,
    val recordingElapsedMs: Long = 0L,
    val recordingAmplitude: Float = 0f,
    val expandedLullabyId: String? = null,
) {
    val selectedVoice: VoiceProfile?
        get() = voices.firstOrNull { it.id == selectedVoiceId } ?: voices.firstOrNull()

    val selectedLullaby: Lullaby?
        get() = lullabies.firstOrNull { it.id == selectedLullabyId } ?: lullabies.firstOrNull()

    val isCurrentSelectionLoaded: Boolean
        get() = playback.activeAudioPath != null &&
            !playback.isPreviewPlaying &&
            generatedForVoiceId == selectedVoice?.id &&
            generatedForLullabyId == selectedLullaby?.id

    val filteredLullabies: List<Lullaby>
        get() {
            val q = searchQuery.trim()
            if (q.isEmpty()) return lullabies
            return lullabies.filter {
                it.title.contains(q, ignoreCase = true) ||
                    it.lyrics.contains(q, ignoreCase = true) ||
                    it.subtitle.contains(q, ignoreCase = true)
            }
        }
}

class LullabyViewModel(
    private val repository: LullabyRepository,
    private val recorder: AudioRecorderManager,
    private val player: LullabyAudioPlayer,
) : ViewModel() {

    private val _localState = MutableStateFlow(LullabyUiState())

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    val uiState: StateFlow<LullabyUiState> = combine(
        _localState,
        repository.allVoices,
        repository.allLullabies,
        player.state,
        combine(
            recorder.isRecording,
            recorder.elapsedMs,
            recorder.amplitude,
        ) { rec, elapsed, amp -> Triple(rec, elapsed, amp) },
    ) { local, voices, lullabies, playback, recTuple ->
        val resolvedVoiceId = local.selectedVoiceId
            ?.takeIf { id -> voices.any { it.id == id } }
            ?: voices.firstOrNull()?.id
        val resolvedLullabyId = local.selectedLullabyId
            ?.takeIf { id -> lullabies.any { it.id == id } }
            ?: lullabies.firstOrNull()?.id

        local.copy(
            voices = voices,
            lullabies = lullabies,
            selectedVoiceId = resolvedVoiceId,
            selectedLullabyId = resolvedLullabyId,
            playback = playback,
            isRecording = recTuple.first,
            recordingElapsedMs = recTuple.second,
            recordingAmplitude = recTuple.third,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LullabyUiState(),
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectTab(tab: AppTab) {
        _localState.value = _localState.value.copy(currentTab = tab)
    }

    fun selectVoice(voiceId: String) {
        _localState.value = _localState.value.copy(selectedVoiceId = voiceId)
    }

    fun selectLullaby(lullabyId: String, openPlayer: Boolean = false) {
        _localState.value = _localState.value.copy(
            selectedLullabyId = lullabyId,
            currentTab = if (openPlayer) AppTab.PLAYER else _localState.value.currentTab,
        )
    }

    fun updateSearchQuery(query: String) {
        _localState.value = _localState.value.copy(searchQuery = query)
    }

    fun toggleExpandedLullaby(lullabyId: String) {
        val current = _localState.value.expandedLullabyId
        _localState.value = _localState.value.copy(
            expandedLullabyId = if (current == lullabyId) null else lullabyId,
        )
    }

    fun setSleepTimerSheetVisible(visible: Boolean) {
        _localState.value = _localState.value.copy(showSleepTimerSheet = visible)
    }

    fun setAddLullabyDialogVisible(visible: Boolean) {
        _localState.value = _localState.value.copy(showAddLullabyDialog = visible)
    }

    fun generateAndPlaySelected() {
        val snapshot = uiState.value
        val voice = snapshot.selectedVoice
        val lullaby = snapshot.selectedLullaby
        if (voice == null) {
            emitMessage("لطفاً ابتدا یک صدا انتخاب یا ضبط کنید.")
            selectTab(AppTab.VOICES)
            return
        }
        if (lullaby == null) {
            emitMessage("لطفاً یک لالایی از کتابخانه انتخاب کنید.")
            return
        }
        if (snapshot.isGenerating) return

        viewModelScope.launch {
            _localState.value = _localState.value.copy(isGenerating = true)
            val result = repository.generateLullabyAudio(voice = voice, lullaby = lullaby)
            result.onSuccess { generated ->
                player.loadAndPlay(
                    audioFile = generated.audioFile,
                    loop = uiState.value.playback.isLooping,
                    isPreview = false,
                ).onSuccess {
                    _localState.value = _localState.value.copy(
                        generatedForVoiceId = voice.id,
                        generatedForLullabyId = lullaby.id,
                        isSimulatedAudio = generated.isSimulated,
                    )
                    emitMessage("لالایی «${lullaby.title}» با ${voice.name} آماده پخش شد")
                }.onFailure { err ->
                    emitMessage(err.message ?: "خطا در پخش فایل صوتی")
                }
            }.onFailure { err ->
                emitMessage(err.message ?: "خطا در ساخت لالایی")
            }
            _localState.value = _localState.value.copy(isGenerating = false)
        }
    }

    fun togglePlayPause() {
        if (!uiState.value.isCurrentSelectionLoaded) {
            generateAndPlaySelected()
        } else {
            player.togglePlayPause()
        }
    }

    fun seekTo(positionMs: Long) {
        player.seekTo(positionMs)
    }

    fun toggleLoop() {
        val next = !uiState.value.playback.isLooping
        player.setLooping(next)
        emitMessage(if (next) "تکرار مداوم روشن شد" else "تکرار مداوم خاموش شد")
    }

    fun selectSleepTimer(minutes: Int?) {
        player.setSleepTimer(minutes)
        _localState.value = _localState.value.copy(showSleepTimerSheet = false)
        val msg = if (minutes == null) {
            "تایمر خواب خاموش شد"
        } else {
            "تایمر خواب برای $minutes دقیقه تنظیم شد"
        }
        emitMessage(msg)
    }

    fun previewVoice(profile: VoiceProfile) {
        if (uiState.value.playback.isPreviewPlaying &&
            uiState.value.playback.previewVoiceId == profile.id
        ) {
            player.stop()
            return
        }

        val samplePath = profile.sampleFilePath
        if (!samplePath.isNullOrBlank() && File(samplePath).exists()) {
            player.loadAndPlay(
                audioFile = File(samplePath),
                loop = false,
                isPreview = true,
                previewVoiceId = profile.id,
            ).onFailure {
                emitMessage("امکان پخش این نمونه صدا وجود ندارد.")
            }
        } else {
            // For preset mock voices, generate a gentle short sample preview
            viewModelScope.launch {
                val previewLullaby = uiState.value.selectedLullaby ?: return@launch
                repository.generateLullabyAudio(voice = profile, lullaby = previewLullaby)
                    .onSuccess { generated ->
                        player.loadAndPlay(
                            audioFile = generated.audioFile,
                            loop = false,
                            isPreview = true,
                            previewVoiceId = profile.id,
                        )
                    }
                    .onFailure {
                        emitMessage("خطا در پخش پیش‌نمایش صدا")
                    }
            }
        }
    }

    fun startRecording() {
        // Pause active lullaby playback so the mic records cleanly
        if (uiState.value.playback.isPlaying || uiState.value.playback.isPreviewPlaying) {
            player.stop()
        }
        recorder.startRecording().onFailure {
            emitMessage("شروع ضبط با میکروفون ناموفق بود. لطفاً دسترسی میکروفون را بررسی کنید.")
        }
    }

    fun stopRecording() {
        val result = recorder.stopRecording()
        if (result == null) {
            emitMessage("زمان ضبط خیلی کوتاه بود. لطفاً چند ثانیه بیشتر صحبت کنید.")
            return
        }
        _localState.value = _localState.value.copy(
            pendingVoiceDraft = PendingVoiceDraft(
                file = result.file,
                sourceType = VoiceSourceType.MIC,
                durationMs = result.durationMs,
                suggestedName = "صدای مامان",
            ),
        )
    }

    fun onAudioFilePicked(uri: Uri) {
        viewModelScope.launch {
            repository.importAudioUriToInternalStorage(uri)
                .onSuccess { (file, durationMs) ->
                    _localState.value = _localState.value.copy(
                        pendingVoiceDraft = PendingVoiceDraft(
                            file = file,
                            sourceType = VoiceSourceType.UPLOAD,
                            durationMs = durationMs,
                            suggestedName = "صدای مامان‌بزرگ",
                        ),
                    )
                }
                .onFailure { err ->
                    emitMessage(err.message ?: "خطا در بارگذاری فایل صوتی")
                }
        }
    }

    fun dismissVoiceDraft() {
        val draft = _localState.value.pendingVoiceDraft
        _localState.value = _localState.value.copy(pendingVoiceDraft = null)
        // Clean up temporary unsaved file
        draft?.file?.let { file ->
            runCatching {
                if (file.exists()) file.delete()
            }
        }
    }

    fun confirmSaveVoiceDraft(name: String, roleLabel: String) {
        val draft = _localState.value.pendingVoiceDraft ?: return
        val cleanName = name.trim()
        if (cleanName.isEmpty()) {
            emitMessage("لطفاً نامی برای این صدا بنویسید.")
            return
        }

        viewModelScope.launch {
            _localState.value = _localState.value.copy(isCloningVoice = true)
            repository.saveClonedVoice(
                audioFile = draft.file,
                name = cleanName,
                roleLabel = roleLabel,
                sourceType = draft.sourceType,
                durationMs = draft.durationMs,
            ).onSuccess { savedProfile ->
                _localState.value = _localState.value.copy(
                    pendingVoiceDraft = null,
                    selectedVoiceId = savedProfile.id,
                    isCloningVoice = false,
                )
                emitMessage("«${savedProfile.name}» با موفقیت ذخیره و انتخاب شد")
            }.onFailure { err ->
                _localState.value = _localState.value.copy(isCloningVoice = false)
                emitMessage(err.message ?: "خطا در ذخیره پروفایل صدا")
            }
        }
    }

    fun deleteVoice(profile: VoiceProfile) {
        viewModelScope.launch {
            if (uiState.value.playback.previewVoiceId == profile.id) {
                player.stop()
            }
            repository.deleteVoice(profile)
            emitMessage("«${profile.name}» حذف شد")
        }
    }

    fun addCustomLullaby(title: String, lyrics: String) {
        viewModelScope.launch {
            repository.addCustomLullaby(title = title, lyrics = lyrics)
                .onSuccess { lullaby ->
                    _localState.value = _localState.value.copy(
                        showAddLullabyDialog = false,
                        selectedLullabyId = lullaby.id,
                    )
                    emitMessage("لالایی «${lullaby.title}» اضافه شد")
                }
                .onFailure { err ->
                    emitMessage(err.message ?: "خطا در افزودن لالایی")
                }
        }
    }

    fun deleteLullaby(lullaby: Lullaby) {
        viewModelScope.launch {
            repository.deleteLullaby(lullaby)
            emitMessage("لالایی حذف شد")
        }
    }

    fun onPermissionDeniedMessage() {
        emitMessage("برای ضبط صدا، لطفاً اجازه دسترسی به میکروفون را بدهید.")
    }

    private fun emitMessage(message: String) {
        _snackbarEvents.tryEmit(message)
    }

    override fun onCleared() {
        super.onCleared()
        recorder.release()
        player.release()
    }

    class Factory(
        private val repository: LullabyRepository,
        private val recorder: AudioRecorderManager,
        private val player: LullabyAudioPlayer,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LullabyViewModel(repository, recorder, player) as T
        }
    }
}
