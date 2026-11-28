import XCTest
@testable import Suuvi

final class ViewerFixtureTests: XCTestCase {
    private struct Drag: Decodable { let name: String; let yaw: Double; let pitch: Double; let dx: Double; let dy: Double; let expect: [Double] }
    private struct Zoom: Decodable { let name: String; let scale: Double; let pinch: Double; let expect: Double }
    private struct Framing: Decodable { let name: String; let vertices: [[Int]]; let expect: [Double] }
    private struct Tex: Decodable { let step: Int; let ox: Int; let oy: Int }
    private struct Affine: Decodable {
        let name: String; let yaw: Double; let pitch: Double; let scale: Double
        let size: [Double]; let frame: [Double]; let tex: Tex; let unit: Int?; let expect: [Double]
    }
    private struct PlaneAffine: Decodable {
        let name: String; let yaw: Double; let pitch: Double; let scale: Double
        let size: [Double]; let frame: [Double]; let plane: [Double]; let expect: [Double]
    }
    private struct BackPlane: Decodable { let name: String; let box: [Int]; let bounds: [Double]; let z: Double; let expect: [Double] }
    private struct SidePlane: Decodable {
        let name: String; let left: Bool; let box: [Int]; let yRange: [Double]; let x: Double; let zRange: [Double]; let expect: [Double]
    }
    private struct Region: Decodable { let name: String; let tri: [Int]; let ring: Int; let rings: Int; let nx: Double; let expect: String }
    private struct Fixture: Decodable {
        let drag: [Drag]; let zoom: [Zoom]; let framing: [Framing]; let frontAffine: [Affine]
        let planeAffine: [PlaneAffine]; let backPlane: [BackPlane]; let sidePlane: [SidePlane]; let region: [Region]
    }

    private func load() throws -> Fixture {
        let url = URL(fileURLWithPath: #filePath)
            .deletingLastPathComponent().deletingLastPathComponent().deletingLastPathComponent()
            .appendingPathComponent("fixtures/viewer.json")
        return try JSONDecoder().decode(Fixture.self, from: Data(contentsOf: url))
    }

    func testDrag() throws {
        for c in try load().drag {
            let r = ViewerRules.drag(yaw: c.yaw, pitch: c.pitch, dx: c.dx, dy: c.dy)
            XCTAssertEqual(r.yaw, c.expect[0], accuracy: 1e-9, c.name)
            XCTAssertEqual(r.pitch, c.expect[1], accuracy: 1e-9, c.name)
        }
    }

    func testZoom() throws {
        for c in try load().zoom { XCTAssertEqual(ViewerRules.zoom(scale: c.scale, pinch: c.pinch), c.expect, accuracy: 1e-9, c.name) }
    }

    func testFrontAffine() throws {
        for c in try load().frontAffine {
            let got = ViewerRules.frontAffine(yaw: c.yaw, pitch: c.pitch, scale: c.scale, width: c.size[0], height: c.size[1],
                                              frame: (c.frame[0], c.frame[1], c.frame[2], c.frame[3]), step: c.tex.step, ox: c.tex.ox, oy: c.tex.oy, unit: c.unit ?? 16)
            XCTAssertEqual(got.count, 6, c.name)
            for (g, w) in zip(got, c.expect) { XCTAssertEqual(g, w, accuracy: 1e-6, c.name) }
        }
    }

    func testPlaneAffine() throws {
        for c in try load().planeAffine {
            let got = ViewerRules.planeAffine(yaw: c.yaw, pitch: c.pitch, scale: c.scale, width: c.size[0], height: c.size[1],
                                              frame: (c.frame[0], c.frame[1], c.frame[2], c.frame[3]), plane: c.plane)
            XCTAssertEqual(got.count, 6, c.name)
            for (g, w) in zip(got, c.expect) { XCTAssertEqual(g, w, accuracy: 1e-6, c.name) }
        }
    }

    func testBackPlane() throws {
        for c in try load().backPlane {
            let got = ViewerRules.backPlane(box: c.box, bounds: c.bounds, z: c.z)
            XCTAssertEqual(got.count, 9, c.name)
            for (g, w) in zip(got, c.expect) { XCTAssertEqual(g, w, accuracy: 1e-9, c.name) }
        }
    }

    func testSidePlane() throws {
        for c in try load().sidePlane {
            let got = ViewerRules.sidePlane(left: c.left, box: c.box, yRange: c.yRange, x: c.x, zRange: c.zRange)
            XCTAssertEqual(got.count, 9, c.name)
            for (g, w) in zip(got, c.expect) { XCTAssertEqual(g, w, accuracy: 1e-9, c.name) }
        }
    }

    func testRegion() throws {
        for c in try load().region {
            XCTAssertEqual(ViewerRules.region(tri: c.tri, ring: c.ring, rings: c.rings, nx: c.nx), c.expect, c.name)
        }
    }

    func testFraming() throws {
        for c in try load().framing {
            let m = PrismMesh(vertices: c.vertices.map { Vertex3(x: $0[0], y: $0[1], z: $0[2]) }, triangles: [])
            let f = ViewerRules.framing(m)
            XCTAssertEqual([f.cx, f.cy, f.cz, f.r].count, c.expect.count, c.name)
            for (got, want) in zip([f.cx, f.cy, f.cz, f.r], c.expect) { XCTAssertEqual(got, want, accuracy: 1e-9, c.name) }
        }
    }

    func testSampleShapeIsClosedMesh() {
        let m = SampleShape.coinMesh()
        XCTAssertGreaterThan(m.triangles.count, 20)
        XCTAssertTrue(MeshRules.isClosed(m))
        XCTAssertGreaterThan(MeshRules.volume6(m), 0)
    }
}
