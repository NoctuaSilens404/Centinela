package com.noctuasilens.centinela.core.security.auditors

import android.content.Context
import com.noctuasilens.centinela.core.security.SecurityAuditor
import com.noctuasilens.centinela.data.preferences.AppPreferences
import com.noctuasilens.centinela.domain.model.CheckCategory
import com.noctuasilens.centinela.domain.model.CheckEducation
import com.noctuasilens.centinela.domain.model.CheckStatus
import com.noctuasilens.centinela.domain.model.RemedyAction
import com.noctuasilens.centinela.domain.model.SecurityCheck
import com.noctuasilens.centinela.domain.model.UserRank

/**
 * Diagnóstico (Nivel Gran Búho): Hábito de Auditoría Continua
 * Criterio: Confirma constancia real en higiene digital (>= 3 días distintos auditados localmente).
 */
class AuditStreakAuditor : SecurityAuditor {
    override val checkId: String = "audit_habit"

    private val education = CheckEducation(
        whyItMatters = "La seguridad es un hábito, no un producto: las apps cambian permisos con cada actualización, los parches caducan y a veces olvidamos apagar la depuración USB o revisar servicios activos.",
        whatWeCheck = "Centinela registra únicamente en tu dispositivo los días distintos en que realizas auditorías para fomentar revisiones periódicas de higiene digital.",
        stepByStepFix = listOf(
            "Abre Centinela de forma periódica (al menos en 3 días distintos) para verificar que tus configuraciones siguen intactas.",
            "Comparte buenas prácticas y el Protocolo Familiar con tus cercanos desde la pestaña Rangos."
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val daysCount = AppPreferences(context).progress.value.auditDaysCount.coerceAtLeast(1)

        return if (daysCount >= 3) {
            SecurityCheck(
                id = checkId,
                title = "Hábito de Higiene Digital",
                shortDescription = "Constancia verificada ($daysCount días auditados).",
                status = CheckStatus.SECURE,
                technicalDetails = "Has auditado tu dispositivo en $daysCount días distintos, demostrando un hábito constante de prevención digital.",
                category = CheckCategory.DIGITAL_HABIT,
                rank = UserRank.GRAN_BUHO,
                pointsWeight = 4,
                remedyAction = RemedyAction.None,
                education = education
            )
        } else {
            SecurityCheck(
                id = checkId,
                title = "Hábito de Higiene Digital",
                shortDescription = "$daysCount de 3 días de revisión periódica.",
                status = CheckStatus.WARNING,
                technicalDetails = "Llevas $daysCount día(s) registrado(s) de auditoría local. Realiza revisiones en al menos 3 días distintos para consolidar el hábito de Gran Búho.",
                category = CheckCategory.DIGITAL_HABIT,
                rank = UserRank.GRAN_BUHO,
                pointsWeight = 4,
                remedyAction = RemedyAction.None,
                education = education
            )
        }
    }
}
