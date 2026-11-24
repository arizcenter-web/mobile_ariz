plugins {
    id("ariz.android.feature")
}

android {
    namespace = "com.inmobiliaria.app_ariz.feature.club"
}

dependencies {
    implementation(project(":core:catalog"))
}
