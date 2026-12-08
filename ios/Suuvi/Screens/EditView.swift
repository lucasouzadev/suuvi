import SwiftUI
import SwiftData
import PhotosUI

/// Edicao de peca: cascata a esquerda, tres campos em pilula a direita, botao que muda de rotulo ao salvar.
struct EditView: View {
    @Environment(\.dismiss) private var dismiss
    @Environment(\.modelContext) private var context
    @Query private var allSaved: [SavedPiece]
    @Query private var savedFolders: [SavedFolder]
    let folderId: String
    private let autoCreate: Bool
    private let image: String?
    /// Formato escolhido na Captura ("cutout" ou "polaroid"); gravado na peca nova.
    private let format: String?
    /// Tipo de objeto escolhido na Captura (KindRules); na edicao vem da peca salva. Limita quantas faces cabem.
    @State private var kind: String?
    /// Edicao de peca ja salva (id do SavedPiece; "first" = primeira da colecao, so CI). nil = peca nova.
    private let pieceId: String?
    @State private var loaded = false
    @State private var title: String
    @State private var place: String
    @State private var tag: String
    @State private var note = ""
    /// Coordenadas do botao "usar localizacao atual"; nil = lugar digitado a mao.
    @State private var lat: Double?
    @State private var lon: Double?
    @State private var locating = false
    @State private var locationFailed = false
    @State private var locator: LocationService?
    @State private var saved: Bool
    /// Imagem guardada da peca (aparece no topo da cascata); com "@sample" (so CI) so existe depois de salvar.
    @State private var shownImage: String?
    /// Faces da peca (ate 4, "a|b|c"); a primeira e a capa. Edicao: trocar, remover, mover, adicionar.
    @State private var facesText: String?
    @State private var originalFaces: [String] = []
    @State private var replacing: Int?
    @State private var showFacePicker = false
    @State private var facePick: PhotosPickerItem?
    /// Fim do fluxo de criacao: depois de salvar, voltar/Concluir vai para a colecao, nao para a captura (R2.4).
    private let onFinish: (() -> Void)?

    init(folderId: String, preset: Bool = false, autoCreate: Bool = false, image: String? = nil, format: String? = nil, kind: String? = nil, pieceId: String? = nil, onFinish: (() -> Void)? = nil) {
        self.format = format
        _kind = State(initialValue: kind)
        self.folderId = folderId
        self.onFinish = onFinish
        self.pieceId = pieceId
        self.image = image
        self.autoCreate = autoCreate
        _shownImage = State(initialValue: image == "@sample" ? nil : FaceRules.cover(FaceRules.decode(image)))
        _facesText = State(initialValue: image == "@sample" ? nil : image)
        _title = State(initialValue: preset ? "Moeda de Lisboa" : "")
        _place = State(initialValue: preset ? "lisboa" : "")
        _tag = State(initialValue: preset ? "viagem" : "")
        _saved = State(initialValue: preset)
    }

    private var editing: SavedPiece? {
        guard let pid = pieceId else { return nil }
        let mine = allSaved.filter { $0.folderId == folderId }
        return pid == "first" ? mine.sorted { $0.number < $1.number }.first : mine.first { $0.id.uuidString == pid }
    }

    /// Edicao: preenche os campos com a peca salva (uma vez; a lista pode chegar depois da tela).
    private func load() {
        guard pieceId != nil, !loaded, let p = editing else { return }
        title = p.title; place = p.place; placeFromLocation = p.place; lat = p.lat; lon = p.lon; tag = p.tag ?? ""; note = p.note ?? ""
        facesText = p.faces ?? p.imagePath
        kind = p.kind
        originalFaces = FaceRules.decode(facesText)
        shownImage = FaceRules.cover(originalFaces)
        loaded = true
    }

    private var faces: [String] { FaceRules.decode(facesText) }

    private func setFaces(_ list: [String]) {
        facesText = FaceRules.encode(list)
        shownImage = FaceRules.cover(list)
    }

    /// Foto nova (trocar ou adicionar): salva, recorta (se falhar usa a foto) e entra nas faces.
    private func addFace(_ data: Data) async {
        guard let url = try? ImageStore.savePhoto(data) else { return }
        let out = ImageStore.cutoutURL(for: url)
        let ok = await Task.detached(priority: .userInitiated) { (try? ObjectLifter.lift(photo: url, to: out)) != nil }.value
        let rel = ok ? "cutouts/" + out.lastPathComponent : "photos/" + url.lastPathComponent
        if let i = replacing { setFaces(FaceRules.replace(faces, index: i, path: rel)) }
        else { setFaces(FaceRules.add(faces, path: rel, max: KindRules.maxFaces(kind))) }
        replacing = nil
    }

    /// Texto que a localizacao colocou no lugar: digitar por cima solta as coordenadas.
    @State private var placeFromLocation = ""

    private func useLocation() {
        Haptics.play(.tap)
        locating = true; locationFailed = false
        Task {
            let service = locator ?? LocationService()
            locator = service
            if let r = await service.current() {
                placeFromLocation = r.name
                place = r.name; lat = r.lat; lon = r.lon
            } else { locationFailed = true }
            locating = false
        }
    }

    /// Nome da colecao como o usuario deixou (SavedFolder); sem registro, o nome de exemplo.
    private var folderName: String { savedFolders.first { $0.id == folderId }?.name ?? detail?.folder.name ?? "" }

    private var valid: Bool { EditRules.isValid(title: title, place: place) }
    private var detail: CollectionDetail? { SampleData.collectionDetail(id: folderId) }
    private var cascade: [String] {
        let e = (detail?.pieces.map(\.emoji) ?? []) + [detail?.folder.emoji ?? "🏺"]
        return Array(e.prefix(3))
    }

    private var fields: some View {
        VStack(spacing: SuuviSpace.s3) {
            PillField(number: 1, placeholder: "edit.field.title", text: $title, done: saved)
            PillField(number: 2, placeholder: "edit.field.place", text: $place, done: saved)
                .onChange(of: place) { old, new in if old != new, !locating, new != placeFromLocation { lat = nil; lon = nil } }
            if !saved {
                Button { useLocation() } label: {
                    Text(locating ? LocalizedStringKey("edit.locating") : LocalizedStringKey("edit.use.location"))
                        .font(.system(size: 15, weight: .semibold)).foregroundStyle(SuuviColor.accentInk)
                        .frame(maxWidth: .infinity, alignment: .leading).padding(.horizontal, SuuviSpace.s3)
                }
                .disabled(locating)
                if locationFailed {
                    Text("edit.location.failed").font(.system(size: 13)).foregroundStyle(SuuviColor.textMuted)
                        .frame(maxWidth: .infinity, alignment: .leading).padding(.horizontal, SuuviSpace.s3)
                }
            }
            PillField(number: 3, placeholder: "edit.field.tag", text: $tag, done: saved)
            PillField(number: 4, placeholder: "edit.field.note", text: $note, done: saved)
        }
    }

    var body: some View {
        VStack(spacing: SuuviSpace.s4) {
            ZStack {
                Text(saved ? LocalizedStringKey("edit.saved.title") : (pieceId == nil ? LocalizedStringKey("edit.title") : LocalizedStringKey("edit.title.edit"))).font(.system(size: 17, weight: .semibold)).foregroundStyle(SuuviColor.text)
                HStack {
                    IconButton(icon: "ic_chevron_left", label: "a11y.back") { leave() }
                    Spacer()
                    if saved {
                        SuuviIcon(name: "ic_check").foregroundStyle(SuuviColor.accentInk)
                            .frame(width: 44, height: 44).accessibilityLabel("a11y.saved")
                    }
                }
            }
            .frame(height: 52)
            ScrollView {
                VStack(spacing: SuuviSpace.s7) {
                    if let img = shownImage {
                        // Com foto: ela vem inteira na frente, campos embaixo ocupando a tela.
                        VStack(spacing: SuuviSpace.s7) {
                            HeroStack(image: img, behind: Array(cascade.prefix(2)))
                            FacesStrip(faces: faces, roles: KindRules.roles(kind), editable: !saved,
                                       onMove: { setFaces(FaceRules.move(faces, from: $0, to: $1)) },
                                       onReplace: { replacing = $0; showFacePicker = true },
                                       onRemove: { setFaces(FaceRules.remove(faces, index: $0)) },
                                       onAdd: { replacing = nil; showFacePicker = true })
                            fields
                        }
                    } else {
                        HStack(alignment: .top, spacing: SuuviSpace.s4) {
                            CascadeStack(emojis: cascade)
                            fields
                        }
                    }
                    if saved {
                        VStack(spacing: SuuviSpace.s2) {
                            Text("edit.saved.title").font(.system(size: 20, weight: .semibold)).foregroundStyle(SuuviColor.text)
                            Text(String(format: NSLocalizedString("edit.saved.body", comment: ""), folderName))
                                .font(.system(size: 17)).foregroundStyle(SuuviColor.text)
                            Text("edit.saved.hint").font(.system(size: 15)).foregroundStyle(SuuviColor.textMuted)
                        }
                        .multilineTextAlignment(.center)
                    }
                }
                .padding(.top, shownImage == nil ? SuuviSpace.s3 : SuuviSpace.s7)
            }
            Button {
                if saved { Haptics.play(.tap); leave() } else { Haptics.play(.confirm); save() }
            } label: {
                Text(saved ? "edit.done" : "edit.save")
                    .font(.system(size: 17, weight: .semibold))
                    .foregroundStyle(saved || valid ? SuuviColor.text : SuuviColor.textMuted)
                    .padding(.horizontal, SuuviSpace.s6)
                    .frame(minHeight: 48)
                    .background(Capsule().fill(saved || valid ? SuuviColor.bg : SuuviColor.canvas))
                    .overlay(Capsule().stroke(SuuviColor.border, lineWidth: 1))
            }
            .disabled(!saved && !valid)
            .frame(height: 64)
        }
        .padding(.horizontal, SuuviSpace.s5)
        .background(SuuviColor.bg)
        .navigationBarBackButtonHidden(true)
        .photosPicker(isPresented: $showFacePicker, selection: $facePick, matching: .images)
        .onChange(of: facePick) { _, item in
            guard let item else { return }
            facePick = nil
            Task { if let d = try? await item.loadTransferable(type: Data.self) { await addFace(d) } }
        }
        .onChange(of: allSaved.count) { load() }
        .onChange(of: note) { if note.count > EditRules.maxNote { note = String(note.prefix(EditRules.maxNote)) } }
        .onAppear {
            load()
            // So para o CI: cria uma peca sozinha, para provar que salvar grava no banco.
            if autoCreate && !saved { title = image == "@sample" ? "Cha" : "Bonde 29"; place = "lisboa"; tag = "viagem"; note = image == "@sample" ? "Chá numa tarde de chuva." : "Bonde amarelo da linha 28."; save() }
        }
    }

    private func leave() {
        if saved, let onFinish { onFinish() } else { dismiss() }
    }

    /// Valida, normaliza, emite o #n e grava. Nada acontece se a peca for invalida.
    private func save() {
        if pieceId != nil {
            guard let p = editing, let e = PieceRules.update(title: title, place: place, tag: tag, note: note) else { return }
            p.title = e.title; p.place = e.place; p.tag = e.tag; p.note = e.note
            p.lat = lat; p.lon = lon
            p.faces = facesText
            p.imagePath = FaceRules.cover(faces) ?? p.imagePath
            for f in originalFaces where !faces.contains(f) { ImageStore.deleteFiles(relative: f) }
            try? context.save()
            dismiss()
            return
        }
        let existing = allSaved.filter { $0.folderId == folderId }.map(\.number)
        guard let p = PieceRules.create(title: title, place: place, tag: tag, note: note, existing: existing, lastIssued: PieceRules.issued(existing: existing, stored: PieceStore.stored(folderId)))
        else { return }
        let list = image == "@sample" ? [ImageStore.saveSample()].compactMap { $0 } : faces   // "@sample": so o CI
        let img = FaceRules.cover(list)
        context.insert(SavedPiece(folderId: folderId, number: p.number, title: p.title, place: p.place, tag: p.tag, note: p.note, imagePath: img, faces: FaceRules.encode(list), lat: lat, lon: lon, format: format, kind: kind))
        setFaces(list)
        PieceStore.setIssued(p.number, folder: folderId)
        try? context.save()
        title = p.title
        place = p.place
        tag = p.tag ?? ""
        note = p.note ?? ""
        saved = true
    }
}
