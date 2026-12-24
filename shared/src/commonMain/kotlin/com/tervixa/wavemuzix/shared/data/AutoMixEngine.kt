package com.tervixa.wavemuzix.shared.data

import com.tervixa.wavemuzix.shared.model.AudioFxPreset
import com.tervixa.wavemuzix.shared.model.CrossfadeCurve
import com.tervixa.wavemuzix.shared.model.RepeatMode
import com.tervixa.wavemuzix.shared.model.Song
import com.tervixa.wavemuzix.shared.platform.PlatformAudioEffects
import com.tervixa.wavemuzix.shared.platform.PlatformAudioEngine
import com.tervixa.wavemuzix.shared.platform.PlaybackStateSnapshot
import com.tervixa.wavemuzix.shared.platform.createPlatformAudioEffects
import com.tervixa.wavemuzix.shared.platform.createPlatformAudioEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object CrossfadeCurves {
    /**
     * Computes (outgoingGain, incomingGain) for normalized progress t in [0f, 1f].
     */
    fun gains(progress: Float, curve: CrossfadeCurve): Pair<Float, Float> {
        val t = progress.coerceIn(0f, 1f)
        return when (curve) {
            CrossfadeCurve.EQUAL_POWER -> {
                val angle = (t * PI * 0.5).toFloat()
                cos(angle).coerceIn(0f, 1f) to sin(angle).coerceIn(0f, 1f)
            }
            CrossfadeCurve.S_CURVE -> {
                val smooth = t * t * (3f - 2f * t)
                (1f - smooth).coerceIn(0f, 1f) to smooth.coerceIn(0f, 1f)
            }
            CrossfadeCurve.LINEAR -> {
                (1f - t).coerceIn(0f, 1f) to t
            }
        }
    }
}

object AudioFxPresets {
    val Flat = AudioFxPreset("flat", "Flat", listOf(0f, 0f, 0f, 0f, 0f))
    val BassBoost = AudioFxPreset("bass", "Deep Bass", listOf(5.5f, 3.5f, 0.5f, 0f, 1.0f), bassBoostStrength = 0.65f)
    val VocalClarity = AudioFxPreset("vocal", "Vocal Clarity", listOf(-1.5f, 1.0f, 4.0f, 3.0f, 1.5f))
    val Spatial8D = AudioFxPreset("spatial_8d", "8D Spatial", listOf(2.0f, 1.0f, 1.5f, 2.5f, 3.0f), spatial8DEnabled = true, spatial8DSpeedHz = 0.16f)
    val LateNight = AudioFxPreset("late_night", "Late Night", listOf(2.5f, 1.5f, -1.0f, -1.5f, 0.5f))

    val all: List<AudioFxPreset> = listOf(Flat, BassBoost, VocalClarity, Spatial8D, LateNight)
}

data class SharedQueueState(
    val queue: List<Song> = WaveLocalStore.defaultShowcaseTracks(),
    val currentIndex: Int = 0,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val activeFxPreset: AudioFxPreset = AudioFxPresets.Flat
) {
    val activeSong: Song? get() = queue.getOrNull(currentIndex)
}

/**
 * Shared cross-platform playback & queue coordinator delegating audio decoding/output
 * to [PlatformAudioEngine] (Media3 on Android, AVPlayer on iOS, JVM Desktop bridge on macOS/Windows/Linux).
 */
class SharedMusicPlayer(
    private val engine: PlatformAudioEngine = createPlatformAudioEngine(),
    private val audioEffects: PlatformAudioEffects = createPlatformAudioEffects(),
    private val localStore: WaveLocalStore? = null
) {
    val playbackState: StateFlow<PlaybackStateSnapshot> = engine.playbackState

    private val _queueState = MutableStateFlow(SharedQueueState())
    val queueState: StateFlow<SharedQueueState> = _queueState.asStateFlow()

    fun playSong(song: Song, newQueue: List<Song>? = null) {
        _queueState.update { state ->
            val targetQueue = when {
                !newQueue.isNullOrEmpty() -> newQueue
                state.queue.any { it.videoId == song.videoId } -> state.queue
                else -> state.queue + song
            }
            val idx = targetQueue.indexOfFirst { it.videoId == song.videoId }.coerceAtLeast(0)
            state.copy(queue = targetQueue, currentIndex = idx)
        }
        engine.prepareAndPlay(song)
        localStore?.recordPlay(song)
    }

    fun togglePlayPause() {
        val snap = playbackState.value
        if (snap.currentSong == null) {
            queueState.value.activeSong?.let { playSong(it) }
            return
        }
        if (snap.isPlaying) engine.pause() else engine.play()
    }

    fun skipNext() {
        val state = _queueState.value
        if (state.queue.isEmpty()) return
        val nextIndex = when {
            state.repeatMode == RepeatMode.ONE -> state.currentIndex
            state.currentIndex + 1 < state.queue.size -> state.currentIndex + 1
            state.repeatMode == RepeatMode.ALL -> 0
            else -> 0
        }
        _queueState.update { it.copy(currentIndex = nextIndex) }
        val song = state.queue[nextIndex]
        engine.prepareAndPlay(song)
        localStore?.recordPlay(song)
    }

    fun skipPrevious() {
        val state = _queueState.value
        if (state.queue.isEmpty()) return
        if (playbackState.value.positionMs > 3_000L) {
            engine.seekTo(0L)
            return
        }
        val prevIndex = if (state.currentIndex > 0) state.currentIndex - 1 else state.queue.lastIndex
        _queueState.update { it.copy(currentIndex = prevIndex) }
        val song = state.queue[prevIndex]
        engine.prepareAndPlay(song)
        localStore?.recordPlay(song)
    }

    fun seekTo(positionMs: Long) = engine.seekTo(positionMs.coerceAtLeast(0L))

    fun setVolume(volume: Float) = engine.setVolume(volume.coerceIn(0f, 1f))

    fun toggleShuffle() {
        _queueState.update { it.copy(shuffleEnabled = !it.shuffleEnabled) }
    }

    fun cycleRepeatMode() {
        _queueState.update { state ->
            val next = when (state.repeatMode) {
                RepeatMode.OFF -> RepeatMode.ALL
                RepeatMode.ALL -> RepeatMode.ONE
                RepeatMode.ONE -> RepeatMode.OFF
            }
            state.copy(repeatMode = next)
        }
    }

    fun applyFxPreset(preset: AudioFxPreset) {
        audioEffects.applyPreset(preset)
        _queueState.update { it.copy(activeFxPreset = preset) }
    }

    fun release() {
        audioEffects.release()
        engine.release()
    }
}
