package com.nutrilearn.app.ui.logfood.vision

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.nutrilearn.app.domain.i18n.localizedLabel
import com.nutrilearn.app.domain.model.DetectedMealItem
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.ui.components.NutrientFormatters
import com.nutrilearn.app.ui.i18n.LocalAppLanguage
import com.nutrilearn.app.ui.i18n.tr
import java.io.File
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MealVisionScreen(
    viewModel: MealVisionViewModel,
    onBack: () -> Unit,
    onMealLogged: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val lang = LocalAppLanguage.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var showCameraCapture by remember { mutableStateOf(false) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) showCameraCapture = true
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            showCameraCapture = false
            viewModel.analyzeImage(uri)
        }
    }

    LaunchedEffect(state.loggedSuccess) {
        if (state.loggedSuccess) {
            onMealLogged()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(tr("AI Meal Vision", "KI-Fotoanalyse"), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("Back", "Zurück"))
                    }
                }
            )
        }
    ) { innerPadding ->
        if (showCameraCapture) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        val previewView = PreviewView(ctx)
                        val future = ProcessCameraProvider.getInstance(ctx)
                        future.addListener({
                            val provider = future.get()
                            val preview = Preview.Builder().build().also {
                                it.surfaceProvider = previewView.surfaceProvider
                            }
                            val capture = ImageCapture.Builder()
                                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                                .build()
                            imageCapture = capture
                            try {
                                provider.unbindAll()
                                provider.bindToLifecycle(
                                    lifecycleOwner,
                                    CameraSelector.DEFAULT_BACK_CAMERA,
                                    preview,
                                    capture
                                )
                            } catch (_: Exception) {
                            }
                        }, ContextCompat.getMainExecutor(ctx))
                        previewView
                    }
                )

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { showCameraCapture = false },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(tr("Cancel", "Abbrechen"))
                    }
                    Button(
                        onClick = {
                            val capture = imageCapture ?: return@Button
                            val dir = File(context.cacheDir, "camera_captures").apply { mkdirs() }
                            val file = File(dir, "capture_${System.currentTimeMillis()}.jpg")
                            val outputOptions = ImageCapture.OutputFileOptions.Builder(file).build()
                            capture.takePicture(
                                outputOptions,
                                ContextCompat.getMainExecutor(context),
                                object : ImageCapture.OnImageSavedCallback {
                                    override fun onImageSaved(results: ImageCapture.OutputFileResults) {
                                        showCameraCapture = false
                                        viewModel.analyzeImage(Uri.fromFile(file))
                                    }

                                    override fun onError(exception: ImageCaptureException) {
                                        showCameraCapture = false
                                    }
                                }
                            )
                        },
                        modifier = Modifier.weight(1.4f)
                    ) {
                        Icon(Icons.Filled.CameraAlt, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(tr("Capture Meal", "Mahlzeit aufnehmen"))
                    }
                }
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "capture_card") {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = if (state.isLiveApiConfigured) tr("Gemini AI Vision Active", "Gemini KI-Fotoanalyse aktiv")
                                else tr("Demo Mode — Paste free Gemini key in Profile", "Demo-Modus — kostenlosen Gemini-Schlüssel im Profil einfügen"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = tr(
                                "Snap a photo or pick one from your gallery. Add an optional hint below for soups, smoothies, or sauces so the AI identifies hidden ingredients accurately.",
                                "Fotografiere deine Mahlzeit oder wähle ein Bild aus der Galerie. Gib optional einen Hinweis für Suppen, Smoothies oder Soßen an, damit die KI versteckte Zutaten genau erkennt."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = state.contextNote,
                            onValueChange = viewModel::updateContextNote,
                            label = {
                                Text(
                                    tr(
                                        "Optional photo context (e.g. \"Lentil soup with carrots\")",
                                        "Optionaler Hinweis zum Foto (z. B. „Linsensuppe mit Karotten“)"
                                    )
                                )
                            },
                            placeholder = {
                                Text(
                                    tr(
                                        "e.g. Red lentil soup, homemade oat smoothie, cooked in olive oil",
                                        "z. B. Rote Linsensuppe, Hafer-Smoothie, in Olivenöl gebraten"
                                    )
                                )
                            },
                            trailingIcon = {
                                if (state.contextNote.isNotEmpty()) {
                                    IconButton(onClick = { viewModel.updateContextNote("") }) {
                                        Icon(
                                            Icons.Filled.Close,
                                            contentDescription = tr("Clear description", "Beschreibung löschen")
                                        )
                                    }
                                }
                            },
                            enabled = !state.isAnalyzing,
                            maxLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )

                        val exampleHints = listOf(
                            tr("Lentil soup", "Linsensuppe"),
                            tr("Homemade smoothie", "Smoothie"),
                            tr("Protein shake", "Protein-Shake"),
                            tr("Cooked in olive oil", "Mit Olivenöl")
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            exampleHints.forEach { hint ->
                                AssistChip(
                                    onClick = {
                                        val next = if (state.contextNote.isBlank()) hint
                                        else if (state.contextNote.contains(hint, ignoreCase = true)) state.contextNote
                                        else "${state.contextNote.trim()}, $hint"
                                        viewModel.updateContextNote(next)
                                    },
                                    enabled = !state.isAnalyzing,
                                    label = { Text(hint, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.CAMERA
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) showCameraCapture = true
                                    else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                },
                                modifier = Modifier.weight(1f),
                                enabled = !state.isAnalyzing
                            ) {
                                Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(tr("Camera", "Kamera"))
                            }
                            FilledTonalButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                enabled = !state.isAnalyzing
                            ) {
                                Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(tr("Gallery", "Galerie"))
                            }
                        }

                        OutlinedButton(
                            onClick = viewModel::runInstantDemo,
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !state.isAnalyzing
                        ) {
                            Text(tr("Try Sample Meal Breakdown (Demo)", "Beispiel-Analyse testen (Demo)"))
                        }
                    }
                }
            }

            if (state.isAnalyzing) {
                item(key = "loading") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        tonalElevation = 1.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(28.dp))
                            Column {
                                Text(tr("Analyzing meal ingredients...", "Analysiere Zutaten..."), style = MaterialTheme.typography.titleSmall)
                                Text(
                                    tr(
                                        "Estimating portion grams, macros, and key micronutrients",
                                        "Schätze Portionsgrößen, Makros und wichtige Mikronährstoffe"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            state.errorMessage?.let { error ->
                item(key = "error") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            val analysis = state.analysis
            if (analysis != null) {
                item(key = "analysis_header") {
                    Card(shape = RoundedCornerShape(18.dp)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (!analysis.photoUri.isNullOrBlank()) {
                                AsyncImage(
                                    model = analysis.photoUri,
                                    contentDescription = analysis.mealTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(190.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                            }
                            Text(analysis.mealTitle, style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = analysis.modelUsed,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            val totals = analysis.totalSelectedNutrients
                            Text(
                                text = "${tr("Total Selected", "Auswahl gesamt")}: ${totals.kcal.roundToInt()} kcal  •  " +
                                    "${tr("P", "E")} ${totals.proteinG.roundToInt()}g  " +
                                    "${tr("C", "KH")} ${totals.carbsG.roundToInt()}g  " +
                                    "F ${totals.fatG.roundToInt()}g",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MealSlot.entries.forEach { slot ->
                                    FilterChip(
                                        selected = state.selectedMealSlot == slot,
                                        onClick = { viewModel.selectMealSlot(slot) },
                                        label = { Text(slot.localizedLabel(lang)) }
                                    )
                                }
                            }

                            if (state.lastPhotoUri != null) {
                                HorizontalDivider()
                                Text(
                                    text = tr(
                                        "Wrong dish or missing ingredients? Describe it and re-analyze this photo:",
                                        "Falsches Gericht oder fehlende Zutaten? Beschreibe es und analysiere das Foto erneut:"
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedTextField(
                                    value = state.contextNote,
                                    onValueChange = viewModel::updateContextNote,
                                    label = {
                                        Text(
                                            tr(
                                                "Meal description / context",
                                                "Beschreibung / Hinweis zur Mahlzeit"
                                            )
                                        )
                                    },
                                    trailingIcon = {
                                        if (state.contextNote.isNotEmpty()) {
                                            IconButton(onClick = { viewModel.updateContextNote("") }) {
                                                Icon(
                                                    Icons.Filled.Close,
                                                    contentDescription = tr("Clear description", "Beschreibung löschen")
                                                )
                                            }
                                        }
                                    },
                                    enabled = !state.isAnalyzing,
                                    maxLines = 3,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                FilledTonalButton(
                                    onClick = viewModel::reanalyzeWithContext,
                                    enabled = !state.isAnalyzing && state.contextNote.isNotBlank(),
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(tr("Re-analyze Photo with Context", "Foto mit Hinweis neu analysieren"))
                                }
                            }
                        }
                    }
                }

                items(analysis.items, key = { it.id }) { item ->
                    DetectedIngredientCard(
                        item = item,
                        onToggle = { viewModel.toggleItemIncluded(item.id) },
                        onAdjustGrams = { delta ->
                            viewModel.updateItemGrams(item.id, item.editedGrams + delta)
                        }
                    )
                }

                item(key = "log_cta") {
                    Button(
                        onClick = viewModel::logReviewedMeal,
                        enabled = analysis.items.any { it.included },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            tr(
                                "Log Selected Items to ${state.selectedMealSlot.label}",
                                "Auswahl zu ${state.selectedMealSlot.localizedLabel(lang)} hinzufügen"
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetectedIngredientCard(
    item: DetectedMealItem,
    onToggle: () -> Unit,
    onAdjustGrams: (Double) -> Unit
) {
    val nutrients = item.currentNutrients
    val microBadges = nutrients.micronutrients.entries
        .filter { it.value > 0.0 }
        .take(4)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Checkbox(checked = item.included, onCheckedChange = { onToggle() })
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.name, style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "${tr("Confidence", "Sicherheit")} ${(item.confidence * 100).roundToInt()}% • " +
                            "${nutrients.kcal.roundToInt()} kcal  " +
                            "(${tr("P", "E")} ${nutrients.proteinG.roundToInt()}g, ${tr("C", "KH")} ${nutrients.carbsG.roundToInt()}g, F ${nutrients.fatG.roundToInt()}g)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Portion: ${item.editedGrams.roundToInt()} g",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onAdjustGrams(-20.0) }) {
                        Icon(Icons.Filled.Remove, contentDescription = tr("Decrease grams", "Gramm verringern"))
                    }
                    IconButton(onClick = { onAdjustGrams(20.0) }) {
                        Icon(Icons.Filled.Add, contentDescription = tr("Increase grams", "Gramm erhöhen"))
                    }
                }
            }

            if (microBadges.isNotEmpty()) {
                Text(
                    text = "${tr("Key micros", "Wichtige Mikros")}: " + microBadges.joinToString(" • ") { (type, amt) ->
                        "${type.shortCode} ${NutrientFormatters.formatNutrientAmount(amt, type)}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(start = 12.dp)
                )
            }
        }
    }
}
