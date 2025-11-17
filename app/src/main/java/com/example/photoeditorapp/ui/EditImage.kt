package com.example.photoeditorapp.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.photoeditorapp.R
import com.jsibbold.zoomage.ZoomageView
import java.io.OutputStream

class EditImage : AppCompatActivity() {

    private lateinit var imgUser: ZoomageView
    private lateinit var imgFrame: ImageView
    private lateinit var btnSave: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_image)

        imgUser = findViewById(R.id.imgSelected)
        imgFrame = findViewById(R.id.imgFrame)
        btnSave = findViewById(R.id.btnSave)

        imgUser.setZoomable(true)
        imgUser.setTranslatable(true)
        imgUser.scaleType = ImageView.ScaleType.FIT_CENTER

        val frameUrl = intent.getStringExtra("FRAME_URL")
        val userUri = intent.getStringExtra("USER_IMAGE_URI")?.let { Uri.parse(it) }

        Glide.with(this).load(userUri).into(imgUser)
        Glide.with(this).load(frameUrl).into(imgFrame)

        btnSave.setOnClickListener { saveFinalImage() }
    }

    private fun saveFinalImage() {
        val finalBitmap = mergeImages() ?: return showToast("Error creating image")

        try {
            val outputStream = getOutputStream() ?: return showToast("Cannot open output stream")
            outputStream.use { finalBitmap.compress(Bitmap.CompressFormat.JPEG, 100, it) }

            showToast("Saved to gallery")
        } catch (e: Exception) {
            showToast("Saving failed: ${e.message}")
        }
    }

    private fun mergeImages(): Bitmap? {
        val width = imgFrame.width
        val height = imgFrame.height
        if (width == 0 || height == 0) return null

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        imgUser.draw(canvas)
        imgFrame.draw(canvas)

        return bitmap
    }

    private fun getOutputStream(): OutputStream? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = android.content.ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, "photo_${System.currentTimeMillis()}.jpg")
                put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                put(MediaStore.MediaColumns.RELATIVE_PATH, "DCIM/PhotoEditorApp")
            }
            val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            uri?.let { contentResolver.openOutputStream(it) }
        } else {
            val dir = android.os.Environment
                .getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DCIM)
            java.io.File(dir, "photo_${System.currentTimeMillis()}.jpg")
                .outputStream()
        }
    }

    private fun showToast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}