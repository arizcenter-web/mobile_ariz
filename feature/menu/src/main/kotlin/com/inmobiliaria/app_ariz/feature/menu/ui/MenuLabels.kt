package com.inmobiliaria.app_ariz.feature.menu.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.inmobiliaria.app_ariz.feature.menu.R
import com.inmobiliaria.app_ariz.feature.menu.domain.model.MenuDestination
import com.inmobiliaria.app_ariz.feature.menu.domain.model.MenuSectionKind

internal fun MenuDestination.icon(): ImageVector = when (this) {
    MenuDestination.PROPERTIES -> Icons.Outlined.Home
    MenuDestination.PROJECTS -> Icons.Outlined.Apartment
    MenuDestination.MAP -> Icons.Outlined.Map
    MenuDestination.ADVISORS -> Icons.Outlined.SupportAgent
    MenuDestination.CLUB -> Icons.Outlined.WorkspacePremium
    MenuDestination.REWARDS -> Icons.Outlined.CardGiftcard
    MenuDestination.INVESTMENTS -> Icons.Outlined.TrendingUp
    MenuDestination.ECOSYSTEM -> Icons.Outlined.Hub
    MenuDestination.FAVORITES -> Icons.Outlined.FavoriteBorder
    MenuDestination.PAYMENTS -> Icons.Outlined.Payments
    MenuDestination.NOTICES -> Icons.Outlined.Notifications
    MenuDestination.PANEL_CUSTOMER, MenuDestination.PANEL_PROFESSIONAL -> Icons.Outlined.Dashboard
    MenuDestination.PANEL_ADMIN -> Icons.Outlined.AdminPanelSettings
    MenuDestination.ADMIN_PARTNER_PAYMENTS -> Icons.Outlined.ReceiptLong
    MenuDestination.INFO -> Icons.Outlined.Info
    MenuDestination.SIMULATOR -> Icons.Outlined.Calculate
}

@Composable
internal fun MenuDestination.label(): String = stringResource(
    when (this) {
        MenuDestination.PROPERTIES -> R.string.menu_properties
        MenuDestination.PROJECTS -> R.string.menu_projects
        MenuDestination.MAP -> R.string.menu_map
        MenuDestination.ADVISORS -> R.string.menu_advisors
        MenuDestination.CLUB -> R.string.menu_club
        MenuDestination.REWARDS -> R.string.menu_rewards
        MenuDestination.INVESTMENTS -> R.string.menu_investments
        MenuDestination.ECOSYSTEM -> R.string.menu_ecosystem
        MenuDestination.FAVORITES -> R.string.menu_favorites
        MenuDestination.PAYMENTS -> R.string.menu_payments
        MenuDestination.NOTICES -> R.string.menu_notices
        MenuDestination.PANEL_CUSTOMER -> R.string.menu_panel_customer
        MenuDestination.PANEL_PROFESSIONAL -> R.string.menu_panel_professional
        MenuDestination.PANEL_ADMIN -> R.string.menu_panel_admin
        MenuDestination.ADMIN_PARTNER_PAYMENTS -> R.string.menu_admin_partner_payments
        MenuDestination.INFO -> R.string.menu_info
        MenuDestination.SIMULATOR -> R.string.menu_simulator
    },
)

@Composable
internal fun MenuSectionKind.label(): String = stringResource(
    when (this) {
        MenuSectionKind.EXPLORE -> R.string.menu_section_explore
        MenuSectionKind.MY_ACCOUNT -> R.string.menu_section_account
        MenuSectionKind.MANAGEMENT -> R.string.menu_section_management
    },
)
