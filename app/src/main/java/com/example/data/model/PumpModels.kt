package com.example.data.model

import androidx.annotation.DrawableRes

enum class LessonCategory(val titleFa: String) {
    ALL("همه"),
    BASICS("مبانی"),
    EQUIPMENT("شناخت تجهیزات"),
    STRUCTURE("ساختمان پمپ"),
    HYDRAULICS("هیدرولیک"),
    SEALING("آب‌بندی"),
    LUBRICATION("نگهداری"),
    OPERATIONS("بهره‌برداری"),
    TROUBLESHOOTING("عیب‌یابی"),
    MAINTENANCE("تعمیرات"),
}

data class LessonSection(
    val heading: String,
    val body: String,
    val keyPoints: List<String> = emptyList(),
    val formula: String? = null,
    val formulaNote: String? = null,
)

data class PumpLesson(
    val id: String,
    val orderNumber: Int,
    val title: String,
    val subtitle: String,
    val category: LessonCategory,
    val readMinutes: Int,
    val difficulty: String,
    @DrawableRes val imageRes: Int,
    val summary: String,
    val sections: List<LessonSection>,
    val practicalTip: String,
)

enum class PumpFamilyGroup(val titleFa: String) {
    DYNAMIC("دینامیکی (سنتریفیوژ)"),
    POSITIVE_DISPLACEMENT("جابجایی مثبت"),
}

data class PumpTypeProfile(
    val id: String,
    val nameFa: String,
    val nameEn: String,
    val group: PumpFamilyGroup,
    @DrawableRes val imageRes: Int,
    val maxHeadMeters: Float,
    val maxFlowM3h: Float,
    val typicalEfficiency: Int,
    val viscosityRange: String,
    val summary: String,
    val workingPrinciple: String,
    val applications: List<String>,
    val pros: List<String>,
    val cons: List<String>,
    val keyComponents: List<String>,
    val curveShutoffHead: Float,
    val curveRatedFlow: Float,
    val curveRatedHead: Float,
)

enum class SeverityLevel(val titleFa: String) {
    CRITICAL("بحرانی"),
    MEDIUM("متوسط"),
    PREVENTIVE("پیشگیرانه"),
}

data class TroubleshootCause(
    val title: String,
    val explanation: String,
    val solution: String,
)

data class TroubleshootItem(
    val id: String,
    val symptom: String,
    val shortDescription: String,
    val severity: SeverityLevel,
    val causes: List<TroubleshootCause>,
    val checklist: List<String>,
)

data class QuizQuestion(
    val id: Int,
    val topic: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)
