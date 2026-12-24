package com.tervixa.wavemuzix.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream
import java.io.InputStream

object ImageUtils {

    fun compressAndEncodeToBase64(context: Context, uri: Uri, maxWidth: Int = 800, quality: Int = 70): String? {
        return try {
            val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
            val originalBitmap = BitmapFactory.decodeStream(inputStream) ?: return null

            val ratio = originalBitmap.width.toFloat() / originalBitmap.height.toFloat()
            val (width, height) = if (ratio > 1) {

                maxWidth to (maxWidth / ratio).toInt()
            } else {

                (maxWidth * ratio).toInt() to maxWidth
            }

            val scaledBitmap = Bitmap.createScaledBitmap(originalBitmap, width, height, true)

            val outputStream = ByteArrayOutputStream()
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
            val byteArray = outputStream.toByteArray()

            "data:image/jpeg;base64," + Base64.encodeToString(byteArray, Base64.NO_WRAP)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
