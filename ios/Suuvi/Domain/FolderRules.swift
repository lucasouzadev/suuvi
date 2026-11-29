import Foundation

struct FolderItem: Identifiable {
    let id: String
    let name: String
    let emoji: String
    let place: String
    let number: Int
    let lastUsedEpochDay: Int
    /// Imagem da peca mais recente da pasta (relativa a pasta do app); nil = so emoji.
    let thumbPath: String?

    init(id: String = UUID().uuidString, name: String, emoji: String, place: String, number: Int, lastUsedEpochDay: Int, thumbPath: String? = nil) {
        self.id = id
        self.name = name
        self.emoji = emoji
        self.place = place
        self.number = number
        self.lastUsedEpochDay = lastUsedEpochDay
        self.thumbPath = thumbPath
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

    /// Miniatura da pasta: imagem da peca mais recente (createdAt maior) que tenha imagem; nil se nenhuma.
    static func thumbnail(pieces: [(createdAt: Int, imagePath: String?)]) -> String? {
        pieces.filter { !($0.imagePath ?? "").isEmpty }.max { $0.createdAt < $1.createdAt }?.imagePath
    }
}

extension SampleData {
    /// Pastas: exemplos sobrepostos pelo que o usuario salvou (nome, lugar, dia base).
    /// Ultimo uso = maior entre o dia base e o dia das pecas salvas.
    static func folders(usedBy saved: [SavedPiece], stored: [SavedFolder] = []) -> [FolderItem] {
        sampleFolders.map { f in
            let s = stored.first { $0.id == f.id }
            let mine = saved.filter { $0.folderId == f.id }
            let days = mine.map { ShelfRules.todayEpochDay(now: $0.createdAt) }
            let thumb = FolderRules.thumbnail(pieces: mine.map { (createdAt: Int($0.createdAt.timeIntervalSince1970 * 1000), imagePath: $0.imagePath) })
            return FolderItem(id: f.id, name: s?.name ?? f.name, emoji: f.emoji, place: s?.place ?? f.place, number: f.number,
                              lastUsedEpochDay: FolderRules.lastUsed(base: s?.baseEpochDay ?? f.lastUsedEpochDay, pieceDays: days), thumbPath: thumb)
        }
    }

    static let sampleFolders: [FolderItem] = [
        FolderItem(id: "f1", name: "Minha coleção", emoji: "🪙", place: "", number: 0, lastUsedEpochDay: 0),
    ]
}
