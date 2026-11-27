plugins {
    id("com.android.application") version "9.1.0"
}

android {
    namespace = "com.example.lab4entrepreneur"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.lab4entrepreneur"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.8.0")
    implementation("androidx.activity:activity:1.13.0")
}
