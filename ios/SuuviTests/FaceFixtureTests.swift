import XCTest
@testable import Suuvi

final class FaceFixtureTests: XCTestCase {
    private struct Enc: Decodable { let name: String; let faces: [String]; let expect: String? }
    private struct Dec: Decodable { let name: String; let text: String?; let expect: [String] }
    private struct From: Decodable { let name: String; let cutouts: [String?]; let photos: [String]; let expect: [String] }
    private struct Cov: Decodable { let name: String; let faces: [String]; let expect: String? }
    private struct Add: Decodable { let name: String; let faces: [String]; let path: String; let expect: [String] }
    private struct Rem: Decodable { let name: String; let faces: [String]; let index: Int; let expect: [String] }
    private struct Mov: Decodable { let name: String; let faces: [String]; let from: Int; let to: Int; let expect: [String] }
    private struct Rep: Decodable { let name: String; let faces: [String]; let index: Int; let path: String; let expect: [String] }
    private struct Act: Decodable { let name: String; let index: Int; let count: Int; let expect: [String] }
    private struct Fixture: Decodable {
        let max: Int; let encode: [Enc]; let decode: [Dec]; let fromCapture: [From]; let cover: [Cov]
        let add: [Add]; let remove: [Rem]; let move: [Mov]; let replace: [Rep]; let actions: [Act]
    }

    private func load() throws -> Fixture {
        let url = URL(fileURLWithPath: #filePath)
            .deletingLastPathComponent().deletingLastPathComponent().deletingLastPathComponent()
            .appendingPathComponent("fixtures/faces.json")
        return try JSONDecoder().decode(Fixture.self, from: Data(contentsOf: url))
    }

    func testMax() throws { XCTAssertEqual(try load().max, FaceRules.max) }
    func testEncode() throws { for c in try load().encode { XCTAssertEqual(FaceRules.encode(c.faces), c.expect, c.name) } }
    func testDecode() throws { for c in try load().decode { XCTAssertEqual(FaceRules.decode(c.text), c.expect, c.name) } }
    func testFromCapture() throws { for c in try load().fromCapture { XCTAssertEqual(FaceRules.fromCapture(cutouts: c.cutouts, photos: c.photos), c.expect, c.name) } }
    func testCover() throws { for c in try load().cover { XCTAssertEqual(FaceRules.cover(c.faces), c.expect, c.name) } }
    func testAdd() throws { for c in try load().add { XCTAssertEqual(FaceRules.add(c.faces, path: c.path), c.expect, c.name) } }
    func testRemove() throws { for c in try load().remove { XCTAssertEqual(FaceRules.remove(c.faces, index: c.index), c.expect, c.name) } }
    func testMove() throws { for c in try load().move { XCTAssertEqual(FaceRules.move(c.faces, from: c.from, to: c.to), c.expect, c.name) } }
    func testActions() throws { for c in try load().actions { XCTAssertEqual(FaceRules.actions(index: c.index, count: c.count), c.expect, c.name) } }
    func testReplace() throws { for c in try load().replace { XCTAssertEqual(FaceRules.replace(c.faces, index: c.index, path: c.path), c.expect, c.name) } }
}
