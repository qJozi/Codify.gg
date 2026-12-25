plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }

android {
    namespace = "com.codity.studio"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.codity.studio"
        minSdk = 23
        targetSdk = 32
        versionCode = 7
        versionName = "4.0.0"
    }
    buildTypes { release { isMinifyEnabled = false } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
    packaging { jniLibs { useLegacyPackaging = true } }
}

dependencies {
    implementation(files("libs/discord_partner_sdk.jar"))
    implementation(files("libs/libwebrtc.jar"))
}
