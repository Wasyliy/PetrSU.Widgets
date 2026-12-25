import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val ksProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

android {
    namespace = "dev.petrsu.widgets"
    compileSdk = 35

    defaultConfig {
        applicationId = "dev.petrsu.widgets"
        minSdk = 26
        targetSdk = 35
        versionCode = 5
        versionName = "3.2.0"
    }

    signingConfigs {
        create("release") {
            val sf = ksProps.getProperty("storeFile") ?: System.getenv("PETRSU_STORE_FILE")
            if (!sf.isNullOrBlank()) {
                storeFile = rootProject.file(sf)
                storePassword = ksProps.getProperty("storePassword") ?: System.getenv("PETRSU_STORE_PASS")
                keyAlias = ksProps.getProperty("keyAlias") ?: System.getenv("PETRSU_KEY_ALIAS") ?: "petrsu"
                keyPassword = ksProps.getProperty("keyPassword") ?: System.getenv("PETRSU_KEY_PASS")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            isDebuggable = false
            if (signingConfigs.getByName("release").storeFile != null) {
                signingConfig = signingConfigs.getByName("release")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.10.01")
    implementation(composeBom)
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
}
