import Foundation
import SwiftUI

struct ExploitSectionGroup: Identifiable {
    let section: ExploitSection
    let items: [Exploit]
    var id: Int { section.id }
}

enum QuickFilter: String, CaseIterable, Identifiable {
    case all
    case favorites
    case free
    case updated
    case undetected
    case key

    var id: String { rawValue }

    var title: String {
        switch self {
        case .all: L.t("All", "Все")
        case .favorites: L.t("Favorites", "Избранное")
        case .free: L.t("Free", "Бесплатные")
        case .updated: L.t("Updated", "Обновлённые")
        case .undetected: L.t("Undetected", "Необнаруженные")
        case .key: L.t("With key", "С ключом")
        }
    }

    var icon: String {
        switch self {
        case .all: "square.grid.2x2"
        case .favorites: "star"
        case .free: "tag"
        case .updated: "checkmark.circle"
        case .undetected: "shield"
        case .key: "key"
        }
    }
}

@MainActor
final class AppStore: ObservableObject {
    @Published var exploits: [Exploit] = []
    @Published var isLoading = false
    @Published var error: String?
    @Published var lastSync: Date?
    @Published var query = ""
    @Published var quickFilter: QuickFilter = .all
    @Published var favorites: Set<String> = []
    @Published var versions: [VersionKind: [PlatformVersion]] = [:]
    @Published var loadingVersions: VersionKind?
    @Published var versionError: String?

    private let api = WeaoAPI()
    private let defaults = UserDefaults.standard
    private let favoritesKey = "weao.ios.favorites"

    init() {
        favorites = Set(defaults.stringArray(forKey: favoritesKey) ?? [])
    }

    var bestBySection: [ExploitSection: Int] {
        Dictionary(grouping: exploits, by: \.section).mapValues { items in
            items.map(\.recommendation.total).max() ?? 0
        }
    }

    var filteredExploits: [Exploit] {
        let search = query.trimmingCharacters(in: .whitespacesAndNewlines)
        var result = exploits
        if !search.isEmpty {
            result = result.filter {
                $0.title.localizedCaseInsensitiveContains(search) ||
                ($0.owner?.localizedCaseInsensitiveContains(search) ?? false)
            }
        }
        switch quickFilter {
        case .all:
            break
        case .favorites:
            result = result.filter { favorites.contains($0.id) }
        case .free:
            result = result.filter(\.free)
        case .updated:
            result = result.filter(\.updateStatus)
        case .undetected:
            result = result.filter { !$0.detected }
        case .key:
            result = result.filter(\.keysystem)
        }
        return result
    }

    var groups: [ExploitSectionGroup] {
        let best = bestBySection
        return ExploitSection.allCases.compactMap { section in
            let items = filteredExploits.filter { $0.section == section }
            guard !items.isEmpty else { return nil }
            let sorted = items.sorted { lhs, rhs in
                let left = RecommendationEngine.category(
                    raw: lhs.recommendation.total,
                    best: best[section] ?? 0
                )
                let right = RecommendationEngine.category(
                    raw: rhs.recommendation.total,
                    best: best[section] ?? 0
                )
                if left == right { return lhs.title.localizedCaseInsensitiveCompare(rhs.title) == .orderedAscending }
                return left > right
            }
            return ExploitSectionGroup(section: section, items: sorted)
        }
    }

    func displayScore(for exploit: Exploit) -> Int {
        RecommendationEngine.category(
            raw: exploit.recommendation.total,
            best: bestBySection[exploit.section] ?? 0
        )
    }

    func isFavorite(_ exploit: Exploit) -> Bool {
        favorites.contains(exploit.id)
    }

    func toggleFavorite(_ exploit: Exploit) {
        if favorites.contains(exploit.id) {
            favorites.remove(exploit.id)
        } else {
            favorites.insert(exploit.id)
        }
        defaults.set(Array(favorites), forKey: favoritesKey)
    }

    func loadIfNeeded() async {
        guard exploits.isEmpty, !isLoading else { return }
        await refresh()
    }

    func refresh() async {
        guard !isLoading else { return }
        isLoading = true
        defer { isLoading = false }
        do {
            let loaded = try await api.fetchExploits()
            exploits = loaded
            error = nil
            lastSync = Date()
        } catch {
            if exploits.isEmpty {
                self.error = error.localizedDescription
            }
        }
    }

    func loadVersions(_ kind: VersionKind, force: Bool = false) async {
        if !force, let cached = versions[kind], !cached.isEmpty { return }
        guard loadingVersions == nil else { return }
        loadingVersions = kind
        versionError = nil
        defer { loadingVersions = nil }
        do {
            versions[kind] = try await api.fetchVersions(kind)
        } catch {
            versionError = error.localizedDescription
        }
    }
}
