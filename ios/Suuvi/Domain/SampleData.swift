import Foundation

/// Linha da lista da Shelf (resumo de uma colecao).
struct ShelfItem: Identifiable {
    let id = UUID()
    let name: String
    let emoji: String
    let place: String
    let tier: PieceTier
    let number: Int
    let status: SouvenirStatus
}

struct DailyPick {
    let emoji: String
    let title: String
    let note: String
    let epochDay: Int
    let place: String
}

extension DailyPick {
    /// Peca salva como candidata do dia: a nota (se nao houver, vazia) e o dia em que foi criada.
    init(piece p: SavedPiece) {
        self.init(emoji: p.emoji, title: p.title, note: p.note ?? "", epochDay: ShelfRules.todayEpochDay(now: p.createdAt), place: p.place)
    }
}

/// Dados de exemplo ate a Shelf ler do banco local.
enum SampleData {
    static let collection: [ShelfItem] = [
        ShelfItem(name: "Minha coleção", emoji: "🪙", place: "", tier: .coin, number: 0, status: .draft),
    ]
    static let received: [ShelfItem] = []
    static let dailyPicks: [DailyPick] = []
}
