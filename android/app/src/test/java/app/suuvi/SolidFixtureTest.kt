package app.suuvi

import app.suuvi.domain.SolidRules
import java.io.File
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test

class SolidFixtureTest {
    private val root = JSONObject(File("../../fixtures/solid.json").readText())

    private fun ints(a: JSONArray): List<Int> = (0 until a.length()).map { a.getInt(it) }

    @Test
    fun sides() {
        val a = root.getJSONArray("sides")
        for (i in 0 until a.length()) {
            val c = a.getJSONObject(i)
            assertEquals("count ${c.getInt("count")}", ints(c.getJSONArray("expect")), SolidRules.sideIndices(c.getInt("count")))
        }
    }

    @Test
    fun depth() {
        val a = root.getJSONArray("depth")
        for (i in 0 until a.length()) {
            val c = a.getJSONObject(i)
            val s = c.getJSONArray("sides")
            val sides = (0 until s.length()).map { ints(s.getJSONArray(it)) }
            val expect = if (c.isNull("expect")) null else c.getInt("expect")
            assertEquals(c.getString("name"), expect, SolidRules.depth(c.getInt("frontHeight"), sides))
        }
    }
    @Test
    fun back() {
        val a = root.getJSONArray("back")
        for (i in 0 until a.length()) {
            val c = a.getJSONObject(i)
            val expect = if (c.isNull("expect")) null else c.getInt("expect")
            assertEquals(c.getString("name"), expect, SolidRules.backIndex(c.getInt("count")))
        }
    }
}
