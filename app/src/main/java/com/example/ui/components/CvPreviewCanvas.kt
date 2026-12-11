package com.example.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.CvExportEngine
import com.example.localization.AppLocalization
import com.example.model.*
import com.example.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

fun resolveComposeFontFamily(fontId: String): FontFamily = when (fontId) {
    "plus_jakarta_sans" -> PlusJakartaSansFamily
    "playfair_display" -> PlayfairDisplayFamily
    "merriweather" -> MerriweatherFamily
    "roboto" -> RobotoFamily
    "lato" -> LatoFamily
    "montserrat" -> MontserratFamily
    "jetbrains_mono" -> JetBrainsMonoFamily
    "cairo" -> CairoFamily
    else -> InterFamily
}

fun parseComposeColor(hex: String, fallback: Color = Navy900): Color = runCatching {
    Color(android.graphics.Color.parseColor(hex))
}.getOrDefault(fallback)

fun photoShapeToCompose(shape: PhotoShape): Shape = when (shape) {
    PhotoShape.CIRCLE -> CircleShape
    PhotoShape.SQUARE -> RoundedCornerShape(0.dp)
    PhotoShape.ROUNDED_SQUARE -> RoundedCornerShape(10.dp)
    PhotoShape.HEXAGON -> GenericShape { size, _ ->
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = minOf(size.width, size.height) / 2f
        for (i in 0 until 6) {
            val angle = Math.toRadians((60 * i - 30).toDouble())
            val x = cx + (r * cos(angle)).toFloat()
            val y = cy + (r * sin(angle)).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
}

private fun isColorBright(color: Color): Boolean {
    val lum = 0.2126f * color.red + 0.7152f * color.green + 0.0722f * color.blue
    return lum > 0.62f
}

/**
 * Live, responsive Jetpack Compose preview of a CVDocument supporting all 54 templates,
 * customization settings, RTL Arabic layout, miniature thumbnail mode, and real-time updates.
 */
@Composable
fun CvDocumentPreviewCard(
    cv: CvDocument,
    modifier: Modifier = Modifier,
    isMiniature: Boolean = false,
    elevation: Dp = 6.dp
) {
    val cust = cv.customization
    val primary = parseComposeColor(cust.primaryColorHex, Navy900)
    val secondary = parseComposeColor(cust.secondaryColorHex, Violet500)
    val bgColor = parseComposeColor(cust.backgroundColorHex, Color.White)
    val isRtl = cv.resumeLanguage == "ar" || cv.personalInfo.fullName.any { it in '\u0600'..'\u06FF' }
    val fontFamily = resolveComposeFontFamily(if (isRtl && cust.fontFamilyId != "cairo") "cairo" else cust.fontFamilyId)

    val scale = (if (isMiniature) 0.52f else 1.0f) * cust.fontSizeScale.coerceIn(0.8f, 1.25f)
    val aspect = cust.paperSize.widthPt.toFloat() / cust.paperSize.heightPt.toFloat()
    val blocks = remember(cv) { CvExportEngine.buildOrderedRenderBlocks(cv) }

    val hasSidebar = cust.columnLayout == ColumnLayout.LEFT_SIDEBAR || cust.columnLayout == ColumnLayout.RIGHT_SIDEBAR
    val sidebarKeys = if (hasSidebar) setOf("skills", "languages", "HOBBIES", "DRIVING_LICENSE") else emptySet()
    val mainBlocks = blocks.filter { !hasSidebar || it.key !in sidebarKeys }
    val sideBlocks = blocks.filter { hasSidebar && it.key in sidebarKeys }

    val layoutDir = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    val borderMod = when (cust.pageBorderStyle) {
        PageBorderStyle.SUBTLE_FRAME -> Modifier.border(1.dp, Slate200)
        PageBorderStyle.DOUBLE_CLASSIC -> Modifier.border(2.dp, primary).padding(3.dp).border(0.75.dp, primary)
        else -> Modifier
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        Surface(
            modifier = modifier.aspectRatio(aspect),
            color = bgColor,
            shadowElevation = elevation,
            shape = RoundedCornerShape(if (isMiniature) 8.dp else 4.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize().then(borderMod)) {
                Column(modifier = Modifier.fillMaxSize()) {
                    if (cust.pageBorderStyle == PageBorderStyle.TOP_ACCENT_BAR) {
                        Box(modifier = Modifier.fillMaxWidth().height(if (isMiniature) 4.dp else 7.dp).background(primary))
                        Box(modifier = Modifier.fillMaxWidth(0.35f).height(if (isMiniature) 2.dp else 3.dp).background(secondary))
                    }

                    val isDarkBanner = cust.headerDesign == HeaderDesign.FULL_BANNER_DARK || cust.headerDesign == HeaderDesign.RIBBON_EXECUTIVE
                    if (isDarkBanner) {
                        CvBannerHeader(cv, primary, secondary, fontFamily, scale, isMiniature)
                    }

                    if (hasSidebar) {
                        val isSidebarFirst = cust.columnLayout == ColumnLayout.LEFT_SIDEBAR
                        Row(modifier = Modifier.fillMaxSize().weight(1f)) {
                            if (isSidebarFirst) {
                                CvSidebarColumn(
                                    cv = cv, sideBlocks = sideBlocks, primary = primary, secondary = secondary,
                                    fontFamily = fontFamily, scale = scale, isMiniature = isMiniature,
                                    showHeaderAvatar = !isDarkBanner, modifier = Modifier.weight(0.34f).fillMaxHeight()
                                )
                                CvMainColumn(
                                    cv = cv, mainBlocks = mainBlocks, primary = primary, secondary = secondary,
                                    fontFamily = fontFamily, scale = scale, isMiniature = isMiniature,
                                    showHeader = !isDarkBanner, showInlineContact = false,
                                    modifier = Modifier.weight(0.66f).fillMaxHeight()
                                )
                            } else {
                                CvMainColumn(
                                    cv = cv, mainBlocks = mainBlocks, primary = primary, secondary = secondary,
                                    fontFamily = fontFamily, scale = scale, isMiniature = isMiniature,
                                    showHeader = !isDarkBanner, showInlineContact = false,
                                    modifier = Modifier.weight(0.66f).fillMaxHeight()
                                )
                                CvSidebarColumn(
                                    cv = cv, sideBlocks = sideBlocks, primary = primary, secondary = secondary,
                                    fontFamily = fontFamily, scale = scale, isMiniature = isMiniature,
                                    showHeaderAvatar = !isDarkBanner, modifier = Modifier.weight(0.34f).fillMaxHeight()
                                )
                            }
                        }
                    } else {
                        CvMainColumn(
                            cv = cv,
                            mainBlocks = blocks,
                            primary = primary,
                            secondary = secondary,
                            fontFamily = fontFamily,
                            scale = scale,
                            isMiniature = isMiniature,
                            showHeader = !isDarkBanner,
                            showInlineContact = true,
                            twoColumnGrid = cust.columnLayout == ColumnLayout.TWO_COLUMN_BALANCED || cust.columnLayout == ColumnLayout.HEADER_PLUS_TWO_COLUMN,
                            modifier = Modifier.fillMaxSize().weight(1f)
                        )
                    }

                    if (cust.showPageNumbers && !isMiniature) {
                        Text(
                            text = "1",
                            fontSize = 9.sp,
                            fontFamily = fontFamily,
                            color = Slate400,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CvAvatarView(photoPath: String?, sizeDp: Dp, shape: PhotoShape, borderColor: Color) {
    val bmp = remember(photoPath) {
        photoPath?.takeIf { it.isNotBlank() }?.let { runCatching { BitmapFactory.decodeFile(it) }.getOrNull() }
    }
    val clipShape = photoShapeToCompose(shape)
    if (bmp != null) {
        Image(
            bitmap = bmp.asImageBitmap(),
            contentDescription = "Profile photo",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(sizeDp)
                .clip(clipShape)
                .border(1.5.dp, borderColor, clipShape)
        )
    } else {
        Box(
            modifier = Modifier
                .size(sizeDp)
                .clip(clipShape)
                .background(borderColor.copy(alpha = 0.25f))
                .border(1.5.dp, borderColor, clipShape),
            contentAlignment = Alignment.Center
        ) {
            Text("CV", color = Color.White, fontWeight = FontWeight.Bold, fontSize = (sizeDp.value * 0.28f).sp)
        }
    }
}

@Composable
private fun CvBannerHeader(
    cv: CvDocument,
    primary: Color,
    secondary: Color,
    fontFamily: FontFamily,
    scale: Float,
    isMiniature: Boolean
) {
    val cust = cv.customization
    val pad = if (isMiniature) 8.dp else 16.dp
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(primary)
                .padding(horizontal = pad, vertical = pad * 0.85f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (isMiniature) 6.dp else 12.dp)
        ) {
            if (cust.showPhoto && !cv.personalInfo.photoPath.isNullOrBlank()) {
                CvAvatarView(
                    photoPath = cv.personalInfo.photoPath,
                    sizeDp = if (isMiniature) 28.dp else (cust.photoSizeDp * 0.72f).dp,
                    shape = cust.photoShape,
                    borderColor = secondary
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = cv.personalInfo.fullName.ifBlank { cv.title },
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (18f * scale).sp,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (cv.personalInfo.professionalTitle.isNotBlank()) {
                    Text(
                        text = cv.personalInfo.professionalTitle,
                        fontFamily = fontFamily,
                        fontSize = (10.5f * scale).sp,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Box(modifier = Modifier.fillMaxWidth().height(if (isMiniature) 2.dp else 4.dp).background(secondary))
    }
}

@Composable
private fun CvSidebarColumn(
    cv: CvDocument,
    sideBlocks: List<CvExportEngine.RenderBlock>,
    primary: Color,
    secondary: Color,
    fontFamily: FontFamily,
    scale: Float,
    isMiniature: Boolean,
    showHeaderAvatar: Boolean,
    modifier: Modifier = Modifier
) {
    val lightBg = isColorBright(primary)
    val headingColor = if (lightBg) Slate900 else Color.White
    val bodyColor = if (lightBg) Slate700 else Color.White.copy(alpha = 0.88f)
    val pad = if (isMiniature) 6.dp else 12.dp

    Column(
        modifier = modifier
            .background(primary)
            .padding(pad),
        verticalArrangement = Arrangement.spacedBy(if (isMiniature) 4.dp else 10.dp)
    ) {
        if (showHeaderAvatar && cv.customization.showPhoto && !cv.personalInfo.photoPath.isNullOrBlank()) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CvAvatarView(
                    photoPath = cv.personalInfo.photoPath,
                    sizeDp = if (isMiniature) 28.dp else (cv.customization.photoSizeDp * 0.78f).dp,
                    shape = cv.customization.photoShape,
                    borderColor = secondary
                )
            }
        }

        val pi = cv.personalInfo
        val contacts = listOf(
            pi.phone,
            pi.email,
            listOf(pi.city, pi.country).filter { it.isNotBlank() }.joinToString(", "),
            pi.linkedIn,
            pi.website
        ).filter { it.isNotBlank() }

        if (contacts.isNotEmpty()) {
            Text(
                text = AppLocalization.sectionTitle("contact", cv.resumeLanguage),
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (8.5f * scale).sp,
                color = headingColor,
                maxLines = 1
            )
            HorizontalDivider(thickness = 1.dp, color = secondary)
            contacts.forEach { c ->
                Text(
                    text = c,
                    fontFamily = fontFamily,
                    fontSize = (7.2f * scale).sp,
                    lineHeight = (9.5f * scale).sp,
                    color = bodyColor,
                    maxLines = if (isMiniature) 1 else 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        sideBlocks.take(if (isMiniature) 2 else sideBlocks.size).forEach { block ->
            Column(verticalArrangement = Arrangement.spacedBy(if (isMiniature) 1.dp else 3.dp)) {
                Text(
                    text = block.heading,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (8.5f * scale).sp,
                    color = headingColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                HorizontalDivider(thickness = 1.dp, color = secondary)
                block.items.take(if (isMiniature) 4 else block.items.size).forEach { item ->
                    item.lines.forEach { line ->
                        Text(
                            text = line,
                            fontFamily = fontFamily,
                            fontSize = (7.2f * scale).sp,
                            lineHeight = (9.5f * scale).sp,
                            color = bodyColor,
                            maxLines = if (isMiniature) 1 else 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CvMainColumn(
    cv: CvDocument,
    mainBlocks: List<CvExportEngine.RenderBlock>,
    primary: Color,
    secondary: Color,
    fontFamily: FontFamily,
    scale: Float,
    isMiniature: Boolean,
    showHeader: Boolean,
    showInlineContact: Boolean,
    twoColumnGrid: Boolean = false,
    modifier: Modifier = Modifier
) {
    val cust = cv.customization
    val pad = if (isMiniature) 7.dp else (cust.pageMarginPt * 0.55f).dp
    val centerHeader = cust.headerDesign == HeaderDesign.CLASSIC_CENTERED
    val align = when {
        cust.textAlignMode == TextAlignMode.CENTER -> TextAlign.Center
        else -> TextAlign.Start
    }

    Column(
        modifier = modifier.padding(pad),
        verticalArrangement = Arrangement.spacedBy(if (isMiniature) 4.dp else (cust.sectionSpacing * 0.6f).dp)
    ) {
        if (showHeader) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (isMiniature) 5.dp else 10.dp)
            ) {
                if (showInlineContact && cust.showPhoto && !cv.personalInfo.photoPath.isNullOrBlank()) {
                    CvAvatarView(
                        photoPath = cv.personalInfo.photoPath,
                        sizeDp = if (isMiniature) 24.dp else (cust.photoSizeDp * 0.68f).dp,
                        shape = cust.photoShape,
                        borderColor = secondary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = cv.personalInfo.fullName.ifBlank { cv.title },
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = (16f * scale).sp,
                        color = primary,
                        textAlign = if (centerHeader) TextAlign.Center else TextAlign.Start,
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (cv.personalInfo.professionalTitle.isNotBlank()) {
                        Text(
                            text = cv.personalInfo.professionalTitle,
                            fontFamily = fontFamily,
                            fontSize = (10f * scale).sp,
                            color = secondary,
                            textAlign = if (centerHeader) TextAlign.Center else TextAlign.Start,
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            if (showInlineContact) {
                val pi = cv.personalInfo
                val contactStr = listOf(
                    pi.email,
                    pi.phone,
                    listOf(pi.city, pi.country).filter { it.isNotBlank() }.joinToString(", "),
                    pi.linkedIn
                ).filter { it.isNotBlank() }.joinToString("  •  ")
                if (contactStr.isNotBlank()) {
                    Text(
                        text = contactStr,
                        fontFamily = fontFamily,
                        fontSize = (7.2f * scale).sp,
                        color = Slate500,
                        textAlign = if (centerHeader) TextAlign.Center else TextAlign.Start,
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = if (isMiniature) 1 else 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (cust.dividerStyle != DividerStyle.NONE) {
                HorizontalDivider(
                    thickness = if (cust.dividerStyle == DividerStyle.BOLD_ACCENT) 1.5.dp else 0.8.dp,
                    color = secondary.copy(alpha = 0.6f)
                )
            }
        }

        val visibleBlocks = mainBlocks.take(if (isMiniature) 3 else mainBlocks.size)
        if (twoColumnGrid && !isMiniature && visibleBlocks.size >= 2) {
            val left = visibleBlocks.filterIndexed { i, _ -> i % 2 == 0 }
            val right = visibleBlocks.filterIndexed { i, _ -> i % 2 == 1 }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    left.forEach { RenderBlockView(it, cust, primary, secondary, fontFamily, scale, align, isMiniature) }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    right.forEach { RenderBlockView(it, cust, primary, secondary, fontFamily, scale, align, isMiniature) }
                }
            }
        } else {
            visibleBlocks.forEach { block ->
                RenderBlockView(block, cust, primary, secondary, fontFamily, scale, align, isMiniature)
            }
        }
    }
}

@Composable
private fun RenderBlockView(
    block: CvExportEngine.RenderBlock,
    cust: CvCustomization,
    primary: Color,
    secondary: Color,
    fontFamily: FontFamily,
    scale: Float,
    align: TextAlign,
    isMiniature: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(if (isMiniature) 1.dp else 3.dp)) {
        when (cust.sectionTitleStyle) {
            SectionTitleStyle.FILLED_PILL -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(secondary, RoundedCornerShape(4.dp))
                        .padding(horizontal = if (isMiniature) 4.dp else 8.dp, vertical = if (isMiniature) 1.dp else 3.dp)
                ) {
                    Text(
                        text = block.heading,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = (8.8f * scale).sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            SectionTitleStyle.LEFT_BORDER_BAR -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.width(3.dp).height(if (isMiniature) 8.dp else 13.dp).background(secondary))
                    Spacer(Modifier.width(if (isMiniature) 3.dp else 6.dp))
                    Text(
                        text = block.heading,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = (9.2f * scale).sp,
                        color = primary,
                        maxLines = 1
                    )
                }
            }
            SectionTitleStyle.CAPSULE_OUTLINE -> {
                Box(
                    modifier = Modifier
                        .border(1.dp, secondary, RoundedCornerShape(99.dp))
                        .padding(horizontal = if (isMiniature) 4.dp else 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = block.heading,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = (8.5f * scale).sp,
                        color = primary,
                        maxLines = 1
                    )
                }
            }
            else -> {
                Text(
                    text = block.heading,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (9.2f * scale).sp,
                    color = primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (cust.dividerStyle != DividerStyle.NONE) {
                    HorizontalDivider(
                        thickness = if (cust.dividerStyle == DividerStyle.BOLD_ACCENT) 1.5.dp else 0.7.dp,
                        color = secondary.copy(alpha = 0.6f)
                    )
                }
            }
        }

        block.items.take(if (isMiniature) 2 else block.items.size).forEach { item ->
            if (item.title.isNotBlank()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = item.title,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = (8.2f * scale).sp,
                        color = Slate900,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (item.meta.isNotBlank()) {
                        Text(
                            text = item.meta,
                            fontFamily = fontFamily,
                            fontSize = (7.2f * scale).sp,
                            color = secondary,
                            maxLines = 1
                        )
                    }
                }
            }
            if (item.subtitle.isNotBlank()) {
                Text(
                    text = item.subtitle,
                    fontFamily = fontFamily,
                    fontSize = (7.6f * scale).sp,
                    color = Slate500,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            item.lines.take(if (isMiniature) 2 else item.lines.size).forEach { line ->
                Text(
                    text = line,
                    fontFamily = fontFamily,
                    fontSize = (7.6f * scale).sp,
                    lineHeight = (7.6f * scale * cust.lineSpacing.coerceIn(1.1f, 1.6f)).sp,
                    color = Slate800,
                    textAlign = align,
                    maxLines = if (isMiniature) 2 else 12,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
