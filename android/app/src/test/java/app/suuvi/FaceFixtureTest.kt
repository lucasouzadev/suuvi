package app.suuvi

import app.suuvi.domain.FaceRules
import java.io.File
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test

class FaceFixtureTest {
    private val root = JSONObject(File("../../fixtures/faces.json").readText())

    private fun strs(a: JSONArray) = List(a.length()) { a.getString(it) }
    private fun nstrs(a: JSONArray) = List(a.length()) { if (a.isNull(it)) null else a.getString(it) }
    private fun each(key: String, f: (JSONObject) -> Unit) {
        val a = root.getJSONArray(key)
        for (i in 0 until a.length()) f(a.getJSONObject(i))
    }
    private fun nullable(c: JSONObject, k: String) = if (c.isNull(k)) null else c.getString(k)

    @Test fun max() = assertEquals(root.getInt("max"), FaceRules.MAX)
    @Test fun encode() = each("encode") { assertEquals(it.getString("name"), nullable(it, "expect"), FaceRules.encode(strs(it.getJSONArray("faces")))) }
    @Test fun decode() = each("decode") { assertEquals(it.getString("name"), strs(it.getJSONArray("expect")), FaceRules.decode(nullable(it, "text"))) }
    @Test fun fromCapture() = each("fromCapture") {
        assertEquals(it.getString("name"), strs(it.getJSONArray("expect")), FaceRules.fromCapture(nstrs(it.getJSONArray("cutouts")), strs(it.getJSONArray("photos"))))
    }
    @Test fun cover() = each("cover") { assertEquals(it.getString("name"), nullable(it, "expect"), FaceRules.cover(strs(it.getJSONArray("faces")))) }
    @Test fun add() = each("add") { assertEquals(it.getString("name"), strs(it.getJSONArray("expect")), FaceRules.add(strs(it.getJSONArray("faces")), it.getString("path"))) }
    @Test fun remove() = each("remove") { assertEquals(it.getString("name"), strs(it.getJSONArray("expect")), FaceRules.remove(strs(it.getJSONArray("faces")), it.getInt("index"))) }
    @Test fun move() = each("move") { assertEquals(it.getString("name"), strs(it.getJSONArray("expect")), FaceRules.move(strs(it.getJSONArray("faces")), it.getInt("from"), it.getInt("to"))) }
    @Test fun actions() = each("actions") { assertEquals(it.getString("name"), strs(it.getJSONArray("expect")), FaceRules.actions(it.getInt("index"), it.getInt("count"))) }
    @Test fun replace() = each("replace") { assertEquals(it.getString("name"), strs(it.getJSONArray("expect")), FaceRules.replace(strs(it.getJSONArray("faces")), it.getInt("index"), it.getString("path"))) }
}
