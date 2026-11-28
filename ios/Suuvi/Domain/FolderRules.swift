import Foundation

struct FolderItem: Identifiable {
    let id: String
    let name: String
    let emoji: String
    let place: String
    let number: Int
    let lastUsedEpochDay: Int

    init(id: String = UUID().uuidString, name: String, emoji: String, place: String, number: Int, lastUsedEpochDay: Int) {
        self.id = id
        self.name = name
        self.emoji = emoji
        self.place = place
        self.number = number
        self.lastUsedEpochDay = lastUsedEpochDay
    }
}

/// Regras da tela Pastas. Mesmas regras no Android (FolderRules.kt); fixtures/folders.json valida as duas.
enum FolderRules {
    /// Mais usada recentemente primeiro; empate por nome (minusculo, alfabetico).
    static func ordered(_ items: [FolderItem]) -> [FolderItem] {
        items.sorted {
            if $0.lastUsedEpochDay != $1.lastUsedEpochDay { return $0.lastUsedEpochDay > $1.lastUsedEpochDay }
            return $0.name.lowercased() < $1.name.lowercased()
        }
    }
}

extension FolderRules {
    /// Dia de ultimo uso efetivo: o maior entre o dia base da pasta e o dia da peca salva mais recente.
    static func lastUsed(base: Int, pieceDays: [Int]) -> Int { max(base, pieceDays.max() ?? base) }
}

extension SampleData {
    /// Pastas: exemplos sobrepostos pelo que o usuario salvou (nome, lugar, dia base).
    /// Ultimo uso = maior entre o dia base e o dia das pecas salvas.
    static func folders(usedBy saved: [SavedPiece], stored: [SavedFolder] = []) -> [FolderItem] {
        sampleFolders.map { f in
            let s = stored.first { $0.id == f.id }
            let days = saved.filter { $0.folderId == f.id }.map { ShelfRules.todayEpochDay(now: $0.createdAt) }
            return FolderItem(id: f.id, name: s?.name ?? f.name, emoji: f.emoji, place: s?.place ?? f.place, number: f.number,
                              lastUsedEpochDay: FolderRules.lastUsed(base: s?.baseEpochDay ?? f.lastUsedEpochDay, pieceDays: days))
        }
    }

    static let sampleFolders: [FolderItem] = [
        FolderItem(id: "f1", name: "Minha coleção", emoji: "🪙", place: "", number: 0, lastUsedEpochDay: 0),
    ]
}
