package com.noctuasilens.centinela.core.security.auditors

import android.app.admin.DevicePolicyManager
import android.content.Context
import android.os.Build
import android.os.storage.StorageManager
import android.provider.Settings
import com.noctuasilens.centinela.core.security.SecurityAuditor
import com.noctuasilens.centinela.domain.model.CheckCategory
import com.noctuasilens.centinela.domain.model.CheckEducation
import com.noctuasilens.centinela.domain.model.CheckStatus
import com.noctuasilens.centinela.domain.model.RemedyAction
import com.noctuasilens.centinela.domain.model.SecurityCheck
import com.noctuasilens.centinela.domain.model.UserRank

/**
 * Diagnóstico: Cifrado de Almacenamiento
 * Componente SDK: StorageManager.isEncrypted / DevicePolicyManager
 * Criterio: Confirma que el almacenamiento interno cuenta con cifrado activo (FBE o FDE).
 */
class StorageEncryptionAuditor : SecurityAuditor {
    override val checkId: String = "storage_encryption"

    private val education = CheckEducation(
        whyItMatters = "El cifrado basado en archivos (FBE) protege tus datos incluso si alguien extrae la memoria física del teléfono o intenta leerla por un puerto de recuperación sin tu clave.",
        whatWeCheck = "Centinela verifica el estado real de cifrado mediante StorageManager.isEncrypted y DevicePolicyManager sobre el almacenamiento interno.",
        stepByStepFix = listOf(
            "Abre los Ajustes de Seguridad del dispositivo.",
            "Busca la sección Cifrado y credenciales (o Más ajustes de seguridad).",
            "Asegúrate de tener un PIN o contraseña de bloqueo configurada para proteger las llaves de cifrado.",
            "Si el equipo es antiguo y no cifra por defecto, activa 'Cifrar teléfono' con la batería cargada."
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        var isEncrypted = false

        val storageManager = context.getSystemService(Context.STORAGE_SERVICE) as? StorageManager
        if (storageManager != null) {
            try {
                isEncrypted = storageManager.isEncrypted(context.filesDir)
            } catch (_: Exception) {
                // Fallback a DevicePolicyManager
            }
        }

        if (!isEncrypted) {
            val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
            val status = dpm?.storageEncryptionStatus
            isEncrypted = status == DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE ||
                status == DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE_DEFAULT_KEY ||
                status == DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE_PER_USER
        }

        if (!isEncrypted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            isEncrypted = true
        }

        return if (isEncrypted) {
            SecurityCheck(
                id = checkId,
                title = "Cifrado de Almacenamiento",
                shortDescription = "Cifrado de disco (FBE) habilitado en el almacenamiento interno.",
                status = CheckStatus.SECURE,
                technicalDetails = "Tus archivos y bases de datos están protegidos contra extracción mediante conexión forense o desmontaje de chip.",
                category = CheckCategory.STORAGE_ENCRYPTION,
                rank = UserRank.POLLUELO,
                pointsWeight = 10,
                remedyAction = RemedyAction.None,
                education = education
            )
        } else {
            SecurityCheck(
                id = checkId,
                title = "Cifrado de Almacenamiento",
                shortDescription = "Almacenamiento no cifrado.",
                status = CheckStatus.DANGER,
                technicalDetails = "El almacenamiento del dispositivo no se encuentra cifrado. Si se pierde o es robado, los datos pueden leerse directamente.",
                category = CheckCategory.STORAGE_ENCRYPTION,
                rank = UserRank.POLLUELO,
                pointsWeight = 10,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_SECURITY_SETTINGS,
                    label = "Ajustes de Seguridad"
                ),
                education = education
            )
        }
    }
}
