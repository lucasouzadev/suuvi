import XCTest
@testable import Suuvi

final class SolidFixtureTests: XCTestCase {
    private struct SideCase: Decodable { let count: Int; let expect: [Int] }
    private struct DepthCase: Decodable { let name: String; let frontHeight: Int; let sides: [[Int]]; let expect: Int? }
    private struct BackCase: Decodable { let name: String; let count: Int; let expect: Int? }
    private struct Fixture: Decodable { let sides: [SideCase]; let depth: [DepthCase]; let back: [BackCase] }

    private func load() throws -> Fixture {
        let url = URL(fileURLWithPath: #filePath)
            .deletingLastPathComponent().deletingLastPathComponent().deletingLastPathComponent()
            .appendingPathComponent("fixtures/solid.json")
        return try JSONDecoder().decode(Fixture.self, from: Data(contentsOf: url))
    }

    func testSides() throws {
        for c in try load().sides {
            XCTAssertEqual(SolidRules.sideIndices(count: c.count), c.expect, "count \(c.count)")
        }
    }

    func testDepth() throws {
        for c in try load().depth {
            XCTAssertEqual(SolidRules.depth(frontHeight: c.frontHeight, sides: c.sides), c.expect, c.name)
        }
    }

    func testBack() throws {
        for c in try load().back { XCTAssertEqual(SolidRules.backIndex(count: c.count), c.expect, c.name) }
    }
}
