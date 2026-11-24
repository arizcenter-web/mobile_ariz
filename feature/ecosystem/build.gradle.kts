plugins {
    id("ariz.android.feature")
}

android {
    namespace = "com.inmobiliaria.app_ariz.feature.ecosystem"

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        // Sitio web que sirve las fotos de los servicios (/arizclub/*.png): gradle.properties -> arizWebHost.
        buildConfigField("String", "WEB_HOST", "\"${providers.gradleProperty("arizWebHost").get()}\"")
    }
}

dependencies {
    implementation(project(":core:media"))
    implementation(libs.androidx.activity.compose)
}
