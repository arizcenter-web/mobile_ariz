package com.inmobiliaria.app_ariz.feature.agents.ui.profile

import android.net.Uri
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import com.inmobiliaria.app_ariz.core.model.property.ListingOperation
import com.inmobiliaria.app_ariz.core.model.property.PropertySummary
import com.inmobiliaria.app_ariz.core.ui.format.formatArea
import com.inmobiliaria.app_ariz.core.ui.format.formatPrice
import com.inmobiliaria.app_ariz.core.ui.component.PagerBar
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.inmobiliaria.app_ariz.core.designsystem.component.ArizPrimaryButton
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors
import com.inmobiliaria.app_ariz.core.favorites.ui.FavoritesUi
import com.inmobiliaria.app_ariz.core.favorites.ui.rememberFavorites
import com.inmobiliaria.app_ariz.core.ui.LightStatusBarIcons
import com.inmobiliaria.app_ariz.core.ui.component.ContactBar
import com.inmobiliaria.app_ariz.feature.agents.R
import com.inmobiliaria.app_ariz.feature.agents.domain.model.AgentProfile
import kotlinx.coroutines.launch

private val WhatsAppGreen = Color(0xFF25D366)

@Composable
fun AgentProfileScreen(
    onBackClick: () -> Unit,
    onPropertyClick: (slug: String) -> Unit,
    onLoginRequired: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AgentProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val favorites = rememberFavorites(
        onLoginRequired = onLoginRequired,
        onError = { message -> scope.launch { snackbarHostState.showSnackbar(message) } },
    )
    LightStatusBarIcons()

    AgentProfileContent(
        state = state,
        onAction = viewModel::onAction,
        onBackClick = onBackClick,
        onPropertyClick = onPropertyClick,
        favorites = favorites,
        snackbarHostState = snackbarHostState,
        modifier = modifier,
    )
}

/** Contenido sin estado: recibe el [AgentProfileUiState] y callbacks, así se previsualiza y se prueba. */
@Composable
fun AgentProfileContent(
    state: AgentProfileUiState,
    onAction: (AgentProfileAction) -> Unit,
    onBackClick: () -> Unit,
    onPropertyClick: (slug: String) -> Unit,
    favorites: FavoritesUi,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    val profile = state.profile
    val whatsAppMessage = stringResource(R.string.agents_whatsapp_message, profile?.firstName.orEmpty())

    Scaffold(
        modifier = modifier,
        containerColor = ArizColors.SectionCanvas,
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (profile != null) ContactBar(
                whatsapp = profile.whatsappDigits,
                phone = profile.phone,
                whatsappMessage = whatsAppMessage,
                whatsappLabel = stringResource(R.string.agents_contact_whatsapp),
                callLabel = stringResource(R.string.agents_contact_call),
            )
        },
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when {
                state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ArizColors.Brand)
                }

                profile == null -> Column(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                ) {
                    Text(
                        text = state.error?.message.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = ArizColors.Muted,
                        textAlign = TextAlign.Center,
                    )
                    ArizPrimaryButton(text = stringResource(R.string.agents_retry), onClick = { onAction(AgentProfileAction.Retry) })
                }

                else -> ProfileBody(profile = profile, onPropertyClick = onPropertyClick, favorites = favorites)
            }
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(start = 8.dp, top = 8.dp)
                    .background(Color.White.copy(alpha = 0.15f), CircleShape),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = stringResource(R.string.agents_back),
                    tint = Color.White,
                )
            }
        }
    }
}

private const val PropertiesPerPage = 10

@Composable
private fun ProfileBody(profile: AgentProfile, onPropertyClick: (String) -> Unit, favorites: FavoritesUi) {
    val listState = rememberLazyListState()
    var page by rememberSaveable { mutableIntStateOf(1) }
    val totalPages = ((profile.properties.size + PropertiesPerPage - 1) / PropertiesPerPage).coerceAtLeast(1)
    val current = page.coerceIn(1, totalPages)
    val visible = profile.properties.drop((current - 1) * PropertiesPerPage).take(PropertiesPerPage)

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "hero") { Hero(profile) }
        item(key = "contact") { ContactSection(profile, modifier = Modifier.padding(horizontal = 16.dp)) }
        item(key = "portfolio-header") { PortfolioHeader(profile.properties.size, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) }

        if (profile.properties.isEmpty()) {
            item(key = "empty") {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = ArizColors.SurfaceMuted,
                ) {
                    Text(
                        text = stringResource(R.string.agents_portfolio_empty),
                        modifier = Modifier.padding(32.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = ArizColors.Muted,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            items(visible, key = { it.id }) { property ->
                PropertyRowCard(
                    property = property,
                    onClick = { onPropertyClick(property.slug) },
                    isFavorite = favorites.isFavorite(property.id),
                    onFavoriteClick = { favorites.onToggle(property.id) },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
            item(key = "pager") {
                val scope = rememberCoroutineScope()
                PagerBar(
                    page = current,
                    totalPages = totalPages,
                    enabled = true,
                    onPage = { next ->
                        page = next
                        // Vuelve al inicio del portafolio, no al de la página.
                        scope.launch { listState.scrollToItem(2) }
                    },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
        item(key = "nav-space") { Box(Modifier.navigationBarsPadding()) }
    }
}

/** Tarjeta horizontal de app: foto grande a la izquierda, a la derecha precio, título, lugar y características. */
@Composable
private fun PropertyRowCard(
    property: PropertySummary,
    onClick: () -> Unit,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(onClick = onClick, modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 3.dp) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(Modifier.width(138.dp).fillMaxHeight().heightIn(min = 148.dp).background(ArizColors.BrandSoft)) {
                property.coverImageUrl?.let {
                    AsyncImage(model = it, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                }
                Text(
                    when (property.operation) {
                        ListingOperation.RENT -> "ALQUILER"
                        ListingOperation.SALE -> "VENTA"
                        ListingOperation.OTHER -> "INVERSIÓN"
                    },
                    modifier = Modifier.align(Alignment.TopStart).padding(8.dp).background(ArizColors.Brand, RoundedCornerShape(50)).padding(horizontal = 8.dp, vertical = 3.dp),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Black),
                    color = Color.White,
                )
            }
            Column(Modifier.weight(1f).padding(start = 12.dp, end = 6.dp, top = 10.dp, bottom = 10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        buildString {
                            append(formatPrice(property.price, property.currency))
                            if (property.operation == ListingOperation.RENT) append(" / mes")
                        },
                        modifier = Modifier.weight(1f).padding(top = 6.dp),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        color = ArizColors.Brand,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    IconButton(onClick = onFavoriteClick, modifier = Modifier.size(36.dp)) {
                        Icon(
                            if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = null,
                            tint = if (isFavorite) Color(0xFFE11D48) else ArizColors.Muted,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Text(
                    property.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = ArizColors.Ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Outlined.Place, contentDescription = null, modifier = Modifier.size(14.dp), tint = ArizColors.Accent)
                    Text(
                        "${property.district}, ${property.department}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ArizColors.Muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.weight(1f))
                val specs = listOf(
                    formatArea(property.areaM2),
                    if (property.bedrooms > 0) "${property.bedrooms} dorm." else "",
                    if (property.bathrooms > 0) "${property.bathrooms} baños" else "",
                ).filter { it.isNotEmpty() }
                if (specs.isNotEmpty()) {
                    Text(
                        specs.joinToString(" · "),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = ArizColors.Brand.copy(alpha = 0.75f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/** Cabecera azul compacta: foto y nombre lado a lado, y debajo las cifras en una sola fila. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Hero(profile: AgentProfile) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ArizColors.Brand, RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 64.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(
                modifier = Modifier.size(92.dp).border(3.dp, ArizColors.Accent, CircleShape).padding(4.dp).clip(CircleShape).background(ArizColors.Accent),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = profile.initials,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                    color = ArizColors.OnAccent,
                )
                profile.avatarUrl?.let { url ->
                    AsyncImage(model = url, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Badge(stringResource(if (profile.isArizAgent) R.string.agents_badge_ariz else R.string.agents_badge_external))
                    if (profile.isVerified) Badge(stringResource(R.string.agents_badge_verified), withCheck = true)
                }
                Text(
                    text = profile.name,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                profile.code?.let {
                    Text(stringResource(R.string.agents_code, it), style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.7f))
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp)).padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Stat(
                value = profile.properties.size.toString(),
                label = stringResource(R.string.agents_stat_properties_short),
                modifier = Modifier.weight(1f),
            )
            if (profile.serviceZone.isNotBlank()) {
                Stat(value = profile.serviceZone, label = stringResource(R.string.agents_stat_zone), modifier = Modifier.weight(2f))
            }
        }
        if (profile.phone != null || profile.email != null) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                profile.phone?.let { InfoLine(Icons.Outlined.Phone, it) }
                profile.email?.let { InfoLine(Icons.Outlined.Email, it) }
            }
        }
    }
}

@Composable
private fun InfoLine(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = ArizColors.Accent)
        Text(text, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.9f), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun Badge(text: String, withCheck: Boolean = false) {
    Row(
        modifier = Modifier
            .background(ArizColors.Accent.copy(alpha = 0.15f), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (withCheck) Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(14.dp), tint = ArizColors.Accent)
        Text(text, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = ArizColors.Accent)
    }
}

@Composable
private fun Stat(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black), color = Color.White)
        Text(label, style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp), color = Color.White.copy(alpha = 0.7f))
    }
}

/** "Habla con {nombre}": WhatsApp, correo y sitio web (la llamada está en la barra inferior). */
@Composable
private fun ContactSection(profile: AgentProfile, modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    val whatsAppMessage = stringResource(R.string.agents_whatsapp_message, profile.firstName)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 3.dp,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = stringResource(R.string.agents_contact_eyebrow),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.8.sp),
                color = ArizColors.Accent,
            )
            Text(
                text = stringResource(R.string.agents_contact_title, profile.firstName),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                color = ArizColors.Brand,
            )
            profile.whatsappDigits?.let { digits ->
                Surface(
                    onClick = { uriHandler.openUri("https://wa.me/$digits?text=${Uri.encode(whatsAppMessage)}") },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = MaterialTheme.shapes.medium,
                    color = WhatsAppGreen,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(R.string.agents_contact_whatsapp),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                            color = Color.White,
                        )
                    }
                }
            }
            profile.email?.let { email ->
                LinkRow(text = stringResource(R.string.agents_contact_email), onClick = { uriHandler.openUri("mailto:$email") })
            }
            profile.websiteUrl?.let { url ->
                LinkRow(text = url.removePrefix("https://").removePrefix("http://"), onClick = { uriHandler.openUri(url) })
            }
        }
    }
}

@Composable
private fun LinkRow(text: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = ArizColors.SurfaceMuted,
        border = BorderStroke(1.dp, ArizColors.Edge),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = ArizColors.Brand,
            maxLines = 1,
        )
    }
}

@Composable
private fun PortfolioHeader(count: Int, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.agents_portfolio_eyebrow),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.8.sp),
            color = ArizColors.Accent,
        )
        Text(
            text = stringResource(R.string.agents_portfolio_title),
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
            color = ArizColors.Brand,
        )
        Text(
            text = if (count == 1) stringResource(R.string.agents_portfolio_count_one) else stringResource(R.string.agents_portfolio_count_many, count),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = ArizColors.Muted,
        )
    }
}
