package com.inmobiliaria.app_ariz.feature.projects.ui.plan

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.inmobiliaria.app_ariz.feature.projects.domain.model.ApartmentOverview
import com.inmobiliaria.app_ariz.feature.projects.domain.model.OverviewApartment
import com.inmobiliaria.app_ariz.feature.projects.domain.model.PlanFrame
import com.inmobiliaria.app_ariz.feature.projects.domain.model.PlanPixel
import com.inmobiliaria.app_ariz.feature.projects.domain.model.containsPoint
import kotlin.math.min

/** Lado máximo al que se decodifica la imagen del plano: suficiente para acercarse sin agotar memoria. */
private const val PlanImagePixels = 2048

/**
 * Dibujo del plano: imagen, manzanas, calles y departamentos pintados por estado. Tocar un departamento lo elige; con
 * [panEnabled] arrastrar mueve el plano (apagado, el gesto sigue desplazando la pantalla).
 */
@Composable
internal fun ApartmentPlanCanvas(
    overview: ApartmentOverview,
    units: List<OverviewApartment>,
    frame: PlanFrame,
    selectedId: String?,
    panEnabled: Boolean,
    description: String,
    onFrameChange: (PlanFrame) -> Unit,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val image = rememberAsyncImagePainter(ImageRequest.Builder(context).data(overview.imageUrl).size(PlanImagePixels).build())
    val measurer = rememberTextMeasurer()
    val currentFrame by rememberUpdatedState(frame)
    val currentUnits by rememberUpdatedState(units)

    Canvas(
        modifier
            .fillMaxWidth()
            .aspectRatio(overview.width / overview.height)
            .background(Color(0xFFF1F5F9))
            .clipToBounds()
            .semantics { contentDescription = description }
            .pointerInput(overview) {
                detectTapGestures { tap ->
                    val scale = size.width / currentFrame.width
                    val point = PlanPixel(currentFrame.x + tap.x / scale, currentFrame.y + tap.y / scale)
                    currentUnits.lastOrNull { it.points.containsPoint(point) }?.let { onSelect(it.id) }
                }
            }
            .then(
                if (panEnabled) {
                    Modifier.pointerInput(overview) {
                        detectDragGestures { change, drag ->
                            change.consume()
                            val scale = size.width / currentFrame.width
                            onFrameChange(currentFrame.copy(x = currentFrame.x - drag.x / scale, y = currentFrame.y - drag.y / scale))
                        }
                    }
                } else {
                    Modifier
                },
            ),
    ) {
        val scale = size.width / frame.width
        fun screen(point: PlanPixel) = Offset((point.x - frame.x) * scale, (point.y - frame.y) * scale)
        fun path(points: List<PlanPixel>) = Path().apply {
            points.forEachIndexed { index, point ->
                val at = screen(point)
                if (index == 0) moveTo(at.x, at.y) else lineTo(at.x, at.y)
            }
            close()
        }

        // La imagen va centrada y completa dentro de la caja del dibujo, como en el CRM.
        val natural = image.intrinsicSize
        if (natural.isSpecified && natural.width > 0f && natural.height > 0f) {
            val fit = min(overview.width / natural.width, overview.height / natural.height)
            val drawn = Size(natural.width * fit * scale, natural.height * fit * scale)
            val corner = screen(PlanPixel((overview.width - natural.width * fit) / 2, (overview.height - natural.height * fit) / 2))
            translate(corner.x, corner.y) { with(image) { draw(drawn) } }
        } else {
            // Mientras carga no hay tamaño propio: se dibuja igual para que Coil empiece la descarga.
            with(image) { draw(size) }
        }

        val hairline = Stroke(1.dp.toPx())
        overview.manzanas.forEach {
            val outline = path(it.points)
            drawPath(outline, Color(0xFFE0E7FF).copy(alpha = 0.24f))
            drawPath(outline, Color(0xFF64748B), style = hairline)
        }
        overview.streets.forEach {
            val outline = path(it.points)
            drawPath(outline, Color(0xFF374151))
            drawPath(outline, Color(0xFFE2E8F0), style = Stroke(0.5.dp.toPx()))
        }
        units.forEach { unit ->
            val outline = path(unit.points)
            val selected = unit.id == selectedId
            drawPath(outline, unit.status.color.copy(alpha = 0.88f))
            drawPath(
                outline,
                if (selected) Color(0xFF00124F) else Color(0xFFEF4444),
                style = Stroke(if (selected) 2.5.dp.toPx() else 0.5.dp.toPx()),
            )
        }
        units.forEach { unit -> drawCode(measurer, unit, unit.points.map(::screen)) }
    }
}

/** El código en el centro del departamento, solo si cabe (al acercar aparecen más). */
private fun DrawScope.drawCode(measurer: TextMeasurer, unit: OverviewApartment, corners: List<Offset>) {
    val center = Offset(corners.map { it.x }.average().toFloat(), corners.map { it.y }.average().toFloat())
    if (center.x < 0f || center.y < 0f || center.x > size.width || center.y > size.height) return
    val text = measurer.measure(unit.code, TextStyle(color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold))
    val width = corners.maxOf { it.x } - corners.minOf { it.x }
    val height = corners.maxOf { it.y } - corners.minOf { it.y }
    if (text.size.width > width || text.size.height > height) return
    drawText(text, topLeft = Offset(center.x - text.size.width / 2f, center.y - text.size.height / 2f))
}
