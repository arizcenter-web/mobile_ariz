package com.inmobiliaria.app_ariz.feature.menu.domain.usecase

import com.inmobiliaria.app_ariz.core.session.SessionManager
import com.inmobiliaria.app_ariz.core.session.SessionState
import com.inmobiliaria.app_ariz.feature.menu.domain.model.MenuContent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** El menú que corresponde a la sesión actual; se rearma solo cuando alguien inicia o cierra sesión. */
class ObserveMenuUseCase @Inject constructor(
    private val sessionManager: SessionManager,
    private val buildMenu: BuildMenuUseCase,
) {
    operator fun invoke(): Flow<MenuContent> = sessionManager.state.map { session ->
        when (session) {
            SessionState.Restoring -> MenuContent(isRestoring = true, sections = emptyList())
            SessionState.SignedOut -> MenuContent(isRestoring = false, sections = buildMenu(null))
            is SessionState.SignedIn -> MenuContent(isRestoring = false, sections = buildMenu(session.user.role))
        }
    }
}
