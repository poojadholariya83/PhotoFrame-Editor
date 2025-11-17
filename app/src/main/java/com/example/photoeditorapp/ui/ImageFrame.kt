package com.example.photoeditorapp.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.GridLayoutManager
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.example.photoeditorapp.R
import com.example.photoeditorapp.network.ApiConfig
import com.example.photoeditorapp.ui.EditImage
import com.karumi.dexter.Dexter
import com.karumi.dexter.MultiplePermissionsReport
import com.karumi.dexter.listener.multi.MultiplePermissionsListener
import com.yalantis.ucrop.UCrop
import org.json.JSONObject
import java.io.File

class ImageFrame : AppCompatActivity() {

    private lateinit var recyclerView: androidx.recyclerview.widget.RecyclerView
    private val frameList = mutableListOf<String>()
    private var selectedFrameUrl: String? = null
    private var cameraFile: File? = null

    companion object {
        const val IMAGE_PATH = "/upload/"
    }

    private val cameraLauncher =
        registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.TakePicture()) { success ->
            if (success && cameraFile?.exists() == true) {
                val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", cameraFile!!)
                startCrop(uri)
            } else {
                Toast.makeText(this, "Camera capture failed", Toast.LENGTH_SHORT).show()
            }
        }

    private val galleryLauncher =
        registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.GetContent()) { uri ->
            uri?.let { startCrop(it) } ?: showToast("No image selected")
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_image_frame)

        recyclerView = findViewById(R.id.recyclerView)
        recyclerView.layoutManager = GridLayoutManager(this, 2)

        val categoryId = intent.getIntExtra("CATEGORY_ID", 0)
        if (categoryId != 0) fetchFrames(categoryId)
    }

    private fun fetchFrames(categoryId: Int) {
        val url = "${ApiConfig.BASE_URL}/api/v1/getImagesByCategoryId"

        val body = JSONObject().apply {
            put("package_name", "demo")
            put("category_id", categoryId.toString())
        }

        val request = object : JsonObjectRequest(Method.POST, url, body,
            { response ->
                if (response.optString("status") == "success") {
                    val images = response.getJSONArray("categories")
                        .getJSONObject(0)
                        .getJSONArray("images")

                    for (i in 0 until images.length()) {
                        frameList.add(
                            ApiConfig.BASE_URL + IMAGE_PATH +
                                    images.getString(i).replace(" ", "%20")
                        )
                    }

                    recyclerView.adapter = FrameAdapter(frameList) {
                        selectedFrameUrl = it
                        showImagePickerDialog()
                    }
                }
            },
            { showToast("API error: ${it.message}") }
        ) {
            override fun getHeaders() = hashMapOf(
                "Authorization" to ApiConfig.TOKEN,
                "Content-Type" to "application/json"
            )
        }

        Volley.newRequestQueue(this).add(request)
    }

    private fun showImagePickerDialog() {
        AlertDialog.Builder(this)
            .setTitle("Select Image")
            .setItems(arrayOf("Camera", "Gallery")) { _, which ->
                if (which == 0) requestCameraPermissions()
                else requestGalleryPermissions()
            }
            .show()
    }

    private fun requestCameraPermissions() {
        val permissions = mutableListOf(Manifest.permission.CAMERA)
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q)
            permissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)

        Dexter.withContext(this)
            .withPermissions(permissions)
            .withListener(simplePermissionListener { openCamera() })
            .check()
    }

    private fun requestGalleryPermissions() {
        val permissions = mutableListOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                Manifest.permission.READ_MEDIA_IMAGES
            else
                Manifest.permission.READ_EXTERNAL_STORAGE
        )

        Dexter.withContext(this)
            .withPermissions(permissions)
            .withListener(simplePermissionListener { openGallery() })
            .check()
    }

    private fun openCamera() {
        cameraFile = File(externalCacheDir, "camera_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", cameraFile!!)
        cameraLauncher.launch(uri)
    }

    private fun openGallery() = galleryLauncher.launch("image/*")

    private fun startCrop(uri: Uri) {
        val dest = Uri.fromFile(File(cacheDir, "crop_${System.currentTimeMillis()}.jpg"))

        val options = UCrop.Options().apply {
            setCompressionFormat(Bitmap.CompressFormat.JPEG)
            setCompressionQuality(100)
        }

        UCrop.of(uri, dest)
            .withOptions(options)
            .withAspectRatio(1f, 1f)
            .start(this)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == UCrop.REQUEST_CROP && resultCode == Activity.RESULT_OK) {
            val uri = UCrop.getOutput(data!!) ?: return
            openEditor(uri.toString())
        }
    }

    private fun openEditor(imageUri: String) {
        val intent = Intent(this, EditImage::class.java)
        intent.putExtra("FRAME_URL", selectedFrameUrl)
        intent.putExtra("USER_IMAGE_URI", imageUri)
        startActivity(intent)
    }

    private fun simplePermissionListener(onGranted: () -> Unit) =
        object : MultiplePermissionsListener {
            override fun onPermissionsChecked(report: MultiplePermissionsReport) {
                if (report.areAllPermissionsGranted()) onGranted()
                else showToast("Permission denied")
            }

            override fun onPermissionRationaleShouldBeShown(
                p0: MutableList<com.karumi.dexter.listener.PermissionRequest>?,
                token: com.karumi.dexter.PermissionToken?
            ) {
                token?.continuePermissionRequest()
            }
        }

    private fun showToast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}