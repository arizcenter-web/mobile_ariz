plugins {
    id("ariz.android.library")
    id("ariz.android.hilt")
}

android {
    namespace = "com.inmobiliaria.app_ariz.core.common"

    buildFeatures {
        buildConfig = true
    }

    // Datos de la cuenta de ARIZ para depósitos y transferencias (los mismos NEXT_PUBLIC_PAYMENT_* del web).
    // Se definen en ~/.gradle/gradle.properties o con -P; sin ellos la app pide contactar a ARIZ.
    defaultConfig {
        fun payment(name: String) = "\"" + providers.gradleProperty(name).orElse("").get().replace("\\", "\\\\").replace("\"", "\\\"") + "\""
        buildConfigField("String", "PAYMENT_YAPE_PLIN", payment("arizPaymentYapePlin"))
        buildConfigField("String", "PAYMENT_BANK_NAME", payment("arizPaymentBankName"))
        buildConfigField("String", "PAYMENT_BANK_ACCOUNT", payment("arizPaymentBankAccount"))
        buildConfigField("String", "PAYMENT_BANK_CCI", payment("arizPaymentBankCci"))
        buildConfigField("String", "PAYMENT_ACCOUNT_HOLDER", payment("arizPaymentAccountHolder"))
    }
}
