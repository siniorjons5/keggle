package com.example.data

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

object MediaUtils {

    suspend fun decodeAndResizeImage(
        context: Context,
        uri: Uri,
        maxDimension: Int = 1024
    ): PickedImage? = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val boundsOptions = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOptions)
            }
            val origWidth = boundsOptions.outWidth
            val origHeight = boundsOptions.outHeight
            if (origWidth <= 0 || origHeight <= 0) return@runCatching null

            var inSampleSize = 1
            while ((origWidth / inSampleSize) > maxDimension * 2 || (origHeight / inSampleSize) > maxDimension * 2) {
                inSampleSize *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply {
                this.inSampleSize = inSampleSize
            }
            val rawBitmap = resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOptions)
            } ?: return@runCatching null

            val scaledBitmap = scaleBitmapToMaxDim(rawBitmap, maxDimension)
            if (scaledBitmap !== rawBitmap) {
                rawBitmap.recycle()
            }

            val outStream = ByteArrayOutputStream()
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 92, outStream)
            val width = scaledBitmap.width
            val height = scaledBitmap.height
            scaledBitmap.recycle()

            PickedImage(
                bytes = outStream.toByteArray(),
                fileName = "studio_ref_${System.currentTimeMillis()}.jpg",
                width = width,
                height = height
            )
        }.getOrNull()
    }

    suspend fun resizeBytesToPickedImage(
        bytes: ByteArray,
        fileName: String,
        maxDimension: Int = 1024
    ): PickedImage? = withContext(Dispatchers.IO) {
        runCatching {
            val rawBitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return@runCatching null
            val scaledBitmap = scaleBitmapToMaxDim(rawBitmap, maxDimension)
            if (scaledBitmap !== rawBitmap) {
                rawBitmap.recycle()
            }
            val outStream = ByteArrayOutputStream()
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 92, outStream)
            val width = scaledBitmap.width
            val height = scaledBitmap.height
            scaledBitmap.recycle()

            PickedImage(
                bytes = outStream.toByteArray(),
                fileName = fileName.ifBlank { "studio_transfer_${System.currentTimeMillis()}.jpg" },
                width = width,
                height = height
            )
        }.getOrNull()
    }

    private fun scaleBitmapToMaxDim(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val largestSide = max(bitmap.width, bitmap.height)
        if (largestSide <= maxDimension) return bitmap
        val ratio = maxDimension.toFloat() / largestSide.toFloat()
        val newW = (bitmap.width * ratio).roundToInt().coerceAtLeast(1)
        val newH = (bitmap.height * ratio).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, newW, newH, true)
    }

    suspend fun saveMediaToDevice(
        context: Context,
        bytes: ByteArray,
        fileName: String,
        isVideo: Boolean
    ): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val safeName = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
                .ifBlank { if (isVideo) "studio_video_${System.currentTimeMillis()}.mp4" else "studio_image_${System.currentTimeMillis()}.png" }
            val mimeType = when {
                isVideo && safeName.endsWith(".webm", ignoreCase = true) -> "video/webm"
                isVideo -> "video/mp4"
                safeName.endsWith(".jpg", ignoreCase = true) || safeName.endsWith(".jpeg", ignoreCase = true) -> "image/jpeg"
                safeName.endsWith(".webp", ignoreCase = true) -> "image/webp"
                else -> "image/png"
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val collection = if (isVideo) {
                    MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                } else {
                    MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                }
                val relativePath = if (isVideo) {
                    "${Environment.DIRECTORY_MOVIES}/MobileAIStudio"
                } else {
                    "${Environment.DIRECTORY_PICTURES}/MobileAIStudio"
                }
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, safeName)
                    put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath)
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(collection, values) ?: return@runCatching false
                resolver.openOutputStream(uri)?.use { out ->
                    out.write(bytes)
                } ?: return@runCatching false
                values.clear()
                values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                true
            } else {
                val baseDir = context.getExternalFilesDir(
                    if (isVideo) Environment.DIRECTORY_MOVIES else Environment.DIRECTORY_PICTURES
                ) ?: context.filesDir
                val targetFile = File(baseDir, safeName)
                FileOutputStream(targetFile).use { it.write(bytes) }
                true
            }
        }.getOrDefault(false)
    }
}
