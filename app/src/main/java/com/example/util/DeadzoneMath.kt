package com.example.util

import kotlin.math.abs
import kotlin.math.hypot

/**
 * Pure mathematical utilities for Deadzone and Touch Gesture calculations:
 * - DP to physical pixel conversion
 * - Distance and jitter-envelope comparisons
 * - Coercion to allowed deadzone thresholds
 * - Legacy preference migration
 */
object DeadzoneMath {
    const val DEFAULT_DEADZONE_DP = 8

    val ALLOWED_DEADZONES_DP = listOf(4, 8, 14, 20)

    /**
     * Converts DP to physical pixels with floating-point precision, ensuring a minimum of 1px.
     */
    fun dpToPx(dp: Float, density: Float): Float {
        return (dp * density).coerceAtLeast(1.0f)
    }

    /**
     * Integer pixel conversion for layout dimensions.
     */
    fun dpToPxInt(dp: Int, density: Float): Int {
        return (dp * density).toInt().coerceAtLeast(1)
    }

    /**
     * Calculates Euclidean distance between two points (x1, y1) and (x2, y2).
     */
    fun distance(x1: Float, y1: Float, x2: Float, y2: Float): Float {
        return hypot(x2 - x1, y2 - y1)
    }

    /**
     * Checks if displacement (dx, dy) strictly exceeds the deadzone threshold.
     * Uses squared distances to avoid expensive sqrt operations on high-frequency touch frames.
     */
    fun isOutsideDeadzone(dx: Float, dy: Float, deadzonePx: Float): Boolean {
        return (dx * dx + dy * dy) > (deadzonePx * deadzonePx)
    }

    /**
     * Coerces any given DP value to the closest supported discrete deadzone: 4, 8, 14, or 20 dp.
     */
    fun coerceDeadzone(dp: Int): Int {
        return ALLOWED_DEADZONES_DP.minByOrNull { abs(it - dp) } ?: DEFAULT_DEADZONE_DP
    }

    /**
     * Migrates legacy raw pixel thresholds (2..10 px) to physical DP:
     * - 2..3 px  ->  4 dp (Ultra Responsive)
     * - 4..6 px  ->  8 dp (Balanced Default)
     * - 7..8 px  -> 14 dp (High Stability)
     * - 9..10 px -> 20 dp (Maximum Firmness)
     * - Any other / missing value -> 8 dp
     */
    fun migrateLegacyThreshold(legacyPx: Int?): Int {
        if (legacyPx == null) return DEFAULT_DEADZONE_DP
        return when (legacyPx) {
            in 2..3 -> 4
            in 4..6 -> 8
            in 7..8 -> 14
            in 9..10 -> 20
            else -> DEFAULT_DEADZONE_DP
        }
    }
}
