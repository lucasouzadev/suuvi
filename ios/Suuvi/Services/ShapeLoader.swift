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
        /// Fotos do verso (4a, espelhada) e dos lados (2a esquerda, 3a direita) com o plano na malha (ViewerRules.backPlane/sidePlane).
        var back: Skin? = nil
        var left: Skin? = nil
        var right: Skin? = nil
    }

    /// Imagem + plano [origem xyz, u xyz, v xyz] da malha onde ela e aplicada.
    struct Skin { let image: CGImage; let plane: [Double] }

    static func mesh(relative: String?) -> PrismMesh? { solid(relative: relative)?.mesh }

    /// faces: todas as faces da peca (0 frente, 1 e 2 lados, 3 verso). Lados dao a profundidade (SolidRules.depth) e,
    /// com o verso, as texturas das outras paredes.
    static func solid(relative: String?, faces: [String] = [], smooth: Bool = true) -> Textured? {
        let sides = SolidRules.sideFaces(faces)
        guard let (cg, alpha) = pixels(relative: relative) else { return nil }
        guard let s = ShapeRules.shape(alpha: alpha, width: cg.width, height: cg.height) else { return nil }
        let ys = s.points.map(\.y)
        let depth = SolidRules.depth(frontHeight: (ys.max() ?? 0) - (ys.min() ?? 0), sides: sides.compactMap(sideBox)) ?? s.depth
        guard let mesh = smooth ? ShapeRules.solid(s.points, depth: depth) : ShapeRules.lowPoly(s.points, depth: depth)
        else { return nil }
        var t = Textured(mesh: mesh, image: cg, step: s.step, ox: s.ox, oy: s.oy, unit: ShapeRules.unit(smooth: smooth))
        let xs = mesh.vertices.map { Double($0.x) }, yv = mesh.vertices.map { Double($0.y) }, zs = mesh.vertices.map { Double($0.z) }
        guard let minX = xs.min(), let maxX = xs.max(), let minY = yv.min(), let maxY = yv.max(),
              let minZ = zs.min(), let maxZ = zs.max() else { return t }
        if let i = SolidRules.backIndex(count: faces.count), let (img, b) = cutout(faces[i]) {
            t.back = Skin(image: img, plane: ViewerRules.backPlane(box: b, bounds: [minX, minY, maxX, maxY], z: maxZ))
        }
        for (n, i) in SolidRules.sideIndices(count: faces.count).enumerated() {
            guard let (img, b) = cutout(faces[i]) else { continue }
            let skin = Skin(image: img, plane: ViewerRules.sidePlane(left: n == 0, box: b, yRange: [minY, maxY],
                                                                     x: n == 0 ? minX : maxX, zRange: [minZ, maxZ]))
            if n == 0 { t.left = skin } else { t.right = skin }
        }
        return t
    }

    /// Caixa [w,h] da silhueta de uma face lateral; nil = arquivo ausente ou foto sem recorte (toda opaca).
    private static func sideBox(_ relative: String) -> [Int]? {
        cutout(relative).map { [$0.box[2], $0.box[3]] }
    }

    /// Imagem e caixa alfa [x,y,w,h] de uma face; nil = arquivo ausente ou foto sem recorte (toda opaca).
    private static func cutout(_ relative: String) -> (image: CGImage, box: [Int])? {
        guard let (cg, alpha) = pixels(relative: relative),
              let b = CaptureRules.alphaBounds(alpha: alpha, width: cg.width, height: cg.height),
              b.w < cg.width || b.h < cg.height
        else { return nil }
        return (cg, [b.x, b.y, b.w, b.h])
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
