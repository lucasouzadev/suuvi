import Foundation

/// Moldura Polaroid calculada a partir do tamanho da foto (tudo em pixels inteiros).
struct PolaroidLayout: Equatable {
    let cropX: Int, cropY: Int, side: Int
    let cardW: Int, cardH: Int
    let margin: Int, bottom: Int, radius: Int
}

/// Regras dos formatos de peca. Mesmas regras no Android (FormatRules.kt); fixtures/format.json valida as duas.
enum FormatRules {
    static let cutout = "cutout"
    static let polaroid = "polaroid"
    static let all = [cutout, polaroid]

    /// Cor do papel da Polaroid (RGB, 0-255).
    static let paperRGB = (r: 247, g: 244, b: 236)

    /// Formato salvo no aparelho: so "polaroid" e "cutout" valem; vazio ou desconhecido = cutout.
    static func normalize(stored: String?) -> String { stored == polaroid ? polaroid : cutout }

    /// Layout da Polaroid para uma foto de `width` x `height`; nil se a foto for vazia.
    static func polaroid(width: Int, height: Int) -> PolaroidLayout? {
        guard width > 0, height > 0 else { return nil }
        let s = min(width, height)
        let margin = (s * 57 + 500) / 1000
        let bottom = (s * 297 + 500) / 1000
        let radius = (s * 20 + 500) / 1000
        return PolaroidLayout(cropX: (width - s) / 2, cropY: (height - s) / 2, side: s,
                              cardW: s + 2 * margin, cardH: s + margin + bottom,
                              margin: margin, bottom: bottom, radius: radius)
    }
}
