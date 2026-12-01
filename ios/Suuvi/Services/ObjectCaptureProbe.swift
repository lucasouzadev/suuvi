#if !targetEnvironment(simulator)
import RealityKit

// Sonda temporaria (diagnostico de compilacao no CI, nao vai para o produto).
// A: assinatura de declaracao sem anotacao de disponibilidade.
var probeA_PhotogrammetrySession: PhotogrammetrySession?
var probeA_ObjectCaptureSession: ObjectCaptureSession?
var probeA_ObjectCaptureView: ObjectCaptureView<EmptyView>?

// B: mesma coisa com disponibilidade iOS 17 explicita.
@available(iOS 17.0, *)
var probeB_ObjectCaptureSession: ObjectCaptureSession?

@available(iOS 17.0, *)
final class ProbeC {
    var session: ObjectCaptureSession?
}
#endif
