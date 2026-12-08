import SwiftUI

/// Faixa das faces da peca (ate 4): sempre 4 casas de mesma largura; tocar numa face abre um menu com rotulos
/// (mover, trocar, remover), regra em FaceRules.actions. Nada de botoes extras sob a miniatura (R2.3/R2.7).
struct FacesStrip: View {
    let faces: [String]
    /// Papel de cada casa (KindRules.roles): uma casa por face que o tipo aceita, com o nome dela.
    var roles: [String] = KindRules.roles(nil)
    var editable = true
    var onMove: (Int, Int) -> Void = { _, _ in }
    var onReplace: (Int) -> Void = { _ in }
    var onRemove: (Int) -> Void = { _ in }
    var onAdd: () -> Void = {}

    private let shape = RoundedRectangle(cornerRadius: SuuviRadius.md)

    var body: some View {
        VStack(alignment: .leading, spacing: SuuviSpace.s2) {
            Text(String(format: NSLocalizedString("faces.title", comment: ""), faces.count, roles.count))
                .font(.system(size: 15, weight: .semibold)).foregroundStyle(SuuviColor.textMuted)
            HStack(spacing: SuuviSpace.s2) {
                ForEach(0..<roles.count, id: \.self) { i in slot(i) }
            }
            if editable && !faces.isEmpty {
                Text("faces.hint").font(.system(size: 13)).foregroundStyle(SuuviColor.textMuted)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    @ViewBuilder private func slot(_ i: Int) -> some View {
        if i < faces.count {
            if editable {
                Menu { menuItems(i) } label: { thumb(i) }
                    .accessibilityLabel(Text(String(format: NSLocalizedString("faces.face", comment: ""), i + 1)))
                    .accessibilityHint("faces.hint")
            } else {
                thumb(i).accessibilityLabel(Text(String(format: NSLocalizedString("faces.face", comment: ""), i + 1)))
            }
        } else if editable && i == faces.count {
            Button(action: Haptics.wrap(.confirm, onAdd)) {
                SuuviIcon(name: "ic_plus", size: 20).foregroundStyle(SuuviColor.textMuted)
                    .frame(maxWidth: .infinity).aspectRatio(0.9, contentMode: .fit)
                    .overlay(shape.stroke(SuuviColor.border, lineWidth: 1))
            }
            .accessibilityLabel("faces.add")
        } else {
            Color.clear.frame(maxWidth: .infinity).aspectRatio(0.9, contentMode: .fit)
        }
    }

    @ViewBuilder private func menuItems(_ i: Int) -> some View {
        ForEach(FaceRules.actions(index: i, count: faces.count), id: \.self) { a in
            switch a {
            case "left": Button("faces.left") { Haptics.play(.select); onMove(i, i - 1) }
            case "right": Button("faces.right") { Haptics.play(.select); onMove(i, i + 1) }
            case "replace": Button("faces.replace") { Haptics.play(.select); onReplace(i) }
            case "remove": Button("faces.remove", role: .destructive) { Haptics.play(.destructive); onRemove(i) }
            default: EmptyView()
            }
        }
    }

    private func thumb(_ i: Int) -> some View {
        Group {
            if let img = UIImage(contentsOfFile: ImageStore.url(relative: faces[i]).path) {
                Image(uiImage: img).resizable().scaledToFit().padding(SuuviSpace.s1)
            } else { Color.clear }
        }
        .frame(maxWidth: .infinity).aspectRatio(0.9, contentMode: .fit)
        .background(SuuviColor.canvas)
        .clipShape(shape)
        .overlay(shape.stroke(SuuviColor.border, lineWidth: 1))
        .overlay(alignment: .topLeading) {
            Text("\(i + 1)").font(.system(size: 12, weight: .semibold)).foregroundStyle(SuuviColor.textMuted)
                .padding(SuuviSpace.s1)
        }
    }
}
