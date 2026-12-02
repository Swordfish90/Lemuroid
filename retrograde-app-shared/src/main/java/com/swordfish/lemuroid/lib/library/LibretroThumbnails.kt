package com.swordfish.lemuroid.lib.library

import android.net.Uri

/**
 * Cover art URLs. thumbnails.libretro.com stopped serving images (every request is a 404), so
 * covers come from libretro's GitHub mirror of the same images, which uses the same names.
 */
object LibretroThumbnails {
    private const val LEGACY_HOST_PREFIX = "http://thumbnails.libretro.com/"
    private const val GITHUB_BASE = "https://raw.githubusercontent.com/libretro-thumbnails"
    private const val BRANCH = "master"
    const val BOX_ARTS = "Named_Boxarts"

    /** URL of an image, given libretro's system name (e.g. "Nintendo - Nintendo 64") and file name. */
    fun url(
        systemName: String,
        imageType: String,
        thumbGameName: String,
    ): String {
        val repository = systemName.replace(' ', '_')
        return "$GITHUB_BASE/${Uri.encode(repository)}/$BRANCH/$imageType/${Uri.encode(thumbGameName)}.png"
    }

    /** Rewrites a URL saved by older versions to the GitHub mirror; other URLs are returned as is. */
    fun migrate(url: String?): String? {
        if (url == null || !url.startsWith(LEGACY_HOST_PREFIX)) return url
        val parts = url.removePrefix(LEGACY_HOST_PREFIX).split('/', limit = 3)
        if (parts.size != 3) return url
        val (systemName, imageType, fileName) = parts
        return url(systemName, imageType, fileName.removeSuffix(".png"))
    }
}
