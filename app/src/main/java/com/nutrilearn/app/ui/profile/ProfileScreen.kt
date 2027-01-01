package com.nutrilearn.app.ui.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.health.connect.client.PermissionController
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.nutrilearn.app.data.local.seed.FoodSeedData
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nutrilearn.app.domain.calculator.GentleNudgeTemplate
import com.nutrilearn.app.domain.i18n.localizedLabel
import com.nutrilearn.app.domain.i18n.t
import com.nutrilearn.app.domain.model.ActivityLevel
import com.nutrilearn.app.domain.model.AiSpeedMode
import com.nutrilearn.app.domain.model.AppLanguage
import com.nutrilearn.app.domain.model.BiologicalSex
import com.nutrilearn.app.domain.model.HealthConnectAvailability
import com.nutrilearn.app.domain.model.NutrientType
import com.nutrilearn.app.domain.model.NutritionGoal
import com.nutrilearn.app.domain.model.ThemeMode
import com.nutrilearn.app.ui.i18n.LocalAppLanguage
import com.nutrilearn.app.ui.i18n.tr
import com.nutrilearn.app.ui.theme.LocalExperimentalUiV2
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onBack: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lang = LocalAppLanguage.current
    val snackbarHostState = remember { SnackbarHostState() }

    var name by remember(state.profile) { mutableStateOf(state.profile.name) }
    var ageText by remember(state.profile) { mutableStateOf(state.profile.age.toString()) }
    var weightText by remember(state.profile) { mutableStateOf(state.profile.weightKg.roundToInt().toString()) }
    var heightText by remember(state.profile) { mutableStateOf(state.profile.heightCm.roundToInt().toString()) }
    var sex by remember(state.profile) { mutableStateOf(state.profile.biologicalSex) }
    var activity by remember(state.profile) { mutableStateOf(state.profile.activityLevel) }
    var goal by remember(state.profile) { mutableStateOf(state.profile.goal) }

    var kcalText by remember(state.targets) { mutableStateOf(state.targets.kcal.roundToInt().toString()) }
    var proteinText by remember(state.targets) { mutableStateOf(state.targets.proteinG.roundToInt().toString()) }
    var carbsText by remember(state.targets) { mutableStateOf(state.targets.carbsG.roundToInt().toString()) }
    var fatText by remember(state.targets) { mutableStateOf(state.targets.fatG.roundToInt().toString()) }

    var apiKeyInput by remember(state.profile.geminiApiKey) { mutableStateOf(state.profile.geminiApiKey) }
    var showApiKey by remember { mutableStateOf(false) }

    var cloudEmail by remember { mutableStateOf("") }
    var cloudPassword by remember { mutableStateOf("") }
    var showCloudPassword by remember { mutableStateOf(false) }
    var isCreateAccountMode by remember { mutableStateOf(false) }
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current

    val healthConnectPermissionLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) {
        viewModel.onHealthConnectPermissionsResult()
    }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            viewModel.exportBackup { json ->
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                        out.flush()
                    } ?: error("Unable to open destination file")
                }
            }
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                    ?: error("Unable to read selected file")
            }.fold(
                onSuccess = { rawJson -> viewModel.importBackup(rawJson) },
                onFailure = { err ->
                    viewModel.showMessage(
                        lang.t(
                            "Could not read file: ${err.localizedMessage ?: "error"}",
                            "Datei konnte nicht gelesen werden: ${err.localizedMessage ?: "Fehler"}"
                        )
                    )
                }
            )
        }
    }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = tr("Back", "Zurück")
                        )
                    }
                },
                title = { Text(tr("Profile & Targets", "Profil & Ziele"), fontWeight = FontWeight.Bold) }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Learning Progress Summary
            item(key = "mastery_summary") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(tr("Hi, ${state.profile.name}", "Hallo, ${state.profile.name}"), style = MaterialTheme.typography.titleLarge)
                            Text(
                                tr(
                                    "Learning Hub Mastery: ${state.masteredNutrients} / ${state.totalNutrients} micronutrients",
                                    "Lernfortschritt: ${state.masteredNutrients} / ${state.totalNutrients} Mikronährstoffe gemeistert"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Cloud Account & Multi-Device Sync Card (Supabase Auth + RLS)
            if (state.cloudSync.isConfigured) {
                item(key = "cloud_sync_card") {
                    val cloud = state.cloudSync
                    Card(shape = RoundedCornerShape(18.dp)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (cloud.isSignedIn) Icons.Filled.CloudDone else Icons.Filled.CloudSync,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = tr("Cloud Account & Multi-Device Sync", "Cloud-Konto & Geräte-Synchronisierung"),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }

                            if (cloud.isSignedIn) {
                                Text(
                                    text = tr(
                                        "Signed in as ${cloud.userEmail.orEmpty()}",
                                        "Angemeldet als ${cloud.userEmail.orEmpty()}"
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                val syncedLabel = cloud.lastSyncedAtMillis?.let { ts ->
                                    val formatted = Instant.ofEpochMilli(ts)
                                        .atZone(ZoneId.systemDefault())
                                        .format(DateTimeFormatter.ofPattern("dd.MM. HH:mm"))
                                    tr("Last synced: $formatted", "Zuletzt synchronisiert: $formatted")
                                } ?: tr("Ready to sync", "Bereit zum Synchronisieren")
                                Text(
                                    text = if (cloud.isSyncing) {
                                        tr("Syncing meals, foods & targets...", "Synchronisiere Mahlzeiten, Lebensmittel & Ziele...")
                                    } else {
                                        syncedLabel
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = tr(
                                        "Your meals, custom foods, scanned products, targets, and learning progress sync automatically across all devices signed into this account. Your Gemini API key stays strictly local on each device.",
                                        "Deine Mahlzeiten, eigenen & gescannten Lebensmittel, Ziele und dein Lernfortschritt synchronisieren automatisch über alle Geräte dieses Kontos. Dein Gemini API-Schlüssel bleibt streng lokal auf jedem Gerät."
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                cloud.lastError?.let { err ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.errorContainer,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = err,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = viewModel::syncCloudNow,
                                        enabled = !cloud.isSyncing,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                        modifier = Modifier.weight(1.15f)
                                    ) {
                                        if (cloud.isSyncing) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(16.dp),
                                                strokeWidth = 2.dp
                                            )
                                        } else {
                                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = tr("Sync Now", "Synchronisieren"),
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = viewModel::signOutCloudAccount,
                                        enabled = !cloud.isSyncing,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = tr("Sign Out", "Abmelden"),
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    text = tr(
                                        "Optional: create a free account to automatically sync your meals, scanned foods, and targets across multiple devices. Existing local data is safely merged on sign-in.",
                                        "Optional: Erstelle ein kostenloses Konto, um Mahlzeiten, gescannte Produkte und Ziele automatisch über mehrere Geräte zu synchronisieren. Lokale Daten werden beim Anmelden sicher zusammengeführt."
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(
                                        selected = !isCreateAccountMode,
                                        onClick = { isCreateAccountMode = false },
                                        label = { Text(tr("Sign In", "Anmelden")) }
                                    )
                                    FilterChip(
                                        selected = isCreateAccountMode,
                                        onClick = { isCreateAccountMode = true },
                                        label = { Text(tr("Create Account", "Konto erstellen")) }
                                    )
                                }

                                cloud.pendingEmailConfirmation?.let { pendingEmail ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Text(
                                                    text = tr("Confirm your email", "E-Mail bestätigen"),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Text(
                                                text = tr(
                                                    "We sent a confirmation link to $pendingEmail. Tap the link in your inbox, then tap Sign In below.",
                                                    "Wir haben einen Bestätigungslink an $pendingEmail gesendet. Klicke auf den Link im Postfach und melde dich danach unten an."
                                                ),
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                            TextButton(
                                                onClick = { viewModel.resendConfirmationEmail(pendingEmail) },
                                                enabled = !cloud.isSyncing
                                            ) {
                                                Text(tr("Resend confirmation email", "Bestätigungs-E-Mail erneut senden"))
                                            }
                                        }
                                    }
                                }

                                cloud.lastError?.let { err ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.errorContainer,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = err,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = cloudEmail,
                                    onValueChange = { cloudEmail = it },
                                    label = { Text(tr("Email address", "E-Mail-Adresse")) },
                                    singleLine = true,
                                    enabled = !cloud.isSyncing,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = cloudPassword,
                                    onValueChange = { cloudPassword = it },
                                    label = {
                                        Text(
                                            if (isCreateAccountMode) {
                                                tr("Password (min. 6 characters)", "Passwort (mind. 6 Zeichen)")
                                            } else {
                                                tr("Password", "Passwort")
                                            }
                                        )
                                    },
                                    singleLine = true,
                                    enabled = !cloud.isSyncing,
                                    visualTransformation = if (showCloudPassword) {
                                        VisualTransformation.None
                                    } else {
                                        PasswordVisualTransformation()
                                    },
                                    trailingIcon = {
                                        IconButton(onClick = { showCloudPassword = !showCloudPassword }) {
                                            Icon(
                                                imageVector = if (showCloudPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                                contentDescription = tr("Toggle password visibility", "Passwort anzeigen/verbergen")
                                            )
                                        }
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Button(
                                    onClick = {
                                        if (isCreateAccountMode) {
                                            viewModel.signUpCloudAccount(cloudEmail, cloudPassword)
                                        } else {
                                            viewModel.signInCloudAccount(cloudEmail, cloudPassword)
                                        }
                                    },
                                    enabled = !cloud.isSyncing && cloudEmail.isNotBlank() && cloudPassword.length >= 6,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    if (cloud.isSyncing) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                    }
                                    Text(
                                        if (isCreateAccountMode) {
                                            tr("Create Account", "Konto erstellen")
                                        } else {
                                            tr("Sign In & Sync", "Anmelden & Synchronisieren")
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Health Connect Integration Card (Google Fit, Mi Fitness, Samsung Health, Garmin, etc.)
            item(key = "health_connect_card") {
                val hc = state.healthConnect
                Card(shape = RoundedCornerShape(18.dp)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MonitorHeart,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = tr("Health Connect (Google Fit, Mi Fitness)", "Health Connect (Google Fit, Mi Fitness)"),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        when (hc.availability) {
                            HealthConnectAvailability.NOT_SUPPORTED -> {
                                Text(
                                    text = tr(
                                        "Health Connect is not supported on this Android device.",
                                        "Health Connect wird auf diesem Android-Gerät nicht unterstützt."
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            HealthConnectAvailability.PROVIDER_UPDATE_REQUIRED -> {
                                Text(
                                    text = tr(
                                        "Install or update the free official Health Connect app from Google Play to sync burned calories, steps, workouts, and meals with Google Fit & Mi Fitness.",
                                        "Installiere oder aktualisiere die kostenlose offizielle Health-Connect-App aus dem Google Play Store, um verbrannte Kalorien, Schritte, Trainings und Mahlzeiten mit Google Fit & Mi Fitness zu synchronisieren."
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = {
                                        uriHandler.openUri("https://play.google.com/store/apps/details?id=com.google.android.apps.healthdata")
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(tr("Install Health Connect", "Health Connect installieren"))
                                }
                            }
                            HealthConnectAvailability.AVAILABLE -> {
                                Text(
                                    text = if (hc.isConnected) {
                                        tr(
                                            "Connected — two-way sync active (reads burned calories, steps & workouts; writes logged meals & 24 micronutrients).",
                                            "Verbunden – beidseitige Synchronisierung aktiv (liest verbrannte Kalorien, Schritte & Trainings; schreibt Mahlzeiten & 24 Mikronährstoffe)."
                                        )
                                    } else {
                                        tr(
                                            "Link Health Connect to compare today's intake against burned calories, steps & workouts from Mi Fitness, Google Fit, Samsung Health or Garmin — and send your logged meals back.",
                                            "Verbinde Health Connect, um deine Kalorienaufnahme mit verbrannten Kalorien, Schritten & Trainings aus Mi Fitness, Google Fit, Samsung Health oder Garmin zu vergleichen – und Mahlzeiten zurückzusenden."
                                        )
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (hc.isConnected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Text(
                                    text = tr(
                                        "Tip: Enable Health Connect sync inside Mi Fitness (Profile → Third-party data) or Google Fit (Settings → Sync with Health Connect).",
                                        "Tipp: Aktiviere Health Connect in Mi Fitness (Profil → Drittanbieterdaten) oder Google Fit (Einstellungen → Mit Health Connect synchronisieren)."
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                if (hc.isConnected) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = tr("Expand Energy Balance card by default", "Energiebilanz-Karte ausgeklappt anzeigen"),
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Text(
                                                text = tr(
                                                    "Off = starts folded as a slim bar on Today (tap to unfold)",
                                                    "Aus = startet kompakt eingeklappt auf Heute (zum Aufklappen tippen)"
                                                ),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Switch(
                                            checked = state.profile.showHealthCardOnToday,
                                            onCheckedChange = viewModel::updateShowHealthCardOnToday
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = tr("Add active burn to daily target", "Aktive Kalorien zum Tagesziel addieren"),
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Text(
                                                text = tr(
                                                    "Off = comparison only (static calorie goal)",
                                                    "Aus = nur Vergleich (festes Kalorienziel)"
                                                ),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Switch(
                                            checked = state.profile.addActiveBurnToTarget,
                                            onCheckedChange = viewModel::updateAddActiveBurnToTarget
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        if (hc.hasWriteNutritionPermission) {
                                            FilledTonalButton(
                                                onClick = viewModel::syncTodayMealsToHealthConnect,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(tr("Sync Meals", "Mahlzeiten senden"))
                                            }
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                healthConnectPermissionLauncher.launch(viewModel.healthConnectPermissions)
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                if (hc.isFullyConnected) {
                                                    tr("Permissions", "Berechtigungen")
                                                } else {
                                                    tr("Grant All", "Alle erlauben")
                                                }
                                            )
                                        }
                                    }
                                } else {
                                    Button(
                                        onClick = {
                                            healthConnectPermissionLauncher.launch(viewModel.healthConnectPermissions)
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Filled.MonitorHeart, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(tr("Connect Health Connect", "Health Connect verbinden"))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Language Switcher Card (instant whole-app + DB + Gemini + Widgets switch)
            item(key = "language_card") {
                Card(shape = RoundedCornerShape(18.dp)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(tr("Language / Sprache", "Sprache / Language"), style = MaterialTheme.typography.titleMedium)
                        }
                        val seededFoodCount = FoodSeedData.initialFoods.size
                        Text(
                            text = tr(
                                "Translates the entire app, all $seededFoodCount database foods, encyclopedia articles, offline & Gemini AI recipes, and home screen widgets.",
                                "Übersetzt die gesamte App, alle $seededFoodCount Lebensmittel in der Datenbank, Wissensartikel, Offline- & Gemini-KI-Rezepte sowie die Startbildschirm-Widgets."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppLanguage.entries.forEach { option ->
                                FilterChip(
                                    selected = state.profile.language == option,
                                    onClick = { viewModel.updateLanguage(option) },
                                    label = { Text(option.nativeLabel) }
                                )
                            }
                        }
                    }
                }
            }

            // Biometrics & Auto-RDA card
            item(key = "biometrics") {
                Card(shape = RoundedCornerShape(18.dp)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(tr("Body Metrics & RDA Profile", "Körperdaten & Tagesbedarf-Profil"), style = MaterialTheme.typography.titleMedium)

                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text(tr("Display Name", "Anzeigename")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = ageText,
                                onValueChange = { ageText = it },
                                label = { Text(tr("Age", "Alter"), maxLines = 1, softWrap = false) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(0.85f)
                            )
                            OutlinedTextField(
                                value = weightText,
                                onValueChange = { weightText = it },
                                label = { Text(tr("Weight", "Gewicht"), maxLines = 1, softWrap = false) },
                                suffix = { Text("kg") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1.1f)
                            )
                            OutlinedTextField(
                                value = heightText,
                                onValueChange = { heightText = it },
                                label = { Text(tr("Height", "Größe"), maxLines = 1, softWrap = false) },
                                suffix = { Text("cm") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1.05f)
                            )
                        }

                        Text(
                            tr(
                                "Biological Sex (sets Iron, Zinc, Mg, Vit A/C/K RDAs)",
                                "Biologisches Geschlecht (bestimmt Bedarf für Eisen, Zink, Mg, Vit A/C/K)"
                            ),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            BiologicalSex.entries.forEach { option ->
                                FilterChip(
                                    selected = sex == option,
                                    onClick = { sex = option },
                                    label = { Text(option.localizedLabel(lang)) }
                                )
                            }
                        }

                        Text(tr("Activity Level", "Aktivitätslevel"), style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ActivityLevel.entries.forEach { level ->
                                FilterChip(
                                    selected = activity == level,
                                    onClick = { activity = level },
                                    label = { Text(level.localizedLabel(lang)) }
                                )
                            }
                        }

                        Text(tr("Goal", "Ziel"), style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NutritionGoal.entries.forEach { option ->
                                FilterChip(
                                    selected = goal == option,
                                    onClick = { goal = option },
                                    label = { Text(option.localizedLabel(lang)) }
                                )
                            }
                        }

                        Button(
                            onClick = {
                                viewModel.saveProfileAndRecalculate(
                                    state.profile.copy(
                                        name = name.trim().ifBlank { "Explorer" },
                                        age = ageText.toIntOrNull()?.coerceIn(14, 100) ?: state.profile.age,
                                        weightKg = weightText.replace(',', '.').toDoubleOrNull()?.coerceIn(30.0, 250.0)
                                            ?: state.profile.weightKg,
                                        heightCm = heightText.replace(',', '.').toDoubleOrNull()?.coerceIn(120.0, 230.0)
                                            ?: state.profile.heightCm,
                                        biologicalSex = sex,
                                        activityLevel = activity,
                                        goal = goal
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(tr("Save & Recalculate Targets", "Speichern & Ziele neu berechnen"))
                        }
                    }
                }
            }

            // Manual Daily Macro Override
            item(key = "macro_targets") {
                Card(shape = RoundedCornerShape(18.dp)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(tr("Custom Daily Macro Targets", "Eigene Makro-Tagesziele"), style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = kcalText, onValueChange = { kcalText = it },
                                label = { Text(tr("Calories", "Kalorien")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true, modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = proteinText, onValueChange = { proteinText = it },
                                label = { Text(tr("Protein (g)", "Eiweiß (g)")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true, modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = carbsText, onValueChange = { carbsText = it },
                                label = { Text(tr("Carbs (g)", "Kohlenhydrate (g)")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true, modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = fatText, onValueChange = { fatText = it },
                                label = { Text(tr("Fat (g)", "Fett (g)")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true, modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                viewModel.saveCustomMacroTargets(
                                    kcal = kcalText.toDoubleOrNull() ?: state.targets.kcal,
                                    proteinG = proteinText.toDoubleOrNull() ?: state.targets.proteinG,
                                    carbsG = carbsText.toDoubleOrNull() ?: state.targets.carbsG,
                                    fatG = fatText.toDoubleOrNull() ?: state.targets.fatG
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(tr("Update Custom Macros", "Makro-Ziele aktualisieren"))
                        }
                    }
                }
            }

            // Free Gemini API Key Setup Card
            item(key = "gemini_api_setup") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Key, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(tr("Free Gemini AI Key (Vision + Smart Meals)", "Kostenloser Gemini-KI-Schlüssel (Foto + Rezepte)"), style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = if (state.isLiveGeminiConfigured)
                                tr(
                                    "Gemini AI is active for both AI Meal Vision and AI Complete-Meal Suggestions.",
                                    "Gemini-KI ist für Foto-Mahlzeitenanalyse und intelligente KI-Rezepte aktiv."
                                )
                            else
                                tr(
                                    "Paste a free Gemini API key from Google AI Studio to unlock live AI photo meal logging and AI-crafted micronutrient gap meals (stored privately on your phone).",
                                    "Füge einen kostenlosen Gemini API-Schlüssel aus Google AI Studio ein, um Live-Fotoanalyse und KI-Rezepte für Mikronährstofflücken freizuschalten (privat auf deinem Handy gespeichert)."
                                ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = apiKeyInput,
                            onValueChange = { apiKeyInput = it },
                            label = { Text(tr("Gemini API Key (AIza...)", "Gemini API-Schlüssel (AIza...)")) },
                            singleLine = true,
                            visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showApiKey = !showApiKey }) {
                                    Icon(
                                        imageVector = if (showApiKey) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = if (showApiKey) tr("Hide key", "Schlüssel verbergen") else tr("Show key", "Schlüssel anzeigen")
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { viewModel.saveGeminiApiKey(apiKeyInput) },
                                modifier = Modifier.weight(1.2f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(tr("Save Key", "Schlüssel speichern"))
                            }
                            if (state.profile.geminiApiKey.isNotBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        apiKeyInput = ""
                                        viewModel.saveGeminiApiKey("")
                                    },
                                    modifier = Modifier.weight(0.8f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(tr("Clear", "Löschen"))
                                }
                            }
                        }

                        FilledTonalButton(
                            onClick = { uriHandler.openUri("https://aistudio.google.com/apikey") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tr("Get Free Key at Google AI Studio", "Kostenlosen Schlüssel bei Google AI Studio holen"))
                        }

                        Text(tr("AI Speed / Model", "KI-Geschwindigkeit / Modell"), style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AiSpeedMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = state.profile.aiSpeedMode == mode,
                                    onClick = { viewModel.updateAiSpeedMode(mode) },
                                    label = { Text(mode.localizedLabel(lang)) }
                                )
                            }
                        }
                    }
                }
            }

            // Appearance & AI Vision Settings
            item(key = "settings") {
                Card(shape = RoundedCornerShape(18.dp)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(tr("Appearance & AI Vision", "Design & KI-Fotoanalyse"), style = MaterialTheme.typography.titleMedium)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    tr("Experimental Design (V2)", "Experimentelles Design (V2)"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    tr(
                                        "Live switch between the new V2 redesign and the classic V1 layout",
                                        "Sofort zwischen dem neuen V2-Redesign und dem klassischen V1-Design wechseln"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = state.profile.experimentalUiV2,
                                onCheckedChange = viewModel::updateExperimentalUiV2
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    tr("Shake for AI Photo", "Schütteln für KI-Foto"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    tr(
                                        "Gently shake your phone in the app to open AI Meal Vision directly",
                                        "Schüttle dein Handy in der App kurz, um direkt die KI-Fotoanalyse zu öffnen"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = state.profile.shakeForAiVision,
                                onCheckedChange = viewModel::updateShakeForAiVision
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = state.profile.themeMode == mode,
                                    onClick = { viewModel.updateTheme(mode, state.profile.useDynamicColor) },
                                    label = { Text(mode.localizedLabel(lang)) }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tr("Material You Dynamic Color", "Material You Dynamische Farben"), style = MaterialTheme.typography.titleSmall)
                                Text(
                                    tr(
                                        "Adapts palette to Android 12+ wallpaper colors",
                                        "Passt die Farben an dein Android-12+-Hintergrundbild an"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = state.profile.useDynamicColor,
                                onCheckedChange = { viewModel.updateTheme(state.profile.themeMode, it) }
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tr("Force AI Vision Demo Mode", "KI-Fotoanalyse Demo-Modus erzwingen"), style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = if (state.isLiveGeminiConfigured)
                                        tr(
                                            "Gemini API key detected — toggle on to test offline demo breakdowns",
                                            "Gemini API-Schlüssel aktiv — einschalten für Offline-Demo-Tests"
                                        )
                                    else tr(
                                        "No Gemini API key set — Demo Mode runs automatically",
                                        "Kein Gemini API-Schlüssel hinterlegt — Demo-Modus läuft automatisch"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = state.profile.forceDemoVision || !state.isLiveGeminiConfigured,
                                enabled = state.isLiveGeminiConfigured,
                                onCheckedChange = viewModel::updateForceDemoVision
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    tr("Daily Food Fact popup", "Täglicher Food-Fact beim Öffnen"),
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    tr(
                                        "Shows once per new day when opening the app (always available in Learn)",
                                        "Erscheint einmal täglich beim Öffnen (danach immer unter Lernen verfügbar)"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = state.profile.showDailyFoodFactPopup,
                                onCheckedChange = viewModel::updateShowDailyFoodFactPopup
                            )
                        }

                        if (LocalExperimentalUiV2.current) {
                            val nudgePreview = remember(lang) {
                                GentleNudgeTemplate.buildEveningReminder(
                                    focusNutrients = listOf(NutrientType.VITAMIN_D, NutrientType.MAGNESIUM),
                                    language = lang
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        tr("Gentle evening focus nudge (opt-in)", "Sanfter Abend-Impuls (Opt-in)"),
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = "\"$nudgePreview\"",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = state.profile.eveningNudgeEnabled,
                                    onCheckedChange = viewModel::updateEveningNudgeEnabled
                                )
                            }
                        }
                    }
                }
            }

            // JSON Backup & Restore Card
            item(key = "backup_restore") {
                Card(shape = RoundedCornerShape(18.dp)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.SaveAlt, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(tr("Backup & Restore (JSON)", "Backup & Wiederherstellen (JSON)"), style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = tr(
                                "Export all your logged meals, custom foods, scanned barcodes, targets, and learning progress to a portable JSON file (your Gemini API key is excluded for safety and preserved on restore).",
                                "Exportiere alle erfassten Mahlzeiten, eigenen Lebensmittel, gescannten Barcodes, Tagesziele und Lernfortschritte als JSON-Datei (dein Gemini API-Schlüssel wird aus Sicherheitsgründen nicht exportiert und beim Import erhalten)."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    exportBackupLauncher.launch("nutrilearn-backup-${LocalDate.now()}.json")
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(tr("Export", "Exportieren"))
                            }
                            FilledTonalButton(
                                onClick = {
                                    importBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(tr("Restore", "Importieren"))
                            }
                        }
                    }
                }
            }
        }
    }
}
