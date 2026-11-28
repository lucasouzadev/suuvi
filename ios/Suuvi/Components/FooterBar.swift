import SwiftUI

/// Rodape: botao Create central e icone de acao.
struct FooterBar: View {
    var onCreate: () -> Void = {}
    var onTray: () -> Void = {}

    var body: some View {
        ZStack {
            Button(action: Haptics.wrap(.confirm, onCreate)) {
                Text("action.create")
                    .font(.system(size: 17, weight: .semibold))
                    .foregroundStyle(SuuviColor.text)
                    .padding(.horizontal, SuuviSpace.s6)
                    .frame(minHeight: 44)
                    .overlay(Capsule().stroke(SuuviColor.border, lineWidth: 1))
            }
            HStack {
                Spacer()
                IconButton(icon: "ic_inbox", label: "a11y.inbox", action: onTray)
            }
        }
        .frame(height: 56)
    }
}
