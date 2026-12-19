package com.ctis487.onephoto.util

/* AI - android develeoper
 * Saves photos into the app's private storage (filesDir/photos).
 * Where it comes from: Android developer docs (BitmapFactory for loading a smaller image, ExifInterface to
 * rotate camera photos that are saved sideways). Not from the lectures.
 */

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

// Photos are saved as JPEG files inside the app's private storage (filesDir/photos).
// Only the file path is saved in Room. db shouldnt hold big images
object ImageStorage {

    private fun newFile(context: Context, date: String): File {
        val dir = File(context.filesDir, "photos")
        if (!dir.exists()) dir.mkdirs()
        // time in the name so a replaced photo gets a new file (no old cached image)
        return File(dir, date + "_" + System.currentTimeMillis() + ".jpg")
    }
    //writes img as jpeg quality 90 ve pathı geri çevirir
    fun saveBitmap(context: Context, bitmap: Bitmap, date: String): String {
        val file = newFile(context, date)
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        return file.absolutePath
    }

    // Gallery image: decode a smaller version (max ~1600px) and save it as our own copy
    fun saveFromUri(context: Context, uri: Uri, date: String): String? {
        val bounds = BitmapFactory.Options()
        bounds.inJustDecodeBounds = true
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }

        var sample = 1
        while (bounds.outWidth / sample > 1600 || bounds.outHeight / sample > 1600) sample *= 2

        val options = BitmapFactory.Options()
        options.inSampleSize = sample
        val bitmap = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        } ?: return null
        return saveBitmap(context, rotateIfNeeded(context, uri, bitmap), date)
    }

    // Camera photos are often stored sideways with a rotation tag (EXIF), so turn them upright
    private fun rotateIfNeeded(context: Context, uri: Uri, bitmap: Bitmap): Bitmap {
        val orientation = try {
            context.contentResolver.openInputStream(uri)?.use {
                ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL)

            } ?: ExifInterface.ORIENTATION_NORMAL
        } catch (e: Exception) {
            ExifInterface.ORIENTATION_NORMAL
        }
        val degrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> return bitmap
        }
        val matrix = Matrix()
        matrix.postRotate(degrees)
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    fun delete(path: String) {
        if (path.isNotEmpty()) File(path).delete()
    }
}
