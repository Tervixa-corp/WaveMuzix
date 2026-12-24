import SwiftUI

@main
struct iOSApp: App {
    init() {
        WaveAudioSessionManager.shared.configureForPlayback()
        WaveNowPlayingBridge.shared.installRemoteCommands()
        WaveAudioEngineDSP.shared.buildGraphIfNeeded()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
