package com.example.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import com.example.model.*
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.zip.Inflater
import java.util.zip.ZipInputStream
import kotlin.coroutines.resume

data class ImportedCvResult(
    val extractedRawText: String,
    val parsedCv: CvDocument,
    val extractionNotes: String
)

object CvImportEngine {

    suspend fun importFromUri(context: Context, uri: Uri, mimeTypeHint: String?): Result<ImportedCvResult> = withContext(Dispatchers.IO) {
        runCatching {
            val mime = mimeTypeHint ?: context.contentResolver.getType(uri).orEmpty()
            val name = uri.lastPathSegment.orEmpty().lowercase()

            val (rawText, note) = when {
                "text/plain" in mime || name.endsWith(".txt") -> {
                    val txt = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
                    txt to "Extracted directly from plain text file."
                }
                "wordprocessingml" in mime || name.endsWith(".docx") -> {
                    val txt = extractTextFromDocx(context, uri)
                    txt to "Extracted editable text paragraphs from DOCX document."
                }
                "pdf" in mime || name.endsWith(".pdf") -> {
                    val streamText = extractTextFromPdfBytes(context, uri)
                    if (streamText.length >= 60) {
                        streamText to "Extracted selectable text from PDF. Please review section grouping before saving."
                    } else {
                        val ocrText = ocrPdfPages(context, uri)
                        ocrText to "Scanned PDF detected — extracted via on-device OCR. Complex layouts or non-Latin scripts may require manual edits."
                    }
                }
                mime.startsWith("image/") || name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png") -> {
                    val bmp = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                        ?: error("Could not decode selected image.")
                    val ocrText = runMlKitOcr(bmp)
                    bmp.recycle()
                    ocrText to "Extracted via on-device OCR from image. Review extracted fields carefully before saving."
                }
                else -> {
                    val txt = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
                    txt to "Imported raw file text. Review and organize sections before saving."
                }
            }

            if (rawText.isBlank()) {
                error("No readable text could be extracted from this file. Try a clearer image or selectable PDF/DOCX.")
            }
            val parsed = parseTextIntoCv(rawText)
            ImportedCvResult(rawText, parsed, note)
        }
    }

    private fun extractTextFromDocx(context: Context, uri: Uri): String {
        val sb = StringBuilder()
        context.contentResolver.openInputStream(uri)?.use { stream ->
            ZipInputStream(stream).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    if (entry.name == "word/document.xml") {
                        val xmlBytes = zis.readBytes()
                        val parser = XmlPullParserFactory.newInstance().newPullParser()
                        parser.setInput(ByteArrayInputStream(xmlBytes), "UTF-8")
                        var eventType = parser.eventType
                        while (eventType != XmlPullParser.END_DOCUMENT) {
                            when (eventType) {
                                XmlPullParser.START_TAG -> if (parser.name == "t") {
                                    sb.append(parser.nextText())
                                }
                                XmlPullParser.END_TAG -> if (parser.name == "p") {
                                    sb.append("\n")
                                }
                            }
                            eventType = parser.next()
                        }
                        break
                    }
                    entry = zis.nextEntry
                }
            }
        }
        return sb.toString().trim()
    }

    private fun extractTextFromPdfBytes(context: Context, uri: Uri): String {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return ""
        val rawLatin = String(bytes, Charsets.ISO_8859_1)
        val extracted = StringBuilder()

        // Extract uncompressed & FlateDecode streams
        val streamRegex = Regex("stream\\r?\\n([\\s\\S]*?)\\r?\\nendstream")
        for (match in streamRegex.findAll(rawLatin)) {
            val streamData = match.groupValues[1].toByteArray(Charsets.ISO_8859_1)
            val contentText = tryDecompressFlate(streamData) ?: String(streamData, Charsets.ISO_8859_1)
            if ("BT" in contentText && ("Tj" in contentText || "TJ" in contentText)) {
                val tjRegex = Regex("\\(([^()]*?)\\)\\s*Tj")
                for (tj in tjRegex.findAll(contentText)) {
                    extracted.append(decodePdfEscapes(tj.groupValues[1])).append(' ')
                }
                val tjArrayRegex = Regex("\\[(.*?)\\]\\s*TJ")
                for (arr in tjArrayRegex.findAll(contentText)) {
                    val inner = Regex("\\(([^()]*?)\\)").findAll(arr.groupValues[1]).joinToString("") { decodePdfEscapes(it.groupValues[1]) }
                    if (inner.isNotBlank()) extracted.append(inner).append('\n')
                }
                extracted.append('\n')
            }
        }
        return extracted.toString().replace(Regex("[ \\t]+"), " ").replace(Regex("\\n{3,}"), "\n\n").trim()
    }

    private fun tryDecompressFlate(data: ByteArray): String? {
        return runCatching {
            val inflater = Inflater()
            inflater.setInput(data)
            val baos = ByteArrayOutputStream()
            val buf = ByteArray(4096)
            while (!inflater.finished()) {
                val count = inflater.inflate(buf)
                if (count == 0) break
                baos.write(buf, 0, count)
            }
            inflater.end()
            String(baos.toByteArray(), Charsets.UTF_8)
        }.getOrNull()
    }

    private fun decodePdfEscapes(s: String): String = s
        .replace("\\(", "(")
        .replace("\\)", ")")
        .replace("\\\\", "\\")
        .replace("\\n", "\n")

    private suspend fun ocrPdfPages(context: Context, uri: Uri): String {
        val tempFile = File(context.cacheDir, "import_scan_${System.currentTimeMillis()}.pdf")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(tempFile).use { output -> input.copyTo(output) }
        }
        val sb = StringBuilder()
        try {
            ParcelFileDescriptor.open(tempFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    val count = renderer.pageCount.coerceAtMost(4)
                    for (i in 0 until count) {
                        renderer.openPage(i).use { page ->
                            val bmp = Bitmap.createBitmap(page.width * 2, page.height * 2, Bitmap.Config.ARGB_8888)
                            bmp.eraseColor(android.graphics.Color.WHITE)
                            page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            val pageText = runMlKitOcr(bmp)
                            bmp.recycle()
                            sb.appendLine(pageText)
                        }
                    }
                }
            }
        } finally {
            tempFile.delete()
        }
        return sb.toString().trim()
    }

    private suspend fun runMlKitOcr(bitmap: Bitmap): String = suspendCancellableCoroutine { cont ->
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        val image = InputImage.fromBitmap(bitmap, 0)
        recognizer.process(image)
            .addOnSuccessListener { visionText ->
                cont.resume(visionText.text.orEmpty())
            }
            .addOnFailureListener {
                cont.resume("")
            }
    }

    fun parseTextIntoCv(rawText: String): CvDocument {
        val lines = rawText.lines().map { it.trim() }.filter { it.isNotBlank() }
        val email = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}").find(rawText)?.value.orEmpty()
        val phone = Regex("(?:\\+?\\d[\\d\\s().-]{7,}\\d)").find(rawText)?.value.orEmpty()
        val linkedIn = Regex("(?:https?://)?(?:www\\.)?linkedin\\.com/in/[A-Za-z0-9_-]+", RegexOption.IGNORE_CASE).find(rawText)?.value.orEmpty()
        val website = Regex("https?://(?!.*linkedin\\.com)\\S+", RegexOption.IGNORE_CASE).find(rawText)?.value.orEmpty()

        val nameGuess = lines.firstOrNull { !it.contains("@") && it.length in 3..50 } ?: "Imported Resume"
        val titleGuess = lines.drop(1).firstOrNull { !it.contains("@") && !it.any(Char::isDigit) && it.length in 3..60 }.orEmpty()

        val hasArabic = rawText.any { it in '\u0600'..'\u06FF' }
        val lang = when {
            hasArabic -> "ar"
            Regex("\\b(expérience|formation|compétences|profil)\\b", RegexOption.IGNORE_CASE).containsMatchIn(rawText) -> "fr"
            else -> "en"
        }

        // Split sections by common EN/FR/AR headers
        val summaryLines = mutableListOf<String>()
        val expLines = mutableListOf<String>()
        val eduLines = mutableListOf<String>()
        val skillLines = mutableListOf<String>()
        val langLines = mutableListOf<String>()

        var currentSection = "summary"
        for (line in lines.drop(2)) {
            val lower = line.lowercase()
            when {
                lower in listOf("summary", "profile", "about me", "objectif", "profil", "الملخص المهني", "نبذة") -> currentSection = "summary"
                "experience" in lower || "employment" in lower || "expérience" in lower || "الخبرة" in lower -> currentSection = "exp"
                "education" in lower || "academic" in lower || "formation" in lower || "التعليم" in lower -> currentSection = "edu"
                "skill" in lower || "compétence" in lower || "المهارات" in lower -> currentSection = "skills"
                "language" in lower || "langue" in lower || "اللغات" in lower -> currentSection = "langs"
                else -> when (currentSection) {
                    "summary" -> summaryLines.add(line)
                    "exp" -> expLines.add(line)
                    "edu" -> eduLines.add(line)
                    "skills" -> skillLines.add(line)
                    "langs" -> langLines.add(line)
                }
            }
        }

        val parsedSkills = skillLines
            .flatMap { it.split(",", "•", "|", "/") }
            .map { it.trim().removePrefix("-").trim() }
            .filter { it.length in 2..40 }
            .distinct()
            .take(16)
            .map { SkillItem(name = it, category = SkillCategory.TECHNICAL) }

        val parsedLangs = langLines
            .flatMap { it.split(",", "•", "|") }
            .map { it.trim() }
            .filter { it.length in 2..30 }
            .take(6)
            .map { LanguageItem(language = it.substringBefore("(").substringBefore("-").trim()) }

        val parsedExp = if (expLines.isNotEmpty()) {
            listOf(
                WorkExperienceItem(
                    jobTitle = expLines.firstOrNull().orEmpty(),
                    responsibilities = expLines.drop(1).joinToString("\n")
                )
            )
        } else emptyList()

        val parsedEdu = if (eduLines.isNotEmpty()) {
            listOf(
                EducationItem(
                    degree = eduLines.firstOrNull().orEmpty(),
                    institution = eduLines.getOrNull(1).orEmpty(),
                    description = eduLines.drop(2).joinToString("\n")
                )
            )
        } else emptyList()

        return CvDocument(
            id = UUID.randomUUID().toString(),
            title = "$nameGuess – Imported CV",
            resumeLanguage = lang,
            personalInfo = PersonalInfo(
                fullName = nameGuess,
                professionalTitle = titleGuess,
                email = email,
                phone = phone,
                linkedIn = linkedIn,
                website = website
            ),
            summary = summaryLines.joinToString(" ").take(600),
            workExperience = parsedExp,
            education = parsedEdu,
            skills = parsedSkills,
            languages = parsedLangs
        )
    }
}
