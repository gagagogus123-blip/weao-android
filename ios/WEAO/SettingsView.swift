import SwiftUI
import UIKit

struct SettingsView: View {
    @AppStorage("theme") private var themeRaw = AppTheme.system.rawValue
    @AppStorage("accent") private var accentRaw = Accent.emerald.rawValue

    private var theme: AppTheme { AppTheme(rawValue: themeRaw) ?? .system }
    private var accent: Accent { Accent(rawValue: accentRaw) ?? .emerald }

    private let columns = Array(repeating: GridItem(.flexible(), spacing: 8), count: 6)

    var body: some View {
        NavigationStack {
            Form {
                Section {
                    Picker(L.t("Theme", "Тема"), selection: $themeRaw) {
                        ForEach(AppTheme.allCases) { option in
                            Text(option.title).tag(option.rawValue)
                        }
                    }
                    .pickerStyle(.menu)
                    .onChange(of: themeRaw) { _ in
                        UIImpactFeedbackGenerator(style: .light).impactOccurred()
                    }
                } header: {
                    Text(L.t("Appearance", "Оформление"))
                }

                Section {
                    Text(accent.title)
                        .font(.system(size: 13, weight: .semibold))
                        .foregroundStyle(accent.color)

                    LazyVGrid(columns: columns, spacing: 10) {
                        ForEach(Accent.allCases) { option in
                            Button {
                                accentRaw = option.rawValue
                                UIImpactFeedbackGenerator(style: .light).impactOccurred()
                            } label: {
                                VStack(spacing: 5) {
                                    ZStack {
                                        Circle()
                                            .fill(option.color)
                                            .frame(width: 36, height: 36)
                                        if option == accent {
                                            Image(systemName: "checkmark")
                                                .font(.system(size: 14, weight: .bold))
                                                .foregroundStyle(option.color.isLight ? .black : .white)
                                        }
                                    }
                                    .overlay(
                                        Circle().stroke(
                                            option == accent ? Color.primary : Color.primary.opacity(0.12),
                                            lineWidth: option == accent ? 2 : 1
                                        )
                                    )
                                    Text(option.title)
                                        .font(.system(size: 8.5, weight: .medium))
                                        .foregroundStyle(.secondary)
                                        .lineLimit(1)
                                        .minimumScaleFactor(0.7)
                                }
                            }
                            .buttonStyle(.plain)
                        }
                    }
                    .padding(.vertical, 4)
                } header: {
                    Text(L.t("Accent color", "Цветовой акцент"))
                } footer: {
                    Text(L.t(
                        "Applied to buttons, cards and navigation. Separate palettes for light and dark themes.",
                        "Применяется к кнопкам, карточкам и навигации. Отдельные палитры для светлой и тёмной темы."
                    ))
                }

                Section {
                    Link(destination: URL(string: "https://weao.gg")!) {
                        Label(L.t("WhatExpsAre.Online", "WhatExpsAre.Online"), systemImage: "globe")
                    }
                    Link(destination: URL(string: "https://github.com/gagagogus123-blip/weao-android")!) {
                        Label("GitHub", systemImage: "chevron.left.forwardslash.chevron.right")
                    }
                    Link(destination: URL(string: "https://github.com/gagagogus123-blip/weao-android/releases")!) {
                        Label(L.t("Releases", "Релизы"), systemImage: "arrow.down.circle")
                    }
                    Link(destination: URL(string: "https://weao.gg/legal/privacy")!) {
                        Label(L.t("Privacy policy", "Политика приватности"), systemImage: "hand.raised")
                    }
                } header: {
                    Text(L.t("Links", "Ссылки"))
                }

                Section {
                    HStack {
                        Text(L.t("Version", "Версия"))
                        Spacer()
                        Text("1.0.0 (1)")
                            .foregroundStyle(.secondary)
                    }
                    HStack {
                        Text(L.t("Language", "Язык"))
                        Spacer()
                        Text(L.isRussian ? "Русский" : "English")
                            .foregroundStyle(.secondary)
                    }
                } header: {
                    Text(L.t("About", "О приложении"))
                } footer: {
                    Text(L.t(
                        "Unofficial companion for the public WEAO tracker. Not affiliated with WEAO, Vienna Softworks or Roblox. This app does not execute scripts or bypass anti-cheat.",
                        "Неофициальный клиент публичного трекера WEAO. Не связан с WEAO, Vienna Softworks или Roblox. Приложение не исполняет скрипты и не обходит античит."
                    ))
                }
            }
            .scrollContentBackground(.hidden)
            .background(AppBackground(accent: accent))
            .navigationTitle(L.t("More", "Ещё"))
            .navigationBarTitleDisplayMode(.large)
        }
    }
}

private extension Color {
    var isLight: Bool {
        let ui = UIColor(self)
        var red: CGFloat = 0
        var green: CGFloat = 0
        var blue: CGFloat = 0
        var alpha: CGFloat = 0
        ui.getRed(&red, green: &green, blue: &blue, alpha: &alpha)
        return (0.299 * red + 0.587 * green + 0.114 * blue) > 0.65
    }
}
