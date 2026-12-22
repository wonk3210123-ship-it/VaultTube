plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.androidx.baselineprofile)
}

android {
    namespace = "com.mohamedaminelouati.oplayer"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.vaulttube.app"
        minSdk = 26
        targetSdk = 37
        versionCode = 12
        versionName = "2.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // La firma se lee de gradle.properties o del entorno. Nunca hay secretos en Git.
    val vaultStoreFile = providers.gradleProperty("VAULT_STORE_FILE").orNull
        ?: System.getenv("VAULT_STORE_FILE")
    val vaultStorePassword = providers.gradleProperty("VAULT_STORE_PASSWORD").orNull
        ?: System.getenv("VAULT_STORE_PASSWORD")
    val vaultKeyAlias = providers.gradleProperty("VAULT_KEY_ALIAS").orNull
        ?: System.getenv("VAULT_KEY_ALIAS")
    val vaultKeyPassword = providers.gradleProperty("VAULT_KEY_PASSWORD").orNull
        ?: System.getenv("VAULT_KEY_PASSWORD")
    val hasVaultSigning = vaultStoreFile != null && vaultStorePassword != null &&
        vaultKeyAlias != null && vaultKeyPassword != null && file(vaultStoreFile).exists()

    signingConfigs {
        if (hasVaultSigning) {
            create("release") {
                storeFile = file(vaultStoreFile!!)
                storePassword = vaultStorePassword
                keyAlias = vaultKeyAlias
                keyPassword = vaultKeyPassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (hasVaultSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
        create("fastDebug") {
            initWith(getByName("release"))
            signingConfig = signingConfigs.getByName("debug")
            isProfileable = true
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
        isCoreLibraryDesugaringEnabled = true
    }
    buildFeatures {
        compose = true
    }
    testOptions {
        unitTests.isIncludeAndroidResources = true
        screenshotTests.create("screenshotTest") {
            engineVersion = "0.0.1-alpha16"
            targetVariants.add("debug")
            dependencies {
                implementation(libs.androidx.compose.ui.tooling)
                implementation("com.android.tools.screenshot:screenshot-validation-api:0.0.1-alpha16")
            }
        }
    }
    lint {
        abortOnError = false
    }
}

baselineProfile {
    saveInSrc = true
}

androidComponents {
    beforeVariants(selector().all()) { variant ->
        (variant as com.android.build.api.variant.HasUnitTestBuilder).enableUnitTest = true
    }
}

dependencies {
    implementation(project(":core:innertube"))
    implementation(project(":feature:music"))
    constraints {
        implementation(libs.wire.runtime)
    }
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.animation.core)
    implementation(libs.androidx.compose.foundation.layout)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.text)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation("com.google.code.gson:gson:2.15.0")
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.ui)
    implementation(libs.androidx.media3.common)
    implementation(libs.androidx.media3.session)
    implementation("androidx.media3:media3-exoplayer-hls:1.11.1")
    implementation("androidx.media3:media3-exoplayer-dash:1.11.1")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.github.TeamNewPipe:NewPipeExtractor:v0.27.1")
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.5")
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)

    implementation(libs.androidx.paging.runtime)
    implementation(libs.androidx.paging.compose)

    implementation(libs.coil.compose)
    implementation(libs.coil.video)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.palette)
    implementation("androidx.profileinstaller:profileinstaller:1.4.1")
    implementation(libs.haze)
    implementation(libs.haze.materials)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    baselineProfile(project(":baselineprofile"))
}
