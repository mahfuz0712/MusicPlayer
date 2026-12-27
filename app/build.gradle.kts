import groovy.json.JsonSlurper

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// metadata.json is the single source of truth for the app version.
val metadata = JsonSlurper().parse(rootProject.file("metadata.json")) as Map<*, *>
val appVersionName = metadata["version"] as? String
    ?: error("metadata.json must contain a string version")
val versionParts = appVersionName.split(".")
require(versionParts.size == 3 && versionParts.all { it.matches(Regex("\\d+")) }) {
    "metadata.json version must use MAJOR.MINOR.PATCH"
}
val appVersionCode = versionParts[0].toInt() * 10000 +
    versionParts[1].toInt() * 100 + versionParts[2].toInt()

fun env(name: String): String? =
    providers.environmentVariable(name).orNull?.takeIf { it.isNotBlank() }
android {
    namespace = "com.mux.musicplayer"
    compileSdk = 34
    defaultConfig {
        applicationId = "com.mux.musicplayer"
        minSdk = 24
        targetSdk = 34
        versionName = appVersionName
        versionCode = appVersionCode
    }
    val releaseStore = env("MUSICPLAYER_KEYSTORE_FILE")
    signingConfigs {
        if (releaseStore != null) {
            create("release") {
                storeFile = file(releaseStore)
                storePassword = env("MUSICPLAYER_KEYSTORE_PASSWORD")
                keyAlias = env("MUSICPLAYER_KEY_ALIAS")
                keyPassword = env("MUSICPLAYER_KEY_PASSWORD")
            }
        }
    }
    val ks = file("debug.keystore")
    if (ks.exists()) {
        signingConfigs {
            getByName("debug") {
                storeFile = ks
                storePassword = "android"
                keyAlias = "androiddebugkey"
                keyPassword = "android"
            }
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.findByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
    composeOptions { kotlinCompilerExtensionVersion = "1.5.14" }
    packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
}
dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.media3:media3-exoplayer:1.3.1")
    implementation("androidx.media3:media3-session:1.3.1")
}
