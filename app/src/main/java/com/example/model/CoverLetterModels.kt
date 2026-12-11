package com.example.model

import com.squareup.moshi.JsonClass
import java.util.UUID

enum class CoverLetterTemplateStyle(val id: String, val displayName: String, val description: String) {
    EXECUTIVE_NAVY("cl_executive_navy", "Executive Navy", "Bold navy header matching executive CVs"),
    MINIMAL_EDITORIAL("cl_minimal_editorial", "Minimal Editorial", "Clean serif masthead with crisp whitespace"),
    MODERN_ACCENT("cl_modern_accent", "Modern Violet Accent", "Left accent stripe with modern sans typography"),
    CLASSIC_FORMAL("cl_classic_formal", "Classic Formal", "Traditional business letter layout with thin rules"),
    CREATIVE_SIDEBAR("cl_creative_sidebar", "Creative Ribbon", "Split tone header with bold contact pills"),
    TECH_MONO("cl_tech_mono", "Tech Precision", "Structured developer cover letter with clean badges")
}

@JsonClass(generateAdapter = true)
data class CoverLetterDocument(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "Untitled Cover Letter",
    val linkedCvId: String? = null,
    val templateStyle: CoverLetterTemplateStyle = CoverLetterTemplateStyle.EXECUTIVE_NAVY,
    val folderId: String? = null,
    val isFavorite: Boolean = false,
    val isDeleted: Boolean = false,
    val deletedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val language: String = "en",
    val applicantName: String = "",
    val applicantTitle: String = "",
    val applicantEmail: String = "",
    val applicantPhone: String = "",
    val applicantAddress: String = "",
    val companyName: String = "",
    val companyAddress: String = "",
    val hiringManagerName: String = "",
    val jobTitle: String = "",
    val dateText: String = "",
    val openingParagraph: String = "",
    val experienceParagraph: String = "",
    val motivationParagraph: String = "",
    val skillsParagraph: String = "",
    val closingParagraph: String = "",
    val signatureName: String = "",
    val primaryColorHex: String = "#0F1E3D",
    val secondaryColorHex: String = "#7C5CFF",
    val fontFamilyId: String = "inter",
    val paperSize: PaperSize = PaperSize.A4
)
