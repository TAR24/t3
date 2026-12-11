package com.example.engine

import com.example.model.ColumnLayout
import com.example.model.CvDocument

data class AtsIssue(
    val severity: String, // "Critical", "Warning", "Passed"
    val category: String,
    val title: String,
    val explanation: String,
    val recommendation: String
)

data class AtsAnalysisResult(
    val score: Int,
    val issues: List<AtsIssue>,
    val matchedKeywords: List<String>,
    val missingKeywords: List<String>,
    val wordCount: Int,
    val disclaimer: String = "Estimated ATS compatibility score (0–100) based on structure, readability, and keyword matching. It does not guarantee interview selection or acceptance by employer recruitment systems."
)

object AtsAnalyzerEngine {

    private val strongActionVerbs = setOf(
        "achieved", "architected", "automated", "built", "coordinated", "created",
        "delivered", "designed", "developed", "directed", "drove", "established",
        "executed", "expanded", "improved", "increased", "launched", "led",
        "managed", "mentored", "negotiated", "optimized", "orchestrated", "reduced",
        "resolved", "spearheaded", "streamlined", "trained", "transformed"
    )

    fun analyze(cv: CvDocument, jobDescription: String = ""): AtsAnalysisResult {
        val issues = mutableListOf<AtsIssue>()
        var score = 0

        // 1. Contact Info (max 15 pts)
        val hasEmail = cv.personalInfo.email.contains("@") && cv.personalInfo.email.contains(".")
        val hasPhone = cv.personalInfo.phone.count { it.isDigit() } >= 7
        val hasLocation = cv.personalInfo.city.isNotBlank() || cv.personalInfo.country.isNotBlank()
        var contactPts = 0
        if (cv.personalInfo.fullName.isNotBlank()) contactPts += 4
        if (hasEmail) contactPts += 5 else issues.add(AtsIssue("Critical", "Contact", "Missing or invalid email", "ATS parsers rely on a valid email address to index candidate profiles.", "Add a professional email address in Personal Information."))
        if (hasPhone) contactPts += 4 else issues.add(AtsIssue("Warning", "Contact", "Phone number incomplete", "Recruiters frequently filter or call candidates using parsed phone numbers.", "Include a phone number with area/country code."))
        if (hasLocation) contactPts += 2 else issues.add(AtsIssue("Warning", "Contact", "Location not specified", "Many ATS systems filter applicants by city or country.", "Add your city and country."))
        score += contactPts
        if (contactPts >= 13) {
            issues.add(AtsIssue("Passed", "Contact", "Contact details complete", "Name, email, phone, and location are properly structured.", "Keep contact info outside image headers."))
        }

        // 2. Standard Section Headings & Structure (max 20 pts)
        var structurePts = 0
        if (cv.summary.isNotBlank()) structurePts += 5 else issues.add(AtsIssue("Warning", "Structure", "Missing Professional Summary", "A concise summary helps ATS and recruiters classify your seniority quickly.", "Write a 2–3 sentence summary with core role keywords."))
        if (cv.workExperience.isNotEmpty()) structurePts += 6 else issues.add(AtsIssue("Critical", "Experience", "No Work Experience entries", "Most ATS ranking models heavily weight chronological job history.", "Add work, internship, or relevant project entries."))
        if (cv.education.isNotEmpty()) structurePts += 5 else issues.add(AtsIssue("Warning", "Education", "No Education listed", "Many automated filters check degree or certification credentials.", "Add your highest degree, diploma, or training."))
        if (cv.skills.size >= 4) structurePts += 4 else issues.add(AtsIssue("Warning", "Skills", "Too few skills listed (${cv.skills.size})", "ATS keyword matching indexes explicit skills lists heavily.", "Add 6–12 concrete hard and soft skills."))
        score += structurePts

        // 3. Formatting & Graphics Compatibility (max 15 pts)
        val isSingleCol = cv.customization.columnLayout == ColumnLayout.SINGLE_COLUMN
        val hasPhoto = cv.customization.showPhoto && !cv.personalInfo.photoPath.isNullOrBlank()
        var formatPts = 15
        if (!isSingleCol) {
            formatPts -= 4
            issues.add(AtsIssue("Warning", "Formatting", "Multi-column / sidebar layout detected", "Some older ATS parsers read left-to-right across columns instead of column-by-column.", "For strict corporate ATS portals, consider switching to an ATS-Friendly single-column template."))
        } else {
            issues.add(AtsIssue("Passed", "Formatting", "ATS-clean single-column flow", "Single-column text order ensures reliable top-to-bottom parsing.", "Great choice for automated portals."))
        }
        if (hasPhoto) {
            formatPts -= 2
            issues.add(AtsIssue("Warning", "Graphics", "Profile photo enabled", "Embedded photos are ignored by ATS and discouraged in US/UK/Canada applications unless requested.", "Use a No-Photo template for strict ATS submissions."))
        }
        score += formatPts.coerceAtLeast(0)

        // 4. Content Quality, Action Verbs & Metrics (max 20 pts)
        val plainText = CvExportEngine.cvToPlainText(cv)
        val words = Regex("\\p{L}[\\p{L}\\p{N}+#.-]*").findAll(plainText).map { it.value.lowercase() }.toList()
        val wordCount = words.size
        val hasMetrics = Regex("\\d+%?|\\$\\d+|€\\d+|£\\d+").containsMatchIn(plainText)
        val verbHits = words.count { it in strongActionVerbs }
        var contentPts = 0
        if (wordCount in 180..1100) contentPts += 8 else if (wordCount < 180) {
            contentPts += 3
            issues.add(AtsIssue("Warning", "Length", "Resume is quite short ($wordCount words)", "Short resumes may lack enough context and keyword density.", "Aim for 250–700 words detailing responsibilities and outcomes."))
        } else {
            contentPts += 5
            issues.add(AtsIssue("Warning", "Length", "Resume is long ($wordCount words)", "Overly dense resumes can dilute core role relevance.", "Trim older or redundant bullets to keep impact crisp."))
        }
        if (hasMetrics) contentPts += 6 else issues.add(AtsIssue("Warning", "Impact", "Few measurable metrics detected", "Recruiters and scoring algorithms prioritize quantified outcomes (%, $, time saved).", "Include numbers like 'reduced turnaround by 20%' or 'managed 12 clients'."))
        if (verbHits >= 3) contentPts += 6 else {
            contentPts += 2
            issues.add(AtsIssue("Warning", "Readability", "Limited action verbs used", "Starting bullet points with strong action verbs boosts clarity and readability.", "Use verbs such as Led, Designed, Improved, Delivered, Optimized."))
        }
        score += contentPts

        // 5. Repeated Words & Grammar Checks (max 10 pts)
        val wordFreq = words.filter { it.length > 4 }.groupingBy { it }.eachCount()
        val overused = wordFreq.filter { it.value >= 7 }.keys.take(5)
        var polishPts = 10
        if (overused.isNotEmpty()) {
            polishPts -= 4
            issues.add(AtsIssue("Warning", "Repetition", "Repeated words: ${overused.joinToString(", ")}", "Repeating the same words excessively reduces readability.", "Vary your phrasing with synonyms or concise bullet points."))
        }
        if (plainText.contains("  ") || plainText.contains("..")) {
            polishPts -= 2
            issues.add(AtsIssue("Warning", "Grammar", "Minor spacing or punctuation anomalies", "Double spaces or stray punctuation can make text look unpolished.", "Use the AI Assistant grammar cleanup tool to polish spacing."))
        }
        score += polishPts.coerceAtLeast(0)

        // 6. Job Description Keyword Compatibility (max 20 pts)
        val matched = mutableListOf<String>()
        val missing = mutableListOf<String>()
        if (jobDescription.isNotBlank()) {
            val stop = setOf("the", "and", "for", "with", "that", "this", "from", "have", "will", "your", "are", "you", "our", "work", "team", "role", "ability", "required", "preferred", "including", "experience", "skills", "years")
            val jdKeywords = Regex("[a-zA-Z0-9+#.-]{3,}")
                .findAll(jobDescription.lowercase())
                .map { it.value.trim('.', ',', ':', ';', '(', ')') }
                .filter { it.length >= 3 && it !in stop }
                .groupingBy { it }
                .eachCount()
                .entries
                .sortedByDescending { it.value }
                .map { it.key }
                .distinct()
                .take(20)

            val cvLower = plainText.lowercase()
            jdKeywords.forEach { kw ->
                if (kw in cvLower) matched.add(kw) else missing.add(kw)
            }
            val matchRatio = if (jdKeywords.isEmpty()) 1f else matched.size.toFloat() / jdKeywords.size.toFloat()
            val jdPts = (matchRatio * 20f).toInt().coerceIn(0, 20)
            score += jdPts
            if (missing.isNotEmpty()) {
                issues.add(AtsIssue("Warning", "Job Match", "${matched.size}/${jdKeywords.size} job keywords matched", "Missing terms from the target job posting reduce ATS match ranking.", "Add genuine matching skills or terminology from the job description: ${missing.take(6).joinToString(", ")}."))
            } else if (jdKeywords.isNotEmpty()) {
                issues.add(AtsIssue("Passed", "Job Match", "Strong job description alignment", "All top keywords from the job description appear in your CV.", "Review wording naturally before submitting."))
            }
        } else {
            // Baseline keyword completeness if no JD pasted
            score += if (cv.skills.size >= 6 && cv.workExperience.isNotEmpty()) 16 else 10
            issues.add(AtsIssue("Warning", "Job Match", "No target job description provided", "Comparing against a real job post gives a much more accurate keyword match.", "Paste a job description above to analyze specific role alignment."))
        }

        return AtsAnalysisResult(
            score = score.coerceIn(0, 100),
            issues = issues,
            matchedKeywords = matched,
            missingKeywords = missing,
            wordCount = wordCount
        )
    }
}
