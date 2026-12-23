package com.maniacd.fitness.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.ByteArrayOutputStream
import kotlin.math.max

object ImageUtils {
    /**
     * Downscales and compresses a food photo to a token-friendly JPEG (<= 1024px)
     * before sending to the user's AI provider.
     */
    fun uriToCompressedJpeg(context: Context, uri: Uri, maxDim: Int = 1024): ByteArray? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val original = inputStream.use { BitmapFactory.decodeStream(it) } ?: return null
            val scale = maxDim.toFloat() / max(original.width, original.height).toFloat()
            val resized = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    original,
                    (original.width * scale).toInt().coerceAtLeast(1),
                    (original.height * scale).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                original
            }
            ByteArrayOutputStream().use { baos ->
                resized.compress(Bitmap.CompressFormat.JPEG, 82, baos)
                if (resized != original) resized.recycle()
                original.recycle()
                baos.toByteArray()
            }
        } catch (_: Exception) {
            null
        }
    }
}
