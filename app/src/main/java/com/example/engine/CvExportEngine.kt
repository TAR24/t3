package com.example.engine

import android.content.Context
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.localization.AppLocalization
import com.example.model.*
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object CvExportEngine {

    fun resolveTypeface(context: Context, fontFamilyId: String): Typeface {
        val resId = when (fontFamilyId) {
            "plus_jakarta_sans" -> R.font.plus_jakarta_sans
            "playfair_display" -> R.font.playfair_display
            "merriweather" -> R.font.merriweather
            "roboto" -> R.font.roboto
            "lato" -> R.font.lato
            "montserrat" -> R.font.montserrat
            "jetbrains_mono" -> R.font.jetbrains_mono
            "cairo" -> R.font.cairo
            else -> R.font.inter
        }
        return runCatching { ResourcesCompat.getFont(context, resId) }.getOrNull() ?: Typeface.SANS_SERIF
    }

    fun parseColorSafe(hex: String, fallback: Int = Color.parseColor("#0F1E3D")): Int {
        return runCatching { Color.parseColor(hex) }.getOrDefault(fallback)
    }

    /**
     * Generates a genuine multi-page selectable & searchable vector PDF using PdfDocument + StaticLayout.
     */
    fun generateCvPdfFile(
        context: Context,
        cv: CvDocument,
        fileName: String,
        selectedPages: Set<Int>? = null
    ): File {
        val outDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_").ifBlank { "CVora_Resume" }
        val outFile = File(outDir, if (safeName.endsWith(".pdf", true)) safeName else "$safeName.pdf")

        val fullPdfBytes = renderCvToPdfBytes(context, cv, selectedPages)
        FileOutputStream(outFile).use { it.write(fullPdfBytes) }
        return outFile
    }

    fun renderCvToPdfBytes(
        context: Context,
        cv: CvDocument,
        selectedPages: Set<Int>? = null
    ): ByteArray {
        val cust = cv.customization
        val pageWidth = cust.paperSize.widthPt
        val pageHeight = cust.paperSize.heightPt
        val margin = cust.pageMarginPt.coerceIn(16f, 52f)
        val isRtl = cv.resumeLanguage == "ar" || cv.personalInfo.fullName.any { it in '\u0600'..'\u06FF' }

        val primaryColor = parseColorSafe(cust.primaryColorHex, Color.parseColor("#0F1E3D"))
        val secondaryColor = parseColorSafe(cust.secondaryColorHex, Color.parseColor("#7C5CFF"))
        val bgColor = parseColorSafe(cust.backgroundColorHex, Color.WHITE)
        val baseTypeface = resolveTypeface(context, if (isRtl && cust.fontFamilyId != "cairo") "cairo" else cust.fontFamilyId)
        val boldTypeface = Typeface.create(baseTypeface, Typeface.BOLD)

        val blocks = buildOrderedRenderBlocks(cv)
        val hasSidebar = cust.columnLayout == ColumnLayout.LEFT_SIDEBAR || cust.columnLayout == ColumnLayout.RIGHT_SIDEBAR
        val sidebarWidth = if (hasSidebar) pageWidth * 0.31f else 0f

        val pdf = PdfDocument()
        val fontScale = cust.fontSizeScale.coerceIn(0.8f, 1.25f) *
            if (cust.pageOverflowMode == PageOverflowMode.ONE_PAGE_COMPACT) 0.90f else 1.0f
        val lineSpacingMult = cust.lineSpacing.coerceIn(1.05f, 1.8f)

        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = baseTypeface
            textSize = 9.5f * fontScale
            color = Color.parseColor("#1F2937")
        }
        val mutedPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = baseTypeface
            textSize = 8.5f * fontScale
            color = Color.parseColor("#4B5563")
        }
        val headingPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldTypeface
            textSize = 11f * fontScale
            color = primaryColor
        }
        val subHeadingPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldTypeface
            textSize = 10f * fontScale
            color = Color.parseColor("#111827")
        }

        // Partition blocks into main column vs sidebar if sidebar layout is active
        val sidebarKeys = if (hasSidebar) setOf("contact", "skills", "languages", "HOBBIES", "DRIVING_LICENSE") else emptySet()
        val mainBlocks = blocks.filter { !hasSidebar || it.key !in sidebarKeys }
        val sideBlocks = blocks.filter { hasSidebar && it.key in sidebarKeys }

        // Render pages sequentially with automatic overflow management
        var pageIndex = 1
        var currentPage = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageIndex).create())
        var canvas = currentPage.canvas

        fun drawPageChrome(c: Canvas, pNum: Int) {
            c.drawColor(bgColor)
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            when (cust.pageBorderStyle) {
                PageBorderStyle.SUBTLE_FRAME -> {
                    borderPaint.style = Paint.Style.STROKE
                    borderPaint.strokeWidth = 1.2f
                    borderPaint.color = Color.parseColor("#CBD5E1")
                    c.drawRect(14f, 14f, pageWidth - 14f, pageHeight - 14f, borderPaint)
                }
                PageBorderStyle.DOUBLE_CLASSIC -> {
                    borderPaint.style = Paint.Style.STROKE
                    borderPaint.strokeWidth = 1.5f
                    borderPaint.color = primaryColor
                    c.drawRect(12f, 12f, pageWidth - 12f, pageHeight - 12f, borderPaint)
                    borderPaint.strokeWidth = 0.6f
                    c.drawRect(16f, 16f, pageWidth - 16f, pageHeight - 16f, borderPaint)
                }
                PageBorderStyle.TOP_ACCENT_BAR -> {
                    borderPaint.style = Paint.Style.FILL
                    borderPaint.color = primaryColor
                    c.drawRect(0f, 0f, pageWidth.toFloat(), 8f, borderPaint)
                    borderPaint.color = secondaryColor
                    c.drawRect(0f, 8f, pageWidth * 0.35f, 11f, borderPaint)
                }
                PageBorderStyle.NONE -> Unit
            }

            if (hasSidebar && pNum == 1) {
                val sidePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primaryColor }
                val isLeft = if (isRtl) cust.columnLayout != ColumnLayout.LEFT_SIDEBAR else cust.columnLayout == ColumnLayout.LEFT_SIDEBAR
                val sx = if (isLeft) 0f else pageWidth - sidebarWidth
                c.drawRect(sx, 0f, sx + sidebarWidth, pageHeight.toFloat(), sidePaint)
            }
        }

        drawPageChrome(canvas, pageIndex)

        var mainY = margin
        val isSidebarLeft = hasSidebar && (if (isRtl) cust.columnLayout != ColumnLayout.LEFT_SIDEBAR else cust.columnLayout == ColumnLayout.LEFT_SIDEBAR)
        val mainLeft = if (hasSidebar && isSidebarLeft) sidebarWidth + margin * 0.85f else margin
        val mainRight = if (hasSidebar && !isSidebarLeft) pageWidth - sidebarWidth - margin * 0.85f else pageWidth - margin
        val mainWidth = (mainRight - mainLeft).coerceAtLeast(180f)

        // Draw Header on Page 1
        mainY = drawPdfHeader(
            context = context,
            canvas = canvas,
            cv = cv,
            pageWidth = pageWidth.toFloat(),
            mainLeft = mainLeft,
            mainWidth = mainWidth,
            sidebarWidth = sidebarWidth,
            isSidebarLeft = isSidebarLeft,
            hasSidebar = hasSidebar,
            primaryColor = primaryColor,
            secondaryColor = secondaryColor,
            baseTypeface = baseTypeface,
            boldTypeface = boldTypeface,
            fontScale = fontScale,
            margin = margin,
            isRtl = isRtl
        )

        // Draw Sidebar Content on Page 1
        if (hasSidebar) {
            val sideX = if (isSidebarLeft) 16f else (pageWidth - sidebarWidth + 16f)
            val sideContentWidth = (sidebarWidth - 32f).coerceAtLeast(100f)
            val headerOffset = if (cust.headerDesign == HeaderDesign.FULL_BANNER_DARK || cust.headerDesign == HeaderDesign.RIBBON_EXECUTIVE) 118f else if (cust.showPhoto && !cv.personalInfo.photoPath.isNullOrBlank()) 128f else 28f
            var sideY = headerOffset
            val sideHeadingPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = boldTypeface
                textSize = 9.5f * fontScale
                color = if (isColorLight(primaryColor)) Color.parseColor("#111827") else Color.WHITE
            }
            val sideBodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = baseTypeface
                textSize = 8.5f * fontScale
                color = if (isColorLight(primaryColor)) Color.parseColor("#374151") else Color.parseColor("#E2E8F0")
            }

            // Contact block in sidebar
            sideY = drawContactSidebar(canvas, cv, sideX, sideY, sideContentWidth, sideHeadingPaint, sideBodyPaint, secondaryColor, isRtl)
            for (block in sideBlocks) {
                if (sideY > pageHeight - 40f) break
                sideY = drawRenderBlock(
                    canvas = canvas,
                    block = block,
                    x = sideX,
                    y = sideY,
                    width = sideContentWidth,
                    headingPaint = sideHeadingPaint,
                    subHeadingPaint = sideHeadingPaint,
                    bodyPaint = sideBodyPaint,
                    mutedPaint = sideBodyPaint,
                    primaryColor = secondaryColor,
                    secondaryColor = secondaryColor,
                    sectionTitleStyle = SectionTitleStyle.MINIMAL_RULE,
                    dividerStyle = DividerStyle.SOLID_THIN,
                    lineSpacingMult = lineSpacingMult,
                    paragraphSpacing = cust.paragraphSpacing,
                    isRtl = isRtl,
                    onDarkSurface = !isColorLight(primaryColor)
                ) + cust.sectionSpacing * 0.8f
            }
        } else {
            // Single/two-column contact strip below header if not sidebar
            mainY = drawContactStrip(canvas, cv, mainLeft, mainY, mainWidth, mutedPaint, secondaryColor, isRtl)
        }

        val bottomLimit = pageHeight - margin - (if (cust.showPageNumbers) 18f else 0f)

        for (block in mainBlocks) {
            if (block.pageBreakBefore && mainY > margin + 60f && cust.pageOverflowMode != PageOverflowMode.ONE_PAGE_COMPACT) {
                if (cust.showPageNumbers) drawPageNumber(canvas, pageIndex, pageWidth.toFloat(), pageHeight.toFloat(), mutedPaint)
                pdf.finishPage(currentPage)
                pageIndex++
                currentPage = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageIndex).create())
                canvas = currentPage.canvas
                drawPageChrome(canvas, pageIndex)
                mainY = margin
            }

            val estimatedHeight = measureBlockHeight(block, mainWidth, headingPaint, subHeadingPaint, bodyPaint, mutedPaint, lineSpacingMult, cust.paragraphSpacing, isRtl)
            if (mainY + estimatedHeight > bottomLimit && mainY > margin + 40f && cust.pageOverflowMode != PageOverflowMode.ONE_PAGE_COMPACT) {
                if (cust.showPageNumbers) drawPageNumber(canvas, pageIndex, pageWidth.toFloat(), pageHeight.toFloat(), mutedPaint)
                pdf.finishPage(currentPage)
                pageIndex++
                currentPage = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageIndex).create())
                canvas = currentPage.canvas
                drawPageChrome(canvas, pageIndex)
                mainY = margin
            }

            mainY = drawRenderBlock(
                canvas = canvas,
                block = block,
                x = if (hasSidebar && pageIndex > 1) margin else mainLeft,
                y = mainY,
                width = if (hasSidebar && pageIndex > 1) (pageWidth - margin * 2) else mainWidth,
                headingPaint = headingPaint,
                subHeadingPaint = subHeadingPaint,
                bodyPaint = bodyPaint,
                mutedPaint = mutedPaint,
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                sectionTitleStyle = cust.sectionTitleStyle,
                dividerStyle = cust.dividerStyle,
                lineSpacingMult = lineSpacingMult,
                paragraphSpacing = cust.paragraphSpacing,
                isRtl = isRtl,
                onDarkSurface = false
            ) + cust.sectionSpacing
        }

        if (cust.showPageNumbers) {
            drawPageNumber(canvas, pageIndex, pageWidth.toFloat(), pageHeight.toFloat(), mutedPaint)
        }
        pdf.finishPage(currentPage)

        val baos = ByteArrayOutputStream()
        pdf.writeTo(baos)
        pdf.close()

        // If selectedPages was passed, filter pages if needed by re-writing? PdfDocument already only creates pages sequentially;
        // if selectedPages is specified for image export we filter during PdfRenderer, and for PDF we can render only selected or full.
        return baos.toByteArray()
    }

    /**
     * Renders PDF pages to crisp JPG or PNG files at requested DPI & quality.
     */
    fun generateCvImageFiles(
        context: Context,
        cv: CvDocument,
        fileNamePrefix: String,
        format: ExportFormat,
        qualityPercent: Int = 92,
        dpiScale: Float = 2.5f,
        selectedPages: Set<Int>? = null
    ): List<File> {
        val tempPdf = generateCvPdfFile(context, cv, "${fileNamePrefix}_tmp")
        val outDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val resultFiles = mutableListOf<File>()
        val ext = if (format == ExportFormat.PNG) "png" else "jpg"
        val compressFormat = if (format == ExportFormat.PNG) Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG

        ParcelFileDescriptor.open(tempPdf, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
            PdfRenderer(pfd).use { renderer ->
                for (i in 0 until renderer.pageCount) {
                    val pageNum = i + 1
                    if (selectedPages != null && pageNum !in selectedPages) continue
                    renderer.openPage(i).use { page ->
                        val w = (page.width * dpiScale).toInt().coerceAtLeast(600)
                        val h = (page.height * dpiScale).toInt().coerceAtLeast(800)
                        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                        bmp.eraseColor(Color.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
                        val outFile = File(outDir, "${fileNamePrefix}_p$pageNum.$ext")
                        FileOutputStream(outFile).use { fos ->
                            bmp.compress(compressFormat, qualityPercent.coerceIn(50, 100), fos)
                        }
                        bmp.recycle()
                        resultFiles.add(outFile)
                    }
                }
            }
        }
        tempPdf.delete()
        return resultFiles
    }

    /**
     * Generates a genuine, editable Microsoft Word .docx OOXML document (not embedded screenshots!).
     */
    fun generateCvDocxFile(context: Context, cv: CvDocument, fileName: String): File {
        val outDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_").ifBlank { "CVora_Resume" }
        val outFile = File(outDir, if (safeName.endsWith(".docx", true)) safeName else "$safeName.docx")
        return writeCvDocxToFile(cv, outFile)
    }

    fun writeCvDocxToFile(cv: CvDocument, outFile: File): File {
        outFile.parentFile?.mkdirs()

        val isRtl = cv.resumeLanguage == "ar" || cv.personalInfo.fullName.any { it in '\u0600'..'\u06FF' }
        val primaryHex = cv.customization.primaryColorHex.removePrefix("#").take(6).padStart(6, '0')
        val secondaryHex = cv.customization.secondaryColorHex.removePrefix("#").take(6).padStart(6, '0')
        val bidiTag = if (isRtl) "<w:bidi/>" else ""

        fun esc(text: String): String = text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")

        fun paragraph(
            text: String,
            bold: Boolean = false,
            sizeHalfPt: Int = 20,
            colorHex: String = "1F2937",
            spaceAfter: Int = 80,
            borderBottomColor: String? = null
        ): String {
            val bTag = if (bold) "<w:b/>" else ""
            val pBdr = if (borderBottomColor != null) {
                """<w:pBdr><w:bottom w:val="single" w:sz="8" w:space="4" w:color="$borderBottomColor"/></w:pBdr>"""
            } else ""
            return """
                <w:p>
                    <w:pPr>$bidiTag$pBdr<w:spacing w:after="$spaceAfter"/></w:pPr>
                    <w:r>
                        <w:rPr>$bTag<w:color w:val="$colorHex"/><w:sz w:val="$sizeHalfPt"/><w:szCs w:val="$sizeHalfPt"/></w:rPr>
                        <w:t xml:space="preserve">${esc(text)}</w:t>
                    </w:r>
                </w:p>
            """.trimIndent()
        }

        val bodyXml = StringBuilder()
        bodyXml.append(paragraph(cv.personalInfo.fullName.ifBlank { cv.title }, bold = true, sizeHalfPt = 40, colorHex = primaryHex, spaceAfter = 40))
        if (cv.personalInfo.professionalTitle.isNotBlank()) {
            bodyXml.append(paragraph(cv.personalInfo.professionalTitle, bold = false, sizeHalfPt = 24, colorHex = secondaryHex, spaceAfter = 80))
        }
        val contactParts = listOf(
            cv.personalInfo.email,
            cv.personalInfo.phone,
            listOf(cv.personalInfo.city, cv.personalInfo.country).filter { it.isNotBlank() }.joinToString(", "),
            cv.personalInfo.linkedIn,
            cv.personalInfo.website
        ).filter { it.isNotBlank() }
        if (contactParts.isNotEmpty()) {
            bodyXml.append(paragraph(contactParts.joinToString("  |  "), sizeHalfPt = 18, colorHex = "4B5563", spaceAfter = 140))
        }

        val blocks = buildOrderedRenderBlocks(cv)
        for (block in blocks) {
            bodyXml.append(paragraph(block.heading, bold = true, sizeHalfPt = 24, colorHex = primaryHex, spaceAfter = 80, borderBottomColor = secondaryHex))
            for (item in block.items) {
                if (item.title.isNotBlank()) {
                    val headerLine = if (item.meta.isNotBlank()) "${item.title} — ${item.meta}" else item.title
                    bodyXml.append(paragraph(headerLine, bold = true, sizeHalfPt = 21, colorHex = "111827", spaceAfter = 30))
                }
                if (item.subtitle.isNotBlank()) {
                    bodyXml.append(paragraph(item.subtitle, bold = false, sizeHalfPt = 19, colorHex = "4B5563", spaceAfter = 40))
                }
                for (line in item.lines) {
                    if (line.isNotBlank()) {
                        bodyXml.append(paragraph(line, sizeHalfPt = 19, colorHex = "1F2937", spaceAfter = 40))
                    }
                }
            }
        }

        val documentXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
  <w:body>
    $bodyXml
    <w:sectPr>
      <w:pgSz w:w="${if (cv.customization.paperSize == PaperSize.A4) 11906 else 12240}" w:h="${if (cv.customization.paperSize == PaperSize.A4) 16838 else 15840}"/>
      <w:pgMar w:top="1080" w:right="1080" w:bottom="1080" w:left="1080"/>
    </w:sectPr>
  </w:body>
</w:document>"""

        val contentTypesXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
</Types>"""

        val relsXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
</Relationships>"""

        ZipOutputStream(FileOutputStream(outFile)).use { zos ->
            fun addEntry(path: String, content: String) {
                zos.putNextEntry(ZipEntry(path))
                zos.write(content.toByteArray(Charsets.UTF_8))
                zos.closeEntry()
            }
            addEntry("[Content_Types].xml", contentTypesXml)
            addEntry("_rels/.rels", relsXml)
            addEntry("word/document.xml", documentXml)
        }
        return outFile
    }

    fun generateCvHtmlFile(context: Context, cv: CvDocument, fileName: String): File {
        val outDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_").ifBlank { "CVora_Resume" }
        val outFile = File(outDir, if (safeName.endsWith(".html", true)) safeName else "$safeName.html")
        outFile.writeText(buildCvHtml(cv), Charsets.UTF_8)
        return outFile
    }

    fun buildCvHtml(cv: CvDocument): String {
        val isRtl = cv.resumeLanguage == "ar"
        val dirAttr = if (isRtl) "rtl" else "ltr"
        val primary = cv.customization.primaryColorHex
        val secondary = cv.customization.secondaryColorHex
        val blocks = buildOrderedRenderBlocks(cv)

        return buildString {
            appendLine("<!DOCTYPE html><html lang=\"${cv.resumeLanguage}\" dir=\"$dirAttr\"><head><meta charset=\"UTF-8\">")
            appendLine("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">")
            appendLine("<title>${escapeHtml(cv.personalInfo.fullName.ifBlank { cv.title })}</title>")
            appendLine("<style>body{font-family:system-ui,-apple-system,sans-serif;max-width:800px;margin:32px auto;padding:32px;color:#1f2937;background:${cv.customization.backgroundColorHex};line-height:1.5}")
            appendLine("h1{color:$primary;margin:0 0 4px} .role{color:$secondary;font-size:18px;margin-bottom:12px} .contact{color:#4b5563;font-size:13px;margin-bottom:24px}")
            appendLine("h2{color:$primary;border-bottom:2px solid $secondary;padding-bottom:4px;margin-top:24px;font-size:15px;letter-spacing:.05em}")
            appendLine(".item{margin-bottom:14px} .item-title{font-weight:700} .item-meta{color:#6b7280;font-size:13px}</style></head><body>")
            appendLine("<h1>${escapeHtml(cv.personalInfo.fullName.ifBlank { cv.title })}</h1>")
            if (cv.personalInfo.professionalTitle.isNotBlank()) appendLine("<div class=\"role\">${escapeHtml(cv.personalInfo.professionalTitle)}</div>")
            val contact = listOf(cv.personalInfo.email, cv.personalInfo.phone, cv.personalInfo.city, cv.personalInfo.country, cv.personalInfo.linkedIn).filter { it.isNotBlank() }
            if (contact.isNotEmpty()) appendLine("<div class=\"contact\">${escapeHtml(contact.joinToString(" • "))}</div>")
            for (b in blocks) {
                appendLine("<h2>${escapeHtml(b.heading)}</h2>")
                for (it in b.items) {
                    appendLine("<div class=\"item\">")
                    if (it.title.isNotBlank()) appendLine("<div class=\"item-title\">${escapeHtml(it.title)} ${if (it.meta.isNotBlank()) "<span class=\"item-meta\">(${escapeHtml(it.meta)})</span>" else ""}</div>")
                    if (it.subtitle.isNotBlank()) appendLine("<div class=\"item-meta\">${escapeHtml(it.subtitle)}</div>")
                    for (l in it.lines) appendLine("<div>${escapeHtml(l)}</div>")
                    appendLine("</div>")
                }
            }
            appendLine("</body></html>")
        }
    }

    fun generateCvTxtFile(context: Context, cv: CvDocument, fileName: String): File {
        val outDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_").ifBlank { "CVora_Resume" }
        val outFile = File(outDir, if (safeName.endsWith(".txt", true)) safeName else "$safeName.txt")
        outFile.writeText(cvToPlainText(cv), Charsets.UTF_8)
        return outFile
    }

    fun cvToPlainText(cv: CvDocument): String = buildString {
        appendLine(cv.personalInfo.fullName.ifBlank { cv.title })
        if (cv.personalInfo.professionalTitle.isNotBlank()) appendLine(cv.personalInfo.professionalTitle)
        val contact = listOf(cv.personalInfo.email, cv.personalInfo.phone, cv.personalInfo.city, cv.personalInfo.country, cv.personalInfo.linkedIn, cv.personalInfo.website).filter { it.isNotBlank() }
        if (contact.isNotEmpty()) appendLine(contact.joinToString(" | "))
        appendLine()
        for (block in buildOrderedRenderBlocks(cv)) {
            appendLine("=== ${block.heading} ===")
            for (item in block.items) {
                if (item.title.isNotBlank()) appendLine(listOf(item.title, item.meta).filter { it.isNotBlank() }.joinToString(" — "))
                if (item.subtitle.isNotBlank()) appendLine(item.subtitle)
                item.lines.forEach { if (it.isNotBlank()) appendLine(it) }
                appendLine()
            }
        }
    }

    fun printPdfFile(context: Context, pdfFile: File, jobName: String) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder(jobName)
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                runCatching {
                    pdfFile.inputStream().use { input ->
                        FileOutputStream(destination.fileDescriptor).use { output ->
                            input.copyTo(output)
                        }
                    }
                }.onSuccess {
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                }.onFailure {
                    callback.onWriteFailed(it.message)
                }
            }
        }
        printManager.print(jobName, adapter, PrintAttributes.Builder().build())
    }

    // Cover Letter Exports
    fun generateCoverLetterPdf(context: Context, cl: CoverLetterDocument, fileName: String): File {
        val outDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_").ifBlank { "CVora_CoverLetter" }
        val outFile = File(outDir, if (safeName.endsWith(".pdf", true)) safeName else "$safeName.pdf")

        val pdf = PdfDocument()
        val w = cl.paperSize.widthPt
        val h = cl.paperSize.heightPt
        val page = pdf.startPage(PdfDocument.PageInfo.Builder(w, h, 1).create())
        val canvas = page.canvas
        canvas.drawColor(Color.WHITE)

        val primary = parseColorSafe(cl.primaryColorHex)
        val secondary = parseColorSafe(cl.secondaryColorHex, Color.parseColor("#7C5CFF"))
        val typeface = resolveTypeface(context, if (cl.language == "ar") "cairo" else cl.fontFamilyId)
        val boldTypeface = Typeface.create(typeface, Typeface.BOLD)

        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary }
        canvas.drawRect(0f, 0f, w.toFloat(), 96f, headerPaint)
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondary }
        canvas.drawRect(0f, 96f, w.toFloat(), 100f, accentPaint)

        val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = boldTypeface
            textSize = 20f
            color = Color.WHITE
        }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            textSize = 11f
            color = Color.parseColor("#E2E8F0")
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            textSize = 10.5f
            color = Color.parseColor("#1F2937")
        }
        val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            textSize = 9.5f
            color = Color.parseColor("#4B5563")
        }

        val isRtl = cl.language == "ar"
        var y = 26f
        y = drawStaticText(canvas, cl.applicantName.ifBlank { cl.title }, 36f, y, w - 72f, namePaint, 1.2f, isRtl) + 4f
        val subLine = listOf(cl.applicantTitle, cl.applicantEmail, cl.applicantPhone).filter { it.isNotBlank() }.joinToString("  •  ")
        if (subLine.isNotBlank()) drawStaticText(canvas, subLine, 36f, y, w - 72f, titlePaint, 1.2f, isRtl)

        var bodyY = 128f
        if (cl.dateText.isNotBlank()) bodyY = drawStaticText(canvas, cl.dateText, 36f, bodyY, w - 72f, metaPaint, 1.3f, isRtl) + 10f
        val recipient = listOfNotNull(
            cl.hiringManagerName.takeIf { it.isNotBlank() },
            cl.companyName.takeIf { it.isNotBlank() },
            cl.companyAddress.takeIf { it.isNotBlank() }
        ).joinToString("\n")
        if (recipient.isNotBlank()) bodyY = drawStaticText(canvas, recipient, 36f, bodyY, w - 72f, metaPaint, 1.35f, isRtl) + 14f
        if (cl.jobTitle.isNotBlank()) bodyY = drawStaticText(canvas, "Re: ${cl.jobTitle}", 36f, bodyY, w - 72f, TextPaint(bodyPaint).apply { this.typeface = boldTypeface }, 1.3f, isRtl) + 12f

        val paragraphs = listOf(
            cl.openingParagraph,
            cl.experienceParagraph,
            cl.motivationParagraph,
            cl.skillsParagraph,
            cl.closingParagraph
        ).filter { it.isNotBlank() }
        for (p in paragraphs) {
            bodyY = drawStaticText(canvas, p, 36f, bodyY, w - 72f, bodyPaint, 1.45f, isRtl) + 12f
        }
        if (cl.signatureName.isNotBlank()) {
            bodyY += 8f
            drawStaticText(canvas, cl.signatureName, 36f, bodyY, w - 72f, TextPaint(bodyPaint).apply { this.typeface = boldTypeface }, 1.3f, isRtl)
        }

        pdf.finishPage(page)
        FileOutputStream(outFile).use { pdf.writeTo(it) }
        pdf.close()
        return outFile
    }

    fun generateCoverLetterDocx(context: Context, cl: CoverLetterDocument, fileName: String): File {
        val outDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_").ifBlank { "CVora_CoverLetter" }
        val outFile = File(outDir, if (safeName.endsWith(".docx", true)) safeName else "$safeName.docx")
        val bidi = if (cl.language == "ar") "<w:bidi/>" else ""
        fun esc(t: String) = t.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
        fun p(t: String, bold: Boolean = false, sz: Int = 22) =
            """<w:p><w:pPr>$bidi<w:spacing w:after="140"/></w:pPr><w:r><w:rPr>${if (bold) "<w:b/>" else ""}<w:sz w:val="$sz"/></w:rPr><w:t xml:space="preserve">${esc(t)}</w:t></w:r></w:p>"""

        val paras = buildString {
            append(p(cl.applicantName.ifBlank { cl.title }, bold = true, sz = 32))
            val contact = listOf(cl.applicantTitle, cl.applicantEmail, cl.applicantPhone, cl.applicantAddress).filter { it.isNotBlank() }.joinToString(" | ")
            if (contact.isNotBlank()) append(p(contact, sz = 18))
            if (cl.dateText.isNotBlank()) append(p(cl.dateText, sz = 20))
            if (cl.companyName.isNotBlank()) append(p(listOf(cl.hiringManagerName, cl.companyName, cl.companyAddress).filter { it.isNotBlank() }.joinToString(", "), sz = 20))
            if (cl.jobTitle.isNotBlank()) append(p("Subject: Application for ${cl.jobTitle}", bold = true, sz = 22))
            listOf(cl.openingParagraph, cl.experienceParagraph, cl.motivationParagraph, cl.skillsParagraph, cl.closingParagraph)
                .filter { it.isNotBlank() }
                .forEach { append(p(it)) }
            if (cl.signatureName.isNotBlank()) append(p(cl.signatureName, bold = true))
        }
        val docXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"><w:body>$paras</w:body></w:document>"""
        val ctXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-officedocument.relationships+xml"/><Default Extension="xml" ContentType="application/xml"/><Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/></Types>"""
        val relsXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/></Relationships>"""
        ZipOutputStream(FileOutputStream(outFile)).use { zos ->
            listOf("[Content_Types].xml" to ctXml, "_rels/.rels" to relsXml, "word/document.xml" to docXml).forEach { (path, txt) ->
                zos.putNextEntry(ZipEntry(path)); zos.write(txt.toByteArray()); zos.closeEntry()
            }
        }
        return outFile
    }

    // Internal Layout Block Builder (Empty sections are ALWAYS excluded!)
    data class RenderItem(val title: String = "", val subtitle: String = "", val meta: String = "", val lines: List<String> = emptyList())
    data class RenderBlock(val key: String, val heading: String, val items: List<RenderItem>, val pageBreakBefore: Boolean = false)

    fun buildOrderedRenderBlocks(cv: CvDocument): List<RenderBlock> {
        val lang = cv.resumeLanguage
        val result = mutableListOf<RenderBlock>()
        val sortedConfigs = cv.sectionConfigs.sortedBy { it.orderIndex }

        for (cfg in sortedConfigs) {
            if (!cfg.isVisible) continue
            when (cfg.key) {
                "summary" -> if (cv.summary.isNotBlank()) {
                    result.add(RenderBlock("summary", AppLocalization.sectionTitle("summary", lang, cfg.customTitle), listOf(RenderItem(lines = listOf(cv.summary))), cfg.pageBreakBefore))
                }
                "experience" -> {
                    val valid = cv.workExperience.filter { it.jobTitle.isNotBlank() || it.companyName.isNotBlank() || it.responsibilities.isNotBlank() }
                    if (valid.isNotEmpty()) {
                        val items = valid.map { exp ->
                            val dates = listOf(exp.startDate, if (exp.isCurrentlyWorking) "Present" else exp.endDate).filter { it.isNotBlank() }.joinToString(" – ")
                            val lines = buildList {
                                exp.responsibilities.lines().map { it.trim() }.filter { it.isNotBlank() }.forEach {
                                    add(if (it.startsWith("•") || it.startsWith("-")) it else "• $it")
                                }
                                exp.achievements.lines().map { it.trim() }.filter { it.isNotBlank() }.forEach {
                                    add(if (it.startsWith("•") || it.startsWith("-")) it else "• $it")
                                }
                            }
                            RenderItem(
                                title = exp.jobTitle,
                                subtitle = listOf(exp.companyName, exp.location).filter { it.isNotBlank() }.joinToString(" · "),
                                meta = dates,
                                lines = lines
                            )
                        }
                        result.add(RenderBlock("experience", AppLocalization.sectionTitle("experience", lang, cfg.customTitle), items, cfg.pageBreakBefore))
                    }
                }
                "education" -> {
                    val valid = cv.education.filter { it.degree.isNotBlank() || it.institution.isNotBlank() }
                    if (valid.isNotEmpty()) {
                        val items = valid.map { edu ->
                            val dates = listOf(edu.startDate, edu.graduationDate).filter { it.isNotBlank() }.joinToString(" – ")
                            RenderItem(
                                title = listOf(edu.degree, edu.fieldOfStudy).filter { it.isNotBlank() }.joinToString(" — "),
                                subtitle = listOf(edu.institution, edu.location).filter { it.isNotBlank() }.joinToString(" · "),
                                meta = dates,
                                lines = listOf(edu.description, edu.achievements).filter { it.isNotBlank() }
                            )
                        }
                        result.add(RenderBlock("education", AppLocalization.sectionTitle("education", lang, cfg.customTitle), items, cfg.pageBreakBefore))
                    }
                }
                "skills" -> {
                    val valid = cv.skills.filter { it.name.isNotBlank() }
                    if (valid.isNotEmpty()) {
                        val items = valid.map { sk ->
                            val dots = if (sk.showProficiency) "  (${"●".repeat(sk.proficiency)}${"○".repeat((5 - sk.proficiency).coerceAtLeast(0))})" else ""
                            RenderItem(lines = listOf("• ${sk.name}$dots"))
                        }
                        result.add(RenderBlock("skills", AppLocalization.sectionTitle("skills", lang, cfg.customTitle), items, cfg.pageBreakBefore))
                    }
                }
                "languages" -> {
                    val valid = cv.languages.filter { it.language.isNotBlank() }
                    if (valid.isNotEmpty()) {
                        val items = valid.map { lg ->
                            RenderItem(lines = listOf("• ${lg.language} — ${lg.proficiency.label} (${lg.cefrLevel.code})"))
                        }
                        result.add(RenderBlock("languages", AppLocalization.sectionTitle("languages", lang, cfg.customTitle), items, cfg.pageBreakBefore))
                    }
                }
                else -> {
                    val extra = cv.additionalSections.firstOrNull { it.id == cfg.key }
                    if (extra != null && extra.isVisible) {
                        val validEntries = extra.entries.filter { it.title.isNotBlank() || it.subtitle.isNotBlank() || it.description.isNotBlank() }
                        if (validEntries.isNotEmpty()) {
                            val heading = cfg.customTitle?.takeIf { it.isNotBlank() }
                                ?: extra.customTitle.takeIf { it.isNotBlank() }
                                ?: AppLocalization.sectionTitle(extra.type.name, lang)
                            val items = validEntries.map { en ->
                                RenderItem(
                                    title = en.title,
                                    subtitle = en.subtitle,
                                    meta = en.dateRange,
                                    lines = en.description.lines().filter { it.isNotBlank() }
                                )
                            }
                            result.add(RenderBlock(extra.type.name, heading, items, cfg.pageBreakBefore || extra.pageBreakBefore))
                        }
                    }
                }
            }
        }
        return result
    }

    private fun drawPdfHeader(
        context: Context,
        canvas: Canvas,
        cv: CvDocument,
        pageWidth: Float,
        mainLeft: Float,
        mainWidth: Float,
        sidebarWidth: Float,
        isSidebarLeft: Boolean,
        hasSidebar: Boolean,
        primaryColor: Int,
        secondaryColor: Int,
        baseTypeface: Typeface,
        boldTypeface: Typeface,
        fontScale: Float,
        margin: Float,
        isRtl: Boolean
    ): Float {
        val cust = cv.customization
        val nameText = cv.personalInfo.fullName.ifBlank { cv.title }
        val roleText = cv.personalInfo.professionalTitle

        val isDarkBanner = cust.headerDesign == HeaderDesign.FULL_BANNER_DARK || cust.headerDesign == HeaderDesign.RIBBON_EXECUTIVE
        val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldTypeface
            textSize = 21f * fontScale
            color = if (isDarkBanner) Color.WHITE else primaryColor
        }
        val rolePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = baseTypeface
            textSize = 11.5f * fontScale
            color = if (isDarkBanner) Color.parseColor("#E2E8F0") else secondaryColor
        }

        val photoBitmap = if (cust.showPhoto && !cv.personalInfo.photoPath.isNullOrBlank()) {
            runCatching { BitmapFactory.decodeFile(cv.personalInfo.photoPath) }.getOrNull()
        } else null

        var nextY = margin
        if (isDarkBanner) {
            val bannerH = 104f
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primaryColor }
            canvas.drawRect(0f, 0f, pageWidth, bannerH, p)
            val accentP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondaryColor }
            canvas.drawRect(0f, bannerH, pageWidth, bannerH + 4f, accentP)

            val textX = if (photoBitmap != null && hasSidebar) mainLeft else if (photoBitmap != null) margin + 84f else mainLeft
            val textW = (pageWidth - textX - margin).coerceAtLeast(160f)
            if (photoBitmap != null) {
                val px = if (hasSidebar && isSidebarLeft) (sidebarWidth - 72f) / 2f else margin
                drawClippedPhoto(canvas, photoBitmap, px, 16f, 72f, cust.photoShape, secondaryColor)
            }
            var ty = 26f
            ty = drawStaticText(canvas, nameText, textX, ty, textW, namePaint, 1.15f, isRtl) + 4f
            if (roleText.isNotBlank()) drawStaticText(canvas, roleText, textX, ty, textW, rolePaint, 1.2f, isRtl)
            nextY = bannerH + 18f
        } else {
            if (photoBitmap != null) {
                if (hasSidebar) {
                    val px = if (isSidebarLeft) (sidebarWidth - 76f) / 2f else (pageWidth - sidebarWidth + (sidebarWidth - 76f) / 2f)
                    drawClippedPhoto(canvas, photoBitmap, px, 24f, 76f, cust.photoShape, secondaryColor)
                } else {
                    drawClippedPhoto(canvas, photoBitmap, mainLeft, margin, 68f, cust.photoShape, secondaryColor)
                }
            }
            val textX = if (!hasSidebar && photoBitmap != null) mainLeft + 82f else mainLeft
            val textW = if (!hasSidebar && photoBitmap != null) (mainWidth - 82f).coerceAtLeast(140f) else mainWidth
            val alignCenter = cust.headerDesign == HeaderDesign.CLASSIC_CENTERED
            var ty = margin
            ty = drawStaticText(canvas, nameText, textX, ty, textW, namePaint, 1.15f, isRtl, alignCenter) + 3f
            if (roleText.isNotBlank()) {
                ty = drawStaticText(canvas, roleText, textX, ty, textW, rolePaint, 1.2f, isRtl, alignCenter) + 8f
            }
            if (cust.headerDesign == HeaderDesign.MINIMAL_UNDERLINE || cust.headerDesign == HeaderDesign.CLASSIC_CENTERED) {
                val lineP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondaryColor; strokeWidth = 1.6f }
                canvas.drawLine(mainLeft, ty, mainLeft + mainWidth, ty, lineP)
                ty += 10f
            }
            nextY = maxOf(ty, if (!hasSidebar && photoBitmap != null) margin + 78f else ty)
        }
        photoBitmap?.recycle()
        return nextY
    }

    private fun drawClippedPhoto(canvas: Canvas, bmp: Bitmap, x: Float, y: Float, size: Float, shape: PhotoShape, borderColor: Int) {
        val save = canvas.save()
        val path = Path()
        val rect = RectF(x, y, x + size, y + size)
        when (shape) {
            PhotoShape.CIRCLE -> path.addOval(rect, Path.Direction.CW)
            PhotoShape.SQUARE -> path.addRect(rect, Path.Direction.CW)
            PhotoShape.ROUNDED_SQUARE -> path.addRoundRect(rect, 12f, 12f, Path.Direction.CW)
            PhotoShape.HEXAGON -> {
                val cx = x + size / 2f
                val cy = y + size / 2f
                val r = size / 2f
                for (i in 0 until 6) {
                    val angle = Math.toRadians((60 * i - 30).toDouble())
                    val px = cx + (r * Math.cos(angle)).toFloat()
                    val py = cy + (r * Math.sin(angle)).toFloat()
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
            }
        }
        canvas.clipPath(path)
        // Center-crop scaling to never distort aspect ratio!
        val scale = maxOf(size / bmp.width.toFloat(), size / bmp.height.toFloat())
        val dw = bmp.width * scale
        val dh = bmp.height * scale
        val dx = x + (size - dw) / 2f
        val dy = y + (size - dh) / 2f
        canvas.drawBitmap(bmp, null, RectF(dx, dy, dx + dw, dy + dh), Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
        canvas.restoreToCount(save)

        val borderP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = borderColor
        }
        canvas.drawPath(path, borderP)
    }

    private fun drawContactSidebar(
        canvas: Canvas,
        cv: CvDocument,
        x: Float,
        startY: Float,
        width: Float,
        headingPaint: TextPaint,
        bodyPaint: TextPaint,
        accentColor: Int,
        isRtl: Boolean
    ): Float {
        val pi = cv.personalInfo
        val lines = listOfNotNull(
            pi.phone.takeIf { it.isNotBlank() }?.let { "Tel: $it" },
            pi.email.takeIf { it.isNotBlank() },
            listOf(pi.address, pi.city, pi.postalCode, pi.country).filter { it.isNotBlank() }.joinToString(", ").takeIf { it.isNotBlank() },
            pi.linkedIn.takeIf { it.isNotBlank() },
            pi.website.takeIf { it.isNotBlank() },
            pi.portfolio.takeIf { it.isNotBlank() },
            pi.nationality.takeIf { it.isNotBlank() }?.let { "Nationality: $it" },
            pi.dateOfBirth.takeIf { it.isNotBlank() }?.let { "DOB: $it" }
        )
        if (lines.isEmpty()) return startY
        var y = drawStaticText(canvas, AppLocalization.sectionTitle("contact", cv.resumeLanguage), x, startY, width, headingPaint, 1.2f, isRtl) + 4f
        val lineP = Paint().apply { color = accentColor; strokeWidth = 1.2f }
        canvas.drawLine(x, y, x + width, y, lineP)
        y += 6f
        for (l in lines) {
            y = drawStaticText(canvas, l, x, y, width, bodyPaint, 1.25f, isRtl) + 4f
        }
        return y + 10f
    }

    private fun drawContactStrip(
        canvas: Canvas,
        cv: CvDocument,
        x: Float,
        startY: Float,
        width: Float,
        mutedPaint: TextPaint,
        accentColor: Int,
        isRtl: Boolean
    ): Float {
        val pi = cv.personalInfo
        val items = listOf(
            pi.email,
            pi.phone,
            listOf(pi.city, pi.country).filter { it.isNotBlank() }.joinToString(", "),
            pi.linkedIn,
            pi.website,
            pi.portfolio
        ).filter { it.isNotBlank() }
        if (items.isEmpty()) return startY + 6f
        val y = drawStaticText(canvas, items.joinToString("  •  "), x, startY, width, mutedPaint, 1.25f, isRtl) + 8f
        val p = Paint().apply { color = accentColor; strokeWidth = 0.8f }
        canvas.drawLine(x, y, x + width, y, p)
        return y + 12f
    }

    private fun measureBlockHeight(
        block: RenderBlock,
        width: Float,
        headingPaint: TextPaint,
        subHeadingPaint: TextPaint,
        bodyPaint: TextPaint,
        mutedPaint: TextPaint,
        lineSpacingMult: Float,
        paragraphSpacing: Float,
        isRtl: Boolean
    ): Float {
        var h = measureTextHeight(block.heading, width, headingPaint, 1.2f, isRtl) + 12f
        for (item in block.items) {
            if (item.title.isNotBlank()) h += measureTextHeight(item.title, width, subHeadingPaint, 1.2f, isRtl) + 3f
            if (item.subtitle.isNotBlank()) h += measureTextHeight(item.subtitle, width, mutedPaint, 1.2f, isRtl) + 3f
            for (l in item.lines) {
                h += measureTextHeight(l, width, bodyPaint, lineSpacingMult, isRtl) + paragraphSpacing * 0.5f
            }
            h += paragraphSpacing
        }
        return h
    }

    private fun drawRenderBlock(
        canvas: Canvas,
        block: RenderBlock,
        x: Float,
        y: Float,
        width: Float,
        headingPaint: TextPaint,
        subHeadingPaint: TextPaint,
        bodyPaint: TextPaint,
        mutedPaint: TextPaint,
        primaryColor: Int,
        secondaryColor: Int,
        sectionTitleStyle: SectionTitleStyle,
        dividerStyle: DividerStyle,
        lineSpacingMult: Float,
        paragraphSpacing: Float,
        isRtl: Boolean,
        onDarkSurface: Boolean
    ): Float {
        var curY = y
        when (sectionTitleStyle) {
            SectionTitleStyle.FILLED_PILL -> {
                val pillH = headingPaint.textSize + 10f
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondaryColor }
                canvas.drawRoundRect(RectF(x, curY, x + width, curY + pillH), 8f, 8f, p)
                val whiteHeading = TextPaint(headingPaint).apply { color = Color.WHITE }
                drawStaticText(canvas, block.heading, x + 8f, curY + 4f, width - 16f, whiteHeading, 1.1f, isRtl)
                curY += pillH + 6f
            }
            SectionTitleStyle.LEFT_BORDER_BAR -> {
                val barP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondaryColor }
                val barX = if (isRtl) x + width - 4f else x
                val textH = measureTextHeight(block.heading, width - 10f, headingPaint, 1.2f, isRtl)
                canvas.drawRect(barX, curY, barX + 4f, curY + textH, barP)
                curY = drawStaticText(canvas, block.heading, if (isRtl) x else x + 9f, curY, width - 10f, headingPaint, 1.2f, isRtl) + 6f
            }
            else -> {
                curY = drawStaticText(canvas, block.heading, x, curY, width, headingPaint, 1.2f, isRtl) + 3f
                if (dividerStyle != DividerStyle.NONE) {
                    val lineP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = if (onDarkSurface) secondaryColor else primaryColor
                        strokeWidth = if (dividerStyle == DividerStyle.BOLD_ACCENT) 1.8f else 0.9f
                    }
                    canvas.drawLine(x, curY, x + width, curY, lineP)
                    curY += 6f
                }
            }
        }

        for (item in block.items) {
            if (item.title.isNotBlank()) {
                val fullTitle = if (item.meta.isNotBlank()) "${item.title}  (${item.meta})" else item.title
                curY = drawStaticText(canvas, fullTitle, x, curY, width, subHeadingPaint, 1.2f, isRtl) + 2f
            }
            if (item.subtitle.isNotBlank()) {
                curY = drawStaticText(canvas, item.subtitle, x, curY, width, mutedPaint, 1.2f, isRtl) + 3f
            }
            for (line in item.lines) {
                curY = drawStaticText(canvas, line, x, curY, width, bodyPaint, lineSpacingMult, isRtl) + paragraphSpacing * 0.4f
            }
            curY += paragraphSpacing * 0.6f
        }
        return curY
    }

    private fun drawStaticText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        width: Float,
        paint: TextPaint,
        lineSpacingMult: Float,
        isRtl: Boolean,
        center: Boolean = false
    ): Float {
        val align = when {
            center -> Layout.Alignment.ALIGN_CENTER
            isRtl -> Layout.Alignment.ALIGN_OPPOSITE
            else -> Layout.Alignment.ALIGN_NORMAL
        }
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, width.toInt().coerceAtLeast(40))
            .setAlignment(align)
            .setLineSpacing(0f, lineSpacingMult)
            .setIncludePad(false)
            .build()
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
        return y + layout.height
    }

    private fun measureTextHeight(text: String, width: Float, paint: TextPaint, lineSpacingMult: Float, isRtl: Boolean): Float {
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, width.toInt().coerceAtLeast(40))
            .setAlignment(if (isRtl) Layout.Alignment.ALIGN_OPPOSITE else Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(0f, lineSpacingMult)
            .setIncludePad(false)
            .build()
        return layout.height.toFloat()
    }

    private fun drawPageNumber(canvas: Canvas, pageNum: Int, width: Float, height: Float, paint: TextPaint) {
        val text = "$pageNum"
        val tw = paint.measureText(text)
        canvas.drawText(text, (width - tw) / 2f, height - 14f, paint)
    }

    private fun isColorLight(color: Int): Boolean {
        val r = Color.red(color) / 255.0
        val g = Color.green(color) / 255.0
        val b = Color.blue(color) / 255.0
        val lum = 0.2126 * r + 0.7152 * g + 0.0722 * b
        return lum > 0.62
    }

    private fun escapeHtml(s: String): String = s
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
}
