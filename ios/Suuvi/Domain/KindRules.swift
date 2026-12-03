import Foundation

/// Tipo de objeto (molde): quantas faces a peca tem, o que cada uma e e qual solido sai delas.
/// Moeda e carta tem 2 lados, cubo tem 6, objeto livre (pedra, cristal, caneca) ate 4.
/// Mesmas regras no Android (KindRules.kt); fixtures/kind.json valida as duas.
enum KindRules {
    static let object = "object"
    static let coin = "coin"
    static let card = "card"
    static let puzzle = "puzzle"
    static let cube = "cube"

    /// Ordem do seletor; o primeiro e o padrao.
    static let all = [object, coin, card, puzzle, cube]

    /// Opcoes do seletor da Captura e das Configuracoes: os tipos, mais Polaroid (carta com moldura na frente).
    static let polaroid = "polaroid"
    static let options = [object, coin, card, polaroid, puzzle, cube]

    /// Opcao guardada (Configuracoes): desconhecida ou vazia = objeto.
    static func option(_ stored: String?) -> String { stored.flatMap { options.contains($0) ? $0 : nil } ?? object }

    /// Tipo da peca para a opcao escolhida (Polaroid e uma carta).
    static func kindOf(option o: String?) -> String { option(o) == polaroid ? card : option(o) }

    /// Formato da frente (FormatRules): Polaroid compoe a moldura so na frente; o resto e recorte.
    static func formatOf(option o: String?) -> String { option(o) == polaroid ? FormatRules.polaroid : FormatRules.cutout }

    /// Opcao de uma peca salva (tipo + formato), para reabrir o seletor no lugar certo.
    static func optionOf(kind: String?, format: String?) -> String {
        normalize(kind) == card && format == FormatRules.polaroid ? polaroid : orDefault(kind)
    }

    static let front = "front", back = "back", left = "left", right = "right", top = "top", bottom = "bottom"
    static let trace = "trace", ellipse = "ellipse", rect = "rect"

    /// Tipo guardado na peca: so os conhecidos valem; nil = peca antiga (sem tipo).
    static func normalize(_ stored: String?) -> String? { stored.flatMap { all.contains($0) ? $0 : nil } }

    /// Tipo de uma peca nova a partir do padrao das Configuracoes (vazio ou desconhecido = objeto).
    static func orDefault(_ stored: String?) -> String { normalize(stored) ?? object }

    /// Papel de cada face, na ordem em que as fotos entram. Peca antiga (sem tipo): frente, 2 lados, verso.
    static func roles(_ kind: String?) -> [String] {
        switch normalize(kind) {
        case coin, card, puzzle: return [front, back]
        case cube: return [front, right, back, left, top, bottom]
        case object: return [front, back, left, right]
        default: return [front, left, right, back]
        }
    }

    static func maxFaces(_ kind: String?) -> Int { roles(kind).count }

    /// Indice de um papel entre as count faces que existem; nil se a peca nao tem essa face.
    static func index(_ kind: String?, role: String, count: Int) -> Int? {
        guard let i = roles(kind).firstIndex(of: role), i < count else { return nil }
        return i
    }

    /// Contorno do solido: silhueta da frente, elipse (moeda) ou retangulo de cantos redondos (carta, cubo).
    static func outline(_ kind: String?) -> String {
        switch normalize(kind) {
        case coin: return ellipse
        case card, cube: return rect
        default: return trace
        }
    }

    /// Faces laterais cuja silhueta da a espessura (SolidRules.depth): so objeto livre e peca antiga.
    static func depthSides(_ kind: String?, count: Int) -> [Int] {
        depthPermille(kind) != nil ? [] : [left, right].compactMap { index(kind, role: $0, count: count) }
    }

    /// Espessura em milesimos da maior medida da frente (cubo: da largura). nil = silhueta lateral ou espessura padrao.
    static func depthPermille(_ kind: String?) -> Int? {
        switch normalize(kind) {
        case coin: return 80
        case card: return 15
        case puzzle: return 80
        case cube: return 1000
        default: return nil
        }
    }

    /// Chanfro em milesimos da espessura.
    static func bevelPermille(_ kind: String?) -> Int {
        switch normalize(kind) {
        case cube: return 80
        case coin: return 300
        default: return 250
        }
    }

    /// Raio dos cantos do retangulo em milesimos do menor lado.
    static func cornerPermille(_ kind: String?) -> Int { normalize(kind) == cube ? 80 : 35 }

    /// Foto sem recorte (toda opaca) ainda vale: o objeto enche a foto (moeda, carta, cubo).
    static func acceptsFullFrame(_ kind: String?) -> Bool { [coin, card, cube].contains(normalize(kind) ?? "") }

    /// Espessura em unidades da malha a partir da frente w x h (unidades da malha); nil = regra antiga. Minimo 2.
    static func depth(_ kind: String?, w: Int, h: Int) -> Int? {
        guard let p = depthPermille(kind) else { return nil }
        let base = normalize(kind) == cube ? w : max(w, h)
        return max(2, (base * p + 500) / 1000)
    }

    /// 1024 * cos(2*pi*k/32); seno(k) = cosseno(k - 8). Tabela fixa: o mesmo contorno nas duas plataformas.
    private static let cosTable = [
        1024, 1004, 946, 851, 724, 569, 392, 200, 0, -200, -392, -569, -724, -851, -946, -1004,
        -1024, -1004, -946, -851, -724, -569, -392, -200, 0, 200, 392, 569, 724, 851, 946, 1004,
    ]

    private static func cos(_ k: Int) -> Int { cosTable[((k % 32) + 32) % 32] }
    private static func sin(_ k: Int) -> Int { cos(k - 8) }

    /// Tira pontos repetidos em sequencia (e o ultimo igual ao primeiro).
    private static func dedupe(_ p: [IPoint]) -> [IPoint] {
        var out: [IPoint] = []
        for q in p where out.last != q { out.append(q) }
        while out.count > 1, out.last == out.first { out.removeLast() }
        return out
    }

    /// Elipse inscrita na caixa [x0,y0]-[x1,y1] (unidades da malha): 32 pontos, ou 32/step; area2 > 0.
    static func ellipse(x0: Int, y0: Int, x1: Int, y1: Int, step: Int = 1) -> [IPoint] {
        let cx2 = x0 + x1, cy2 = y0 + y1, rx = x1 - x0, ry = y1 - y0
        return dedupe(stride(from: 0, to: 32, by: step).map { k in
            IPoint(x: (cx2 * 1024 + rx * cos(k)) / 2048, y: (cy2 * 1024 + ry * sin(k)) / 2048)
        })
    }

    /// Retangulo de cantos redondos (raio r) na caixa [x0,y0]-[x1,y1]: 9 pontos por canto, ou 8/step + 1; area2 > 0.
    static func roundRect(x0: Int, y0: Int, x1: Int, y1: Int, r: Int, step: Int = 1) -> [IPoint] {
        let rr = max(0, min(r, (x1 - x0) / 2, (y1 - y0) / 2))
        let centers = [IPoint(x: x1 - rr, y: y1 - rr), IPoint(x: x0 + rr, y: y1 - rr),
                       IPoint(x: x0 + rr, y: y0 + rr), IPoint(x: x1 - rr, y: y0 + rr)]
        var out: [IPoint] = []
        for q in 0..<4 {
            let c = centers[q]
            for k in stride(from: 8 * q, through: 8 * q + 8, by: step) {
                out.append(IPoint(x: c.x + rr * cos(k) / 1024, y: c.y + rr * sin(k) / 1024))
            }
        }
        return dedupe(out)
    }

    /// Solido da peca pelo tipo. points/gridDepth: contorno e espessura padrao da frente (ShapeRules.Shape, em celulas);
    /// gridDepth ja vem da silhueta lateral quando o tipo usa os lados. smooth: Chaikin + chanfro; senao low-poly.
    static func solid(_ kind: String?, points: [IPoint], gridDepth: Int, smooth: Bool) -> PrismMesh? {
        guard points.count >= 3 else { return nil }
        guard depthPermille(kind) != nil else {
            return smooth ? ShapeRules.solid(points, depth: gridDepth) : ShapeRules.lowPoly(points, depth: gridDepth)
        }
        let u = ShapeRules.unit(smooth: smooth)
        let xs = points.map(\.x), ys = points.map(\.y)
        let x0 = xs.min()! * u, x1 = xs.max()! * u, y0 = ys.min()! * u, y1 = ys.max()! * u
        guard x1 - x0 >= 2, y1 - y0 >= 2, let d = depth(kind, w: x1 - x0, h: y1 - y0) else { return nil }
        let step = smooth ? 1 : 4
        let p: [IPoint]
        switch outline(kind) {
        case ellipse: p = ellipse(x0: x0, y0: y0, x1: x1, y1: y1, step: step)
        case rect: p = roundRect(x0: x0, y0: y0, x1: x1, y1: y1, r: (min(x1 - x0, y1 - y0) * cornerPermille(kind) + 500) / 1000, step: step)
        default: p = smooth ? MeshRules.chaikin(points.map { IPoint(x: $0.x * u, y: $0.y * u) }, rounds: 2) : points
        }
        guard p.count >= 3 else { return nil }
        return smooth ? MeshRules.beveled(p, depth: d, bevel: max(1, d * bevelPermille(kind) / 1000)) : MeshRules.extrude(p, depth: d)
    }
}
