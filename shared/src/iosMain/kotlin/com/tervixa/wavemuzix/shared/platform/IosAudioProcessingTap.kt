@file:OptIn(ExperimentalForeignApi::class)

package com.tervixa.wavemuzix.shared.platform

import kotlinx.cinterop.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import platform.AVFoundation.AVAsset
import platform.AVFoundation.AVAssetTrack
import platform.AVFoundation.AVMediaTypeAudio
import platform.AVFoundation.AVMutableAudioMix
import platform.AVFoundation.AVMutableAudioMixInputParameters
import platform.AVFoundation.AVPlayerItem
import platform.AVFoundation.loadTracksWithMediaType
import platform.AVFoundation.setAudioMix
import platform.CoreAudioTypes.AudioBufferList
import platform.CoreAudioTypes.AudioStreamBasicDescription
import platform.CoreAudioTypes.kAudioFormatFlagIsFloat
import platform.CoreFoundation.CFRelease
import platform.CoreMedia.CMItemCount
import platform.CoreMedia.CMItemCountVar
import platform.MediaToolbox.MTAudioProcessingTapCallbacks
import platform.MediaToolbox.MTAudioProcessingTapCreate
import platform.MediaToolbox.MTAudioProcessingTapFlags
import platform.MediaToolbox.MTAudioProcessingTapFlagsVar
import platform.MediaToolbox.MTAudioProcessingTapGetSourceAudio
import platform.MediaToolbox.MTAudioProcessingTapGetStorage
import platform.MediaToolbox.MTAudioProcessingTapRef
import platform.MediaToolbox.MTAudioProcessingTapRefVar
import platform.MediaToolbox.kMTAudioProcessingTapCallbacksVersion_0
import platform.MediaToolbox.kMTAudioProcessingTapCreationFlag_PreEffects
import platform.MediaToolbox.kMTAudioProcessingTapFlag_EndOfStream
import platform.MediaToolbox.kMTAudioProcessingTapFlag_StartOfStream
import platform.darwin.OSStatus
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.pow
import kotlin.math.abs

internal class IosAudioTapState(
    val scope: CoroutineScope,
    val pitch: MutableStateFlow<Float>,
    val pitchAvailable: MutableStateFlow<Boolean>,
) {
    @Volatile var gainDb: Float = 0f
    @Volatile var bandGains: FloatArray = FloatArray(10)
    @Volatile var bassBoost: Float = 0f
    @Volatile var spatialEnabled: Boolean = false
    @Volatile var spatialSpeedHz: Float = 0.16f
    @Volatile var normalizationGain: Float = 1f

    var sampleRate: Int = 0
    var channelCount: Int = 0
    var maxFrames: Int = 0
    var supportsFloat32: Boolean = false

    @Volatile var pitchUnit: IosPitchAudioUnit? = null
    @Volatile var pitchUnitFailed: Boolean = false
    @Volatile var prepared: Boolean = false

    private var biquadZ1: Array<FloatArray> = emptyArray()
    private var biquadZ2: Array<FloatArray> = emptyArray()
    private var biquadCoeffs: Array<FloatArray> = emptyArray()
    private var spatialPhase: Float = 0f

    fun prepare(maxFrames: Int, format: CPointer<AudioStreamBasicDescription>) {
        val fmt = format.pointed
        sampleRate = fmt.mSampleRate.toInt()
        channelCount = fmt.mChannelsPerFrame.toInt()
        this.maxFrames = maxFrames
        supportsFloat32 = fmt.mBitsPerChannel == 32u && (fmt.mFormatFlags and kAudioFormatFlagIsFloat) != 0u
        biquadZ1 = Array(10) { FloatArray(channelCount) }
        biquadZ2 = Array(10) { FloatArray(channelCount) }
        biquadCoeffs = Array(10) { FloatArray(6) }
    }

    fun computeBiquadCoeffs(band: Int) {
        val freqs = floatArrayOf(31f, 62f, 125f, 250f, 500f, 1000f, 2000f, 4000f, 8000f, 16000f)
        val fc = freqs[band].coerceAtMost(sampleRate / 2f - 1f).coerceAtLeast(20f)
        val gain = bandGains.getOrElse(band) { 0f } + if (band <= 2) bassBoost * 6f else 0f
        val q = 1.0f
        val w0 = 2f * PI.toFloat() * fc / sampleRate.toFloat()
        val A = Math.pow(10.0, (gain / 40.0).toDouble()).toFloat()
        val alpha = sin(w0) / (2f * q)
        val cosw = cos(w0)
        val b0 = 1f + alpha * A
        val b1 = -2f * cosw
        val b2 = 1f - alpha * A
        val a0 = 1f + alpha / A
        val a1 = -2f * cosw
        val a2 = 1f - alpha / A
        val c = biquadCoeffs[band]
        c[0] = b0 / a0; c[1] = b1 / a0; c[2] = b2 / a0
        c[3] = a1 / a0; c[4] = a2 / a0
    }

    fun applyBiquad(samples: FloatArray, frames: Int, channels: Int) {
        for (band in 0 until 10) {
            val g = bandGains.getOrElse(band) { 0f } + if (band <= 2) bassBoost * 6f else 0f
            if (abs(g) < 0.01f) continue
            computeBiquadCoeffs(band)
            val c = biquadCoeffs[band]
            val b0 = c[0]; val b1 = c[1]; val b2 = c[2]; val a1 = c[3]; val a2 = c[4]
            for (ch in 0 until channels) {
                var z1 = biquadZ1[band][ch]
                var z2 = biquadZ2[band][ch]
                for (f in 0 until frames) {
                    val idx = f * channels + ch
                    val x = samples[idx]
                    val y = b0 * x + z1
                    z1 = b1 * x - a1 * y + z2
                    z2 = b2 * x - a2 * y
                    samples[idx] = y
                }
                biquadZ1[band][ch] = z1
                biquadZ2[band][ch] = z2
            }
        }
    }

    fun applySpatial(samples: FloatArray, frames: Int, channels: Int) {
        if (!spatialEnabled || channels < 2) return
        val dt = 1f / sampleRate.toFloat()
        for (f in 0 until frames) {
            spatialPhase += 2f * PI.toFloat() * spatialSpeedHz * dt
            if (spatialPhase > 2f * PI.toFloat()) spatialPhase -= 2f * PI.toFloat()
            val pan = sin(spatialPhase.toDouble()).toFloat()
            val leftGain = (1f - pan) * 0.5f + 0.5f
            val rightGain = (1f + pan) * 0.5f + 0.5f
            val l = samples[f * channels] * leftGain
            val r = samples[f * channels + 1] * rightGain
            samples[f * channels] = l
            samples[f * channels + 1] = r
        }
    }

    fun applyGain(samples: FloatArray) {
        val g = normalizationGain
        if (g == 1f) return
        for (i in samples.indices) samples[i] *= g
    }

    fun releasePitchUnit() {
        pitchUnit?.close()
        pitchUnit = null
        pitchUnitFailed = false
        prepared = false
    }
}

internal fun installIosAudioProcessingTap(
    scope: CoroutineScope,
    asset: AVAsset,
    item: AVPlayerItem,
    state: IosAudioTapState,
    onReady: (Boolean) -> Unit,
) {
    asset.loadTracksWithMediaType(AVMediaTypeAudio) { tracks, error ->
        val track = tracks?.firstOrNull() as? AVAssetTrack
        if (error != null || track == null) {
            state.pitchAvailable.value = false
            onReady(false)
            return@loadTracksWithMediaType
        }
        val tap = createIosAudioProcessingTap(scope, state) ?: run {
            state.pitchAvailable.value = false
            onReady(false)
            return@loadTracksWithMediaType
        }
        val parameters = AVMutableAudioMixInputParameters.audioMixInputParametersWithTrack(track)
        parameters.setAudioTapProcessor(tap)
        val mix = AVMutableAudioMix()
        mix.setInputParameters(listOf(parameters))
        item.setAudioMix(mix)
        CFRelease(tap)
        onReady(true)
    }
}

private fun createIosAudioProcessingTap(scope: CoroutineScope, state: IosAudioTapState): MTAudioProcessingTapRef? {
    val stableState = StableRef.create(state)
    return memScoped {
        val callbacks = alloc<MTAudioProcessingTapCallbacks>()
        callbacks.version = kMTAudioProcessingTapCallbacksVersion_0
        callbacks.clientInfo = stableState.asCPointer()
        callbacks.init = staticCFunction(::initializeIosAudioTap)
        callbacks.finalize = staticCFunction(::finalizeIosAudioTap)
        callbacks.prepare = staticCFunction(::prepareIosAudioTap)
        callbacks.unprepare = staticCFunction(::unprepareIosAudioTap)
        callbacks.process = staticCFunction(::processIosAudioTap)
        val tapOut = alloc<MTAudioProcessingTapRefVar>()
        val status = MTAudioProcessingTapCreate(allocator = null, callbacks = callbacks.ptr, flags = kMTAudioProcessingTapCreationFlag_PreEffects, tapOut = tapOut.ptr)
        if (status != 0) {
            state.pitchAvailable.value = false
            stableState.dispose()
            null
        } else {
            tapOut.value
        }
    }
}

private fun initializeIosAudioTap(tap: MTAudioProcessingTapRef?, clientInfo: COpaquePointer?, tapStorageOut: CPointer<COpaquePointerVar>?) {
    tapStorageOut?.pointed?.value = clientInfo
}

private fun finalizeIosAudioTap(tap: MTAudioProcessingTapRef?) {
    val reference = MTAudioProcessingTapGetStorage(tap)?.asStableRef<IosAudioTapState>() ?: return
    reference.get().pitchUnit?.close()
    reference.dispose()
}

private fun prepareIosAudioTap(tap: MTAudioProcessingTapRef?, maxFrames: CMItemCount, processingFormat: CPointer<AudioStreamBasicDescription>?) {
    val state = audioTapState(tap) ?: return
    val format = processingFormat?.pointed ?: return
    val channels = format.mChannelsPerFrame.toInt()
    val frames = maxFrames.toInt()
    if (channels <= 0 || frames <= 0 || format.mSampleRate <= 0.0) return
    state.sampleRate = format.mSampleRate.toInt()
    state.channelCount = channels
    state.maxFrames = frames
    state.supportsFloat32 = format.mBitsPerChannel == 32u && (format.mFormatFlags and kAudioFormatFlagIsFloat) != 0u
    state.prepare(frames, processingFormat!!)
    if (state.supportsFloat32 && state.pitch.value != 1f) {
        val unit = IosPitchAudioUnit.create(processingFormat!!, frames) { count, buffers, framesOut, flagsOut ->
            MTAudioProcessingTapGetSourceAudio(tap, count.toLong(), buffers, flagsOut, null, framesOut)
        }
        state.pitchUnit = unit
        state.pitchUnitFailed = unit == null
        state.pitchAvailable.value = unit != null
    } else {
        state.pitchAvailable.value = state.supportsFloat32
    }
}

private fun unprepareIosAudioTap(tap: MTAudioProcessingTapRef?) {
    val state = audioTapState(tap) ?: return
    state.pitchUnit?.close()
    state.pitchUnit = null
    state.pitchUnitFailed = false
    state.pitchAvailable.value = false
    state.sampleRate = 0
    state.channelCount = 0
    state.maxFrames = 0
}

private fun processIosAudioTap(tap: MTAudioProcessingTapRef?, numberFrames: CMItemCount, processingFlags: MTAudioProcessingTapFlags, bufferListInOut: CPointer<AudioBufferList>?, numberFramesOut: CPointer<CMItemCountVar>?, flagsOut: CPointer<MTAudioProcessingTapFlagsVar>?) {
    val buffers = bufferListInOut ?: return
    val framesOut = numberFramesOut ?: return
    val sourceFlags = flagsOut ?: return
    val state = audioTapState(tap) ?: return

    val pitch = state.pitch.value
    val pitchUnit = if (state.pitchUnitFailed) null else state.pitchUnit

    val status: OSStatus = if (pitchUnit != null && pitch != 1f) {
        val resetStatus = if (processingFlags and kMTAudioProcessingTapFlag_StartOfStream != 0u) pitchUnit.reset() else 0
        if (resetStatus != 0) resetStatus else pitchUnit.render(numberFrames.toInt(), buffers, pitch, framesOut, sourceFlags)
    } else {
        MTAudioProcessingTapGetSourceAudio(tap, numberFrames, buffers, sourceFlags, null, framesOut)
    }

    if (status != 0) {
        if (pitchUnit != null) {
            state.pitchUnitFailed = true
            state.pitchAvailable.value = false
        }
        framesOut.pointed.value = 0L
        return
    }

    val frames = framesOut.pointed.value.toInt()
    if (!state.supportsFloat32 || frames <= 0 || frames > state.maxFrames || state.channelCount <= 0) return

    val sampleCount = frames * state.channelCount
    val scratch = FloatArray(sampleCount)
    val bufferCount = buffers.pointed.mNumberBuffers.toInt()
    if (bufferCount == 1) {
        val buf = buffers.pointed.mBuffers[0]
        val data = buf.mData?.reinterpret<FloatVar>() ?: return
        for (i in 0 until sampleCount) scratch[i] = data[i]
    } else {
        for (ch in 0 until state.channelCount) {
            val buf = buffers.pointed.mBuffers[ch]
            val data = buf.mData?.reinterpret<FloatVar>() ?: return
            for (f in 0 until frames) scratch[f * state.channelCount + ch] = data[f]
        }
    }

    for (i in scratch.indices) scratch[i] *= state.normalizationGain
    state.applyBiquad(scratch, frames, state.channelCount)
    state.applySpatial(scratch, frames, state.channelCount)

    if (bufferCount == 1) {
        val buf = buffers.pointed.mBuffers[0]
        val data = buf.mData?.reinterpret<FloatVar>() ?: return
        for (i in 0 until sampleCount) data[i] = scratch[i]
    } else {
        for (ch in 0 until state.channelCount) {
            val buf = buffers.pointed.mBuffers[ch]
            val data = buf.mData?.reinterpret<FloatVar>() ?: return
            for (f in 0 until frames) data[f] = scratch[f * state.channelCount + ch]
        }
    }
}

private fun audioTapState(tap: MTAudioProcessingTapRef?) = MTAudioProcessingTapGetStorage(tap)?.asStableRef<IosAudioTapState>()?.get()
