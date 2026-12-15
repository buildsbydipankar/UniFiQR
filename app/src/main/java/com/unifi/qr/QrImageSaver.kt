package com.unifi.qr

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

object QrImageSaver {
    @Throws(IOException::class)
    fun saveToDownloads(context: Context, bitmap: Bitmap): Uri {
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, "upi-qr-code.png")
            put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }

        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: throw IOException("Android could not create a file in Downloads.")

        try {
            val output = resolver.openOutputStream(uri)
                ?: throw IOException("Android could not open the QR image file.")
            output.use {
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) {
                    throw IOException("The QR image could not be encoded as PNG.")
                }
                it.flush()
            }
            val completed = ContentValues().apply {
                put(MediaStore.MediaColumns.IS_PENDING, 0)
            }
            resolver.update(uri, completed, null, null)
            return uri
        } catch (exception: Exception) {
            resolver.delete(uri, null, null)
            if (exception is IOException) throw exception
            throw IOException("The QR image could not be saved.", exception)
        }
    }

    @Throws(IOException::class)
    fun createShareFile(context: Context, bitmap: Bitmap): File {
        val shareDirectory = File(context.cacheDir, "shared").apply {
            if (!exists() && !mkdirs()) {
                throw IOException("The temporary share folder could not be created.")
            }
        }
        val file = File(shareDirectory, "upi-qr-code.png")
        FileOutputStream(file).use { output ->
            if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)) {
                throw IOException("The QR image could not be encoded as PNG.")
            }
            output.flush()
        }
        return file
    }
}
