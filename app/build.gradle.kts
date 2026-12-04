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
        versionCode = 2
        versionName = "1.1"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("org.nanohttpd:nanohttpd:2.3.1")
}
