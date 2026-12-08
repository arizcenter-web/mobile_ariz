package com.inmobiliaria.app_ariz.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.inmobiliaria.app_ariz.feature.account.navigation.AccountRoute
import com.inmobiliaria.app_ariz.feature.account.navigation.accountScreen
import com.inmobiliaria.app_ariz.feature.admin.navigation.AdminRoute
import com.inmobiliaria.app_ariz.feature.admin.navigation.adminGraph
import com.inmobiliaria.app_ariz.feature.admin.navigation.navigateToPartnerPayments
import com.inmobiliaria.app_ariz.feature.agents.navigation.AdvisorsRoute
import com.inmobiliaria.app_ariz.feature.agents.navigation.AgentProfileRoute
import com.inmobiliaria.app_ariz.feature.agents.navigation.agentsScreen
import com.inmobiliaria.app_ariz.feature.auth.navigation.AuthRoute
import com.inmobiliaria.app_ariz.feature.auth.navigation.authGraph
import com.inmobiliaria.app_ariz.feature.auth.navigation.navigateToRegister
import com.inmobiliaria.app_ariz.feature.club.navigation.ClubRoute
import com.inmobiliaria.app_ariz.feature.club.navigation.clubScreen
import com.inmobiliaria.app_ariz.feature.ecosystem.navigation.EcosystemRoute
import com.inmobiliaria.app_ariz.feature.ecosystem.navigation.ecosystemScreen
import com.inmobiliaria.app_ariz.feature.ecosystem.navigation.navigateToEcosystemService
import com.inmobiliaria.app_ariz.feature.ecosystem.ui.EcosystemCarousel
import com.inmobiliaria.app_ariz.feature.favorites.navigation.FavoritesRoute
import com.inmobiliaria.app_ariz.feature.favorites.navigation.favoritesScreen
import com.inmobiliaria.app_ariz.feature.home.navigation.HomeDestination
import com.inmobiliaria.app_ariz.feature.home.navigation.HomeRoute
import com.inmobiliaria.app_ariz.feature.home.navigation.homeScreen
import com.inmobiliaria.app_ariz.feature.info.navigation.InfoPage
import com.inmobiliaria.app_ariz.feature.info.navigation.InfoPageRoute
import com.inmobiliaria.app_ariz.feature.info.navigation.InfoRoute
import com.inmobiliaria.app_ariz.feature.info.navigation.infoScreen
import com.inmobiliaria.app_ariz.feature.investments.navigation.InvestmentDetailRoute
import com.inmobiliaria.app_ariz.feature.investments.navigation.InvestmentsRoute
import com.inmobiliaria.app_ariz.feature.investments.navigation.investmentsScreen
import com.inmobiliaria.app_ariz.feature.listings.navigation.PropertyDetailRoute
import com.inmobiliaria.app_ariz.feature.listings.navigation.listingsScreen
import com.inmobiliaria.app_ariz.feature.customer.navigation.CustomerRoute
import com.inmobiliaria.app_ariz.feature.customer.navigation.customerGraph
import com.inmobiliaria.app_ariz.feature.professional.navigation.OwnerPropertiesRoute
import com.inmobiliaria.app_ariz.feature.professional.navigation.OwnerPropertyFormRoute
import com.inmobiliaria.app_ariz.feature.professional.navigation.ProProjectFormRoute
import com.inmobiliaria.app_ariz.feature.professional.navigation.ProfessionalRoute
import com.inmobiliaria.app_ariz.feature.professional.navigation.professionalGraph
import com.inmobiliaria.app_ariz.feature.map.navigation.MapRoute
import com.inmobiliaria.app_ariz.feature.menu.domain.model.MenuDestination
import com.inmobiliaria.app_ariz.feature.menu.ui.MenuGrid
import com.inmobiliaria.app_ariz.feature.notifications.navigation.NoticesRoute
import com.inmobiliaria.app_ariz.feature.notifications.navigation.noticesScreen
import com.inmobiliaria.app_ariz.feature.notifications.ui.bell.NoticesBell
import com.inmobiliaria.app_ariz.feature.payments.navigation.PaymentsRoute
import com.inmobiliaria.app_ariz.feature.payments.navigation.PaymentsTab
import com.inmobiliaria.app_ariz.feature.payments.navigation.paymentsScreen
import com.inmobiliaria.app_ariz.feature.map.navigation.mapScreen
import com.inmobiliaria.app_ariz.feature.projects.navigation.ProjectDetailRoute
import com.inmobiliaria.app_ariz.feature.projects.navigation.ProjectPlanRoute
import com.inmobiliaria.app_ariz.feature.projects.navigation.ProjectsRoute
import com.inmobiliaria.app_ariz.feature.projects.navigation.projectsScreen
import com.inmobiliaria.app_ariz.feature.rewards.navigation.RewardsRoute
import com.inmobiliaria.app_ariz.feature.rewards.navigation.rewardsScreen
import com.inmobiliaria.app_ariz.feature.rewards.ui.referral.ReferralFormSheet
import com.inmobiliaria.app_ariz.core.session.SessionState
import com.inmobiliaria.app_ariz.feature.search.navigation.SearchRoute
import com.inmobiliaria.app_ariz.feature.search.navigation.searchScreen
import com.inmobiliaria.app_ariz.feature.simulator.navigation.SimulatorRoute
import com.inmobiliaria.app_ariz.feature.simulator.navigation.simulatorScreen
import kotlin.reflect.KClass

private data class TopLevelDestination(
    val route: Any,
    val routeClass: KClass<*>,
    val label: String,
    val icon: ImageVector,
)

private val topLevelDestinations = listOf(
    TopLevelDestination(HomeRoute, HomeRoute::class, "Inicio", Icons.Outlined.Home),
    TopLevelDestination(SearchRoute, SearchRoute::class, "Buscar", Icons.Outlined.Search),
    TopLevelDestination(FavoritesRoute, FavoritesRoute::class, "Favoritos", Icons.Outlined.FavoriteBorder),
    TopLevelDestination(AccountRoute, AccountRoute::class, "Cuenta", Icons.Outlined.AccountCircle),
)

/**
 * Raiz de la app: barra inferior + NavHost. Cada feature registra su grafo con una sola funcion
 * (`xxxScreen()`); aqui no se importa nada interno de las features.
 */
@Composable
fun ArizApp(introFinished: Boolean, viewModel: MainViewModel = hiltViewModel()) {
    // Se lee desde dentro del destino: el grafo no se reconstruye al cambiar.
    val isIntroFinished by rememberUpdatedState(introFinished)
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    // "Únete a Ariz Rewards" del aviso de bienvenida: el formulario se abre sobre el inicio, como en el web.
    var showReferralForm by rememberSaveable { mutableStateOf(false) }
    if (showReferralForm) ReferralFormSheet(referrer = null, onDismiss = { showReferralForm = false })

    LaunchedEffect(Unit) {
        viewModel.sessionExpired.collect {
            viewModel.onSessionExpired()
            navController.navigate(AuthRoute) { launchSingleTop = true }
        }
    }

    // La barra inferior solo aparece en las pestañas principales; login/registro ocupan toda la pantalla.
    val showBottomBar = topLevelDestinations.any { destination ->
        currentDestination?.hierarchy?.any { it.hasRoute(destination.routeClass) } == true
    }

    val openProperty: (String) -> Unit = { slug -> navController.navigate(PropertyDetailRoute(slug)) }
    val openAgent: (String) -> Unit = { id -> navController.navigate(AgentProfileRoute(id)) }
    val openLogin: () -> Unit = { navController.navigate(AuthRoute) }
    val openProject: (String) -> Unit = { slug -> navController.navigate(ProjectDetailRoute(slug)) }
    val openMenuDestination: (MenuDestination) -> Unit = { destination -> navController.openMenuDestination(destination) }
    val openNotice: (String, String?) -> Unit = { type, link -> navController.openNotice(type, link) }

    Scaffold(
        bottomBar = {
            if (showBottomBar) NavigationBar {
                topLevelDestinations.forEach { destination ->
                    NavigationBarItem(
                        selected = currentDestination?.hierarchy?.any { it.hasRoute(destination.routeClass) } == true,
                        onClick = { navController.navigateToTopLevel(destination.route) },
                        icon = { Icon(destination.icon, contentDescription = destination.label) },
                        label = { Text(destination.label) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = HomeRoute,
            // Las pantallas de auth gestionan sus propios insets (foto a pantalla completa).
            // Las pestañas dibujan su cabecera bajo la barra de estado (Inicio, Buscar, Favoritos, Cuenta):
            // solo respetan la barra inferior; cada pantalla se ocupa de su inset superior.
            modifier = if (showBottomBar) Modifier.padding(bottom = innerPadding.calculateBottomPadding()) else Modifier,
        ) {
            homeScreen(
                onDestinationClick = { destination ->
                    when (destination) {
                        HomeDestination.SEARCH -> navController.navigateToTopLevel(SearchRoute)
                        HomeDestination.PROJECTS -> navController.navigate(ProjectsRoute)
                        HomeDestination.SELL -> navController.navigate(AuthRoute)
                        HomeDestination.CLUB -> navController.navigate(ClubRoute)
                        HomeDestination.INVESTMENTS -> navController.navigate(InvestmentsRoute)
                        HomeDestination.BUILD -> navController.navigate(InfoPageRoute(InfoPage.BUILD))
                        HomeDestination.SIMULATOR -> navController.navigate(SimulatorRoute)
                        HomeDestination.REGISTER -> navController.navigateToRegister()
                        HomeDestination.SERVICES -> navController.navigate(InfoPageRoute(InfoPage.SERVICES))
                        HomeDestination.PUBLISH ->
                            if (viewModel.sessionState.value is SessionState.SignedIn) navController.navigate(OwnerPropertyFormRoute()) else openLogin()
                        HomeDestination.JOIN_REWARDS -> showReferralForm = true
                    }
                },
                onPropertyClick = openProperty,
                onProjectClick = openProject,
                onLoginRequired = openLogin,
                canShowWelcome = { isIntroFinished },
                ecosystemSection = {
                    EcosystemCarousel(
                        onServiceClick = { service ->
                            if (service.isClub) navController.navigate(ClubRoute) else navController.navigateToEcosystemService(service.slug)
                        },
                    )
                },
            )
            searchScreen(onPropertyClick = openProperty, onLoginRequired = openLogin)
            favoritesScreen(
                onPropertyClick = openProperty,
                onLoginClick = openLogin,
                onExploreClick = { navController.navigateToTopLevel(SearchRoute) },
            )
            accountScreen(
                onLoginClick = openLogin,
                menu = { MenuGrid(onDestinationClick = openMenuDestination) },
                bell = { NoticesBell(onClick = { navController.navigate(NoticesRoute) }) },
            )
            paymentsScreen(onBackClick = { navController.popBackStack() })
            clubScreen(
                onBackClick = { navController.popBackStack() },
                onLoginRequired = openLogin,
                onRewardsClick = { navController.navigate(RewardsRoute()) },
            )
            ecosystemScreen(
                navController = navController,
                onClubClick = { navController.navigate(ClubRoute) },
                onContactClick = { navController.navigate(InfoPageRoute(InfoPage.CONTACT)) },
                onLoginRequired = openLogin,
                onSendProofClick = { navController.navigate(PaymentsRoute(PaymentsTab.MEMBERSHIP)) },
            )
            noticesScreen(onBackClick = { navController.popBackStack() }, onOpenNotice = openNotice)
            professionalGraph(navController = navController, onExit = { navController.popBackStack() })
            adminGraph(
                navController = navController,
                onExit = { navController.popBackStack() },
                onProjectForm = { id -> navController.navigate(ProProjectFormRoute(admin = true, id = id)) },
                onPropertyForm = { id -> navController.navigate(OwnerPropertyFormRoute(id = id, admin = true)) },
            )
            customerGraph(
                navController = navController,
                onExit = { navController.popBackStack() },
                onPublish = { navController.navigate(OwnerPropertyFormRoute()) },
                onProperties = { navController.navigate(OwnerPropertiesRoute()) },
                onRentals = { navController.navigate(OwnerPropertiesRoute(rentOnly = true)) },
                onFavorites = { navController.navigate(FavoritesRoute) },
            )
            authGraph(
                navController = navController,
                onAuthenticated = { navController.popBackStack<AuthRoute>(inclusive = true) },
            )
            listingsScreen(
                onBackClick = { navController.popBackStack() },
                onPropertyClick = openProperty,
                onAgentClick = openAgent,
                onLoginRequired = openLogin,
            )
            projectsScreen(
                onBackClick = { navController.popBackStack() },
                onProjectClick = openProject,
                onPlanClick = { slug -> navController.navigate(ProjectPlanRoute(slug)) },
                onMapClick = { navController.navigate(MapRoute) },
            )
            mapScreen(
                onBackClick = { navController.popBackStack() },
                onProjectClick = openProject,
                onPlanClick = { slug -> navController.navigate(ProjectPlanRoute(slug)) },
            )
            agentsScreen(
                onBackClick = { navController.popBackStack() },
                onPropertyClick = openProperty,
                onLoginRequired = openLogin,
                onAdvisorClick = openAgent,
            )
            rewardsScreen(onBackClick = { navController.popBackStack() })
            simulatorScreen(onBackClick = { navController.popBackStack() })
            infoScreen(
                onBackClick = { navController.popBackStack() },
                onPageClick = { page -> navController.navigate(InfoPageRoute(page)) },
            )
            investmentsScreen(
                onBackClick = { navController.popBackStack() },
                onOpportunityClick = { slug -> navController.navigate(InvestmentDetailRoute(slug)) },
            )
        }
    }
}

/** Navegación entre pestañas principales: conserva el estado de cada una y no apila copias. */
private fun NavController.navigateToTopLevel(route: Any) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/** Traduce un acceso del menú a su pantalla. Las pestañas principales conservan su estado; el resto se apila. */
private fun NavController.openMenuDestination(destination: MenuDestination) {
    when (destination) {
        MenuDestination.PROPERTIES -> navigateToTopLevel(SearchRoute)
        MenuDestination.FAVORITES -> navigateToTopLevel(FavoritesRoute)
        MenuDestination.PROJECTS -> navigate(ProjectsRoute)
        MenuDestination.MAP -> navigate(MapRoute)
        MenuDestination.ADVISORS -> navigate(AdvisorsRoute)
        MenuDestination.CLUB -> navigate(ClubRoute)
        MenuDestination.REWARDS -> navigate(RewardsRoute())
        MenuDestination.INVESTMENTS -> navigate(InvestmentsRoute)
        MenuDestination.ECOSYSTEM -> navigate(EcosystemRoute)
        MenuDestination.INFO -> navigate(InfoRoute)
        MenuDestination.SIMULATOR -> navigate(SimulatorRoute)
        MenuDestination.PAYMENTS -> navigate(PaymentsRoute())
        MenuDestination.NOTICES -> navigate(NoticesRoute)
        MenuDestination.PANEL_CUSTOMER -> navigate(CustomerRoute)
        MenuDestination.PANEL_PROFESSIONAL -> navigate(ProfessionalRoute)
        MenuDestination.PANEL_ADMIN -> navigate(AdminRoute)
        MenuDestination.ADMIN_PARTNER_PAYMENTS -> navigateToPartnerPayments()
    }
}

/** Abre la pantalla a la que apunta un aviso; si no tiene equivalente en la app, no hace nada. */
private fun NavController.openNotice(type: String, link: String?) {
    when (noticeTarget(type, link)) {
        NoticeTarget.LOT_PAYMENTS -> navigate(PaymentsRoute(PaymentsTab.LOTS))
        NoticeTarget.MEMBERSHIP_PAYMENTS -> navigate(PaymentsRoute(PaymentsTab.MEMBERSHIP))
        NoticeTarget.CUSTOMER_PANEL -> navigate(CustomerRoute)
        NoticeTarget.PROFESSIONAL_PANEL -> navigate(ProfessionalRoute)
        null -> Unit
    }
}
