package com.inmobiliaria.app_ariz.feature.account.ui.account

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizPrimaryButton
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizTheme
import com.inmobiliaria.app_ariz.core.model.Role
import com.inmobiliaria.app_ariz.core.model.User
import com.inmobiliaria.app_ariz.core.session.SessionState
import com.inmobiliaria.app_ariz.core.ui.LightStatusBarIcons
import com.inmobiliaria.app_ariz.core.ui.LoadingView
import com.inmobiliaria.app_ariz.core.ui.component.ConfirmDialog
import com.inmobiliaria.app_ariz.core.ui.component.TabHeader
import com.inmobiliaria.app_ariz.core.ui.statusBarScrim
import com.inmobiliaria.app_ariz.feature.account.R
import com.inmobiliaria.app_ariz.core.designsystem.R as DesignSystemR

/**
 * Pestaña "Cuenta". [menu] es la cuadrícula de accesos y [bell] la campana de avisos: son de otras features, así que
 * las dibuja quien arma la app.
 */
@Composable
fun AccountScreen(
    onLoginClick: () -> Unit,
    menu: @Composable () -> Unit,
    bell: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AccountViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AccountContent(
        state = state,
        onAction = viewModel::onAction,
        onLoginClick = onLoginClick,
        menu = menu,
        bell = bell,
        modifier = modifier,
    )
}

@Composable
fun AccountContent(
    state: AccountUiState,
    onAction: (AccountAction) -> Unit,
    onLoginClick: () -> Unit,
    menu: @Composable () -> Unit,
    bell: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (val session = state.session) {
        SessionState.Restoring -> LoadingView(modifier)
        SessionState.SignedOut -> SignedOutContent(onLoginClick, menu, modifier)
        is SessionState.SignedIn -> SignedInContent(
            user = session.user,
            isSigningOut = state.isSigningOut,
            onSignOut = { onAction(AccountAction.SignOut) },
            menu = menu,
            bell = bell,
            modifier = modifier,
        )
    }
}

/** Invitación a iniciar sesión, con el logo, y debajo lo público del menú. */
@Composable
private fun SignedOutContent(onLoginClick: () -> Unit, menu: @Composable () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(DesignSystemR.drawable.ariz_logo),
            contentDescription = "Ariz Proyectos",
            modifier = Modifier.height(48.dp),
            contentScale = ContentScale.Fit,
        )
        Text(
            text = stringResource(R.string.account_signed_out_title),
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
            color = ArizColors.Brand,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.account_signed_out_description),
            style = MaterialTheme.typography.bodyLarge,
            color = ArizColors.Muted,
            textAlign = TextAlign.Center,
        )
        ArizPrimaryButton(
            text = stringResource(R.string.account_sign_in),
            onClick = onLoginClick,
            modifier = Modifier.fillMaxWidth(),
        )
        Box(Modifier.fillMaxWidth().padding(top = 8.dp)) { menu() }
    }
}

/**
 * Perfil: cabecera azul con la inicial del usuario, nombre, correo y rol (y la campana de avisos); debajo, el menú en
 * cuadrícula y "Cerrar sesión".
 */
@Composable
private fun SignedInContent(
    user: User,
    isSigningOut: Boolean,
    onSignOut: () -> Unit,
    menu: @Composable () -> Unit,
    bell: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    LightStatusBarIcons()
    var confirmSignOut by rememberSaveable { mutableStateOf(false) }
    if (confirmSignOut) {
        ConfirmDialog(
            title = stringResource(R.string.account_sign_out_confirm_title),
            text = stringResource(R.string.account_sign_out_confirm_text),
            confirmLabel = stringResource(R.string.account_sign_out_confirm_action),
            dismissLabel = stringResource(R.string.account_sign_out_cancel),
            eyebrow = stringResource(R.string.account_sign_out_confirm_eyebrow),
            onConfirm = {
                confirmSignOut = false
                onSignOut()
            },
            onDismiss = { confirmSignOut = false },
        )
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarScrim()
            .verticalScroll(rememberScrollState()),
    ) {
        // Misma cabecera que Buscar y Favoritos: rol, nombre y correo, con la campana y la inicial a la derecha.
        TabHeader(
            eyebrow = stringResource(user.role.labelRes()),
            title = user.name,
            subtitle = user.email,
            trailing = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    bell()
                    Box(modifier = Modifier.size(56.dp).background(ArizColors.Accent, CircleShape), contentAlignment = Alignment.Center) {
                        Text(
                            text = user.name.take(1).uppercase(),
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                            color = ArizColors.Brand,
                        )
                    }
                }
            },
        )

        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
            menu()
            Surface(
                onClick = { confirmSignOut = true },
                enabled = !isSigningOut,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                color = ArizColors.Error.copy(alpha = 0.08f),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                ) {
                    Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, modifier = Modifier.size(20.dp), tint = ArizColors.Error)
                    Text(
                        text = stringResource(R.string.account_sign_out),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = ArizColors.Error,
                    )
                }
            }
        }
    }
}

@StringRes
private fun Role.labelRes(): Int = when (this) {
    Role.ADMIN -> R.string.account_role_admin
    Role.USER -> R.string.account_role_user
    Role.REAL_ESTATE -> R.string.account_role_real_estate
}

@Preview(showBackground = true)
@Composable
private fun AccountSignedInPreview() {
    ArizTheme {
        AccountContent(
            state = AccountUiState(
                session = SessionState.SignedIn(User("u1", "Ana Pérez", "ana@correo.com", Role.USER, null)),
            ),
            onAction = {},
            onLoginClick = {},
            menu = {},
            bell = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AccountSignedOutPreview() {
    ArizTheme {
        AccountContent(
            state = AccountUiState(session = SessionState.SignedOut),
            onAction = {},
            onLoginClick = {},
            menu = {},
            bell = {},
        )
    }
}
