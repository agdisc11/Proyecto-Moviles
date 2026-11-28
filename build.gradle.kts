// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.hilt.android) apply false                    // Hilt
    alias(libs.plugins.ksp) apply false                    // KSP
    alias(libs.plugins.kotlin.serialization) apply false    // kotlinx.serialization
    alias(libs.plugins.google.services) apply false        // Firebase (google-services)
}