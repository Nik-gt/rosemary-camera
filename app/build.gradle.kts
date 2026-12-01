plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.camera.universal"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.camera.universal"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "0.1.1"
    }

    applicationVariants.all {
        val variant = this
        val versionName = variant.versionName.replace(".", "_")
        val apkName = "rosemary-camera-V.${variant.versionName}"

        variant.outputs.forEach { output ->
            val outputContainer = output as com.android.build.gradle.internal.api.ApkVariantOutputImpl
            outputContainer.outputFileName = "${apkName}.apk"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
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
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.lifecycle:lifecycle-viewmodel-savedstate:2.6.1")
}
