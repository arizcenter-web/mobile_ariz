package com.inmobiliaria.app_ariz.feature.ecosystem.ui.arclub

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.inmobiliaria.app_ariz.core.common.ArizContact
import com.inmobiliaria.app_ariz.core.designsystem.theme.ArizColors
import com.inmobiliaria.app_ariz.core.ui.LightStatusBarIcons
import com.inmobiliaria.app_ariz.core.ui.statusBarScrim
import com.inmobiliaria.app_ariz.feature.ecosystem.R
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.Arclub
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.ArclubExperience
import com.inmobiliaria.app_ariz.feature.ecosystem.domain.model.ArclubExperienceKind
import kotlinx.coroutines.launch

/** Posición en la lista del título de las experiencias: a él baja "Ver las experiencias". */
private const val ExperiencesItem = 1

/** ARCLUB Tumbes (`/arclub` del web): la sede, sus tres experiencias, servicios y contacto por WhatsApp. */
@Composable
internal fun ArclubScreen(onBackClick: () -> Unit, modifier: Modifier = Modifier) {
    LightStatusBarIcons()
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val messageTemplate = stringResource(R.string.arclub_message)
    val venue = stringResource(R.string.arclub_venue)
    val ask: (String) -> Unit = { subject -> uriHandler.openUri(ArizContact.whatsappUrl(messageTemplate.format(subject))) }

    Column(modifier.fillMaxSize().background(ArizColors.SectionCanvas).statusBarScrim().statusBarsPadding()) {
        TopBar(onBackClick)
        LazyColumn(state = listState, modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
            item {
                Intro(
                    onAskClick = { ask(venue) },
                    onExperiencesClick = { scope.launch { listState.animateScrollToItem(ExperiencesItem) } },
                )
            }
            item {
                Heading(
                    eyebrow = stringResource(R.string.arclub_experiences_eyebrow),
                    title = stringResource(R.string.arclub_experiences_title),
                )
            }
            items(Arclub.Experiences, key = { it.kind }) { experience ->
                ExperienceCard(experience) { ask(experience.name) }
            }
            item {
                Heading(
                    eyebrow = stringResource(R.string.arclub_detail_eyebrow),
                    title = stringResource(R.string.arclub_detail_title),
                    text = stringResource(R.string.arclub_detail_text),
                )
            }
            item {
                ListCard(stringResource(R.string.arclub_activities_eyebrow), stringResource(R.string.arclub_activities_title), Arclub.Activities)
            }
            item {
                ListCard(stringResource(R.string.arclub_comfort_eyebrow), stringResource(R.string.arclub_comfort_title), Arclub.Comforts)
            }
            item { ContactCard { ask(venue) } }
            item { Closing { ask(venue) } }
        }
    }
}

@Composable
private fun TopBar(onBackClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().background(ArizColors.Brand).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBackClick) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = stringResource(R.string.eco_back), tint = Color.White)
        }
        Text(
            stringResource(R.string.arclub_venue),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
            color = Color.White,
        )
    }
}

@Composable
private fun Intro(onAskClick: () -> Unit, onExperiencesClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().background(Color.White), horizontalAlignment = Alignment.CenterHorizontally) {
        Image(
            painter = painterResource(R.drawable.arclub_hero),
            contentDescription = stringResource(R.string.arclub_hero_description),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().aspectRatio(2f),
        )
        Box(Modifier.fillMaxWidth().height(4.dp).background(ArizColors.Accent))
        Column(
            Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Eyebrow(stringResource(R.string.arclub_venue))
            Text(Arclub.Statement, style = MaterialTheme.typography.titleMedium, color = ArizColors.Heading, textAlign = TextAlign.Center)
            AccentButton(stringResource(R.string.arclub_know), onAskClick, Modifier.fillMaxWidth())
            TextButton(onClick = onExperiencesClick) {
                Text(stringResource(R.string.arclub_see_experiences), color = ArizColors.Brand, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun Eyebrow(text: String) {
    Text(text.uppercase(), style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black), color = ArizColors.AccentHover)
}

@Composable
private fun Heading(eyebrow: String, title: String, text: String? = null) {
    Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 28.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Eyebrow(eyebrow)
        Text(title, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black), color = ArizColors.Brand)
        text?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = ArizColors.Muted) }
    }
}

@Composable
private fun SectionCard(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        content = content,
    )
}

@DrawableRes
private fun ArclubExperienceKind.illustration(): Int = when (this) {
    ArclubExperienceKind.CITY -> R.drawable.arclub_city
    ArclubExperienceKind.BEACH -> R.drawable.arclub_beach
    ArclubExperienceKind.COUNTRY -> R.drawable.arclub_country
}

@Composable
private fun ExperienceCard(experience: ArclubExperience, onAskClick: () -> Unit) {
    val accent = Color(experience.accent)
    SectionCard {
        Column {
            Image(
                painter = painterResource(experience.kind.illustration()),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().aspectRatio(1.6f),
            )
            Box(Modifier.fillMaxWidth().height(4.dp).background(accent))
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(experience.name, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black), color = ArizColors.Brand)
                Text(experience.tagline, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = accent)
                Text(experience.description, style = MaterialTheme.typography.bodyMedium, color = ArizColors.Muted)
                experience.highlights.forEach { CheckLine(it, accent) }
                Button(
                    onClick = onAskClick,
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(containerColor = ArizColors.Brand, contentColor = Color.White),
                ) {
                    Text(stringResource(R.string.arclub_ask), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun CheckLine(text: String, tint: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Outlined.Check, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = ArizColors.Ink)
    }
}

@Composable
private fun ListCard(eyebrow: String, title: String, lines: List<String>) {
    SectionCard {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Eyebrow(eyebrow)
            Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black), color = ArizColors.Brand)
            lines.forEach { CheckLine(it, ArizColors.AccentHover) }
        }
    }
}

@Composable
private fun ContactCard(onWhatsAppClick: () -> Unit) {
    SectionCard {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Eyebrow(stringResource(R.string.arclub_contact_eyebrow))
            Text(
                stringResource(R.string.arclub_contact_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                color = ArizColors.Brand,
            )
            Text(stringResource(R.string.arclub_contact_text), style = MaterialTheme.typography.bodyMedium, color = ArizColors.Muted)
            Button(
                onClick = onWhatsAppClick,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(containerColor = ArizColors.WhatsApp, contentColor = Color.White),
            ) {
                Text(stringResource(R.string.arclub_contact_button), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun Closing(onAdvisorClick: () -> Unit) {
    Column(
        Modifier.padding(top = 20.dp).fillMaxWidth().background(ArizColors.Brand).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            stringResource(R.string.arclub_closing_title),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
            color = Color.White,
            textAlign = TextAlign.Center,
        )
        Text(
            stringResource(R.string.arclub_closing_text),
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.8f),
            textAlign = TextAlign.Center,
        )
        AccentButton(stringResource(R.string.arclub_advisor), onAdvisorClick, Modifier.fillMaxWidth())
    }
}

@Composable
private fun AccentButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, ArizColors.Brand),
        colors = ButtonDefaults.buttonColors(containerColor = ArizColors.Accent, contentColor = ArizColors.OnAccent),
    ) {
        Text(text, fontWeight = FontWeight.Black)
    }
}
