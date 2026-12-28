import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

// Lokasi dan kata sandi kunci rilis. File ini tidak ikut disimpan ke Git.
val fileKunci = rootProject.file("keystore.properties")
val kunci = Properties().apply {
    if (fileKunci.exists()) fileKunci.inputStream().use { load(it) }
}

android {
    namespace = "id.belajarandroid.patungan"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "id.belajarandroid.patungan"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (fileKunci.exists()) {
            create("rilis") {
                storeFile = rootProject.file(kunci.getProperty("storeFile"))
                storePassword = kunci.getProperty("storePassword")
                keyAlias = kunci.getProperty("keyAlias")
                keyPassword = kunci.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            optimization {
                enable = true
            }
            // null kalau keystore.properties tidak ada: APK-nya tetap jadi, tetapi tanpa tanda tangan.
            signingConfig = signingConfigs.findByName("rilis")
        }
    }
    buildFeatures {
        viewBinding = true
    }
    testOptions {
        animationsDisabled = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.core)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    implementation(libs.recyclerview)
    implementation(libs.lifecycle.viewmodel)
    implementation(libs.lifecycle.viewmodel.savedstate)
    implementation(libs.lifecycle.livedata)
    testImplementation(libs.junit)
    testImplementation(libs.arch.core.testing)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.espresso.intents)
    androidTestImplementation(libs.espresso.contrib)
}
