package com.homeautomation.threed.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class ImageCaptureManager(private val context: Context) {

    fun saveImage(bitmap: Bitmap, filename: String): String? {
        return try {
            val file = File(context.getExternalFilesDir(null), filename)
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            file.absolutePath
        } catch (e: IOException) {
            e.printStackTrace()
            null
        }
    }

    fun loadImage(path: String): Bitmap? {
        return BitmapFactory.decodeFile(path)
    }

    fun deleteImage(path: String): Boolean {
        val file = File(path)
        return file.delete()
    }

    fun getAllRoomImages(roomId: String): List<String> {
        val dir = context.getExternalFilesDir(null)
        return dir?.listFiles { file ->
            file.name.startsWith(roomId) && file.extension == "jpg"
        }?.map { it.absolutePath } ?: emptyList()
    }
}
