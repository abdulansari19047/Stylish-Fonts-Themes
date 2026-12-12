plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.stylishfonts.themes"
    compileSdk = 36

    defaultConfig {
        // NOTE: applicationId can be changed before Play Store launch.
        // After publishing it can never change (changing it = a brand-new app).
        applicationId = "com.stylishfonts.themes"
        minSdk = 26
        targetSdk = 36
        versionCode = 2
        versionName = "1.1"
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
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

// No third-party dependencies in Phase 1 on purpose: framework widgets only,
// so there is almost nothing that can break the first build.
dependencies {
}
