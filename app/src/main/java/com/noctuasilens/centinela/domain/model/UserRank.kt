package com.noctuasilens.centinela.domain.model

/**
 * Representa los 5 rangos progresivos de aprendizaje y hardening en Centinela.
 */
enum class UserRank(
    val levelNumber: Int,
    val title: String,
    val subtitle: String,
    val focusDescription: String,
    val benchmarkAheadPercent: Int
) {
    POLLUELO(
        levelNumber = 1,
        title = "Polluelo",
        subtitle = "Primeros Pasos",
        focusDescription = "Higiene digital básica y protección del dispositivo físico.",
        benchmarkAheadPercent = 55
    ),
    APRENDIZ(
        levelNumber = 2,
        title = "Aprendiz",
        subtitle = "Navegación y Privacidad",
        focusDescription = "Reducción de la huella digital y protección contra rastreadores.",
        benchmarkAheadPercent = 82
    ),
    VIGILANTE(
        levelNumber = 3,
        title = "Vigilante",
        subtitle = "Datos y Redes",
        focusDescription = "Cifrado en tránsito, respaldos y robustez en redes domésticas.",
        benchmarkAheadPercent = 91
    ),
    CENTINELA(
        levelNumber = 4,
        title = "Centinela",
        subtitle = "Hardening Avanzado",
        focusDescription = "Minimización de la superficie de ataque y soberanía digital.",
        benchmarkAheadPercent = 97
    ),
    GRAN_BUHO(
        levelNumber = 5,
        title = "Gran Búho",
        subtitle = "Cultura y Mentoría",
        focusDescription = "Concienciación comunitaria y respuesta ante incidentes.",
        benchmarkAheadPercent = 99
    );

    companion object {
        fun fromLevel(level: Int): UserRank = entries.find { it.levelNumber == level } ?: POLLUELO
    }
}

data class GlobalStanding(
    val aheadOfPercent: Int,
    val topPercent: Int,
    val summary: String
)

/**
 * Calcula una estimación realista de en qué percentil mundial de higiene digital se encuentra
 * el dispositivo según las prácticas verificadas (la mayoría de usuarios no configura DNS cifrado,
 * gestores de contraseñas dedicados ni audita permisos).
 */
fun calculateGlobalStanding(report: AuditReport?): GlobalStanding {
    if (report == null || report.totalChecks == 0) {
        return GlobalStanding(
            aheadOfPercent = 20,
            topPercent = 80,
            summary = "Completa tu primera auditoría para calcular tu posición frente al promedio mundial."
        )
    }

    val pollueloChecks = report.checks.filter { it.rank == UserRank.POLLUELO }
    val aprendizChecks = report.checks.filter { it.rank == UserRank.APRENDIZ }

    val pollueloRatio = if (pollueloChecks.isEmpty()) 0f else {
        pollueloChecks.count { it.status == CheckStatus.SECURE }.toFloat() / pollueloChecks.size
    }
    val aprendizRatio = if (aprendizChecks.isEmpty()) 0f else {
        aprendizChecks.count { it.status == CheckStatus.SECURE }.toFloat() / aprendizChecks.size
    }

    // Escala progresiva: 15% base + hasta 45% por Polluelo (60%) + hasta 26% por Aprendiz (86%)
    val ahead = (15 + (pollueloRatio * 45f) + (aprendizRatio * 26f))
        .toInt()
        .coerceIn(15, 86)
    val top = (100 - ahead).coerceAtLeast(1)

    val summary = when {
        ahead >= 80 -> "Perteneces a la minoría que protege activamente su red, credenciales y permisos."
        ahead >= 60 -> "Ya superas a la mayoría en higiene básica. Completa Aprendiz para entrar al Top 15%."
        else -> "Cada verificación completada reduce tu exposición y te coloca por delante del promedio global."
    }

    return GlobalStanding(
        aheadOfPercent = ahead,
        topPercent = top,
        summary = summary
    )
}
