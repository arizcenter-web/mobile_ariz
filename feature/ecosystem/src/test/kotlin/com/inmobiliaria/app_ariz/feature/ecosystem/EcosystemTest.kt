package com.inmobiliaria.app_ariz.feature.ecosystem

import com.inmobiliaria.app_ariz.core.common.AppError
import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.feature.ecosystem.data.mapper.toBody
import com.inmobiliaria.app_ariz.feature.ecosystem.data.mapper.toDomain
import com.inmobiliaria.app_ariz.feature.ecosystem.data.remote.dto.MyPartnerDto
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.EcosystemServices
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.MyPartner
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.PartnerDraft
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.PartnerStatus
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.PublicPartner
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.repository.EcosystemRepository
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.usecase.CreatePartnerUseCase
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.usecase.LoadServicePartnersUseCase
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.validation.PartnerField
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.validation.PartnerFieldError
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.validation.PartnerFormValidator
import com.inmobiliaria.app_ariz.feature.ecosystem.ui.imageUrl
import com.inmobiliaria.app_ariz.feature.ecosystem.ui.service.PartnerFormState
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private val Valid = PartnerDraft(
    businessName = "Ferretería Sol", ruc = "20123456789", category = "Ferretería", description = "Todo para tu obra",
    whatsapp = "987654321", contactName = "Ana", contactEmail = "ana@sol.pe", acceptTerms = true,
)

private class FakeRepository(
    private val mine: AppResult<List<MyPartner>> = AppResult.Success(emptyList()),
) : EcosystemRepository {
    var created = 0
    var myRequested = 0
    override suspend fun publicPartners(serviceSlug: String): AppResult<List<PublicPartner>> = AppResult.Success(emptyList())
    override suspend fun myPartners(): AppResult<List<MyPartner>> = mine.also { myRequested++ }
    override suspend fun create(serviceSlug: String, draft: PartnerDraft): AppResult<Unit> = AppResult.Success(Unit).also { created++ }
}

class EcosystemTest {

    @Test
    fun `un formulario completo no tiene errores`() {
        assertTrue(PartnerFormValidator.validate(Valid).isEmpty())
    }

    @Test
    fun `el formulario vacio marca los campos obligatorios`() {
        val errors = PartnerFormValidator.validate(PartnerDraft())
        assertEquals(PartnerFieldError.REQUIRED, errors[PartnerField.BUSINESS_NAME])
        assertEquals(PartnerFieldError.INVALID_RUC, errors[PartnerField.RUC])
        assertEquals(PartnerFieldError.INVALID_WHATSAPP, errors[PartnerField.WHATSAPP])
        assertEquals(PartnerFieldError.INVALID_EMAIL, errors[PartnerField.CONTACT_EMAIL])
        assertEquals(PartnerFieldError.TERMS_REQUIRED, errors[PartnerField.TERMS])
        assertNull("el logo y la promocion son opcionales", errors[PartnerField.WEBSITE])
    }

    @Test
    fun `el RUC y el WhatsApp piden solo digitos de su largo`() {
        assertEquals(PartnerFieldError.INVALID_RUC, PartnerFormValidator.validate(Valid.copy(ruc = "2012345678"))[PartnerField.RUC])
        assertEquals(PartnerFieldError.INVALID_RUC, PartnerFormValidator.validate(Valid.copy(ruc = "2012345678a"))[PartnerField.RUC])
        assertEquals(PartnerFieldError.INVALID_WHATSAPP, PartnerFormValidator.validate(Valid.copy(whatsapp = "98765432"))[PartnerField.WHATSAPP])
    }

    @Test
    fun `los enlaces opcionales deben ser completos solo si se escriben`() {
        assertTrue(PartnerFormValidator.validate(Valid.copy(website = "https://sol.pe", socialLink = "http://fb.com/sol")).isEmpty())
        assertEquals(PartnerFieldError.INVALID_URL, PartnerFormValidator.validate(Valid.copy(website = "sol.pe"))[PartnerField.WEBSITE])
        assertEquals(PartnerFieldError.INVALID_URL, PartnerFormValidator.validate(Valid.copy(socialLink = "fb"))[PartnerField.SOCIAL_LINK])
    }

    @Test
    fun `un formulario invalido no llega al backend`() = runBlocking {
        val repository = FakeRepository()
        val result = CreatePartnerUseCase(repository)("business", Valid.copy(acceptTerms = false))
        assertTrue(result is AppResult.Failure)
        assertEquals(0, repository.created)
        assertTrue(CreatePartnerUseCase(repository)("business", Valid) is AppResult.Success)
        assertEquals(1, repository.created)
    }

    @Test
    fun `los textos opcionales vacios viajan como nulos y los demas sin espacios`() {
        val body = Valid.copy(businessName = " Ferretería Sol ", offer = "  ", website = " https://sol.pe ").toBody("business", logoUrl = null)
        assertEquals("Ferretería Sol", body.businessName)
        assertNull(body.offer)
        assertEquals("https://sol.pe", body.website)
        assertNull(body.socialLink)
        assertNull(body.logoUrl)
        assertEquals("business", body.serviceSlug)
    }

    @Test
    fun `sin sesion no se piden las solicitudes propias y con sesion solo las del servicio`() = runBlocking {
        val mine = listOf(
            MyPartner("1", "business", "Sol", PartnerStatus.ACTIVE, "2027-01-21"),
            MyPartner("2", "impulsa", "Playa", PartnerStatus.PENDING, null),
        )
        val repository = FakeRepository(mine = AppResult.Success(mine))
        val load = LoadServicePartnersUseCase(repository)

        assertTrue((load("business", signedIn = false) as AppResult.Success).data.mine.isEmpty())
        assertEquals(0, repository.myRequested)

        assertEquals(listOf("1"), (load("business", signedIn = true) as AppResult.Success).data.mine.map { it.id })
    }

    @Test
    fun `si fallan las solicitudes propias solo se dejan de mostrar`() = runBlocking {
        val repository = FakeRepository(mine = AppResult.Failure(AppError.Network()))
        val result = LoadServicePartnersUseCase(repository)("business", signedIn = true)
        assertTrue((result as AppResult.Success).data.mine.isEmpty())
    }

    @Test
    fun `la vigencia se lee como dia y un estado desconocido queda en proceso`() {
        val partner = MyPartnerDto("1", "business", "Sol", "ACTIVE", "2027-01-21T00:00:00.000Z").toDomain()
        assertEquals("2027-01-21", partner.paidUntil)
        assertEquals(PartnerStatus.PENDING, MyPartnerDto("2", status = "??").toDomain().status)
    }

    @Test
    fun `solo Business e Impulsa admiten empresas y Club tiene su propia pantalla`() {
        assertEquals(listOf("business", "impulsa"), EcosystemServices.All.filter { it.acceptsPartners }.map { it.slug })
        assertTrue(EcosystemServices.bySlug("club")!!.isClub)
        assertFalse(EcosystemServices.bySlug("business")!!.isClub)
        assertNull(EcosystemServices.bySlug("otro"))
        // Como en el web: ARCLUB va justo después de ARIZ Club.
        assertEquals(listOf("club", "arclub"), EcosystemServices.All.take(2).map { it.slug })
        assertEquals(EcosystemServices.All.size, EcosystemServices.All.map { it.slug }.toSet().size)
    }

    @Test
    fun `cada servicio tiene su foto en el sitio web`() {
        assertEquals("https://ariz.pe/arizclub/bussines.png", EcosystemServices.bySlug("business")!!.imageUrl("ariz.pe"))
        assertTrue(EcosystemServices.All.all { it.imagePath.startsWith("/arizclub/") })
        assertEquals(EcosystemServices.All.size, EcosystemServices.All.map { it.imagePath }.toSet().size)
    }

    @Test
    fun `el formulario sabe si hay datos que se perderian`() {
        val prefilled = PartnerDraft(contactName = "Ana", contactEmail = "ana@sol.pe")
        assertFalse(PartnerFormState(prefilled).isDirty(prefilled))
        assertTrue(PartnerFormState(prefilled.copy(businessName = "Sol")).isDirty(prefilled))
        assertTrue(PartnerFormState(prefilled.copy(logoUri = "content://logo")).isDirty(prefilled))
    }
}
