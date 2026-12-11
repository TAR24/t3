package com.example.localization

import androidx.compose.runtime.staticCompositionLocalOf

data class AppLanguageOption(
    val code: String,
    val nativeName: String,
    val englishName: String,
    val isRtl: Boolean
)

val SUPPORTED_LANGUAGES = listOf(
    AppLanguageOption("en", "English", "English", false),
    AppLanguageOption("fr", "Français", "French", false),
    AppLanguageOption("ar", "العربية", "Arabic", true),
    AppLanguageOption("es", "Español", "Spanish", false),
    AppLanguageOption("de", "Deutsch", "German", false),
    AppLanguageOption("it", "Italiano", "Italian", false),
    AppLanguageOption("pt", "Português", "Portuguese", false)
)

data class UiStrings(
    val langCode: String,
    val isRtl: Boolean,
    val navHome: String,
    val navTemplates: String,
    val navCreate: String,
    val navDocuments: String,
    val navSettings: String,
    val welcomeTitle: String,
    val welcomeSubtitle: String,
    val createNewCv: String,
    val myResumes: String,
    val proTemplates: String,
    val coverLetterBuilder: String,
    val importExistingCv: String,
    val atsChecker: String,
    val aiAssistant: String,
    val careerTools: String,
    val recentDocuments: String,
    val careerTips: String,
    val settings: String,
    val searchTemplates: String,
    val searchDocuments: String,
    val exportDownload: String,
    val liveEditor: String,
    val customize: String,
    val save: String,
    val preview: String,
    val offlineNotice: String
)

object AppLocalization {
    fun isRtl(langCode: String): Boolean = langCode == "ar"

    fun getUiStrings(langCode: String): UiStrings = when (langCode) {
        "fr" -> UiStrings(
            langCode = "fr", isRtl = false,
            navHome = "Accueil", navTemplates = "Modèles", navCreate = "Créer",
            navDocuments = "Documents", navSettings = "Paramètres",
            welcomeTitle = "Créez votre CV d'exception",
            welcomeSubtitle = "Des modèles ATS élégants, rapides et prêts à l'export.",
            createNewCv = "Créer un nouveau CV", myResumes = "Mes CV",
            proTemplates = "Modèles Pro", coverLetterBuilder = "Lettre de motivation",
            importExistingCv = "Importer un CV", atsChecker = "Analyseur ATS",
            aiAssistant = "Assistant IA", careerTools = "Outils Carrière",
            recentDocuments = "Modifiés récemment", careerTips = "Conseils Carrière",
            settings = "Paramètres", searchTemplates = "Rechercher parmi 54 modèles...",
            searchDocuments = "Rechercher mes documents...", exportDownload = "Exporter",
            liveEditor = "Éditeur en direct", customize = "Personnaliser",
            save = "Enregistrer", preview = "Aperçu",
            offlineNotice = "Mode hors ligne • Exemples rédactionnels disponibles sans connexion"
        )
        "ar" -> UiStrings(
            langCode = "ar", isRtl = true,
            navHome = "الرئيسية", navTemplates = "القوالب", navCreate = "إنشاء",
            navDocuments = "مستنداتي", navSettings = "الإعدادات",
            welcomeTitle = "أنشئ سيرتك الذاتية باحترافية",
            welcomeSubtitle = "قوالب متوافقة مع ATS وتصدير فوري بدون علامة مائية.",
            createNewCv = "إنشاء سيرة ذاتية جديدة", myResumes = "سيرتي الذاتية",
            proTemplates = "القوالب الاحترافية", coverLetterBuilder = "خطاب التغطية",
            importExistingCv = "استيراد سيرة ذاتية", atsChecker = "فحص ATS",
            aiAssistant = "مساعد الذكاء الاصطناعي", careerTools = "أدوات المسار المهني",
            recentDocuments = "المعدلة مؤخراً", careerTips = "نصائح مهنية",
            settings = "الإعدادات", searchTemplates = "ابحث بين 54 قالباً احترافياً...",
            searchDocuments = "ابحث في مستنداتك...", exportDownload = "تصدير وتحميل",
            liveEditor = "المحرر المباشر", customize = "تخصيص",
            save = "حفظ", preview = "معاينة",
            offlineNotice = "يعمل دون اتصال • جميع البيانات محفوظة بأمان على جهازك"
        )
        "es" -> UiStrings(
            langCode = "es", isRtl = false,
            navHome = "Inicio", navTemplates = "Plantillas", navCreate = "Crear",
            navDocuments = "Documentos", navSettings = "Ajustes",
            welcomeTitle = "Crea tu currículum profesional",
            welcomeSubtitle = "Diseños compatibles con ATS y exportación sin marcas de agua.",
            createNewCv = "Crear nuevo CV", myResumes = "Mis currículums",
            proTemplates = "Plantillas Pro", coverLetterBuilder = "Carta de presentación",
            importExistingCv = "Importar CV", atsChecker = "Analizador ATS",
            aiAssistant = "Asistente IA", careerTools = "Herramientas",
            recentDocuments = "Editados recientemente", careerTips = "Consejos",
            settings = "Ajustes", searchTemplates = "Buscar entre 54 plantillas...",
            searchDocuments = "Buscar documentos...", exportDownload = "Exportar",
            liveEditor = "Editor en vivo", customize = "Personalizar",
            save = "Guardar", preview = "Vista previa",
            offlineNotice = "Modo sin conexión • Tus documentos se guardan localmente"
        )
        "de" -> UiStrings(
            langCode = "de", isRtl = false,
            navHome = "Start", navTemplates = "Vorlagen", navCreate = "Erstellen",
            navDocuments = "Dokumente", navSettings = "Einstellungen",
            welcomeTitle = "Erstellen Sie Ihren Top-Lebenslauf",
            welcomeSubtitle = "ATS-optimierte Designs und direkter PDF- & Word-Export.",
            createNewCv = "Neuen Lebenslauf erstellen", myResumes = "Meine Lebensläufe",
            proTemplates = "Pro-Vorlagen", coverLetterBuilder = "Anschreiben",
            importExistingCv = "CV importieren", atsChecker = "ATS-Prüfer",
            aiAssistant = "KI-Assistent", careerTools = "Karriere-Tools",
            recentDocuments = "Zuletzt bearbeitet", careerTips = "Karrieretipps",
            settings = "Einstellungen", searchTemplates = "54 Vorlagen durchsuchen...",
            searchDocuments = "Dokumente durchsuchen...", exportDownload = "Exportieren",
            liveEditor = "Live-Editor", customize = "Anpassen",
            save = "Speichern", preview = "Vorschau",
            offlineNotice = "Offline-Modus • Alle Daten werden lokal gespeichert"
        )
        "it" -> UiStrings(
            langCode = "it", isRtl = false,
            navHome = "Home", navTemplates = "Modelli", navCreate = "Crea",
            navDocuments = "Documenti", navSettings = "Impostazioni",
            welcomeTitle = "Crea il tuo CV professionale",
            welcomeSubtitle = "Modelli compatibili ATS ed esportazione ad alta risoluzione.",
            createNewCv = "Crea nuovo CV", myResumes = "I miei CV",
            proTemplates = "Modelli Pro", coverLetterBuilder = "Lettera di presentazione",
            importExistingCv = "Importa CV", atsChecker = "Controllo ATS",
            aiAssistant = "Assistente IA", careerTools = "Strumenti Carriera",
            recentDocuments = "Modificati di recente", careerTips = "Consigli",
            settings = "Impostazioni", searchTemplates = "Cerca tra 54 modelli...",
            searchDocuments = "Cerca documenti...", exportDownload = "Esporta",
            liveEditor = "Editor live", customize = "Personalizza",
            save = "Salva", preview = "Anteprima",
            offlineNotice = "Modalità offline • Tutti i file restano sul dispositivo"
        )
        "pt" -> UiStrings(
            langCode = "pt", isRtl = false,
            navHome = "Início", navTemplates = "Modelos", navCreate = "Criar",
            navDocuments = "Documentos", navSettings = "Definições",
            welcomeTitle = "Crie o seu currículo profissional",
            welcomeSubtitle = "Modelos otimizados para ATS e exportação sem marca d'água.",
            createNewCv = "Criar novo CV", myResumes = "Meus Currículos",
            proTemplates = "Modelos Pro", coverLetterBuilder = "Carta de apresentação",
            importExistingCv = "Importar CV", atsChecker = "Analisador ATS",
            aiAssistant = "Assistente IA", careerTools = "Ferramentas",
            recentDocuments = "Editados recentemente", careerTips = "Dicas de Carreira",
            settings = "Definições", searchTemplates = "Pesquisar 54 modelos...",
            searchDocuments = "Pesquisar documentos...", exportDownload = "Exportar",
            liveEditor = "Editor em tempo real", customize = "Personalizar",
            save = "Guardar", preview = "Pré-visualizar",
            offlineNotice = "Modo offline • Todos os dados salvos localmente"
        )
        else -> UiStrings(
            langCode = "en", isRtl = false,
            navHome = "Home", navTemplates = "Templates", navCreate = "Create",
            navDocuments = "Documents", navSettings = "Settings",
            welcomeTitle = "Craft Your Standout Career Story",
            welcomeSubtitle = "54 ATS-ready designs, live editor & crisp PDF/DOCX export.",
            createNewCv = "Create New CV", myResumes = "My Resumes",
            proTemplates = "Templates", coverLetterBuilder = "Cover Letter",
            importExistingCv = "Import CV", atsChecker = "ATS Checker",
            aiAssistant = "AI Assistant", careerTools = "Career Tools",
            recentDocuments = "Recently Edited", careerTips = "Career Tips",
            settings = "Settings", searchTemplates = "Search 54 curated templates...",
            searchDocuments = "Search resumes & cover letters...", exportDownload = "Export",
            liveEditor = "Live Editor", customize = "Customize",
            save = "Save", preview = "Preview",
            offlineNotice = "Offline-first • Unlimited local storage & watermark-free export"
        )
    }

    fun sectionTitle(key: String, resumeLang: String, customTitle: String? = null): String {
        if (!customTitle.isNullOrBlank()) return customTitle
        return when (resumeLang) {
            "fr" -> when (key) {
                "summary" -> "PROFIL PROFESSIONNEL"
                "experience" -> "EXPÉRIENCE PROFESSIONNELLE"
                "education" -> "FORMATION"
                "skills" -> "COMPÉTENCES"
                "languages" -> "LANGUES"
                "contact" -> "CONTACT"
                "CERTIFICATIONS" -> "CERTIFICATIONS"
                "TRAINING_COURSES" -> "FORMATIONS COMPLÉMENTAIRES"
                "INTERNSHIPS" -> "STAGES"
                "PROJECTS" -> "PROJETS"
                "PUBLICATIONS" -> "PUBLICATIONS"
                "AWARDS" -> "DISTINCTIONS"
                "ACHIEVEMENTS" -> "RÉALISATIONS"
                "VOLUNTEER" -> "BÉNÉVOLAT"
                "HOBBIES" -> "CENTRES D'INTÉRÊT"
                "REFERENCES" -> "RÉFÉRENCES"
                "DRIVING_LICENSE" -> "PERMIS DE CONDUIRE"
                "MEMBERSHIPS" -> "AFFILIATIONS"
                else -> key
            }
            "ar" -> when (key) {
                "summary" -> "الملخص المهني"
                "experience" -> "الخبرة العملية"
                "education" -> "التعليم والمؤهلات"
                "skills" -> "المهارات"
                "languages" -> "اللغات"
                "contact" -> "بيانات التواصل"
                "CERTIFICATIONS" -> "الشهادات المهنية"
                "TRAINING_COURSES" -> "الدورات التدريبية"
                "INTERNSHIPS" -> "التدريب العملي"
                "PROJECTS" -> "المشاريع"
                "PUBLICATIONS" -> "الأبحاث والمنشورات"
                "AWARDS" -> "الجوائز والتكريمات"
                "ACHIEVEMENTS" -> "الإنجازات"
                "VOLUNTEER" -> "العمل التطوعي"
                "HOBBIES" -> "الهوايات والاهتمامات"
                "REFERENCES" -> "المعرفون"
                "DRIVING_LICENSE" -> "رخصة القيادة"
                "MEMBERSHIPS" -> "العضويات المهنية"
                else -> key
            }
            "es" -> when (key) {
                "summary" -> "PERFIL PROFESIONAL"
                "experience" -> "EXPERIENCIA LABORAL"
                "education" -> "EDUCACIÓN"
                "skills" -> "HABILIDADES"
                "languages" -> "IDIOMAS"
                "contact" -> "CONTACTO"
                "CERTIFICATIONS" -> "CERTIFICACIONES"
                "PROJECTS" -> "PROYECTOS"
                "HOBBIES" -> "INTERESES"
                "REFERENCES" -> "REFERENCIAS"
                else -> key.replace("_", " ")
            }
            "de" -> when (key) {
                "summary" -> "BERUFSPROFIL"
                "experience" -> "BERUFSERFAHRUNG"
                "education" -> "AUSBILDUNG"
                "skills" -> "KENNTNISSE & FÄHIGKEITEN"
                "languages" -> "SPRACHEN"
                "contact" -> "KONTAKT"
                "CERTIFICATIONS" -> "ZERTIFIKATE"
                "PROJECTS" -> "PROJEKTE"
                "HOBBIES" -> "INTERESSEN"
                "REFERENCES" -> "REFERENZEN"
                else -> key.replace("_", " ")
            }
            "it" -> when (key) {
                "summary" -> "PROFILO PROFESSIONALE"
                "experience" -> "ESPERIENZA LAVORATIVA"
                "education" -> "ISTRUZIONE"
                "skills" -> "COMPETENZE"
                "languages" -> "LINGUE"
                "contact" -> "CONTATTI"
                "CERTIFICATIONS" -> "CERTIFICAZIONI"
                "PROJECTS" -> "PROGETTI"
                "HOBBIES" -> "INTERESSI"
                "REFERENCES" -> "REFERENZE"
                else -> key.replace("_", " ")
            }
            "pt" -> when (key) {
                "summary" -> "RESUMO PROFISSIONAL"
                "experience" -> "EXPERIÊNCIA PROFISSIONAL"
                "education" -> "FORMAÇÃO ACADÉMICA"
                "skills" -> "COMPETÊNCIAS"
                "languages" -> "IDIOMAS"
                "contact" -> "CONTACTO"
                "CERTIFICATIONS" -> "CERTIFICAÇÕES"
                "PROJECTS" -> "PROJETOS"
                "HOBBIES" -> "INTERESSES"
                "REFERENCES" -> "REFERÊNCIAS"
                else -> key.replace("_", " ")
            }
            else -> when (key) {
                "summary" -> "PROFESSIONAL SUMMARY"
                "experience" -> "WORK EXPERIENCE"
                "education" -> "EDUCATION"
                "skills" -> "SKILLS"
                "languages" -> "LANGUAGES"
                "contact" -> "CONTACT"
                else -> key.replace("_", " ")
            }
        }
    }
}

val LocalAppStrings = staticCompositionLocalOf { AppLocalization.getUiStrings("en") }
