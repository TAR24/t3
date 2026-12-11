package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.engine.PhotoProcessor
import com.example.model.PhotoAdjustments
import com.example.model.PhotoShape
import com.example.ui.components.parseComposeColor
import com.example.ui.components.photoShapeToCompose
import com.example.ui.theme.*
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilePhotoEditorDialog(
    initialPhotoPath: String?,
    initialAdjustments: PhotoAdjustments,
    initialShape: PhotoShape,
    onDismiss: () -> Unit,
    onSavePhoto: (savedPath: String?, adjustments: PhotoAdjustments, shape: PhotoShape) -> Unit
) {
    val context = LocalContext.current
    var sourceBitmap by remember {
        mutableStateOf(initialPhotoPath?.let { runCatching { BitmapFactory.decodeFile(it) }.getOrNull() })
    }
    var adjustments by remember { mutableStateOf(initialAdjustments) }
    var shape by remember { mutableStateOf(initialShape) }
    var cropSquare by remember { mutableStateOf(true) }
    var jpegQuality by remember { mutableIntStateOf(90) }
    var cameraTempUri by remember { mutableStateOf<Uri?>(null) }

    val previewBitmap = remember(sourceBitmap, adjustments, cropSquare) {
        sourceBitmap?.let { PhotoProcessor.processBitmapPreview(it, adjustments, cropSquare) }
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            sourceBitmap = PhotoProcessor.loadBitmapFromUri(context, uri)
            adjustments = PhotoAdjustments()
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val uri = cameraTempUri
        if (success && uri != null) {
            sourceBitmap = PhotoProcessor.loadBitmapFromUri(context, uri)
            adjustments = PhotoAdjustments()
        }
    }

    val bgOptions = listOf("#FFFFFF", "#F1F5F9", "#E6ECF7", "#ECE8FF", "#0F1E3D", "#134E4A")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Profile Photo Studio", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                if (sourceBitmap != null) {
                    TextButton(
                        onClick = {
                            onSavePhoto(null, PhotoAdjustments(), shape)
                            onDismiss()
                        },
                        modifier = Modifier.testTag("remove_photo_button")
                    ) {
                        Text("Remove", color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            // Live non-distorting preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (previewBitmap != null) {
                    val clipShape = photoShapeToCompose(shape)
                    Image(
                        bitmap = previewBitmap.asImageBitmap(),
                        contentDescription = "Edited profile photo preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(136.dp)
                            .clip(clipShape)
                            .border(2.dp, MaterialTheme.colorScheme.secondary, clipShape)
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.AccountCircle, contentDescription = null, modifier = Modifier.size(56.dp), tint = Slate400)
                        Text("Upload or capture a portrait photo", style = MaterialTheme.typography.bodyMedium, color = Slate500)
                    }
                }
            }

            // Gallery & Camera buttons
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("pick_gallery_photo")
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Gallery")
                }
                OutlinedButton(
                    onClick = {
                        val photoFile = File(context.cacheDir, "cam_${System.currentTimeMillis()}.jpg")
                        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
                        cameraTempUri = uri
                        cameraLauncher.launch(uri)
                    },
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("capture_camera_photo")
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Camera")
                }
            }

            // Shape selector
            Text("Frame Shape", style = MaterialTheme.typography.labelLarge)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PhotoShape.entries.forEach { s ->
                    FilterChip(
                        selected = shape == s,
                        onClick = { shape = s },
                        label = { Text(s.name.lowercase().replace("_", " ").replaceFirstChar { it.uppercase() }, maxLines = 1) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Rotate & Crop
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                FilledTonalButton(
                    onClick = {
                        adjustments = adjustments.copy(rotationDegrees = (adjustments.rotationDegrees + 90f) % 360f)
                    },
                    modifier = Modifier.weight(1f).testTag("rotate_photo_button")
                ) {
                    Icon(Icons.Default.RotateRight, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Rotate 90°")
                }
                FilterChip(
                    selected = cropSquare,
                    onClick = { cropSquare = !cropSquare },
                    label = { Text("1:1 Square Crop") },
                    leadingIcon = { Icon(Icons.Default.Crop, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
            }

            // Brightness & Contrast
            Column {
                Text("Brightness (${adjustments.brightness.toInt()})", style = MaterialTheme.typography.labelMedium)
                Slider(
                    value = adjustments.brightness,
                    onValueChange = { adjustments = adjustments.copy(brightness = it) },
                    valueRange = -80f..80f
                )
                Text("Contrast (${"%.2f".format(adjustments.contrast)}x)", style = MaterialTheme.typography.labelMedium)
                Slider(
                    value = adjustments.contrast,
                    onValueChange = { adjustments = adjustments.copy(contrast = it) },
                    valueRange = 0.6f..1.5f
                )
                Text("Export Compression Quality ($jpegQuality%)", style = MaterialTheme.typography.labelMedium)
                Slider(
                    value = jpegQuality.toFloat(),
                    onValueChange = { jpegQuality = it.toInt() },
                    valueRange = 65f..100f
                )
            }

            // Background Replacement
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Studio Backdrop Replacement", style = MaterialTheme.typography.labelLarge)
                    Text("Replaces uniform light/dark backdrop", style = MaterialTheme.typography.bodySmall, color = Slate500)
                }
                Switch(
                    checked = adjustments.removeBackgroundTint,
                    onCheckedChange = { adjustments = adjustments.copy(removeBackgroundTint = it) }
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                bgOptions.forEach { hex ->
                    val col = parseComposeColor(hex, Color.White)
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(col)
                            .border(
                                width = if (adjustments.backgroundHex == hex) 2.5.dp else 1.dp,
                                color = if (adjustments.backgroundHex == hex) Violet600 else Slate200,
                                shape = CircleShape
                            )
                            .clickable { adjustments = adjustments.copy(backgroundHex = hex) }
                    )
                }
            }

            Button(
                onClick = {
                    val bmp = sourceBitmap
                    val savedPath = if (bmp != null) {
                        PhotoProcessor.applyEditsAndSave(context, bmp, adjustments, cropSquare, jpegQuality)
                    } else initialPhotoPath
                    onSavePhoto(savedPath, adjustments, shape)
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_photo_button")
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Apply Photo to Resume")
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
