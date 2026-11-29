import SwiftUI

/// Alternador em pilula: trilho cinza, segmento ativo branco com borda fina.
struct SegmentedPill: View {
    let options: [LocalizedStringKey]
    @Binding var selection: Int

    var body: some View {
        HStack(spacing: 0) {
            ForEach(options.indices, id: \.self) { i in
                let selected = i == selection
                Button { if selection != i { Haptics.play(.select) }; selection = i } label: {
                    Text(options[i])
                        .font(.system(size: 15, weight: .semibold))
                        .foregroundStyle(SuuviColor.text)
                        .frame(maxWidth: .infinity, minHeight: 40)
                        .background(
                            RoundedRectangle(cornerRadius: SuuviRadius.pill)
                                .fill(selected ? SuuviColor.bg : Color.clear)
                        )
                        .overlay(
                            RoundedRectangle(cornerRadius: SuuviRadius.pill)
                                .stroke(selected ? SuuviColor.border : Color.clear, lineWidth: 1)
                        )
                }
                .buttonStyle(.plain)   // dentro de List/Form o toque ativaria a linha inteira
                .accessibilityAddTraits(selected ? .isSelected : [])
            }
        }
        .padding(2)
        .background(Capsule().fill(SuuviColor.canvas))
    }
}
