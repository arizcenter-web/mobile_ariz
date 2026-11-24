plugins {
    id("ariz.android.feature")
}

android {
    namespace = "com.inmobiliaria.app_ariz.feature.favorites"
}

dependencies {
    implementation(project(":core:favorites"))
}
