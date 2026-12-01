import XCTest
@testable import Suuvi

final class WallFixtureTests: XCTestCase {
    private struct Cell: Decodable { let index: Int; let col: Int; let row: Int; let tilt: Double }
    private struct Rows: Decodable { let count: Int; let expect: Int }
    private struct Fixture: Decodable { let cells: [Cell]; let rows: [Rows] }

    private func load() throws -> Fixture {
        let url = URL(fileURLWithPath: #filePath)
            .deletingLastPathComponent().deletingLastPathComponent().deletingLastPathComponent()
            .appendingPathComponent("fixtures/wall.json")
        return try JSONDecoder().decode(Fixture.self, from: Data(contentsOf: url))
    }

    func testCells() throws {
        for c in try load().cells {
            XCTAssertEqual(WallRules.col(c.index), c.col, "col \(c.index)")
            XCTAssertEqual(WallRules.row(c.index), c.row, "row \(c.index)")
            XCTAssertEqual(WallRules.tilt(c.index), c.tilt, accuracy: 1e-6, "tilt \(c.index)")
        }
    }

    func testRows() throws {
        for c in try load().rows { XCTAssertEqual(WallRules.rows(c.count), c.expect, "count \(c.count)") }
    }
}
