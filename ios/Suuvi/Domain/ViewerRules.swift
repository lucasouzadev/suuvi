import Foundation

/// Gestos do visualizador 3D. Mesmas regras no Android (ViewerRules.kt); fixtures/viewer.json valida as duas.
enum ViewerRules {
    static let maxPitch = 85.0
    static let minScale = 0.5
    static let maxScale = 4.0

    /// Arrastar: dx gira (yaw), dy inclina (pitch, limitado).
    static func drag(yaw: Double, pitch: Double, dx: Double, dy: Double) -> (yaw: Double, pitch: Double) {
        (yaw + dx * 0.5, min(maxPitch, max(-maxPitch, pitch - dy * 0.5)))
    }

    static func zoom(scale: Double, pinch: Double) -> Double { min(maxScale, max(minScale, scale * pinch)) }

    /// Matriz (a, b, c, d, tx, ty) que leva um pixel (u, v) da imagem a tela na face frontal (z = 0 da malha), com a mesma
    /// projecao do desenho: x' = a*u + c*v + tx; y' = b*u + d*v + ty. step/ox/oy: ShapeRules.Shape; unit: ShapeRules.unit(smooth:).
    static func frontAffine(yaw: Double, pitch: Double, scale: Double, width: Double, height: Double,
                            frame f: (cx: Double, cy: Double, cz: Double, r: Double), step: Int, ox: Int, oy: Int,
                            unit: Int = ShapeRules.scale) -> [Double] {
        let k = Double(unit) / Double(step)
        return planeAffine(yaw: yaw, pitch: pitch, scale: scale, width: width, height: height, frame: f,
                           plane: [-Double(unit * ox), -Double(unit * oy), 0, k, 0, 0, 0, k, 0])
    }

    /// Mesma matriz para um plano qualquer da malha: plane = [origem xyz, u xyz, v xyz]; pixel (px, py) = origem + u*px + v*py.
    static func planeAffine(yaw: Double, pitch: Double, scale: Double, width: Double, height: Double,
                            frame f: (cx: Double, cy: Double, cz: Double, r: Double), plane p: [Double]) -> [Double] {
        let ry = yaw * .pi / 180, rp = pitch * .pi / 180
        let cy = cos(ry), sy = sin(ry), cp = cos(rp), sp = sin(rp)
        let s = min(width, height) / (2 * f.r) * scale
        func lx(_ x: Double, _ y: Double, _ z: Double) -> Double { s * (x * cy + z * sy) }
        func ly(_ x: Double, _ y: Double, _ z: Double) -> Double { s * (y * cp + x * sy * sp - z * cy * sp) }
        let ox = p[0] - f.cx, oy = p[1] - f.cy, oz = p[2] - f.cz
        return [lx(p[3], p[4], p[5]), ly(p[3], p[4], p[5]), lx(p[6], p[7], p[8]), ly(p[6], p[7], p[8]),
                width / 2 + lx(ox, oy, oz), height / 2 + ly(ox, oy, oz)]
    }

    /// Plano do verso (foto 4) espelhado em x. box = caixa alfa [x,y,w,h] da foto; bounds = [minX,minY,maxX,maxY] da malha.
    static func backPlane(box b: [Int], bounds m: [Double], z: Double) -> [Double] {
        let sx = (m[2] - m[0]) / Double(b[2]), sy = (m[3] - m[1]) / Double(b[3])
        return [m[2] + Double(b[0]) * sx, m[1] - Double(b[1]) * sy, z, -sx, 0, 0, 0, sy, 0]
    }

    /// Parede lateral (fotos 2 e 3) projetada ao longo de x; na esquerda a direita da foto e a frente, na direita o contrario.
    static func sidePlane(left: Bool, box b: [Int], yRange: [Double], x: Double, zRange: [Double]) -> [Double] {
        let sz = (zRange[1] - zRange[0]) / Double(b[2]), sy = (yRange[1] - yRange[0]) / Double(b[3])
        let oy = yRange[0] - Double(b[1]) * sy
        return left ? [x, oy, zRange[1] + Double(b[0]) * sz, 0, 0, -sz, 0, sy, 0]
                    : [x, oy, zRange[0] - Double(b[0]) * sz, 0, 0, sz, 0, sy, 0]
    }

    /// Tampa de cima (top) ou de baixo: x ao longo da foto, z do fundo (alto da foto) para a frente; embaixo o contrario.
    static func topPlane(top: Bool, box b: [Int], xRange: [Double], y: Double, zRange: [Double]) -> [Double] {
        let sx = (xRange[1] - xRange[0]) / Double(b[2]), sz = (zRange[1] - zRange[0]) / Double(b[3])
        let ox = xRange[0] - Double(b[0]) * sx
        return top ? [ox, y, zRange[1] + Double(b[1]) * sz, sx, 0, 0, 0, 0, -sz]
                   : [ox, y, zRange[0] - Double(b[1]) * sz, sx, 0, 0, 0, 0, sz]
    }

    /// Regiao do triangulo para textura: tampa da frente, tampa do verso, parede esquerda/direita (normal x da malha),
    /// cima/baixo (normal y da malha, y cresce para baixo) ou lisa.
    static func region(tri: [Int], ring: Int, rings: Int, nx: Double, ny: Double = 0) -> String {
        if tri.allSatisfy({ $0 < ring }) { return "front" }
        if tri.allSatisfy({ $0 >= (rings - 1) * ring }) { return "back" }
        if nx <= -0.5 { return "left" }
        if nx >= 0.5 { return "right" }
        if ny <= -0.5 { return "top" }
        if ny >= 0.5 { return "bottom" }
        return "plain"
    }

    /// Enquadramento: centro (meio da caixa) e raio (meia diagonal) dos vertices; serve para qualquer malha.
    static func framing(_ m: PrismMesh) -> (cx: Double, cy: Double, cz: Double, r: Double) {
        guard let f = m.vertices.first else { return (0, 0, 0, 1) }
        var lo = (x: f.x, y: f.y, z: f.z), hi = lo
        for v in m.vertices {
            lo = (min(lo.x, v.x), min(lo.y, v.y), min(lo.z, v.z))
            hi = (max(hi.x, v.x), max(hi.y, v.y), max(hi.z, v.z))
        }
        let dx = Double(hi.x - lo.x), dy = Double(hi.y - lo.y), dz = Double(hi.z - lo.z)
        return (Double(lo.x + hi.x) / 2, Double(lo.y + hi.y) / 2, Double(lo.z + hi.z) / 2,
                max(1, (dx * dx + dy * dy + dz * dz).squareRoot() / 2))
    }
}

/// Forma de reserva (moeda) para pecas sem recorte: disco 64x64 -> contorno -> prisma.
enum SampleShape {
    static func coinMesh(smooth: Bool = true) -> PrismMesh {
        let n = 64, r = 26.0
        let contour = ContourRules.trace(width: n, height: n) { x, y in
            let dx = Double(x) + 0.5 - 32, dy = Double(y) + 0.5 - 32
            return dx * dx + dy * dy <= r * r
        }
        let pts = ContourRules.simplify(contour, eps: 1).map { IPoint(x: $0.x - 32, y: $0.y - 32) }
        let mesh = smooth ? ShapeRules.solid(pts, depth: 8) : ShapeRules.lowPoly(pts, depth: 8)
        return mesh ?? PrismMesh(vertices: [], triangles: [])
    }
}
