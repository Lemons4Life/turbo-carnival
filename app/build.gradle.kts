plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.facecheck.offline"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.facecheck.offline"
        minSdk = 23
        // Retained for compatibility with the existing MacroDroid raw image_path workflow.
        targetSdk = 28
        versionCode = 2
        versionName = "1.2.0-beta"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin { compilerOptions { jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17 } }
}

dependencies {
    // Bundled ML Kit face model: no first-run model download and no network permission.
    implementation("com.google.mlkit:face-detection:16.1.7")
    implementation("androidx.core:core-ktx:1.15.0")
}
