package com.example.audio

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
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
import java.util.UUID

data class RecordedAudioResult(
    val file: File,
    val durationMs: Long,
)

class AudioRecorderManager(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var startedAtMs: Long = 0L
    private var meterJob: Job? = null

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _elapsedMs = MutableStateFlow(0L)
    val elapsedMs: StateFlow<Long> = _elapsedMs.asStateFlow()

    private val _amplitude = MutableStateFlow(0f)
    val amplitude: StateFlow<Float> = _amplitude.asStateFlow()

    fun startRecording(): Result<File> = runCatching {
        stopRecordingQuietly()

        val dir = File(context.filesDir, "voices").apply { mkdirs() }
        val file = File(dir, "mic_${UUID.randomUUID().toString().take(8)}.m4a")
        outputFile = file

        val mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }

        mediaRecorder.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setAudioSamplingRate(44_100)
            setAudioEncodingBitRate(192_000) // کیفیت بالاتر برای شبیه‌سازی دقیق‌تر صدا
            setOutputFile(file.absolutePath)
            prepare()
            start()
        }

        recorder = mediaRecorder
        startedAtMs = System.currentTimeMillis()
        _elapsedMs.value = 0L
        _amplitude.value = 0.08f
        _isRecording.value = true

        meterJob = scope.launch {
            while (isActive && _isRecording.value) {
                _elapsedMs.value = System.currentTimeMillis() - startedAtMs
                val rawAmp = runCatching { recorder?.maxAmplitude ?: 0 }.getOrDefault(0)
                val normalized = (rawAmp / 16_000f).coerceIn(0.06f, 1f)
                _amplitude.value = normalized
                delay(90L)
            }
        }

        file
    }

    fun stopRecording(): RecordedAudioResult? {
        val file = outputFile
        val elapsed = if (startedAtMs > 0L) {
            (System.currentTimeMillis() - startedAtMs).coerceAtLeast(0L)
        } else {
            _elapsedMs.value
        }

        val stoppedCleanly = runCatching {
            recorder?.stop()
            true
        }.getOrDefault(false)

        // جلوگیری از پاک شدن فایل معتبر در فراخوانی‌های بعدی
        outputFile = null
        startedAtMs = 0L
        stopRecordingQuietly()

        return if (stoppedCleanly && file != null && file.exists() && file.length() > 0L) {
            RecordedAudioResult(file = file, durationMs = elapsed)
        } else {
            file?.delete()
            null
        }
    }

    fun cancelRecording() {
        val file = outputFile
        outputFile = null
        startedAtMs = 0L
        stopRecordingQuietly()
        file?.delete()
    }

    private fun stopRecordingQuietly() {
        meterJob?.cancel()
        meterJob = null
        runCatching { recorder?.reset() }
        runCatching { recorder?.release() }
        recorder = null
        _isRecording.value = false
        _amplitude.value = 0f
    }

    fun release() {
        if (_isRecording.value) {
            cancelRecording()
        } else {
            stopRecordingQuietly()
        }
        scope.cancel()
    }
}
