plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    namespace = "app.geminix"
    compileSdk = 36
    defaultConfig {
        applicationId = "app.geminix"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
        ndk { abiFilters += listOf("arm64-v8a") }
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17"; freeCompilerArgs += "-Xskip-metadata-version-check" }
    buildTypes { release { isMinifyEnabled = false; signingConfig = signingConfigs.getByName("debug") } }
    packaging { jniLibs { useLegacyPackaging = true } }
}
dependencies { implementation("org.mozilla.geckoview:geckoview:+") }
