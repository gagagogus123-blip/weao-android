import SwiftUI
import UIKit

struct VersionsView: View {
    @EnvironmentObject private var store: AppStore
    @AppStorage("accent") private var accentRaw = Accent.emerald.rawValue
    @State private var kind: VersionKind = .current
    @State private var copiedText: String?

    private var accent: Accent { Accent(rawValue: accentRaw) ?? .emerald }
    private var versions: [PlatformVersion] { store.versions[kind] ?? [] }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 12) {
                    header
                    Picker(L.t("Version period", "Период версий"), selection: $kind) {
                        ForEach(VersionKind.allCases) { kind in
                            Text(kind.title).tag(kind)
                        }
                    }
                    .pickerStyle(.segmented)

                    infoBanner

                    if store.loadingVersions == kind && versions.isEmpty {
                        ProgressView()
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 60)
                    } else if let error = store.versionError, versions.isEmpty {
                        ErrorStateView(message: error) {
                            Task { await store.loadVersions(kind, force: true) }
                        }
                    } else {
                        ForEach(versions) { version in
                            PlatformVersionCard(version: version, accent: accent) {
                                UIPasteboard.general.string = version.hash
                                copiedText = L.t("Hash copied", "Хеш скопирован")
                                DispatchQueue.main.asyncAfter(deadline: .now() + 1.4) {
                                    copiedText = nil
                                }
                            }
                        }
                    }
                }
                .padding(.horizontal, 16)
                .padding(.bottom, 28)
            }
            .scrollIndicators(.hidden)
            .background(AppBackground(accent: accent))
            .navigationTitle("")
            .navigationBarTitleDisplayMode(.inline)
            .refreshable {
                await store.loadVersions(kind, force: true)
            }
            .task(id: kind) {
                await store.loadVersions(kind)
            }
            .overlay(alignment: .bottom) {
                if let copiedText {
                    CopiedToast(text: copiedText)
                        .padding(.bottom, 18)
                        .transition(.move(edge: .bottom).combined(with: .opacity))
                }
            }
        }
    }

    private var header: some View {
        HStack(spacing: 11) {
            BrandMark(size: 42)
            VStack(alignment: .leading, spacing: 1) {
                Text(L.t("Roblox versions", "Версии Roblox"))
                    .font(.system(size: 19, weight: .semibold))
                Text(L.t("Live client versions from the WEAO tracker", "Актуальные версии клиента из трекера WEAO"))
                    .font(.system(size: 11))
                    .foregroundStyle(.secondary)
                    .lineLimit(1)
            }
            Spacer()
        }
        .padding(.top, 4)
    }

    private var infoBanner: some View {
        HStack(spacing: 8) {
            Image(systemName: "info.circle.fill")
                .foregroundStyle(accent.color)
            Text(L.t(
                "Live versions for every Roblox platform.",
                "Актуальные версии канала LIVE для всех платформ."
            ))
            .font(.system(size: 12))
            .foregroundStyle(.secondary)
            Spacer()
        }
        .padding(11)
        .background(accent.color.opacity(0.09))
        .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
    }
}

private struct PlatformVersionCard: View {
    let version: PlatformVersion
    let accent: Accent
    let copy: () -> Void

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack(spacing: 11) {
                Image(systemName: version.platform.icon)
                    .font(.system(size: 18, weight: .medium))
                    .foregroundStyle(accent.color)
                    .frame(width: 44, height: 44)
                    .background(accent.color.opacity(0.12))
                    .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))

                VStack(alignment: .leading, spacing: 2) {
                    Text(version.platform.title)
                        .font(.system(size: 16, weight: .semibold))
                    HStack(spacing: 5) {
                        Circle().fill(Color.weaoGreen).frame(width: 5, height: 5)
                        Text("LIVE")
                            .font(.system(size: 9, weight: .bold))
                            .tracking(0.6)
                            .foregroundStyle(Color.weaoGreen)
                    }
                }

                Spacer()

                Button(action: copy) {
                    Image(systemName: "doc.on.doc")
                        .font(.system(size: 14, weight: .medium))
                        .foregroundStyle(.secondary)
                        .frame(width: 34, height: 34)
                        .background(Color.primary.opacity(0.05))
                        .clipShape(RoundedRectangle(cornerRadius: 9, style: .continuous))
                }
                .buttonStyle(.plain)
            }

            Text(version.displayVersion)
                .font(.system(size: 25, weight: .semibold, design: .rounded))
                .minimumScaleFactor(0.7)
                .lineLimit(1)

            Text(version.hash)
                .font(.system(size: 11, design: .monospaced))
                .foregroundStyle(.secondary)
                .lineLimit(1)
                .truncationMode(.middle)

            Divider()

            HStack {
                VStack(alignment: .leading, spacing: 2) {
                    Text(version.updatedAt.map { L.f("Updated: %@", "Обновлено: %@", DateParser.relative($0) ?? "") } ?? L.t("Unknown date", "Дата неизвестна"))
                        .font(.system(size: 11))
                        .foregroundStyle(.secondary)
                    if let date = version.updatedAt {
                        Text(date.formatted(date: .abbreviated, time: .shortened))
                            .font(.system(size: 10))
                            .foregroundStyle(.secondary.opacity(0.8))
                    }
                }
                Spacer()
                Link(destination: URL(string: "https://rdd.weao.gg")!) {
                    Label("RDD", systemImage: "arrow.down.circle")
                        .font(.system(size: 12, weight: .medium))
                }
                .foregroundStyle(accent.color)
            }
        }
        .padding(14)
        .background(Color(uiColor: .secondarySystemGroupedBackground))
        .clipShape(RoundedRectangle(cornerRadius: 18, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 18, style: .continuous)
                .stroke(accent.color.opacity(0.14), lineWidth: 1)
        )
    }
}
