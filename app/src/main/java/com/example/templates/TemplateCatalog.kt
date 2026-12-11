package com.example.templates

import com.example.model.*

enum class TemplateCategory(val displayName: String) {
    ALL("All (54)"),
    MODERN("Modern"),
    CLASSIC("Classic"),
    MINIMALIST("Minimalist"),
    PROFESSIONAL("Professional"),
    EXECUTIVE("Executive"),
    CREATIVE("Creative"),
    ELEGANT("Elegant"),
    ACADEMIC("Academic"),
    STUDENT("Student"),
    FRESH_GRADUATE("Fresh Graduate"),
    EUROPASS("Europass-Style"),
    ATS_FRIENDLY("ATS-Friendly"),
    INTERNATIONAL("International"),
    PHOTO_RESUME("Photo Resume"),
    NO_PHOTO_RESUME("No-Photo Resume"),
    ONE_PAGE("One-Page"),
    MULTI_PAGE("Multi-Page")
}

data class CvTemplate(
    val id: String,
    val name: String,
    val subtitle: String,
    val categories: Set<TemplateCategory>,
    val isPremium: Boolean = false,
    val customization: CvCustomization
)

object TemplateCatalog {
    val templates: List<CvTemplate> = listOf(
        // 1-12: Inspired by the curated showcase designs + distinct editorial layouts
        CvTemplate(
            id = "mod_navy_sidebar",
            name = "Bertrand Navy",
            subtitle = "Deep navy sidebar with crisp circular avatar",
            categories = setOf(TemplateCategory.MODERN, TemplateCategory.PROFESSIONAL, TemplateCategory.PHOTO_RESUME, TemplateCategory.ONE_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#163560", secondaryColorHex = "#3B82F6", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "plus_jakarta_sans", headerDesign = HeaderDesign.SIDEBAR_TOP_LEFT,
                sectionTitleStyle = SectionTitleStyle.UNDERLINE_ACCENT, columnLayout = ColumnLayout.LEFT_SIDEBAR,
                photoShape = PhotoShape.CIRCLE, dividerStyle = DividerStyle.SOLID_THIN, showPhoto = true
            )
        ),
        CvTemplate(
            id = "cre_teal_hexagon",
            name = "White Geometric",
            subtitle = "Diagonal teal header & hexagonal center portrait",
            categories = setOf(TemplateCategory.CREATIVE, TemplateCategory.MODERN, TemplateCategory.PHOTO_RESUME, TemplateCategory.ONE_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#1F2937", secondaryColorHex = "#0D9488", backgroundColorHex = "#F9FAFB",
                fontFamilyId = "montserrat", headerDesign = HeaderDesign.DIAGONAL_ACCENT,
                sectionTitleStyle = SectionTitleStyle.ICON_BADGE, columnLayout = ColumnLayout.HEADER_PLUS_TWO_COLUMN,
                photoShape = PhotoShape.HEXAGON, dividerStyle = DividerStyle.BOLD_ACCENT, showPhoto = true
            )
        ),
        CvTemplate(
            id = "ele_blush_atelier",
            name = "Wilson Atelier",
            subtitle = "Soft blush sidebar with editorial serif masthead",
            categories = setOf(TemplateCategory.ELEGANT, TemplateCategory.CREATIVE, TemplateCategory.PHOTO_RESUME, TemplateCategory.ONE_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#EAD6D4", secondaryColorHex = "#8B5E5B", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "playfair_display", headerDesign = HeaderDesign.SPLIT_MODERN,
                sectionTitleStyle = SectionTitleStyle.FILLED_PILL, columnLayout = ColumnLayout.LEFT_SIDEBAR,
                photoShape = PhotoShape.SQUARE, dividerStyle = DividerStyle.SOLID_THIN, showPhoto = true
            )
        ),
        CvTemplate(
            id = "grad_gold_curve",
            name = "Maxwell Gold",
            subtitle = "Charcoal curved sidebar with amber gold pills",
            categories = setOf(TemplateCategory.FRESH_GRADUATE, TemplateCategory.CREATIVE, TemplateCategory.PHOTO_RESUME, TemplateCategory.ONE_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#18181B", secondaryColorHex = "#C28B2A", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "plus_jakarta_sans", headerDesign = HeaderDesign.SIDEBAR_TOP_LEFT,
                sectionTitleStyle = SectionTitleStyle.FILLED_PILL, columnLayout = ColumnLayout.LEFT_SIDEBAR,
                photoShape = PhotoShape.CIRCLE, dividerStyle = DividerStyle.BOLD_ACCENT, showPhoto = true
            )
        ),
        CvTemplate(
            id = "pro_espresso_timeline",
            name = "Collins Timeline",
            subtitle = "Espresso sidebar with vertical career timeline",
            categories = setOf(TemplateCategory.PROFESSIONAL, TemplateCategory.MODERN, TemplateCategory.PHOTO_RESUME, TemplateCategory.MULTI_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#3E2723", secondaryColorHex = "#6D4C41", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "lato", headerDesign = HeaderDesign.SPLIT_MODERN,
                sectionTitleStyle = SectionTitleStyle.ICON_BADGE, columnLayout = ColumnLayout.LEFT_SIDEBAR,
                photoShape = PhotoShape.CIRCLE, dividerStyle = DividerStyle.SOLID_THIN, showPhoto = true
            )
        ),
        CvTemplate(
            id = "cre_forest_amber",
            name = "Turner Emerald",
            subtitle = "Forest green column with warm gradient headers",
            categories = setOf(TemplateCategory.CREATIVE, TemplateCategory.MODERN, TemplateCategory.PHOTO_RESUME, TemplateCategory.ONE_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#064E3B", secondaryColorHex = "#F59E0B", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "montserrat", headerDesign = HeaderDesign.SIDEBAR_TOP_LEFT,
                sectionTitleStyle = SectionTitleStyle.FILLED_PILL, columnLayout = ColumnLayout.LEFT_SIDEBAR,
                photoShape = PhotoShape.CIRCLE, dividerStyle = DividerStyle.NONE, showPhoto = true
            )
        ),
        CvTemplate(
            id = "exec_teal_ribbon",
            name = "Tibbetts Ribbon",
            subtitle = "Executive teal banner with brushed gold accent",
            categories = setOf(TemplateCategory.EXECUTIVE, TemplateCategory.PROFESSIONAL, TemplateCategory.PHOTO_RESUME, TemplateCategory.MULTI_PAGE),
            isPremium = true,
            customization = CvCustomization(
                primaryColorHex = "#134E4A", secondaryColorHex = "#B5945B", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "lato", headerDesign = HeaderDesign.RIBBON_EXECUTIVE,
                sectionTitleStyle = SectionTitleStyle.CAPSULE_OUTLINE, columnLayout = ColumnLayout.LEFT_SIDEBAR,
                photoShape = PhotoShape.CIRCLE, dividerStyle = DividerStyle.BOLD_ACCENT, showPhoto = true
            )
        ),
        CvTemplate(
            id = "exec_midnight_serif",
            name = "Wayne Executive",
            subtitle = "Midnight slate sidebar with classic serif headers",
            categories = setOf(TemplateCategory.EXECUTIVE, TemplateCategory.CLASSIC, TemplateCategory.PHOTO_RESUME, TemplateCategory.MULTI_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#162A3E", secondaryColorHex = "#475569", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "merriweather", headerDesign = HeaderDesign.SIDEBAR_TOP_LEFT,
                sectionTitleStyle = SectionTitleStyle.FILLED_PILL, columnLayout = ColumnLayout.LEFT_SIDEBAR,
                photoShape = PhotoShape.CIRCLE, dividerStyle = DividerStyle.SOLID_THIN, showPhoto = true
            )
        ),
        CvTemplate(
            id = "pro_sanchez_slate",
            name = "Sanchez Corporate",
            subtitle = "Charcoal top banner, soft stone rail & timeline",
            categories = setOf(TemplateCategory.PROFESSIONAL, TemplateCategory.MODERN, TemplateCategory.PHOTO_RESUME, TemplateCategory.ONE_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#27303F", secondaryColorHex = "#64748B", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "inter", headerDesign = HeaderDesign.FULL_BANNER_DARK,
                sectionTitleStyle = SectionTitleStyle.UNDERLINE_ACCENT, columnLayout = ColumnLayout.LEFT_SIDEBAR,
                photoShape = PhotoShape.CIRCLE, dividerStyle = DividerStyle.SOLID_THIN, showPhoto = true
            )
        ),
        CvTemplate(
            id = "cre_baxter_amber",
            name = "Baxter Studio",
            subtitle = "High-contrast charcoal & amber geometric frame",
            categories = setOf(TemplateCategory.CREATIVE, TemplateCategory.MODERN, TemplateCategory.PHOTO_RESUME, TemplateCategory.ONE_PAGE),
            isPremium = true,
            customization = CvCustomization(
                primaryColorHex = "#262626", secondaryColorHex = "#F59E0B", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "montserrat", headerDesign = HeaderDesign.DIAGONAL_ACCENT,
                sectionTitleStyle = SectionTitleStyle.LEFT_BORDER_BAR, columnLayout = ColumnLayout.LEFT_SIDEBAR,
                photoShape = PhotoShape.ROUNDED_SQUARE, dividerStyle = DividerStyle.DOTTED, showPhoto = true
            )
        ),
        CvTemplate(
            id = "ats_simmons_clean",
            name = "Simmons Clean",
            subtitle = "Crisp charcoal rail & structured bullet history",
            categories = setOf(TemplateCategory.ATS_FRIENDLY, TemplateCategory.PROFESSIONAL, TemplateCategory.PHOTO_RESUME, TemplateCategory.MULTI_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#333333", secondaryColorHex = "#4B5563", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "roboto", headerDesign = HeaderDesign.SIDEBAR_TOP_LEFT,
                sectionTitleStyle = SectionTitleStyle.MINIMAL_RULE, columnLayout = ColumnLayout.LEFT_SIDEBAR,
                photoShape = PhotoShape.CIRCLE, dividerStyle = DividerStyle.SOLID_THIN, showPhoto = true
            )
        ),
        CvTemplate(
            id = "ele_ivory_terracotta",
            name = "Hailward Ivory",
            subtitle = "Warm ivory paper with refined terracotta typography",
            categories = setOf(TemplateCategory.ELEGANT, TemplateCategory.CLASSIC, TemplateCategory.PHOTO_RESUME, TemplateCategory.ONE_PAGE),
            isPremium = true,
            customization = CvCustomization(
                primaryColorHex = "#C27D56", secondaryColorHex = "#1E293B", backgroundColorHex = "#FAF7F2",
                fontFamilyId = "playfair_display", headerDesign = HeaderDesign.SPLIT_MODERN,
                sectionTitleStyle = SectionTitleStyle.MINIMAL_RULE, columnLayout = ColumnLayout.LEFT_SIDEBAR,
                photoShape = PhotoShape.SQUARE, dividerStyle = DividerStyle.SOLID_THIN, showPhoto = true
            )
        ),

        // 13-22: ATS-Friendly & No-Photo Resumes
        CvTemplate(
            id = "ats_harvard_classic",
            name = "Harvard Standard",
            subtitle = "Pure single-column ATS gold standard",
            categories = setOf(TemplateCategory.ATS_FRIENDLY, TemplateCategory.CLASSIC, TemplateCategory.NO_PHOTO_RESUME, TemplateCategory.ACADEMIC, TemplateCategory.ONE_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#111827", secondaryColorHex = "#374151", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "merriweather", headerDesign = HeaderDesign.CLASSIC_CENTERED,
                sectionTitleStyle = SectionTitleStyle.UNDERLINE_ACCENT, columnLayout = ColumnLayout.SINGLE_COLUMN,
                dividerStyle = DividerStyle.SOLID_THIN, showPhoto = false, textAlignMode = TextAlignMode.START
            )
        ),
        CvTemplate(
            id = "ats_silicon_valley",
            name = "Silicon Valley Minimal",
            subtitle = "High-density single-column tech ATS layout",
            categories = setOf(TemplateCategory.ATS_FRIENDLY, TemplateCategory.MINIMALIST, TemplateCategory.NO_PHOTO_RESUME, TemplateCategory.ONE_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#0F1E3D", secondaryColorHex = "#7C5CFF", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "inter", headerDesign = HeaderDesign.MINIMAL_UNDERLINE,
                sectionTitleStyle = SectionTitleStyle.UPPERCASE_TRACKED, columnLayout = ColumnLayout.SINGLE_COLUMN,
                dividerStyle = DividerStyle.SOLID_THIN, showPhoto = false
            )
        ),
        CvTemplate(
            id = "ats_wallstreet_finance",
            name = "Wall Street Ledger",
            subtitle = "Conservative single-column finance & consulting CV",
            categories = setOf(TemplateCategory.ATS_FRIENDLY, TemplateCategory.EXECUTIVE, TemplateCategory.NO_PHOTO_RESUME, TemplateCategory.ONE_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#0F172A", secondaryColorHex = "#1E40AF", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "roboto", headerDesign = HeaderDesign.CLASSIC_CENTERED,
                sectionTitleStyle = SectionTitleStyle.MINIMAL_RULE, columnLayout = ColumnLayout.SINGLE_COLUMN,
                dividerStyle = DividerStyle.BOLD_ACCENT, showPhoto = false
            )
        ),
        CvTemplate(
            id = "ats_swiss_precision",
            name = "Zurich Grid",
            subtitle = "Swiss typographic hierarchy, zero clutter",
            categories = setOf(TemplateCategory.ATS_FRIENDLY, TemplateCategory.MINIMALIST, TemplateCategory.NO_PHOTO_RESUME, TemplateCategory.INTERNATIONAL),
            customization = CvCustomization(
                primaryColorHex = "#18181B", secondaryColorHex = "#DC2626", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "plus_jakarta_sans", headerDesign = HeaderDesign.MINIMAL_UNDERLINE,
                sectionTitleStyle = SectionTitleStyle.LEFT_BORDER_BAR, columnLayout = ColumnLayout.SINGLE_COLUMN,
                dividerStyle = DividerStyle.NONE, showPhoto = false
            )
        ),
        CvTemplate(
            id = "ats_oxford_fellow",
            name = "Oxford Scholar",
            subtitle = "Academic & research multi-page CV without photo",
            categories = setOf(TemplateCategory.ACADEMIC, TemplateCategory.ATS_FRIENDLY, TemplateCategory.NO_PHOTO_RESUME, TemplateCategory.MULTI_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#1E293B", secondaryColorHex = "#7C3AED", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "merriweather", headerDesign = HeaderDesign.CLASSIC_CENTERED,
                sectionTitleStyle = SectionTitleStyle.UNDERLINE_ACCENT, columnLayout = ColumnLayout.SINGLE_COLUMN,
                pageOverflowMode = PageOverflowMode.MULTI_PAGE_SPACED, showPhoto = false
            )
        ),
        CvTemplate(
            id = "ats_tech_mono",
            name = "Kernel Developer",
            subtitle = "Monospace accents built for software engineers",
            categories = setOf(TemplateCategory.MODERN, TemplateCategory.ATS_FRIENDLY, TemplateCategory.NO_PHOTO_RESUME, TemplateCategory.ONE_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#0F1E3D", secondaryColorHex = "#0EA5E9", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "jetbrains_mono", headerDesign = HeaderDesign.SPLIT_MODERN,
                sectionTitleStyle = SectionTitleStyle.LEFT_BORDER_BAR, columnLayout = ColumnLayout.SINGLE_COLUMN,
                dividerStyle = DividerStyle.DOTTED, showPhoto = false
            )
        ),
        CvTemplate(
            id = "min_pure_air",
            name = "Nordic Air",
            subtitle = "Generous margins and effortless visual calm",
            categories = setOf(TemplateCategory.MINIMALIST, TemplateCategory.NO_PHOTO_RESUME, TemplateCategory.ONE_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#334155", secondaryColorHex = "#6366F1", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "lato", headerDesign = HeaderDesign.MINIMAL_UNDERLINE,
                sectionTitleStyle = SectionTitleStyle.UPPERCASE_TRACKED, columnLayout = ColumnLayout.SINGLE_COLUMN,
                pageMarginPt = 36f, dividerStyle = DividerStyle.NONE, showPhoto = false
            )
        ),
        CvTemplate(
            id = "min_kyoto_paper",
            name = "Kyoto Paper",
            subtitle = "Soft linen backdrop with subtle left rule",
            categories = setOf(TemplateCategory.MINIMALIST, TemplateCategory.ELEGANT, TemplateCategory.NO_PHOTO_RESUME, TemplateCategory.ONE_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#292524", secondaryColorHex = "#A8A29E", backgroundColorHex = "#FAFAF9",
                fontFamilyId = "inter", headerDesign = HeaderDesign.MINIMAL_UNDERLINE,
                sectionTitleStyle = SectionTitleStyle.MINIMAL_RULE, columnLayout = ColumnLayout.SINGLE_COLUMN,
                pageBorderStyle = PageBorderStyle.SUBTLE_FRAME, showPhoto = false
            )
        ),
        CvTemplate(
            id = "pro_manhattan_edge",
            name = "Manhattan Edge",
            subtitle = "Top indigo accent bar with crisp two-column grid",
            categories = setOf(TemplateCategory.PROFESSIONAL, TemplateCategory.MODERN, TemplateCategory.NO_PHOTO_RESUME, TemplateCategory.ONE_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#1E1B4B", secondaryColorHex = "#7C5CFF", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "plus_jakarta_sans", headerDesign = HeaderDesign.SPLIT_MODERN,
                sectionTitleStyle = SectionTitleStyle.UNDERLINE_ACCENT, columnLayout = ColumnLayout.TWO_COLUMN_BALANCED,
                pageBorderStyle = PageBorderStyle.TOP_ACCENT_BAR, showPhoto = false
            )
        ),
        CvTemplate(
            id = "exec_boardroom_noir",
            name = "Boardroom Noir",
            subtitle = "Authoritative black & gold header, no-photo executive",
            categories = setOf(TemplateCategory.EXECUTIVE, TemplateCategory.NO_PHOTO_RESUME, TemplateCategory.MULTI_PAGE),
            isPremium = true,
            customization = CvCustomization(
                primaryColorHex = "#09090B", secondaryColorHex = "#CA8A04", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "playfair_display", headerDesign = HeaderDesign.FULL_BANNER_DARK,
                sectionTitleStyle = SectionTitleStyle.UNDERLINE_ACCENT,
                columnLayout = ColumnLayout.SINGLE_COLUMN, pageBorderStyle = PageBorderStyle.DOUBLE_CLASSIC, showPhoto = false
            )
        ),

        // 23-32: Europass-Style & International Multilingual Resumes (including Arabic RTL optimized!)
        CvTemplate(
            id = "eu_brussels_blue",
            name = "Europass Brussels",
            subtitle = "Official European grid structure with CEFR language table",
            categories = setOf(TemplateCategory.EUROPASS, TemplateCategory.INTERNATIONAL, TemplateCategory.PHOTO_RESUME, TemplateCategory.MULTI_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#003399", secondaryColorHex = "#0284C7", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "roboto", headerDesign = HeaderDesign.EUROPASS_GRID,
                sectionTitleStyle = SectionTitleStyle.LEFT_BORDER_BAR, columnLayout = ColumnLayout.LEFT_SIDEBAR,
                photoShape = PhotoShape.ROUNDED_SQUARE, dividerStyle = DividerStyle.SOLID_THIN, showPhoto = true
            )
        ),
        CvTemplate(
            id = "eu_strasbourg_clean",
            name = "Europass Compact",
            subtitle = "Structured European CV without photo",
            categories = setOf(TemplateCategory.EUROPASS, TemplateCategory.INTERNATIONAL, TemplateCategory.NO_PHOTO_RESUME, TemplateCategory.ATS_FRIENDLY),
            customization = CvCustomization(
                primaryColorHex = "#1D4ED8", secondaryColorHex = "#38BDF8", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "inter", headerDesign = HeaderDesign.EUROPASS_GRID,
                sectionTitleStyle = SectionTitleStyle.UNDERLINE_ACCENT, columnLayout = ColumnLayout.SINGLE_COLUMN,
                showPhoto = false
            )
        ),
        CvTemplate(
            id = "intl_riyadh_royal",
            name = "Al-Riyadh Royal",
            subtitle = "Bilingual Arabic RTL & English executive layout",
            categories = setOf(TemplateCategory.INTERNATIONAL, TemplateCategory.EXECUTIVE, TemplateCategory.PHOTO_RESUME, TemplateCategory.MULTI_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#0F1E3D", secondaryColorHex = "#7C5CFF", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "cairo", headerDesign = HeaderDesign.FULL_BANNER_DARK,
                sectionTitleStyle = SectionTitleStyle.LEFT_BORDER_BAR, columnLayout = ColumnLayout.RIGHT_SIDEBAR,
                photoShape = PhotoShape.ROUNDED_SQUARE, showPhoto = true
            )
        ),
        CvTemplate(
            id = "intl_dubai_pearl",
            name = "Dubai Pearl",
            subtitle = "Modern Gulf & MENA clean bilingual layout",
            categories = setOf(TemplateCategory.INTERNATIONAL, TemplateCategory.MODERN, TemplateCategory.ELEGANT, TemplateCategory.PHOTO_RESUME),
            isPremium = true,
            customization = CvCustomization(
                primaryColorHex = "#134E4A", secondaryColorHex = "#D97706", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "cairo", headerDesign = HeaderDesign.SPLIT_MODERN,
                sectionTitleStyle = SectionTitleStyle.FILLED_PILL, columnLayout = ColumnLayout.RIGHT_SIDEBAR,
                photoShape = PhotoShape.CIRCLE, showPhoto = true
            )
        ),
        CvTemplate(
            id = "intl_paris_lumiere",
            name = "Paris Lumière",
            subtitle = "Refined French-style CV with right-aligned dates",
            categories = setOf(TemplateCategory.INTERNATIONAL, TemplateCategory.ELEGANT, TemplateCategory.PHOTO_RESUME, TemplateCategory.ONE_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#1E293B", secondaryColorHex = "#6366F1", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "lato", headerDesign = HeaderDesign.SPLIT_MODERN,
                sectionTitleStyle = SectionTitleStyle.UPPERCASE_TRACKED, columnLayout = ColumnLayout.LEFT_SIDEBAR,
                photoShape = PhotoShape.CIRCLE, showPhoto = true
            )
        ),
        CvTemplate(
            id = "intl_berlin_bauhaus",
            name = "Berlin Bauhaus",
            subtitle = "Structured German Lebenslauf with crisp tabular grid",
            categories = setOf(TemplateCategory.INTERNATIONAL, TemplateCategory.PROFESSIONAL, TemplateCategory.PHOTO_RESUME, TemplateCategory.ONE_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#111827", secondaryColorHex = "#2563EB", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "roboto", headerDesign = HeaderDesign.EUROPASS_GRID,
                sectionTitleStyle = SectionTitleStyle.LEFT_BORDER_BAR,
                columnLayout = ColumnLayout.RIGHT_SIDEBAR, photoShape = PhotoShape.SQUARE, showPhoto = true
            )
        ),
        CvTemplate(
            id = "intl_madrid_sol",
            name = "Madrid Sol",
            subtitle = "Warm terracotta & navy Spanish-market CV",
            categories = setOf(TemplateCategory.INTERNATIONAL, TemplateCategory.MODERN, TemplateCategory.PHOTO_RESUME, TemplateCategory.ONE_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#1E3A8A", secondaryColorHex = "#EA580C", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "plus_jakarta_sans", headerDesign = HeaderDesign.FULL_BANNER_DARK,
                sectionTitleStyle = SectionTitleStyle.FILLED_PILL, columnLayout = ColumnLayout.LEFT_SIDEBAR,
                photoShape = PhotoShape.CIRCLE, showPhoto = true
            )
        ),
        CvTemplate(
            id = "intl_milan_moda",
            name = "Milano Moda",
            subtitle = "Italian editorial elegance with slender typography",
            categories = setOf(TemplateCategory.INTERNATIONAL, TemplateCategory.ELEGANT, TemplateCategory.PHOTO_RESUME, TemplateCategory.ONE_PAGE),
            isPremium = true,
            customization = CvCustomization(
                primaryColorHex = "#312E81", secondaryColorHex = "#A855F7", backgroundColorHex = "#FAFAFA",
                fontFamilyId = "playfair_display", headerDesign = HeaderDesign.CLASSIC_CENTERED,
                sectionTitleStyle = SectionTitleStyle.MINIMAL_RULE, columnLayout = ColumnLayout.TWO_COLUMN_BALANCED,
                photoShape = PhotoShape.CIRCLE, showPhoto = true
            )
        ),
        CvTemplate(
            id = "intl_lisbon_mar",
            name = "Lisboa Mar",
            subtitle = "Ocean teal & crisp white international layout",
            categories = setOf(TemplateCategory.INTERNATIONAL, TemplateCategory.PROFESSIONAL, TemplateCategory.PHOTO_RESUME, TemplateCategory.ONE_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#0E7490", secondaryColorHex = "#06B6D4", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "inter", headerDesign = HeaderDesign.SPLIT_MODERN,
                sectionTitleStyle = SectionTitleStyle.UNDERLINE_ACCENT, columnLayout = ColumnLayout.LEFT_SIDEBAR,
                photoShape = PhotoShape.ROUNDED_SQUARE, showPhoto = true
            )
        ),
        CvTemplate(
            id = "intl_geneva_diplomat",
            name = "Geneva Diplomat",
            subtitle = "NGO, UN & international policy multi-page template",
            categories = setOf(TemplateCategory.INTERNATIONAL, TemplateCategory.EXECUTIVE, TemplateCategory.EUROPASS, TemplateCategory.MULTI_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#1E3A5F", secondaryColorHex = "#0284C7", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "merriweather", headerDesign = HeaderDesign.CLASSIC_CENTERED,
                sectionTitleStyle = SectionTitleStyle.UNDERLINE_ACCENT, columnLayout = ColumnLayout.SINGLE_COLUMN,
                pageOverflowMode = PageOverflowMode.MULTI_PAGE_SPACED, showPhoto = false
            )
        ),

        // 33-42: Student, Fresh Graduate & Academic Templates
        CvTemplate(
            id = "stu_campus_violet",
            name = "Campus Spark",
            subtitle = "Highlights education, projects & internships first",
            categories = setOf(TemplateCategory.STUDENT, TemplateCategory.FRESH_GRADUATE, TemplateCategory.MODERN, TemplateCategory.ONE_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#4C1D95", secondaryColorHex = "#7C5CFF", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "plus_jakarta_sans", headerDesign = HeaderDesign.FULL_BANNER_DARK,
                sectionTitleStyle = SectionTitleStyle.FILLED_PILL, columnLayout = ColumnLayout.LEFT_SIDEBAR,
                photoShape = PhotoShape.CIRCLE, showPhoto = true
            )
        ),
        CvTemplate(
            id = "stu_fellow_clean",
            name = "Dean's List",
            subtitle = "No-photo academic & internship first-job layout",
            categories = setOf(TemplateCategory.STUDENT, TemplateCategory.FRESH_GRADUATE, TemplateCategory.ATS_FRIENDLY, TemplateCategory.NO_PHOTO_RESUME, TemplateCategory.ONE_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#0F1E3D", secondaryColorHex = "#2563EB", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "inter", headerDesign = HeaderDesign.MINIMAL_UNDERLINE,
                sectionTitleStyle = SectionTitleStyle.LEFT_BORDER_BAR, columnLayout = ColumnLayout.SINGLE_COLUMN,
                showPhoto = false
            )
        ),
        CvTemplate(
            id = "grad_launchpad_sky",
            name = "Launchpad Sky",
            subtitle = "Fresh graduate two-column balanced skills showcase",
            categories = setOf(TemplateCategory.FRESH_GRADUATE, TemplateCategory.MODERN, TemplateCategory.PHOTO_RESUME, TemplateCategory.ONE_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#0369A1", secondaryColorHex = "#38BDF8", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "lato", headerDesign = HeaderDesign.SPLIT_MODERN,
                sectionTitleStyle = SectionTitleStyle.ICON_BADGE, columnLayout = ColumnLayout.TWO_COLUMN_BALANCED,
                photoShape = PhotoShape.ROUNDED_SQUARE, showPhoto = true
            )
        ),
        CvTemplate(
            id = "acad_cambridge_thesis",
            name = "Cambridge Thesis",
            subtitle = "Publications, grants & teaching dossier layout",
            categories = setOf(TemplateCategory.ACADEMIC, TemplateCategory.CLASSIC, TemplateCategory.MULTI_PAGE, TemplateCategory.NO_PHOTO_RESUME),
            customization = CvCustomization(
                primaryColorHex = "#1E293B", secondaryColorHex = "#991B1B", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "merriweather", headerDesign = HeaderDesign.CLASSIC_CENTERED,
                sectionTitleStyle = SectionTitleStyle.MINIMAL_RULE, columnLayout = ColumnLayout.SINGLE_COLUMN,
                pageOverflowMode = PageOverflowMode.MULTI_PAGE_SPACED, showPhoto = false
            )
        ),
        CvTemplate(
            id = "acad_stanford_lab",
            name = "Stanford Research",
            subtitle = "Clean STEM & clinical fellowship multi-page CV",
            categories = setOf(TemplateCategory.ACADEMIC, TemplateCategory.ATS_FRIENDLY, TemplateCategory.MULTI_PAGE, TemplateCategory.NO_PHOTO_RESUME),
            customization = CvCustomization(
                primaryColorHex = "#7F1D1D", secondaryColorHex = "#334155", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "roboto", headerDesign = HeaderDesign.MINIMAL_UNDERLINE,
                sectionTitleStyle = SectionTitleStyle.UNDERLINE_ACCENT, columnLayout = ColumnLayout.SINGLE_COLUMN,
                showPhoto = false
            )
        ),
        CvTemplate(
            id = "stu_hackathon_dark",
            name = "Dev Sprint",
            subtitle = "Project-forward layout for CS students & bootcamps",
            categories = setOf(TemplateCategory.STUDENT, TemplateCategory.CREATIVE, TemplateCategory.NO_PHOTO_RESUME, TemplateCategory.ONE_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#0F172A", secondaryColorHex = "#8B5CF6", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "jetbrains_mono", headerDesign = HeaderDesign.FULL_BANNER_DARK,
                sectionTitleStyle = SectionTitleStyle.CAPSULE_OUTLINE, columnLayout = ColumnLayout.TWO_COLUMN_BALANCED,
                showPhoto = false
            )
        ),
        CvTemplate(
            id = "grad_bright_mint",
            name = "Mint Horizon",
            subtitle = "Fresh emerald & slate layout for entry-level roles",
            categories = setOf(TemplateCategory.FRESH_GRADUATE, TemplateCategory.MINIMALIST, TemplateCategory.PHOTO_RESUME, TemplateCategory.ONE_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#047857", secondaryColorHex = "#10B981", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "plus_jakarta_sans", headerDesign = HeaderDesign.SIDEBAR_TOP_LEFT,
                sectionTitleStyle = SectionTitleStyle.UNDERLINE_ACCENT, columnLayout = ColumnLayout.LEFT_SIDEBAR,
                photoShape = PhotoShape.CIRCLE, showPhoto = true
            )
        ),
        CvTemplate(
            id = "stu_intern_prism",
            name = "Intern Prism",
            subtitle = "Compact one-page layout for summer internships",
            categories = setOf(TemplateCategory.STUDENT, TemplateCategory.ONE_PAGE, TemplateCategory.ATS_FRIENDLY, TemplateCategory.NO_PHOTO_RESUME),
            customization = CvCustomization(
                primaryColorHex = "#312E81", secondaryColorHex = "#6366F1", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "inter", headerDesign = HeaderDesign.SPLIT_MODERN,
                sectionTitleStyle = SectionTitleStyle.UPPERCASE_TRACKED, columnLayout = ColumnLayout.SINGLE_COLUMN,
                pageOverflowMode = PageOverflowMode.ONE_PAGE_COMPACT, showPhoto = false
            )
        ),
        CvTemplate(
            id = "acad_sorbonne_letters",
            name = "Sorbonne Lettres",
            subtitle = "Humanities & professorial CV with framed border",
            categories = setOf(TemplateCategory.ACADEMIC, TemplateCategory.ELEGANT, TemplateCategory.CLASSIC, TemplateCategory.MULTI_PAGE),
            isPremium = true,
            customization = CvCustomization(
                primaryColorHex = "#1E293B", secondaryColorHex = "#6D28D9", backgroundColorHex = "#FFFDF9",
                fontFamilyId = "playfair_display", headerDesign = HeaderDesign.CLASSIC_CENTERED,
                sectionTitleStyle = SectionTitleStyle.MINIMAL_RULE, columnLayout = ColumnLayout.SINGLE_COLUMN,
                pageBorderStyle = PageBorderStyle.SUBTLE_FRAME, showPhoto = false
            )
        ),
        CvTemplate(
            id = "grad_portfolio_grid",
            name = "Studio Graduate",
            subtitle = "Right sidebar portfolio showcase for junior creatives",
            categories = setOf(TemplateCategory.FRESH_GRADUATE, TemplateCategory.CREATIVE, TemplateCategory.PHOTO_RESUME, TemplateCategory.ONE_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#1E1B4B", secondaryColorHex = "#EC4899", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "montserrat", headerDesign = HeaderDesign.SPLIT_MODERN,
                sectionTitleStyle = SectionTitleStyle.LEFT_BORDER_BAR, columnLayout = ColumnLayout.RIGHT_SIDEBAR,
                photoShape = PhotoShape.ROUNDED_SQUARE, showPhoto = true
            )
        ),

        // 43-54: Luxury Executive, Creative, Classic & Multi-Page Suites
        CvTemplate(
            id = "exec_csuite_navy",
            name = "C-Suite Sovereign",
            subtitle = "Deep navy banner with leadership achievements focus",
            categories = setOf(TemplateCategory.EXECUTIVE, TemplateCategory.PROFESSIONAL, TemplateCategory.MULTI_PAGE, TemplateCategory.PHOTO_RESUME),
            isPremium = true,
            customization = CvCustomization(
                primaryColorHex = "#0B192C", secondaryColorHex = "#7C5CFF", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "plus_jakarta_sans", headerDesign = HeaderDesign.RIBBON_EXECUTIVE,
                sectionTitleStyle = SectionTitleStyle.UNDERLINE_ACCENT, columnLayout = ColumnLayout.HEADER_PLUS_TWO_COLUMN,
                photoShape = PhotoShape.ROUNDED_SQUARE, showPhoto = true
            )
        ),
        CvTemplate(
            id = "exec_platinum_crest",
            name = "Platinum Crest",
            subtitle = "Refined charcoal & platinum two-page executive brief",
            categories = setOf(TemplateCategory.EXECUTIVE, TemplateCategory.MINIMALIST, TemplateCategory.MULTI_PAGE, TemplateCategory.NO_PHOTO_RESUME),
            isPremium = true,
            customization = CvCustomization(
                primaryColorHex = "#1F2937", secondaryColorHex = "#64748B", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "merriweather", headerDesign = HeaderDesign.MINIMAL_UNDERLINE,
                sectionTitleStyle = SectionTitleStyle.CAPSULE_OUTLINE, columnLayout = ColumnLayout.SINGLE_COLUMN,
                pageBorderStyle = PageBorderStyle.TOP_ACCENT_BAR, showPhoto = false
            )
        ),
        CvTemplate(
            id = "cre_coral_editorial",
            name = "Coral Editorial",
            subtitle = "Warm coral accents with balanced asymmetric columns",
            categories = setOf(TemplateCategory.CREATIVE, TemplateCategory.MODERN, TemplateCategory.PHOTO_RESUME, TemplateCategory.ONE_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#9F1239", secondaryColorHex = "#FB7185", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "montserrat", headerDesign = HeaderDesign.DIAGONAL_ACCENT,
                sectionTitleStyle = SectionTitleStyle.FILLED_PILL, columnLayout = ColumnLayout.RIGHT_SIDEBAR,
                photoShape = PhotoShape.CIRCLE, showPhoto = true
            )
        ),
        CvTemplate(
            id = "cre_cobalt_canvas",
            name = "Cobalt Canvas",
            subtitle = "Electric cobalt header for product & UX leaders",
            categories = setOf(TemplateCategory.CREATIVE, TemplateCategory.MODERN, TemplateCategory.PHOTO_RESUME, TemplateCategory.ONE_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#1D4ED8", secondaryColorHex = "#7C3AED", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "plus_jakarta_sans", headerDesign = HeaderDesign.FULL_BANNER_DARK,
                sectionTitleStyle = SectionTitleStyle.ICON_BADGE, columnLayout = ColumnLayout.LEFT_SIDEBAR,
                photoShape = PhotoShape.HEXAGON, showPhoto = true
            )
        ),
        CvTemplate(
            id = "cla_london_times",
            name = "London Broadsheet",
            subtitle = "Timeless serif elegance with double classic border",
            categories = setOf(TemplateCategory.CLASSIC, TemplateCategory.EXECUTIVE, TemplateCategory.NO_PHOTO_RESUME, TemplateCategory.MULTI_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#1E293B", secondaryColorHex = "#475569", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "playfair_display", headerDesign = HeaderDesign.CLASSIC_CENTERED,
                sectionTitleStyle = SectionTitleStyle.MINIMAL_RULE, columnLayout = ColumnLayout.SINGLE_COLUMN,
                pageBorderStyle = PageBorderStyle.DOUBLE_CLASSIC, showPhoto = false
            )
        ),
        CvTemplate(
            id = "cla_heritage_navy",
            name = "Heritage Navy",
            subtitle = "Traditional serif and navy top stripe",
            categories = setOf(TemplateCategory.CLASSIC, TemplateCategory.PROFESSIONAL, TemplateCategory.NO_PHOTO_RESUME, TemplateCategory.ONE_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#0F1E3D", secondaryColorHex = "#334155", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "merriweather", headerDesign = HeaderDesign.CLASSIC_CENTERED,
                sectionTitleStyle = SectionTitleStyle.UNDERLINE_ACCENT, columnLayout = ColumnLayout.SINGLE_COLUMN,
                pageBorderStyle = PageBorderStyle.TOP_ACCENT_BAR, showPhoto = false
            )
        ),
        CvTemplate(
            id = "pro_healthcare_clean",
            name = "Clinical Care",
            subtitle = "Trustworthy teal & navy layout for nurses and doctors",
            categories = setOf(TemplateCategory.PROFESSIONAL, TemplateCategory.ATS_FRIENDLY, TemplateCategory.PHOTO_RESUME, TemplateCategory.MULTI_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#0F766E", secondaryColorHex = "#0F1E3D", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "lato", headerDesign = HeaderDesign.SPLIT_MODERN,
                sectionTitleStyle = SectionTitleStyle.LEFT_BORDER_BAR, columnLayout = ColumnLayout.LEFT_SIDEBAR,
                photoShape = PhotoShape.ROUNDED_SQUARE, showPhoto = true
            )
        ),
        CvTemplate(
            id = "pro_architect_draft",
            name = "Drafting Table",
            subtitle = "Architectural grid lines for engineers & architects",
            categories = setOf(TemplateCategory.PROFESSIONAL, TemplateCategory.MINIMALIST, TemplateCategory.PHOTO_RESUME, TemplateCategory.ONE_PAGE),
            isPremium = true,
            customization = CvCustomization(
                primaryColorHex = "#1E293B", secondaryColorHex = "#0284C7", backgroundColorHex = "#F8FAFC",
                fontFamilyId = "inter", headerDesign = HeaderDesign.MINIMAL_UNDERLINE,
                sectionTitleStyle = SectionTitleStyle.UPPERCASE_TRACKED, columnLayout = ColumnLayout.HEADER_PLUS_TWO_COLUMN,
                photoShape = PhotoShape.SQUARE, pageBorderStyle = PageBorderStyle.SUBTLE_FRAME, showPhoto = true
            )
        ),
        CvTemplate(
            id = "ele_velvet_plum",
            name = "Velvet Plum",
            subtitle = "Deep plum sidebar with crisp white editorial body",
            categories = setOf(TemplateCategory.ELEGANT, TemplateCategory.CREATIVE, TemplateCategory.PHOTO_RESUME, TemplateCategory.ONE_PAGE),
            isPremium = true,
            customization = CvCustomization(
                primaryColorHex = "#3B0764", secondaryColorHex = "#A855F7", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "playfair_display", headerDesign = HeaderDesign.SIDEBAR_TOP_LEFT,
                sectionTitleStyle = SectionTitleStyle.UNDERLINE_ACCENT, columnLayout = ColumnLayout.LEFT_SIDEBAR,
                photoShape = PhotoShape.CIRCLE, showPhoto = true
            )
        ),
        CvTemplate(
            id = "min_monolith_gray",
            name = "Monolith Slate",
            subtitle = "Ultra-clean monochrome single-page specialist CV",
            categories = setOf(TemplateCategory.MINIMALIST, TemplateCategory.ATS_FRIENDLY, TemplateCategory.ONE_PAGE, TemplateCategory.NO_PHOTO_RESUME),
            customization = CvCustomization(
                primaryColorHex = "#18181B", secondaryColorHex = "#71717A", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "inter", headerDesign = HeaderDesign.MINIMAL_UNDERLINE,
                sectionTitleStyle = SectionTitleStyle.MINIMAL_RULE, columnLayout = ColumnLayout.SINGLE_COLUMN,
                pageOverflowMode = PageOverflowMode.ONE_PAGE_COMPACT, showPhoto = false
            )
        ),
        CvTemplate(
            id = "mod_aurora_indigo",
            name = "Aurora Indigo",
            subtitle = "Signature CVora navy & violet modern powerhouse",
            categories = setOf(TemplateCategory.MODERN, TemplateCategory.PROFESSIONAL, TemplateCategory.PHOTO_RESUME, TemplateCategory.ONE_PAGE),
            customization = CvCustomization(
                primaryColorHex = "#0F1E3D", secondaryColorHex = "#7C5CFF", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "plus_jakarta_sans", headerDesign = HeaderDesign.FULL_BANNER_DARK,
                sectionTitleStyle = SectionTitleStyle.LEFT_BORDER_BAR, columnLayout = ColumnLayout.LEFT_SIDEBAR,
                photoShape = PhotoShape.CIRCLE, showPhoto = true
            )
        ),
        CvTemplate(
            id = "multi_senior_dossier",
            name = "Senior Dossier",
            subtitle = "Extended multi-page history with automatic page numbering",
            categories = setOf(TemplateCategory.MULTI_PAGE, TemplateCategory.EXECUTIVE, TemplateCategory.PROFESSIONAL, TemplateCategory.NO_PHOTO_RESUME),
            customization = CvCustomization(
                primaryColorHex = "#0F1E3D", secondaryColorHex = "#4F46E5", backgroundColorHex = "#FFFFFF",
                fontFamilyId = "lato", headerDesign = HeaderDesign.SPLIT_MODERN,
                sectionTitleStyle = SectionTitleStyle.UNDERLINE_ACCENT, columnLayout = ColumnLayout.SINGLE_COLUMN,
                pageOverflowMode = PageOverflowMode.MULTI_PAGE_SPACED, showPageNumbers = true, showPhoto = false
            )
        )
    )

    fun findById(id: String): CvTemplate = templates.firstOrNull { it.id == id } ?: templates.first()
}
