package app.suuvi

import app.suuvi.domain.CarouselRules
import java.io.File
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test

class CarouselFixtureTest {
    private val root = JSONObject(File("../../fixtures/carousel.json").readText())
    private val eps = 1e-9

    @Test
    fun scale() {
        val a = root.getJSONArray("scale")
        for (i in 0 until a.length()) {
            val c = a.getJSONObject(i)
            assertEquals(c.getString("name"), c.getDouble("expect"), CarouselRules.scale(c.getDouble("distance")), eps)
        }
    }

    @Test
    fun opacity() {
        val a = root.getJSONArray("opacity")
        for (i in 0 until a.length()) {
            val c = a.getJSONObject(i)
            assertEquals(c.getString("name"), c.getDouble("expect"), CarouselRules.opacity(c.getDouble("distance")), eps)
        }
    }

    @Test
    fun yaw() {
        val a = root.getJSONArray("yaw")
        for (i in 0 until a.length()) {
            val c = a.getJSONObject(i)
            assertEquals(c.getString("name"), c.getDouble("expect"), CarouselRules.yaw(c.getDouble("offset")), eps)
        }
    }

    @Test
    fun progress() {
        val a = root.getJSONArray("progress")
        for (i in 0 until a.length()) {
            val c = a.getJSONObject(i)
            assertEquals(c.getString("name"), c.getDouble("expect"), CarouselRules.progress(c.getInt("index"), c.getInt("count")), eps)
        }
    }

    @Test
    fun viewMode() {
        val a = root.getJSONArray("viewMode")
        for (i in 0 until a.length()) {
            val c = a.getJSONObject(i)
            assertEquals(c.getString("name"), c.getString("expect"), CarouselRules.viewMode(c.getString("stored").ifEmpty { null }))
        }
    }
}
