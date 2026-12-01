package com.inmobiliaria.app_ariz.feature.projects.domain.model

import kotlin.math.max
import kotlin.math.min

/** Estados de un departamento en el plano del CRM. */
enum class ApartmentStatus { AVAILABLE, RESERVED, SOLD, PENDING, PROMOTION, SECOND_STAGE }

/** Punto en las coordenadas del dibujo del CRM (no son geográficas). */
data class PlanPixel(val x: Float, val y: Float)

data class PlanShape(val id: String, val name: String, val points: List<PlanPixel>)

data class OverviewApartment(
    val id: String,
    val code: String,
    val manzana: String,
    val block: String,
    val floor: Int,
    val address: String,
    val areaM2: Double,
    /** `0` = por consultar. */
    val price: Double,
    val status: ApartmentStatus,
    val points: List<PlanPixel>,
)

/** Parte del plano que se está viendo: esquina superior izquierda y ancho (el alto sigue la proporción del plano). */
data class PlanFrame(val x: Float, val y: Float, val width: Float)

/** Plano general de departamentos tal como está dibujado en el CRM (`apartmentOverview` de `site-plan`). */
data class ApartmentOverview(
    val imageUrl: String,
    val width: Float,
    val height: Float,
    val streets: List<PlanShape>,
    val manzanas: List<PlanShape>,
    val apartments: List<OverviewApartment>,
) {
    private val ratio: Float get() = height / width

    val manzanaNames: List<String> get() = apartments.map { it.manzana }.distinct()

    val floors: List<Int> get() = apartments.map { it.floor }.distinct().sorted()

    fun blockNames(manzana: String?): List<String> = inGroup(manzana, null).map { it.block }.distinct()

    /** Los de la manzana y el bloque elegidos (`null` = todos), de cualquier piso. */
    fun inGroup(manzana: String?, block: String?): List<OverviewApartment> =
        apartments.filter { (manzana == null || it.manzana == manzana) && (block == null || it.block == block) }

    /** Vista inicial: todo el plano o, con un filtro puesto, acercada a lo elegido. */
    fun fittedFrame(manzana: String?, block: String?): PlanFrame {
        val full = PlanFrame(0f, 0f, width)
        if (manzana == null && block == null) return full
        val points = inGroup(manzana, block).flatMap { it.points }
        if (points.isEmpty()) return full
        val left = points.minOf { it.x }
        val top = points.minOf { it.y }
        val right = points.maxOf { it.x }
        val bottom = points.maxOf { it.y }
        val fit = min(width, maxOf(MinFittedWidth, (right - left) * FitMargin, (bottom - top) * FitMargin / ratio))
        return PlanFrame(
            x = max(0f, min(width - fit, (left + right - fit) / 2)),
            y = max(0f, min(height - fit * ratio, (top + bottom - fit * ratio) / 2)),
            width = fit,
        )
    }

    /** Acerca (`factor` < 1) o aleja (> 1) manteniendo el centro. */
    fun zoom(frame: PlanFrame, factor: Float): PlanFrame {
        val next = (frame.width * factor).coerceIn(MinWidth, width * MaxZoomOut)
        return PlanFrame(frame.x + (frame.width - next) / 2, frame.y + (frame.width - next) * ratio / 2, next)
    }

    private companion object {
        const val MinFittedWidth = 180f
        const val FitMargin = 1.25f
        const val MinWidth = 50f
        const val MaxZoomOut = 2f
    }
}

/** Si [point] cae dentro del polígono (regla par-impar). */
fun List<PlanPixel>.containsPoint(point: PlanPixel): Boolean {
    var inside = false
    var previous = lastOrNull() ?: return false
    for (current in this) {
        val crosses = (current.y > point.y) != (previous.y > point.y)
        if (crosses && point.x < (previous.x - current.x) * (point.y - current.y) / (previous.y - current.y) + current.x) {
            inside = !inside
        }
        previous = current
    }
    return inside
}
