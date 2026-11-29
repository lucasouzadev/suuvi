import XCTest
@testable import Suuvi

final class LocationFixtureTests: XCTestCase {
    private struct NameCase: Decodable { let name: String; let locality: String; let adminArea: String; let country: String; let expect: String }
    private struct TextCase: Decodable { let name: String; let lat: Double; let lon: Double; let expect: String }
    private struct ValidCase: Decodable { let name: String; let lat: Double; let lon: Double; let expect: Bool }
    private struct Fixture: Decodable { let placeName: [NameCase]; let coordinateText: [TextCase]; let validCoordinate: [ValidCase] }

    private func load() throws -> Fixture {
        let url = URL(fileURLWithPath: #filePath)
            .deletingLastPathComponent().deletingLastPathComponent().deletingLastPathComponent()
            .appendingPathComponent("fixtures/location.json")
        return try JSONDecoder().decode(Fixture.self, from: Data(contentsOf: url))
    }

    func testPlaceName() throws {
        for c in try load().placeName {
            XCTAssertEqual(LocationRules.placeName(locality: c.locality, adminArea: c.adminArea, country: c.country), c.expect, c.name)
        }
    }

    func testCoordinateText() throws {
        for c in try load().coordinateText {
            XCTAssertEqual(LocationRules.coordinateText(lat: c.lat, lon: c.lon), c.expect, c.name)
        }
    }

    func testValidCoordinate() throws {
        for c in try load().validCoordinate {
            XCTAssertEqual(LocationRules.isValidCoordinate(lat: c.lat, lon: c.lon), c.expect, c.name)
        }
    }
}
