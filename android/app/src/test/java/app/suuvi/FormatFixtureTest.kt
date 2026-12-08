package app.suuvi

import app.suuvi.domain.FormatRules
import java.io.File
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FormatFixtureTest {
    private val root = JSONObject(File("../../fixtures/format.json").readText())

    @Test
    fun polaroid() {
        val a = root.getJSONArray("polaroid")
        for (i in 0 until a.length()) {
            val c = a.getJSONObject(i)
            val got = FormatRules.polaroid(c.getInt("width"), c.getInt("height"))
            if (c.isNull("expect")) { assertNull(c.getString("name"), got); continue }
            val e = c.getJSONObject("expect")
            val n = c.getString("name")
            assertEquals(n, e.getInt("cropX"), got!!.cropX)
            assertEquals(n, e.getInt("cropY"), got.cropY)
            assertEquals(n, e.getInt("side"), got.side)
            assertEquals(n, e.getInt("cardW"), got.cardW)
            assertEquals(n, e.getInt("cardH"), got.cardH)
            assertEquals(n, e.getInt("margin"), got.margin)
            assertEquals(n, e.getInt("bottom"), got.bottom)
            assertEquals(n, e.getInt("radius"), got.radius)
        }
    }

    @Test
    fun normalize() {
        val a = root.getJSONArray("normalize")
        for (i in 0 until a.length()) {
            val c = a.getJSONObject(i)
            assertEquals(c.getString("stored"), c.getString("expect"), FormatRules.normalize(c.getString("stored").ifEmpty { null }))
        }
    }
}
