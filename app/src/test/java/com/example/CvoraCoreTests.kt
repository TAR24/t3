package com.example

import com.example.ai.AiActionType
import com.example.ai.OfflineWritingExamplesAiRepository
import com.example.engine.AtsAnalyzerEngine
import com.example.engine.CvExportEngine
import com.example.engine.CvImportEngine
import com.example.localization.AppLocalization
import com.example.localization.SUPPORTED_LANGUAGES
import com.example.model.*
import com.example.templates.ProfessionExamples
import com.example.templates.TemplateCatalog
import com.example.templates.TemplateCategory
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.nio.file.Files
import java.util.zip.ZipFile

class CvoraCoreTests {

    @Test
    fun `template catalog contains at least 50 unique templates across all categories`() {
        val templates = TemplateCatalog.templates
        assertTrue("Expected at least 50 templates, found ${templates.size}", templates.size >= 50)
        assertEquals(templates.size, templates.map { it.id }.distinct().size)

        TemplateCategory.entries
            .filter { it != TemplateCategory.ALL }
            .forEach { category ->
                val count = templates.count { category in it.categories }
                assertTrue("Category ${category.displayName} has no templates", count > 0)
            }
    }

    @Test
    fun `profession examples provides 20 complete editable sample CVs`() {
        val examples = ProfessionExamples.all
        assertEquals(20, examples.size)
        examples.forEach { ex ->
            val cv = ex.buildSampleCv()
            assertTrue(cv.personalInfo.fullName.isNotBlank())
            assertTrue(cv.summary.isNotBlank())
            assertTrue(cv.skills.isNotEmpty())
            assertTrue(cv.workExperience.isNotEmpty())
            assertTrue(cv.education.isNotEmpty())
        }
    }

    @Test
    fun `empty and hidden sections never appear in render blocks or plain text`() {
        val cv = CvDocument(
            title = "Minimal CV",
            personalInfo = PersonalInfo(fullName = "Jane Doe", email = "jane@example.com"),
            summary = "Focused engineer.",
            workExperience = emptyList(),
            education = emptyList(),
            skills = listOf(SkillItem(name = "Kotlin")),
            languages = emptyList(),
            additionalSections = listOf(
                AdditionalSectionItem(
                    id = "empty_proj",
                    type = AdditionalSectionType.PROJECTS,
                    entries = emptyList()
                )
            ),
            sectionConfigs = listOf(
                SectionConfig("summary", orderIndex = 0, isVisible = true),
                SectionConfig("experience", orderIndex = 1, isVisible = true),
                SectionConfig("skills", orderIndex = 2, isVisible = false),
                SectionConfig("empty_proj", orderIndex = 3, isVisible = true)
            )
        )

        val blocks = CvExportEngine.buildOrderedRenderBlocks(cv)
        assertEquals(listOf("summary"), blocks.map { it.key })

        val plain = CvExportEngine.cvToPlainText(cv)
        assertTrue(plain.contains("Jane Doe"))
        assertTrue(plain.contains("Focused engineer."))
        assertFalse(plain.contains("Experience"))
        assertFalse(plain.contains("Kotlin"))
        assertFalse(plain.contains("Projects"))
    }

    @Test
    fun `docx and html exports succeed for English French and Arabic RTL`() {
        val tmpDir = Files.createTempDirectory("cvora_test").toFile()
        try {
            val sampleCv = ProfessionExamples.all.first().buildSampleCv()
            val docxEn = CvExportEngine.writeCvDocxToFile(sampleCv, tmpDir.resolve("en_resume.docx"))
            assertTrue(docxEn.exists())
            ZipFile(docxEn).use { zip ->
                val docXmlEntry = zip.getEntry("word/document.xml")
                assertNotNull(docXmlEntry)
                val xml = zip.getInputStream(docXmlEntry).bufferedReader().readText()
                assertTrue(xml.contains("Alex Mercer"))
                assertTrue(xml.contains("<w:document"))
                assertFalse(xml.contains("<w:bidi/>"))
            }

            val arabicCv = sampleCv.copy(
                resumeLanguage = "ar",
                personalInfo = sampleCv.personalInfo.copy(
                    fullName = "أحمد المنصور",
                    professionalTitle = "مهندس برمجيات أول"
                ),
                summary = "مهندس برمجيات بخبرة تتجاوز ست سنوات في تطوير تطبيقات الهواتف الذكية."
            )
            val docxAr = CvExportEngine.writeCvDocxToFile(arabicCv, tmpDir.resolve("ar_resume.docx"))
            ZipFile(docxAr).use { zip ->
                val xml = zip.getInputStream(zip.getEntry("word/document.xml")).bufferedReader().readText()
                assertTrue(xml.contains("<w:bidi/>"))
                assertTrue(xml.contains("أحمد المنصور"))
            }

            val htmlAr = CvExportEngine.buildCvHtml(arabicCv)
            assertTrue(htmlAr.contains("dir=\"rtl\""))
            assertTrue(htmlAr.contains("lang=\"ar\""))

            val frenchUi = AppLocalization.getUiStrings("fr")
            val arabicUi = AppLocalization.getUiStrings("ar")
            assertFalse(frenchUi.isRtl)
            assertTrue(arabicUi.isRtl)
            assertEquals(7, SUPPORTED_LANGUAGES.size)
        } finally {
            tmpDir.deleteRecursively()
        }
    }

    @Test
    fun `ats analyzer scores job alignment and import parser detects language and fields`() {
        val devCv = ProfessionExamples.all.first().buildSampleCv()
        val matchedResult = AtsAnalyzerEngine.analyze(
            devCv,
            "Looking for a Senior Android Engineer skilled in Kotlin, Jetpack Compose, Coroutines, and Unit Testing."
        )
        val mismatchedResult = AtsAnalyzerEngine.analyze(
            devCv,
            "Seeking Pastry Chef experienced in sourdough baking, chocolate tempering, and banquet patisserie."
        )
        assertTrue(matchedResult.score > mismatchedResult.score)
        assertTrue(matchedResult.matchedKeywords.isNotEmpty())
        assertTrue(matchedResult.disclaimer.isNotBlank())

        val imported = CvImportEngine.parseTextIntoCv(
            """
            Sophie Laurent
            Product Designer
            sophie.laurent@example.com
            +33 6 12 34 56 78
            Profil
            Designer produit avec 5 ans d'expérience.
            Expérience
            Lead Designer chez Studio Paris
            Compétences
            Figma, Design Systems, Prototyping
            """.trimIndent()
        )
        assertEquals("fr", imported.resumeLanguage)
        assertEquals("Sophie Laurent", imported.personalInfo.fullName)
        assertEquals("sophie.laurent@example.com", imported.personalInfo.email)
        assertTrue(imported.skills.any { it.name.equals("Figma", ignoreCase = true) })
    }

    @Test
    fun `offline writing examples repository marks fallback clearly`() = runBlocking {
        val repo = OfflineWritingExamplesAiRepository()
        val cv = ProfessionExamples.all.first().buildSampleCv()
        val response = repo.runAssist(AiActionType.GENERATE_SUMMARY, cv, "")
        assertTrue(response.isOfflineExampleFallback)
        assertTrue(response.noticeBanner.contains("Firebase AI Logic"))
        assertTrue(response.generatedText.isNotBlank())
    }
}
