import XCTest
@testable import Suuvi

final class ScanRulesTests: XCTestCase {
    func testDurationText() {
        XCTAssertEqual(ScanRules.durationText(seconds: 0), "0 s")
        XCTAssertEqual(ScanRules.durationText(seconds: 42.4), "42 s")
        XCTAssertEqual(ScanRules.durationText(seconds: 59.6), "1 min 00 s")
        XCTAssertEqual(ScanRules.durationText(seconds: 65), "1 min 05 s")
        XCTAssertEqual(ScanRules.durationText(seconds: 600), "10 min 00 s")
    }

    func testDurationTextNegativeAndNaNClampToZero() {
        XCTAssertEqual(ScanRules.durationText(seconds: -5), "0 s")
        XCTAssertEqual(ScanRules.durationText(seconds: .nan), "0 s")
    }
}
