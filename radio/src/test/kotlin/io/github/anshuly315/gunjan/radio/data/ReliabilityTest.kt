package io.github.anshuly315.gunjan.radio.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReliabilityTest {
    private val now = RadioStation.parseIsoTime("2026-12-20T12:00:00Z")
    private val hour = 60L * 60 * 1000

    private fun station(
        checkedHoursAgo: Long?,
        ssl: Boolean = false,
    ) = RadioStation(uuid = "u", name = "S", streamUrl = "http://s", lastCheckOk = checkedHoursAgo?.let { now - it * hour } ?: 0L, sslError = ssl)

    @Test
    fun parsesTheDirectoryTime() {
        assertEquals(1766232015000L, RadioStation.parseIsoTime("2025-12-20T12:00:15Z"))
        assertEquals(0L, RadioStation.parseIsoTime(""))
        assertEquals(0L, RadioStation.parseIsoTime("2026-12-19 16:20:15"))
    }

    @Test
    fun checkedTodayNeedsARecentGoodCheckAndNoCertificateError() {
        val none: (String) -> StationRecord? = { null }
        assertTrue(Reliability.Checked.matches(station(3), now, none))
        assertFalse(Reliability.Checked.matches(station(30), now, none))
        assertFalse(Reliability.Checked.matches(station(3, ssl = true), now, none))
        // No check time known (a saved station): not hidden.
        assertTrue(Reliability.Checked.matches(station(null), now, none))
        assertTrue(Reliability.Any.matches(station(500, ssl = true), now, none))
    }

    @Test
    fun playsReliablyAlsoUsesYourRecord() {
        val s = station(3)
        assertTrue(Reliability.Reliable.matches(s, now) { null })
        assertFalse(Reliability.Reliable.matches(s, now) { StationRecord(ok = 0, failed = 1, lastFailed = true) })
        assertFalse(Reliability.Reliable.matches(s, now) { StationRecord(ok = 2, failed = 2, lastFailed = true) })
        // Played fine more often than it failed: one bad day does not hide it.
        assertTrue(Reliability.Reliable.matches(s, now) { StationRecord(ok = 5, failed = 1, lastFailed = true) })
        // Failed before but played last time.
        assertTrue(Reliability.Reliable.matches(s, now) { StationRecord(ok = 1, failed = 3, lastFailed = false) })
        // Checked today still ignores your record.
        assertTrue(Reliability.Checked.matches(s, now) { StationRecord(ok = 0, failed = 1, lastFailed = true) })
    }

    @Test
    fun recordCountsAndRoundTrips() {
        val r = StationRecord().after(false).after(true).after(false)
        assertEquals(StationRecord(ok = 1, failed = 2, lastFailed = true), r)
        assertEquals(r, StationRecord.decode(r.encode()))
        assertEquals(null, StationRecord.decode("junk"))
    }
}
