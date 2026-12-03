import UIKit
import ImageIO

/// Le as imagens guardadas da peca e monta a malha 3D com SolidPlanner (tipo de objeto + faces).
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
        /// Fotos das outras faces por papel (back, left, right, top, bottom) com o plano na malha (SolidPlanner).
        var skins: [String: Skin] = [:]
    }

    /// Imagem + plano [origem xyz, u xyz, v xyz] da malha onde ela e aplicada.
    struct Skin { let image: CGImage; let plane: [Double] }

    static func mesh(relative: String?, kind: String? = nil) -> PrismMesh? { solid(relative: relative, kind: kind)?.mesh }

    /// faces: todas as faces da peca, na ordem de KindRules.roles(kind). kind nil = peca antiga (frente, lados, verso).
    /// nil = a frente nao vira solido (sem recorte num tipo que nao aceita a foto inteira, ou arquivo ausente).
    static func solid(relative: String?, faces: [String] = [], kind: String? = nil, smooth: Bool = true) -> Textured? {
        let list = faces.isEmpty ? [relative].compactMap { $0 } : faces
        guard let frontPath = relative ?? list.first, let (cg, alpha) = pixels(relative: frontPath) else { return nil }
        var images: [CGImage?] = [cg]
        var masks: [FaceMask?] = [FaceMask(alpha: alpha, width: cg.width, height: cg.height)]
        for path in list.dropFirst() {
            let p = pixels(relative: path)
            images.append(p?.0)
            masks.append(p.map { FaceMask(alpha: $0.1, width: $0.0.width, height: $0.0.height) })
        }
        guard let plan = SolidPlanner.plan(kind: kind, faces: masks, smooth: smooth) else { return nil }
        var t = Textured(mesh: plan.mesh, image: cg, step: plan.shape.step, ox: plan.shape.ox, oy: plan.shape.oy, unit: plan.unit)
        for p in plan.planes {
            guard p.face < images.count, let img = images[p.face] else { continue }
            t.skins[p.role] = Skin(image: img, plane: p.plane)
        }
        return t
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
