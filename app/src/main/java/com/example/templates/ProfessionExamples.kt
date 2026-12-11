package com.example.templates

import com.example.model.*
import java.util.UUID

data class ProfessionExample(
    val id: String,
    val professionTitle: String,
    val industryTag: String,
    val sampleSummaryOptions: List<String>,
    val suggestedSkills: List<String>,
    val templateId: String,
    val buildSampleCv: () -> CvDocument
)

object ProfessionExamples {
    val all: List<ProfessionExample> = listOf(
        example(
            id = "developer", title = "Software Developer", tag = "Technology",
            templateId = "ats_tech_mono",
            fullName = "Alex Mercer", role = "Senior Android & Kotlin Engineer",
            city = "Austin", country = "USA", email = "alex.mercer@example.com", phone = "+1 512 555 0142",
            summary = "Results-driven Software Engineer with 6+ years architecting scalable mobile and cloud applications. Specialized in Kotlin, Jetpack Compose, offline-first storage, and clean modular architectures that improved crash-free sessions to 99.8%.",
            skills = listOf("Kotlin", "Jetpack Compose", "Coroutines & Flow", "Room & SQLite", "CI/CD", "System Architecture", "REST & GraphQL", "Unit Testing"),
            expTitle = "Senior Mobile Engineer", expCompany = "NovaCloud Systems", expDates = "2022 – Present",
            expResp = "Led mobile architecture migration to Jetpack Compose and MVVM across 4 core product modules.",
            expAch = "Reduced cold app startup latency by 38% and mentored 5 junior developers.",
            eduDegree = "B.Sc. in Computer Science", eduSchool = "University of Texas at Austin", eduDates = "2015 – 2019"
        ),
        example(
            id = "teacher", title = "Teacher", tag = "Education",
            templateId = "pro_sanchez_slate",
            fullName = "Clara Bennett", role = "Secondary Mathematics Teacher",
            city = "Bristol", country = "UK", email = "clara.bennett@example.com", phone = "+44 117 496 0210",
            summary = "Dedicated and creative Mathematics Educator with 7 years of classroom leadership. Skilled in differentiated instruction, formative assessment, and digital learning tools that raised student exam pass rates by 22%.",
            skills = listOf("Curriculum Design", "Differentiated Instruction", "Classroom Management", "Student Assessment", "EdTech Integration", "Parent Communication"),
            expTitle = "Mathematics Teacher", expCompany = "Oakridge Academy", expDates = "2020 – Present",
            expResp = "Design and deliver engaging algebra, geometry, and statistics lessons for 150+ students annually.",
            expAch = "Launched an after-school peer tutoring club that improved cohort GCSE scores by 19%.",
            eduDegree = "PGCE & B.Sc. Mathematics", eduSchool = "University of Bristol", eduDates = "2014 – 2018"
        ),
        example(
            id = "preschool", title = "Preschool Educator", tag = "Early Childhood",
            templateId = "ele_blush_atelier",
            fullName = "Nadia Mansour", role = "Early Years & Montessori Educator",
            city = "Lyon", country = "France", email = "nadia.mansour@example.com", phone = "+33 6 12 45 78 90",
            summary = "Warm, patient Early Childhood Educator with 5 years nurturing social, emotional, and motor milestones for ages 2–5. Certified in Montessori play-based learning and pediatric first aid.",
            skills = listOf("Play-Based Learning", "Child Safety & First Aid", "Montessori Methods", "Sensory Activities", "Parent Partnerships", "Early Literacy"),
            expTitle = "Lead Preschool Teacher", expCompany = "Les Petits Pas Preschool", expDates = "2021 – Present",
            expResp = "Facilitate daily creative circle time, storytelling, and structured motor-skill stations for 18 children.",
            expAch = "Introduced bilingual French-English morning songs adopted across all 4 classrooms.",
            eduDegree = "Diploma in Early Childhood Education", eduSchool = "Université Lumière Lyon 2", eduDates = "2017 – 2020"
        ),
        example(
            id = "student", title = "University Student", tag = "Entry Level",
            templateId = "stu_campus_violet",
            fullName = "Youssef El Amrani", role = "Business Analytics Undergraduate",
            city = "Casablanca", country = "Morocco", email = "youssef.amrani@example.com", phone = "+212 6 00 11 22 33",
            summary = "Motivated third-year Business & Data Analytics student with strong quantitative skills, campus leadership experience, and hands-on SQL and Python project work seeking a summer analyst internship.",
            skills = listOf("Excel & Pivot Tables", "SQL", "Python", "Data Visualization", "Public Speaking", "Team Leadership"),
            expTitle = "Data Operations Intern", expCompany = "Atlas FinTech Hub", expDates = "Summer 2025",
            expResp = "Cleaned customer onboarding datasets and built weekly KPI tracking sheets for operations managers.",
            expAch = "Automated weekly CSV reporting, saving the team 4 hours every Friday.",
            eduDegree = "B.B.A. in Business Analytics (Expected 2027)", eduSchool = "ENCG Casablanca", eduDates = "2023 – Present"
        ),
        example(
            id = "fresh_grad", title = "Fresh Graduate", tag = "Graduate",
            templateId = "grad_gold_curve",
            fullName = "Morgan Maxwell", role = "Marketing & Communications Graduate",
            city = "Chicago", country = "USA", email = "morgan.maxwell@example.com", phone = "+1 312 555 0198",
            summary = "Enthusiastic Communications graduate with internship experience in social media storytelling, campaign analytics, and brand copywriting. Ready to contribute fresh creative energy and measurable growth.",
            skills = listOf("Content Writing", "Social Media Strategy", "Canva & Figma", "Google Analytics", "Email Marketing", "Copyediting"),
            expTitle = "Digital Marketing Intern", expCompany = "BrightWave Agency", expDates = "2025 – 2026",
            expResp = "Scheduled multi-channel social campaigns, drafted blog articles, and tracked weekly engagement.",
            expAch = "Grew client Instagram engagement by 42% over a 4-month campaign sprint.",
            eduDegree = "B.A. in Marketing & Media", eduSchool = "DePaul University", eduDates = "2022 – 2026"
        ),
        example(
            id = "engineer", title = "Civil & Mechanical Engineer", tag = "Engineering",
            templateId = "pro_architect_draft",
            fullName = "Daniel K. Lindqvist", role = "Structural & Civil Project Engineer",
            city = "Munich", country = "Germany", email = "daniel.lindqvist@example.com", phone = "+49 170 555 0183",
            summary = "Chartered Civil Engineer with 8 years overseeing commercial infrastructure, CAD structural modeling, and Eurocode compliance from concept through site handover.",
            skills = listOf("AutoCAD & Revit", "Structural Analysis", "BIM Coordination", "Project Scheduling", "Site Safety Audits", "Budget Estimation"),
            expTitle = "Project Engineer", expCompany = "Bavaria Bau GmbH", expDates = "2021 – Present",
            expResp = "Coordinate structural drawings, contractor RFIs, and quality inspections for €18M municipal builds.",
            expAch = "Delivered bridge rehabilitation project 3 weeks ahead of schedule and 4% under budget.",
            eduDegree = "M.Sc. Civil Engineering", eduSchool = "TU Munich", eduDates = "2014 – 2018"
        ),
        example(
            id = "nurse", title = "Registered Nurse", tag = "Healthcare",
            templateId = "pro_healthcare_clean",
            fullName = "Hannah Okafor, RN", role = "Registered Nurse – Acute & Emergency Care",
            city = "Toronto", country = "Canada", email = "hannah.okafor@example.com", phone = "+1 416 555 0175",
            summary = "Compassionate Registered Nurse with 6 years in fast-paced emergency and surgical wards. Skilled in triage, patient advocacy, EHR documentation, and multidisciplinary care coordination.",
            skills = listOf("Patient Triage", "IV Therapy & Medication", "BLS & ACLS Certified", "Electronic Health Records", "Crisis Response", "Patient Education"),
            expTitle = "Emergency Department RN", expCompany = "St. Michael's Hospital", expDates = "2021 – Present",
            expResp = "Assess incoming patients, administer critical medications, and coordinate rapid diagnostic workflows.",
            expAch = "Maintained 98% patient satisfaction score and trained 6 newly graduated nurses.",
            eduDegree = "B.Sc.N. Bachelor of Science in Nursing", eduSchool = "University of Toronto", eduDates = "2016 – 2020"
        ),
        example(
            id = "doctor", title = "Medical Doctor", tag = "Healthcare",
            templateId = "acad_stanford_lab",
            fullName = "Dr. Tariq Al-Mansoor, MD", role = "Internal Medicine Physician",
            city = "Dubai", country = "UAE", email = "dr.tariq@example.com", phone = "+971 50 555 0199",
            summary = "Board-certified Internal Medicine Specialist with 9 years delivering evidence-based inpatient and outpatient care, chronic disease management, and clinical resident supervision.",
            skills = listOf("Internal Medicine", "Diagnostic Reasoning", "Chronic Care Plans", "Clinical Research", "Medical Supervision", "Bilingual Patient Care"),
            expTitle = "Specialist Physician", expCompany = "Emirates Medical Center", expDates = "2020 – Present",
            expResp = "Manage complex multi-system cases, lead morning ward rounds, and review diagnostic imaging.",
            expAch = "Published 4 peer-reviewed clinical studies and reduced 30-day readmissions by 14%.",
            eduDegree = "Doctor of Medicine (MD)", eduSchool = "Cairo University Faculty of Medicine", eduDates = "2010 – 2016"
        ),
        example(
            id = "accountant", title = "Accountant", tag = "Finance",
            templateId = "ats_wallstreet_finance",
            fullName = "Sophia Rossi, CPA", role = "Senior Financial Accountant",
            city = "Milan", country = "Italy", email = "sophia.rossi@example.com", phone = "+39 02 5550 1421",
            summary = "Detail-oriented Certified Public Accountant with 7 years in IFRS/GAAP financial reporting, statutory audits, tax compliance, and ERP month-end close optimization.",
            skills = listOf("IFRS & GAAP", "SAP & QuickBooks", "Month-End Close", "Tax Compliance", "Financial Modeling", "Variance Analysis"),
            expTitle = "Senior Accountant", expCompany = "Lombardia Industrial Group", expDates = "2021 – Present",
            expResp = "Prepare quarterly financial statements, reconcile general ledger accounts, and coordinate external audits.",
            expAch = "Shortened month-end closing cycle from 9 business days to 5 days.",
            eduDegree = "M.Sc. Accounting & Finance", eduSchool = "Bocconi University", eduDates = "2015 – 2019"
        ),
        example(
            id = "sales", title = "Sales Representative", tag = "Sales",
            templateId = "mod_navy_sidebar",
            fullName = "Remy Bertrand", role = "B2B Sales Manager & Account Executive",
            city = "Lyon", country = "France", email = "remy.bertrand@example.com", phone = "+33 4 72 55 01 34",
            summary = "Dynamic B2B Sales Manager with 8 years exceeding revenue quotas across EMEA territories. Expert in consultative selling, enterprise negotiation, and long-term key account expansion.",
            skills = listOf("B2B Consultative Sales", "Contract Negotiation", "CRM (Salesforce)", "Pipeline Forecasting", "Key Account Retention", "Team Coaching"),
            expTitle = "Sales Manager", expCompany = "Horizon Solutions", expDates = "2021 – Present",
            expResp = "Lead a team of 8 account executives, manage enterprise RFPs, and forecast quarterly ARR.",
            expAch = "Achieved 128% of annual quota in 2025 and grew key account retention to 94%.",
            eduDegree = "Bachelor of Business Administration", eduSchool = "EM Lyon Business School", eduDates = "2014 – 2017"
        ),
        example(
            id = "driver", title = "Driver & Logistics", tag = "Transport",
            templateId = "ats_simmons_clean",
            fullName = "Siobhan Simmons", role = "Commercial Dispatch & Delivery Driver",
            city = "York", country = "UK", email = "siobhan.simmons@example.com", phone = "+44 7700 900201",
            summary = "Dependable commercial driver with 10 years of accident-free delivery experience. Skilled in route optimization, cargo safety checks, digital manifests, and courteous customer handoffs.",
            skills = listOf("Route Optimization", "Clean Driving Record", "Cargo Security", "Vehicle Inspection", "Time Management", "Digital POD Scanners"),
            expTitle = "Lead Dispatch Driver", expCompany = "Northern Express Logistics", expDates = "2020 – Present",
            expResp = "Execute 35+ timed commercial deliveries daily while maintaining accurate electronic vehicle logs.",
            expAch = "Recognized 3 consecutive years for 99.6% on-time delivery and 18% fuel efficiency savings.",
            eduDegree = "CPC Commercial Driver Certification", eduSchool = "UK Logistics Training Guild", eduDates = "2016"
        ),
        example(
            id = "designer", title = "Graphic & UX Designer", tag = "Design",
            templateId = "cre_teal_hexagon",
            fullName = "Charlotte White", role = "Senior Product & Brand Designer",
            city = "London", country = "UK", email = "charlotte.white@example.com", phone = "+44 20 7946 0821",
            summary = "Creative Product & Graphic Designer with 6 years shaping cohesive design systems, mobile interfaces, and high-converting brand identities from research wireframes to final production.",
            skills = listOf("Figma", "Adobe Illustrator", "Photoshop", "Design Systems", "UI/UX Prototyping", "Brand Typography"),
            expTitle = "Senior UI/UX Designer", expCompany = "Atelier Digital", expDates = "2022 – Present",
            expResp = "Own end-to-end product design across iOS, Android, and responsive web platforms.",
            expAch = "Redesigned checkout flow resulting in a 24% increase in user completion rate.",
            eduDegree = "B.A. Graphic & Communication Design", eduSchool = "University of the Arts London", eduDates = "2016 – 2019"
        ),
        example(
            id = "admin", title = "Administrative Assistant", tag = "Administration",
            templateId = "cla_heritage_navy",
            fullName = "Elena Morales", role = "Executive Administrative Assistant",
            city = "Madrid", country = "Spain", email = "elena.morales@example.com", phone = "+34 612 555 091",
            summary = "Highly organized Executive Assistant with 7 years supporting C-suite directors with calendar orchestration, board meeting minutes, travel logistics, and vendor invoicing.",
            skills = listOf("Executive Scheduling", "Microsoft Office 365", "Google Workspace", "Travel Coordination", "Expense Reporting", "Bilingual Correspondence"),
            expTitle = "Executive Assistant", expCompany = "Iberia Capital Partners", expDates = "2021 – Present",
            expResp = "Manage calendars for 3 managing partners, coordinate international travel, and prepare board decks.",
            expAch = "Streamlined office procurement workflows, reducing annual supply costs by 16%.",
            eduDegree = "Diploma in Business Administration", eduSchool = "Complutense University of Madrid", eduDates = "2015 – 2018"
        ),
        example(
            id = "construction", title = "Construction Specialist", tag = "Construction",
            templateId = "cre_baxter_amber",
            fullName = "Marco Silva", role = "Site Supervisor & Master Builder",
            city = "Lisbon", country = "Portugal", email = "marco.silva@example.com", phone = "+351 912 555 410",
            summary = "Hands-on Construction Site Supervisor with 11 years managing residential and commercial builds, blueprint reading, subcontractor safety compliance, and material scheduling.",
            skills = listOf("Blueprint Reading", "OSHA Site Safety", "Concrete & Masonry", "Crew Supervision", "Quality Control", "Material Estimation"),
            expTitle = "Construction Site Foreman", expCompany = "Tejo Obras & Engenharia", expDates = "2019 – Present",
            expResp = "Supervise crews of 25 tradespeople, conduct daily safety briefings, and inspect structural milestones.",
            expAch = "Maintained zero lost-time safety incidents across 6 consecutive multi-unit projects.",
            eduDegree = "Technical Certificate in Civil Construction", eduSchool = "CENFIC Lisbon", eduDates = "2012 – 2015"
        ),
        example(
            id = "customer_service", title = "Customer Service Agent", tag = "Support",
            templateId = "grad_bright_mint",
            fullName = "Amina Benali", role = "Senior Customer Experience Specialist",
            city = "Paris", country = "France", email = "amina.benali@example.com", phone = "+33 6 45 89 12 03",
            summary = "Empathetic, multilingual Customer Support Specialist with 5 years resolving technical and billing inquiries across phone, chat, and Zendesk with a 97% CSAT rating.",
            skills = listOf("Zendesk & Intercom", "Conflict Resolution", "Multilingual Support", "CRM Documentation", "SLA Management", "Active Listening"),
            expTitle = "Customer Support Lead", expCompany = "Veloce Commerce", expDates = "2022 – Present",
            expResp = "Resolve escalated customer tickets, write help-center guides, and coach new support agents.",
            expAch = "Cut average first-response time from 4 hours to 28 minutes.",
            eduDegree = "B.A. Applied Foreign Languages", eduSchool = "Sorbonne Nouvelle", eduDates = "2017 – 2020"
        ),
        example(
            id = "hospitality", title = "Hotel & Restaurant Staff", tag = "Hospitality",
            templateId = "ele_ivory_terracotta",
            fullName = "Luca Conti", role = "Hospitality & Front Office Supervisor",
            city = "Rome", country = "Italy", email = "luca.conti@example.com", phone = "+39 06 555 8892",
            summary = "Polished Hospitality Professional with 6 years in 4-star boutique hotels and fine dining service. Dedicated to memorable guest experiences, Opera PMS operations, and shift leadership.",
            skills = listOf("Guest Relations", "Opera PMS", "F&B Service", "Reservation Management", "Multilingual Hospitality", "Shift Supervision"),
            expTitle = "Front Desk & Guest Supervisor", expCompany = "Grand Hotel Aurelia", expDates = "2021 – Present",
            expResp = "Oversee VIP check-ins, concierge recommendations, and evening reception team coordination.",
            expAch = "Boosted TripAdvisor service rating from 4.4 to 4.9 stars within 12 months.",
            eduDegree = "Diploma in Hospitality & Tourism", eduSchool = "Istituto Alberghiero Roma", eduDates = "2016 – 2019"
        ),
        example(
            id = "freelancer", title = "Freelancer & Consultant", tag = "Independent",
            templateId = "cre_forest_amber",
            fullName = "Abigail Turner", role = "Independent Brand & Web Consultant",
            city = "Portland", country = "USA", email = "abigail.turner@example.com", phone = "+1 503 555 0164",
            summary = "Independent Creative Consultant with 7 years partnering with 40+ startups and small businesses to launch digital products, visual branding, and conversion-focused websites.",
            skills = listOf("Client Discovery", "Webflow & Figma", "Brand Strategy", "Project Scoping", "SEO Foundations", "Retainer Management"),
            expTitle = "Principal Freelance Consultant", expCompany = "Turner Studio (Self-Employed)", expDates = "2019 – Present",
            expResp = "Manage client proposals, creative sprints, invoicing, and responsive web launches end-to-end.",
            expAch = "Generated 80% repeat & referral business with 4.9/5 client satisfaction.",
            eduDegree = "B.F.A. Communication Design", eduSchool = "Pacific Northwest College of Art", eduDates = "2015 – 2019"
        ),
        example(
            id = "manager", title = "Operations Manager", tag = "Management",
            templateId = "exec_csuite_navy",
            fullName = "Brian T. Wayne", role = "Director of Business Operations",
            city = "Boston", country = "USA", email = "brian.wayne@example.com", phone = "+1 617 555 0133",
            summary = "Strategic Operations Leader with 10+ years scaling cross-functional teams, P&L optimization, and KPI governance across enterprise SaaS and consulting organizations.",
            skills = listOf("P&L Ownership", "Strategic Planning", "Cross-Functional Leadership", "Process Automation", "OKR Frameworks", "Vendor Negotiation"),
            expTitle = "Operations Director", expCompany = "Vanguard Solutions", expDates = "2020 – Present",
            expResp = "Direct a 32-person operations org, quarterly budgeting, and enterprise client SLA delivery.",
            expAch = "Expanded operating margin by 11% while scaling annual client throughput by 45%.",
            eduDegree = "Master of Business Administration (MBA)", eduSchool = "Boston University Questrom", eduDates = "2014 – 2016"
        ),
        example(
            id = "technician", title = "Field & IT Technician", tag = "Technical",
            templateId = "eu_brussels_blue",
            fullName = "Karim Haddad", role = "Industrial & Network Maintenance Technician",
            city = "Brussels", country = "Belgium", email = "karim.haddad@example.com", phone = "+32 2 555 0149",
            summary = "Certified Electro-Mechanical & Network Technician with 6 years diagnosing hardware faults, PLC equipment, and structured cabling with 99% uptime compliance.",
            skills = listOf("Preventive Maintenance", "PLC Troubleshooting", "Network Cabling", "Multimeter Diagnostics", "Safety Lockout/Tagout", "Technical Reporting"),
            expTitle = "Senior Maintenance Technician", expCompany = "EuroGrid Facilities", expDates = "2021 – Present",
            expResp = "Perform scheduled inspections, sensor calibration, and rapid emergency repairs across 3 plants.",
            expAch = "Decreased unplanned equipment downtime by 31% in 2025.",
            eduDegree = "Higher Technical Diploma in Electromechanics", eduSchool = "HE2B Brussels", eduDates = "2016 – 2019"
        ),
        example(
            id = "marketing", title = "Marketing Professional", tag = "Marketing",
            templateId = "mod_aurora_indigo",
            fullName = "Richard Sanchez", role = "Growth & Performance Marketing Manager",
            city = "New York", country = "USA", email = "richard.sanchez@example.com", phone = "+1 212 555 0187",
            summary = "Data-driven Marketing Manager with 7 years executing omnichannel acquisition campaigns, SEO content engines, and paid media budgets exceeding $1.2M annually.",
            skills = listOf("Performance Marketing", "SEO & SEM", "HubSpot & GA4", "Brand Positioning", "A/B Testing", "Campaign Attribution"),
            expTitle = "Marketing Manager", expCompany = "Borcelle Digital", expDates = "2022 – Present",
            expResp = "Plan quarterly demand-gen campaigns, optimize paid acquisition funnels, and lead 4 specialists.",
            expAch = "Lowered Customer Acquisition Cost (CAC) by 27% while doubling qualified MQL pipeline.",
            eduDegree = "M.S. Integrated Marketing", eduSchool = "New York University", eduDates = "2016 – 2018"
        )
    )

    private fun example(
        id: String,
        title: String,
        tag: String,
        templateId: String,
        fullName: String,
        role: String,
        city: String,
        country: String,
        email: String,
        phone: String,
        summary: String,
        skills: List<String>,
        expTitle: String,
        expCompany: String,
        expDates: String,
        expResp: String,
        expAch: String,
        eduDegree: String,
        eduSchool: String,
        eduDates: String
    ): ProfessionExample {
        val tmpl = TemplateCatalog.findById(templateId)
        val datesSplit = expDates.split("–").map { it.trim() }
        val start = datesSplit.getOrNull(0) ?: expDates
        val end = datesSplit.getOrNull(1) ?: ""
        val isCurrent = end.equals("Present", ignoreCase = true)
        return ProfessionExample(
            id = id,
            professionTitle = title,
            industryTag = tag,
            sampleSummaryOptions = listOf(
                summary,
                "Accomplished $role bringing proven expertise in ${skills.take(3).joinToString(", ")}. Committed to measurable excellence, collaborative teamwork, and continuous improvement."
            ),
            suggestedSkills = skills,
            templateId = templateId,
            buildSampleCv = {
                CvDocument(
                    id = UUID.randomUUID().toString(),
                    title = "$title Sample CV",
                    templateId = templateId,
                    isSampleExample = true,
                    personalInfo = PersonalInfo(
                        fullName = fullName,
                        professionalTitle = role,
                        email = email,
                        phone = phone,
                        city = city,
                        country = country,
                        linkedIn = "linkedin.com/in/${fullName.lowercase().replace(" ", "").replace(".", "").replace(",", "")}"
                    ),
                    summary = summary,
                    workExperience = listOf(
                        WorkExperienceItem(
                            jobTitle = expTitle,
                            companyName = expCompany,
                            location = "$city, $country",
                            startDate = start,
                            endDate = if (isCurrent) "" else end,
                            isCurrentlyWorking = isCurrent,
                            responsibilities = expResp,
                            achievements = expAch
                        )
                    ),
                    education = listOf(
                        EducationItem(
                            degree = eduDegree,
                            institution = eduSchool,
                            location = "$city, $country",
                            startDate = eduDates.substringBefore("–").trim(),
                            graduationDate = eduDates.substringAfter("–", eduDates).trim()
                        )
                    ),
                    skills = skills.mapIndexed { idx, s ->
                        SkillItem(
                            name = s,
                            category = if (idx < 4) SkillCategory.TECHNICAL else SkillCategory.PROFESSIONAL,
                            proficiency = if (idx < 3) 5 else 4
                        )
                    },
                    languages = listOf(
                        LanguageItem(language = "English", proficiency = LanguageProficiency.FLUENT, cefrLevel = CefrLevel.C1),
                        LanguageItem(language = "French", proficiency = LanguageProficiency.INTERMEDIATE, cefrLevel = CefrLevel.B1)
                    ),
                    customization = tmpl.customization
                )
            }
        )
    }
}
