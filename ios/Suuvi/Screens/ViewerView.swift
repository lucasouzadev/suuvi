import SwiftUI

/// Visualizador 3D da peca: a malha e projetada e sombreada em Canvas; arrastar gira, pinca da zoom.
struct ViewerView: View {
    @Environment(\.dismiss) private var dismiss
    let title: String
    let image: String?
    /// Todas as faces da peca, na ordem de KindRules.roles(kind): profundidade e texturas das outras paredes.
    let faces: [String]
    /// Tipo de objeto (KindRules); nil = peca antiga.
    let kind: String?
    /// Embutido (Captura): so o canvas 3D, sem cabecalho nem dica.
    var embedded = false
    /// Suave (Chaikin + bevel) ou low-poly (facetado); a escolha fica guardada.
    @State private var smooth: Bool
    @State private var model: Model?
    @State private var yaw = -30.0
    @State private var pitch = 20.0
    @State private var scale = 1.0
    @State private var lastDrag = CGSize.zero
    @State private var baseScale = 1.0

    /// Malha da peca + enquadramento; fica pronta depois de ler a imagem (fora do corpo da view).
    private struct Model: @unchecked Sendable {
        let mesh: PrismMesh
        let frame: (cx: Double, cy: Double, cz: Double, r: Double)
        /// Foto do recorte na frente e, se houver, verso e lados (nil = cor lisa, ex.: a moeda de reserva).
        let texture: ShapeLoader.Textured?
        /// Aneis de vertices da malha: 4 suave (bevel), 2 low-poly.
        let rings: Int
        /// A peca tem foto, mas ela nao virou solido: mostra o aviso em vez de uma moeda que nao e a peca.
        var failed = false
    }

    init(title: String, image: String? = nil, faces: [String] = [], kind: String? = nil, startLow: Bool = false, embedded: Bool = false) {
        self.title = title
        self.image = image
        self.faces = faces
        self.kind = kind
        self.embedded = embedded
        let saved = UserDefaults.standard.object(forKey: "viewerSmooth") as? Bool ?? true
        _smooth = State(initialValue: startLow ? false : saved)   // startLow: so o CI
    }

    var body: some View {
        VStack(spacing: SuuviSpace.s4) {
            if !embedded { ZStack {
                Text(title).font(.system(size: 17, weight: .semibold)).foregroundStyle(SuuviColor.text)
                HStack {
                    IconButton(icon: "ic_chevron_left", label: "a11y.back") { dismiss() }
                    Spacer()
                    IconButton(icon: smooth ? "ic_box" : "ic_circle", label: smooth ? "viewer.lowpoly" : "viewer.smooth") {
                        smooth.toggle()
                        UserDefaults.standard.set(smooth, forKey: "viewerSmooth")
                    }
                }
            }
            .frame(height: 52) }
            // Valores lidos aqui, no corpo: assim o SwiftUI redesenha quando o modelo fica pronto (R2.1).
            Canvas { [model, yaw, pitch, scale] ctx, size in draw(&ctx, size, model, yaw, pitch, scale) }
                .frame(maxWidth: .infinity, maxHeight: .infinity)
                .overlay {
                    if model?.failed == true {
                        Text("viewer.failed").font(.system(size: 15)).foregroundStyle(SuuviColor.textMuted)
                            .multilineTextAlignment(.center).padding(SuuviSpace.s5)
                    }
                }
                .background(RoundedRectangle(cornerRadius: SuuviRadius.md).fill(SuuviColor.canvas))
                .gesture(
                    DragGesture()
                        .onChanged { v in
                            let r = ViewerRules.drag(yaw: yaw, pitch: pitch,
                                                     dx: Double(v.translation.width - lastDrag.width),
                                                     dy: Double(v.translation.height - lastDrag.height))
                            yaw = r.yaw; pitch = r.pitch; lastDrag = v.translation
                        }
                        .onEnded { _ in lastDrag = .zero }
                )
                .gesture(
                    MagnifyGesture()
                        .onChanged { scale = ViewerRules.zoom(scale: baseScale, pinch: Double($0.magnification)) }
                        .onEnded { _ in baseScale = scale }
                )
            if !embedded { Text("viewer.hint").font(.system(size: 15)).foregroundStyle(SuuviColor.textMuted) }
        }
        .padding(.horizontal, embedded ? 0 : SuuviSpace.s5)
        .padding(.bottom, embedded ? 0 : SuuviSpace.s4)
        .background(embedded ? Color.clear : SuuviColor.bg)
        .navigationBarBackButtonHidden(true)
        .task(id: "\(smooth)|\(kind ?? "")|\(image ?? "")|\(faces.joined(separator: "|"))") {
            // Recarrega quando a imagem, o tipo ou o modo mudam; a malha e montada fora da thread da interface.
            let smooth = smooth, image = image, faces = faces, kind = kind
            model = await Task.detached(priority: .userInitiated) { ViewerView.load(image: image, faces: faces, kind: kind, smooth: smooth) }.value
        }
    }

    /// Solido da peca pelo tipo. Peca so com emoji (sem foto) mostra a moeda de exemplo; com foto que nao virou solido,
    /// nada de moeda: fica o aviso (a moeda parecia a peca e escondia a falha).
    private static func load(image: String?, faces: [String], kind: String?, smooth: Bool) -> Model {
        let rings = smooth ? 4 : 2
        let solid = ShapeLoader.solid(relative: image, faces: faces, kind: kind, smooth: smooth)
        let hasPhoto = image != nil || !faces.isEmpty
        if solid == nil && hasPhoto {
            let empty = PrismMesh(vertices: [], triangles: [])
            return Model(mesh: empty, frame: (0, 0, 0, 1), texture: nil, rings: rings, failed: true)
        }
        let mesh = solid?.mesh ?? SampleShape.coinMesh(smooth: smooth)
        let textured = solid.flatMap { MeshRules.frontCap($0.mesh, rings: rings).isEmpty ? nil : $0 }
        return Model(mesh: mesh, frame: ViewerRules.framing(mesh), texture: textured, rings: rings)
    }

    /// Cor opaca (fundo -> acento): sem transparencia nao aparecem fios entre faces vizinhas.
    private func shade(_ light: Double) -> Color {
        func rgb(_ c: Color) -> (Double, Double, Double) {
            var r: CGFloat = 0, g: CGFloat = 0, b: CGFloat = 0, a: CGFloat = 0
            UIColor(c).getRed(&r, green: &g, blue: &b, alpha: &a)
            return (Double(r), Double(g), Double(b))
        }
        let bg = rgb(SuuviColor.canvas), fg = rgb(SuuviColor.accent)
        return Color(red: bg.0 + (fg.0 - bg.0) * light, green: bg.1 + (fg.1 - bg.1) * light, blue: bg.2 + (fg.2 - bg.2) * light)
    }

    /// Foto de cada regiao (frente usa o plano de frontAffine; o plano dela fica vazio).
    private func skin(_ region: String, _ tex: ShapeLoader.Textured) -> ShapeLoader.Skin? {
        switch region {
        case "front": return ShapeLoader.Skin(image: tex.image, plane: [])
        default: return tex.skins[region]
        }
    }

    private func draw(_ ctx: inout GraphicsContext, _ size: CGSize, _ model: Model?, _ yaw: Double, _ pitch: Double, _ scale: Double) {
        guard let model else { return }
        let mesh = model.mesh, f = model.frame, f0 = model.frame
        let ry = yaw * .pi / 180, rp = pitch * .pi / 180
        let cy = cos(ry), sy = sin(ry), cp = cos(rp), sp = sin(rp)
        let pts: [(x: Double, y: Double, z: Double)] = mesh.vertices.map { v in
            let x = Double(v.x) - f.cx, y = Double(v.y) - f.cy, z = Double(v.z) - f.cz
            let x1 = x * cy + z * sy, z1 = -x * sy + z * cy
            return (x1, y * cp - z1 * sp, y * sp + z1 * cp)
        }
        let s = Double(min(size.width, size.height)) / (2 * f.r) * scale
        let mid = CGPoint(x: size.width / 2, y: size.height / 2)
        struct Face { let tri: [Int]; let depth: Double; let light: Double; var region: String? = nil }
        var faces: [Face] = []
        // Regioes com foto (frente, verso, lados): os triangulos de cada uma viram um unico desenho recortado.
        let ring = mesh.vertices.count / model.rings
        var paths: [String: (path: Path, count: Int, depth: Double, light: Double)] = [:]
        for t in mesh.triangles {
            let a = pts[t[0]], b = pts[t[1]], c = pts[t[2]]
            var nx = (b.y - a.y) * (c.z - a.z) - (b.z - a.z) * (c.y - a.y)
            var ny = (b.z - a.z) * (c.x - a.x) - (b.x - a.x) * (c.z - a.z)
            var nz = (b.x - a.x) * (c.y - a.y) - (b.y - a.y) * (c.x - a.x)
            let len = (nx * nx + ny * ny + nz * nz).squareRoot()
            if len == 0 { continue }
            nx /= len; ny /= len; nz /= len
            let gx = (a.x + b.x + c.x) / 3, gy = (a.y + b.y + c.y) / 3, gz = (a.z + b.z + c.z) / 3
            if nx * gx + ny * gy + nz * gz < 0 { nx = -nx; ny = -ny; nz = -nz }  // normal para fora
            if nz >= 0 { continue }                                              // camera em -z: so faces voltadas para ela
            let light = 0.55 + 0.45 * max(0, -nz)
            let depth = (a.z + b.z + c.z) / 3
            if let tex = model.texture {
                let mx = nx * cy - (-ny * sp + nz * cp) * sy                       // normal x de volta ao espaco da malha
                let my = ny * cp + nz * sp                                         // normal y de volta ao espaco da malha
                let r = ViewerRules.region(tri: t, ring: ring, rings: model.rings, nx: mx, ny: my)
                if skin(r, tex) != nil {
                    var e = paths[r] ?? (Path(), 0, 0, 0)
                    for (i, idx) in t.enumerated() {
                        let p = CGPoint(x: mid.x + pts[idx].x * s, y: mid.y + pts[idx].y * s)
                        if i == 0 { e.path.move(to: p) } else { e.path.addLine(to: p) }
                    }
                    e.path.closeSubpath()
                    e.count += 1; e.depth += depth; e.light = light
                    paths[r] = e
                    continue
                }
            }
            faces.append(Face(tri: t, depth: depth, light: light))
        }
        for (r, e) in paths { faces.append(Face(tri: [], depth: e.depth / Double(e.count), light: e.light, region: r)) }
        for f in faces.sorted(by: { $0.depth > $1.depth }) {
            if let r = f.region, let tex = model.texture, let sk = skin(r, tex), let area = paths[r]?.path {
                ctx.fill(area, with: .color(shade(f.light)))
                let w = Double(size.width), h = Double(size.height)
                let m = r == "front"
                    ? ViewerRules.frontAffine(yaw: yaw, pitch: pitch, scale: scale, width: w, height: h,
                                              frame: f0, step: tex.step, ox: tex.ox, oy: tex.oy, unit: tex.unit)
                    : ViewerRules.planeAffine(yaw: yaw, pitch: pitch, scale: scale, width: w, height: h, frame: f0, plane: sk.plane)
                ctx.drawLayer { layer in
                    layer.clip(to: area)
                    layer.concatenate(CGAffineTransform(a: m[0], b: m[1], c: m[2], d: m[3], tx: m[4], ty: m[5]))
                    layer.draw(Image(decorative: sk.image, scale: 1), in: CGRect(x: 0, y: 0, width: sk.image.width, height: sk.image.height))
                }
                ctx.fill(area, with: .color(.black.opacity((1 - f.light) * 0.6)))   // sombra suave quando inclinada
                continue
            }
            var path = Path()
            for (i, idx) in f.tri.enumerated() {
                let p = CGPoint(x: mid.x + pts[idx].x * s, y: mid.y + pts[idx].y * s)
                if i == 0 { path.move(to: p) } else { path.addLine(to: p) }
            }
            path.closeSubpath()
            let color = shade(f.light)
            ctx.fill(path, with: .color(color))
            ctx.stroke(path, with: .color(color), lineWidth: 0.5)
        }
    }
}
