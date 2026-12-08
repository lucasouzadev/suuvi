import SwiftUI
import PhotosUI

/// Captura: escolhe o tipo de objeto (KindRules), tira uma foto por face do tipo (camera ou galeria) em grade inclinada;
/// Lift recorta o objeto; "Construir" monta o solido com todas as faces; depois "Continuar".
struct CaptureView: View {
    @Environment(\.dismiss) private var dismiss
    var autoSample = false
    var autoBuild = false
    /// faces ("a|b"), formato da frente (FormatRules) e tipo (KindRules).
    var onCreate: (String?, String, String) -> Void = { _, _, _ in }

    @State private var photos: [CapturedPhoto] = []
    @State private var lifting = false
    @State private var built = false
    @State private var building = false
    @State private var showSource = false
    @State private var showLibrary = false
    @State private var showCamera = false
    @State private var pick: PhotosPickerItem?
    /// Opcao do seletor (KindRules.options); comeca no padrao das Configuracoes. Trocar refaz os recortes.
    @State private var option = KindRules.option(UserDefaults.standard.string(forKey: "defaultKind"))
    /// O solido nao saiu das fotos (frente sem recorte num tipo que exige recorte): avisa em vez de seguir.
    @State private var buildFailed = false
    private var kind: String { KindRules.kindOf(option: option) }
    private var format: String { KindRules.formatOf(option: option) }
    private var roles: [String] { KindRules.roles(kind) }

    private let columns = [GridItem(.flexible(), spacing: SuuviSpace.s4), GridItem(.flexible(), spacing: SuuviSpace.s4)]
    private var lifted: Int { photos.filter { $0.cutout != nil }.count }
    private var stage: CaptureStage {
        CaptureRules.stage(photos: photos.count, lifted: lifted, lifting: lifting, built: built, building: building)
    }

    var body: some View {
        VStack(spacing: SuuviSpace.s4) {
            BackBar(title: "capture.title", onBack: { dismiss() })
            if stage != .ready { KindPicker(selection: $option) }
            if stage == .ready { readyBlock } else { ScrollView {
                VStack(spacing: SuuviSpace.s5) {
                    LazyVGrid(columns: columns, spacing: SuuviSpace.s4) {
                        ForEach(0..<roles.count, id: \.self) { i in
                            VStack(spacing: SuuviSpace.s1) {
                                if i < photos.count {
                                    PhotoCard(item: photos[i], lifting: lifting, tilt: CollectionRules.tilt(i)) { remove(i) }
                                        // Arrastar e soltar reordena as faces (a primeira e a capa).
                                        .draggable(String(i))
                                        .dropDestination(for: String.self) { items, _ in
                                            guard let from = items.first.flatMap({ Int($0) }) else { return false }
                                            movePhoto(from: from, to: i)
                                            return true
                                        }
                                } else {
                                    EmptySlot(tilt: CollectionRules.tilt(i)) { showSource = true }
                                }
                                Text(roleLabel(roles[i])).font(.system(size: 13)).foregroundStyle(SuuviColor.textMuted)
                            }
                        }
                    }
                    .padding(.top, SuuviSpace.s2)
                    .padding(.horizontal, SuuviSpace.s2)
                    Text(captionText)
                        .font(.system(size: 15))
                        .foregroundStyle(photos.contains(where: { $0.failed }) || buildFailed ? SuuviColor.danger : SuuviColor.textMuted)
                        .multilineTextAlignment(.center)
                }
            } }
            footer
        }
        .padding(.horizontal, SuuviSpace.s5)
        .background(SuuviColor.bg)
        .navigationBarBackButtonHidden(true)
        .confirmationDialog("capture.add", isPresented: $showSource) {
            if CameraPicker.isAvailable { Button("capture.take") { Haptics.play(.tap); showCamera = true } }
            Button("capture.library") { Haptics.play(.tap); showLibrary = true }
        }
        .photosPicker(isPresented: $showLibrary, selection: $pick, matching: .images)
        .fullScreenCover(isPresented: $showCamera) { CameraPicker { add($0) }.ignoresSafeArea() }
        .onChange(of: option) {
            // Tipo com menos faces descarta as fotos que sobram (a ultima foto fica fora do molde).
            if photos.count > roles.count { photos = Array(photos.prefix(roles.count)) }
            for i in photos.indices { photos[i].cutout = nil; photos[i].failed = false }
            built = false; buildFailed = false
        }
        .onChange(of: pick) { _, item in
            guard let item else { return }
            pick = nil
            Task { if let d = try? await item.loadTransferable(type: Data.self) { add(d) } }
        }
        .task {
            guard autoSample, photos.isEmpty,
                  let u = Bundle.main.url(forResource: "sample-object", withExtension: "jpg"),
                  let d = try? Data(contentsOf: u) else { return }
            add(d)
            await liftAll()
            if autoBuild { await build() }
        }
    }

    private var footer: some View {
        // Contador em cima, CTA centrado embaixo: nada divide a linha com o botao (R2.5).
        VStack(spacing: SuuviSpace.s2) {
            HStack(spacing: SuuviSpace.s1) {
                SuuviIcon(name: "ic_timer", size: 16)
                Text(String(format: NSLocalizedString("capture.count", comment: ""), photos.count, roles.count))
                    .font(.system(size: 15)).lineLimit(1).minimumScaleFactor(0.8)
            }
            .foregroundStyle(SuuviColor.textMuted)
            Button(action: Haptics.wrap(.confirm, ctaTapped)) {
                Text(ctaTitle)
                    .font(.system(size: 17, weight: .semibold))
                    .foregroundStyle(SuuviColor.onAccent)
                    .lineLimit(1)
                    .padding(.horizontal, SuuviSpace.s6)
                    .frame(minHeight: 44)
                    .background(Capsule().fill(stage == .ready ? SuuviColor.accent : SuuviColor.bg))
                    .overlay(Capsule().stroke(stage == .ready ? SuuviColor.accent : SuuviColor.border, lineWidth: 1))
            }
            .fixedSize()
            .disabled(stage == .empty || stage == .lifting || stage == .building)
            .opacity(stage == .empty ? 0.4 : 1)
        }
        .frame(maxWidth: .infinity)
        .padding(.bottom, SuuviSpace.s2)
    }

    private var ctaTitle: LocalizedStringKey {
        switch stage {
        case .empty, .lift: return format == FormatRules.polaroid ? "capture.polaroid" : "capture.lift"
        case .lifting: return format == FormatRules.polaroid ? "capture.composing" : "capture.lifting"
        case .build: return "capture.build"
        case .building: return "capture.building"
        case .ready: return "capture.continue"
        }
    }

    private func ctaTapped() {
        switch stage {
        case .ready: onCreate(FaceRules.encode(faces()), format, kind)
        case .build: Task { await build() }
        default: Task { await liftAll() }
        }
    }

    /// Legenda sob a grade: erro do recorte, erro do solido, ou quais fotos o tipo pede.
    private var captionText: String {
        if buildFailed { return NSLocalizedString("capture.build.failed", comment: "") }
        if photos.contains(where: { $0.failed }) { return NSLocalizedString("capture.failed", comment: "") }
        if roles.count == 1 { return NSLocalizedString("capture.caption.single", comment: "") }
        return String(format: NSLocalizedString("capture.caption.kind", comment: ""), roles.count, roles.map(roleLabel).joined(separator: ", "))
    }

    /// Faces da peca (uma por papel do tipo): o recorte de cada foto, ou a propria foto quando o recorte falhou.
    private func faces() -> [String] {
        FaceRules.fromCapture(
            cutouts: photos.map { $0.cutout == nil ? nil : "cutouts/" + $0.photoURL.deletingPathExtension().lastPathComponent + ".png" },
            photos: photos.map { "photos/" + $0.photoURL.lastPathComponent }, max: roles.count)
    }

    /// Etapa "Construindo modelo": monta a malha 3D no aparelho com todas as faces e o tipo. Se nao sai solido,
    /// avisa e fica na grade (antes seguia com uma moeda de reserva que nao era a peca).
    private func build() async {
        let list = faces(), kind = self.kind
        guard let cover = FaceRules.cover(list) else { return }
        building = true
        await Task.yield()
        let ok = await Task.detached(priority: .userInitiated) {
            ShapeLoader.solid(relative: cover, faces: list, kind: kind, smooth: true) != nil
        }.value
        building = false
        buildFailed = !ok
        built = ok
    }

    private var readyBlock: some View {
        VStack(spacing: SuuviSpace.s4) {
            ViewerView(title: "", image: FaceRules.cover(faces()), faces: faces(), kind: kind, embedded: true)
            Text("capture.ready.title").font(.system(size: 20, weight: .semibold)).foregroundStyle(SuuviColor.text)
            Text(String(format: NSLocalizedString("capture.ready.body", comment: ""), faces().count)).font(.system(size: 15)).foregroundStyle(SuuviColor.textMuted).multilineTextAlignment(.center)
        }
    }

    private func add(_ data: Data) {
        guard CaptureRules.canAdd(count: photos.count, max: roles.count),
              let url = try? ImageStore.savePhoto(data),
              let img = UIImage(contentsOfFile: url.path) else { return }
        photos.append(CapturedPhoto(photoURL: url, photo: img))
        built = false; buildFailed = false
    }

    private func remove(_ i: Int) {
        guard photos.indices.contains(i) else { return }
        photos.remove(at: i)
        built = false; buildFailed = false
    }

    /// Reordena as fotos com a mesma regra das faces (FaceRules.move, coberta pelos fixtures).
    private func movePhoto(from: Int, to: Int) {
        let order = FaceRules.move(photos.indices.map { "\($0)" }, from: from, to: to).compactMap { Int($0) }
        guard order.count == photos.count, order != Array(photos.indices) else { return }
        photos = order.map { photos[$0] }
        // A moldura Polaroid so vale na frente: ao mover, refaz os recortes.
        if format == FormatRules.polaroid { for i in photos.indices { photos[i].cutout = nil; photos[i].failed = false } }
        built = false; buildFailed = false
    }

    private func liftAll() async {
        lifting = true
        let polaroidFront = format == FormatRules.polaroid
        for i in photos.indices where photos[i].cutout == nil {
            let src = photos[i].photoURL, out = ImageStore.cutoutURL(for: src)
            let isPolaroid = polaroidFront && i == 0   // moldura so na frente; o verso e recortado
            let ok = await Task.detached(priority: .userInitiated) {
                (try? (isPolaroid ? PolaroidComposer.compose(photo: src, to: out) : ObjectLifter.lift(photo: src, to: out))) != nil
            }.value
            guard photos.indices.contains(i), photos[i].photoURL == src else { continue }
            photos[i].failed = !ok
            if ok { photos[i].cutout = UIImage(contentsOfFile: out.path) }
        }
        lifting = false
    }
}
