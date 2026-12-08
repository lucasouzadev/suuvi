import SwiftUI
import SwiftData

/// Busca + filtro (apresentada como sheet nativo): campo, chips de tags e resultados em mosaico.
struct SearchView: View {
    @Environment(\.dismiss) private var dismiss
    @State private var query = ""
    @State private var selected: Set<String> = []

    @Query(sort: \SavedPiece.createdAt, order: .reverse) private var saved: [SavedPiece]
    /// Pecas salvas (mais novas primeiro) e depois os exemplos.
    private var items: [SearchItem] {
        saved.map { SearchItem(id: $0.id.uuidString, name: $0.title, emoji: $0.emoji, place: $0.place, number: $0.number, tags: $0.tag.map { [$0] } ?? []) }
    }
    private let heights: [CGFloat] = [160, 128, 144, 120]
    private var tags: [String] { SearchRules.allTags(items) }
    private var results: [SearchItem] { SearchRules.filter(items, query: query, selected: selected) }

    var body: some View {
        // Folha nativa: NavigationStack com titulo e fechar na barra; o campo de busca e o do app, dentro da folha
        // (a barra .searchable do sistema ficava por baixo do botao fechar e cortada).
        NavigationStack {
            ScrollView {
                VStack(spacing: SuuviSpace.s4) {
                    SearchField(text: $query)
                    VStack(spacing: SuuviSpace.s2) {
                        ForEach(Array(SearchRules.chipRows(tags).enumerated()), id: \.offset) { _, row in
                            HStack(spacing: SuuviSpace.s2) {
                                ForEach(row, id: \.self) { tag in
                                    TagChip(title: tag, selected: selected.contains(tag)) {
                                        if selected.contains(tag) { selected.remove(tag) } else { selected.insert(tag) }
                                    }
                                    .layoutPriority(Double(tag.count))
                                }
                            }
                        }
                    }
                    if results.isEmpty {
                        Text("search.empty")
                            .font(.system(size: 17, weight: .semibold))
                            .foregroundStyle(SuuviColor.textMuted)
                            .padding(.top, SuuviSpace.s8)
                    } else {
                        HStack(alignment: .top, spacing: SuuviSpace.s3) {
                            column(0)
                            column(1)
                        }
                    }
                }
                // Largura total: sem isto o fundo so cobria a largura do texto "Nenhuma peca encontrada".
                .frame(maxWidth: .infinity)
                .padding(.horizontal, SuuviSpace.s5)
                .padding(.top, SuuviSpace.s2)
                .padding(.bottom, SuuviSpace.s5)
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .background(SuuviColor.bg)
            .navigationTitle("search.title")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .topBarTrailing) { CloseButton(flat: true) { dismiss() } }
            }
        }
        .presentationDragIndicator(.visible)
        .presentationCornerRadius(32)
    }

    private func column(_ parity: Int) -> some View {
        VStack(spacing: SuuviSpace.s4) {
            ForEach(Array(results.enumerated()).filter { $0.offset % 2 == parity }, id: \.element.id) { pair in
                ResultCard(item: pair.element, height: heights[pair.offset % heights.count])
            }
        }
        .frame(maxWidth: .infinity)
    }
}
