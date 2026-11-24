plugins {
    id("ariz.android.library")
    id("ariz.android.compose")
}

android {
    namespace = "com.inmobiliaria.app_ariz.core.designsystem"
}

dependencies {
    api(libs.androidx.compose.material3)
}
