import SwiftUI

@main
struct WEAOApp: App {
    @StateObject private var store = AppStore()
    @AppStorage("theme") private var themeRaw = AppTheme.system.rawValue
    @AppStorage("accent") private var accentRaw = Accent.emerald.rawValue

    private var theme: AppTheme { AppTheme(rawValue: themeRaw) ?? .system }
    private var accent: Accent { Accent(rawValue: accentRaw) ?? .emerald }

    var body: some Scene {
        WindowGroup {
            RootView()
                .environmentObject(store)
                .tint(accent.color)
                .preferredColorScheme(theme.colorScheme)
        }
    }
}

struct RootView: View {
    var body: some View {
        TabView {
            ExploitsView()
                .tabItem {
                    Label(L.t("Exploits", "Эксплойты"), systemImage: "bolt.fill")
                }

            VersionsView()
                .tabItem {
                    Label(L.t("Versions", "Версии"), systemImage: "arrow.triangle.2.circlepath")
                }

            SettingsView()
                .tabItem {
                    Label(L.t("More", "Ещё"), systemImage: "ellipsis")
                }
        }
        .toolbarBackground(.ultraThinMaterial, for: .tabBar)
    }
}
