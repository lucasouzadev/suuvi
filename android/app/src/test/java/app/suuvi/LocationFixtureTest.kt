package app.suuvi

import app.suuvi.domain.LocationRules
import java.io.File
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test

class LocationFixtureTest {
    private val root = JSONObject(File("../../fixtures/location.json").readText())

    @Test
    fun placeName() {
        val a = root.getJSONArray("placeName")
        for (i in 0 until a.length()) {
            val c = a.getJSONObject(i)
            assertEquals(c.getString("name"), c.getString("expect"),
                LocationRules.placeName(c.getString("locality"), c.getString("adminArea"), c.getString("country")))
        }
    }

    @Test
    fun coordinateText() {
        val a = root.getJSONArray("coordinateText")
        for (i in 0 until a.length()) {
            val c = a.getJSONObject(i)
            assertEquals(c.getString("name"), c.getString("expect"), LocationRules.coordinateText(c.getDouble("lat"), c.getDouble("lon")))
        }
    }

    @Test
    fun validCoordinate() {
        val a = root.getJSONArray("validCoordinate")
        for (i in 0 until a.length()) {
            val c = a.getJSONObject(i)
            assertEquals(c.getString("name"), c.getBoolean("expect"), LocationRules.isValidCoordinate(c.getDouble("lat"), c.getDouble("lon")))
        }
    }
}
