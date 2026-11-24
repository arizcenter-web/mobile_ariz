plugins {
    id("ariz.android.feature")
}

android {
    namespace = "com.inmobiliaria.app_ariz.feature.payments"
}

dependencies {
    implementation(project(":core:media"))
    implementation(libs.androidx.activity.compose)
}
