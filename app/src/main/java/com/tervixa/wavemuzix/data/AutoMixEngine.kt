package com.tervixa.wavemuzix.data

import kotlin.math.roundToLong

object AutoMixEngine {

    data class AutoMixPlan(
        val outgoingFadeStartMs: Long,
        val fadeDurationMs: Long,
        val incomingEntryOffsetMs: Long,
    )

    fun computePlan(
        outgoingDurationMs: Long,
        outgoingLoudnessDb: Double?,
        incomingLoudnessDb: Double?,
        baseCrossfadeSeconds: Int,
        estimatedBpm: Float? = null,
    ): AutoMixPlan {
        if (outgoingDurationMs <= 30_000L) {
            return AutoMixPlan(
                outgoingFadeStartMs = (outgoingDurationMs - 3_000L).coerceAtLeast(0L),
                fadeDurationMs = 3_000L,
                incomingEntryOffsetMs = 0L,
            )
        }

        val tempoFadeMs = if (estimatedBpm != null && estimatedBpm in 60f..200f) {
            ((8.0 * 60_000.0) / estimatedBpm.toDouble()).roundToLong().coerceIn(4_000L, 12_000L)
        } else {
            (baseCrossfadeSeconds.coerceIn(1, 12) * 1000L)
        }

        val loudnessDelta = ((outgoingLoudnessDb ?: -7.0) - (incomingLoudnessDb ?: -7.0)).coerceIn(-6.0, 6.0)
        val outroTailMs = (tempoFadeMs + (loudnessDelta * 250.0).roundToLong()).coerceIn(4_000L, 14_000L)

        val earliestSafeFadeStart = (outgoingDurationMs * 0.82).roundToLong()
        val idealFadeStart = (outgoingDurationMs - outroTailMs).coerceAtLeast(earliestSafeFadeStart)
        val actualFadeDuration = (outgoingDurationMs - idealFadeStart).coerceIn(3_000L, 14_000L)

        val incomingEntryMs = if ((incomingLoudnessDb ?: -10.0) > -6.0) 1_500L else 0L

        return AutoMixPlan(
            outgoingFadeStartMs = idealFadeStart,
            fadeDurationMs = actualFadeDuration,
            incomingEntryOffsetMs = incomingEntryMs,
        )
    }
}
