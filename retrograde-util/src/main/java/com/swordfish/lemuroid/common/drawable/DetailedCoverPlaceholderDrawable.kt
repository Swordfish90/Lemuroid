package com.swordfish.lemuroid.common.drawable

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.text.Layout
import android.text.StaticLayout
import android.text.TextUtils
import kotlin.math.min

class DetailedCoverPlaceholderDrawable(
    private val title: String,
    private val platform: String,
    backgroundColor: Int,
) : BaseCoverPlaceholderDrawable(backgroundColor) {
    private var titleLayout: StaticLayout? = null

    override fun onBoundsChange(bounds: Rect) {
        super.onBoundsChange(bounds)
        titleLayout = null
    }

    override fun drawContent(canvas: Canvas) {
        val shortSide = min(bounds.width(), bounds.height()).toFloat()
        if (shortSide <= 0f) return

        val left = bounds.left + bounds.width() * CONTENT_LEFT
        val width = (bounds.width() * CONTENT_WIDTH).toInt().coerceAtLeast(1)
        useTextPaint()
        paint.textAlign = Paint.Align.LEFT
        paint.textSize = shortSide * TITLE_SIZE
        val layout =
            titleLayout ?: StaticLayout.Builder
                .obtain(title, 0, title.length, paint, width)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setIncludePad(false)
                .setMaxLines(3)
                .setEllipsize(TextUtils.TruncateAt.END)
                .build()
                .also { titleLayout = it }

        val saveCount = canvas.save()
        canvas.translate(left, bounds.top + bounds.height() * 0.3f)
        layout.draw(canvas)
        canvas.restoreToCount(saveCount)

        useTextPaint()
        paint.textAlign = Paint.Align.CENTER
        fitSingleLine(platform, shortSide * PLATFORM_SIZE, bounds.height() * PLATFORM_MAX_WIDTH)
        val centerX = bounds.left + bounds.width() * SPINE_CENTER_X_FRACTION
        val centerY = bounds.exactCenterY()
        val platformSaveCount = canvas.save()
        canvas.rotate(-90f, centerX, centerY)
        canvas.drawText(platform, centerX, centeredBaseline(centerY), paint)
        canvas.restoreToCount(platformSaveCount)
    }

    private companion object {
        const val CONTENT_LEFT = 0.27f
        const val CONTENT_WIDTH = 0.62f
        const val TITLE_SIZE = 0.1f
        const val PLATFORM_SIZE = 0.07f
        const val PLATFORM_MAX_WIDTH = 0.82f
    }
}
