plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.mohamedaminelouati.oplayer.feature.music"
    compileSdk = 37

    defaultConfig {
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    lint {
        abortOnError = false
    }
}
