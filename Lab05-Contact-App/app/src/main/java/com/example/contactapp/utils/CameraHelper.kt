package com.example.contactapp.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object CameraHelper {
    private const val AVATARS_DIR = "avatars"

    private fun ensureAvatarsDir(context: Context): File {
        val dir = File(context.filesDir, AVATARS_DIR)
        if (!dir.exists() && !dir.mkdirs()) {
            throw IllegalStateException("Cannot create avatars directory.")
        }
        return dir
    }

    fun createAvatarFile(context: Context): File {
        val dir = ensureAvatarsDir(context)
        return File(dir, "avatar_${System.currentTimeMillis()}_${UUID.randomUUID()}.jpg")
    }

    fun getUriForFile(context: Context, file: File): Uri {
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun copyUriToAvatarFile(context: Context, sourceUri: Uri): String? {
        val destination = runCatching { createAvatarFile(context) }.getOrNull() ?: return null
        return try {
            val input = context.contentResolver.openInputStream(sourceUri) ?: return null
            input.use { inStream ->
                FileOutputStream(destination).use { outStream ->
                    inStream.copyTo(outStream)
                }
            }
            if (destination.length() > 0L) {
                destination.absolutePath
            } else {
                destination.delete()
                null
            }
        } catch (_: Exception) {
            destination.delete()
            null
        }
    }

    fun deleteAvatarFile(context: Context, path: String?) {
        if (path.isNullOrBlank()) return
        runCatching {
            val avatarsDir = File(context.filesDir, AVATARS_DIR).canonicalFile
            val target = File(path).canonicalFile
            // Only delete files inside app-specific filesDir/avatars
            if (target.path.startsWith(avatarsDir.path + File.separator) && target.exists()) {
                target.delete()
            }
        }
    }

    fun loadAvatarBitmap(path: String?, maxSizePx: Int = 512): Bitmap? {
        if (path.isNullOrBlank()) return null
        val file = File(path)
        if (!file.exists() || file.length() == 0L) return null

        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            var sampleSize = 1
            while (bounds.outWidth / sampleSize > maxSizePx || bounds.outHeight / sampleSize > maxSizePx) {
                sampleSize *= 2
            }

            val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val raw = BitmapFactory.decodeFile(path, options) ?: return null
            applyExifRotation(path, raw)
        }.getOrNull()
    }

    private fun applyExifRotation(path: String, bitmap: Bitmap): Bitmap {
        val orientation = runCatching {
            ExifInterface(path).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

        val degrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        if (degrees == 0f) return bitmap

        val matrix = Matrix().apply { postRotate(degrees) }
        val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        if (rotated != bitmap) bitmap.recycle()
        return rotated
    }
}
