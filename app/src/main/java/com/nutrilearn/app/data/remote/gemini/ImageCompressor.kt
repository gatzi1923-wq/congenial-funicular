package com.nutrilearn.app.data.remote.gemini

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.util.Base64
import androidx.exifinterface.media.ExifInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

data class CompressedMealImage(
    val savedFileUri: String,
    val base64Jpeg: String,
    val width: Int,
    val height: Int
)

class ImageCompressor(private val context: Context) {

    suspend fun compressForUpload(
        sourceUri: Uri,
        maxDimensionPx: Int = 1024,
        jpegQuality: Int = 82
    ): CompressedMealImage = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver

        // 1. Inspect bounds without loading full bitmap into RAM
        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(sourceUri)?.use { input ->
            BitmapFactory.decodeStream(input, null, boundsOptions)
        } ?: error("Unable to read image stream")

        val rawW = boundsOptions.outWidth
        val rawH = boundsOptions.outHeight
        require(rawW > 0 && rawH > 0) { "Invalid image dimensions" }

        var sampleSize = 1
        while (max(rawW / sampleSize, rawH / sampleSize) > maxDimensionPx * 2) {
            sampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = resolver.openInputStream(sourceUri)?.use { input ->
            BitmapFactory.decodeStream(input, null, decodeOptions)
        } ?: error("Failed to decode image")

        // 2. Apply EXIF orientation if present
        val rotationDegrees = resolver.openInputStream(sourceUri)?.use { input ->
            val exif = ExifInterface(input)
            when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } ?: 0f

        val oriented = if (rotationDegrees != 0f) {
            val matrix = Matrix().apply { postRotate(rotationDegrees) }
            Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true).also {
                if (it != decoded) decoded.recycle()
            }
        } else {
            decoded
        }

        // 3. Scale down so longest edge <= maxDimensionPx
        val longest = max(oriented.width, oriented.height)
        val finalBitmap = if (longest > maxDimensionPx) {
            val scale = maxDimensionPx.toFloat() / longest.toFloat()
            val targetW = (oriented.width * scale).roundToInt().coerceAtLeast(1)
            val targetH = (oriented.height * scale).roundToInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(oriented, targetW, targetH, true).also {
                if (it != oriented) oriented.recycle()
            }
        } else {
            oriented
        }

        // 4. Compress JPEG bytes & persist copy in app-private filesDir/meal_photos/
        val outBytes = ByteArrayOutputStream().use { baos ->
            finalBitmap.compress(Bitmap.CompressFormat.JPEG, jpegQuality, baos)
            baos.toByteArray()
        }

        val outW = finalBitmap.width
        val outH = finalBitmap.height
        finalBitmap.recycle()

        val photosDir = File(context.filesDir, "meal_photos").apply { mkdirs() }
        val photoFile = File(photosDir, "meal_${System.currentTimeMillis()}.jpg")
        FileOutputStream(photoFile).use { it.write(outBytes) }

        val base64 = Base64.encodeToString(outBytes, Base64.NO_WRAP)
        CompressedMealImage(
            savedFileUri = Uri.fromFile(photoFile).toString(),
            base64Jpeg = base64,
            width = outW,
            height = outH
        )
    }
}
