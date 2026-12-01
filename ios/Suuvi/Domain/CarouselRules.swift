import Foundation

/// Regras do modo Carrossel da Colecao. Mesmas regras no Android (CarouselRules.kt); fixtures/carousel.json valida as duas.
enum CarouselRules {
    private static let maxDistance = 2.0

    /// Escala da peca pela distancia (em paginas) ate a central: 1 no centro, 0,45 no minimo.
    static func scale(distance: Double) -> Double { max(0.45, 1.0 - 0.35 * min(abs(distance), maxDistance)) }

    /// Opacidade da peca pela distancia ate a central: 1 no centro, 0,4 no minimo.
    static func opacity(distance: Double) -> Double { max(0.4, 1.0 - 0.3 * min(abs(distance), maxDistance)) }

    /// Giro em graus pelo deslocamento com sinal (negativo = a esquerda): offset*50 entre -90 e 90.
    static func yaw(offset: Double) -> Double { min(90.0, max(-90.0, offset * 50.0)) }

    /// Posicao da peca central na linha de progresso, de 0 a 1; 0 com uma peca ou nenhuma.
    static func progress(index: Int, count: Int) -> Double {
        count <= 1 ? 0.0 : min(1.0, max(0.0, Double(index) / Double(count - 1)))
    }

    /// Modo salvo no aparelho: so "carousel" liga o carrossel; o resto e a grade.
    static func viewMode(stored: String?) -> String { stored == "carousel" ? "carousel" : "grid" }
}
