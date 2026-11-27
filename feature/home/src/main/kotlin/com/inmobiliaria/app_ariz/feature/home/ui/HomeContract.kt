package com.inmobiliaria.app_ariz.feature.home.ui

import com.inmobiliaria.app_ariz.core.common.AppError
import com.inmobiliaria.app_ariz.feature.home.domain.model.HomeFeed
import com.inmobiliaria.app_ariz.feature.home.domain.model.Promotion
import com.inmobiliaria.app_ariz.feature.home.domain.model.WelcomePrompt

data class HomeUiState(
    val isLoading: Boolean = true,
    val feed: HomeFeed? = null,
    val error: AppError? = null,
    val isSignedIn: Boolean = false,
    val welcome: WelcomePrompt? = null,
    val promotions: List<Promotion> = emptyList(),
)

sealed interface HomeAction {
    data object Retry : HomeAction

    /** Se cerró o se aceptó el aviso de bienvenida que está a la vista. */
    data object WelcomeClosed : HomeAction
}
