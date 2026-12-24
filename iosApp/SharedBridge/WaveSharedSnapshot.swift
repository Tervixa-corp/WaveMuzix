import Foundation

public struct WaveTrackSnapshot: Codable, Hashable {
    public let id: String
    public let title: String
    public let artist: String
    public let album: String
    public let durationSeconds: Double
    public let elapsedSeconds: Double
    public let isPlaying: Bool
    public let updatedAtEpochSeconds: Double

    public init(
        id: String,
        title: String,
        artist: String,
        album: String = "",
        durationSeconds: Double = 0,
        elapsedSeconds: Double = 0,
        isPlaying: Bool = false,
        updatedAtEpochSeconds: Double = Date().timeIntervalSince1970
    ) {
        self.id = id
        self.title = title
        self.artist = artist
        self.album = album
        self.durationSeconds = durationSeconds
        self.elapsedSeconds = elapsedSeconds
        self.isPlaying = isPlaying
        self.updatedAtEpochSeconds = updatedAtEpochSeconds
    }
}

public struct WavePlaylistShortcut: Codable, Hashable, Identifiable {
    public let id: String
    public let name: String
    public let trackCount: Int

    public init(id: String, name: String, trackCount: Int) {
        self.id = id
        self.name = name
        self.trackCount = trackCount
    }
}

public struct WaveInsightsSnapshot: Codable, Hashable {
    public let minutesThisWeek: Int
    public let topArtist: String
    public let topTrack: String
    public let streakDays: Int

    public init(minutesThisWeek: Int, topArtist: String, topTrack: String, streakDays: Int) {
        self.minutesThisWeek = minutesThisWeek
        self.topArtist = topArtist
        self.topTrack = topTrack
        self.streakDays = streakDays
    }
}

public final class WaveSharedStore {
    public static let shared = WaveSharedStore()
    public static let defaultGroupId = "group.com.tervixa.wavemuzix"

    private let defaults: UserDefaults?
    private let trackKey = "wavemuzix.widget.track.v1"
    private let playlistsKey = "wavemuzix.widget.playlists.v1"
    private let insightsKey = "wavemuzix.widget.insights.v1"

    public init(groupId: String? = nil) {
        let resolvedGroup = groupId
            ?? (Bundle.main.object(forInfoDictionaryKey: "AppGroupIdentifier") as? String)
            ?? WaveSharedStore.defaultGroupId
        self.defaults = UserDefaults(suiteName: resolvedGroup)
    }

    public func saveTrack(_ snapshot: WaveTrackSnapshot) {
        if let data = try? JSONEncoder().encode(snapshot) {
            defaults?.set(data, forKey: trackKey)
        }
    }

    public func loadTrack() -> WaveTrackSnapshot {
        guard let data = defaults?.data(forKey: trackKey),
              let decoded = try? JSONDecoder().decode(WaveTrackSnapshot.self, from: data) else {
            return WaveTrackSnapshot(
                id: "idle",
                title: "Ready to Play",
                artist: "WaveMuzix",
                isPlaying: false
            )
        }
        return decoded
    }

    public func savePlaylists(_ playlists: [WavePlaylistShortcut]) {
        if let data = try? JSONEncoder().encode(playlists) {
            defaults?.set(data, forKey: playlistsKey)
        }
    }

    public func loadPlaylists() -> [WavePlaylistShortcut] {
        guard let data = defaults?.data(forKey: playlistsKey),
              let decoded = try? JSONDecoder().decode([WavePlaylistShortcut].self, from: data) else {
            return [
                WavePlaylistShortcut(id: "liked", name: "Liked Songs", trackCount: 0),
                WavePlaylistShortcut(id: "downloads", name: "Downloads", trackCount: 0),
                WavePlaylistShortcut(id: "replay", name: "WaveMuzix Replay", trackCount: 0)
            ]
        }
        return decoded
    }

    public func saveInsights(_ insights: WaveInsightsSnapshot) {
        if let data = try? JSONEncoder().encode(insights) {
            defaults?.set(data, forKey: insightsKey)
        }
    }

    public func loadInsights() -> WaveInsightsSnapshot {
        guard let data = defaults?.data(forKey: insightsKey),
              let decoded = try? JSONDecoder().decode(WaveInsightsSnapshot.self, from: data) else {
            return WaveInsightsSnapshot(
                minutesThisWeek: 0,
                topArtist: "WaveMuzix",
                topTrack: "Start listening",
                streakDays: 0
            )
        }
        return decoded
    }
}
