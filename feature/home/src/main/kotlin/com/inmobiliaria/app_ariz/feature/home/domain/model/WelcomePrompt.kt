package com.inmobiliaria.app_ariz.feature.home.domain.model

/** Avisos de bienvenida del inicio, en el orden en que se muestran (los mismos del web, `welcome-modal.tsx`). */
enum class WelcomePrompt { PROPERTY, REWARDS }

/** El siguiente aviso que falta cerrar; `null` cuando ya se cerraron todos. */
fun nextWelcomePrompt(closed: Set<WelcomePrompt>): WelcomePrompt? = WelcomePrompt.entries.firstOrNull { it !in closed }
