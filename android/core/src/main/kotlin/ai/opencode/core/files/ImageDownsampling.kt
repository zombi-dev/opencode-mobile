package ai.opencode.core.files

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.media.MediaMetadataRetriever
import android.os.Build
import java.io.InputStream

/** Sample before allocating pixels, then apply EXIF and the final scale in one pass. */
object ImageDownsampling {
    fun decode(data: ByteArray, maxPixelSize: Int): Bitmap? = decode(maxPixelSize) { data.inputStream() }

    fun decode(
        maxPixelSize: Int,
        minSide: Int = 1,
        maxSide: Int = Int.MAX_VALUE,
        allowRaw: Boolean = true,
        open: () -> InputStream?,
    ): Bitmap? = runCatching {
        if (maxPixelSize <= 0) return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        open()?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth !in minSide..maxSide || bounds.outHeight !in minSide..maxSide) return null
        if (!allowRaw && bounds.outMimeType == "image/x-adobe-dng") return null
        val longest = maxOf(bounds.outWidth, bounds.outHeight)
        var sample = 1
        while (longest / sample / 2 >= maxPixelSize) sample *= 2
        val options = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = open()?.use { BitmapFactory.decodeStream(it, null, options) } ?: return null
        val scale = maxPixelSize.toFloat() / maxOf(decoded.width, decoded.height)
        val matrix = orientation(open)
        if (scale < 1f) matrix.postScale(scale, scale)
        if (matrix.isIdentity) return decoded
        val result = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
        if (result !== decoded) decoded.recycle()
        result
    }.getOrNull()

    private fun orientation(open: () -> InputStream?): Matrix {
        val matrix = Matrix()
        val value = runCatching {
            open()?.use { ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL) }
        }.getOrNull()
        when (value) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.setScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.setScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> { matrix.setRotate(90f); matrix.postScale(-1f, 1f) }
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> { matrix.setRotate(-90f); matrix.postScale(-1f, 1f) }
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(-90f)
        }
        return matrix
    }
}

fun MediaMetadataRetriever.posterFrame(timeUs: Long, side: Int): Bitmap? = try {
    if (Build.VERSION.SDK_INT >= 27) {
        getScaledFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC, side, side)
    } else {
        getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)?.let { frame ->
            val longer = maxOf(frame.width, frame.height)
            if (longer <= side) frame else {
                val scaled = Bitmap.createScaledBitmap(
                    frame, maxOf(1, frame.width * side / longer), maxOf(1, frame.height * side / longer), true,
                )
                frame.recycle()
                scaled
            }
        }
    }
} catch (_: OutOfMemoryError) {
    null
}
