import SwiftUI

enum AppTheme: String, CaseIterable, Identifiable {
    case system
    case dark
    case light
    case amoled

    var id: String { rawValue }

    var title: String {
        switch self {
        case .system: L.t("System", "Системная")
        case .dark: L.t("Dark", "Тёмная")
        case .light: L.t("Light", "Светлая")
        case .amoled: "AMOLED"
        }
    }

    var colorScheme: ColorScheme? {
        switch self {
        case .system: nil
        case .dark, .amoled: .dark
        case .light: .light
        }
    }

    var isAmoled: Bool { self == .amoled }
}

enum Accent: String, CaseIterable, Identifiable {
    case emerald
    case ocean
    case lavender
    case amber
    case rose
    case teal

    var id: String { rawValue }

    var title: String {
        switch self {
        case .emerald: L.t("Emerald", "Изумруд")
        case .ocean: L.t("Ocean", "Океан")
        case .lavender: L.t("Lavender", "Лаванда")
        case .amber: L.t("Amber", "Янтарь")
        case .rose: L.t("Rose", "Роза")
        case .teal: L.t("Teal", "Бирюза")
        }
    }

    var color: Color {
        switch self {
        case .emerald: Color(hex: 0x22C55E)
        case .ocean: Color(hex: 0x3B82F6)
        case .lavender: Color(hex: 0xA78BFA)
        case .amber: Color(hex: 0xF59E0B)
        case .rose: Color(hex: 0xF472B6)
        case .teal: Color(hex: 0x2DD4BF)
        }
    }

    var secondary: Color {
        switch self {
        case .emerald: Color(hex: 0x3B82F6)
        case .ocean: Color(hex: 0x06B6D4)
        case .lavender: Color(hex: 0x60A5FA)
        case .amber: Color(hex: 0xFB923C)
        case .rose: Color(hex: 0xC084FC)
        case .teal: Color(hex: 0x38BDF8)
        }
    }

    var tertiary: Color {
        switch self {
        case .emerald: Color(hex: 0xF59E0B)
        case .ocean: Color(hex: 0xA78BFA)
        case .lavender: Color(hex: 0xF472B6)
        case .amber: Color(hex: 0x22C55E)
        case .rose: Color(hex: 0xF59E0B)
        case .teal: Color(hex: 0xF59E0B)
        }
    }

    var palette: [Color] { [color, secondary, tertiary] }
}

extension Color {
    init(hex: UInt32, alpha: Double = 1) {
        let red = Double((hex >> 16) & 0xFF) / 255
        let green = Double((hex >> 8) & 0xFF) / 255
        let blue = Double(hex & 0xFF) / 255
        self.init(.sRGB, red: red, green: green, blue: blue, opacity: alpha)
    }

    static let weaoGreen = Color(hex: 0x22C55E)
    static let weaoAmber = Color(hex: 0xF59E0B)
    static let weaoRed = Color(hex: 0xEF4444)
    static let weaoBlue = Color(hex: 0x3B82F6)
}

struct AppBackground: View {
    let accent: Accent
    @Environment(\.colorScheme) private var scheme

    var body: some View {
        ZStack {
            LinearGradient(
                colors: scheme == .dark
                    ? [Color(hex: 0x07120D), Color(hex: 0x0B0D0C)]
                    : [Color(hex: 0xEDF8F1), Color(hex: 0xF6F7F9)],
                startPoint: .top,
                endPoint: .bottom
            )

            Circle()
                .fill(accent.color.opacity(scheme == .dark ? 0.16 : 0.13))
                .frame(width: 440, height: 440)
                .blur(radius: 100)
                .offset(x: 150, y: -320)

            Circle()
                .fill(accent.secondary.opacity(scheme == .dark ? 0.08 : 0.07))
                .frame(width: 380, height: 380)
                .blur(radius: 100)
                .offset(x: -170, y: 340)
        }
        .ignoresSafeArea()
    }
}
