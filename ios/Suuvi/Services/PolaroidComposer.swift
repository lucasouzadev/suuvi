import UIKit

enum PolaroidError: Error { case decode, empty }

/// Compoe a Polaroid: cartao de papel com cantos arredondados, foto quadrada centrada e margem inferior larga.
/// Devolve um PNG com fundo transparente, que o resto do app trata como qualquer recorte.
/// As medidas vem de FormatRules.polaroid (mesmas no Android).
enum PolaroidComposer {
    static func compose(photo: URL, to out: URL) throws {
        guard let cg = UIImage(contentsOfFile: photo.path)?.cgImage else { throw PolaroidError.decode }
        guard let l = FormatRules.polaroid(width: cg.width, height: cg.height) else { throw PolaroidError.empty }
        guard let crop = cg.cropping(to: CGRect(x: l.cropX, y: l.cropY, width: l.side, height: l.side)) else { throw PolaroidError.decode }
        let size = CGSize(width: l.cardW, height: l.cardH)
        let format = UIGraphicsImageRendererFormat()
        format.scale = 1
        format.opaque = false
        let paper = FormatRules.paperRGB
        let png = UIGraphicsImageRenderer(size: size, format: format).pngData { _ in
            UIColor(red: CGFloat(paper.r) / 255, green: CGFloat(paper.g) / 255, blue: CGFloat(paper.b) / 255, alpha: 1).setFill()
            UIBezierPath(roundedRect: CGRect(origin: .zero, size: size), cornerRadius: CGFloat(l.radius)).fill()
            UIImage(cgImage: crop).draw(in: CGRect(x: l.margin, y: l.margin, width: l.side, height: l.side))
        }
        try png.write(to: out, options: .atomic)
    }
}
