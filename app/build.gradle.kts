plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.pieceofmind.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.pieceofmind.app"
        minSdk = 31 // widgets can only hold a real Switch from Android 12
        targetSdk = 34
        versionCode = 1
        versionName = "0.1"
    }

    buildTypes {
        release {
            // Signed with the local debug key: fine for sideloading, not for Google Play.
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
