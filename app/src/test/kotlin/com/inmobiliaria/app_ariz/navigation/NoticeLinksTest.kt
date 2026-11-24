package com.inmobiliaria.app_ariz.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NoticeLinksTest {

    @Test
    fun `un pago de lote aprobado lleva a Mis lotes`() {
        assertEquals(NoticeTarget.LOT_PAYMENTS, noticeTarget("PAYMENT_APPROVED", "/panel/client/payments"))
    }

    @Test
    fun `los avisos de empresas aliadas llevan a Mi membresia`() {
        assertEquals(NoticeTarget.MEMBERSHIP_PAYMENTS, noticeTarget("PARTNER_PAYMENT_APPROVED", "/panel/client/membership"))
        assertEquals(NoticeTarget.MEMBERSHIP_PAYMENTS, noticeTarget("PARTNER_ACTIVATED", "/panel/client/membership"))
    }

    @Test
    fun `los avisos de Club llevan a Mi membresia y los de planes de publicacion, al panel del cliente`() {
        assertEquals(NoticeTarget.MEMBERSHIP_PAYMENTS, noticeTarget("CLUB_ACTIVATED", "/panel/client/membership"))
        assertEquals(NoticeTarget.CUSTOMER_PANEL, noticeTarget("MEMBERSHIP_APPROVED", "/panel/client/membership"))
    }

    @Test
    fun `la suscripcion de un profesional lleva a su panel`() {
        assertEquals(NoticeTarget.PROFESSIONAL_PANEL, noticeTarget("MEMBERSHIP_APPROVED", "/panel/owner/subscription"))
    }

    @Test
    fun `un enlace desconocido o ausente no navega`() {
        assertNull(noticeTarget("T", null))
        assertNull(noticeTarget("T", "/panel/admin/otra-cosa"))
    }
}
