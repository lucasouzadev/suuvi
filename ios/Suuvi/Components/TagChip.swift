import SwiftUI

/// Chip de filtro: contorno; selecionado = fundo ambar.
struct TagChip: View {
    let title: String
    let selected: Bool
    var action: () -> Void = {}

    var body: some View {
        Button(action: Haptics.wrap(.tap, action)) {
            Text(title)
                .font(.system(size: 15, weight: .semibold))
                .lineLimit(2)
                .multilineTextAlignment(.center)
                .fixedSize(horizontal: false, vertical: true)
                .padding(.horizontal, SuuviSpace.s3)
                .padding(.vertical, SuuviSpace.s2)
                .foregroundStyle(selected ? SuuviColor.onAccent : SuuviColor.text)
                .frame(maxWidth: .infinity, minHeight: 40)
                .background(Capsule().fill(selected ? SuuviColor.accent : SuuviColor.bg))
                .overlay(Capsule().stroke(selected ? SuuviColor.accent : SuuviColor.border, lineWidth: 1))
        }
        .accessibilityAddTraits(selected ? .isSelected : [])
    }
}
