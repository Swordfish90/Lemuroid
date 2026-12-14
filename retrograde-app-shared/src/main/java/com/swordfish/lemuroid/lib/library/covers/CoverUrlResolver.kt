package com.swordfish.lemuroid.lib.library.covers

import java.net.URLDecoder
import java.net.URLEncoder

/**
 * Resolves libretro cover art URLs to the official GitHub thumbnail mirrors.
 *
 * The thumbnails.libretro.com server has been offline since November 2026, so new covers
 * are built against the libretro-thumbnails GitHub repositories and legacy URLs stored in
 * the database are transparently mapped to their GitHub equivalents.
 */
object CoverUrlResolver {
    private const val GITHUB_THUMBNAILS_BASE_URL = "https://raw.githubusercontent.com/libretro-thumbnails"
    private const val GITHUB_BRANCH = "master"
    private val LEGACY_PREFIXES = listOf("http://thumbnails.libretro.com/", "https://thumbnails.libretro.com/")

    fun buildCoverUrl(
        systemName: String,
        imageType: String,
        thumbnailName: String,
    ): String {
        val repository = systemName.replace(' ', '_')
        return buildUrl(repository, imageType, "$thumbnailName.png")
    }

    fun resolve(url: String?): String? {
        if (url == null) return null

        val legacyPrefix = LEGACY_PREFIXES.firstOrNull { url.startsWith(it) } ?: return url
        val path = url.removePrefix(legacyPrefix)
        val separatorIndex = path.indexOf('/')
        if (separatorIndex <= 0 || separatorIndex == path.lastIndex) return url

        val systemName = decodePathSegment(path.substring(0, separatorIndex))
        val remainder =
            path.substring(separatorIndex + 1)
                .split('/')
                .joinToString("/") { encodePathSegment(decodePathSegment(it)) }

        val repository = systemName.replace(' ', '_')
        return "$GITHUB_THUMBNAILS_BASE_URL/${encodePathSegment(repository)}/$GITHUB_BRANCH/$remainder"
    }

    private fun buildUrl(
        repository: String,
        imageType: String,
        fileName: String,
    ): String {
        return "$GITHUB_THUMBNAILS_BASE_URL/${encodePathSegment(repository)}/$GITHUB_BRANCH/" +
            "${encodePathSegment(imageType)}/${encodePathSegment(fileName)}"
    }

    private fun decodePathSegment(segment: String): String {
        return runCatching {
            URLDecoder.decode(segment.replace("+", "%2B"), Charsets.UTF_8.name())
        }.getOrDefault(segment)
    }

    private fun encodePathSegment(segment: String): String {
        return URLEncoder.encode(segment, Charsets.UTF_8.name())
            .replace("+", "%20")
    }
}
