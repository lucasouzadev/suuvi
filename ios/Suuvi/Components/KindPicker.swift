import SwiftUI

/// Seletor do tipo de objeto (KindRules.options): fichas em linha que rolam de lado; a escolhida fica com borda e fundo.
struct KindPicker: View {
    @Binding var selection: String

    var body: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: SuuviSpace.s2) {
                ForEach(KindRules.options, id: \.self) { o in
                    let selected = o == selection
                    Button { if !selected { Haptics.play(.select) }; selection = o } label: {
                        Text(LocalizedStringKey("kind." + o))
                            .font(.system(size: 15, weight: .semibold))
                            .foregroundStyle(SuuviColor.text)
                            .padding(.horizontal, SuuviSpace.s4)
                            .frame(minHeight: 40)
                            .background(Capsule().fill(selected ? SuuviColor.bg : SuuviColor.canvas))
                            .overlay(Capsule().stroke(selected ? SuuviColor.text : Color.clear, lineWidth: 1))
                    }
                    .buttonStyle(.plain)
                    .accessibilityAddTraits(selected ? .isSelected : [])
                }
            }
            .padding(.horizontal, 1)
        }
    }
}

/// Nome da face pelo papel (KindRules.roles): "Frente", "Verso", "Lado esq."...
func roleLabel(_ role: String) -> String { NSLocalizedString("role." + role, comment: "") }
