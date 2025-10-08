// ✅ Top-level Gradle configuration
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false

    // ✅ Add support for Android library modules (OpenCV)
    id("com.android.library") version "8.5.2" apply false
}
