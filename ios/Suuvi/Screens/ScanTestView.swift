import PhotosUI
import QuickLook
import SwiftUI

/// Tela de teste da montagem 3D (so aparece com a chave ligada em Configuracoes).
/// Escolhe fotos do objeto, monta no aparelho e mede tempo, tamanho, fotos e aparelho.
struct ScanTestView: View {
    @Environment(\.dismiss) private var dismiss
    @StateObject private var scanner = ObjectScanner()
    @State private var picks: [PhotosPickerItem] = []
    @State private var showModel = false

    var body: some View {
        VStack(spacing: SuuviSpace.s4) {
            BackBar(title: "scan.title", onBack: { scanner.reset(); dismiss() })
            content
        }
        .padding(.horizontal, SuuviSpace.s5)
        .background(SuuviColor.bg)
        .navigationBarBackButtonHidden(true)
        .sheet(isPresented: $showModel) {
            if let url = scanner.report?.model { QuickLookPreview(url: url).ignoresSafeArea() }
        }
        .onChange(of: picks) { _, new in
            guard !new.isEmpty else { return }
            Task {
                var data: [Data] = []
                for item in new {
                    if let d = try? await item.loadTransferable(type: Data.self) { data.append(d) }
                }
                picks = []
                scanner.build(photos: data)
            }
        }
    }

    @ViewBuilder private var content: some View {
        switch scanner.stage {
        case .idle:
            VStack(alignment: .leading, spacing: SuuviSpace.s4) {
                Text("scan.intro").font(.system(size: 17)).foregroundStyle(SuuviColor.text)
                Text(ObjectScanner.isSupported ? "scan.supported" : "scan.unsupported")
                    .font(.system(size: 15)).foregroundStyle(SuuviColor.textMuted)
                Text(ObjectScanner.deviceId).font(.system(size: 13)).foregroundStyle(SuuviColor.textMuted)
                Spacer()
                PhotosPicker(selection: $picks, maxSelectionCount: 40, matching: .images) {
                    Text("scan.pick")
                        .font(.system(size: 17, weight: .semibold))
                        .foregroundStyle(SuuviColor.onAccent)
                        .frame(maxWidth: .infinity, minHeight: 44)
                        .background(Capsule().fill(SuuviColor.accent))
                }
                .disabled(!ObjectScanner.isSupported)
                .opacity(ObjectScanner.isSupported ? 1 : 0.4)
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
        case .unsupported:
            VStack(spacing: SuuviSpace.s4) {
                Spacer()
                Text("scan.unsupported").font(.system(size: 17)).foregroundStyle(SuuviColor.text).multilineTextAlignment(.center)
                Spacer()
            }
        case .processing(let fraction):
            VStack(spacing: SuuviSpace.s4) {
                Spacer()
                ProgressView(value: fraction).tint(SuuviColor.accent)
                Text("scan.processing").font(.system(size: 15)).foregroundStyle(SuuviColor.textMuted)
                Spacer()
            }
        case .done:
            if let r = scanner.report { result(r) }
        case .failed(let reason):
            VStack(spacing: SuuviSpace.s4) {
                Spacer()
                Text("scan.failed").font(.system(size: 17, weight: .semibold)).foregroundStyle(SuuviColor.text)
                Text(reason).font(.system(size: 13)).foregroundStyle(SuuviColor.textMuted).multilineTextAlignment(.center)
                Spacer()
                AccentButton(title: "scan.retry", action: Haptics.wrap(.tap) { scanner.reset() })
            }
        }
    }

    private func result(_ r: ScanReport) -> some View {
        VStack(alignment: .leading, spacing: SuuviSpace.s4) {
            Text("scan.done").font(.system(size: 20, weight: .semibold)).foregroundStyle(SuuviColor.text)
            stat("scan.stat.time", ScanRules.durationText(seconds: r.seconds))
            stat("scan.stat.size", ByteCountFormatter.string(fromByteCount: r.bytes, countStyle: .file))
            stat("scan.stat.photos", "\(r.photos)")
            stat("scan.stat.device", r.device)
            Spacer()
            ShareLink(item: r.model) { Text("scan.share").frame(maxWidth: .infinity, minHeight: 48) }
            AccentButton(title: "scan.open", action: Haptics.wrap(.confirm) { showModel = true })
            AccentButton(title: "scan.retry", action: Haptics.wrap(.tap) { scanner.reset() })
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
    }

    private func stat(_ key: LocalizedStringKey, _ value: String) -> some View {
        HStack {
            Text(key).foregroundStyle(SuuviColor.text)
            Spacer()
            Text(value).foregroundStyle(SuuviColor.textMuted)
        }
        .font(.system(size: 17))
    }
}

/// Abre o USDZ no QuickLook do sistema.
private struct QuickLookPreview: UIViewControllerRepresentable {
    let url: URL

    func makeCoordinator() -> Coordinator { Coordinator(url: url) }

    func makeUIViewController(context: Context) -> QLPreviewController {
        let c = QLPreviewController()
        c.dataSource = context.coordinator
        return c
    }

    func updateUIViewController(_ controller: QLPreviewController, context: Context) {}

    final class Coordinator: NSObject, QLPreviewControllerDataSource {
        let url: URL
        init(url: URL) { self.url = url }
        func numberOfPreviewItems(in controller: QLPreviewController) -> Int { 1 }
        func previewController(_ controller: QLPreviewController, previewItemAt index: Int) -> QLPreviewItem { url as NSURL }
    }
}
