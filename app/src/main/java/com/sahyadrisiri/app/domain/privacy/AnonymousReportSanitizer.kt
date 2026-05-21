package com.sahyadrisiri.app.domain.privacy

import com.sahyadrisiri.app.domain.model.WaterReport
import java.util.UUID
import kotlin.math.round

/**
 * Strips all identity metadata from a WaterReport before persisting.
 *
 * Privacy guarantees:
 * - reporterUid → replaced with a fresh one-time UUID (unlinkable)
 * - timestampMs  → rounded to nearest 15 minutes (defeats timing attacks)
 * - lat/lng      → snapped to nearest ~100m grid (prevents exact house location)
 * - photoUri     → removed entirely (EXIF data could leak identity)
 */
object AnonymousReportSanitizer {

    private const val FIFTEEN_MINUTES_MS = 15L * 60L * 1000L

    // ~100 meters at the equator ≈ 0.001° latitude/longitude
    private const val GRID_SNAP_DEGREES = 0.001

    /**
     * Returns a sanitized copy of the report with all PII removed.
     */
    fun sanitize(report: WaterReport): WaterReport {
        return report.copy(
            id = UUID.randomUUID().toString(),
            reporterUid = UUID.randomUUID().toString(),
            photoUri = null,
            timestampMs = roundToNearest15Min(report.timestampMs),
            latitude = snapToGrid(report.latitude),
            longitude = snapToGrid(report.longitude),
            isAnonymous = true
        )
    }

    /**
     * Rounds a timestamp to the nearest 15-minute boundary.
     * Example: 10:07 → 10:00, 10:08 → 10:15
     */
    internal fun roundToNearest15Min(timestampMs: Long): Long {
        return round(timestampMs.toDouble() / FIFTEEN_MINUTES_MS).toLong() * FIFTEEN_MINUTES_MS
    }

    /**
     * Snaps a coordinate value to the nearest 0.001° grid point (~100m).
     * Example: 13.66321 → 13.663, 75.04769 → 75.048
     */
    internal fun snapToGrid(coordinate: Double): Double {
        return round(coordinate / GRID_SNAP_DEGREES) * GRID_SNAP_DEGREES
    }
}
