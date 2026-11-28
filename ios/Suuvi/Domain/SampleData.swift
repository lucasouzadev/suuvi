import Foundation

/// Linha da lista da Shelf (resumo de uma colecao).
struct ShelfItem: Identifiable {
    /// Id da pasta: a Shelf abre a colecao por ele (nao pelo nome).
    let folderId: String
    let name: String
    let emoji: String
    let place: String
    let tier: PieceTier
    let number: Int
    let status: SouvenirStatus
    var id: String { folderId }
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
    /// Linhas da Shelf a partir das pastas (mesmo id usado para abrir a colecao).
    static func shelfItems(_ folders: [FolderItem]) -> [ShelfItem] {
        folders.map { ShelfItem(folderId: $0.id, name: $0.name, emoji: $0.emoji, place: $0.place, tier: .coin, number: $0.number, status: .draft) }
    }
    static let received: [ShelfItem] = []
    static let dailyPicks: [DailyPick] = []
}
