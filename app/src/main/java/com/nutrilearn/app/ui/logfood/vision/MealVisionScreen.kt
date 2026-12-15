package com.nutrilearn.app.ui.logfood.vision

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.speech.RecognizerIntent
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
import androidx.compose.material.icons.filled.Mic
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
import com.nutrilearn.app.domain.model.AppLanguage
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

    val speechRecognizerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                viewModel.appendDictatedText(spoken)
            }
        }
    }

    val speechLocale = if (lang == AppLanguage.GERMAN) "de-DE" else "en-US"
    val speechPrompt = tr(
        "Describe what you ate...",
        "Beschreibe, was du gegessen hast..."
    )
    val noSpeechRecognizerMsg = tr(
        "Voice input is not available on this device. You can still type your meal description.",
        "Spracheingabe ist auf diesem Gerät nicht verfügbar. Du kannst deine Mahlzeit weiterhin eintippen."
    )
    val launchVoiceDictation: () -> Unit = {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, speechLocale)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, speechLocale)
            putExtra(RecognizerIntent.EXTRA_PROMPT, speechPrompt)
        }
        try {
            speechRecognizerLauncher.launch(intent)
        } catch (_: ActivityNotFoundException) {
            viewModel.reportError(noSpeechRecognizerMsg)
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
                title = { Text(tr("AI Meal Analyzer", "KI-Mahlzeitenanalyse"), fontWeight = FontWeight.Bold) },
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
                                text = if (state.isLiveApiConfigured) tr("Gemini AI Active", "Gemini KI aktiv")
                                else tr("Demo Mode — Paste free Gemini key in Profile", "Demo-Modus — kostenlosen Gemini-Schlüssel im Profil einfügen"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = tr(
                                "Type or dictate what you ate for an instant AI estimate — no photo needed. Or pair your description with a photo from your camera or gallery for extra accuracy.",
                                "Schreibe oder diktiere, was du gegessen hast – auch ganz ohne Foto. Oder kombiniere die Beschreibung mit einem Foto für noch höhere Genauigkeit."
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
                                        "Describe your meal (works with or without a photo)",
                                        "Mahlzeit beschreiben (mit oder ohne Foto)"
                                    )
                                )
                            },
                            placeholder = {
                                Text(
                                    tr(
                                        "e.g. Bowl of red lentil soup, 2 slices of sourdough bread, glass of orange juice",
                                        "z. B. Schüssel rote Linsensuppe, 2 Scheiben Sauerteigbrot, Glas Orangensaft"
                                    )
                                )
                            },
                            trailingIcon = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (state.contextNote.isNotEmpty()) {
                                        IconButton(
                                            onClick = { viewModel.updateContextNote("") },
                                            enabled = !state.isAnalyzing
                                        ) {
                                            Icon(
                                                Icons.Filled.Close,
                                                contentDescription = tr("Clear description", "Beschreibung löschen")
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = launchVoiceDictation,
                                        enabled = !state.isAnalyzing
                                    ) {
                                        Icon(
                                            Icons.Filled.Mic,
                                            contentDescription = tr("Dictate meal description", "Mahlzeit einsprechen"),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            },
                            enabled = !state.isAnalyzing,
                            minLines = 2,
                            maxLines = 4,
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

                        Button(
                            onClick = viewModel::analyzeDescription,
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !state.isAnalyzing && state.contextNote.isNotBlank()
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tr("Estimate Meal from Description", "Mahlzeit aus Beschreibung schätzen"))
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FilledTonalButton(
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

                            val hasPhoto = state.lastPhotoUri != null
                            HorizontalDivider()
                            Text(
                                text = if (hasPhoto) {
                                    tr(
                                        "Wrong dish or missing ingredients? Describe or dictate changes and re-analyze this photo:",
                                        "Falsches Gericht oder fehlende Zutaten? Beschreibe oder diktiere Ergänzungen und analysiere das Foto erneut:"
                                    )
                                } else {
                                    tr(
                                        "Missing details or different portion? Edit or dictate updates and re-analyze:",
                                        "Fehlende Details oder andere Portion? Bearbeite oder diktiere Ergänzungen und analysiere erneut:"
                                    )
                                },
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
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (state.contextNote.isNotEmpty()) {
                                            IconButton(
                                                onClick = { viewModel.updateContextNote("") },
                                                enabled = !state.isAnalyzing
                                            ) {
                                                Icon(
                                                    Icons.Filled.Close,
                                                    contentDescription = tr("Clear description", "Beschreibung löschen")
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = launchVoiceDictation,
                                            enabled = !state.isAnalyzing
                                        ) {
                                            Icon(
                                                Icons.Filled.Mic,
                                                contentDescription = tr("Dictate meal description", "Mahlzeit einsprechen"),
                                                tint = MaterialTheme.colorScheme.primary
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
                                Text(
                                    if (hasPhoto) {
                                        tr("Re-analyze Photo with Context", "Foto mit Hinweis neu analysieren")
                                    } else {
                                        tr("Re-analyze Description", "Beschreibung neu analysieren")
                                    }
                                )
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
    val allPositiveMicros = nutrients.micronutrients.entries.filter { it.value > 0.0 }
    val microBadges = allPositiveMicros.take(5)
    val extraMicroCount = (allPositiveMicros.size - microBadges.size).coerceAtLeast(0)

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
                val badgesText = microBadges.joinToString(" • ") { (type, amt) ->
                    "${type.shortCode} ${NutrientFormatters.formatNutrientAmount(amt, type)}"
                }
                val suffix = if (extraMicroCount > 0) " (+$extraMicroCount ${tr("more", "weitere")})" else ""
                Text(
                    text = "${tr("Key micros", "Wichtige Mikros")}: $badgesText$suffix",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(start = 12.dp)
                )
            }
        }
    }
}
