plugins {
    id("ariz.android.feature")
}

android {
    namespace = "com.inmobiliaria.app_ariz.feature.agents"
}

dependencies {
    implementation(project(":core:favorites"))
}
