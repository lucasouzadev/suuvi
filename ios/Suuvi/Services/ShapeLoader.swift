import UIKit
import ImageIO

/// Le a imagem guardada da peca e monta a malha 3D com ShapeRules. nil = sem recorte (foto opaca, arquivo ausente).
enum ShapeLoader {
    static let maxSide = 512

    /// Malha + a propria imagem (textura da face frontal) e o mapeamento imagem -> malha (ShapeRules.Shape).
    struct Textured {
        let mesh: PrismMesh
        let image: CGImage
        let step: Int
        let ox: Int
        let oy: Int
        /// Unidades da malha por celula (ShapeRules.unit): 16 suave, 1 low-poly.
        let unit: Int
    }

    static func mesh(relative: String?) -> PrismMesh? { solid(relative: relative)?.mesh }

    /// sides: faces laterais (SolidRules.sideFaces); a silhueta delas da a profundidade (SolidRules.depth).
    static func solid(relative: String?, sides: [String] = [], smooth: Bool = true) -> Textured? {
        guard let (cg, alpha) = pixels(relative: relative) else { return nil }
        guard let s = ShapeRules.shape(alpha: alpha, width: cg.width, height: cg.height) else { return nil }
        let ys = s.points.map(\.y)
        let depth = SolidRules.depth(frontHeight: (ys.max() ?? 0) - (ys.min() ?? 0), sides: sides.compactMap(sideBox)) ?? s.depth
        guard let mesh = smooth ? ShapeRules.solid(s.points, depth: depth) : ShapeRules.lowPoly(s.points, depth: depth)
        else { return nil }
        return Textured(mesh: mesh, image: cg, step: s.step, ox: s.ox, oy: s.oy, unit: ShapeRules.unit(smooth: smooth))
    }

    /// Caixa [w,h] da silhueta de uma face lateral; nil = arquivo ausente ou foto sem recorte (toda opaca).
    private static func sideBox(_ relative: String) -> [Int]? {
        guard let (cg, alpha) = pixels(relative: relative),
              let b = CaptureRules.alphaBounds(alpha: alpha, width: cg.width, height: cg.height),
              b.w < cg.width || b.h < cg.height
        else { return nil }
        return [b.w, b.h]
    }

    /// Imagem reduzida (lado maximo maxSide) e o alfa de cada pixel.
    private static func pixels(relative: String?) -> (CGImage, [UInt8])? {
        guard let rel = relative,
              let src = CGImageSourceCreateWithURL(ImageStore.url(relative: rel) as CFURL, nil),
              let cg = CGImageSourceCreateThumbnailAtIndex(src, 0, [
                kCGImageSourceCreateThumbnailFromImageAlways: true,
                kCGImageSourceCreateThumbnailWithTransform: true,
                kCGImageSourceThumbnailMaxPixelSize: maxSide,
              ] as CFDictionary)
        else { return nil }
        let w = cg.width, h = cg.height
        var rgba = [UInt8](repeating: 0, count: w * h * 4)
        let drawn: Bool = rgba.withUnsafeMutableBytes { buf in
            guard let ctx = CGContext(data: buf.baseAddress, width: w, height: h, bitsPerComponent: 8, bytesPerRow: w * 4,
                                      space: CGColorSpaceCreateDeviceRGB(), bitmapInfo: CGImageAlphaInfo.premultipliedLast.rawValue)
            else { return false }
            ctx.draw(cg, in: CGRect(x: 0, y: 0, width: w, height: h))
            return true
        }
        guard drawn else { return nil }
        return (cg, (0..<(w * h)).map { rgba[$0 * 4 + 3] })
    }
}
