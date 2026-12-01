import QuickLook
import SwiftUI
#if !targetEnvironment(simulator)
import RealityKit
#endif

/// Tela de teste do escaneamento 3D (so aparece com a chave ligada em Configuracoes).
/// Mostra se o aparelho suporta, guia a captura, processa no aparelho e mede tempo, tamanho e fotos.
struct ScanTestView: View {
    @Environment(\.dismiss) private var dismiss
    @StateObject private var scanner = ObjectScanner()
    @State private var showModel = false

    var body: some View {
        VStack(spacing: SuuviSpace.s4) {
            BackBar(title: "scan.title", onBack: { scanner.cancel(); dismiss() })
            content
        }
        .padding(.horizontal, SuuviSpace.s5)
        .background(SuuviColor.bg)
        .navigationBarBackButtonHidden(true)
        .sheet(isPresented: $showModel) {
            if let url = scanner.report?.model { QuickLookPreview(url: url).ignoresSafeArea() }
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
                AccentButton(title: "scan.start", action: Haptics.wrap(.confirm) { scanner.start() })
                    .disabled(!ObjectScanner.isSupported)
                    .opacity(ObjectScanner.isSupported ? 1 : 0.4)
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
        case .unsupported:
            message("scan.unsupported", retry: false)
        case .capturing:
            capture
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

    private func message(_ key: LocalizedStringKey, retry: Bool) -> some View {
        VStack(spacing: SuuviSpace.s4) {
            Spacer()
            Text(key).font(.system(size: 17)).foregroundStyle(SuuviColor.text).multilineTextAlignment(.center)
            Spacer()
        }
    }

    #if targetEnvironment(simulator)
    private var capture: some View { EmptyView() }
    #else
    private var capture: some View {
        VStack(spacing: SuuviSpace.s3) {
            if let session = scanner.session {
                ObjectCaptureView(session: session)
                    .clipShape(RoundedRectangle(cornerRadius: SuuviRadius.md))
                HStack(spacing: SuuviSpace.s3) {
                    Button { Haptics.play(.tap); scanner.cancel() } label: {
                        Text("scan.cancel").foregroundStyle(SuuviColor.text).frame(minWidth: 88, minHeight: 48)
                    }
                    switch scanner.captureState {
                    case .ready:
                        AccentButton(title: "scan.detect", action: Haptics.wrap(.confirm) { _ = session.startDetecting() })
                    case .detecting:
                        AccentButton(title: "scan.capture", action: Haptics.wrap(.confirm) { session.startCapturing() })
                    case .capturing:
                        AccentButton(title: "scan.finish", action: Haptics.wrap(.confirm) { session.finish() })
                    default:
                        ProgressView().frame(maxWidth: .infinity)
                    }
                }
            }
        }
        .frame(maxHeight: .infinity)
    }
    #endif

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

/// Abre o USDZ no QuickLook do sistema (sem SceneKit nem RealityKit na tela).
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
