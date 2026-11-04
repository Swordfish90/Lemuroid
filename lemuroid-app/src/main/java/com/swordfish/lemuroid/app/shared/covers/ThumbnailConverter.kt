package com.swordfish.lemuroid.app.shared.covers

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.concurrent.Semaphore

class ThumbnailConverter {
    private val conversionSlots = Semaphore(2)

    fun toJpeg(png: ByteArray): ByteArray {
        var inputBitmap: Bitmap? = null
        try {
            conversionSlots.acquireUninterruptibly()
            val outputStream = ByteArrayOutputStream()
            inputBitmap = BitmapFactory.decodeByteArray(png, 0, png.size)
            if (inputBitmap == null) {
                throw IOException("Cannot decode thumbnail")
            }

            if (!inputBitmap.compress(Bitmap.CompressFormat.JPEG, 85, outputStream)) {
                throw IOException("Cannot encode thumbnail as JPEG")
            }

            return outputStream.toByteArray()
        } finally {
            inputBitmap?.recycle()
            conversionSlots.release()
        }
    }
}
