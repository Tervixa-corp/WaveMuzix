import SwiftUI
import WidgetKit

struct WaveTrackEntry: TimelineEntry {
    let date: Date
    let track: WaveTrackSnapshot
}

struct WaveTrackProvider: TimelineProvider {
    func placeholder(in context: Context) -> WaveTrackEntry {
        WaveTrackEntry(
            date: Date(),
            track: WaveTrackSnapshot(id: "placeholder", title: "WaveMuzix", artist: "Now Playing", isPlaying: true)
        )
    }

    func getSnapshot(in context: Context, completion: @escaping (WaveTrackEntry) -> Void) {
        completion(WaveTrackEntry(date: Date(), track: WaveSharedStore.shared.loadTrack()))
    }

    func getTimeline(in context: Context, completion: @escaping (Timeline<WaveTrackEntry>) -> Void) {
        let entry = WaveTrackEntry(date: Date(), track: WaveSharedStore.shared.loadTrack())
        let nextRefresh = Calendar.current.date(byAdding: .minute, value: 15, to: Date()) ?? Date()
        completion(Timeline(entries: [entry], policy: .after(nextRefresh)))
    }
}

struct WaveTurntableWidgetView: View {
    let entry: WaveTrackEntry

    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            HStack {
                Image(systemName: entry.track.isPlaying ? "waveform.circle.fill" : "music.note")
                    .foregroundColor(.cyan)
                Text("WaveMuzix")
                    .font(.caption2.bold())
                    .foregroundColor(.secondary)
            }
            Spacer()
            Text(entry.track.title)
                .font(.headline)
                .lineLimit(1)
            Text(entry.track.artist)
                .font(.caption)
                .foregroundColor(.secondary)
                .lineLimit(1)
        }
        .padding(12)
    }
}

struct WaveTurntableWidget: Widget {
    let kind: String = "WaveTurntableWidget"

    var body: some WidgetConfiguration {
        StaticConfiguration(kind: kind, provider: WaveTrackProvider()) { entry in
            WaveTurntableWidgetView(entry: entry)
        }
        .configurationDisplayName("WaveMuzix Turntable")
        .description("Live track title, artist, and playback status.")
        .supportedFamilies([.systemSmall, .systemMedium])
    }
}

struct WavePlaylistsEntry: TimelineEntry {
    let date: Date
    let playlists: [WavePlaylistShortcut]
}

struct WavePlaylistsProvider: TimelineProvider {
    func placeholder(in context: Context) -> WavePlaylistsEntry {
        WavePlaylistsEntry(date: Date(), playlists: WaveSharedStore.shared.loadPlaylists())
    }

    func getSnapshot(in context: Context, completion: @escaping (WavePlaylistsEntry) -> Void) {
        completion(WavePlaylistsEntry(date: Date(), playlists: WaveSharedStore.shared.loadPlaylists()))
    }

    func getTimeline(in context: Context, completion: @escaping (Timeline<WavePlaylistsEntry>) -> Void) {
        let entry = WavePlaylistsEntry(date: Date(), playlists: WaveSharedStore.shared.loadPlaylists())
        let nextRefresh = Calendar.current.date(byAdding: .minute, value: 30, to: Date()) ?? Date()
        completion(Timeline(entries: [entry], policy: .after(nextRefresh)))
    }
}

struct WavePlaylistsWidgetView: View {
    let entry: WavePlaylistsEntry

    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            Text("WaveMuzix Playlists")
                .font(.caption.bold())
                .foregroundColor(.cyan)
            ForEach(entry.playlists.prefix(3)) { playlist in
                HStack {
                    Text(playlist.name)
                        .font(.subheadline)
                        .lineLimit(1)
                    Spacer()
                    Text("\(playlist.trackCount)")
                        .font(.caption2)
                        .foregroundColor(.secondary)
                }
            }
        }
        .padding(12)
    }
}

struct WavePlaylistsWidget: Widget {
    let kind: String = "WavePlaylistsWidget"

    var body: some WidgetConfiguration {
        StaticConfiguration(kind: kind, provider: WavePlaylistsProvider()) { entry in
            WavePlaylistsWidgetView(entry: entry)
        }
        .configurationDisplayName("WaveMuzix Playlists")
        .description("Quick shortcuts to your favorite playlists.")
        .supportedFamilies([.systemSmall, .systemMedium])
    }
}

struct WaveInsightsEntry: TimelineEntry {
    let date: Date
    let insights: WaveInsightsSnapshot
}

struct WaveInsightsProvider: TimelineProvider {
    func placeholder(in context: Context) -> WaveInsightsEntry {
        WaveInsightsEntry(date: Date(), insights: WaveSharedStore.shared.loadInsights())
    }

    func getSnapshot(in context: Context, completion: @escaping (WaveInsightsEntry) -> Void) {
        completion(WaveInsightsEntry(date: Date(), insights: WaveSharedStore.shared.loadInsights()))
    }

    func getTimeline(in context: Context, completion: @escaping (Timeline<WaveInsightsEntry>) -> Void) {
        let entry = WaveInsightsEntry(date: Date(), insights: WaveSharedStore.shared.loadInsights())
        let nextRefresh = Calendar.current.date(byAdding: .hour, value: 1, to: Date()) ?? Date()
        completion(Timeline(entries: [entry], policy: .after(nextRefresh)))
    }
}

struct WaveInsightsWidgetView: View {
    let entry: WaveInsightsEntry

    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            Text("Listening Insights")
                .font(.caption.bold())
                .foregroundColor(.cyan)
            Text("\(entry.insights.minutesThisWeek) min")
                .font(.title2.bold())
            Text("Top: \(entry.insights.topArtist)")
                .font(.caption)
                .foregroundColor(.secondary)
                .lineLimit(1)
            Text("\(entry.insights.streakDays)-day streak")
                .font(.caption2)
                .foregroundColor(.secondary)
        }
        .padding(12)
    }
}

struct WaveListeningInsightsWidget: Widget {
    let kind: String = "WaveListeningInsightsWidget"

    var body: some WidgetConfiguration {
        StaticConfiguration(kind: kind, provider: WaveInsightsProvider()) { entry in
            WaveInsightsWidgetView(entry: entry)
        }
        .configurationDisplayName("WaveMuzix Insights")
        .description("Weekly listening minutes, top artist, and streak.")
        .supportedFamilies([.systemSmall, .systemMedium])
    }
}

@main
struct WaveWidgetsBundle: WidgetBundle {
    var body: some Widget {
        WaveTurntableWidget()
        WavePlaylistsWidget()
        WaveListeningInsightsWidget()
    }
}
