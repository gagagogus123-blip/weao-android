import Foundation

enum ExploitSection: Int, CaseIterable, Identifiable {
    case windowsScript
    case macScript
    case androidScript
    case iosScript
    case windowsExternal

    var id: Int { rawValue }

    var title: String {
        switch self {
        case .windowsScript: L.t("Windows — script exploits", "Windows — скриптовые эксплойты")
        case .macScript: L.t("Mac — script exploits", "Mac — скриптовые эксплойты")
        case .androidScript: L.t("Android — script exploits", "Android — скриптовые эксплойты")
        case .iosScript: L.t("iOS — script exploits", "iOS — скриптовые эксплойты")
        case .windowsExternal: L.t("Windows — external exploits", "Windows — внешние эксплойты")
        }
    }

    var icon: String {
        switch self {
        case .windowsScript, .windowsExternal: "desktopcomputer"
        case .macScript: "laptopcomputer"
        case .androidScript: "phone"
        case .iosScript: "iphone"
        }
    }

    static func section(for exploit: Exploit) -> ExploitSection {
        switch exploit.extype.lowercased() {
        case "wexternal": return .windowsExternal
        case "wexecutor": return .windowsScript
        case "mexecutor": return .macScript
        case "aexecutor": return .androidScript
        case "iexecutor": return .iosScript
        default:
            switch exploit.platform.lowercased() {
            case "mac": return .macScript
            case "android": return .androidScript
            case "ios": return .iosScript
            default:
                return exploit.extype.lowercased().contains("external")
                    ? .windowsExternal
                    : .windowsScript
            }
        }
    }
}

struct Exploit: Identifiable, Hashable {
    let id: String
    let title: String
    let version: String
    let updatedDate: String?
    let updatedAt: Date?
    let uncStatus: Bool
    let free: Bool
    let detected: Bool
    let rbxVersion: String?
    let updateStatus: Bool
    let websiteLink: String?
    let discordLink: String?
    let purchaseLink: String?
    let platform: String
    let extype: String
    let cost: String?
    let decompiler: Bool
    let multiInject: Bool
    let raknet: Bool
    let suncPercentage: Int?
    let uncPercentage: Int?
    let keysystem: Bool
    let clientMods: Bool
    let hidden: Bool
    let beta: Bool
    let certified: Bool
    let index: Int
    let trackerId: String?
    let logo: String?
    let owner: String?
    let description: String?
    let screenshots: [String]
    let detectionReason: String?
    let possibleBanwave: Bool
    let hasIssues: Bool

    var section: ExploitSection { ExploitSection.section(for: self) }
    var isExternal: Bool { section == .windowsExternal }

    var logoURL: URL? { logo.flatMap(URL.init(string:)) }
    var websiteURL: URL? { websiteLink.flatMap(URL.init(string:)) }
    var discordURL: URL? { discordLink.flatMap(URL.init(string:)) }
    var purchaseURL: URL? { purchaseLink.flatMap(URL.init(string:)) }

    var recommendation: Recommendation { RecommendationEngine.make(for: self) }

    var isIdeal: Bool {
        if isExternal {
            return updateStatus && !detected && !possibleBanwave && !hasIssues && !keysystem && certified
        }
        let unc = uncPercentage ?? (uncStatus ? 80 : 40)
        let sunc = suncPercentage ?? unc
        return updateStatus && !detected && !possibleBanwave && !hasIssues && unc >= 95 && sunc >= 95
    }

    var updatedRelative: String? { DateParser.relative(updatedAt) }

    var statusTitle: String {
        updateStatus
            ? L.t("Updated", "Обновлён")
            : L.t("Not updated", "Не обновлён")
    }

    var detectionTitle: String {
        detected
            ? L.t("Detected", "Обнаружен")
            : L.t("Undetected", "Не обнаружен")
    }
}

struct RecommendationPart: Identifiable {
    let id = UUID()
    let title: String
    let earned: Int
    let max: Int
}

struct Recommendation {
    let total: Int
    let parts: [RecommendationPart]

    var label: String {
        switch total {
        case 85...: L.t("Top pick", "Лучший выбор")
        case 70...: L.t("Great pick", "Отличный выбор")
        case 55...: L.t("Good pick", "Хороший выбор")
        default: L.t("Risky pick", "Рискованный выбор")
        }
    }
}

enum RecommendationEngine {
    static func make(for exploit: Exploit) -> Recommendation {
        if exploit.isExternal {
            let freshness = exploit.updateStatus ? 35 : -5
            let safety =
                (exploit.detected ? 0 : 30) +
                (exploit.possibleBanwave ? 0 : 5) +
                (exploit.hasIssues ? 0 : 5)
            let value = (exploit.keysystem ? 0 : 6) + (exploit.free ? 9 : 0)
            let certification = exploit.certified ? 10 : 0
            let parts = [
                RecommendationPart(title: L.t("Freshness", "Свежесть"), earned: freshness, max: 35),
                RecommendationPart(title: L.t("Safety", "Безопасность"), earned: safety, max: 40),
                RecommendationPart(title: L.t("Value", "Выгода"), earned: value, max: 15),
                RecommendationPart(title: L.t("Certification", "Сертификация"), earned: certification, max: 10)
            ]
            return Recommendation(total: clamp(parts.reduce(0) { $0 + $1.earned }), parts: parts)
        }

        let unc = clamp(exploit.uncPercentage ?? (exploit.uncStatus ? 80 : 40))
        let sunc = clamp(exploit.suncPercentage ?? unc)
        let capability = clamp(Int((Double(unc) * 0.30 + Double(sunc) * 0.13).rounded()), 0, 43)
        let freshness = exploit.updateStatus ? 15 : -5
        let safety =
            (exploit.detected ? 0 : 10) +
            (exploit.possibleBanwave ? 0 : 3) +
            (exploit.hasIssues ? 0 : 2)
        let value = (exploit.free ? 13 : 0) + (exploit.keysystem ? 0 : 6)
        let featureScore =
            (exploit.decompiler ? 2.0 : 0) +
            (exploit.multiInject ? 1.5 : 0) +
            (exploit.raknet ? 1.5 : 0) +
            (exploit.clientMods ? 1.0 : 0) +
            (exploit.certified ? 2.0 : 0)
        let features = clamp(Int(featureScore.rounded()), 0, 8)
        let parts = [
            RecommendationPart(title: L.t("Capability", "Возможности"), earned: capability, max: 43),
            RecommendationPart(title: L.t("Freshness", "Свежесть"), earned: freshness, max: 15),
            RecommendationPart(title: L.t("Safety", "Безопасность"), earned: safety, max: 15),
            RecommendationPart(title: L.t("Value", "Выгода"), earned: value, max: 19),
            RecommendationPart(title: L.t("Features", "Функции"), earned: features, max: 8)
        ]
        return Recommendation(total: clamp(parts.reduce(0) { $0 + $1.earned }), parts: parts)
    }

    static func normalized(raw: Int, best: Int) -> Int {
        guard raw > 0, best > 0 else { return 0 }
        let ratio = min(max(Double(raw) / Double(best), 0), 1)
        return clamp(Int((pow(ratio, 1.35) * 100).rounded()))
    }

    static func category(raw: Int, best: Int) -> Int {
        guard raw > 0, best > 0 else { return 0 }
        let relative = Double(normalized(raw: raw, best: best))
        let quality = min(max(Double(best) / 80.0, 0), 1)
        return clamp(Int((relative * quality).rounded()))
    }
}

func clamp(_ value: Int, _ low: Int = 0, _ high: Int = 100) -> Int {
    min(max(value, low), high)
}

enum RobloxPlatform: String, CaseIterable, Identifiable {
    case windows
    case mac
    case android
    case ios

    var id: String { rawValue }
    var apiKey: String {
        switch self {
        case .windows: "Windows"
        case .mac: "Mac"
        case .android: "Android"
        case .ios: "iOS"
        }
    }

    var title: String {
        switch self {
        case .windows: "Windows"
        case .mac: "Mac"
        case .android: "Android"
        case .ios: "iOS"
        }
    }

    var icon: String {
        switch self {
        case .windows: "desktopcomputer"
        case .mac: "laptopcomputer"
        case .android: "phone"
        case .ios: "iphone"
        }
    }
}

enum VersionKind: String, CaseIterable, Identifiable {
    case current
    case future
    case past

    var id: String { rawValue }
    var path: String { rawValue }
    var title: String {
        switch self {
        case .current: L.t("Current", "Текущие")
        case .future: L.t("Future", "Будущие")
        case .past: L.t("Past", "Прошлые")
        }
    }
}

struct PlatformVersion: Identifiable, Hashable {
    let platform: RobloxPlatform
    let hash: String
    let humanVersion: String?
    let date: String?
    let timestamp: TimeInterval?

    var id: String { platform.rawValue }
    var displayVersion: String {
        if let humanVersion, !humanVersion.isEmpty { return humanVersion }
        return hash
    }
    var updatedAt: Date? {
        if let timestamp { return Date(timeIntervalSince1970: timestamp) }
        return DateParser.parse(date)
    }
}

enum DateParser {
    private static let formats = [
        "M/d/yyyy 'at' h:mm a z",
        "M/d/yyyy 'at' h:mm:ss a z",
        "M/d/yyyy, h:mm a z",
        "M/d/yyyy, h:mm:ss a z",
        "M/d/yyyy 'at' h:mm a",
        "M/d/yyyy, h:mm:ss a"
    ]

    static func parse(_ raw: String?) -> Date? {
        guard let raw, !raw.isEmpty else { return nil }
        for format in formats {
            let formatter = DateFormatter()
            formatter.locale = Locale(identifier: "en_US_POSIX")
            formatter.timeZone = TimeZone(secondsFromGMT: 0)
            formatter.dateFormat = format
            if let date = formatter.date(from: raw) { return date }
        }
        return nil
    }

    static func relative(_ date: Date?) -> String? {
        guard let date else { return nil }
        let formatter = RelativeDateTimeFormatter()
        formatter.unitsStyle = .full
        return formatter.localizedString(for: date, relativeTo: Date())
    }
}
