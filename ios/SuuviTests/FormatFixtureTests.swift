import XCTest
@testable import Suuvi

final class FormatFixtureTests: XCTestCase {
    private struct Expect: Decodable {
        let cropX: Int, cropY: Int, side: Int, cardW: Int, cardH: Int, margin: Int, bottom: Int, radius: Int
    }
    private struct PolaroidCase: Decodable { let name: String; let width: Int; let height: Int; let expect: Expect? }
    private struct NormalizeCase: Decodable { let stored: String; let expect: String }
    private struct Fixture: Decodable { let polaroid: [PolaroidCase]; let normalize: [NormalizeCase] }

    private func load() throws -> Fixture {
        let url = URL(fileURLWithPath: #filePath)
            .deletingLastPathComponent().deletingLastPathComponent().deletingLastPathComponent()
            .appendingPathComponent("fixtures/format.json")
        return try JSONDecoder().decode(Fixture.self, from: Data(contentsOf: url))
    }

    func testPolaroid() throws {
        for c in try load().polaroid {
            let got = FormatRules.polaroid(width: c.width, height: c.height)
            guard let e = c.expect else { XCTAssertNil(got, c.name); continue }
            XCTAssertEqual(got, PolaroidLayout(cropX: e.cropX, cropY: e.cropY, side: e.side, cardW: e.cardW, cardH: e.cardH,
                                               margin: e.margin, bottom: e.bottom, radius: e.radius), c.name)
        }
    }

    func testNormalize() throws {
        for c in try load().normalize {
            XCTAssertEqual(FormatRules.normalize(stored: c.stored.isEmpty ? nil : c.stored), c.expect, c.stored)
        }
    }
}
