package com.inmobiliaria.app_ariz.feature.projects

import com.inmobiliaria.app_ariz.feature.projects.data.mapper.toPublicPlan
import com.inmobiliaria.app_ariz.feature.projects.domain.model.ApartmentStatus
import com.inmobiliaria.app_ariz.feature.projects.domain.model.PlanFrame
import com.inmobiliaria.app_ariz.feature.projects.domain.model.PlanPixel
import com.inmobiliaria.app_ariz.feature.projects.domain.model.containsPoint
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private fun unit(id: String, manzana: String, block: String, floor: Int, status: String, x: Int) = """
    {"id":"$id","code":"$id","manzana":"$manzana","block":"$block","floor":$floor,"address":"dir","areaM2":60.5,
     "price":120000,"status":"$status",
     "points":[{"x":$x,"y":100},{"x":${x + 40},"y":100},{"x":${x + 40},"y":140},{"x":$x,"y":140}]}
"""

private val Response = """
    {"mode":"LOTS","currency":"PEN","lots":[],"zones":[],
     "apartmentOverview":{"imageUrl":"https://crm/plano.png","width":1000,"height":800,"streets":[],"manzanas":[],
       "apartments":[${unit("101", "A", "1", 1, "AVAILABLE", 100)},${unit("201", "A", "2", 2, "SECOND_STAGE", 300)},
                     ${unit("301", "B", "1", 1, "NUEVO_ESTADO", 700)}]}}
"""

private fun plan(json: String) = (Json.parseToJsonElement(json) as JsonObject).toPublicPlan()

class ApartmentOverviewTest {

    private val overview = plan(Response).apartmentOverview!!

    @Test
    fun readsTheCrmPlanFromTheSitePlanResponse() {
        assertEquals(3, overview.apartments.size)
        assertEquals(ApartmentStatus.SECOND_STAGE, overview.apartments[1].status)
        // Un estado desconocido no se ofrece como disponible.
        assertEquals(ApartmentStatus.PENDING, overview.apartments[2].status)
        assertNull(plan("""{"mode":"LOTS","currency":"PEN","lots":[]}""").apartmentOverview)
    }

    @Test
    fun filtersByManzanaAndBlock() {
        assertEquals(listOf("A", "B"), overview.manzanaNames)
        assertEquals(listOf(1, 2), overview.floors)
        assertEquals(listOf("1", "2"), overview.blockNames("A"))
        assertEquals(listOf("201"), overview.inGroup("A", "2").map { it.id })
    }

    @Test
    fun fitsAndZoomsTheView() {
        assertEquals(PlanFrame(0f, 0f, 1000f), overview.fittedFrame(null, null))
        val fitted = overview.fittedFrame("A", "1")
        assertEquals(180f, fitted.width, 0.01f)
        assertEquals(30f, fitted.x, 0.01f)
        assertEquals(48f, fitted.y, 0.01f)
        val closer = overview.zoom(PlanFrame(0f, 0f, 1000f), 0.8f)
        assertEquals(PlanFrame(100f, 80f, 800f), closer)
        assertEquals(2000f, overview.zoom(PlanFrame(0f, 0f, 1000f), 5f).width, 0.01f)
    }

    @Test
    fun knowsWhichApartmentWasTouched() {
        val points = overview.apartments.first().points
        assertTrue(points.containsPoint(PlanPixel(120f, 120f)))
        assertFalse(points.containsPoint(PlanPixel(200f, 120f)))
    }
}
