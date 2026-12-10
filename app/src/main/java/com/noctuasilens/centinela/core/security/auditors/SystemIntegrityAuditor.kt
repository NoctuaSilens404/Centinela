package com.noctuasilens.centinela.core.security.auditors

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.noctuasilens.centinela.core.security.SecurityAuditor
import com.noctuasilens.centinela.domain.model.CheckCategory
import com.noctuasilens.centinela.domain.model.CheckEducation
import com.noctuasilens.centinela.domain.model.CheckStatus
import com.noctuasilens.centinela.domain.model.RemedyAction
import com.noctuasilens.centinela.domain.model.SecurityCheck
import com.noctuasilens.centinela.domain.model.UserRank
import java.io.File

/**
 * Diagnóstico (Nivel Centinela): Integridad del Sistema Operativo (Root / Test-Keys)
 * Verifica indicadores locales de privilegios root o compilaciones no oficiales.
 */
class SystemIntegrityAuditor : SecurityAuditor {
    override val checkId: String = "system_integrity"

    private val suPaths = listOf(
        "/system/bin/su",
        "/system/xbin/su",
        "/sbin/su",
        "/system/sd/xbin/su",
        "/data/local/xbin/su",
        "/data/local/bin/su",
        "/su/bin/su"
    )

    private val rootPackages = listOf(
        "com.topjohnwu.magisk",
        "eu.chainfire.supersu",
        "me.weishu.kernelsu",
        "me.bmax.apatch"
    )

    private val education = CheckEducation(
        whyItMatters = "Un dispositivo con acceso root o una ROM sin firmas oficiales (test-keys) rompe el modelo de aislamiento de Android (sandbox). Si una app maliciosa obtiene privilegios de superusuario, puede leer datos de cualquier otra aplicación, incluidas bóvedas y bancos.",
        whatWeCheck = "Centinela inspecciona localmente las etiquetas de compilación del sistema (Build.TAGS), rutas comunes de binarios 'su' y gestores de superusuario instalados.",
        stepByStepFix = listOf(
            "Para uso diario y bancario, utiliza siempre una compilación oficial firmada (release-keys) con el bootloader bloqueado.",
            "Si necesitas experimentar con root o ROMs personalizadas, hazlo en un dispositivo secundario aislado de tus cuentas reales.",
            "Si usas una ROM orientada a privacidad (como GrapheneOS), verifica que mantenga el Arranque Verificado (Verified Boot) activo."
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val findings = mutableListOf<String>()

        val tags = Build.TAGS
        if (tags != null && tags.contains("test-keys", ignoreCase = true)) {
            findings.add("Compilación con test-keys")
        }

        val foundSu = suPaths.any { path ->
            try {
                File(path).exists()
            } catch (_: Exception) {
                false
            }
        }
        if (foundSu) {
            findings.add("Binario 'su' detectado en el sistema")
        }

        val pm = context.packageManager
        val foundRootApp = rootPackages.any { pkg ->
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0))
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(pkg, 0)
                }
                true
            } catch (_: Exception) {
                false
            }
        }
        if (foundRootApp) {
            findings.add("Gestor de privilegios root instalado")
        }

        return if (findings.isEmpty()) {
            SecurityCheck(
                id = checkId,
                title = "Integridad del Sistema",
                shortDescription = "Entorno íntegro sin indicadores de root ni test-keys.",
                status = CheckStatus.SECURE,
                technicalDetails = "El sistema operativo reporta firmas oficiales y no se detectaron binarios 'su' ni gestores de superusuario que comprometan el aislamiento.",
                category = CheckCategory.OS_INTEGRITY,
                rank = UserRank.CENTINELA,
                pointsWeight = 8,
                remedyAction = RemedyAction.None,
                education = education
            )
        } else {
            SecurityCheck(
                id = checkId,
                title = "Integridad del Sistema",
                shortDescription = "Se detectaron indicadores de modificación del SO.",
                status = CheckStatus.WARNING,
                technicalDetails = "Hallazgos locales de integridad:\n• ${findings.joinToString("\n• ")}",
                category = CheckCategory.OS_INTEGRITY,
                rank = UserRank.CENTINELA,
                pointsWeight = 8,
                remedyAction = RemedyAction.None,
                education = education
            )
        }
    }
}
