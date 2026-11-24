package com.inmobiliaria.app_ariz.feature.club

import androidx.compose.ui.graphics.Color
import com.inmobiliaria.app_ariz.core.common.AppError
import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.core.model.project.ProjectCategory
import com.inmobiliaria.app_ariz.feature.club.data.mapper.toBody
import com.inmobiliaria.app_ariz.feature.club.data.mapper.toDomain
import com.inmobiliaria.app_ariz.feature.club.data.remote.dto.ClubPlanDto
import com.inmobiliaria.app_ariz.feature.club.data.remote.dto.MyClubMembershipDto
import com.inmobiliaria.app_ariz.feature.club.domain.model.ArizProject
import com.inmobiliaria.app_ariz.feature.club.domain.model.ClubOverview
import com.inmobiliaria.app_ariz.feature.club.domain.model.ClubPlan
import com.inmobiliaria.app_ariz.feature.club.domain.model.ClubStatus
import com.inmobiliaria.app_ariz.feature.club.domain.model.MaritalStatus
import com.inmobiliaria.app_ariz.feature.club.domain.model.MyClubMembership
import com.inmobiliaria.app_ariz.feature.club.domain.model.PurchaseType
import com.inmobiliaria.app_ariz.feature.club.domain.model.SubscriptionDraft
import com.inmobiliaria.app_ariz.feature.club.domain.repository.ClubRepository
import com.inmobiliaria.app_ariz.feature.club.domain.usecase.LoadClubUseCase
import com.inmobiliaria.app_ariz.feature.club.domain.usecase.RequestClubUseCase
import com.inmobiliaria.app_ariz.feature.club.domain.validation.ClubField
import com.inmobiliaria.app_ariz.feature.club.domain.validation.ClubFieldError
import com.inmobiliaria.app_ariz.feature.club.domain.validation.ClubFormValidator
import com.inmobiliaria.app_ariz.feature.club.ui.ClubFormState
import com.inmobiliaria.app_ariz.feature.club.ui.parseHexColor
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private const val Today = "2026-11-24"

private val Gold = ClubPlan("p1", "Gold", "Para siempre", null, listOf("Descuento"), "Monto fijo", "#111111", "#222222", "#F2A900", listOf(12, 24), 12)

private val Valid = SubscriptionDraft(
    durationMonths = 12, fullName = "Ana Pérez", email = "ana@x.com", dni = "12345678", phone = "987654321", birthDate = "1990-05-10",
    maritalStatus = MaritalStatus.SINGLE, address = "Av. Principal 123", region = "Tumbes", province = "Tumbes", district = "Tumbes", acceptTerms = true,
)

private class FakeRepository(
    private val mine: AppResult<List<MyClubMembership>> = AppResult.Success(emptyList()),
    private val plans: AppResult<List<ClubPlan>> = AppResult.Success(listOf(Gold)),
) : ClubRepository {
    var requested = 0
    var mineCalls = 0
    override suspend fun plans() = plans
    override suspend fun mine() = mine.also { mineCalls++ }
    override suspend fun arizProjects(): AppResult<List<ArizProject>> = AppResult.Success(emptyList())
    override suspend fun request(planId: String, draft: SubscriptionDraft): AppResult<Unit> = AppResult.Success(Unit).also { requested++ }
}

class ClubTest {

    @Test
    fun `una solicitud completa no tiene errores`() {
        assertTrue(ClubFormValidator.validate(Valid, Today).isEmpty())
    }

    @Test
    fun `el formulario vacio marca los obligatorios`() {
        val errors = ClubFormValidator.validate(SubscriptionDraft(durationMonths = 12), Today)
        assertEquals(ClubFieldError.REQUIRED, errors[ClubField.FULL_NAME])
        assertEquals(ClubFieldError.INVALID_EMAIL, errors[ClubField.EMAIL])
        assertEquals(ClubFieldError.INVALID_DNI, errors[ClubField.DNI])
        assertEquals(ClubFieldError.INVALID_PHONE, errors[ClubField.PHONE])
        assertEquals(ClubFieldError.REQUIRED, errors[ClubField.BIRTH_DATE])
        assertEquals(ClubFieldError.REQUIRED, errors[ClubField.MARITAL_STATUS])
        assertEquals(ClubFieldError.TERMS_REQUIRED, errors[ClubField.TERMS])
        assertNull("sin ser cliente no se piden datos de compra", errors[ClubField.PURCHASE_TYPE])
    }

    @Test
    fun `la fecha de nacimiento debe ser real y no futura`() {
        fun error(date: String) = ClubFormValidator.validate(Valid.copy(birthDate = date), Today)[ClubField.BIRTH_DATE]
        assertEquals(ClubFieldError.INVALID_DATE, error("10/05/1990"))
        assertEquals(ClubFieldError.INVALID_DATE, error("1990-13-01"))
        assertEquals(ClubFieldError.INVALID_DATE, error("1990-02-30"))
        assertEquals(ClubFieldError.INVALID_DATE, error("1800-01-01"))
        assertEquals(ClubFieldError.FUTURE_DATE, error("2027-01-01"))
        assertNull(error("2000-02-29"))
        assertEquals(ClubFieldError.INVALID_DATE, error("1999-02-29"))
        assertNull(error(Today))
    }

    @Test
    fun `un cliente debe declarar su compra y la manzana solo se pide en lotes`() {
        val client = Valid.copy(isClient = true)
        val errors = ClubFormValidator.validate(client, Today)
        assertEquals(ClubFieldError.REQUIRED, errors[ClubField.PURCHASE_TYPE])
        assertEquals(ClubFieldError.REQUIRED, errors[ClubField.PURCHASE_PROJECT])
        assertEquals(ClubFieldError.INVALID_PRICE, errors[ClubField.PURCHASE_PRICE])

        val lot = client.copy(purchaseType = PurchaseType.LOT, purchaseProjectId = "pr1", purchaseReference = "12", purchasePrice = "45000")
        assertEquals(ClubFieldError.REQUIRED, ClubFormValidator.validate(lot, Today)[ClubField.PURCHASE_BLOCK])
        assertTrue(ClubFormValidator.validate(lot.copy(purchaseBlock = "B"), Today).isEmpty())
        assertTrue("un departamento no pide manzana", ClubFormValidator.validate(lot.copy(purchaseType = PurchaseType.APARTMENT), Today).isEmpty())
    }

    @Test
    fun `los datos de compra solo viajan para clientes y la manzana solo en lotes`() {
        val notClient = Valid.copy(purchaseType = PurchaseType.LOT, purchaseProjectId = "pr1", purchaseBlock = "B", purchasePrice = "100").toBody("p1")
        assertNull(notClient.purchaseType)
        assertNull(notClient.purchaseProjectId)
        assertNull(notClient.purchasePrice)

        val lot = Valid.copy(isClient = true, purchaseType = PurchaseType.LOT, purchaseProjectId = "pr1", purchaseBlock = " B ", purchaseReference = " 12 ", purchasePrice = "45000.5").toBody("p1")
        assertEquals("LOT", lot.purchaseType)
        assertEquals("B", lot.purchaseBlock)
        assertEquals("12", lot.purchaseReference)
        assertEquals(45000.5, lot.purchasePrice!!, 0.0)

        val apartment = Valid.copy(isClient = true, purchaseType = PurchaseType.APARTMENT, purchaseProjectId = "pr2", purchaseBlock = "B", purchaseReference = "301", purchasePrice = "90000").toBody("p1")
        assertNull("un departamento no lleva manzana", apartment.purchaseBlock)
    }

    @Test
    fun `el asesor vacio se omite y el estado civil viaja con su clave`() {
        val body = Valid.copy(advisorName = "  ").toBody("p1")
        assertNull(body.advisorName)
        assertEquals("SINGLE", body.maritalStatus)
        assertEquals(12, body.durationMonths)
    }

    @Test
    fun `un plan sin duraciones declaradas ofrece solo la de por defecto y un estado raro queda en otro`() {
        val plan = ClubPlanDto(id = "p", defaultDurationMonths = 6).toDomain()
        assertEquals(listOf(6), plan.durationOptions)
        assertEquals(ClubStatus.OTHER, MyClubMembershipDto("m", "p", "??").toDomain().status)
        assertEquals(ClubStatus.PENDING_PAYMENT, MyClubMembershipDto("m", "p", "PENDING_PAYMENT").toDomain().status)
    }

    @Test
    fun `una solicitud rechazada permite volver a solicitar y una abierta no`() {
        val overview = ClubOverview(
            plans = listOf(Gold),
            mine = listOf(MyClubMembership("m1", "p1", ClubStatus.REJECTED), MyClubMembership("m2", "p2", ClubStatus.PENDING)),
        )
        assertNull(overview.openRequestFor("p1"))
        assertEquals("m2", overview.openRequestFor("p2")?.id)
    }

    @Test
    fun `sin sesion no se piden las solicitudes propias`() = runBlocking {
        val repository = FakeRepository()
        val load = LoadClubUseCase(repository)
        assertTrue((load(signedIn = false) as AppResult.Success).data.mine.isEmpty())
        assertEquals(0, repository.mineCalls)
        load(signedIn = true)
        assertEquals(1, repository.mineCalls)
    }

    @Test
    fun `si fallan las solicitudes propias se muestran vacias y si fallan los planes hay error`() = runBlocking {
        val failingMine = FakeRepository(mine = AppResult.Failure(AppError.Network()))
        assertTrue((LoadClubUseCase(failingMine)(signedIn = true) as AppResult.Success).data.mine.isEmpty())
        val failingPlans = FakeRepository(plans = AppResult.Failure(AppError.Network()))
        assertTrue(LoadClubUseCase(failingPlans)(signedIn = true) is AppResult.Failure)
    }

    @Test
    fun `una solicitud invalida no llega al backend`() = runBlocking {
        val repository = FakeRepository()
        val request = RequestClubUseCase(repository)
        assertTrue(request(Gold, Valid.copy(dni = "1")) is AppResult.Failure)
        assertEquals(0, repository.requested)
        assertTrue(request(Gold, Valid) is AppResult.Success)
        assertEquals(1, repository.requested)
    }

    @Test
    fun `los colores de los planes se leen o caen al de respaldo`() {
        assertEquals(Color(0xFF1D4ED8), parseHexColor("#1D4ED8"))
        assertEquals(Color(0xFFAABBCC), parseHexColor("abc"))
        assertEquals(Color(0x80112233), parseHexColor("#80112233"))
        assertNull(parseHexColor("#12"))
        assertNull(parseHexColor("rojo"))
    }

    @Test
    fun `el formulario sabe si hay datos que se perderian`() {
        val prefilled = SubscriptionDraft(durationMonths = 12, fullName = "Ana", email = "ana@x.com")
        assertFalse(ClubFormState(Gold, prefilled).isDirty(prefilled))
        assertTrue(ClubFormState(Gold, prefilled.copy(dni = "1")).isDirty(prefilled))
        assertEquals(ProjectCategoryOf.LOT, PurchaseType.LOT.category)
    }

    private object ProjectCategoryOf {
        val LOT = ProjectCategory.LOTIZACION
    }
}
