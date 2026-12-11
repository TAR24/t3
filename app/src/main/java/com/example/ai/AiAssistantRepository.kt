package com.example.ai

import com.example.model.CvDocument

enum class AiActionType(val label: String, val subtitle: String) {
    GENERATE_SUMMARY("Generate Summary", "Draft a tailored professional introduction"),
    IMPROVE_DESCRIPTION("Improve Description", "Polish clarity, impact, and structure"),
    FIX_GRAMMAR("Fix Spelling & Grammar", "Clean up punctuation, tense, and phrasing"),
    REWRITE_EXPERIENCE("Rewrite Experience", "Transform duties into achievement statements"),
    GENERATE_BULLETS("Generate Bullet Points", "Create crisp action-verb bullet points"),
    SUGGEST_SKILLS("Suggest Skills", "Recommend relevant role skills"),
    ENHANCE_VOCABULARY("Upgrade Vocabulary", "Replace weak phrasing with executive verbs"),
    TRANSLATE_CONTENT("Translate Content", "Prepare multilingual EN / FR / AR wording"),
    TAILOR_TO_JOB("Tailor to Job Description", "Align wording to target job requirements"),
    CAREER_OBJECTIVE("Career Objective", "Craft an entry-level or pivot objective"),
    SUGGEST_IMPROVEMENTS("Audit & Suggestions", "Identify gaps and quick wins in your CV"),
    GENERATE_COVER_LETTER("Draft Cover Letter", "Create a matching structured cover letter"),
    ADJUST_TONE("Adjust Tone", "Switch between Executive, Warm, or Concise"),
    SHORTEN_OR_EXPAND("Shorten / Expand", "Condense for 1-page or expand with detail")
}

enum class WritingTone(val label: String) {
    EXECUTIVE("Executive"),
    CONCISE("Concise & Punchy"),
    WARM("Approachable"),
    ACADEMIC("Academic & Formal")
}

data class AiAssistantResponse(
    val title: String,
    val generatedText: String,
    val bulletSuggestions: List<String> = emptyList(),
    val skillSuggestions: List<String> = emptyList(),
    val isOfflineExampleFallback: Boolean,
    val noticeBanner: String
)

interface AiAssistantRepository {
    suspend fun runAssist(
        action: AiActionType,
        cv: CvDocument,
        inputText: String,
        targetJobDescription: String = "",
        targetLanguage: String = "en",
        tone: WritingTone = WritingTone.EXECUTIVE
    ): AiAssistantResponse
}

/**
 * Offline writing examples implementation used when Firebase AI Logic is not enabled.
 * Never invents qualifications, degrees, employment history, or achievements.
 */
class OfflineWritingExamplesAiRepository : AiAssistantRepository {

    companion object {
        const val NOTICE = "Offline Writing Examples Mode • Live generative AI in CVora requires enabling Firebase AI Logic. All examples below are safe, editable starting templates."
    }

    override suspend fun runAssist(
        action: AiActionType,
        cv: CvDocument,
        inputText: String,
        targetJobDescription: String,
        targetLanguage: String,
        tone: WritingTone
    ): AiAssistantResponse {
        val role = cv.personalInfo.professionalTitle.ifBlank { "Professional" }
        val topSkills = cv.skills.take(4).joinToString(", ") { it.name }.ifBlank { "communication, problem-solving, and execution" }
        val latestCompany = cv.workExperience.firstOrNull()?.companyName?.takeIf { it.isNotBlank() }

        return when (action) {
            AiActionType.GENERATE_SUMMARY -> {
                val base = when (tone) {
                    WritingTone.EXECUTIVE -> "Strategic $role with proven experience delivering high-impact outcomes across $topSkills. Known for aligning cross-functional teams, streamlining workflows, and driving measurable business quality."
                    WritingTone.CONCISE -> "$role specializing in $topSkills. Focused on clean execution, reliability, and measurable results."
                    WritingTone.WARM -> "Dedicated and collaborative $role passionate about $topSkills. Brings strong interpersonal clarity and consistent follow-through to every project."
                    WritingTone.ACADEMIC -> "Methodical $role with solid grounding in $topSkills, analytical documentation, and structured research delivery."
                }
                AiAssistantResponse(
                    title = "Editable Summary Example ($role)",
                    generatedText = base,
                    isOfflineExampleFallback = true,
                    noticeBanner = NOTICE
                )
            }
            AiActionType.CAREER_OBJECTIVE -> AiAssistantResponse(
                title = "Career Objective Example",
                generatedText = "Motivated $role seeking to contribute strong foundations in $topSkills to a growth-oriented team while advancing operational excellence and delivering reliable value from day one.",
                isOfflineExampleFallback = true,
                noticeBanner = NOTICE
            )
            AiActionType.FIX_GRAMMAR -> {
                val cleaned = cleanupGrammarLocally(inputText.ifBlank { cv.summary })
                AiAssistantResponse(
                    title = "Grammar & Formatting Cleanup",
                    generatedText = cleaned.ifBlank { "Enter or paste text above to clean spacing, capitalization, and punctuation locally." },
                    isOfflineExampleFallback = true,
                    noticeBanner = NOTICE
                )
            }
            AiActionType.IMPROVE_DESCRIPTION, AiActionType.REWRITE_EXPERIENCE, AiActionType.ENHANCE_VOCABULARY -> {
                val source = inputText.ifBlank {
                    cv.workExperience.firstOrNull()?.responsibilities.orEmpty()
                }
                val upgraded = upgradeActionVerbs(source, role)
                AiAssistantResponse(
                    title = "Action-Oriented Example Rewrite",
                    generatedText = upgraded,
                    bulletSuggestions = listOf(
                        "• Spearheaded core $role deliverables while maintaining high quality standards.",
                        "• Collaborated with cross-functional stakeholders to streamline recurring workflows.",
                        "• Documented repeatable best practices and supported team onboarding."
                    ),
                    isOfflineExampleFallback = true,
                    noticeBanner = NOTICE
                )
            }
            AiActionType.GENERATE_BULLETS -> AiAssistantResponse(
                title = "Sample Role Bullet Points",
                generatedText = "• Delivered core $role responsibilities with consistent accuracy and timeliness.\n• Partnered with team members using $topSkills to resolve bottlenecks.\n• Maintained clear documentation and client-ready quality across deliverables.",
                bulletSuggestions = listOf(
                    "Delivered core $role responsibilities with consistent accuracy and timeliness.",
                    "Partnered with team members using $topSkills to resolve bottlenecks.",
                    "Maintained clear documentation and client-ready quality across deliverables."
                ),
                isOfflineExampleFallback = true,
                noticeBanner = NOTICE
            )
            AiActionType.SUGGEST_SKILLS -> {
                val suggested = suggestSkillsForRole(role, cv.skills.map { it.name })
                AiAssistantResponse(
                    title = "Recommended Skills for $role",
                    generatedText = "Tap any skill below to review or add only the skills you genuinely possess:",
                    skillSuggestions = suggested,
                    isOfflineExampleFallback = true,
                    noticeBanner = NOTICE
                )
            }
            AiActionType.TRANSLATE_CONTENT -> {
                val snippet = inputText.ifBlank { cv.summary.ifBlank { "$role experienced in $topSkills." } }
                val note = when (targetLanguage) {
                    "fr" -> "Modèle en français ($role) : Professionnel(le) qualifié(e) en $topSkills, reconnu(e) pour la rigueur, l'esprit d'équipe et la qualité d'exécution."
                    "ar" -> "نموذج باللغة العربية ($role): مختص(ة) في $topSkills، يتميز بالدقة المهنية، والقدرة على التنسيق الفعال، وتحقيق نتائج موثوقة."
                    "es" -> "Ejemplo en español ($role): Profesional con sólida experiencia en $topSkills, orientado a la calidad y la colaboración."
                    "de" -> "Beispiel auf Deutsch ($role): Engagierte Fachkraft mit Erfahrung in $topSkills, strukturierter Arbeitsweise und hoher Zuverlässigkeit."
                    else -> snippet
                }
                AiAssistantResponse(
                    title = "Multilingual Writing Example (${targetLanguage.uppercase()})",
                    generatedText = note,
                    isOfflineExampleFallback = true,
                    noticeBanner = NOTICE
                )
            }
            AiActionType.TAILOR_TO_JOB -> {
                val jobWords = extractImportantKeywords(targetJobDescription)
                val existingText = (cv.summary + " " + cv.skills.joinToString(" ") { it.name }).lowercase()
                val missing = jobWords.filterNot { it in existingText }.take(8)
                val matched = jobWords.filter { it in existingText }.take(6)
                val guidance = buildString {
                    appendLine("Job Alignment Checklist (Local Keyword Analysis):")
                    if (matched.isNotEmpty()) appendLine("Already present in your CV: ${matched.joinToString(", ")}")
                    if (missing.isNotEmpty()) appendLine("Job terms to consider highlighting (only if true for your background): ${missing.joinToString(", ")}")
                    if (jobWords.isEmpty()) appendLine("Paste a target job description above to compare key requirements against your CV.")
                }
                AiAssistantResponse(
                    title = "Job Tailoring Guidance",
                    generatedText = guidance.trim(),
                    skillSuggestions = missing,
                    isOfflineExampleFallback = true,
                    noticeBanner = NOTICE
                )
            }
            AiActionType.SUGGEST_IMPROVEMENTS -> {
                val tips = buildList {
                    if (cv.summary.length < 60) add("Expand your Professional Summary to 2–3 concise sentences highlighting your core strengths.")
                    if (cv.workExperience.isEmpty()) add("Add your most relevant work, internship, or project experience with clear dates.")
                    if (cv.workExperience.any { it.achievements.isBlank() }) add("Add at least one concrete outcome or improvement under each work experience entry.")
                    if (cv.skills.size < 5) add("List 6–10 relevant technical and soft skills matching your target role.")
                    if (cv.personalInfo.email.isBlank() || cv.personalInfo.phone.isBlank()) add("Verify your email and phone number are complete for recruiter outreach.")
                    if (isEmpty()) add("Your core CV structure looks solid! Consider tailoring your summary to the specific job posting.")
                }
                AiAssistantResponse(
                    title = "CV Improvement Checklist",
                    generatedText = tips.joinToString("\n• ", prefix = "• "),
                    isOfflineExampleFallback = true,
                    noticeBanner = NOTICE
                )
            }
            AiActionType.GENERATE_COVER_LETTER -> {
                val company = targetJobDescription.lineSequence().firstOrNull()?.take(40)?.ifBlank { "your organization" } ?: "your organization"
                val expMention = if (latestCompany != null) "During my tenure at $latestCompany as $role, I honed strengths in $topSkills." else "Through my background as $role, I have developed strong capabilities in $topSkills."
                AiAssistantResponse(
                    title = "Structured Cover Letter Draft",
                    generatedText = "Dear Hiring Manager,\n\nI am writing to express my strong interest in joining $company. $expMention\n\nI value clear communication, dependable execution, and continuous improvement, and I would welcome the opportunity to discuss how my real-world experience aligns with your team's goals.\n\nSincerely,\n${cv.personalInfo.fullName.ifBlank { "Your Name" }}",
                    isOfflineExampleFallback = true,
                    noticeBanner = NOTICE
                )
            }
            AiActionType.ADJUST_TONE -> {
                val base = inputText.ifBlank { cv.summary.ifBlank { "Experienced $role focused on $topSkills." } }
                val toned = when (tone) {
                    WritingTone.EXECUTIVE -> "Executive framing: Strategic $role delivering high-reliability outcomes across $topSkills."
                    WritingTone.CONCISE -> base.split(".").take(2).joinToString(".").trim().let { if (it.endsWith(".")) it else "$it." }
                    WritingTone.WARM -> "Collaborative & people-first: $base"
                    WritingTone.ACADEMIC -> "Formal academic framing: Rigorous $role committed to analytical precision in $topSkills."
                }
                AiAssistantResponse(
                    title = "Tone Example (${tone.label})",
                    generatedText = toned,
                    isOfflineExampleFallback = true,
                    noticeBanner = NOTICE
                )
            }
            AiActionType.SHORTEN_OR_EXPAND -> {
                val src = inputText.ifBlank { cv.summary }
                val out = if (src.length > 140) {
                    src.split(Regex("(?<=[.!?])\\s+")).take(2).joinToString(" ")
                } else {
                    "$src Focused on delivering dependable quality, clear stakeholder communication, and continuous operational improvement.".trim()
                }
                AiAssistantResponse(
                    title = if (src.length > 140) "Shortened Example" else "Expanded Example",
                    generatedText = out,
                    isOfflineExampleFallback = true,
                    noticeBanner = NOTICE
                )
            }
        }
    }

    private fun cleanupGrammarLocally(text: String): String {
        if (text.isBlank()) return ""
        return text.trim()
            .replace(Regex("\\s+"), " ")
            .replace(" ,", ",")
            .replace(" .", ".")
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
            .let { if (it.lastOrNull() in listOf('.', '!', '?')) it else "$it." }
    }

    private fun upgradeActionVerbs(source: String, role: String): String {
        if (source.isBlank()) {
            return "• Coordinated daily $role workflows to ensure timely, high-standard delivery.\n• Partnered with colleagues to improve clarity, documentation, and service reliability."
        }
        return source
            .replace("worked on", "executed", ignoreCase = true)
            .replace("helped with", "supported and streamlined", ignoreCase = true)
            .replace("responsible for", "owned and delivered", ignoreCase = true)
            .replace("did ", "implemented ", ignoreCase = true)
            .replace("made ", "created ", ignoreCase = true)
            .let { cleanupGrammarLocally(it) }
    }

    private fun suggestSkillsForRole(role: String, existing: List<String>): List<String> {
        val lower = role.lowercase()
        val pool = when {
            "dev" in lower || "software" in lower || "engineer" in lower -> listOf("Kotlin", "Git", "REST APIs", "Unit Testing", "CI/CD", "Agile Scrum", "System Design", "SQL")
            "design" in lower || "ux" in lower -> listOf("Figma", "Design Systems", "Wireframing", "Prototyping", "Typography", "User Research", "Adobe Creative Suite")
            "teach" in lower || "educat" in lower -> listOf("Curriculum Planning", "Classroom Management", "Formative Assessment", "Differentiated Instruction", "EdTech Tools")
            "nurse" in lower || "medic" in lower || "doctor" in lower -> listOf("Patient Triage", "Clinical Documentation", "EHR Systems", "Infection Control", "Care Coordination")
            "sales" in lower || "market" in lower -> listOf("CRM (Salesforce)", "Pipeline Management", "Client Negotiation", "Campaign Analytics", "Lead Generation")
            "account" in lower || "finan" in lower -> listOf("IFRS / GAAP", "Financial Reporting", "Excel Modeling", "Reconciliation", "Audit Readiness")
            else -> listOf("Project Coordination", "Stakeholder Communication", "Time Management", "Analytical Thinking", "Process Improvement", "Problem Solving")
        }
        val existingLower = existing.map { it.lowercase() }.toSet()
        return pool.filterNot { it.lowercase() in existingLower }
    }

    private fun extractImportantKeywords(text: String): List<String> {
        val stopWords = setOf("the", "and", "for", "with", "that", "this", "from", "have", "will", "your", "are", "you", "our", "work", "team", "role", "years", "experience", "skills", "ability")
        return Regex("[a-zA-Z0-9+#.-]{3,}")
            .findAll(text.lowercase())
            .map { it.value.trim('.', ',', ':', ';') }
            .filter { it.length >= 3 && it !in stopWords }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key }
            .distinct()
            .take(16)
    }
}
