import AVFAudio
import AVKit
import Foundation
import SwiftUI

public final class WaveAudioSessionManager {
    public static let shared = WaveAudioSessionManager()

    public var onPauseRequested: (() -> Void)?
    public var onResumeRequested: (() -> Void)?
    public var onEngineResetRequired: (() -> Void)?

    private var isConfigured = false

    private init() {}

    public func configureForPlayback() {
        guard !isConfigured else { return }
        let session = AVAudioSession.sharedInstance()
        do {
            try session.setCategory(
                .playback,
                mode: .default,
                options: [.allowAirPlay, .allowBluetoothA2DP]
            )
            registerObservers()
            isConfigured = true
        } catch {
            NSLog("WaveAudioSessionManager: failed to configure playback category: %@", error.localizedDescription)
        }
    }

    public func activate() {
        configureForPlayback()
        do {
            try AVAudioSession.sharedInstance().setActive(true)
        } catch {
            NSLog("WaveAudioSessionManager: failed to activate audio session: %@", error.localizedDescription)
        }
    }

    public func deactivate() {
        do {
            try AVAudioSession.sharedInstance().setActive(false, options: .notifyOthersOnDeactivation)
        } catch {
            NSLog("WaveAudioSessionManager: failed to deactivate audio session: %@", error.localizedDescription)
        }
    }

    private func registerObservers() {
        let center = NotificationCenter.default
        center.addObserver(
            self,
            selector: #selector(handleInterruption(_:)),
            name: AVAudioSession.interruptionNotification,
            object: nil
        )
        center.addObserver(
            self,
            selector: #selector(handleRouteChange(_:)),
            name: AVAudioSession.routeChangeNotification,
            object: nil
        )
        center.addObserver(
            self,
            selector: #selector(handleMediaServicesReset(_:)),
            name: AVAudioSession.mediaServicesWereResetNotification,
            object: nil
        )
    }

    @objc private func handleInterruption(_ notification: Notification) {
        guard let userInfo = notification.userInfo,
              let typeRaw = userInfo[AVAudioSessionInterruptionTypeKey] as? UInt,
              let type = AVAudioSession.InterruptionType(rawValue: typeRaw) else {
            return
        }
        switch type {
        case .began:
            onPauseRequested?()
        case .ended:
            if let optionsRaw = userInfo[AVAudioSessionInterruptionOptionKey] as? UInt {
                let options = AVAudioSession.InterruptionOptions(rawValue: optionsRaw)
                if options.contains(.shouldResume) {
                    onResumeRequested?()
                }
            }
        @unknown default:
            break
        }
    }

    @objc private func handleRouteChange(_ notification: Notification) {
        guard let userInfo = notification.userInfo,
              let reasonRaw = userInfo[AVAudioSessionRouteChangeReasonKey] as? UInt,
              let reason = AVAudioSession.RouteChangeReason(rawValue: reasonRaw) else {
            return
        }
        if reason == .oldDeviceUnavailable {
            onPauseRequested?()
        }
    }

    @objc private func handleMediaServicesReset(_ notification: Notification) {
        isConfigured = false
        configureForPlayback()
        onEngineResetRequired?()
    }
}

public struct WaveAirPlayRoutePicker: UIViewRepresentable {
    public init() {}

    public func makeUIView(context: Context) -> AVRoutePickerView {
        let picker = AVRoutePickerView()
        picker.prioritizesVideoDevices = false
        return picker
    }

    public func updateUIView(_ uiView: AVRoutePickerView, context: Context) {}
}
