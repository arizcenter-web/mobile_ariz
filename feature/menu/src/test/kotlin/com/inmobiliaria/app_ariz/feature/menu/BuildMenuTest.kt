package com.inmobiliaria.app_ariz.feature.menu

import com.inmobiliaria.app_ariz.core.model.Role
import com.inmobiliaria.app_ariz.feature.menu.domain.model.MenuDestination
import com.inmobiliaria.app_ariz.feature.menu.domain.model.MenuSectionKind
import com.inmobiliaria.app_ariz.feature.menu.domain.usecase.BuildMenuUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BuildMenuTest {
    private val buildMenu = BuildMenuUseCase()

    private fun destinations(role: Role?) = buildMenu(role).flatMap { it.items }

    @Test
    fun `sin sesion solo se ofrece lo publico`() {
        val items = destinations(null)
        assertTrue(MenuDestination.PROPERTIES in items)
        assertTrue("la calculadora es publica", MenuDestination.SIMULATOR in items)
        listOf(MenuDestination.PAYMENTS, MenuDestination.NOTICES, MenuDestination.FAVORITES).forEach {
            assertFalse("$it no debe verse sin sesion", it in items)
        }
    }

    @Test
    fun `el cliente ve sus pagos y su panel`() {
        val items = destinations(Role.USER)
        assertTrue(MenuDestination.PAYMENTS in items)
        assertTrue(MenuDestination.PANEL_CUSTOMER in items)
        assertTrue(MenuDestination.NOTICES in items)
        assertFalse(MenuDestination.PANEL_ADMIN in items)
    }

    @Test
    fun `el profesional ve su panel y no los pagos del cliente`() {
        val items = destinations(Role.REAL_ESTATE)
        assertTrue(MenuDestination.PANEL_PROFESSIONAL in items)
        assertFalse(MenuDestination.PAYMENTS in items)
        assertFalse(MenuDestination.PANEL_CUSTOMER in items)
    }

    @Test
    fun `el administrador ve su panel y la bandeja de pagos de aliados`() {
        val items = destinations(Role.ADMIN)
        assertTrue(MenuDestination.PANEL_ADMIN in items)
        assertTrue(MenuDestination.ADMIN_PARTNER_PAYMENTS in items)
        assertFalse(MenuDestination.PAYMENTS in items)
    }

    @Test
    fun `ningun acceso se repite y toda seccion tiene accesos`() {
        listOf(null, Role.USER, Role.REAL_ESTATE, Role.ADMIN).forEach { role ->
            val sections = buildMenu(role)
            val items = sections.flatMap { it.items }
            assertEquals("repetidos para $role", items.size, items.toSet().size)
            assertTrue(sections.all { it.items.isNotEmpty() })
            assertEquals(MenuSectionKind.EXPLORE, sections.first().kind)
        }
    }
}
