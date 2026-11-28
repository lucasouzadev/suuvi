import SwiftUI

/// Faixa das faces da peca (ate 4): miniaturas numeradas; editavel = mover, trocar, remover e adicionar.
struct FacesStrip: View {
    let faces: [String]
    var editable = true
    var onMove: (Int, Int) -> Void = { _, _ in }
    var onReplace: (Int) -> Void = { _ in }
    var onRemove: (Int) -> Void = { _ in }
    var onAdd: () -> Void = {}

    var body: some View {
        VStack(alignment: .leading, spacing: SuuviSpace.s2) {
            Text(String(format: NSLocalizedString("faces.title", comment: ""), faces.count, FaceRules.max))
                .font(.system(size: 15, weight: .semibold)).foregroundStyle(SuuviColor.textMuted)
            HStack(spacing: SuuviSpace.s2) {
                ForEach(faces.indices, id: \.self) { i in cell(i) }
                if editable && faces.count < FaceRules.max {
                    Button(action: onAdd) {
                        SuuviIcon(name: "ic_plus", size: 20).foregroundStyle(SuuviColor.textMuted)
                            .frame(maxWidth: .infinity).aspectRatio(0.9, contentMode: .fit)
                            .overlay(RoundedRectangle(cornerRadius: SuuviRadius.md).stroke(SuuviColor.border, lineWidth: 1))
                    }
                    .accessibilityLabel("faces.add")
                }
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    private func cell(_ i: Int) -> some View {
        VStack(spacing: SuuviSpace.s1) {
            Group {
                if let img = UIImage(contentsOfFile: ImageStore.url(relative: faces[i]).path) {
                    Image(uiImage: img).resizable().scaledToFit().padding(SuuviSpace.s1)
                } else { Color.clear }
            }
            .frame(maxWidth: .infinity).aspectRatio(0.9, contentMode: .fit)
            .background(SuuviColor.canvas)
            .clipShape(RoundedRectangle(cornerRadius: SuuviRadius.md))
            .overlay(RoundedRectangle(cornerRadius: SuuviRadius.md).stroke(SuuviColor.border, lineWidth: 1))
            .accessibilityLabel(Text(String(format: NSLocalizedString("faces.face", comment: ""), i + 1)))
            if editable {
                HStack(spacing: SuuviSpace.s1) {
                    if i > 0 { mini("ic_chevron_left", "faces.left") { onMove(i, i - 1) } }
                    mini("ic_inbox", "faces.replace") { onReplace(i) }
                    if faces.count > 1 { mini("ic_x", "faces.remove") { onRemove(i) } }
                    if i < faces.count - 1 { mini("ic_chevron_right", "faces.right") { onMove(i, i + 1) } }
                }
            }
        }
    }

    private func mini(_ icon: String, _ label: LocalizedStringKey, _ action: @escaping () -> Void) -> some View {
        Button(action: action) { SuuviIcon(name: icon, size: 14).foregroundStyle(SuuviColor.text).frame(width: 28, height: 28) }
            .accessibilityLabel(label)
    }
}
