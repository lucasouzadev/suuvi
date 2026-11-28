import SwiftUI

/// Accent-tinted capsule; Liquid Glass on iOS 26+, solid accent below.
struct AccentButton: View {
    let title: LocalizedStringKey
    let action: () -> Void

    var body: some View {
        let label = Text(title)
            .font(.system(size: 17, weight: .semibold))
            .foregroundStyle(SuuviColor.onAccent)
            .padding(.horizontal, SuuviSpace.s6)
            .frame(minHeight: 44)
        if #available(iOS 26, *) {
            Button(action: action) { label }
                .buttonStyle(.plain)
                .glassEffect(.regular.tint(SuuviColor.accent).interactive(), in: .capsule)
        } else {
            Button(action: action) { label.background(Capsule().fill(SuuviColor.accent)) }
                .buttonStyle(.plain)
        }
    }
}
