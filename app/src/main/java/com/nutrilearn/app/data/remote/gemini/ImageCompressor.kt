package com.nutrilearn.app.data.remote.gemini

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import android.util.Base64
import androidx.exifinterface.media.ExifInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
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
        // 1. Copy the source URI ONCE into a local temp file (works reliably for both
        //    file:// CameraX outputs and Android 13-15 PickVisualMedia content:// URIs).
        val tempFile = copyUriToTempFile(sourceUri)
        try {
            val bitmap = decodeAndOrientBitmap(tempFile, maxDimensionPx)

            // 2. Compress to JPEG & persist a copy in app-private filesDir/meal_photos/
            val outBytes = ByteArrayOutputStream().use { baos ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, jpegQuality, baos)
                baos.toByteArray()
            }
            val outW = bitmap.width
            val outH = bitmap.height
            bitmap.recycle()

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
        } finally {
            runCatching { tempFile.delete() }
        }
    }

    private fun copyUriToTempFile(sourceUri: Uri): File {
        val tempDir = File(context.cacheDir, "upload_tmp").apply { mkdirs() }
        val tempFile = File(tempDir, "img_${System.currentTimeMillis()}.tmp")

        val inputStream: InputStream = openReliableStream(sourceUri)
            ?: error("Unable to open image from URI ($sourceUri)")

        inputStream.use { input ->
            FileOutputStream(tempFile).use { output ->
                input.copyTo(output)
            }
        }
        require(tempFile.exists() && tempFile.length() > 0L) {
            "Selected image file is empty"
        }
        return tempFile
    }

    private fun openReliableStream(uri: Uri): InputStream? {
        if (uri.scheme.equals("file", ignoreCase = true)) {
            val path = uri.path ?: return null
            val file = File(path)
            if (file.exists() && file.canRead()) {
                return FileInputStream(file)
            }
        }

        val resolver = context.contentResolver
        runCatching { resolver.openInputStream(uri) }.getOrNull()?.let { return it }

        // Fallback via ParcelFileDescriptor (handles some OEM Photo Picker / Files providers)
        val pfd = runCatching { resolver.openFileDescriptor(uri, "r") }.getOrNull()
        if (pfd != null) {
            return object : FileInputStream(pfd.fileDescriptor) {
                override fun close() {
                    try {
                        super.close()
                    } finally {
                        runCatching { pfd.close() }
                    }
                }
            }
        }
        return null
    }

    private fun decodeAndOrientBitmap(file: File, maxDimensionPx: Int): Bitmap {
        // On Android 9+ (API 28+), ImageDecoder handles JPEG, PNG, WebP, and HEIC cleanly
        // AND automatically applies EXIF orientation + downscaling in one step.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val decoded = runCatching {
                val source = ImageDecoder.createSource(file)
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    val w = info.size.width
                    val h = info.size.height
                    val longest = max(w, h)
                    if (longest > maxDimensionPx && longest > 0) {
                        val scale = maxDimensionPx.toFloat() / longest.toFloat()
                        decoder.setTargetSize(
                            (w * scale).roundToInt().coerceAtLeast(1),
                            (h * scale).roundToInt().coerceAtLeast(1)
                        )
                    }
                }
            }.getOrNull()
            if (decoded != null) return decoded
        }

        // Fallback for API 26-27 or non-standard files via BitmapFactory + ExifInterface
        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, boundsOptions)
        val rawW = boundsOptions.outWidth
        val rawH = boundsOptions.outHeight
        require(rawW > 0 && rawH > 0) { "Unsupported or unreadable image format" }

        var sampleSize = 1
        while (max(rawW / sampleSize, rawH / sampleSize) > maxDimensionPx * 2) {
            sampleSize *= 2
        }

        val decoded = BitmapFactory.decodeFile(
            file.absolutePath,
            BitmapFactory.Options().apply { inSampleSize = sampleSize }
        ) ?: error("Failed to decode meal image")

        val rotationDegrees = runCatching {
            val exif = ExifInterface(file.absolutePath)
            when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        }.getOrDefault(0f)

        val oriented = if (rotationDegrees != 0f) {
            val matrix = Matrix().apply { postRotate(rotationDegrees) }
            Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true).also {
                if (it != decoded) decoded.recycle()
            }
        } else {
            decoded
        }

        val longest = max(oriented.width, oriented.height)
        return if (longest > maxDimensionPx) {
            val scale = maxDimensionPx.toFloat() / longest.toFloat()
            val targetW = (oriented.width * scale).roundToInt().coerceAtLeast(1)
            val targetH = (oriented.height * scale).roundToInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(oriented, targetW, targetH, true).also {
                if (it != oriented) oriented.recycle()
            }
        } else {
            oriented
        }
    }
}
