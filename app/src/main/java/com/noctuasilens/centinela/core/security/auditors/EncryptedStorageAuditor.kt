package com.noctuasilens.centinela.core.security.auditors

import android.content.Context
import com.noctuasilens.centinela.core.security.SecurityAuditor
import com.noctuasilens.centinela.domain.model.CheckCategory
import com.noctuasilens.centinela.domain.model.CheckEducation
import com.noctuasilens.centinela.domain.model.CheckStatus
import com.noctuasilens.centinela.domain.model.RecommendedAppOption
import com.noctuasilens.centinela.domain.model.RemedyAction
import com.noctuasilens.centinela.domain.model.SecurityCheck
import com.noctuasilens.centinela.domain.model.UserRank

/**
 * Diagnóstico: Almacenamiento en la Nube Cifrado E2EE o Sincronización Local
 * Evalúa si el usuario utiliza herramientas de respaldo y nube donde solo él controla las llaves.
 */
class EncryptedStorageAuditor : SecurityAuditor {
    override val checkId: String = "encrypted_storage"

    private val baseOptions = listOf(
        RecommendedAppOption(
            name = "Cryptomator / Syncthing",
            packageNames = listOf(
                "org.cryptomator",
                "com.nutomic.syncthingandroid",
                "com.github.catfriend1.syncthingandroid"
            ),
            points = 5,
            tierLabel = "Recomendada Noctua · +5 pts",
            reason = "Cifrado del lado del cliente antes de subir archivos (Cryptomator) o sincronización directa P2P sin nube externa (Syncthing).",
            storeUrl = "https://play.google.com/store/apps/details?id=org.cryptomator",
            storeLabel = "Play Store"
        ),
        RecommendedAppOption(
            name = "Proton Drive",
            packageNames = listOf("me.proton.android.drive"),
            points = 4,
            tierLabel = "Muy recomendada · +4 pts",
            reason = "Almacenamiento en la nube con cifrado de extremo a extremo (E2EE) y jurisdicción suiza: ni el proveedor puede ver tus archivos.",
            storeUrl = "https://play.google.com/store/apps/details?id=me.proton.android.drive",
            storeLabel = "Play Store"
        ),
        RecommendedAppOption(
            name = "Nextcloud",
            packageNames = listOf("com.nextcloud.client"),
            points = 3,
            tierLabel = "Buena opción · +3 pts",
            reason = "Alternativa de código abierto para alojar tus archivos y fotos en un servidor propio o proveedor independiente.",
            storeUrl = "https://f-droid.org/packages/com.nextcloud.client/",
            storeLabel = "F-Droid"
        )
    )

    private val education = CheckEducation(
        whyItMatters = "Las nubes comerciales tradicionales escanean tus fotografías y documentos, y si tu cuenta principal es suspendida o vulnerada, puedes perder tus recuerdos y archivos críticos.",
        whatWeCheck = "Centinela detecta mediante PackageManager si cuentas con una solución de almacenamiento cifrado de extremo a extremo o sincronización local P2P.",
        stepByStepFix = listOf(
            "Elige una solución según tu flujo: Cryptomator o Syncthing (+5 pts) para control total, Proton Drive (+4 pts) para nube cifrada lista para usar, o Nextcloud (+3 pts).",
            "Configura copias automáticas cifradas siguiendo la regla 3-2-1 (3 copias, 2 medios distintos, 1 fuera de casa).",
            "Guarda las llaves de recuperación de tu nube cifrada en tu gestor de contraseñas o en papel seguro."
        ),
        securityScale = listOf(
            "Solo nube comercial sin E2EE (0 pts)" to "El proveedor posee las llaves técnicas y puede escanear o bloquear el acceso a tus archivos.",
            "Nube abierta soberana: Nextcloud (+3 pts)" to "Recuperas el control de dónde viven tus archivos sin depender de grandes tecnológicas.",
            "Nube Zero-Knowledge: Proton Drive (+4 pts)" to "Cifrado de extremo a extremo transparente para fotos y documentos.",
            "Cifrado propio o P2P local: Cryptomator / Syncthing (+5 pts)" to "Soberanía absoluta: tú cifras antes de subir o sincronizas directo con tu PC sin intermediarios."
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val evaluated = InstalledAppScanner.evaluateOptions(context, baseOptions)
        val best = evaluated.filter { it.isInstalled }.maxByOrNull { it.points }

        val maxPts = 5
        val earned = best?.points ?: 0

        return if (best != null) {
            SecurityCheck(
                id = checkId,
                title = "Nube Cifrada / Respaldo Local",
                shortDescription = "${best.name} detectado (+$earned/$maxPts pts).",
                status = CheckStatus.SECURE,
                technicalDetails = "Cuentas con ${best.name} (+$earned/$maxPts pts) para proteger copias y archivos con cifrado o control local.",
                category = CheckCategory.ENCRYPTED_STORAGE,
                rank = UserRank.VIGILANTE,
                pointsWeight = maxPts,
                earnedPoints = earned,
                remedyAction = RemedyAction.None,
                education = education,
                recommendedApps = evaluated
            )
        } else {
            SecurityCheck(
                id = checkId,
                title = "Nube Cifrada / Respaldo Local",
                shortDescription = "Sin almacenamiento cifrado E2EE detectado (0/$maxPts pts).",
                status = CheckStatus.WARNING,
                technicalDetails = "No se detectaron herramientas de almacenamiento cifrado o sincronización P2P (Cryptomator, Syncthing, Proton Drive o Nextcloud).",
                category = CheckCategory.ENCRYPTED_STORAGE,
                rank = UserRank.VIGILANTE,
                pointsWeight = maxPts,
                earnedPoints = 0,
                remedyAction = RemedyAction.None,
                education = education,
                recommendedApps = evaluated
            )
        }
    }
}
