
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("kotlin-kapt")
}

android {
    namespace = "com.morface.sadeaccounting"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.morface.sadeaccounting"
        minSdk = 26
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
    buildFeatures {
        compose = true
    }
    buildToolsVersion = "36.0.0"
}

dependencies {

    implementation (libs.core.ktx)
    implementation (libs.lifecycle.runtime.ktx)
    implementation (libs.activity.compose)
    implementation (libs.androidx.compose.ui.ui)
    implementation (libs.androidx.compose.ui.ui.graphics)
    implementation (libs.androidx.compose.ui.ui.tooling.preview)
    implementation (libs.lifecycle.viewmodel.compose)

    // Room Database
    implementation (libs.room.runtime)
    implementation (libs.androidx.room.ktx)
    implementation(platform(libs.androidx.compose.compose.bom))
    implementation(libs.androidx.compose.material3.material3)
    kapt (libs.androidx.room.compiler)

    // Coroutines
    implementation(libs.kotlinx.coroutines.android)

    androidTestImplementation (libs.androidx.junit)
    androidTestImplementation (libs.androidx.espresso.core)
    androidTestImplementation (libs.androidx.compose.ui.ui.test.junit4)
    debugImplementation (libs.androidx.compose.ui.ui.tooling)
    debugImplementation (libs.androidx.compose.ui.ui.test.manifest)
}