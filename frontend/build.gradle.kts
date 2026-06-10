// Root build.gradle.kts (frontend)
//plugins {
//    alias(libs.plugins.android.application) apply false
//    alias(libs.plugins.kotlin.compose) apply false
//    alias(libs.plugins.kotlin.serialization) apply false
//    // ← Remove kotlin.android from here entirely
//}


// Top-level build file
//plugins {
//    alias(libs.plugins.android.application) apply false
//}
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}