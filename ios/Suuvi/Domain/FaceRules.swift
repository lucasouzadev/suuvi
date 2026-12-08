import Foundation

/// Faces da peca: ate 4 imagens (recorte ou foto), relativas a pasta do app; a primeira e a capa.
/// Mesmas regras no Android (FaceRules.kt); fixtures/faces.json valida as duas.
enum FaceRules {
    static let max = 4
    private static let sep: Character = "|"

    static func encode(_ faces: [String]) -> String? { faces.isEmpty ? nil : faces.joined(separator: String(sep)) }

    static func decode(_ text: String?) -> [String] {
        (text ?? "").split(separator: sep, omittingEmptySubsequences: true).map(String.init)
    }

    /// Por foto: o recorte se houver, senao a propria foto.
    static func fromCapture(cutouts: [String?], photos: [String], max limit: Int = FaceRules.max) -> [String] {
        Array(photos.indices.map { i in (i < cutouts.count ? cutouts[i] : nil) ?? photos[i] }.prefix(limit))
    }

    static func cover(_ faces: [String]) -> String? { faces.first }

    /// max: faces que o tipo de objeto aceita (KindRules.maxFaces); padrao 4.
    static func add(_ faces: [String], path: String, max limit: Int = FaceRules.max) -> [String] {
        path.isEmpty || faces.count >= limit || faces.contains(path) ? faces : faces + [path]
    }

    static func remove(_ faces: [String], index: Int) -> [String] {
        faces.indices.contains(index) ? faces.enumerated().filter { $0.offset != index }.map(\.element) : faces
    }

    static func move(_ faces: [String], from: Int, to: Int) -> [String] {
        guard faces.indices.contains(from), faces.indices.contains(to) else { return faces }
        var l = faces
        l.insert(l.remove(at: from), at: to)
        return l
    }

    static func replace(_ faces: [String], index: Int, path: String) -> [String] {
        guard faces.indices.contains(index), !path.isEmpty else { return faces }
        var l = faces
        l[index] = path
        return l
    }

    /// Acoes do menu de uma face, em ordem: left, replace, remove, right (fixtures/faces.json "actions").
    static func actions(index: Int, count: Int) -> [String] {
        guard index >= 0, index < count else { return [] }
        var a: [String] = []
        if index > 0 { a.append("left") }
        a.append("replace")
        if count > 1 { a.append("remove") }
        if index < count - 1 { a.append("right") }
        return a
    }
}
