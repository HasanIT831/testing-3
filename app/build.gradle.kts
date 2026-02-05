plugins {
    // ✅ Plugin wajib
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.gms.google-services") // 🔥 penting untuk Firebase
}

android {
    namespace = "com.example.biodata"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.biodata"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        // ⚠️ Jika kamu pakai Firebase Authentication (Google Sign-In)
        multiDexEnabled = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = "11"
    }

    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.6.11"
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    // ✅ Jetpack Compose
    implementation(platform("androidx.compose:compose-bom:2024.10.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")

    // ✅ Jetpack Compose Navigation
    implementation("androidx.navigation:navigation-compose:2.7.3")

    // ✅ Firebase (pakai BOM agar versi sinkron)
    implementation(platform("com.google.firebase:firebase-bom:34.3.0"))
    implementation("com.google.firebase:firebase-auth")       // 🔥 Untuk Login Google
    implementation("com.google.firebase:firebase-database")   // 🔥 Untuk menyimpan data
    implementation("com.google.firebase:firebase-analytics")  // Opsional

    // ✅ Google Sign-In (wajib untuk login Gmail)
    implementation("com.google.android.gms:play-services-auth:21.1.1")

    // ✅ Material Design (opsional)
    implementation("com.google.android.material:material:1.12.0")

    // ✅ Coil (untuk load gambar di Jetpack Compose)
    implementation("io.coil-kt:coil-compose:2.5.0")

    // ✅ MultiDex jika error metode >64K
    implementation("androidx.multidex:multidex:2.0.1")

    // ✅ Unit Testing
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
}
