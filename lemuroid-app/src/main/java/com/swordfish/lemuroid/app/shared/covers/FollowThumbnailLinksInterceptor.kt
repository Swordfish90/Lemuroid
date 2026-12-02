package com.swordfish.lemuroid.app.shared.covers

import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.Response

/**
 * libretro's thumbnail repositories store some covers as git symlinks to another image (for
 * example "Star Fox 64 (USA) (Rev 1).png" -> "Star Fox 64 (USA).png"). GitHub's raw server
 * returns the link's target name as plain text instead of the image, so follow it here.
 */
object FollowThumbnailLinksInterceptor : Interceptor {
    private const val GITHUB_RAW_HOST = "raw.githubusercontent.com"
    private const val MAX_LINK_LENGTH = 512L
    private const val MAX_HOPS = 3

    override fun intercept(chain: Interceptor.Chain): Response {
        var request = chain.request()
        var response = chain.proceed(request)

        repeat(MAX_HOPS) {
            val target = linkTarget(request.url, response) ?: return response
            response.close()
            request = request.newBuilder().url(target).build()
            response = chain.proceed(request)
        }
        return response
    }

    /** The URL a symlink response points to, or null if [response] is a real file. */
    private fun linkTarget(
        url: HttpUrl,
        response: Response,
    ): HttpUrl? {
        if (url.host != GITHUB_RAW_HOST || !response.isSuccessful) return null
        val contentType = response.body?.contentType() ?: return null
        if (contentType.type != "text") return null

        val body = response.peekBody(MAX_LINK_LENGTH).string().trim()
        if (body.isEmpty() || '\n' in body || !body.endsWith(".png", ignoreCase = true)) return null

        // The link target is relative to the linking file's folder.
        val folder = url.newBuilder().removePathSegment(url.pathSize - 1).build()
        return folder.newBuilder().addPathSegments(body).build()
    }
}
