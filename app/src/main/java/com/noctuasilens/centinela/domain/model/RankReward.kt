package com.noctuasilens.centinela.domain.model

import com.noctuasilens.centinela.data.preferences.ThemeMode

enum class RewardKind {
    THEME,
    WALLPAPER,
    PASSWORD_GENERATOR,
    EMERGENCY_PROTOCOL,
    SHARE_RANK_CARD,
    EXIF_CLEANER,
    APP_ICON_SWITCHER,
    FAMILY_PROTOCOL
}

data class RankReward(
    val id: String,
    val title: String,
    val description: String,
    val requiredRank: UserRank,
    val kind: RewardKind,
    val themeMode: ThemeMode? = null
)

fun rewardsForRank(rank: UserRank): List<RankReward> = when (rank) {
    UserRank.POLLUELO -> listOf(
        RankReward(
            id = "share_card_polluelo",
            title = "Tarjeta de Rango · Polluelo",
            description = "Descarga o comparte tu logro y posición mundial sin datos privados.",
            requiredRank = UserRank.POLLUELO,
            kind = RewardKind.SHARE_RANK_CARD
        ),
        RankReward(
            id = "wallpaper_polluelo",
            title = "Fondo de pantalla AMOLED · Polluelo",
            description = "Guarda el wallpaper minimalista oficial en tu galería.",
            requiredRank = UserRank.POLLUELO,
            kind = RewardKind.WALLPAPER
        )
    )

    UserRank.APRENDIZ -> listOf(
        RankReward(
            id = "share_card_aprendiz",
            title = "Tarjeta de Rango · Aprendiz",
            description = "Descarga o comparte tu insignia y posición mundial.",
            requiredRank = UserRank.APRENDIZ,
            kind = RewardKind.SHARE_RANK_CARD
        ),
        RankReward(
            id = "theme_amoled",
            title = "Tema exclusivo: AMOLED Puro",
            description = "Negro real #000000 para máximo contraste y ahorro OLED.",
            requiredRank = UserRank.APRENDIZ,
            kind = RewardKind.THEME,
            themeMode = ThemeMode.AMOLED
        ),
        RankReward(
            id = "tool_password_gen",
            title = "Arsenal: Generador de contraseñas offline",
            description = "Crea claves seguras con SecureRandom 100% en tu dispositivo.",
            requiredRank = UserRank.APRENDIZ,
            kind = RewardKind.PASSWORD_GENERATOR
        ),
        RankReward(
            id = "wallpaper_aprendiz",
            title = "Fondo de pantalla AMOLED · Aprendiz",
            description = "Emblema evolucionado de Aprendiz en alta resolución.",
            requiredRank = UserRank.APRENDIZ,
            kind = RewardKind.WALLPAPER
        )
    )

    UserRank.VIGILANTE -> listOf(
        RankReward(
            id = "share_card_vigilante",
            title = "Tarjeta de Rango · Vigilante",
            description = "Descarga o comparte tu insignia de Vigilante y posición mundial.",
            requiredRank = UserRank.VIGILANTE,
            kind = RewardKind.SHARE_RANK_CARD
        ),
        RankReward(
            id = "theme_terminal",
            title = "Tema exclusivo: Terminal Sobrio",
            description = "Estética grafito con acentos verde fósforo contenidos.",
            requiredRank = UserRank.VIGILANTE,
            kind = RewardKind.THEME,
            themeMode = ThemeMode.TERMINAL
        ),
        RankReward(
            id = "tool_emergency",
            title = "Arsenal: Protocolo ante robo de celular",
            description = "Checklist táctico de acción inmediata en los primeros 5 minutos.",
            requiredRank = UserRank.VIGILANTE,
            kind = RewardKind.EMERGENCY_PROTOCOL
        ),
        RankReward(
            id = "wallpaper_vigilante",
            title = "Fondo de pantalla AMOLED · Vigilante",
            description = "Emblema alado de Vigilante listo para tu pantalla de bloqueo.",
            requiredRank = UserRank.VIGILANTE,
            kind = RewardKind.WALLPAPER
        )
    )

    UserRank.CENTINELA -> listOf(
        RankReward(
            id = "share_card_centinela",
            title = "Tarjeta de Rango · Centinela",
            description = "Descarga o comparte tu insignia de Centinela y posición mundial.",
            requiredRank = UserRank.CENTINELA,
            kind = RewardKind.SHARE_RANK_CARD
        ),
        RankReward(
            id = "theme_gold",
            title = "Tema exclusivo: Noctua Gold",
            description = "Grafito profundo con detalles dorados elegantes.",
            requiredRank = UserRank.CENTINELA,
            kind = RewardKind.THEME,
            themeMode = ThemeMode.NOCTUA_GOLD
        ),
        RankReward(
            id = "tool_exif",
            title = "Arsenal: Limpiador de metadatos EXIF",
            description = "Elimina ubicación GPS y modelo de cámara antes de compartir fotos.",
            requiredRank = UserRank.CENTINELA,
            kind = RewardKind.EXIF_CLEANER
        ),
        RankReward(
            id = "icon_switcher",
            title = "Selector de ícono y Modo Discreto",
            description = "Cambia el ícono de Centinela a Gold o camúflalo como 'Notas'.",
            requiredRank = UserRank.CENTINELA,
            kind = RewardKind.APP_ICON_SWITCHER
        ),
        RankReward(
            id = "wallpaper_centinela",
            title = "Fondo de pantalla AMOLED · Centinela",
            description = "Emblema acorazado de 4 plumas con marco neón cian.",
            requiredRank = UserRank.CENTINELA,
            kind = RewardKind.WALLPAPER
        )
    )

    UserRank.GRAN_BUHO -> listOf(
        RankReward(
            id = "share_card_gran_buho",
            title = "Tarjeta de Rango · Gran Búho",
            description = "Descarga o comparte tu insignia suprema · Top 1% Mundial.",
            requiredRank = UserRank.GRAN_BUHO,
            kind = RewardKind.SHARE_RANK_CARD
        ),
        RankReward(
            id = "theme_platinum",
            title = "Tema exclusivo: Platino Monocromo",
            description = "Paleta élite en carbón y platino reservada al Top 1%.",
            requiredRank = UserRank.GRAN_BUHO,
            kind = RewardKind.THEME,
            themeMode = ThemeMode.PLATINUM
        ),
        RankReward(
            id = "family_protocol_gran_buho",
            title = "Mentoría: Protocolo de Contingencia Familiar",
            description = "Guía compartible de 5 reglas para proteger a tu familia contra estafas.",
            requiredRank = UserRank.GRAN_BUHO,
            kind = RewardKind.FAMILY_PROTOCOL
        ),
        RankReward(
            id = "wallpaper_gran_buho",
            title = "Fondo de pantalla 4K · Gran Búho",
            description = "Emblema supremo con 5 plumas laterales y corona de sabiduría.",
            requiredRank = UserRank.GRAN_BUHO,
            kind = RewardKind.WALLPAPER
        )
    )
}
