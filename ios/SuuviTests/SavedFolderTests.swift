import XCTest
import SwiftData
@testable import Suuvi

final class SavedFolderTests: XCTestCase {
    func testEditPersistsNamePlaceAndBaseDate() throws {
        let container = try ModelContainer(for: SavedFolder.self, configurations: ModelConfiguration(isStoredInMemoryOnly: true))
        let context = ModelContext(container)
        let folder = SavedFolder(id: "f1", name: "Minha coleção", place: "", baseEpochDay: 20315)
        context.insert(folder)
        folder.name = "Cafés"
        folder.place = "Lisboa"
        folder.baseEpochDay = 20400
        try context.save()
        let stored = try context.fetch(FetchDescriptor<SavedFolder>(predicate: #Predicate { $0.id == "f1" })).first
        XCTAssertEqual(stored?.name, "Cafés")
        XCTAssertEqual(stored?.place, "Lisboa")
        XCTAssertEqual(stored?.baseEpochDay, 20400)
    }
}
