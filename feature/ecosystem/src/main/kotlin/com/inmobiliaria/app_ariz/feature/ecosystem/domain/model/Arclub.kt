package com.inmobiliaria.app_ariz.feature.ecosystem.domain.model

/** Las tres experiencias del club, en el orden del web (`/arclub`). */
enum class ArclubExperienceKind { CITY, BEACH, COUNTRY }

data class ArclubExperience(
    val kind: ArclubExperienceKind,
    val name: String,
    val tagline: String,
    val description: String,
    val highlights: List<String>,
    /** Color propio de la experiencia (ARGB). */
    val accent: Long,
)

/** Contenido de la página de ARCLUB, la sede Tumbes del club social: el mismo del web. */
object Arclub {
    const val Statement =
        "En ARCLUB creemos que el verdadero lujo está en disfrutar experiencias únicas, compartir momentos " +
            "inolvidables en familia y pertenecer a una comunidad que valora el bienestar, la comodidad y la exclusividad."

    private const val PersonalAttention = "Atención personalizada de ARIZ"

    val Experiences: List<ArclubExperience> = listOf(
        ArclubExperience(
            kind = ArclubExperienceKind.CITY,
            name = "ARCLUB CITY",
            tagline = "La ciudad se vive diferente.",
            description = "Espacios urbanos de diseño y confort para descansar, disfrutar y reunirte con los tuyos, " +
                "sin alejarte de todo lo que te importa.",
            highlights = listOf("Diseño moderno y ambientes exclusivos", "Pensado para el descanso y el encuentro", PersonalAttention),
            accent = 0xFFE0B13A,
        ),
        ArclubExperience(
            kind = ArclubExperienceKind.BEACH,
            name = "ARCLUB BEACH",
            tagline = "Tu paraíso frente al mar.",
            description = "Días de sol, brisa y mar con la comodidad y la privacidad que tu familia merece. " +
                "Momentos que se quedan para siempre.",
            highlights = listOf("Frente al mar, con ambientes para relajarte", "Momentos inolvidables en familia", PersonalAttention),
            accent = 0xFF19C9D0,
        ),
        ArclubExperience(
            kind = ArclubExperienceKind.COUNTRY,
            name = "ARCLUB COUNTRY",
            tagline = "Conecta con lo natural.",
            description = "Amplios espacios verdes, piscina y deporte al aire libre para desconectarte de la rutina y " +
                "recargar energías en comunidad.",
            highlights = listOf("Naturaleza y áreas verdes", "Piscina y espacios deportivos", PersonalAttention),
            accent = 0xFF4FA64C,
        ),
    )

    val Activities: List<String> = listOf(
        "Piscina para toda la familia",
        "Canchas deportivas",
        "Áreas verdes para caminar y relajarte",
        "Eventos y encuentros de la comunidad",
    )

    val Comforts: List<String> = listOf(
        "Terrazas y zonas de descanso",
        "Ambientes de diseño y confort",
        "Espacios para compartir en familia",
        PersonalAttention,
    )
}
