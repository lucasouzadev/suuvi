import Foundation

/// Regras do mural (parede 2,5D de memorias). Mesmas regras no Android (WallRules.kt); fixtures/wall.json valida as duas.
enum WallRules {
    static let columns = 2

    /// Coluna da peca de indice `index` na parede.
    static func col(_ index: Int) -> Int { index % columns }

    /// Linha da peca de indice `index` na parede.
    static func row(_ index: Int) -> Int { index / columns }

    /// Numero de linhas para `count` pecas.
    static func rows(_ count: Int) -> Int { (count + columns - 1) / columns }

    /// Inclinacao da peca: a mesma das pecas da Colecao.
    static func tilt(_ index: Int) -> Double { CollectionRules.tilt(index) }
}
