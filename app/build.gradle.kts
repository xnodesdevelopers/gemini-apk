plugins { id("com.android.application") }
android {
    namespace = "app.geminix"
    compileSdk = 37
    defaultConfig {
        applicationId = "app.geminix"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
        ndk { abiFilters += listOf("arm64-v8a") }
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    buildTypes { release { isMinifyEnabled = false; signingConfig = signingConfigs.getByName("debug") } }
    packaging { jniLibs { useLegacyPackaging = true } }
}
dependencies { implementation("org.mozilla.geckoview:geckoview:+") }
