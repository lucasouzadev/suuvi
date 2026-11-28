import Foundation

struct SearchItem: Identifiable {
    let id: String
    let name: String
    let emoji: String
    let place: String
    let number: Int
    let tags: [String]
}

/// Regras da Busca. Mesmas regras no Android (SearchRules.kt); fixtures/search.json valida as duas.
enum SearchRules {
    /// Consulta (nome, lugar ou tag) E todas as tags selecionadas. Ordem original preservada.
    static func filter(_ items: [SearchItem], query: String, selected: Set<String>) -> [SearchItem] {
        let q = query.trimmingCharacters(in: .whitespaces).lowercased()
        return items.filter { item in
            let matchesQuery = q.isEmpty
                || item.name.lowercased().contains(q)
                || item.place.lowercased().contains(q)
                || item.tags.contains { $0.lowercased().contains(q) }
            return matchesQuery && selected.allSatisfy { item.tags.contains($0) }
        }
    }

    /// Tags unicas em ordem alfabetica (minusculo).
    static func allTags(_ items: [SearchItem]) -> [String] {
        Array(Set(items.flatMap(\.tags))).sorted { $0.lowercased() < $1.lowercased() }
    }

    static let chipRowCapacity = 30
    static let chipRowMax = 3

    /// Empacota rotulos em linhas: custo = tamanho + 4, capacidade 30, no maximo 3 por linha.
    static func chipRows(_ labels: [String]) -> [[String]] {
        var rows: [[String]] = []
        var used = 0
        for label in labels {
            let cost = label.count + 4
            if let last = rows.last, last.count < chipRowMax, used + cost <= chipRowCapacity {
                rows[rows.count - 1].append(label)
                used += cost
            } else {
                rows.append([label])
                used = cost
            }
        }
        return rows
    }
}

extension SampleData {
    static let searchItems: [SearchItem] = []
}
