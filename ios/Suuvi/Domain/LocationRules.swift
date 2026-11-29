import Foundation

/// Regras do lugar por localizacao. Mesmas regras no Android (LocationRules.kt); fixtures/location.json valida as duas.
enum LocationRules {
    /// Primeiro entre cidade, regiao e pais que nao esteja vazio (sem espacos das pontas); "" se nenhum.
    static func placeName(locality: String?, adminArea: String?, country: String?) -> String {
        [locality, adminArea, country]
            .map { ($0 ?? "").trimmingCharacters(in: .whitespacesAndNewlines) }
            .first { !$0.isEmpty } ?? ""
    }

    /// Texto de reserva quando o geocoder nao devolve nome: "lat, lon" com 2 casas e ponto decimal.
    static func coordinateText(lat: Double, lon: Double) -> String {
        String(format: "%.2f, %.2f", locale: Locale(identifier: "en_US_POSIX"), lat, lon)
    }

    static func isValidCoordinate(lat: Double, lon: Double) -> Bool {
        (-90.0...90.0).contains(lat) && (-180.0...180.0).contains(lon)
    }
}
