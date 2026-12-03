import XCTest
@testable import Suuvi

/// fixtures/kind.json: mesmas regras de tipo de objeto que o Android (KindFixtureTest.kt).
final class KindFixtureTests: XCTestCase {
    private struct Roles: Decodable { let kind: String?; let expect: [String] }
    private struct MaxFaces: Decodable { let kind: String?; let expect: Int }
    private struct Index: Decodable { let kind: String?; let role: String; let count: Int; let expect: Int? }
    private struct Depth: Decodable { let kind: String?; let w: Int; let h: Int; let expect: Int? }
    private struct Sides: Decodable { let kind: String?; let count: Int; let expect: [Int] }
    private struct Full: Decodable { let kind: String?; let expect: Bool }
    private struct Ellipse: Decodable { let box: [Int]; let step: Int; let expect: [[Int]] }
    private struct Round: Decodable { let box: [Int]; let r: Int; let step: Int; let expect: [[Int]] }
    private struct Solid: Decodable {
        let kind: String?; let smooth: Bool; let vertices: Int; let triangles: Int; let bounds: [Int]
        let closed: Bool; let volumePositive: Bool
    }
    private struct Top: Decodable { let top: Bool; let box: [Int]; let xRange: [Double]; let y: Double; let zRange: [Double]; let expect: [Double] }
    private struct Region: Decodable { let tri: [Int]; let ring: Int; let rings: Int; let nx: Double; let ny: Double; let expect: String }
    private struct OptionCase: Decodable { let option: String?; let normalized: String; let kind: String; let format: String }
    private struct OptionOf: Decodable { let kind: String?; let format: String?; let expect: String }
    private struct Options: Decodable { let list: [String]; let cases: [OptionCase]; let optionOf: [OptionOf] }
    private struct BackMark: Decodable { let kind: String?; let expect: String? }
    private struct BackSize: Decodable { let dx: Int; let dy: Int; let expect: [Int] }
    private struct BackShapes: Decodable { let mark: String?; let w: Int; let h: Int; let expect: [[Int]] }
    private struct Planned: Decodable { let kind: String?; let w: Int; let h: Int; let mark: String?; let size: [Int]? }
    private struct Back: Decodable { let mark: [BackMark]; let size: [BackSize]; let shapes: [BackShapes]; let planned: [Planned] }
    private struct Fixture: Decodable {
        let options: Options; let back: Back
        let roles: [Roles]; let maxFaces: [MaxFaces]; let index: [Index]; let depth: [Depth]; let depthSides: [Sides]
        let fullFrame: [Full]; let ellipse: Ellipse; let roundRect: Round; let solid: [Solid]; let topPlane: [Top]; let region: [Region]
    }

    private func load() throws -> Fixture {
        let url = URL(fileURLWithPath: #filePath)
            .deletingLastPathComponent().deletingLastPathComponent().deletingLastPathComponent()
            .appendingPathComponent("fixtures/kind.json")
        return try JSONDecoder().decode(Fixture.self, from: Data(contentsOf: url))
    }

    private func pts(_ a: [[Int]]) -> [IPoint] { a.map { IPoint(x: $0[0], y: $0[1]) } }

    func testRoles() throws { for c in try load().roles { XCTAssertEqual(KindRules.roles(c.kind), c.expect, "\(c.kind ?? "nil")") } }

    func testMaxFaces() throws { for c in try load().maxFaces { XCTAssertEqual(KindRules.maxFaces(c.kind), c.expect) } }

    func testIndex() throws {
        for c in try load().index { XCTAssertEqual(KindRules.index(c.kind, role: c.role, count: c.count), c.expect, "\(c.kind ?? "nil") \(c.role)") }
    }

    func testDepth() throws { for c in try load().depth { XCTAssertEqual(KindRules.depth(c.kind, w: c.w, h: c.h), c.expect) } }

    func testDepthSides() throws { for c in try load().depthSides { XCTAssertEqual(KindRules.depthSides(c.kind, count: c.count), c.expect) } }

    func testFullFrame() throws { for c in try load().fullFrame { XCTAssertEqual(KindRules.acceptsFullFrame(c.kind), c.expect) } }

    func testEllipse() throws {
        let c = try load().ellipse
        XCTAssertEqual(KindRules.ellipse(x0: c.box[0], y0: c.box[1], x1: c.box[2], y1: c.box[3], step: c.step), pts(c.expect))
    }

    func testRoundRect() throws {
        let c = try load().roundRect
        XCTAssertEqual(KindRules.roundRect(x0: c.box[0], y0: c.box[1], x1: c.box[2], y1: c.box[3], r: c.r, step: c.step), pts(c.expect))
    }

    func testSolid() throws {
        let square = [IPoint(x: -10, y: -15), IPoint(x: 10, y: -15), IPoint(x: 10, y: 15), IPoint(x: -10, y: 15)]
        for c in try load().solid {
            let name = "\(c.kind ?? "nil") smooth=\(c.smooth)"
            let m = try XCTUnwrap(KindRules.solid(c.kind, points: square, gridDepth: 5, smooth: c.smooth), name)
            XCTAssertEqual(m.vertices.count, c.vertices, name)
            XCTAssertEqual(m.triangles.count, c.triangles, name)
            let v = m.vertices
            XCTAssertEqual([v.map(\.x).min()!, v.map(\.y).min()!, v.map(\.z).min()!, v.map(\.x).max()!, v.map(\.y).max()!, v.map(\.z).max()!],
                           c.bounds, name)
            XCTAssertEqual(MeshRules.isClosed(m), c.closed, name)
            XCTAssertEqual(MeshRules.volume6(m) > 0, c.volumePositive, name)
        }
    }

    func testTopPlane() throws {
        for c in try load().topPlane {
            let p = ViewerRules.topPlane(top: c.top, box: c.box, xRange: c.xRange, y: c.y, zRange: c.zRange)
            XCTAssertEqual(p.count, c.expect.count)
            for (a, b) in zip(p, c.expect) { XCTAssertEqual(a, b, accuracy: 1e-9) }
        }
    }

    func testRegion() throws {
        for c in try load().region {
            XCTAssertEqual(ViewerRules.region(tri: c.tri, ring: c.ring, rings: c.rings, nx: c.nx, ny: c.ny), c.expect)
        }
    }

    func testBack() throws {
        let b = try load().back
        for c in b.mark { XCTAssertEqual(KindRules.backMark(c.kind), c.expect, "\(c.kind ?? "nil")") }
        for c in b.size { XCTAssertEqual(KindRules.backSize(dx: c.dx, dy: c.dy), c.expect) }
        for c in b.shapes { XCTAssertEqual(KindRules.markShapes(c.mark, w: c.w, h: c.h), c.expect, "\(c.mark ?? "nil")") }
        for c in b.planned {
            let mask = FaceMask(alpha: [UInt8](repeating: 255, count: c.w * c.h), width: c.w, height: c.h)
            let plan = try XCTUnwrap(SolidPlanner.plan(kind: c.kind, faces: [mask], smooth: true))
            XCTAssertEqual(plan.back?.mark, c.mark, "\(c.kind ?? "nil")")
            if c.mark != nil { XCTAssertEqual(plan.back.map { [$0.width, $0.height] }, c.size) }
        }
    }

    func testOptions() throws {
        let o = try load().options
        XCTAssertEqual(KindRules.options, o.list)
        for c in o.cases {
            XCTAssertEqual(KindRules.option(c.option), c.normalized, "\(c.option ?? "nil")")
            XCTAssertEqual(KindRules.kindOf(option: c.option), c.kind)
            XCTAssertEqual(KindRules.formatOf(option: c.option), c.format)
        }
        for c in o.optionOf { XCTAssertEqual(KindRules.optionOf(kind: c.kind, format: c.format), c.expect) }
    }
}
