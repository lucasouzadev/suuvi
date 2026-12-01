import Foundation
import UIKit

/// Resultado de um escaneamento: o modelo e o que foi medido para decidir se vale levar ao produto.
struct ScanReport {
    let model: URL
    let seconds: Double
    let bytes: Int64
    let photos: Int
    let device: String
}

enum ScanStage: Equatable {
    case idle, unsupported, capturing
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
/// Simulador: o Object Capture nao existe no SDK do simulador, entao so ha a versao "nao suportado".
/// Isso mantem o CI compilando; o codigo real roda em aparelho.
@MainActor
final class ObjectScanner: ObservableObject {
    @Published private(set) var stage: ScanStage = .idle
    @Published private(set) var report: ScanReport?

    static var isSupported: Bool { false }
    static var deviceId: String { ObjectScannerDevice.id }

    func start() { stage = .unsupported }
    func cancel() { stage = .idle }
    func reset() { stage = .idle }
}
#else
import RealityKit

/// Teste de Object Capture (iOS 17+): captura guiada, processa no aparelho e gera um USDZ local.
/// Nada sai do aparelho. Nao entra no fluxo de criar peca; so a tela de teste usa.
@MainActor
final class ObjectScanner: ObservableObject {
    @Published private(set) var stage: ScanStage = .idle
    @Published private(set) var session: ObjectCaptureSession?
    @Published private(set) var captureState: ObjectCaptureSession.CaptureState = .initializing
    @Published private(set) var report: ScanReport?

    private var workDir: URL?

    static var isSupported: Bool { ObjectCaptureSession.isSupported }

    static var deviceId: String { ObjectScannerDevice.id }

    func start() {
        guard Self.isSupported else { stage = .unsupported; return }
        let dir = FileManager.default.temporaryDirectory.appendingPathComponent("scan-\(UUID().uuidString)", isDirectory: true)
        let images = dir.appendingPathComponent("Images", isDirectory: true)
        let snapshots = dir.appendingPathComponent("Snapshots", isDirectory: true)
        do {
            try FileManager.default.createDirectory(at: images, withIntermediateDirectories: true)
            try FileManager.default.createDirectory(at: snapshots, withIntermediateDirectories: true)
        } catch {
            stage = .failed(error.localizedDescription)
            return
        }
        workDir = dir
        var config = ObjectCaptureSession.Configuration()
        config.checkpointDirectory = snapshots
        let s = ObjectCaptureSession()
        session = s
        report = nil
        captureState = .initializing
        s.start(imagesDirectory: images, configuration: config)
        stage = .capturing
        Task { [weak self] in
            for await state in s.stateUpdates {
                guard let self else { return }
                self.captureState = state
                switch state {
                case .completed:
                    await self.process(images: images)
                    return
                case .failed(let error):
                    self.stage = .failed(error.localizedDescription)
                    return
                default:
                    break
                }
            }
        }
    }

    func cancel() {
        session?.cancel()
        session = nil
        stage = .idle
        cleanup()
    }

    func reset() {
        session = nil
        report = nil
        stage = .idle
        cleanup()
    }

    private func cleanup() {
        if let dir = workDir { try? FileManager.default.removeItem(at: dir) }
        workDir = nil
    }

    private func process(images: URL) async {
        guard let dir = workDir else { return }
        let started = Date()
        stage = .processing(0)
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
                    let photos = (try? FileManager.default.contentsOfDirectory(atPath: images.path).count) ?? 0
                    report = ScanReport(model: out, seconds: Date().timeIntervalSince(started), bytes: bytes, photos: photos, device: Self.deviceId)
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
