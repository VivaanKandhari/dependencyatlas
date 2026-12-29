plugins { id("com.android.application"); id("org.jetbrains.kotlin.android"); id("org.jetbrains.kotlin.plugin.compose") }
android {
    namespace = "com.vivaankandhari.dependencyatlas"
    compileSdk = 35
    defaultConfig { applicationId = "com.vivaankandhari.dependencyatlas"; minSdk = 35; targetSdk = 35; versionCode = 1; versionName = "0.1"; ndk { abiFilters.add("arm64-v8a") } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_11; targetCompatibility = JavaVersion.VERSION_11 }
    kotlinOptions { jvmTarget = "11" }
    buildFeatures { compose = true }
    androidResources { noCompress += listOf("glb") }
}
dependencies {
    implementation("androidx.core:core-ktx:1.13.0")
    implementation(platform("com.pico.spatial:bom:6.0.0"))
    implementation("com.pico.spatial.core:core")
    implementation("com.pico.spatial.ui:platform")
    implementation("com.pico.spatial.ui:foundation")
    implementation("com.pico.spatial.ui:design")
    testImplementation("junit:junit:4.13.2")
}
configurations.all { resolutionStrategy { exclude("androidx.compose.ui", "ui"); exclude("androidx.compose.ui", "ui-graphics"); exclude("androidx.compose.ui", "ui-text"); exclude("androidx.compose.foundation", "foundation") } }
