package app.suuvi

import app.suuvi.domain.FaceMask
import app.suuvi.domain.IPoint
import app.suuvi.domain.KindRules
import app.suuvi.domain.MeshRules
import app.suuvi.domain.SolidPlanner
import app.suuvi.domain.ViewerRules
import java.io.File
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class KindFixtureTest {
    private val root = JSONObject(File("../../fixtures/kind.json").readText())

    private fun kind(c: JSONObject): String? = if (c.isNull("kind")) null else c.getString("kind")
    private fun ints(a: JSONArray): List<Int> = (0 until a.length()).map { a.getInt(it) }
    private fun strings(a: JSONArray): List<String> = (0 until a.length()).map { a.getString(it) }
    private fun doubles(a: JSONArray): DoubleArray = DoubleArray(a.length()) { a.getDouble(it) }
    private fun points(a: JSONArray): List<IPoint> = (0 until a.length()).map { IPoint(a.getJSONArray(it).getInt(0), a.getJSONArray(it).getInt(1)) }
    private fun each(key: String, f: (JSONObject) -> Unit) { val a = root.getJSONArray(key); for (i in 0 until a.length()) f(a.getJSONObject(i)) }

    @Test fun roles() = each("roles") { assertEquals("${kind(it)}", strings(it.getJSONArray("expect")), KindRules.roles(kind(it))) }

    @Test fun maxFaces() = each("maxFaces") { assertEquals("${kind(it)}", it.getInt("expect"), KindRules.maxFaces(kind(it))) }

    @Test fun index() = each("index") {
        val expect = if (it.isNull("expect")) null else it.getInt("expect")
        assertEquals("${kind(it)} ${it.getString("role")}", expect, KindRules.index(kind(it), it.getString("role"), it.getInt("count")))
    }

    @Test fun depth() = each("depth") {
        val expect = if (it.isNull("expect")) null else it.getInt("expect")
        assertEquals("${kind(it)}", expect, KindRules.depth(kind(it), it.getInt("w"), it.getInt("h")))
    }

    @Test fun depthSides() = each("depthSides") {
        assertEquals("${kind(it)} ${it.getInt("count")}", ints(it.getJSONArray("expect")), KindRules.depthSides(kind(it), it.getInt("count")))
    }

    @Test fun fullFrame() = each("fullFrame") { assertEquals("${kind(it)}", it.getBoolean("expect"), KindRules.acceptsFullFrame(kind(it))) }

    @Test fun ellipse() {
        val c = root.getJSONObject("ellipse"); val b = ints(c.getJSONArray("box"))
        assertEquals(points(c.getJSONArray("expect")), KindRules.ellipse(b[0], b[1], b[2], b[3], c.getInt("step")))
    }

    @Test fun roundRect() {
        val c = root.getJSONObject("roundRect"); val b = ints(c.getJSONArray("box"))
        assertEquals(points(c.getJSONArray("expect")), KindRules.roundRect(b[0], b[1], b[2], b[3], c.getInt("r"), c.getInt("step")))
    }

    @Test fun solid() {
        val square = listOf(IPoint(-10, -15), IPoint(10, -15), IPoint(10, 15), IPoint(-10, 15))
        each("solid") {
            val name = "${kind(it)} smooth=${it.getBoolean("smooth")}"
            val m = KindRules.solid(kind(it), square, 5, it.getBoolean("smooth"))!!
            assertEquals(name, it.getInt("vertices"), m.vertices.size)
            assertEquals(name, it.getInt("triangles"), m.triangles.size)
            val b = listOf(m.vertices.minOf { v -> v.x }, m.vertices.minOf { v -> v.y }, m.vertices.minOf { v -> v.z },
                m.vertices.maxOf { v -> v.x }, m.vertices.maxOf { v -> v.y }, m.vertices.maxOf { v -> v.z })
            assertEquals(name, ints(it.getJSONArray("bounds")), b)
            assertEquals(name, it.getBoolean("closed"), MeshRules.isClosed(m))
            assertEquals(name, it.getBoolean("volumePositive"), MeshRules.volume6Long(m) > 0)
        }
    }

    @Test fun topPlane() = each("topPlane") {
        val p = ViewerRules.topPlane(it.getBoolean("top"), ints(it.getJSONArray("box")).toIntArray(), doubles(it.getJSONArray("xRange")),
            it.getDouble("y"), doubles(it.getJSONArray("zRange")))
        assertArrayEquals(doubles(it.getJSONArray("expect")), p, 1e-9)
    }

    @Test fun region() = each("region") {
        val r = ViewerRules.region(ints(it.getJSONArray("tri")).toIntArray(), it.getInt("ring"), it.getInt("rings"), it.getDouble("nx"), it.getDouble("ny"))
        assertEquals(it.getString("expect"), r)
    }

    private fun str(c: JSONObject, key: String): String? = if (c.isNull(key)) null else c.getString(key)

    @Test fun back() {
        val b = root.getJSONObject("back")
        val mark = b.getJSONArray("mark")
        for (i in 0 until mark.length()) {
            val c = mark.getJSONObject(i)
            assertEquals("${kind(c)}", str(c, "expect"), KindRules.backMark(kind(c)))
        }
        val size = b.getJSONArray("size")
        for (i in 0 until size.length()) {
            val c = size.getJSONObject(i)
            assertEquals(ints(c.getJSONArray("expect")), KindRules.backSize(c.getInt("dx"), c.getInt("dy")).toList())
        }
        val shapes = b.getJSONArray("shapes")
        for (i in 0 until shapes.length()) {
            val c = shapes.getJSONObject(i); val e = c.getJSONArray("expect")
            val want = (0 until e.length()).map { ints(e.getJSONArray(it)) }
            assertEquals("${str(c, "mark")}", want, KindRules.markShapes(str(c, "mark"), c.getInt("w"), c.getInt("h")).map { it.toList() })
        }
        val planned = b.getJSONArray("planned")
        for (i in 0 until planned.length()) {
            val c = planned.getJSONObject(i); val w = c.getInt("w"); val h = c.getInt("h")
            val plan = SolidPlanner.plan(kind(c), listOf(FaceMask(IntArray(w * h) { 255 }, w, h)), true)!!
            assertEquals("${kind(c)}", str(c, "mark"), plan.back?.mark)
            if (!c.isNull("mark")) assertEquals("${kind(c)}", ints(c.getJSONArray("size")), listOf(plan.back!!.width, plan.back!!.height))
        }
    }

    @Test fun options() {
        val o = root.getJSONObject("options")
        assertEquals(strings(o.getJSONArray("list")), KindRules.options)
        val cases = o.getJSONArray("cases")
        for (i in 0 until cases.length()) {
            val c = cases.getJSONObject(i); val opt = if (c.isNull("option")) null else c.getString("option")
            assertEquals("$opt", c.getString("normalized"), KindRules.option(opt))
            assertEquals("$opt", c.getString("kind"), KindRules.kindOf(opt))
            assertEquals("$opt", c.getString("format"), KindRules.formatOf(opt))
        }
        val of = o.getJSONArray("optionOf")
        for (i in 0 until of.length()) {
            val c = of.getJSONObject(i)
            val f = if (c.isNull("format")) null else c.getString("format")
            assertEquals("${kind(c)} $f", c.getString("expect"), KindRules.optionOf(kind(c), f))
        }
    }
}
