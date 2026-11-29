import CoreLocation
import Foundation

/// Lugar atual: uma leitura de localizacao e o nome pelo geocoder do sistema (so quando o usuario toca no botao).
struct CurrentPlace {
    let name: String
    let lat: Double
    let lon: Double
}

@MainActor
final class LocationService: NSObject, CLLocationManagerDelegate {
    private let manager = CLLocationManager()
    private var continuation: CheckedContinuation<CLLocation?, Never>?

    override init() {
        super.init()
        manager.delegate = self
        manager.desiredAccuracy = kCLLocationAccuracyKilometer
    }

    /// nil se negado, sem sinal ou coordenada invalida. O nome cai para as coordenadas sem geocoder.
    func current() async -> CurrentPlace? {
        guard let loc = await read(), LocationRules.isValidCoordinate(lat: loc.coordinate.latitude, lon: loc.coordinate.longitude) else { return nil }
        let lat = loc.coordinate.latitude, lon = loc.coordinate.longitude
        var name = ""
        if let p = try? await CLGeocoder().reverseGeocodeLocation(loc).first {
            name = LocationRules.placeName(locality: p.locality, adminArea: p.administrativeArea, country: p.country)
        }
        return CurrentPlace(name: name.isEmpty ? LocationRules.coordinateText(lat: lat, lon: lon) : name, lat: lat, lon: lon)
    }

    private func read() async -> CLLocation? {
        if manager.authorizationStatus == .notDetermined { manager.requestWhenInUseAuthorization() }
        return await withCheckedContinuation { c in
            continuation = c
            if manager.authorizationStatus == .denied || manager.authorizationStatus == .restricted { finish(nil); return }
            if manager.authorizationStatus != .notDetermined { manager.requestLocation() }
        }
    }

    private func finish(_ loc: CLLocation?) {
        continuation?.resume(returning: loc)
        continuation = nil
    }

    nonisolated func locationManagerDidChangeAuthorization(_ manager: CLLocationManager) {
        Task { @MainActor in
            switch manager.authorizationStatus {
            case .authorizedWhenInUse, .authorizedAlways: if self.continuation != nil { manager.requestLocation() }
            case .denied, .restricted: self.finish(nil)
            default: break
            }
        }
    }

    nonisolated func locationManager(_ manager: CLLocationManager, didUpdateLocations locations: [CLLocation]) {
        let loc = locations.last
        Task { @MainActor in self.finish(loc) }
    }

    nonisolated func locationManager(_ manager: CLLocationManager, didFailWithError error: Error) {
        Task { @MainActor in self.finish(nil) }
    }
}
