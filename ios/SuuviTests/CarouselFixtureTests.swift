import XCTest
@testable import Suuvi

final class CarouselFixtureTests: XCTestCase {
    private struct Dist: Decodable { let name: String; let distance: Double; let expect: Double }
    private struct Off: Decodable { let name: String; let offset: Double; let expect: Double }
    private struct Prog: Decodable { let name: String; let index: Int; let count: Int; let expect: Double }
    private struct Mode: Decodable { let name: String; let stored: String; let expect: String }
    private struct Fixture: Decodable { let scale: [Dist]; let opacity: [Dist]; let yaw: [Off]; let progress: [Prog]; let viewMode: [Mode] }
    private let eps = 1e-9

    private func load() throws -> Fixture {
        let url = URL(fileURLWithPath: #filePath)
            .deletingLastPathComponent().deletingLastPathComponent().deletingLastPathComponent()
            .appendingPathComponent("fixtures/carousel.json")
        return try JSONDecoder().decode(Fixture.self, from: Data(contentsOf: url))
    }

    func testScale() throws {
        for c in try load().scale { XCTAssertEqual(CarouselRules.scale(distance: c.distance), c.expect, accuracy: eps, c.name) }
    }

    func testOpacity() throws {
        for c in try load().opacity { XCTAssertEqual(CarouselRules.opacity(distance: c.distance), c.expect, accuracy: eps, c.name) }
    }

    func testYaw() throws {
        for c in try load().yaw { XCTAssertEqual(CarouselRules.yaw(offset: c.offset), c.expect, accuracy: eps, c.name) }
    }

    func testProgress() throws {
        for c in try load().progress { XCTAssertEqual(CarouselRules.progress(index: c.index, count: c.count), c.expect, accuracy: eps, c.name) }
    }

    func testViewMode() throws {
        for c in try load().viewMode { XCTAssertEqual(CarouselRules.viewMode(stored: c.stored.isEmpty ? nil : c.stored), c.expect, c.name) }
    }
}
