import Foundation

/// Regras do teste de escaneamento 3D (so iOS; Object Capture nao tem equivalente no Android).
enum ScanRules {
    /// Duracao legivel: "42 s" ou "1 min 05 s". Negativo ou invalido vira "0 s".
    static func durationText(seconds: Double) -> String {
        guard seconds.isFinite, seconds > 0 else { return "0 s" }
        let total = Int(seconds.rounded())
        if total < 60 { return "\(total) s" }
        return String(format: "%d min %02d s", total / 60, total % 60)
    }
}
