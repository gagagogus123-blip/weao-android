import Foundation

enum WeaoAPIError: Error, LocalizedError {
    case invalidResponse
    case http(Int)
    case decoding

    var errorDescription: String? {
        switch self {
        case .invalidResponse: L.t("Invalid server response", "Некорректный ответ сервера")
        case .http(let code): L.f("Server error %d", "Ошибка сервера %d", code)
        case .decoding: L.t("Could not read tracker data", "Не удалось прочитать данные трекера")
        }
    }
}

struct WeaoAPI {
    private let base = URL(string: "https://weao.xyz")!

    func fetchExploits() async throws -> [Exploit] {
        let data = try await get("/api/status/exploits")
        guard let array = try JSONSerialization.jsonObject(with: data) as? [[String: Any]] else {
            throw WeaoAPIError.decoding
        }
        return array.compactMap(parseExploit).filter { !$0.hidden }
    }

    func fetchVersions(_ kind: VersionKind) async throws -> [PlatformVersion] {
        let data = try await get("/api/versions/\(kind.path)")
        guard let root = try JSONSerialization.jsonObject(with: data) as? [String: Any] else {
            throw WeaoAPIError.decoding
        }
        return RobloxPlatform.allCases.compactMap { platform in
            guard let hash = text(root, platform.apiKey) else { return nil }
            let response = root[platform.apiKey + "Response"] as? [String: Any]
            return PlatformVersion(
                platform: platform,
                hash: hash,
                humanVersion: text(response, "version"),
                date: text(root, platform.apiKey + "Date"),
                timestamp: (response?["timestamp"] as? NSNumber)?.doubleValue
            )
        }
    }

    private func get(_ path: String) async throws -> Data {
        guard let url = URL(string: base.absoluteString + path) else {
            throw WeaoAPIError.invalidResponse
        }
        var request = URLRequest(url: url)
        request.setValue("WEAO-3PService", forHTTPHeaderField: "User-Agent")
        request.setValue("application/json", forHTTPHeaderField: "Accept")
        request.timeoutInterval = 30
        let (data, response) = try await URLSession.shared.data(for: request)
        guard let http = response as? HTTPURLResponse else {
            throw WeaoAPIError.invalidResponse
        }
        guard (200..<300).contains(http.statusCode) else {
            throw WeaoAPIError.http(http.statusCode)
        }
        return data
    }

    private func parseExploit(_ item: [String: Any]) -> Exploit? {
        let slug = item["slug"] as? [String: Any]
        let screenshots = (slug?["screenshots"] as? [Any])?
            .compactMap { $0 as? String }
            .filter { !$0.isEmpty } ?? []

        guard let id = text(item, "_id"), !id.isEmpty else { return nil }

        return Exploit(
            id: id,
            title: text(item, "title") ?? "Unknown",
            version: text(item, "version") ?? "",
            updatedDate: text(item, "updatedDate"),
            updatedAt: DateParser.parse(text(item, "updatedDate")),
            uncStatus: boolean(item, "uncStatus"),
            free: boolean(item, "free"),
            detected: boolean(item, "detected"),
            rbxVersion: text(item, "rbxversion"),
            updateStatus: boolean(item, "updateStatus"),
            websiteLink: text(item, "websitelink"),
            discordLink: text(item, "discordlink"),
            purchaseLink: text(item, "purchaselink"),
            platform: text(item, "platform") ?? "Windows",
            extype: text(item, "extype") ?? "wexecutor",
            cost: text(item, "cost"),
            decompiler: boolean(item, "decompiler"),
            multiInject: boolean(item, "multiInject"),
            raknet: boolean(item, "raknet"),
            suncPercentage: integer(item, "suncPercentage"),
            uncPercentage: integer(item, "uncPercentage"),
            keysystem: boolean(item, "keysystem"),
            clientMods: boolean(item, "clientmods"),
            hidden: boolean(item, "hidden"),
            beta: boolean(item, "beta"),
            certified: boolean(item, "elementCertified"),
            index: integer(item, "index") ?? 999,
            trackerId: text(item, "trackerId"),
            logo: text(slug, "logo"),
            owner: text(slug, "owner"),
            description: text(slug, "fullDescription"),
            screenshots: screenshots,
            detectionReason: text(item, "detectionReason"),
            possibleBanwave: boolean(item, "possibleBanwave"),
            hasIssues: boolean(item, "hasIssues")
        )
    }

    private func text(_ dictionary: [String: Any]?, _ key: String) -> String? {
        guard let value = dictionary?[key], !(value is NSNull) else { return nil }
        guard let string = value as? String else { return nil }
        let trimmed = string.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty, trimmed.lowercased() != "null" else { return nil }
        return trimmed
    }

    private func boolean(_ dictionary: [String: Any], _ key: String) -> Bool {
        (dictionary[key] as? NSNumber)?.boolValue ?? false
    }

    private func integer(_ dictionary: [String: Any], _ key: String) -> Int? {
        (dictionary[key] as? NSNumber)?.intValue
    }
}
