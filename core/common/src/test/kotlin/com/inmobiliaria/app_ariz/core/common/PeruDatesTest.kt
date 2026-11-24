package com.inmobiliaria.app_ariz.core.common

import org.junit.Assert.assertEquals
import org.junit.Test

class PeruDatesTest {

    @Test
    fun `la fecha se lee por dia sin retroceder por la zona horaria`() {
        assertEquals("21 ene 2027", formatDay("2027-01-21"))
        assertEquals("21 ene 2027", formatDay("2027-01-21T00:00:00.000Z"))
        assertEquals("—", formatDay(null))
        assertEquals("—", formatDay("no es fecha"))
    }

    @Test
    fun `hoy se cuenta en hora de Lima`() {
        // 2027-01-22 02:00 UTC son las 21:00 del 21 en Lima (UTC-5).
        assertEquals("2027-01-21", todayLima(nowMillis = 1_800_583_200_000L))
    }
}
