import SwiftUI

/// Rodape: botao Create central e, na Shelf, menu "..." com Grade/Lista.
struct FooterBar: View {
    var onCreate: () -> Void = {}
    /// Quando passado, mostra o menu "..." com Grade/Lista ("grid" | "list").
    var mode: Binding<String>? = nil

    var body: some View {
        ZStack {
            AccentButton(title: "action.create", action: Haptics.wrap(.confirm, onCreate))
            if let mode {
                HStack {
                    Spacer()
                    Menu {
                        Picker("a11y.more", selection: mode) {
                            Label("shelf.mode.grid", image: "ic_layout_grid").tag("grid")
                            Label("shelf.mode.list", image: "ic_list").tag("list")
                        }
                    } label: {
                        SuuviIcon(name: "ic_ellipsis", size: 24)
                            .foregroundStyle(SuuviColor.text)
                            .frame(width: 44, height: 44)
                            .contentShape(Rectangle())
                    }
                    .accessibilityLabel("a11y.more")
                    .onChange(of: mode.wrappedValue) { Haptics.play(.select) }
                }
            }
        }
        .frame(height: 56)
    }
}
