package app.suuvi

import app.suuvi.domain.MeshRules
import app.suuvi.domain.PrismMesh
import app.suuvi.domain.Vertex3
import app.suuvi.domain.SampleShape
import app.suuvi.domain.ViewerRules
import java.io.File
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ViewerFixtureTest {
    private val root = JSONObject(File("../../fixtures/viewer.json").readText())

    @Test
    fun drag() {
        val cases = root.getJSONArray("drag")
        for (i in 0 until cases.length()) {
            val c = cases.getJSONObject(i)
            val e = c.getJSONArray("expect")
            val r = ViewerRules.drag(c.getDouble("yaw"), c.getDouble("pitch"), c.getDouble("dx"), c.getDouble("dy"))
            assertEquals(c.getString("name"), e.getDouble(0), r.first, 1e-9)
            assertEquals(c.getString("name"), e.getDouble(1), r.second, 1e-9)
        }
    }

    @Test
    fun zoom() {
        val cases = root.getJSONArray("zoom")
        for (i in 0 until cases.length()) {
            val c = cases.getJSONObject(i)
            assertEquals(c.getString("name"), c.getDouble("expect"), ViewerRules.zoom(c.getDouble("scale"), c.getDouble("pinch")), 1e-9)
        }
    }

    @Test
    fun frontAffine() {
        val cases = root.getJSONArray("frontAffine")
        for (i in 0 until cases.length()) {
            val c = cases.getJSONObject(i)
            val size = c.getJSONArray("size"); val fr = c.getJSONArray("frame"); val tex = c.getJSONObject("tex")
            val got = ViewerRules.frontAffine(
                c.getDouble("yaw"), c.getDouble("pitch"), c.getDouble("scale"), size.getDouble(0), size.getDouble(1),
                DoubleArray(4) { fr.getDouble(it) }, tex.getInt("step"), tex.getInt("ox"), tex.getInt("oy"), c.optInt("unit", 16),
            )
            val e = c.getJSONArray("expect")
            for (k in 0 until 6) assertEquals(c.getString("name"), e.getDouble(k), got[k], 1e-6)
        }
    }

    private fun nums(a: org.json.JSONArray) = DoubleArray(a.length()) { a.getDouble(it) }
    private fun ints(a: org.json.JSONArray) = IntArray(a.length()) { a.getInt(it) }

    @Test
    fun planeAffine() {
        val cases = root.getJSONArray("planeAffine")
        for (i in 0 until cases.length()) {
            val c = cases.getJSONObject(i)
            val size = c.getJSONArray("size")
            val got = ViewerRules.planeAffine(
                c.getDouble("yaw"), c.getDouble("pitch"), c.getDouble("scale"), size.getDouble(0), size.getDouble(1),
                nums(c.getJSONArray("frame")), nums(c.getJSONArray("plane")),
            )
            val e = c.getJSONArray("expect")
            assertEquals(c.getString("name"), 6, got.size)
            for (k in 0 until 6) assertEquals(c.getString("name"), e.getDouble(k), got[k], 1e-6)
        }
    }

    @Test
    fun backPlane() {
        val cases = root.getJSONArray("backPlane")
        for (i in 0 until cases.length()) {
            val c = cases.getJSONObject(i)
            val got = ViewerRules.backPlane(ints(c.getJSONArray("box")), nums(c.getJSONArray("bounds")), c.getDouble("z"))
            val e = c.getJSONArray("expect")
            assertEquals(c.getString("name"), 9, got.size)
            for (k in 0 until 9) assertEquals(c.getString("name"), e.getDouble(k), got[k], 1e-9)
        }
    }

    @Test
    fun sidePlane() {
        val cases = root.getJSONArray("sidePlane")
        for (i in 0 until cases.length()) {
            val c = cases.getJSONObject(i)
            val got = ViewerRules.sidePlane(
                c.getBoolean("left"), ints(c.getJSONArray("box")), nums(c.getJSONArray("yRange")), c.getDouble("x"), nums(c.getJSONArray("zRange")),
            )
            val e = c.getJSONArray("expect")
            assertEquals(c.getString("name"), 9, got.size)
            for (k in 0 until 9) assertEquals(c.getString("name"), e.getDouble(k), got[k], 1e-9)
        }
    }

    @Test
    fun region() {
        val cases = root.getJSONArray("region")
        for (i in 0 until cases.length()) {
            val c = cases.getJSONObject(i)
            val got = ViewerRules.region(ints(c.getJSONArray("tri")), c.getInt("ring"), c.getInt("rings"), c.getDouble("nx"))
            assertEquals(c.getString("name"), c.getString("expect"), got)
        }
    }

    @Test
    fun framing() {
        val cases = root.getJSONArray("framing")
        for (i in 0 until cases.length()) {
            val c = cases.getJSONObject(i)
            val vs = c.getJSONArray("vertices")
            val m = PrismMesh((0 until vs.length()).map { k -> val v = vs.getJSONArray(k); Vertex3(v.getInt(0), v.getInt(1), v.getInt(2)) }, emptyList())
            val f = ViewerRules.framing(m)
            val e = c.getJSONArray("expect")
            for (k in 0 until 4) assertEquals(c.getString("name"), e.getDouble(k), f[k], 1e-9)
        }
    }

    @Test
    fun sampleShapeIsClosedMesh() {
        val m = SampleShape.coinMesh()
        assertTrue(m.triangles.size > 20)
        assertTrue(MeshRules.isClosed(m))
        assertTrue(MeshRules.volume6Long(m) > 0)
    }
}
