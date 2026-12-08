package com.inmobiliaria.app_ariz.feature.projects

import com.inmobiliaria.app_ariz.feature.projects.data.mapper.toPublicPlan
import com.inmobiliaria.app_ariz.feature.projects.domain.model.PaymentMode
import com.inmobiliaria.app_ariz.feature.projects.domain.model.findBudgetLots
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

private fun lot(code: String, price: Int, status: String = "AVAILABLE", extra: String = "") =
    """{"id":"$code","code":"$code","price":$price,"status":"$status","cashAllowed":true$extra}"""

class LotBudgetTest {

    private val lots = (Json.parseToJsonElement(
        """{"lots":[${lot("1", 40000)},${lot("2", 50000)},${lot("3", 53000)},${lot("4", 80000)},
           ${lot("5", 30000, "SOLD", ""","crmAppearance":{"key":"x","label":"En proceso","color":"#7C3AED"}""")}]}""",
    ) as JsonObject).toPublicPlan().lots

    @Test
    fun suggestsWithinBudgetAndSlightlyAbove() {
        val result = findBudgetLots(lots, PaymentMode.CASH, 50000.0)
        assertEquals(listOf("2", "1"), result.matches.map { it.code })
        assertEquals(listOf("3"), result.nearby.map { it.code })
        // El vendido no cuenta aunque sea el más barato.
        assertEquals("1", result.cheapest?.code)
    }

    @Test
    fun withoutBudgetListsAvailableFromCheapest() {
        assertEquals(listOf("1", "2", "3", "4"), findBudgetLots(lots, PaymentMode.CASH, null).matches.map { it.code })
        assertNull(findBudgetLots(lots, PaymentMode.FINANCED, null).cheapest)
    }

    @Test
    fun readsTheCrmState() {
        assertEquals("En proceso", lots.last().appearance?.label)
        assertNull(lots.first().appearance)
    }
}
