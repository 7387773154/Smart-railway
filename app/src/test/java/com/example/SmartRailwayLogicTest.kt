package com.example

import com.example.data.local.RailwayReferenceCatalog
import com.example.data.remote.RailwayApiConfig
import com.example.i18n.AppLanguage
import com.example.i18n.stringsFor
import com.example.notifications.TatkalTimeCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class SmartRailwayLogicTest {

    @Test
    fun `api config rejects placeholder credentials by default`() {
        assertFalse(
            "Default placeholder RAILWAY_API_KEY/BASE_URL must NOT report as configured",
            RailwayApiConfig.isConfigured,
        )
    }

    @Test
    fun `route matching respects boarding before destination direction`() {
        val rajdhani = RailwayReferenceCatalog.trains.first { it.number == "12951" }
        assertTrue(rajdhani.connectsStations("MMCT", "NDLS"))
        assertTrue(rajdhani.connectsStations("ST", "KOTA"))
        assertFalse("Reverse direction must not match southbound journey", rajdhani.connectsStations("NDLS", "MMCT"))
        assertFalse("Same station must not match", rajdhani.connectsStations("ST", "ST"))
    }

    @Test
    fun `reference catalog marks all trains as demo reference data`() {
        assertTrue(RailwayReferenceCatalog.trains.isNotEmpty())
        assertTrue(RailwayReferenceCatalog.trains.all { it.isDemoReference })
        assertNotNull(RailwayReferenceCatalog.findStation("CSMT"))
        assertNotNull(RailwayReferenceCatalog.findStation("NDLS"))
    }

    @Test
    fun `tatkal AC window opens at 10 00 IST one day prior to journey`() {
        val ist = TimeZone.getTimeZone("Asia/Kolkata")
        val journey = Calendar.getInstance(ist).apply {
            set(2026, Calendar.DECEMBER, 29, 14, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val windowMillis = TatkalTimeCalculator.calculateWindowOpenMillis(journey.timeInMillis, isAcClass = true)
        val windowCal = Calendar.getInstance(ist).apply { timeInMillis = windowMillis }

        assertEquals(2026, windowCal.get(Calendar.YEAR))
        assertEquals(Calendar.DECEMBER, windowCal.get(Calendar.MONTH))
        assertEquals(28, windowCal.get(Calendar.DAY_OF_MONTH))
        assertEquals(10, windowCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, windowCal.get(Calendar.MINUTE))
    }

    @Test
    fun `tatkal non AC window opens at 11 00 IST one day prior to journey`() {
        val ist = TimeZone.getTimeZone("Asia/Kolkata")
        val journey = Calendar.getInstance(ist).apply {
            set(2026, Calendar.DECEMBER, 29, 14, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val windowMillis = TatkalTimeCalculator.calculateWindowOpenMillis(journey.timeInMillis, isAcClass = false)
        val windowCal = Calendar.getInstance(ist).apply { timeInMillis = windowMillis }

        assertEquals(28, windowCal.get(Calendar.DAY_OF_MONTH))
        assertEquals(11, windowCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, windowCal.get(Calendar.MINUTE))
    }

    @Test
    fun `all three languages provide non blank localized strings and rules`() {
        AppLanguage.entries.forEach { lang ->
            val s = stringsFor(lang)
            assertTrue(s.appName.isNotBlank())
            assertTrue(s.bookOnIrctcCta.isNotBlank())
            assertTrue(s.tatkalRulesPoints.isNotEmpty())
            assertTrue(s.checklistItems.isNotEmpty())
            assertTrue(s.privacyPoints.isNotEmpty())
            assertTrue(s.savedTrainsTitle.isNotBlank())
            assertTrue(s.helplinesTitle.isNotBlank())
            assertTrue(s.stationBoardTitle.isNotBlank())
            assertTrue(s.berthGuideTitle.isNotBlank())
            assertTrue(s.rulesGuideTitle.isNotBlank())
            assertTrue(s.refundRulesItems.size >= 5)
            assertTrue(s.quotaItems.size >= 5)
            assertTrue(s.pnrCodeItems.size >= 6)
            assertTrue(s.searchButtonShort.isNotBlank())
            assertTrue(s.sortDepartureLabel.isNotBlank())
            assertTrue(s.sortFastestLabel.isNotBlank())
            assertTrue(s.sortDistanceLabel.isNotBlank())
            assertTrue(s.savedFilterLabel.isNotBlank())
            assertTrue(s.popularHubsLabel.isNotBlank())
            assertTrue(s.themeToggleDesc.isNotBlank())
            assertTrue(s.berthFinderTitle.isNotBlank())
            assertTrue(s.berthLowerLabel.isNotBlank())
            assertTrue(s.berthFirstAcNote.isNotBlank())
        }
    }

    @Test
    fun `standard berth finder maps SL 3A 2A CC and EC numbers accurately`() {
        val sl7 = com.example.ui.components.findStandardBerthType("SL", 7)
        assertEquals("SL", sl7?.code)
        assertEquals(1, sl7?.bayOrRow)
        val sl8 = com.example.ui.components.findStandardBerthType("SL", 8)
        assertEquals("SU", sl8?.code)
        assertEquals("LB", com.example.ui.components.findStandardBerthType("3A", 1)?.code)
        assertEquals("MB", com.example.ui.components.findStandardBerthType("3A", 5)?.code)
        assertEquals("UB", com.example.ui.components.findStandardBerthType("3A", 6)?.code)
        assertEquals("LB", com.example.ui.components.findStandardBerthType("2A", 1)?.code)
        assertEquals("UB", com.example.ui.components.findStandardBerthType("2A", 2)?.code)
        assertEquals("SL", com.example.ui.components.findStandardBerthType("2A", 5)?.code)
        assertEquals("SU", com.example.ui.components.findStandardBerthType("2A", 6)?.code)
        assertEquals("W", com.example.ui.components.findStandardBerthType("CC", 1)?.code)
        assertEquals("M", com.example.ui.components.findStandardBerthType("CC", 2)?.code)
        assertEquals("A", com.example.ui.components.findStandardBerthType("EC", 2)?.code)
        assertEquals(null, com.example.ui.components.findStandardBerthType("2A", 99))
        assertEquals(null, com.example.ui.components.findStandardBerthType("1A", 1))
    }

    @Test
    fun `route segment duration handles overnight journeys accurately`() {
        val rajdhani = RailwayReferenceCatalog.trains.first { it.number == "12951" }
        val stStop = rajdhani.stopAt("ST")!!
        val kotaStop = rajdhani.stopAt("KOTA")!!
        val segment = com.example.data.model.RouteSearchResult(
            train = rajdhani,
            boardingStop = stStop,
            destinationStop = kotaStop,
            segmentDistanceKm = kotaStop.distanceKm - stStop.distanceKm,
        )
        assertTrue(segment.segmentDurationMinutes() > 0)
        assertTrue(segment.segmentDurationMinutes() < rajdhani.totalDurationMinutes())
        assertTrue(segment.segmentDurationLabel().contains("h"))
    }

    @Test
    fun `official railway helpline numbers match public codes`() {
        assertEquals("139", com.example.util.PortalLinks.RAILWAY_HELPLINE_139)
        assertEquals("182", com.example.util.PortalLinks.RPF_HELPLINE_182)
    }

    @Test
    fun `station departures lookup finds multiple reference trains at PUNE`() {
        val puneMatches = RailwayReferenceCatalog.trains.mapNotNull { train ->
            val stop = train.stopAt("PUNE")
            if (stop != null) train to stop else null
        }
        assertTrue("Expected at least 3 reference trains stopping at PUNE", puneMatches.size >= 3)
    }
}
