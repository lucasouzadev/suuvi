package app.suuvi

import app.suuvi.domain.FolderItem
import app.suuvi.domain.FolderRules
import java.io.File
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test

class FolderFixtureTest {
    @Test
    fun order() {
        val cases = JSONObject(File("../../fixtures/folders.json").readText()).getJSONArray("order")
        for (i in 0 until cases.length()) {
            val c = cases.getJSONObject(i)
            val items = c.getJSONArray("items").let { a ->
                List(a.length()) {
                    val e = a.getJSONObject(it)
                    FolderItem("$it", e.getString("name"), "", "", 0, e.getLong("lastUsed"))
                }
            }
            val expect = c.getJSONArray("expect").let { a -> List(a.length()) { a.getString(it) } }
            assertEquals(c.getString("name"), expect, FolderRules.ordered(items).map { it.name })
        }
    }

    @Test
    fun thumbnail() {
        val cases = JSONObject(File("../../fixtures/folders.json").readText()).getJSONArray("thumbnail")
        for (i in 0 until cases.length()) {
            val c = cases.getJSONObject(i)
            val pieces = c.getJSONArray("pieces").let { a ->
                List(a.length()) { val e = a.getJSONObject(it); e.getLong("createdAt") to e.getString("imagePath") }
            }
            assertEquals(c.getString("name"), c.getString("expect"), FolderRules.thumbnail(pieces).orEmpty())
        }
    }

    @Test
    fun lastUsed() {
        val cases = JSONObject(File("../../fixtures/folders.json").readText()).getJSONArray("lastUsed")
        for (i in 0 until cases.length()) {
            val c = cases.getJSONObject(i)
            val days = c.getJSONArray("days").let { a -> (0 until a.length()).map { a.getLong(it) } }
            assertEquals(c.getString("name"), c.getLong("expect"), FolderRules.lastUsed(c.getLong("base"), days))
        }
    }
}
