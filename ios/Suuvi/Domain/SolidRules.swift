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

/// Alfa de uma face (0...255 por pixel, em linhas) e o tamanho da imagem.
struct FaceMask { let alpha: [UInt8]; let width: Int; let height: Int }

/// Plano do solido de uma peca: malha, forma da frente (mapeamento da textura) e, por papel (back, left, right, top, bottom),
/// a face que vira textura e o plano dela na malha ([origem xyz, u xyz, v xyz]).
struct SolidPlan {
    let mesh: PrismMesh
    let shape: ShapeRules.Shape
    let unit: Int
    let planes: [(role: String, face: Int, plane: [Double])]
    var back: GeneratedBack? = nil
}

/// Verso gerado (o tipo so tem a frente): icone (KindRules.backMark), tamanho da imagem e o plano dela no verso da malha.
struct GeneratedBack { let mark: String; let width: Int; let height: Int; let plane: [Double] }

enum SolidPlanner {
    /// Caixa [x,y,w,h] do que esta recortado na face; foto toda opaca so vale se o tipo aceita a foto inteira.
    static func box(_ mask: FaceMask?, fullFrame: Bool) -> [Int]? {
        guard let m = mask, let b = CaptureRules.alphaBounds(alpha: m.alpha, width: m.width, height: m.height) else { return nil }
        if b.w >= m.width, b.h >= m.height, !fullFrame { return nil }
        return [b.x, b.y, b.w, b.h]
    }

    /// Solido de uma peca a partir das faces (na ordem de KindRules.roles). nil = a frente nao tem recorte e o tipo
    /// nao aceita a foto inteira, ou o contorno nao fecha. Mesmas regras no Android (SolidPlanner em SolidRules.kt).
    static func plan(kind: String?, faces: [FaceMask?], smooth: Bool) -> SolidPlan? {
        guard let first = faces.first, let front = first else { return nil }
        let full = KindRules.acceptsFullFrame(kind)
        guard let fb = CaptureRules.alphaBounds(alpha: front.alpha, width: front.width, height: front.height) else { return nil }
        let opaque = fb.w >= front.width && fb.h >= front.height
        guard let s = ShapeRules.shape(alpha: front.alpha, width: front.width, height: front.height)
                ?? (opaque && full ? ShapeRules.frame(width: front.width, height: front.height) : nil) else { return nil }
        let ys = s.points.map(\.y)
        let frontHeight = (ys.max() ?? 0) - (ys.min() ?? 0)
        let sides = KindRules.depthSides(kind, count: faces.count).compactMap { box(faces[$0], fullFrame: false) }.map { [$0[2], $0[3]] }
        let depth = SolidRules.depth(frontHeight: frontHeight, sides: sides) ?? s.depth
        guard let mesh = KindRules.solid(kind, points: s.points, gridDepth: depth, smooth: smooth), !mesh.vertices.isEmpty else { return nil }
        let v = mesh.vertices
        let minX = Double(v.map(\.x).min()!), maxX = Double(v.map(\.x).max()!)
        let minY = Double(v.map(\.y).min()!), maxY = Double(v.map(\.y).max()!)
        let minZ = Double(v.map(\.z).min()!), maxZ = Double(v.map(\.z).max()!)
        var planes: [(role: String, face: Int, plane: [Double])] = []
        for (i, role) in KindRules.roles(kind).enumerated() where i > 0 && i < faces.count {
            guard let b = box(faces[i], fullFrame: full) else { continue }
            let plane: [Double]?
            switch role {
            case KindRules.back: plane = ViewerRules.backPlane(box: b, bounds: [minX, minY, maxX, maxY], z: maxZ)
            case KindRules.left: plane = ViewerRules.sidePlane(left: true, box: b, yRange: [minY, maxY], x: minX, zRange: [minZ, maxZ])
            case KindRules.right: plane = ViewerRules.sidePlane(left: false, box: b, yRange: [minY, maxY], x: maxX, zRange: [minZ, maxZ])
            case KindRules.top: plane = ViewerRules.topPlane(top: true, box: b, xRange: [minX, maxX], y: minY, zRange: [minZ, maxZ])
            case KindRules.bottom: plane = ViewerRules.topPlane(top: false, box: b, xRange: [minX, maxX], y: maxY, zRange: [minZ, maxZ])
            default: plane = nil
            }
            if let p = plane { planes.append((role, i, p)) }
        }
        var back: GeneratedBack? = nil
        if let mark = KindRules.backMark(kind), !planes.contains(where: { $0.role == KindRules.back }) {
            let size = KindRules.backSize(dx: Int(maxX - minX), dy: Int(maxY - minY))
            back = GeneratedBack(mark: mark, width: size[0], height: size[1],
                                 plane: ViewerRules.backPlane(box: [0, 0, size[0], size[1]], bounds: [minX, minY, maxX, maxY], z: maxZ))
        }
        return SolidPlan(mesh: mesh, shape: s, unit: ShapeRules.unit(smooth: smooth), planes: planes, back: back)
    }
}
