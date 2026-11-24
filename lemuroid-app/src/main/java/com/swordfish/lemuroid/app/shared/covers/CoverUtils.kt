package com.swordfish.lemuroid.app.shared.covers

import android.content.Context
import android.widget.ImageView
import coil.ImageLoader
import coil.disk.DiskCache
import coil.imageLoader
import coil.load
import coil.memory.MemoryCache
import coil.request.CachePolicy
import com.swordfish.lemuroid.common.drawable.CompactCoverPlaceholderDrawable
import com.swordfish.lemuroid.common.drawable.DetailedCoverPlaceholderDrawable
import com.swordfish.lemuroid.common.graphics.ColorUtils
import com.swordfish.lemuroid.common.kotlin.megaBytes
import com.swordfish.lemuroid.lib.library.GameSystem
import com.swordfish.lemuroid.lib.library.db.entity.Game
import kotlinx.coroutines.Dispatchers
import okhttp3.OkHttpClient

object CoverUtils {
    fun loadCover(
        game: Game,
        imageView: ImageView?,
    ) {
        if (imageView == null) return

        imageView.load(game.coverFrontUrl, imageView.context.imageLoader) {
            val fallbackDrawable = getFallbackDrawable(game)
            fallback(fallbackDrawable)
            error(fallbackDrawable)
        }
    }

    fun buildImageLoader(applicationContext: Context): ImageLoader =
        ImageLoader
            .Builder(applicationContext)
            .diskCache(
                DiskCache
                    .Builder()
                    .directory(applicationContext.cacheDir.resolve("image_cache"))
                    .maxSizePercent(0.20)
                    .maximumMaxSizeBytes(500L.megaBytes())
                    .build(),
            ).memoryCache {
                MemoryCache
                    .Builder(applicationContext)
                    .maxSizePercent(0.20)
                    .build()
            }.okHttpClient {
                OkHttpClient
                    .Builder()
                    .addInterceptor(LibretroThumbnailInterceptor())
                    .build()
            }.crossfade(true)
            .interceptorDispatcher(Dispatchers.IO)
            .diskCachePolicy(CachePolicy.ENABLED)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .respectCacheHeaders(false)
            .build()

    fun getFallbackDrawable(game: Game) = CompactCoverPlaceholderDrawable(computeTitle(game), computeColor(game))

    fun getDetailedFallbackDrawable(
        context: Context,
        game: Game,
    ) = DetailedCoverPlaceholderDrawable(
        title = game.titleWithoutTags,
        platform = context.getString(GameSystem.findById(game.systemId).titleResId).uppercase(),
        metadata = coverMetadata(game),
        backgroundColor = computeColor(game),
    )

    private fun coverMetadata(game: Game): String {
        val metadata = game.tags.asSequence() + sequenceOf(game.developer).filterNotNull().filter(String::isNotBlank)
        return metadata.joinToString(" - ")
    }

    fun getFallbackRemoteUrl(game: Game): String {
        val color = Integer.toHexString(computeColor(game)).substring(2)
        val title = computeTitle(game)
        return "https://fakeimg.pl/512x512/$color/fff/?font=bebas&text=$title"
    }

    private fun computeTitle(game: Game): String {
        val sanitizedName =
            game.title
                .replace(Regex("\\(.*\\)"), "")

        return sanitizedName
            .asSequence()
            .filter { it.isDigit() or it.isUpperCase() or (it == '&') }
            .take(3)
            .joinToString("")
            .ifBlank { game.title.take(1) }
            .capitalize()
    }

    private fun computeColor(game: Game): Int = ColorUtils.randomColor(game.title)
}
