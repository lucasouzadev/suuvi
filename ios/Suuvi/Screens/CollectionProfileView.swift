import SwiftUI
import SwiftData

/// Editor da colecao: nome, @lugar e data (dia base, UTC-safe). Salva em SavedFolder (upsert).
/// Aba Pecas: toque abre a peca (fecha a folha antes). Aba Detalhes: formato e status.
struct CollectionProfileView: View {
    @Environment(\.dismiss) private var dismiss
    @Environment(\.modelContext) private var context
    let detail: CollectionDetail
    let stored: SavedFolder?
    var onPiece: (PieceItem) -> Void = { _ in }
    @State private var segment = 0
    @State private var name: String
    @State private var place: String
    @State private var date: Date

    init(detail: CollectionDetail, stored: SavedFolder?, onPiece: @escaping (PieceItem) -> Void = { _ in }) {
        self.detail = detail
        self.stored = stored
        self.onPiece = onPiece
        _name = State(initialValue: detail.folder.name)
        _place = State(initialValue: detail.folder.place)
        // Edita o dia base (nao o ultimo uso, que pode vir de uma peca).
        _date = State(initialValue: Self.localDate(fromEpochDay: stored?.baseEpochDay ?? detail.folder.lastUsedEpochDay))
    }

    private var trimmedName: String { name.trimmingCharacters(in: .whitespacesAndNewlines) }
    /// Remove "@" digitados no inicio: o campo ja mostra o prefixo.
    private var cleanPlace: String {
        var p = place.trimmingCharacters(in: .whitespacesAndNewlines)
        while p.hasPrefix("@") { p.removeFirst() }
        return p.trimmingCharacters(in: .whitespacesAndNewlines)
    }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: SuuviSpace.s4) {
                    header
                    fields
                    Picker("", selection: $segment) {
                        Text("profile.pieces").tag(0)
                        Text("profile.details").tag(1)
                    }
                    .pickerStyle(.segmented)
                    .onChange(of: segment) { Haptics.play(.select) }
                    content
                }
                .padding(.horizontal, SuuviSpace.s5)
                .padding(.top, SuuviSpace.s2)
            }
            .background(SuuviColor.bg)
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .topBarLeading) {
                    Button { Haptics.play(.tap); dismiss() } label: { SuuviIcon(name: "ic_x", size: 20) }
                        .accessibilityLabel("a11y.close")
                }
                ToolbarItem(placement: .topBarTrailing) {
                    Button("folder.save") { save() }
                        .disabled(trimmedName.isEmpty)
                        .fontWeight(.semibold)
                }
            }
        }
        .presentationDetents([.medium, .large])
    }

    private var header: some View {
        VStack(spacing: SuuviSpace.s2) {
            EmojiView(glyph: detail.folder.emoji, size: 72)
            Text("#\(detail.folder.number)")
                .font(.subheadline)
                .foregroundStyle(SuuviColor.textMuted)
        }
        .frame(maxWidth: .infinity)
    }

    private var fields: some View {
        VStack(spacing: 0) {
            row {
                Text("folder.name").font(.body).foregroundStyle(SuuviColor.text)
                Spacer()
                TextField("folder.name", text: $name)
                    .multilineTextAlignment(.trailing)
                    .font(.body)
                    .foregroundStyle(SuuviColor.text)
                    .submitLabel(.done)
            }
            row {
                Text("folder.place").font(.body).foregroundStyle(SuuviColor.text)
                Spacer()
                TextField("folder.place", text: $place)
                    .multilineTextAlignment(.trailing)
                    .font(.body)
                    .foregroundStyle(SuuviColor.text)
                    .autocorrectionDisabled()
            }
            row {
                Text("folder.date").font(.body).foregroundStyle(SuuviColor.text)
                Spacer()
                DatePicker("folder.date", selection: $date, displayedComponents: .date)
                    .labelsHidden()
            }
        }
    }

    @ViewBuilder
    private var content: some View {
        if segment == 0 {
            if detail.pieces.isEmpty {
                Text("profile.empty")
                    .font(.headline)
                    .foregroundStyle(SuuviColor.textMuted)
                    .padding(.top, SuuviSpace.s6)
            }
            ForEach(detail.pieces) { piece in
                Button {
                    Haptics.play(.tap)
                    dismiss()
                    onPiece(piece)
                } label: {
                    row {
                        EmojiView(glyph: piece.emoji, size: 24)
                        Text(piece.title).font(.body).foregroundStyle(SuuviColor.text)
                        Spacer()
                        SuuviIcon(name: "ic_chevron_right", size: 16)
                            .foregroundStyle(SuuviColor.textMuted)
                    }
                }
                .buttonStyle(.plain)
            }
        } else {
            row {
                Text("profile.format").font(.body).foregroundStyle(SuuviColor.text)
                Spacer()
                Text(LocalizedStringKey(String("tier." + PieceTier.default.rawValue)))
                    .font(.body).foregroundStyle(SuuviColor.textMuted)
            }
            row {
                Text("profile.status").font(.body).foregroundStyle(SuuviColor.text)
                Spacer()
                Text(LocalizedStringKey(String("a11y.status." + detail.status.rawValue)))
                    .font(.body).foregroundStyle(SuuviColor.textMuted)
            }
        }
    }

    private func save() {
        guard !trimmedName.isEmpty else { return }
        let day = Self.epochDay(fromLocal: date)
        if let stored {
            stored.name = trimmedName
            stored.place = cleanPlace
            stored.baseEpochDay = day
        } else {
            context.insert(SavedFolder(id: detail.folder.id, name: trimmedName, place: cleanPlace, baseEpochDay: day))
        }
        Haptics.play(.confirm)
        dismiss()
    }

    private func row<Content: View>(@ViewBuilder _ content: () -> Content) -> some View {
        HStack(spacing: SuuviSpace.s3) { content() }
            .frame(minHeight: 56)
            .overlay(alignment: .bottom) { Rectangle().fill(SuuviColor.border).frame(height: 1) }
    }

    // MARK: - Dia base (UTC-safe)
    // Dias sao guardados como epoch day em UTC; o DatePicker trabalha com o dia local.
    // Converte so pelos componentes y/m/d, para nunca cair no dia anterior/seguinte.

    private static var utcCalendar: Calendar {
        var c = Calendar(identifier: .gregorian)
        c.timeZone = TimeZone(identifier: "UTC") ?? .current
        return c
    }

    static func localDate(fromEpochDay day: Int) -> Date {
        let utc = Date(timeIntervalSince1970: Double(day) * 86_400)
        let parts = utcCalendar.dateComponents([.year, .month, .day], from: utc)
        return Calendar.current.date(from: parts) ?? Date()
    }

    static func epochDay(fromLocal date: Date) -> Int {
        let parts = Calendar.current.dateComponents([.year, .month, .day], from: date)
        let utc = utcCalendar.date(from: parts) ?? date
        return Int(floor(utc.timeIntervalSince1970 / 86_400))
    }
}
