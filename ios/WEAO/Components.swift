import SwiftUI
import UIKit

struct BrandMark: View {
    var size: CGFloat = 40

    var body: some View {
        Image("WeaoLogo")
            .resizable()
            .scaledToFit()
            .padding(size * 0.08)
            .frame(width: size, height: size)
            .background(Color(hex: 0x101714))
            .clipShape(Circle())
            .overlay(Circle().stroke(Color.white.opacity(0.08), lineWidth: 1))
    }
}

struct StatusBadge: View {
    let updated: Bool

    var body: some View {
        Text(updated ? L.t("Updated", "Обновлён") : L.t("Outdated", "Не обновлён"))
            .font(.system(size: 11, weight: .semibold))
            .foregroundStyle(.white)
            .padding(.horizontal, 9)
            .padding(.vertical, 4)
            .background(updated ? Color(hex: 0x15803D) : Color(hex: 0xB91C1C))
            .clipShape(Capsule())
    }
}

struct TintBadge: View {
    let text: String
    let color: Color

    var body: some View {
        Text(text)
            .font(.system(size: 11, weight: .medium))
            .foregroundStyle(color)
            .padding(.horizontal, 7)
            .padding(.vertical, 3)
            .background(color.opacity(0.14))
            .clipShape(Capsule())
            .lineLimit(1)
    }
}

struct SolidBadge: View {
    let text: String
    let color: Color

    var body: some View {
        Text(text)
            .font(.system(size: 11, weight: .medium))
            .foregroundStyle(.white)
            .padding(.horizontal, 7)
            .padding(.vertical, 3)
            .background(color)
            .clipShape(Capsule())
            .lineLimit(1)
    }
}

func recommendationColor(_ score: Int) -> Color {
    switch score {
    case 85...: Color.weaoGreen
    case 70...: Color.weaoBlue
    case 55...: Color.weaoAmber
    default: Color.weaoRed
    }
}

struct RecommendationBar: View {
    let score: Int
    let tint: Color

    var body: some View {
        HStack(spacing: 7) {
            Text(L.t("Pick", "Выбор"))
                .font(.system(size: 11, weight: .medium))
                .foregroundStyle(.secondary)
            GeometryReader { proxy in
                ZStack(alignment: .leading) {
                    Capsule()
                        .fill(Color.primary.opacity(0.08))
                    Capsule()
                        .fill(
                            LinearGradient(
                                colors: [tint.opacity(0.72), tint],
                                startPoint: .leading,
                                endPoint: .trailing
                            )
                        )
                        .frame(width: max(4, proxy.size.width * CGFloat(score) / 100))
                }
            }
            .frame(height: 5)
            Text("\(score)%")
                .font(.system(size: 11, weight: .semibold).monospacedDigit())
                .foregroundStyle(tint)
                .frame(width: 38, alignment: .trailing)
        }
    }
}

struct LogoView: View {
    let url: URL?
    let title: String
    var size: CGFloat = 44

    var body: some View {
        AsyncImage(url: url) { phase in
            switch phase {
            case .success(let image):
                image
                    .resizable()
                    .scaledToFit()
                    .padding(size * 0.14)
            default:
                Text(String(title.prefix(1)).uppercased())
                    .font(.system(size: size * 0.42, weight: .bold))
                    .foregroundStyle(.white.opacity(0.85))
            }
        }
        .frame(width: size, height: size)
        .background(Color.primary.opacity(0.055))
        .clipShape(RoundedRectangle(cornerRadius: size * 0.24, style: .continuous))
    }
}

struct ExploitCardView: View {
    @EnvironmentObject private var store: AppStore
    let exploit: Exploit

    private var score: Int { store.displayScore(for: exploit) }
    private var tint: Color { recommendationColor(exploit.recommendation.total) }

    var body: some View {
        HStack(alignment: .top, spacing: 0) {
            RoundedRectangle(cornerRadius: 2)
                .fill(exploit.updateStatus ? Color.weaoGreen : Color.weaoRed)
                .frame(width: 3)

            VStack(alignment: .leading, spacing: 9) {
                HStack(alignment: .top, spacing: 11) {
                    LogoView(url: exploit.logoURL, title: exploit.title, size: 44)

                    VStack(alignment: .leading, spacing: 2) {
                        Text(exploit.title)
                            .font(.system(size: 15, weight: .semibold))
                            .foregroundStyle(.primary)
                            .lineLimit(1)
                        Text(exploit.version)
                            .font(.system(size: 11, design: .monospaced))
                            .foregroundStyle(.secondary)
                            .lineLimit(1)
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)

                    Button {
                        store.toggleFavorite(exploit)
                    } label: {
                        Image(systemName: store.isFavorite(exploit) ? "star.fill" : "star")
                            .font(.system(size: 16, weight: .medium))
                            .foregroundStyle(store.isFavorite(exploit) ? Color.weaoAmber : Color.secondary.opacity(0.55))
                            .frame(width: 30, height: 30)
                    }
                    .buttonStyle(.plain)

                    StatusBadge(updated: exploit.updateStatus)
                }

                FlowLayout(spacing: 6) {
                    if exploit.uncStatus {
                        TintBadge(text: "UNC", color: .weaoGreen)
                    }
                    if let sunc = exploit.suncPercentage {
                        TintBadge(text: "sUNC \(sunc)%", color: recommendationColor(sunc))
                    }
                    if exploit.free {
                        SolidBadge(text: L.t("Free", "Бесплатно"), color: Color(hex: 0x15803D))
                    } else if let cost = exploit.cost {
                        SolidBadge(text: cost, color: Color(hex: 0x1D4ED8))
                    }
                    if exploit.keysystem {
                        TintBadge(text: L.t("Key", "Ключ"), color: .weaoAmber)
                    }
                }

                RecommendationBar(score: score, tint: tint)

                HStack(spacing: 6) {
                    Text(exploit.updatedRelative.map { L.f("Updated: %@", "Обновлено: %@", $0) } ?? L.t("Unknown date", "Дата неизвестна"))
                        .font(.system(size: 11))
                        .foregroundStyle(.secondary)
                        .lineLimit(1)
                    Spacer(minLength: 4)
                    Circle()
                        .fill(exploit.detected ? Color.weaoRed : Color.weaoGreen)
                        .frame(width: 5, height: 5)
                    Text(exploit.detectionTitle)
                        .font(.system(size: 11))
                        .foregroundStyle(exploit.detected ? Color.weaoRed : Color.weaoGreen)
                        .lineLimit(1)
                }
            }
            .padding(12)
        }
        .background(Color(uiColor: .secondarySystemGroupedBackground))
        .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 16, style: .continuous)
                .stroke(Color.primary.opacity(0.07), lineWidth: 1)
        )
        .contentShape(Rectangle())
    }
}

struct SectionHeaderView: View {
    let section: ExploitSection
    let count: Int
    @AppStorage("accent") private var accentRaw = Accent.emerald.rawValue

    private var accent: Accent { Accent(rawValue: accentRaw) ?? .emerald }

    var body: some View {
        HStack(spacing: 9) {
            Image(systemName: section.icon)
                .font(.system(size: 15, weight: .medium))
                .foregroundStyle(accent.color)
                .frame(width: 30, height: 30)
                .background(accent.color.opacity(0.12))
                .clipShape(RoundedRectangle(cornerRadius: 9, style: .continuous))

            Text(section.title)
                .font(.system(size: 13, weight: .semibold))
                .foregroundStyle(.primary)
                .lineLimit(1)

            Spacer()

            Text("\(count)")
                .font(.system(size: 11, weight: .semibold).monospacedDigit())
                .foregroundStyle(accent.color)
                .padding(.horizontal, 9)
                .padding(.vertical, 3)
                .background(accent.color.opacity(0.1))
                .clipShape(Capsule())
        }
        .padding(.top, 12)
        .padding(.bottom, 2)
    }
}

struct EmptyStateView: View {
    let title: String
    let message: String

    var body: some View {
        VStack(spacing: 12) {
            BrandMark(size: 54)
                .padding(.top, 20)
            Text(title)
                .font(.system(size: 16, weight: .semibold))
            Text(message)
                .font(.system(size: 13))
                .foregroundStyle(.secondary)
                .multilineTextAlignment(.center)
                .padding(.horizontal, 24)
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 34)
    }
}

struct ErrorStateView: View {
    let message: String
    let retry: () -> Void

    var body: some View {
        VStack(spacing: 12) {
            Image(systemName: "wifi.exclamationmark")
                .font(.system(size: 32))
                .foregroundStyle(.secondary)
            Text(message)
                .font(.system(size: 13))
                .foregroundStyle(.secondary)
                .multilineTextAlignment(.center)
                .padding(.horizontal, 24)
            Button(L.t("Retry", "Повторить"), action: retry)
                .buttonStyle(.borderedProminent)
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 40)
    }
}

struct InfoRow: View {
    let title: String
    let value: String
    var icon: String? = nil

    var body: some View {
        HStack(alignment: .top, spacing: 9) {
            if let icon {
                Image(systemName: icon)
                    .font(.system(size: 12, weight: .medium))
                    .foregroundStyle(.secondary)
                    .frame(width: 18)
            }
            Text(title)
                .font(.system(size: 12))
                .foregroundStyle(.secondary)
            Spacer(minLength: 8)
            Text(value)
                .font(.system(size: 12, weight: .medium))
                .foregroundStyle(.primary)
                .multilineTextAlignment(.trailing)
        }
        .padding(.vertical, 7)
    }
}

struct CopiedToast: View {
    let text: String

    var body: some View {
        Text(text)
            .font(.system(size: 12, weight: .medium))
            .foregroundStyle(.white)
            .padding(.horizontal, 14)
            .padding(.vertical, 9)
            .background(.black.opacity(0.78))
            .clipShape(Capsule())
            .shadow(radius: 8, y: 4)
    }
}

/// Small wrapping row for badges without relying on iOS 16 Layout.
struct FlowLayout: Layout {
    var spacing: CGFloat = 6

    func sizeThatFits(proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) -> CGSize {
        let width = proposal.width ?? .infinity
        var x: CGFloat = 0
        var y: CGFloat = 0
        var rowHeight: CGFloat = 0
        for subview in subviews {
            let size = subview.sizeThatFits(.unspecified)
            if x > 0, x + size.width > width {
                x = 0
                y += rowHeight + spacing
                rowHeight = 0
            }
            x += size.width + spacing
            rowHeight = max(rowHeight, size.height)
        }
        return CGSize(width: width.isFinite ? width : x, height: y + rowHeight)
    }

    func placeSubviews(in bounds: CGRect, proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) {
        var x = bounds.minX
        var y = bounds.minY
        var rowHeight: CGFloat = 0
        for subview in subviews {
            let size = subview.sizeThatFits(.unspecified)
            if x > bounds.minX, x + size.width > bounds.maxX {
                x = bounds.minX
                y += rowHeight + spacing
                rowHeight = 0
            }
            subview.place(at: CGPoint(x: x, y: y), proposal: ProposedViewSize(size))
            x += size.width + spacing
            rowHeight = max(rowHeight, size.height)
        }
    }
}
