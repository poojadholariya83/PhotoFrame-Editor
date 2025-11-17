package com.example.photoeditorapp.utils

import android.app.Activity
import android.graphics.Bitmap
import android.net.Uri
import java.io.File

object Utils {
    fun bitmapToUri(activity: Activity, bitmap: Bitmap): Uri {
        val file = File(activity.cacheDir, "img_${System.currentTimeMillis()}.jpg")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 100, it) }
        return Uri.fromFile(file)
    }
}
