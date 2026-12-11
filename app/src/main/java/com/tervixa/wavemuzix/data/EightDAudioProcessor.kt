package com.tervixa.wavemuzix.data

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.AudioProcessor.AudioFormat
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import java.nio.ByteBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Real-time 8D spatial audio DSP processor for Media3 ExoPlayer.
 * Rotates stereo audio around the listener's head using equal-power sinusoidal panning
 * with configurable revolution period (3–30 seconds) and rotation direction.
 */
@UnstableApi
class EightDAudioProcessor : BaseAudioProcessor() {

    @Volatile
    var is8dEnabled: Boolean = false

    @Volatile
    var rotationPeriodSeconds: Float = 10f

    @Volatile
    var clockwise: Boolean = true

    private var phaseRadians: Double = 0.0

    override fun onConfigure(inputAudioFormat: AudioFormat): AudioFormat {
        if (inputAudioFormat.encoding != C.ENCODING_PCM_16BIT || inputAudioFormat.channelCount != 2) {
            return AudioFormat.NOT_SET
        }
        return inputAudioFormat
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val remaining = inputBuffer.remaining()
        if (remaining <= 0) return

        val outputBuffer = replaceOutputBuffer(remaining)
        if (!is8dEnabled) {
            outputBuffer.put(inputBuffer)
            outputBuffer.flip()
            return
        }

        val sampleRate = inputAudioFormat.sampleRate.coerceAtLeast(8000).toDouble()
        val periodSec = rotationPeriodSeconds.coerceIn(3f, 30f).toDouble()
        val direction = if (clockwise) 1.0 else -1.0
        val phaseStep = direction * (2.0 * PI) / (sampleRate * periodSec)

        while (inputBuffer.remaining() >= 4) {
            val leftSample = inputBuffer.short.toDouble()
            val rightSample = inputBuffer.short.toDouble()

            // Map sin(phase) in [-1, 1] -> pan in [0.15, 0.85] so neither ear drops to dead silence
            val pan = 0.5 + 0.35 * sin(phaseRadians)
            val angle = pan * (PI / 2.0)
            val leftGain = cos(angle)
            val rightGain = sin(angle)

            // Cross-blend mono center + stereo width so vocals stay centered while orbiting
            val mono = (leftSample + rightSample) * 0.5
            val outLeft = (leftSample * 0.45 + mono * 0.55) * leftGain * 1.25
            val outRight = (rightSample * 0.45 + mono * 0.55) * rightGain * 1.25

            outputBuffer.putShort(outLeft.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort())
            outputBuffer.putShort(outRight.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort())

            phaseRadians += phaseStep
            if (phaseRadians > 2.0 * PI) phaseRadians -= 2.0 * PI
            else if (phaseRadians < -2.0 * PI) phaseRadians += 2.0 * PI
        }

        while (inputBuffer.hasRemaining()) {
            outputBuffer.put(inputBuffer.get())
        }
        outputBuffer.flip()
    }

    override fun onFlush() {
        phaseRadians = 0.0
    }

    override fun onReset() {
        phaseRadians = 0.0
    }
}
