cask "wavemuzix" do
  arch arm: "arm64", intel: "x64"

  version "2.4.0"
  sha256 arm:   "<ARM64_DMG_SHA256>",
         intel: "<X64_DMG_SHA256>"

  url "https://github.com/tervixa/WaveMuzix/releases/download/v#{version}/WaveMuzix-#{version}-#{arch}.dmg"
  name "WaveMuzix"
  desc "Native Compose Multiplatform music player"
  homepage "https://wavemuzix.tervixa.in"

  depends_on macos: ">= :ventura"

  app "WaveMuzix.app"

  zap trash: [
    "~/Library/Application Support/WaveMuzix",
    "~/Library/Caches/com.tervixa.wavemuzix",
    "~/Library/Preferences/com.tervixa.wavemuzix.plist",
    "~/Library/Saved Application State/com.tervixa.wavemuzix.savedState",
  ]
end
