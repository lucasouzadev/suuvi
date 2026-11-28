import Foundation

/// Solido a partir das faces (spec R1.3-R1.5). Ordem: 0 frente, 1 e 2 lados, 3 verso.
/// Mesmas regras no Android (SolidRules.kt); fixtures/solid.json valida as duas.
enum SolidRules {
    /// Indices das faces laterais disponiveis para uma contagem de faces.
    static func sideIndices(count: Int) -> [Int] {
        (count >= 2 ? [1] : []) + (count >= 3 ? [2] : [])
    }

    /// Caminhos das faces laterais da peca (na ordem de sideIndices).
    static func sideFaces(_ faces: [String]) -> [String] { sideIndices(count: faces.count).map { faces[$0] } }

    /// Indice da face do verso (4a foto), se houver.
    static func backIndex(count: Int) -> Int? { count >= 4 ? 3 : nil }

    /// Profundidade em unidades da malha a partir da silhueta lateral: cada lado [w,h] em pixels da silhueta:
    /// d = round(w*frontHeight/h) com meio para cima (minimo 1); resultado = media arredondada.
    /// Lado com w<=0 ou h<=0 e ignorado; sem lado valido = nil (usa a espessura padrao do contorno).
    static func depth(frontHeight: Int, sides: [[Int]]) -> Int? {
        let ds = sides.compactMap { s -> Int? in
            guard s.count >= 2, s[0] > 0, s[1] > 0 else { return nil }
            return max(1, (2 * s[0] * frontHeight + s[1]) / (2 * s[1]))
        }
        guard !ds.isEmpty else { return nil }
        let n = ds.count
        return max(1, (2 * ds.reduce(0, +) + n) / (2 * n))
    }
}
