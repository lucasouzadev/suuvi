import XCTest
import SwiftData
@testable import Suuvi

final class SavedPieceFormatTests: XCTestCase {
    private func context() throws -> ModelContext {
        let container = try ModelContainer(for: SavedPiece.self, configurations: ModelConfiguration(isStoredInMemoryOnly: true))
        return ModelContext(container)
    }

    func testPolaroidFormatIsStored() throws {
        let context = try context()
        context.insert(SavedPiece(folderId: "f1", number: 1, title: "Praia", place: "lisboa", tag: nil, format: "polaroid"))
        try context.save()
        let stored = try context.fetch(FetchDescriptor<SavedPiece>()).first
        XCTAssertEqual(stored?.format, "polaroid")
        XCTAssertEqual(FormatRules.normalize(stored: stored?.format), "polaroid")
    }

    func testPieceWithoutFormatKeepsNilAndReadsAsCutout() throws {
        let context = try context()
        context.insert(SavedPiece(folderId: "f1", number: 2, title: "Cha", place: "lisboa", tag: nil))
        try context.save()
        let stored = try context.fetch(FetchDescriptor<SavedPiece>()).first
        XCTAssertNil(stored?.format)
        XCTAssertEqual(FormatRules.normalize(stored: stored?.format), "cutout")
    }

    func testKindIsStoredAndOldPieceHasNone() throws {
        let context = try context()
        context.insert(SavedPiece(folderId: "f1", number: 3, title: "Dado", place: "lisboa", tag: nil, kind: "cube"))
        context.insert(SavedPiece(folderId: "f1", number: 4, title: "Antiga", place: "lisboa", tag: nil))
        try context.save()
        let all = try context.fetch(FetchDescriptor<SavedPiece>())
        XCTAssertEqual(all.first { $0.number == 3 }?.kind, "cube")
        XCTAssertNil(all.first { $0.number == 4 }?.kind)
    }
}
