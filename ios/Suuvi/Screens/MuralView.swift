import SwiftUI
import SwiftData

/// Mural: as memorias de todas as colecoes numa parede 2,5D (2 colunas, inclinacao e sombra). Toque abre a peca.
struct MuralView: View {
    @Environment(\.dismiss) private var dismiss
    @Query(sort: \SavedPiece.createdAt, order: .reverse) private var pieces: [SavedPiece]
    var onPiece: (SavedPiece) -> Void = { _ in }
    private let columns = [GridItem(.flexible(), spacing: SuuviSpace.s4), GridItem(.flexible(), spacing: SuuviSpace.s4)]

    var body: some View {
        VStack(spacing: SuuviSpace.s4) {
            BackBar(title: "mural.title", onBack: { dismiss() })
            if pieces.isEmpty {
                Spacer()
                Text("mural.empty")
                    .font(.system(size: 17))
                    .foregroundStyle(SuuviColor.textMuted)
                    .multilineTextAlignment(.center)
                Spacer()
            } else {
                ScrollView {
                    LazyVGrid(columns: columns, spacing: SuuviSpace.s5) {
                        ForEach(Array(pieces.enumerated()), id: \.element.id) { i, piece in
                            WallCard(index: i, piece: piece)
                                .onTapGesture { Haptics.play(.tap); onPiece(piece) }
                        }
                    }
                    .padding(.horizontal, SuuviSpace.s2)
                    .padding(.vertical, SuuviSpace.s2)
                }
            }
        }
        .padding(.horizontal, SuuviSpace.s5)
        .background(SuuviColor.bg)
        .navigationBarBackButtonHidden(true)
    }
}

/// Peca na parede: inclinada como as pecas da Colecao, com sombra para dar profundidade.
private struct WallCard: View {
    let index: Int
    let piece: SavedPiece

    var body: some View {
        VStack(spacing: SuuviSpace.s2) {
            Group {
                if let path = piece.imagePath, let ui = Thumbs.image(relative: path) {
                    Image(uiImage: ui).resizable().scaledToFit()
                } else {
                    EmojiView(glyph: piece.emoji, size: 56)
                }
            }
            .frame(maxWidth: .infinity)
            .aspectRatio(0.9, contentMode: .fit)
            Text(piece.title)
                .font(.system(size: 13, weight: .semibold))
                .foregroundStyle(SuuviColor.text)
                .lineLimit(1)
        }
        .padding(SuuviSpace.s3)
        .frame(maxWidth: .infinity)
        .background(RoundedRectangle(cornerRadius: SuuviRadius.md).fill(SuuviColor.canvas))
        .overlay(RoundedRectangle(cornerRadius: SuuviRadius.md).stroke(SuuviColor.border, lineWidth: 1))
        .shadow(color: .black.opacity(0.18), radius: 8, x: 0, y: 6)
        .rotationEffect(.degrees(WallRules.tilt(index)))
        .accessibilityElement(children: .combine)
    }
}
