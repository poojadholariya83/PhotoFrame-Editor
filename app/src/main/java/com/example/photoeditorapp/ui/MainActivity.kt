package com.example.photoeditorapp.ui


import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.bumptech.glide.Glide
import com.example.photoeditorapp.R
import com.example.photoeditorapp.network.ApiConfig
import com.example.photoeditorapp.ui.ImageFrame
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_CATEGORY_ID = "CATEGORY_ID"
    }

    private lateinit var imgBoy: ImageView
    private lateinit var imgGirl: ImageView
    private lateinit var btnBoy: Button
    private lateinit var btnGirl: Button
    private lateinit var progress: ProgressBar
    private lateinit var tvError: TextView

    private var boyCategoryId = 0
    private var girlCategoryId = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        initViews()
        loadCategories()

        btnBoy.setOnClickListener { openFrameScreen(boyCategoryId) }
        btnGirl.setOnClickListener { openFrameScreen(girlCategoryId) }

        imgBoy.setOnClickListener { openFrameScreen(boyCategoryId) }
        imgGirl.setOnClickListener { openFrameScreen(girlCategoryId) }
    }

    private fun initViews() {
        imgBoy = findViewById(R.id.imgBoy)
        imgGirl = findViewById(R.id.imgGirl)
        btnBoy = findViewById(R.id.btnBoy)
        btnGirl = findViewById(R.id.btnGirl)
        progress = findViewById(R.id.progress)
        tvError = findViewById(R.id.tvError)
    }

    private fun loadCategories() {
        progress.visibility = ProgressBar.VISIBLE
        tvError.visibility = TextView.GONE

        val request = object : StringRequest(
            Request.Method.POST,
            "${ApiConfig.BASE_URL}/api/v1/getCategoriesByPackageName",
            { response ->
                progress.visibility = ProgressBar.GONE
                parseCategoryResponse(response)
            },
            { error ->
                progress.visibility = ProgressBar.GONE
                tvError.text = "API error: ${error.message}"
                tvError.visibility = TextView.VISIBLE
            }
        ) {
            override fun getParams() = hashMapOf(
                "language_name" to "English",
                "package_name" to "demo"
            )

            override fun getHeaders() = hashMapOf(
                "Authorization" to ApiConfig.TOKEN
            )
        }

        Volley.newRequestQueue(this).add(request)
    }

    private fun parseCategoryResponse(response: String) {
        try {
            val json = JSONObject(response)
            if (!json.optBoolean("success")) {
                tvError.text = "API returned failure"
                tvError.visibility = TextView.VISIBLE
                return
            }

            val data = json.getJSONArray("data")

            val boyObj = data.getJSONObject(0)
            val girlObj = data.getJSONObject(1)

            boyCategoryId = boyObj.getInt("category_id")
            girlCategoryId = girlObj.getInt("category_id")

            val boyImageUrl = "${ApiConfig.BASE_URL}/upload/${boyObj.getString("category_image").replace(" ", "%20")}"
            val girlImageUrl = "${ApiConfig.BASE_URL}/upload/${girlObj.getString("category_image").replace(" ", "%20")}"

            Glide.with(this).load(boyImageUrl).into(imgBoy)
            Glide.with(this).load(girlImageUrl).into(imgGirl)

        } catch (e: Exception) {
            tvError.text = "Parsing error: ${e.message}"
            tvError.visibility = TextView.VISIBLE
        }
    }

    private fun openFrameScreen(categoryId: Int) {
        if (categoryId == 0) {
            Toast.makeText(this, "Category not loaded yet", Toast.LENGTH_SHORT).show()
            return
        }

        val intent = Intent(this, ImageFrame::class.java)
        intent.putExtra(EXTRA_CATEGORY_ID, categoryId)
        startActivity(intent)
    }
}