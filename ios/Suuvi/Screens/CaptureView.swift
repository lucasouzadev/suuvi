import SwiftUI
import PhotosUI

/// Captura: ate 4 fotos (camera ou galeria) em grade inclinada; Lift recorta o objeto; depois "Criar peca".
struct CaptureView: View {
    @Environment(\.dismiss) private var dismiss
    var autoSample = false
    var autoBuild = false
    var onCreate: (String?, String) -> Void = { _, _ in }

    @State private var photos: [CapturedPhoto] = []
    @State private var lifting = false
    @State private var built = false
    @State private var building = false
    @State private var showSource = false
    @State private var showLibrary = false
    @State private var showCamera = false
    @State private var pick: PhotosPickerItem?
    /// 0 = Recorte do objeto, 1 = Polaroid (FormatRules.all). Trocar de formato refaz os recortes.
    @State private var formatIndex = 0
    private var format: String { FormatRules.all[formatIndex] }

    private let columns = [GridItem(.flexible(), spacing: SuuviSpace.s4), GridItem(.flexible(), spacing: SuuviSpace.s4)]
    private var lifted: Int { photos.filter { $0.cutout != nil }.count }
    private var stage: CaptureStage {
        CaptureRules.stage(photos: photos.count, lifted: lifted, lifting: lifting, built: built, building: building)
    }

    var body: some View {
        VStack(spacing: SuuviSpace.s4) {
            BackBar(title: "capture.title", onBack: { dismiss() })
            if stage != .ready { SegmentedPill(options: ["format.cutout", "format.polaroid"], selection: $formatIndex) }
            if stage == .ready { readyBlock } else { ScrollView {
                VStack(spacing: SuuviSpace.s5) {
                    LazyVGrid(columns: columns, spacing: SuuviSpace.s4) {
                        ForEach(0..<CaptureRules.maxPhotos, id: \.self) { i in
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
                        }
                    }
                    .padding(.top, SuuviSpace.s2)
                    .padding(.horizontal, SuuviSpace.s2)
                    Text(photos.contains(where: { $0.failed }) ? "capture.failed" : "capture.caption")
                        .font(.system(size: 15))
                        .foregroundStyle(photos.contains(where: { $0.failed }) ? SuuviColor.danger : SuuviColor.textMuted)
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
        .onChange(of: formatIndex) {
            for i in photos.indices { photos[i].cutout = nil; photos[i].failed = false }
            built = false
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
                Text(String(format: NSLocalizedString("capture.count", comment: ""), photos.count, CaptureRules.maxPhotos))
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
        case .ready: onCreate(FaceRules.encode(faces()), format)
        case .build: Task { await build() }
        default: Task { await liftAll() }
        }
    }

    /// Faces da peca (ate 4): o recorte de cada foto, ou a propria foto quando o recorte falhou.
    private func faces() -> [String] {
        FaceRules.fromCapture(
            cutouts: photos.map { $0.cutout == nil ? nil : "cutouts/" + $0.photoURL.deletingPathExtension().lastPathComponent + ".png" },
            photos: photos.map { "photos/" + $0.photoURL.lastPathComponent })
    }

    /// Etapa "Construindo modelo": monta a malha 3D no aparelho; pronta, mostra o sucesso e a previa 3D.
    private func build() async {
        guard let cover = FaceRules.cover(faces()) else { return }
        building = true
        await Task.yield()
        let ok = await Task.detached(priority: .userInitiated) { ShapeLoader.solid(relative: cover, smooth: true) != nil }.value
        _ = ok   // sem recorte valido o Viewer cai na moeda de reserva: o modelo existe de qualquer forma
        building = false
        built = true
    }

    private var readyBlock: some View {
        VStack(spacing: SuuviSpace.s4) {
            ViewerView(title: "", image: FaceRules.cover(faces()), faces: faces(), embedded: true)
            Text("capture.ready.title").font(.system(size: 20, weight: .semibold)).foregroundStyle(SuuviColor.text)
            Text(String(format: NSLocalizedString("capture.ready.body", comment: ""), faces().count)).font(.system(size: 15)).foregroundStyle(SuuviColor.textMuted).multilineTextAlignment(.center)
        }
    }

    private func add(_ data: Data) {
        guard CaptureRules.canAdd(count: photos.count),
              let url = try? ImageStore.savePhoto(data),
              let img = UIImage(contentsOfFile: url.path) else { return }
        photos.append(CapturedPhoto(photoURL: url, photo: img))
        built = false
    }

    private func remove(_ i: Int) {
        guard photos.indices.contains(i) else { return }
        photos.remove(at: i)
        built = false
    }

    /// Reordena as fotos com a mesma regra das faces (FaceRules.move, coberta pelos fixtures).
    private func movePhoto(from: Int, to: Int) {
        let order = FaceRules.move(photos.indices.map { "\($0)" }, from: from, to: to).compactMap { Int($0) }
        guard order.count == photos.count, order != Array(photos.indices) else { return }
        photos = order.map { photos[$0] }
        built = false
    }

    private func liftAll() async {
        lifting = true
        let isPolaroid = format == FormatRules.polaroid
        for i in photos.indices where photos[i].cutout == nil {
            let src = photos[i].photoURL, out = ImageStore.cutoutURL(for: src)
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
