package com.inmobiliaria.app_ariz.feature.payments

import com.inmobiliaria.app_ariz.core.common.AppError
import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.feature.payments.data.mapper.toMemberships
import com.inmobiliaria.app_ariz.feature.payments.data.mapper.toOffers
import com.inmobiliaria.app_ariz.feature.payments.data.remote.dto.MembershipDto
import com.inmobiliaria.app_ariz.feature.payments.data.remote.dto.ProgramDto
import com.inmobiliaria.app_ariz.feature.payments.domain.model.ArizMembership
import com.inmobiliaria.app_ariz.feature.payments.domain.model.ArizProgram
import com.inmobiliaria.app_ariz.feature.payments.domain.model.ClubPlan
import com.inmobiliaria.app_ariz.feature.payments.domain.model.MembershipOverview
import com.inmobiliaria.app_ariz.feature.payments.domain.model.MembershipStatus
import com.inmobiliaria.app_ariz.feature.payments.domain.model.ProgramOffer
import com.inmobiliaria.app_ariz.feature.payments.domain.repository.MembershipsRepository
import com.inmobiliaria.app_ariz.feature.payments.domain.usecase.LoadMembershipsUseCase
import com.inmobiliaria.app_ariz.feature.payments.domain.usecase.RequestBusinessMembershipUseCase
import com.inmobiliaria.app_ariz.feature.payments.domain.usecase.RequestClubMembershipUseCase
import com.inmobiliaria.app_ariz.feature.payments.ui.membership.RequestDraft
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private val Gold = ClubPlan("p1", "Gold", 120.0, "PEN", 365)
private val FreePlan = ClubPlan("p0", "Club", 0.0, "PEN", 365)

private class FakeMemberships(
    private val offers: AppResult<List<ProgramOffer>> = AppResult.Success(emptyList()),
    private val mine: AppResult<List<ArizMembership>> = AppResult.Success(emptyList()),
    private val plans: AppResult<List<ClubPlan>> = AppResult.Success(emptyList()),
) : MembershipsRepository {
    var businessRequests = 0
    var clubReceipt: String? = "sin llamar"

    override suspend fun offers() = offers
    override suspend fun mine() = mine
    override suspend fun clubPlans() = plans
    override suspend fun requestBusiness(program: ArizProgram, businessName: String, receiptUri: String): AppResult<Unit> =
        AppResult.Success(Unit).also { businessRequests++ }

    override suspend fun requestClub(planId: String, receiptUri: String?): AppResult<Unit> =
        AppResult.Success(Unit).also { clubReceipt = receiptUri }
}

private fun membership(program: ArizProgram, status: MembershipStatus) =
    ArizMembership(program, code = null, businessName = null, status = status, expiresAt = null, rejectionReason = null)

class MembershipsTest {

    private val business = ProgramOffer(ArizProgram.BUSINESS, enrollmentPrice = 100.0, monthlyPrice = 50.0)
    private val club = ProgramOffer(ArizProgram.CLUB, null, null)

    @Test
    fun `se puede solicitar sin membresia, rechazada o vencida, pero no activa ni en revision`() {
        fun overview(status: MembershipStatus?) = MembershipOverview(
            offers = listOf(business),
            memberships = listOfNotNull(status?.let { membership(ArizProgram.BUSINESS, it) }),
            clubPlans = emptyList(),
        )
        assertTrue(overview(null).canRequest(business))
        assertTrue(overview(MembershipStatus.REJECTED).canRequest(business))
        assertTrue(overview(MembershipStatus.EXPIRED).canRequest(business))
        assertFalse(overview(MembershipStatus.ACTIVE).canRequest(business))
        assertFalse(overview(MembershipStatus.PENDING_PAYMENT).canRequest(business))
    }

    @Test
    fun `Business sin precios definidos no se ofrece`() {
        val sinPrecios = ProgramOffer(ArizProgram.IMPULSA, enrollmentPrice = null, monthlyPrice = 50.0)
        assertFalse(MembershipOverview(listOf(sinPrecios), emptyList(), emptyList()).canRequest(sinPrecios))
    }

    @Test
    fun `Club solo se ofrece si hay planes`() {
        assertFalse(MembershipOverview(listOf(club), emptyList(), emptyList()).canRequest(club))
        assertTrue(MembershipOverview(listOf(club), emptyList(), listOf(Gold)).canRequest(club))
    }

    @Test
    fun `un programa desconocido se descarta sin romper`() {
        val offers = listOf(ProgramDto("club"), ProgramDto("otro")).toOffers()
        val memberships = listOf(MembershipDto("business", status = "ACTIVE"), MembershipDto("otro")).toMemberships()
        assertEquals(listOf(ArizProgram.CLUB), offers.map { it.program })
        assertEquals(MembershipStatus.ACTIVE, memberships.single().status)
    }

    @Test
    fun `la vigencia se lee como dia`() {
        val parsed = listOf(MembershipDto("club", status = "ACTIVE", expiresAt = "2027-01-21T00:00:00.000Z")).toMemberships().single()
        assertEquals("2027-01-21", parsed.expiresAt)
    }

    @Test
    fun `el nombre del negocio y el comprobante son obligatorios`() = runBlocking {
        val repository = FakeMemberships()
        val request = RequestBusinessMembershipUseCase(repository)
        assertTrue(request(ArizProgram.BUSINESS, " a ", "content://foto") is AppResult.Failure)
        assertEquals(
            AppError.Validation("Adjunta el comprobante de tu pago"),
            (request(ArizProgram.BUSINESS, "Ferretería Sol", null) as AppResult.Failure).error,
        )
        assertTrue(request(ArizProgram.CLUB, "Ferretería Sol", "content://foto") is AppResult.Failure)
        assertEquals(0, repository.businessRequests)
        assertTrue(request(ArizProgram.IMPULSA, " Ferretería Sol ", "content://foto") is AppResult.Success)
        assertEquals(1, repository.businessRequests)
    }

    @Test
    fun `un plan de Club con precio pide comprobante y uno gratuito no lo envia`() = runBlocking {
        val repository = FakeMemberships()
        val request = RequestClubMembershipUseCase(repository)
        assertTrue(request(Gold, null) is AppResult.Failure)
        assertEquals("sin llamar", repository.clubReceipt)

        assertTrue(request(Gold, "content://foto") is AppResult.Success)
        assertEquals("content://foto", repository.clubReceipt)

        assertTrue(request(FreePlan, "content://foto") is AppResult.Success)
        assertNull(repository.clubReceipt)
    }

    @Test
    fun `si fallan los planes solo se deja de ofrecer Club`() = runBlocking {
        val repository = FakeMemberships(
            offers = AppResult.Success(listOf(business, club)),
            plans = AppResult.Failure(AppError.Network()),
        )
        val overview = (LoadMembershipsUseCase(repository)() as AppResult.Success).data
        assertTrue(overview.clubPlans.isEmpty())
        assertFalse(overview.canRequest(club))
        assertTrue(overview.canRequest(business))
    }

    @Test
    fun `si fallan las membresias se muestra el error`() = runBlocking {
        val repository = FakeMemberships(mine = AppResult.Failure(AppError.Network()))
        assertTrue(LoadMembershipsUseCase(repository)() is AppResult.Failure)
    }

    @Test
    fun `el borrador sabe cuando se puede enviar y cuando perderia datos`() {
        assertFalse(RequestDraft(ArizProgram.BUSINESS, businessName = "Sol").canSend)
        assertTrue(RequestDraft(ArizProgram.BUSINESS, businessName = "Sol", imageUri = "content://foto").canSend)
        assertFalse(RequestDraft(ArizProgram.CLUB, plan = Gold).canSend)
        assertTrue(RequestDraft(ArizProgram.CLUB, plan = FreePlan).canSend)
        assertFalse(RequestDraft(ArizProgram.CLUB, plan = FreePlan).isDirty)
        assertTrue(RequestDraft(ArizProgram.BUSINESS, businessName = "Sol").isDirty)
    }
}
