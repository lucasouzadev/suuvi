import SwiftUI

/// Modo Carrossel da Colecao: uma peca grande no centro, vizinhas menores nas bordas, giro ao deslizar,
/// titulo com fade e linha de progresso. Escala, opacidade e giro vem de CarouselRules (mesmas no Android).
/// Toque na central abre a peca; toque numa vizinha leva ate ela; `menu` e o menu de segurar (editar/apagar).
struct PieceCarousel<Menu: View>: View {
    let pieces: [PieceItem]
    private let onPiece: (PieceItem) -> Void
    private let onAdd: () -> Void
    private let menu: (PieceItem) -> Menu
    @State private var current: String?

    init(pieces: [PieceItem], onPiece: @escaping (PieceItem) -> Void, onAdd: @escaping () -> Void,
         @ViewBuilder menu: @escaping (PieceItem) -> Menu) {
        self.pieces = pieces
        self.onPiece = onPiece
        self.onAdd = onAdd
        self.menu = menu
    }

    private var index: Int { pieces.firstIndex { $0.id == current } ?? 0 }

    var body: some View {
        if pieces.isEmpty {
            EmptySlot(tilt: 0, action: onAdd).padding(.horizontal, SuuviSpace.s9).frame(maxHeight: .infinity)
        } else {
            VStack(spacing: SuuviSpace.s4) {
                Text(pieces[min(index, pieces.count - 1)].title)
                    .id(pieces[min(index, pieces.count - 1)].id)
                    .transition(.opacity)
                    .font(.system(size: 17, weight: .semibold))
                    .foregroundStyle(SuuviColor.text)
                    .lineLimit(1)
                    .frame(maxWidth: .infinity)
                GeometryReader { geo in
                    let page = geo.size.width - SuuviSpace.s9 * 2
                    ScrollView(.horizontal, showsIndicators: false) {
                        LazyHStack(spacing: 0) {
                            ForEach(pieces) { piece in
                                item(piece)
                                    .frame(width: page, height: geo.size.height)
                                    .scrollTransition(axis: .horizontal) { content, phase in
                                        content
                                            .scaleEffect(CarouselRules.scale(distance: phase.value))
                                            .opacity(CarouselRules.opacity(distance: phase.value))
                                            .rotation3DEffect(.degrees(-CarouselRules.yaw(offset: phase.value)), axis: (x: 0, y: 1, z: 0))
                                    }
                                    .id(piece.id)
                            }
                        }
                        .scrollTargetLayout()
                    }
                    .contentMargins(.horizontal, SuuviSpace.s9, for: .scrollContent)
                    .scrollTargetBehavior(.viewAligned)
                    .scrollPosition(id: $current)
                }
                CarouselProgress(fraction: CarouselRules.progress(index: index, count: pieces.count))
            }
            .animation(.easeInOut(duration: 0.2), value: current)
            .onChange(of: current) { old, _ in if old != nil { Haptics.play(.select) } }
            .onAppear { if current == nil { current = pieces.first?.id } }
        }
    }

    private func item(_ piece: PieceItem) -> some View {
        Group {
            if let path = piece.imagePath, let ui = Thumbs.image(relative: path) {
                Image(uiImage: ui).resizable().scaledToFit().padding(SuuviSpace.s3)
            } else {
                EmojiView(glyph: piece.emoji, size: SuuviSpace.s9 + SuuviSpace.s7)
            }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .contentShape(Rectangle())
        .onTapGesture {
            if piece.id == current { Haptics.play(.tap); onPiece(piece) }
            else { withAnimation { current = piece.id } }
        }
        .contextMenu { if piece.saved { menu(piece) } }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(piece.title)
        .accessibilityAddTraits(.isButton)
    }
}

/// Linha fina de progresso com um marcador que acompanha a peca central.
private struct CarouselProgress: View {
    let fraction: Double
    var body: some View {
        GeometryReader { geo in
            let mark = SuuviSpace.s7
            ZStack(alignment: .leading) {
                Capsule().fill(SuuviColor.border).frame(height: 2)
                Capsule().fill(SuuviColor.text).frame(width: mark, height: 2)
                    .offset(x: fraction * (geo.size.width - mark))
                    .animation(.easeInOut(duration: 0.2), value: fraction)
            }
            .frame(maxHeight: .infinity)
        }
        .frame(height: SuuviSpace.s4)
        .accessibilityHidden(true)
    }
}
