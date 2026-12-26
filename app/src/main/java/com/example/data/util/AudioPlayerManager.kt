package com.example.data.util

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.media.RingtoneManager
import android.os.Build
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

data class AudioPlaybackState(
    val isPlaying: Boolean = false,
    val isLoading: Boolean = false,
    val title: String = "",
    val subtitle: String = "",
    val surahNumber: Int = 0,
    val isAdhan: Boolean = false,
    val speed: Float = 1.0f,
    val repeatEnabled: Boolean = false,
    val error: String? = null
)

class AudioPlayerManager(private val context: Context) {
    private var mediaPlayer: MediaPlayer? = null
    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    fun playUrlOrFile(
        url: String,
        localFile: File? = null,
        title: String,
        subtitle: String,
        surahNumber: Int = 0,
        isAdhan: Boolean = false,
        fallbackToAlarmTone: Boolean = false
    ) {
        stop()
        _state.value = AudioPlaybackState(
            isLoading = true,
            title = title,
            subtitle = subtitle,
            surahNumber = surahNumber,
            isAdhan = isAdhan,
            speed = _state.value.speed,
            repeatEnabled = _state.value.repeatEnabled
        )
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(if (isAdhan) AudioAttributes.USAGE_ALARM else AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                isLooping = _state.value.repeatEnabled
                if (localFile != null && localFile.exists()) {
                    setDataSource(localFile.absolutePath)
                } else {
                    setDataSource(url)
                }
                setOnPreparedListener { player ->
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !isAdhan) {
                        try {
                            player.playbackParams = PlaybackParams().setSpeed(_state.value.speed)
                        } catch (_: Exception) { }
                    }
                    player.start()
                    _state.value = _state.value.copy(isPlaying = true, isLoading = false, error = null)
                }
                setOnCompletionListener {
                    if (!it.isLooping) {
                        _state.value = _state.value.copy(isPlaying = false, isLoading = false)
                    }
                }
                setOnErrorListener { _, _, _ ->
                    if (fallbackToAlarmTone) {
                        playSystemToneFallback(title, subtitle)
                    } else {
                        _state.value = _state.value.copy(
                            isPlaying = false,
                            isLoading = false,
                            error = "تعذر تشغيل الصوت. تحقق من الاتصال بالإنترنت."
                        )
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            if (fallbackToAlarmTone) {
                playSystemToneFallback(title, subtitle)
            } else {
                _state.value = _state.value.copy(
                    isPlaying = false,
                    isLoading = false,
                    error = "تعذر تشغيل الملف الصوتي."
                )
            }
        }
    }

    private fun playSystemToneFallback(title: String, subtitle: String) {
        try {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(context, uri)
                setOnPreparedListener {
                    it.start()
                    _state.value = _state.value.copy(isPlaying = true, isLoading = false, title = title, subtitle = "$subtitle (نغمة محلية)")
                }
                setOnCompletionListener {
                    _state.value = _state.value.copy(isPlaying = false)
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (_: Exception) {
            _state.value = _state.value.copy(isPlaying = false, isLoading = false)
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayer ?: return
        try {
            if (mp.isPlaying) {
                mp.pause()
                _state.value = _state.value.copy(isPlaying = false)
            } else {
                mp.start()
                _state.value = _state.value.copy(isPlaying = true)
            }
        } catch (_: Exception) { }
    }

    fun setSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.75f, 1.5f)
        _state.value = _state.value.copy(speed = clamped)
        val mp = mediaPlayer ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && mp.isPlaying) {
            try {
                mp.playbackParams = PlaybackParams().setSpeed(clamped)
            } catch (_: Exception) { }
        }
    }

    fun toggleRepeat() {
        val next = !_state.value.repeatEnabled
        _state.value = _state.value.copy(repeatEnabled = next)
        mediaPlayer?.isLooping = next
    }

    fun stop() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) { }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) { }
        mediaPlayer = null
        _state.value = AudioPlaybackState(speed = _state.value.speed, repeatEnabled = _state.value.repeatEnabled)
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}
