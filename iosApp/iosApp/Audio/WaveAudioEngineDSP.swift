import AVFAudio
import Foundation

public final class WaveAudioEngineDSP {
    public static let shared = WaveAudioEngineDSP()
    public static let standardBandFrequenciesHz: [Float] = [
        31, 62, 125, 250, 500, 1000, 2000, 4000, 8000, 16000
    ]

    private let engine = AVAudioEngine()
    private let playerNode = AVAudioPlayerNode()
    private let eqNode = AVAudioUnitEQ(numberOfBands: 10)
    private let reverbNode = AVAudioUnitReverb()
    private let delayNode = AVAudioUnitDelay()
    private var isGraphBuilt = false

    private init() {
        configureDefaultBands()
    }

    private func configureDefaultBands() {
        for (index, freq) in Self.standardBandFrequenciesHz.enumerated() {
            let band = eqNode.bands[index]
            band.filterType = .parametric
            band.frequency = freq
            band.bandwidth = 1.0
            band.gain = 0.0
            band.bypass = false
        }
        reverbNode.loadFactoryPreset(.mediumHall)
        reverbNode.wetDryMix = 0.0
        reverbNode.bypass = true

        delayNode.delayTime = 0.25
        delayNode.feedback = 20.0
        delayNode.wetDryMix = 0.0
        delayNode.bypass = true
    }

    public func buildGraphIfNeeded(format: AVAudioFormat? = nil) {
        guard !isGraphBuilt else { return }
        engine.attach(playerNode)
        engine.attach(eqNode)
        engine.attach(reverbNode)
        engine.attach(delayNode)

        engine.connect(playerNode, to: eqNode, format: format)
        engine.connect(eqNode, to: reverbNode, format: format)
        engine.connect(reverbNode, to: delayNode, format: format)
        engine.connect(delayNode, to: engine.mainMixerNode, format: format)
        engine.prepare()
        isGraphBuilt = true
    }

    public func startEngine() throws {
        buildGraphIfNeeded()
        if !engine.isRunning {
            try engine.start()
        }
    }

    public func applyEqualizerGains(_ gainsDb: [Float], enabled: Bool) {
        eqNode.bypass = !enabled
        var maxPositiveBoost: Float = 0.0
        for index in 0..<min(gainsDb.count, eqNode.bands.count) {
            let clamped = max(-12.0, min(12.0, gainsDb[index]))
            eqNode.bands[index].gain = clamped
            if clamped > maxPositiveBoost {
                maxPositiveBoost = clamped
            }
        }
        // Prevent digital clipping when positive EQ boosts are active
        eqNode.globalGain = enabled ? -max(0.0, maxPositiveBoost) : 0.0
    }

    public func applyReverb(intensityZeroToOne: Float) {
        let clamped = max(0.0, min(1.0, intensityZeroToOne))
        reverbNode.wetDryMix = clamped * 100.0
        reverbNode.bypass = clamped <= 0.001
    }

    public func applyDelay(delaySeconds: Double, feedbackPercent: Float, wetMixZeroToOne: Float) {
        let mix = max(0.0, min(1.0, wetMixZeroToOne))
        delayNode.delayTime = max(0.0, min(2.0, delaySeconds))
        delayNode.feedback = max(-85.0, min(85.0, feedbackPercent))
        delayNode.wetDryMix = mix * 100.0
        delayNode.bypass = mix <= 0.001
    }

    public func resetGraph() {
        engine.stop()
        engine.reset()
        isGraphBuilt = false
        configureDefaultBands()
    }
}
