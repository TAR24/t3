package com.example.model

import com.squareup.moshi.JsonClass
import java.util.UUID

enum class PaperSize(val label: String, val widthPt: Int, val heightPt: Int) {
    A4("A4 (210 x 297 mm)", 595, 842),
    US_LETTER("US Letter (8.5 x 11 in)", 612, 792)
}

enum class ExportFormat(val extension: String, val mimeType: String, val displayName: String) {
    PDF("pdf", "application/pdf", "PDF Document"),
    DOCX("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "Word (.docx)"),
    JPG("jpg", "image/jpeg", "JPEG Image"),
    PNG("png", "image/png", "PNG Image"),
    TXT("txt", "text/plain", "Plain Text (.txt)"),
    HTML("html", "text/html", "Web Page (.html)")
}

enum class SkillCategory(val label: String) {
    TECHNICAL("Technical"),
    SOFT("Soft Skills"),
    PROFESSIONAL("Professional"),
    COMPUTER("Computer"),
    CUSTOM("Custom")
}

enum class LanguageProficiency(val label: String) {
    BEGINNER("Beginner"),
    ELEMENTARY("Elementary"),
    INTERMEDIATE("Intermediate"),
    UPPER_INTERMEDIATE("Upper Intermediate"),
    ADVANCED("Advanced"),
    FLUENT("Fluent"),
    NATIVE("Native")
}

enum class CefrLevel(val code: String) {
    A1("A1"), A2("A2"), B1("B1"), B2("B2"), C1("C1"), C2("C2")
}

enum class AdditionalSectionType(val defaultTitle: String) {
    CERTIFICATIONS("Certifications"),
    TRAINING_COURSES("Training Courses"),
    INTERNSHIPS("Internships"),
    PROJECTS("Projects"),
    PUBLICATIONS("Publications"),
    AWARDS("Awards"),
    ACHIEVEMENTS("Achievements"),
    VOLUNTEER("Volunteer Experience"),
    HOBBIES("Hobbies & Interests"),
    REFERENCES("Professional References"),
    DRIVING_LICENSE("Driving License"),
    MEMBERSHIPS("Professional Memberships"),
    CUSTOM("Custom Section")
}

enum class HeaderDesign {
    CLASSIC_CENTERED,
    SIDEBAR_TOP_LEFT,
    FULL_BANNER_DARK,
    SPLIT_MODERN,
    MINIMAL_UNDERLINE,
    DIAGONAL_ACCENT,
    EUROPASS_GRID,
    RIBBON_EXECUTIVE
}

enum class SectionTitleStyle {
    UNDERLINE_ACCENT,
    FILLED_PILL,
    LEFT_BORDER_BAR,
    UPPERCASE_TRACKED,
    ICON_BADGE,
    MINIMAL_RULE,
    CAPSULE_OUTLINE
}

enum class ColumnLayout {
    SINGLE_COLUMN,
    LEFT_SIDEBAR,
    RIGHT_SIDEBAR,
    TWO_COLUMN_BALANCED,
    HEADER_PLUS_TWO_COLUMN
}

enum class PhotoShape {
    CIRCLE,
    SQUARE,
    ROUNDED_SQUARE,
    HEXAGON
}

enum class DividerStyle {
    SOLID_THIN,
    BOLD_ACCENT,
    DOTTED,
    NONE
}

enum class IconStyle {
    FILLED,
    OUTLINED,
    MINIMAL_NONE
}

enum class TextAlignMode {
    START,
    CENTER,
    JUSTIFY
}

enum class PageBorderStyle {
    NONE,
    SUBTLE_FRAME,
    DOUBLE_CLASSIC,
    TOP_ACCENT_BAR
}

enum class PageOverflowMode {
    AUTO_MULTI_PAGE,
    ONE_PAGE_COMPACT,
    MULTI_PAGE_SPACED
}

enum class FontWeightMode {
    REGULAR,
    MEDIUM,
    BOLD_HEADERS
}

@JsonClass(generateAdapter = true)
data class PersonalInfo(
    val fullName: String = "",
    val professionalTitle: String = "",
    val photoPath: String? = null,
    val email: String = "",
    val phone: String = "",
    val country: String = "",
    val city: String = "",
    val address: String = "",
    val postalCode: String = "",
    val nationality: String = "",
    val dateOfBirth: String = "",
    val linkedIn: String = "",
    val website: String = "",
    val portfolio: String = "",
    val socialLinks: String = ""
)

@JsonClass(generateAdapter = true)
data class WorkExperienceItem(
    val id: String = UUID.randomUUID().toString(),
    val jobTitle: String = "",
    val companyName: String = "",
    val location: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val isCurrentlyWorking: Boolean = false,
    val responsibilities: String = "",
    val achievements: String = "",
    val pageBreakBefore: Boolean = false
)

@JsonClass(generateAdapter = true)
data class EducationItem(
    val id: String = UUID.randomUUID().toString(),
    val degree: String = "",
    val institution: String = "",
    val fieldOfStudy: String = "",
    val location: String = "",
    val startDate: String = "",
    val graduationDate: String = "",
    val description: String = "",
    val achievements: String = ""
)

@JsonClass(generateAdapter = true)
data class SkillItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val category: SkillCategory = SkillCategory.TECHNICAL,
    val proficiency: Int = 4, // 1..5
    val showProficiency: Boolean = true
)

@JsonClass(generateAdapter = true)
data class LanguageItem(
    val id: String = UUID.randomUUID().toString(),
    val language: String = "",
    val proficiency: LanguageProficiency = LanguageProficiency.INTERMEDIATE,
    val cefrLevel: CefrLevel = CefrLevel.B1
)

@JsonClass(generateAdapter = true)
data class GenericEntry(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val subtitle: String = "",
    val dateRange: String = "",
    val description: String = ""
)

@JsonClass(generateAdapter = true)
data class AdditionalSectionItem(
    val id: String = UUID.randomUUID().toString(),
    val type: AdditionalSectionType = AdditionalSectionType.PROJECTS,
    val customTitle: String = "",
    val entries: List<GenericEntry> = emptyList(),
    val isVisible: Boolean = true,
    val pageBreakBefore: Boolean = false
)

@JsonClass(generateAdapter = true)
data class SectionConfig(
    val key: String, // "summary", "experience", "education", "skills", "languages", or additional section id
    val customTitle: String? = null,
    val isVisible: Boolean = true,
    val orderIndex: Int = 0,
    val pageBreakBefore: Boolean = false
)

@JsonClass(generateAdapter = true)
data class PhotoAdjustments(
    val rotationDegrees: Float = 0f,
    val brightness: Float = 0f, // -100..100
    val contrast: Float = 1f, // 0.5..1.5
    val backgroundHex: String = "#FFFFFF",
    val removeBackgroundTint: Boolean = false
)

@JsonClass(generateAdapter = true)
data class CvCustomization(
    val primaryColorHex: String = "#0F1E3D",
    val secondaryColorHex: String = "#7C5CFF",
    val backgroundColorHex: String = "#FFFFFF",
    val fontFamilyId: String = "inter",
    val fontSizeScale: Float = 1.0f,
    val fontWeightMode: FontWeightMode = FontWeightMode.BOLD_HEADERS,
    val lineSpacing: Float = 1.35f,
    val paragraphSpacing: Float = 6f,
    val pageMarginPt: Float = 28f,
    val sectionSpacing: Float = 14f,
    val headerDesign: HeaderDesign = HeaderDesign.SPLIT_MODERN,
    val sectionTitleStyle: SectionTitleStyle = SectionTitleStyle.UNDERLINE_ACCENT,
    val columnLayout: ColumnLayout = ColumnLayout.LEFT_SIDEBAR,
    val photoSizeDp: Float = 84f,
    val photoShape: PhotoShape = PhotoShape.CIRCLE,
    val photoAdjustments: PhotoAdjustments = PhotoAdjustments(),
    val iconStyle: IconStyle = IconStyle.FILLED,
    val dividerStyle: DividerStyle = DividerStyle.SOLID_THIN,
    val textAlignMode: TextAlignMode = TextAlignMode.START,
    val pageBorderStyle: PageBorderStyle = PageBorderStyle.NONE,
    val paperSize: PaperSize = PaperSize.A4,
    val showPageNumbers: Boolean = true,
    val pageOverflowMode: PageOverflowMode = PageOverflowMode.AUTO_MULTI_PAGE,
    val showPhoto: Boolean = true
)

@JsonClass(generateAdapter = true)
data class CvDocument(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "Untitled Resume",
    val folderId: String? = null,
    val isFavorite: Boolean = false,
    val isDeleted: Boolean = false,
    val deletedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val resumeLanguage: String = "en",
    val templateId: String = "mod_navy_executive",
    val isSampleExample: Boolean = false,
    val personalInfo: PersonalInfo = PersonalInfo(),
    val summary: String = "",
    val workExperience: List<WorkExperienceItem> = emptyList(),
    val education: List<EducationItem> = emptyList(),
    val skills: List<SkillItem> = emptyList(),
    val languages: List<LanguageItem> = emptyList(),
    val additionalSections: List<AdditionalSectionItem> = emptyList(),
    val sectionConfigs: List<SectionConfig> = defaultSectionConfigs(),
    val customization: CvCustomization = CvCustomization()
) {
    companion object {
        fun defaultSectionConfigs(): List<SectionConfig> = listOf(
            SectionConfig("summary", orderIndex = 0),
            SectionConfig("experience", orderIndex = 1),
            SectionConfig("education", orderIndex = 2),
            SectionConfig("skills", orderIndex = 3),
            SectionConfig("languages", orderIndex = 4)
        )
    }
}
