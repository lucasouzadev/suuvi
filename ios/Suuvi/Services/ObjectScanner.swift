import Foundation
import UIKit

/// Resultado de uma montagem: o modelo e o que foi medido para decidir se vale levar ao produto.
struct ScanReport {
    let model: URL
    let seconds: Double
    let bytes: Int64
    let photos: Int
    let device: String
}

enum ScanStage: Equatable {
    case idle, unsupported
    case processing(Double)
    case done
    case failed(String)
}

/// Identificador do aparelho (ex.: iPhone16,1), para saber onde funcionou.
enum ObjectScannerDevice {
    static var id: String {
        var info = utsname()
        uname(&info)
        return withUnsafeBytes(of: &info.machine) { raw in
            String(decoding: raw.prefix { $0 != 0 }, as: UTF8.self)
        }
    }
}

#if targetEnvironment(simulator)
/// Simulador: a montagem por fotos nao roda aqui; o app so mostra "nao suportado".
@MainActor
final class ObjectScanner: ObservableObject {
    @Published private(set) var stage: ScanStage = .idle
    @Published private(set) var report: ScanReport?

    static var isSupported: Bool { false }
    static var deviceId: String { ObjectScannerDevice.id }

    func build(photos: [Data]) { stage = .unsupported }
    func reset() { stage = .idle }
}
#else
import RealityKit

/// Teste de montagem 3D a partir de fotos (iOS 17+). Monta no aparelho com PhotogrammetrySession.
/// Nada sai do aparelho. Nao entra no fluxo de criar peca; so a tela de teste usa.
@MainActor
final class ObjectScanner: ObservableObject {
    @Published private(set) var stage: ScanStage = .idle
    @Published private(set) var report: ScanReport?

    private var workDir: URL?

    static var isSupported: Bool { PhotogrammetrySession.isSupported }
    static var deviceId: String { ObjectScannerDevice.id }

    /// Minimo para a reconstrucao ter angulos suficientes.
    static let minPhotos = 10

    /// Recebe as fotos escolhidas, grava numa pasta temporaria e monta o modelo.
    func build(photos: [Data]) {
        guard Self.isSupported else { stage = .unsupported; return }
        guard photos.count >= Self.minPhotos else {
            stage = .failed(NSLocalizedString("scan.toofew", comment: ""))
            return
        }
        let dir = FileManager.default.temporaryDirectory.appendingPathComponent("scan-\(UUID().uuidString)", isDirectory: true)
        let images = dir.appendingPathComponent("Images", isDirectory: true)
        do {
            try FileManager.default.createDirectory(at: images, withIntermediateDirectories: true)
            for (i, data) in photos.enumerated() {
                try data.write(to: images.appendingPathComponent(String(format: "photo-%03d.jpg", i)))
            }
        } catch {
            stage = .failed(error.localizedDescription)
            return
        }
        cleanup()
        workDir = dir
        report = nil
        stage = .processing(0)
        let started = Date()
        Task { await process(images: images, count: photos.count, started: started) }
    }

    func reset() {
        report = nil
        stage = .idle
        cleanup()
    }

    private func cleanup() {
        if let dir = workDir { try? FileManager.default.removeItem(at: dir) }
        workDir = nil
    }

    private func process(images: URL, count: Int, started: Date) async {
        guard let dir = workDir else { return }
        let out = dir.appendingPathComponent("model.usdz")
        do {
            let ps = try PhotogrammetrySession(input: images, configuration: PhotogrammetrySession.Configuration())
            try ps.process(requests: [.modelFile(url: out, detail: .reduced)])
            for try await output in ps.outputs {
                switch output {
                case .requestProgress(_, let fraction):
                    stage = .processing(fraction)
                case .requestError(_, let error):
                    throw error
                case .processingComplete:
                    let bytes = (try? FileManager.default.attributesOfItem(atPath: out.path)[.size] as? Int64) ?? 0
                    report = ScanReport(model: out, seconds: Date().timeIntervalSince(started), bytes: bytes, photos: count, device: ObjectScannerDevice.id)
                    stage = .done
                default:
                    break
                }
            }
        } catch {
            stage = .failed(error.localizedDescription)
        }
    }
}
#endif
