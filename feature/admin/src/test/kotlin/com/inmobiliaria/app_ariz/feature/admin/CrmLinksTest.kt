package com.inmobiliaria.app_ariz.feature.admin

import com.inmobiliaria.app_ariz.feature.admin.data.LinkedUserDto
import com.inmobiliaria.app_ariz.feature.admin.data.toDomain
import com.inmobiliaria.app_ariz.feature.admin.domain.AdminSections
import com.inmobiliaria.app_ariz.feature.admin.domain.CrmLinkMethod
import com.inmobiliaria.app_ariz.feature.admin.domain.CrmLinkRules
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CrmLinksTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `el correo y el numero de ficha se validan antes de llamar al backend`() {
        assertTrue(CrmLinkRules.isValidEmail(" ana@x.com "))
        assertFalse(CrmLinkRules.isValidEmail("ana"))
        assertEquals(15, CrmLinkRules.parseClientId(" 15 "))
        assertNull(CrmLinkRules.parseClientId("0"))
        assertNull(CrmLinkRules.parseClientId("-3"))
        assertNull(CrmLinkRules.parseClientId("abc"))
    }

    @Test
    fun `la cuenta se lee con sus vinculaciones y bloqueos`() {
        val user = json.decodeFromString<LinkedUserDto>(
            """{"id":"u1","email":"ana@x.com","firstName":"Ana","lastName":null,"emailVerifiedAt":"2026-11-01T10:00:00.000Z",
               "crmLinks":[{"id":"l1","crmClientId":7,"method":"DNI_CODE","createdBy":"x","clientName":"Ana Pérez","createdAt":"2026-11-02T10:00:00.000Z"},
                           {"id":"l2","crmClientId":8,"method":"NUEVO","clientName":null,"createdAt":""}],
               "crmLinkBlocks":[{"id":"b1","crmClientId":9,"clientName":null,"createdAt":"2026-11-03T10:00:00.000Z"}]}""",
        ).toDomain()
        assertEquals("Ana", user.name)
        assertTrue(user.emailVerified)
        assertEquals(listOf(CrmLinkMethod.DNI_CODE, CrmLinkMethod.OTHER), user.links.map { it.method })
        assertNull(user.links[1].clientName)
        assertEquals(9, user.blocks.single().crmClientId)
    }

    @Test
    fun `una cuenta sin verificar ni nombre completo se lee igual`() {
        val user = json.decodeFromString<LinkedUserDto>("""{"id":"u1","email":"a@x.com"}""").toDomain()
        assertFalse(user.emailVerified)
        assertEquals("", user.name)
        assertTrue(user.links.isEmpty())
    }

    @Test
    fun `la seccion de vinculaciones tiene pantalla propia`() {
        val section = AdminSections.byKey(AdminSections.CRM_LINKS_KEY)!!
        assertTrue(section.customScreen)
        assertTrue(AdminSections.All.filter { it.customScreen }.map { it.key } == listOf(AdminSections.CRM_LINKS_KEY))
    }
}
