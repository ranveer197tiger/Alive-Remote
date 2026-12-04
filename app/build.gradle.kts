plugins {
    id("com.android.application")
}

android {
    namespace = "com.alive.remote"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.alive.remote"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
