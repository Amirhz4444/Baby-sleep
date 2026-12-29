package com.example.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

data class PlayerPlaybackState(
    val isPlaying: Boolean = false,
    val isLooping: Boolean = true,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val sleepTimerMinutes: Int? = null,
    val sleepRemainingMs: Long = 0L,
    val activeAudioPath: String? = null,
    val isPreviewPlaying: Boolean = false,
    val previewVoiceId: String? = null,
)

class LullabyAudioPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private var sleepJob: Job? = null

    private val _state = MutableStateFlow(PlayerPlaybackState())
    val state: StateFlow<PlayerPlaybackState> = _state.asStateFlow()

    fun loadAndPlay(
        audioFile: File,
        loop: Boolean = _state.value.isLooping,
        isPreview: Boolean = false,
        previewVoiceId: String? = null,
    ): Result<Unit> = runCatching {
        releasePlayerOnly()

        val player = MediaPlayer()
        try {
            player.apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build(),
                )
                setDataSource(audioFile.absolutePath)
                isLooping = if (isPreview) false else loop
                setVolume(1f, 1f)
                prepare()
                setOnCompletionListener {
                    if (!it.isLooping) {
                        _state.value = _state.value.copy(
                            isPlaying = false,
                            currentPositionMs = 0L,
                            isPreviewPlaying = false,
                            previewVoiceId = null,
                        )
                        progressJob?.cancel()
                    }
                }
                setOnErrorListener { _, _, _ ->
                    stop()
                    true
                }
                start()
            }
        } catch (e: Exception) {
            runCatching { player.release() }
            throw e
        }

        mediaPlayer = player
        _state.value = _state.value.copy(
            isPlaying = !isPreview,
            isLooping = if (isPreview) _state.value.isLooping else loop,
            currentPositionMs = 0L,
            durationMs = player.duration.toLong().coerceAtLeast(1_000L),
            activeAudioPath = audioFile.absolutePath,
            isPreviewPlaying = isPreview,
            previewVoiceId = if (isPreview) previewVoiceId else null,
        )

        startProgressLoop()
    }

    fun togglePlayPause() {
        val player = mediaPlayer ?: return
        if (_state.value.isPreviewPlaying) {
            stop()
            return
        }
        if (player.isPlaying) {
            player.pause()
            _state.value = _state.value.copy(isPlaying = false)
            progressJob?.cancel()
        } else {
            player.setVolume(1f, 1f)
            player.start()
            _state.value = _state.value.copy(isPlaying = true)
            startProgressLoop()
        }
    }

    fun seekTo(positionMs: Long) {
        val player = mediaPlayer ?: return
        val bounded = positionMs.coerceIn(0L, _state.value.durationMs)
        runCatching {
            player.seekTo(bounded.toInt())
            _state.value = _state.value.copy(currentPositionMs = bounded)
        }
    }

    fun setLooping(enabled: Boolean) {
        _state.value = _state.value.copy(isLooping = enabled)
        if (!_state.value.isPreviewPlaying) {
            runCatching { mediaPlayer?.isLooping = enabled }
        }
    }

    fun setSleepTimer(minutes: Int?) {
        sleepJob?.cancel()
        sleepJob = null

        if (minutes == null || minutes <= 0) {
            runCatching { mediaPlayer?.setVolume(1f, 1f) }
            _state.value = _state.value.copy(
                sleepTimerMinutes = null,
                sleepRemainingMs = 0L,
            )
            return
        }

        val totalMs = minutes * 60_000L
        val endTimeMs = System.currentTimeMillis() + totalMs
        _state.value = _state.value.copy(
            sleepTimerMinutes = minutes,
            sleepRemainingMs = totalMs,
        )

        sleepJob = scope.launch {
            while (isActive) {
                val remaining = (endTimeMs - System.currentTimeMillis()).coerceAtLeast(0L)
                _state.value = _state.value.copy(sleepRemainingMs = remaining)

                // Soft lullaby fade-out over the final 10 seconds
                if (remaining in 1..10_000L) {
                    val vol = (remaining / 10_000f).coerceIn(0.05f, 1f)
                    runCatching { mediaPlayer?.setVolume(vol, vol) }
                }

                if (remaining == 0L) {
                    runCatching { mediaPlayer?.pause() }
                    runCatching { mediaPlayer?.setVolume(1f, 1f) }
                    _state.value = _state.value.copy(
                        isPlaying = false,
                        sleepTimerMinutes = null,
                        sleepRemainingMs = 0L,
                    )
                    progressJob?.cancel()
                    break
                }
                delay(500L)
            }
        }
    }

    fun stop() {
        releasePlayerOnly()
        _state.value = _state.value.copy(
            isPlaying = false,
            currentPositionMs = 0L,
            isPreviewPlaying = false,
            previewVoiceId = null,
        )
    }

    private fun startProgressLoop() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val player = mediaPlayer
                if (player != null && runCatching { player.isPlaying }.getOrDefault(false)) {
                    val pos = runCatching { player.currentPosition.toLong() }.getOrDefault(0L)
                    val dur = runCatching { player.duration.toLong() }.getOrDefault(_state.value.durationMs)
                    _state.value = _state.value.copy(
                        currentPositionMs = pos.coerceIn(0L, dur.coerceAtLeast(1L)),
                        durationMs = dur.coerceAtLeast(1_000L),
                    )
                }
                delay(200L)
            }
        }
    }

    private fun releasePlayerOnly() {
        progressJob?.cancel()
        progressJob = null
        runCatching { mediaPlayer?.stop() }
        runCatching { mediaPlayer?.reset() }
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null
    }

    fun release() {
        sleepJob?.cancel()
        sleepJob = null
        releasePlayerOnly()
        scope.cancel()
    }
}
