import Foundation

/// Regras da Edicao de peca. Mesmas regras no Android (EditRules.kt); fixtures/edit.json valida as duas.
enum EditRules {
    static let maxTitle = 40
    static let maxNote = 140

    /// Nota opcional: tira espacos das pontas; vazia = nil.
    static func normalizeNote(_ raw: String) -> String? {
        let n = raw.trimmingCharacters(in: .whitespacesAndNewlines)
        return n.isEmpty ? nil : n
    }

    /// Titulo e lugar obrigatorios (sem contar espacos das pontas); titulo ate 40 caracteres; tag opcional.
    static func isValid(title: String, place: String) -> Bool {
        let t = title.trimmingCharacters(in: .whitespaces)
        let p = place.trimmingCharacters(in: .whitespaces)
        return !t.isEmpty && !p.isEmpty && t.count <= maxTitle
    }

    /// Tira espacos das pontas e '#' inicial; minusculo.
    static func normalizeTag(_ raw: String) -> String {
        var s = raw.trimmingCharacters(in: .whitespaces)
        if s.hasPrefix("#") { s.removeFirst() }
        return s.lowercased()
    }

    /// Check no campo so depois de salvar e com texto; campo opcional vazio mantem o numero (R2.8).
    static func showCheck(done: Bool, text: String) -> Bool {
        done && !text.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty
    }
}
