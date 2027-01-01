package com.nutrilearn.app.ui.logfood.barcode

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.nutrilearn.app.domain.i18n.FoodGermanCatalog
import com.nutrilearn.app.domain.model.FoodItem
import com.nutrilearn.app.ui.components.V2SkeletonBox
import com.nutrilearn.app.ui.i18n.LocalAppLanguage
import com.nutrilearn.app.ui.i18n.tr
import com.nutrilearn.app.ui.logfood.CreateCustomFoodSheet
import com.nutrilearn.app.ui.logfood.PortionLogSheet
import com.nutrilearn.app.ui.theme.LocalExperimentalUiV2
import java.util.concurrent.Executors
import kotlin.math.roundToInt

@OptIn(ExperimentalGetImage::class)
@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarcodeScannerScreen(
    viewModel: BarcodeScannerViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val view = LocalView.current

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val loggedMessage by viewModel.loggedMessage.collectAsStateWithLifecycle()
    val isAiConfigured by viewModel.isAiConfigured.collectAsStateWithLifecycle()
    val isEstimatingWithAi by viewModel.isEstimatingWithAi.collectAsStateWithLifecycle()
    val referenceFoods by viewModel.referenceFoods.collectAsStateWithLifecycle()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var torchEnabled by remember { mutableStateOf(false) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    var showManualDialog by remember { mutableStateOf(false) }
    var manualCode by remember { mutableStateOf("") }
    var foodToLog by remember { mutableStateOf<FoodItem?>(null) }
    var foodToMatchBase by remember { mutableStateOf<FoodItem?>(null) }
    var customBarcodeToCreate by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    LaunchedEffect(loggedMessage) {
        val msg = loggedMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeLoggedMessage()
        }
    }

    val analyzerExecutor = remember { Executors.newSingleThreadExecutor() }
    val mlKitScanner = remember {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(
                Barcode.FORMAT_EAN_13,
                Barcode.FORMAT_EAN_8,
                Barcode.FORMAT_UPC_A,
                Barcode.FORMAT_UPC_E
            )
            .build()
        BarcodeScanning.getClient(options)
    }

    DisposableEffect(Unit) {
        onDispose {
            analyzerExecutor.shutdown()
            mlKitScanner.close()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(tr("Scan Barcode", "Barcode scannen"), color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = tr("Back", "Zurück"),
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showManualDialog = true }) {
                        Icon(
                            imageVector = Icons.Filled.Keyboard,
                            contentDescription = tr("Enter barcode manually", "Barcode manuell eingeben"),
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = {
                            torchEnabled = !torchEnabled
                            boundCamera?.cameraControl?.enableTorch(torchEnabled)
                        }
                    ) {
                        Icon(
                            imageVector = if (torchEnabled) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                            contentDescription = tr("Toggle flashlight", "Taschenlampe"),
                            tint = if (torchEnabled) Color(0xFFFBBF24) else Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Black.copy(alpha = 0.6f)
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .padding(innerPadding)
        ) {
            if (hasCameraPermission) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        val previewView = PreviewView(ctx)
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                        cameraProviderFuture.addListener({
                            val cameraProvider = cameraProviderFuture.get()
                            val preview = Preview.Builder().build().also {
                                it.surfaceProvider = previewView.surfaceProvider
                            }
                            val imageAnalysis = ImageAnalysis.Builder()
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build()
                            imageAnalysis.setAnalyzer(analyzerExecutor) { imageProxy ->
                                val mediaImage = imageProxy.image
                                if (mediaImage != null) {
                                    val inputImage = InputImage.fromMediaImage(
                                        mediaImage,
                                        imageProxy.imageInfo.rotationDegrees
                                    )
                                    mlKitScanner.process(inputImage)
                                        .addOnSuccessListener { barcodes ->
                                            val code = barcodes.firstOrNull()?.rawValue
                                            if (!code.isNullOrBlank()) {
                                                view.post {
                                                    val feedback = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                                        HapticFeedbackConstants.CONFIRM
                                                    } else {
                                                        HapticFeedbackConstants.LONG_PRESS
                                                    }
                                                    view.performHapticFeedback(feedback)
                                                    viewModel.onBarcodeDetected(code)
                                                }
                                            }
                                        }
                                        .addOnCompleteListener { imageProxy.close() }
                                } else {
                                    imageProxy.close()
                                }
                            }
                            try {
                                cameraProvider.unbindAll()
                                boundCamera = cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    CameraSelector.DEFAULT_BACK_CAMERA,
                                    preview,
                                    imageAnalysis
                                )
                            } catch (_: Exception) {
                            }
                        }, ContextCompat.getMainExecutor(ctx))
                        previewView
                    }
                )

                // Viewfinder overlay
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val boxW = size.width * 0.78f
                    val boxH = boxW * 0.52f
                    val left = (size.width - boxW) / 2f
                    val top = (size.height - boxH) / 2.4f

                    drawRoundRect(
                        color = Color(0xFF5CE1A8),
                        topLeft = Offset(left, top),
                        size = Size(boxW, boxH),
                        cornerRadius = CornerRadius(24f, 24f),
                        style = Stroke(width = 6f)
                    )
                    drawLine(
                        color = Color(0xFF5CE1A8).copy(alpha = 0.75f),
                        start = Offset(left + 20f, top + boxH / 2f),
                        end = Offset(left + boxW - 20f, top + boxH / 2f),
                        strokeWidth = 3f
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = tr(
                            "Camera permission is needed to scan EAN / UPC barcodes.",
                            "Kamerazugriff wird benötigt, um EAN-/UPC-Barcodes zu scannen."
                        ),
                        color = Color.White,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                        Text(tr("Grant Camera Permission", "Kamerazugriff erlauben"))
                    }
                    OutlinedButton(onClick = { showManualDialog = true }) {
                        Text(tr("Enter Barcode Manually", "Barcode manuell eingeben"), color = Color.White)
                    }
                }
            }

            // Bottom status / result panel
            val isV2 = LocalExperimentalUiV2.current
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(16.dp),
                shape = RoundedCornerShape(20.dp),
                tonalElevation = 4.dp
            ) {
                when (val state = uiState) {
                    is BarcodeScanUiState.Scanning -> {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(tr("Align EAN-13 / EAN-8 / UPC inside the frame", "EAN-13 / EAN-8 / UPC im Rahmen ausrichten"), style = MaterialTheme.typography.titleSmall)
                            Text(
                                tr(
                                    "Scanned products are cached locally in Room so repeat scans work offline.",
                                    "Gescannte Produkte werden lokal gespeichert und funktionieren beim nächsten Mal auch offline."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    is BarcodeScanUiState.Loading -> {
                        if (isV2) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = tr("Looking up ${state.barcode}…", "Suche ${state.barcode}…"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                V2SkeletonBox(modifier = Modifier.fillMaxWidth(0.7f).height(14.dp))
                                V2SkeletonBox(modifier = Modifier.fillMaxWidth(0.5f).height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    V2SkeletonBox(modifier = Modifier.weight(1f).height(34.dp), shape = RoundedCornerShape(10.dp))
                                    V2SkeletonBox(modifier = Modifier.weight(1f).height(34.dp), shape = RoundedCornerShape(10.dp))
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                                Column {
                                    Text(tr("Looking up ${state.barcode}...", "Suche ${state.barcode}..."), style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        tr(
                                            "Checking offline Room cache & OpenFoodFacts",
                                            "Prüfe Offline-Cache & OpenFoodFacts"
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    is BarcodeScanUiState.ProductFound -> {
                        val food = state.food
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(food.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = buildString {
                                            if (!food.brand.isNullOrBlank()) append("${food.brand} • ")
                                            append("${food.nutrientsPer100.kcal.roundToInt()} kcal / 100${food.per100Unit}")
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (state.fromCache) {
                                    Icon(
                                        imageVector = Icons.Filled.OfflinePin,
                                        contentDescription = tr("Offline cache hit", "Offline gespeichert"),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Text(
                                text = "${tr("P", "E")} ${food.nutrientsPer100.proteinG.roundToInt()}g  •  " +
                                    "${tr("C", "KH")} ${food.nutrientsPer100.carbsG.roundToInt()}g  •  " +
                                    "F ${food.nutrientsPer100.fatG.roundToInt()}g  •  " +
                                    "${food.nutrientsPer100.micronutrients.size} ${tr("micros", "Mikros")}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            val provenance = food.nutrientsPer100.micronutrientNote
                            if (!provenance.isNullOrBlank()) {
                                Text(
                                    text = provenance,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (food.nutrientsPer100.micronutrients.size >= 5)
                                        MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.tertiary
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilledTonalButton(
                                    onClick = { foodToMatchBase = food },
                                    modifier = Modifier.weight(1f),
                                    enabled = !isEstimatingWithAi,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoFixHigh,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        if (isAiConfigured) tr("Match Base", "Basis wählen")
                                        else if (food.nutrientsPer100.micronutrients.size >= 5)
                                            tr("Change Base Food Match", "Basis-Lebensmittel ändern")
                                        else tr("Match Base Food for Micronutrients", "Basis-Lebensmittel zuordnen"),
                                        maxLines = 1
                                    )
                                }
                                if (isAiConfigured) {
                                    FilledTonalButton(
                                        onClick = { viewModel.estimateWithAi(food) },
                                        modifier = Modifier.weight(1f),
                                        enabled = !isEstimatingWithAi,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        if (isEstimatingWithAi) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(15.dp),
                                                strokeWidth = 2.dp
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Filled.AutoAwesome,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            tr("Estimate with AI", "Mit KI schätzen"),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = viewModel::resumeScanning,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(tr("Scan Again", "Neu scannen"))
                                }
                                Button(
                                    onClick = { foodToLog = food },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(tr("Log Portion", "Portion erfassen"))
                                }
                            }
                        }
                    }

                    is BarcodeScanUiState.ProductNotFound -> {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(tr("Barcode ${state.barcode} not found", "Barcode ${state.barcode} nicht gefunden"), style = MaterialTheme.typography.titleMedium)
                            Text(
                                tr(
                                    "This barcode isn't in OpenFoodFacts yet. Create a custom food once and NutriLearn will remember it offline.",
                                    "Dieser Barcode ist noch nicht in OpenFoodFacts. Lege einmalig ein eigenes Lebensmittel an – NutriLearn merkt es sich offline."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = viewModel::resumeScanning,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(tr("Retry", "Erneut"))
                                }
                                Button(
                                    onClick = { customBarcodeToCreate = state.barcode },
                                    modifier = Modifier.weight(1.4f)
                                ) {
                                    Text(tr("Create Custom Food", "Eigenes erstellen"))
                                }
                            }
                        }
                    }

                    is BarcodeScanUiState.LookupError -> {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(tr("Could not reach OpenFoodFacts", "OpenFoodFacts nicht erreichbar"), style = MaterialTheme.typography.titleMedium)
                            Text(
                                state.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = { viewModel.lookup(state.barcode) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(tr("Retry", "Erneut"))
                                }
                                Button(
                                    onClick = { customBarcodeToCreate = state.barcode },
                                    modifier = Modifier.weight(1.3f)
                                ) {
                                    Text(tr("Create Custom Food", "Eigenes erstellen"))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showManualDialog) {
        AlertDialog(
            onDismissRequest = { showManualDialog = false },
            title = { Text(tr("Enter Barcode", "Barcode eingeben")) },
            text = {
                OutlinedTextField(
                    value = manualCode,
                    onValueChange = { manualCode = it },
                    label = { Text("EAN-13 / EAN-8 / UPC") },
                    placeholder = { Text(tr("e.g. 3017620422003", "z. B. 3017620422003")) },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showManualDialog = false
                        viewModel.lookup(manualCode)
                    },
                    enabled = manualCode.isNotBlank()
                ) {
                    Text(tr("Look Up", "Suchen"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showManualDialog = false }) { Text(tr("Cancel", "Abbrechen")) }
            }
        )
    }

    foodToLog?.let { food ->
        PortionLogSheet(
            food = food,
            onDismiss = { foodToLog = null },
            onLogStandard = { grams, slot ->
                foodToLog = null
                viewModel.logStandardPortion(food, grams, slot)
            },
            onLogCustomMix = { volume, ratio, salt, slot ->
                foodToLog = null
                viewModel.logCustomMix(food, volume, ratio, salt, slot)
            }
        )
    }

    customBarcodeToCreate?.let { missingCode ->
        CreateCustomFoodSheet(
            prefilledBarcode = missingCode,
            onDismiss = { customBarcodeToCreate = null },
            onSave = { customFood ->
                customBarcodeToCreate = null
                viewModel.saveCustomFoodForBarcode(customFood)
            }
        )
    }

    foodToMatchBase?.let { scanned ->
        BaseFoodMatcherSheet(
            scannedProductName = scanned.name,
            referenceFoods = referenceFoods,
            onDismiss = { foodToMatchBase = null },
            onSelectBaseFood = { ref ->
                foodToMatchBase = null
                viewModel.matchWithBaseFood(scanned, ref)
            }
        )
    }
}

@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BaseFoodMatcherSheet(
    scannedProductName: String,
    referenceFoods: List<FoodItem>,
    onDismiss: () -> Unit,
    onSelectBaseFood: (FoodItem) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val lang = LocalAppLanguage.current
    var search by remember { mutableStateOf("") }
    val filtered = remember(search, referenceFoods) {
        val q = search.trim()
        if (q.isEmpty()) referenceFoods
        else referenceFoods.filter { FoodGermanCatalog.matchesQuery(it, q) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(tr("Match Base Food", "Basis-Lebensmittel zuordnen"), style = MaterialTheme.typography.headlineSmall)
            Text(
                text = tr(
                    "Pick the closest whole food for \"$scannedProductName\". Its exact label calories, macros, and sodium stay untouched—missing micronutrients are filled and cached offline.",
                    "Wähle das ähnlichste Grundlebensmittel für \"$scannedProductName\". Kalorien, Makros und Natrium vom Etikett bleiben exakt erhalten – fehlende Mikronährstoffe werden ergänzt und offline gespeichert."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text(tr("Search yogurt, oats, salmon, bread...", "Suche Joghurt, Hafer, Lachs, Brot...")) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filtered, key = { "${it.id}_${it.name}" }) { ref ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectBaseFood(ref) },
                        shape = RoundedCornerShape(12.dp),
                        tonalElevation = 1.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(FoodGermanCatalog.localizeFoodName(ref.name, lang), style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${FoodGermanCatalog.localizeCategory(ref.category, lang)} • ${ref.nutrientsPer100.micronutrients.size} ${tr("micronutrients", "Mikronährstoffe")}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = tr("Apply", "Übernehmen"),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
