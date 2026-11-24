package com.inmobiliaria.app_ariz.feature.ecosystem.domain.validation

import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.PartnerDraft

/** Campos del formulario que pueden tener error. */
enum class PartnerField { BUSINESS_NAME, RUC, CATEGORY, DESCRIPTION, WHATSAPP, WEBSITE, SOCIAL_LINK, CONTACT_NAME, CONTACT_EMAIL, TERMS }

/** Qué está mal; la pantalla lo traduce a texto con `strings.xml`. */
enum class PartnerFieldError { REQUIRED, INVALID_RUC, INVALID_WHATSAPP, INVALID_URL, INVALID_EMAIL, TERMS_REQUIRED }

/** Reglas puras del formulario, las mismas del web (`partner-form.ts`) y del backend. */
object PartnerFormValidator {
    const val DescriptionMax = 300
    const val OfferMax = 200
    const val BusinessNameMax = 120

    private val Email = Regex("""^[^\s@]+@[^\s@]+\.[^\s@]+$""")
    private val Url = Regex("""^https?://\S+$""", RegexOption.IGNORE_CASE)

    fun validate(draft: PartnerDraft): Map<PartnerField, PartnerFieldError> = buildMap {
        if (draft.businessName.isBlank()) put(PartnerField.BUSINESS_NAME, PartnerFieldError.REQUIRED)
        if (draft.category.isBlank()) put(PartnerField.CATEGORY, PartnerFieldError.REQUIRED)
        if (draft.description.isBlank()) put(PartnerField.DESCRIPTION, PartnerFieldError.REQUIRED)
        if (!isDigits(draft.whatsapp, 9)) put(PartnerField.WHATSAPP, PartnerFieldError.INVALID_WHATSAPP)
        if (!isDigits(draft.ruc, 11)) put(PartnerField.RUC, PartnerFieldError.INVALID_RUC)
        if (draft.website.isNotBlank() && !Url.matches(draft.website.trim())) put(PartnerField.WEBSITE, PartnerFieldError.INVALID_URL)
        if (draft.socialLink.isNotBlank() && !Url.matches(draft.socialLink.trim())) put(PartnerField.SOCIAL_LINK, PartnerFieldError.INVALID_URL)
        if (draft.contactName.isBlank()) put(PartnerField.CONTACT_NAME, PartnerFieldError.REQUIRED)
        if (!Email.matches(draft.contactEmail.trim())) put(PartnerField.CONTACT_EMAIL, PartnerFieldError.INVALID_EMAIL)
        if (!draft.acceptTerms) put(PartnerField.TERMS, PartnerFieldError.TERMS_REQUIRED)
    }

    private fun isDigits(value: String, length: Int) = value.length == length && value.all(Char::isDigit)
}
