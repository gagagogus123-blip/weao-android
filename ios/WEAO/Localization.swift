import Foundation

enum L {
    private static var code: String {
        Locale.current.language.languageCode?.identifier ?? "en"
    }

    static var isRussian: Bool { code == "ru" }

    static func t(_ en: String, _ ru: String) -> String {
        isRussian ? ru : en
    }

    static func f(_ en: String, _ ru: String, _ args: CVarArg...) -> String {
        String(format: isRussian ? ru : en, arguments: args)
    }
}
