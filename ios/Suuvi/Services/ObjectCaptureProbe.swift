#if !targetEnvironment(simulator)
import RealityKit

// Sonda temporaria (diagnostico de compilacao no CI, nao vai para o produto).
func objectCaptureProbe() {
    _ = ModelEntity.self
    _ = PhotogrammetrySession.self
    _ = ObjectCaptureSession.self
    _ = ObjectCaptureView.self
}
#endif
