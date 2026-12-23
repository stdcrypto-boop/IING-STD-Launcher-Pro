plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.iingstd.launcher"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.iingstd.launcher"
        minSdk = 23
        targetSdk = 28
        versionCode = 10
        versionName = "1.0.0-tv"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
