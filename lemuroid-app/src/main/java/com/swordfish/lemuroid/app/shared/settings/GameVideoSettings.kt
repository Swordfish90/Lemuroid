package com.swordfish.lemuroid.app.shared.settings

import kotlin.math.roundToInt

data class GameVideoSettings(
    val performanceMode: Boolean,
    val screenFilter: String,
    val hdQuality: HDModeQuality?,
    val immersiveMode: Boolean,
) {
    fun resolve(
        lowRam: Boolean,
        glesVersion: Int,
    ): GameVideoSettings {
        if (performanceMode) {
            return copy(screenFilter = "smooth", hdQuality = null, immersiveMode = false)
        }

        return when {
            hdQuality != null && glesVersion < 3 -> copy(hdQuality = HDModeQuality.LOW)
            hdQuality == null && screenFilter == "auto" && (lowRam || glesVersion < 3) -> copy(screenFilter = "smooth")
            else -> this
        }
    }

    // Keep the view and touch coordinates at layout size. Only scale the EGL surface.
    fun fixedSurfaceSize(
        width: Int,
        height: Int,
    ): Pair<Int, Int>? {
        if (!performanceMode || width <= 0 || height <= 0) return null

        val scale = minOf(1280f / maxOf(width, height), 720f / minOf(width, height))
        if (scale >= 1f) return null
        return (width * scale).roundToInt().coerceAtLeast(1) to (height * scale).roundToInt().coerceAtLeast(1)
    }
}
