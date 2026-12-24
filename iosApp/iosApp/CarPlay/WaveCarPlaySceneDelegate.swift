import CarPlay
import Foundation
import UIKit

public final class WaveCarPlaySceneDelegate: UIResponder, CPTemplateApplicationSceneDelegate {
    private var interfaceController: CPInterfaceController?

    public func templateApplicationScene(
        _ templateApplicationScene: CPTemplateApplicationScene,
        didConnect interfaceController: CPInterfaceController
    ) {
        self.interfaceController = interfaceController
        let rootTabBar = buildRootTabBar()
        interfaceController.setRootTemplate(rootTabBar, animated: true, completion: nil)
    }

    public func templateApplicationScene(
        _ templateApplicationScene: CPTemplateApplicationScene,
        didDisconnectInterfaceController interfaceController: CPInterfaceController
    ) {
        self.interfaceController = nil
    }

    private func buildRootTabBar() -> CPTabBarTemplate {
        let homeTab = buildHomeTemplate()
        let playlistsTab = buildPlaylistsTemplate()
        let downloadsTab = buildDownloadsTemplate()
        return CPTabBarTemplate(templates: [homeTab, playlistsTab, downloadsTab])
    }

    private func buildHomeTemplate() -> CPListTemplate {
        let current = WaveSharedStore.shared.loadTrack()
        let nowPlayingItem = CPListItem(
            text: current.title,
            detailText: current.artist
        )
        nowPlayingItem.handler = { [weak self] _, completion in
            self?.interfaceController?.pushTemplate(CPNowPlayingTemplate.shared, animated: true, completion: nil)
            completion()
        }
        let section = CPListSection(items: [nowPlayingItem], header: "Recently Played", sectionIndexTitle: nil)
        let template = CPListTemplate(title: "Home", sections: [section])
        template.tabTitle = "Home"
        template.tabImage = UIImage(systemName: "house.fill")
        return template
    }

    private func buildPlaylistsTemplate() -> CPListTemplate {
        let playlists = WaveSharedStore.shared.loadPlaylists()
        let items = playlists.map { playlist -> CPListItem in
            let item = CPListItem(
                text: playlist.name,
                detailText: "\(playlist.trackCount) tracks"
            )
            item.handler = { [weak self] _, completion in
                self?.interfaceController?.pushTemplate(CPNowPlayingTemplate.shared, animated: true, completion: nil)
                completion()
            }
            return item
        }
        let section = CPListSection(items: items, header: "WaveMuzix Playlists", sectionIndexTitle: nil)
        let template = CPListTemplate(title: "Playlists", sections: [section])
        template.tabTitle = "Playlists"
        template.tabImage = UIImage(systemName: "music.note.list")
        return template
    }

    private func buildDownloadsTemplate() -> CPListTemplate {
        let offlineItem = CPListItem(
            text: "Offline Library",
            detailText: "Available without network"
        )
        offlineItem.handler = { [weak self] _, completion in
            self?.interfaceController?.pushTemplate(CPNowPlayingTemplate.shared, animated: true, completion: nil)
            completion()
        }
        let section = CPListSection(items: [offlineItem], header: "Downloads", sectionIndexTitle: nil)
        let template = CPListTemplate(title: "Downloads", sections: [section])
        template.tabTitle = "Downloads"
        template.tabImage = UIImage(systemName: "arrow.down.circle.fill")
        return template
    }
}
