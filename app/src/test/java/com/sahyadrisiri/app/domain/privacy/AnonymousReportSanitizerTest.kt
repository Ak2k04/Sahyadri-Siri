package com.sahyadrisiri.app.domain.privacy

import com.sahyadrisiri.app.domain.model.FlowLevel
import com.sahyadrisiri.app.domain.model.SmellLevel
import com.sahyadrisiri.app.domain.model.SyncStatus
import com.sahyadrisiri.app.domain.model.WaterReport
import org.junit.Assert.*
import org.junit.Test

/**
 * Verifies that AnonymousReportSanitizer strips ALL identity fields
 * and applies the required privacy transformations.
 */
class AnonymousReportSanitizerTest {

    private val originalReport = WaterReport(
        id = "original-report-id-12345",
        streamId = "kali_stream_001",
        streamName = "Kali Nadi near Hebri",
        clarity = 3,
        flow = FlowLevel.MEDIUM,
        smell = SmellLevel.MILD,
        visiblePollution = true,
        pollutionNote = "Foam visible near bridge",
        photoUri = "content://media/external/images/12345",
        latitude = 13.66321,
        longitude = 75.04769,
        isAnonymous = true,
        reporterUid = "firebase-uid-abc123xyz",
        timestampMs = 1700000407000L, // Not on a 15-min boundary
        syncStatus = SyncStatus.PENDING
    )

    @Test
    fun `sanitized report has different ID from original`() {
        val sanitized = AnonymousReportSanitizer.sanitize(originalReport)
        assertNotEquals("Report ID should be replaced", originalReport.id, sanitized.id)
    }

    @Test
    fun `sanitized report has different UID from original`() {
        val sanitized = AnonymousReportSanitizer.sanitize(originalReport)
        assertNotEquals(
            "reporterUid must be replaced with a random UUID",
            originalReport.reporterUid, sanitized.reporterUid
        )
        assertFalse(
            "Original UID must not appear anywhere",
            sanitized.reporterUid.contains("abc123")
        )
    }

    @Test
    fun `sanitized report has no photo URI`() {
        val sanitized = AnonymousReportSanitizer.sanitize(originalReport)
        assertNull("photoUri must be stripped to prevent EXIF leaks", sanitized.photoUri)
    }

    @Test
    fun `timestamp is rounded to nearest 15 minutes`() {
        val sanitized = AnonymousReportSanitizer.sanitize(originalReport)
        val fifteenMinMs = 15L * 60L * 1000L
        assertEquals(
            "Timestamp must be on a 15-minute boundary",
            0L,
            sanitized.timestampMs % fifteenMinMs
        )
        // Check it's close to the original (within 7.5 minutes)
        assertTrue(
            "Rounded timestamp should be within 7.5 minutes of original",
            kotlin.math.abs(sanitized.timestampMs - originalReport.timestampMs) <= fifteenMinMs / 2
        )
    }

    @Test
    fun `coordinates are snapped to 100m grid`() {
        val sanitized = AnonymousReportSanitizer.sanitize(originalReport)

        // Verify lat is snapped: 13.66321 → 13.663
        assertEquals("Latitude should snap to 0.001 grid", 13.663, sanitized.latitude, 0.0005)

        // Verify lng is snapped: 75.04769 → 75.048
        assertEquals("Longitude should snap to 0.001 grid", 75.048, sanitized.longitude, 0.0005)

        // Verify they are NOT the exact originals
        assertNotEquals(
            "Latitude must differ from raw input",
            originalReport.latitude, sanitized.latitude, 0.0
        )
    }

    @Test
    fun `isAnonymous flag is set to true`() {
        val sanitized = AnonymousReportSanitizer.sanitize(originalReport)
        assertTrue("isAnonymous must be true", sanitized.isAnonymous)
    }

    @Test
    fun `non-identity fields are preserved`() {
        val sanitized = AnonymousReportSanitizer.sanitize(originalReport)

        // Stream data should remain intact
        assertEquals(originalReport.streamId, sanitized.streamId)
        assertEquals(originalReport.streamName, sanitized.streamName)
        assertEquals(originalReport.clarity, sanitized.clarity)
        assertEquals(originalReport.flow, sanitized.flow)
        assertEquals(originalReport.smell, sanitized.smell)
        assertEquals(originalReport.visiblePollution, sanitized.visiblePollution)
        assertEquals(originalReport.pollutionNote, sanitized.pollutionNote)
    }

    @Test
    fun `two sanitizations produce different IDs`() {
        val first = AnonymousReportSanitizer.sanitize(originalReport)
        val second = AnonymousReportSanitizer.sanitize(originalReport)
        assertNotEquals("Each sanitization should produce a unique ID", first.id, second.id)
        assertNotEquals("Each sanitization should produce a unique UID", first.reporterUid, second.reporterUid)
    }

    @Test
    fun `roundToNearest15Min works correctly`() {
        val fifteenMin = 15L * 60L * 1000L

        // Exact boundary should stay unchanged
        assertEquals(fifteenMin * 100, AnonymousReportSanitizer.roundToNearest15Min(fifteenMin * 100))

        // 7 minutes past should round down
        val sevenMinPast = fifteenMin * 100 + 7L * 60L * 1000L
        assertEquals(fifteenMin * 100, AnonymousReportSanitizer.roundToNearest15Min(sevenMinPast))

        // 8 minutes past should round up
        val eightMinPast = fifteenMin * 100 + 8L * 60L * 1000L
        assertEquals(fifteenMin * 101, AnonymousReportSanitizer.roundToNearest15Min(eightMinPast))
    }

    @Test
    fun `snapToGrid works correctly`() {
        assertEquals(13.663, AnonymousReportSanitizer.snapToGrid(13.66321), 0.0001)
        assertEquals(75.048, AnonymousReportSanitizer.snapToGrid(75.04769), 0.0001)
        assertEquals(0.0, AnonymousReportSanitizer.snapToGrid(0.0004), 0.0001)
        assertEquals(0.001, AnonymousReportSanitizer.snapToGrid(0.0006), 0.0001)
    }
}
