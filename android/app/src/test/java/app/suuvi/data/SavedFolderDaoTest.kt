package app.suuvi.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

// SDK fixado: o default (targetSdk 36) nao tem android-all resolvivel no runner de CI.
@Config(sdk = [34])
@RunWith(RobolectricTestRunner::class)
class SavedFolderDaoTest {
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
    fun editPersistsNamePlaceAndBaseDate() = runBlocking {
        dao.insertSavedFolder(SavedFolder(id = "f1", name = "Minha coleção", place = "", baseEpochDay = 20315))
        dao.updateSavedFolder(id = "f1", name = "Cafés", place = "Lisboa", baseEpochDay = 20400)
        val f = dao.savedFolder("f1")
        assertNotNull(f)
        assertEquals("Cafés", f!!.name)
        assertEquals("Lisboa", f.place)
        assertEquals(20400L, f.baseEpochDay)
    }
}
