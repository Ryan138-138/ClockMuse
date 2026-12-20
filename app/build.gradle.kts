plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.example.clockmuse"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.example.clockmuse"
        minSdk = 23
        targetSdk = 33
        versionCode = 3
        versionName = "1.2-lite"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
