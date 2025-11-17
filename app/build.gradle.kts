plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("org.jetbrains.kotlin.kapt") // Added for Glide compiler
}

android {
    namespace = "com.example.photoeditorapp"

    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.example.photoeditorapp"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {

    // --------------------
    // Existing dependencies
    // --------------------
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // --------------------
    // Added dependencies
    // --------------------

    // Volley (API calls)
    implementation("com.android.volley:volley:1.2.1")

    // Glide (Image loading)
    implementation("com.github.bumptech.glide:glide:4.15.1")
    kapt("com.github.bumptech.glide:compiler:4.15.1")
    /// Glide for image loading
    implementation("com.github.bumptech.glide:glide:4.15.1")
    kapt("com.github.bumptech.glide:compiler:4.15.1") // use 'kapt' instead of annotationProcessor

    // uCrop for cropping images
    implementation("com.github.yalantis:ucrop:2.2.8")

    // Dexter for permissions handling
    implementation("com.karumi:dexter:6.2.3")

    // Zoomage library for pinch/zoom/move
    implementation("com.jsibbold:zoomage:1.3.1")
}