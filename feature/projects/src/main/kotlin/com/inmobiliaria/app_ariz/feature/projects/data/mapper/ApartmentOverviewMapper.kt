package com.inmobiliaria.app_ariz.feature.projects.data.mapper

import com.inmobiliaria.app_ariz.feature.projects.domain.model.ApartmentOverview
import com.inmobiliaria.app_ariz.feature.projects.domain.model.ApartmentStatus
import com.inmobiliaria.app_ariz.feature.projects.domain.model.OverviewApartment
import com.inmobiliaria.app_ariz.feature.projects.domain.model.PlanPixel
import com.inmobiliaria.app_ariz.feature.projects.domain.model.PlanShape
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

private fun JsonObject.pixels(): List<PlanPixel> = objects("points").mapNotNull { p ->
    val x = (p["x"] as? JsonPrimitive)?.content?.toFloatOrNull()
    val y = (p["y"] as? JsonPrimitive)?.content?.toFloatOrNull()
    if (x != null && y != null) PlanPixel(x, y) else null
}

private fun JsonObject.shapes(key: String): List<PlanShape> =
    objects(key).map { PlanShape(it.text("id"), it.text("name"), it.pixels()) }.filter { it.points.size >= 3 }

/** `null` si no hay plano que dibujar (sin tamaño, imagen o departamentos). */
internal fun JsonObject.toApartmentOverview(): ApartmentOverview? {
    val width = num("width").toFloat()
    val height = num("height").toFloat()
    val apartments = objects("apartments").map { it.toOverviewApartment() }.filter { it.points.size >= 3 }
    if (width <= 0f || height <= 0f || text("imageUrl").isBlank() || apartments.isEmpty()) return null
    return ApartmentOverview(text("imageUrl"), width, height, shapes("streets"), shapes("manzanas"), apartments)
}

private fun JsonObject.toOverviewApartment() = OverviewApartment(
    id = text("id"),
    code = text("code"),
    manzana = text("manzana"),
    block = text("block"),
    floor = num("floor").toInt(),
    address = text("address"),
    areaM2 = num("areaM2"),
    price = num("price"),
    // Un estado que la app no conozca no debe mostrarse como disponible.
    status = runCatching { ApartmentStatus.valueOf(text("status")) }.getOrDefault(ApartmentStatus.PENDING),
    points = pixels(),
)
