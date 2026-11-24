plugins {
    id("ariz.android.feature")
}

android {
    namespace = "com.inmobiliaria.app_ariz.feature.projects"
}

dependencies {
    implementation(project(":core:catalog"))
    implementation(project(":core:leads"))
    implementation(libs.play.services.maps)
    implementation(libs.maps.compose)
}
