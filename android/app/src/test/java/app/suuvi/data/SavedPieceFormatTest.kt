package app.suuvi.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import app.suuvi.domain.FormatRules
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

// SDK fixado: o default (targetSdk 36) nao tem android-all resolvivel no runner de CI.
@Config(sdk = [34])
@RunWith(RobolectricTestRunner::class)
class SavedPieceFormatTest {
    private lateinit var db: SuuviDatabase
    private lateinit var dao: SuuviDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), SuuviDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.dao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun polaroidFormatIsStored() = runBlocking {
        dao.insertSavedPiece(SavedPiece("p1", "f1", 1, "Praia", "lisboa", null, "🪙", null, 1L, format = "polaroid"))
        val p = dao.savedPiece("p1")
        assertNotNull(p)
        assertEquals("polaroid", p!!.format)
        assertEquals("polaroid", FormatRules.normalize(p.format))
    }

    @Test
    fun pieceWithoutFormatKeepsNullAndReadsAsCutout() = runBlocking {
        dao.insertSavedPiece(SavedPiece("p2", "f1", 2, "Cha", "lisboa", null, "🪙", null, 2L))
        val p = dao.savedPiece("p2")
        assertNotNull(p)
        assertNull(p!!.format)
        assertEquals("cutout", FormatRules.normalize(p.format))
    }
}
