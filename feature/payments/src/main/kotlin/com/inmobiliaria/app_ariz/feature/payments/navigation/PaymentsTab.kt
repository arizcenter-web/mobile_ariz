package com.inmobiliaria.app_ariz.feature.payments.navigation

import kotlinx.serialization.Serializable

/**
 * Las dos secciones de "Mis pagos": la membresía ARIZ (y sus empresas) y los lotes comprados. Vive en `navigation` porque
 * es argumento de una ruta: la navegación tipada lo busca por nombre y R8 solo respeta esa carpeta (ver proguard-rules).
 */
@Serializable
enum class PaymentsTab { MEMBERSHIP, LOTS }
