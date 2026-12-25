plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "id.bmtalmuhajirin.keyboard"
    compileSdk = 35

    defaultConfig {
        applicationId = "id.bmtalmuhajirin.keyboard"
        minSdk = 23
        targetSdk = 35
        versionCode = 2
        versionName = "0.2.0"
    }

    signingConfigs {
        create("release") {
            val storeFilePath = System.getenv("BMT_RELEASE_KEYSTORE_FILE")
            if (!storeFilePath.isNullOrBlank()) {
                storeFile = file(storeFilePath)
            }
            storePassword = System.getenv("BMT_RELEASE_STORE_PASSWORD")
            keyAlias = System.getenv("BMT_RELEASE_KEY_ALIAS")
            keyPassword = System.getenv("BMT_RELEASE_KEY_PASSWORD")
        }
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
        }
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
