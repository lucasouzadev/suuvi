package app.suuvi

import app.suuvi.domain.WallRules
import java.io.File
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test

class WallFixtureTest {
    private val root = JSONObject(File("../../fixtures/wall.json").readText())

    @Test
    fun cells() {
        val a = root.getJSONArray("cells")
        for (i in 0 until a.length()) {
            val c = a.getJSONObject(i)
            val idx = c.getInt("index")
            assertEquals("col $idx", c.getInt("col"), WallRules.col(idx))
            assertEquals("row $idx", c.getInt("row"), WallRules.row(idx))
            assertEquals("tilt $idx", c.getDouble("tilt"), WallRules.tilt(idx).toDouble(), 1e-6)
        }
    }

    @Test
    fun rows() {
        val a = root.getJSONArray("rows")
        for (i in 0 until a.length()) {
            val c = a.getJSONObject(i)
            assertEquals("count ${c.getInt("count")}", c.getInt("expect"), WallRules.rows(c.getInt("count")))
        }
    }
}
