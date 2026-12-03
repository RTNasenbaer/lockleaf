plugins {
    alias(libs.plugins.android.application) apply false
    // Not applied anywhere: declaring it pins the Kotlin Gradle Plugin version that AGP's built-in Kotlin uses.
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
}
