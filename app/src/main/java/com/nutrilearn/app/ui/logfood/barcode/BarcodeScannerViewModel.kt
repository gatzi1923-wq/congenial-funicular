package com.nutrilearn.app.ui.logfood.barcode

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nutrilearn.app.data.remote.gemini.GeminiVisionParser
import com.nutrilearn.app.domain.calculator.NutritionCalculator
import com.nutrilearn.app.domain.model.FoodItem
import com.nutrilearn.app.domain.model.MealLogEntry
import com.nutrilearn.app.domain.model.MealSlot
import com.nutrilearn.app.domain.repository.BarcodeLookupResult
import com.nutrilearn.app.domain.repository.BarcodeRepository
import com.nutrilearn.app.domain.repository.FoodRepository
import com.nutrilearn.app.domain.repository.MealLogRepository
import com.nutrilearn.app.domain.util.ActionIdempotencyGuard
import com.nutrilearn.app.ui.state.SelectedDayStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface BarcodeScanUiState {
    data object Scanning : BarcodeScanUiState
    data class Loading(val barcode: String) : BarcodeScanUiState
    data class ProductFound(val food: FoodItem, val fromCache: Boolean) : BarcodeScanUiState
    data class ProductNotFound(val barcode: String) : BarcodeScanUiState
    data class LookupError(val barcode: String, val message: String) : BarcodeScanUiState
}

class BarcodeScannerViewModel(
    private val barcodeRepository: BarcodeRepository,
    private val foodRepository: FoodRepository,
    private val mealLogRepository: MealLogRepository,
    private val selectedDayStore: SelectedDayStore
) : ViewModel() {

    private val _uiState = MutableStateFlow<BarcodeScanUiState>(BarcodeScanUiState.Scanning)
    val uiState: StateFlow<BarcodeScanUiState> = _uiState.asStateFlow()

    private val _loggedMessage = MutableStateFlow<String?>(null)
    val loggedMessage: StateFlow<String?> = _loggedMessage.asStateFlow()

    private val _isAiConfigured = MutableStateFlow(false)
    val isAiConfigured: StateFlow<Boolean> = _isAiConfigured.asStateFlow()

    private val _isEstimatingWithAi = MutableStateFlow(false)
    val isEstimatingWithAi: StateFlow<Boolean> = _isEstimatingWithAi.asStateFlow()

    val referenceFoods: StateFlow<List<FoodItem>> = foodRepository.observeAllFoods()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            _isAiConfigured.value = barcodeRepository.isAiEstimatorConfigured()
        }
    }

    private var lastDetectedCode: String? = null
    private var lastDetectedAtMs: Long = 0L
    private val idempotencyGuard = ActionIdempotencyGuard()

    fun onBarcodeDetected(rawCode: String) {
        val code = rawCode.trim()
        if (code.isEmpty()) return
        val now = System.currentTimeMillis()
        if (code == lastDetectedCode && now - lastDetectedAtMs < 2500L) return
        if (_uiState.value is BarcodeScanUiState.Loading) return

        lastDetectedCode = code
        lastDetectedAtMs = now
        lookup(code)
    }

    fun lookup(barcode: String) {
        val code = barcode.trim()
        if (code.isEmpty()) return
        _uiState.value = BarcodeScanUiState.Loading(code)
        viewModelScope.launch {
            _uiState.value = when (val result = barcodeRepository.lookupBarcode(code)) {
                is BarcodeLookupResult.Found -> BarcodeScanUiState.ProductFound(result.food, result.fromCache)
                is BarcodeLookupResult.NotFound -> BarcodeScanUiState.ProductNotFound(result.barcode)
                is BarcodeLookupResult.Error -> BarcodeScanUiState.LookupError(result.barcode, result.message)
            }
        }
    }

    fun resumeScanning() {
        lastDetectedCode = null
        _uiState.value = BarcodeScanUiState.Scanning
    }

    fun matchWithBaseFood(scannedFood: FoodItem, referenceFood: FoodItem) {
        viewModelScope.launch {
            val enriched = barcodeRepository.enrichBarcodeWithBaseFood(scannedFood, referenceFood)
            _uiState.value = BarcodeScanUiState.ProductFound(enriched, fromCache = true)
            _loggedMessage.value = "Enriched ${enriched.name} using ${referenceFood.name}"
        }
    }

    fun estimateWithAi(scannedFood: FoodItem) {
        if (_isEstimatingWithAi.value) return
        viewModelScope.launch {
            _isEstimatingWithAi.value = true
            barcodeRepository.enrichBarcodeWithAi(scannedFood).fold(
                onSuccess = { enriched ->
                    _uiState.value = BarcodeScanUiState.ProductFound(enriched, fromCache = false)
                    _loggedMessage.value = "Gemini AI estimated ${enriched.nutrientsPer100.micronutrients.size} micronutrients"
                },
                onFailure = { error ->
                    _loggedMessage.value = GeminiVisionParser.formatApiError(error)
                }
            )
            _isEstimatingWithAi.value = false
        }
    }

    fun logStandardPortion(food: FoodItem, gramsOrMl: Double, mealSlot: MealSlot) {
        if (gramsOrMl <= 0.0) return
        val key = "barcode_log_${food.barcode ?: food.name}_${gramsOrMl.toInt()}_${mealSlot.name}"
        viewModelScope.launch {
            idempotencyGuard.runIdempotent(key, dedupeWindowMs = 1_500L) {
                val scaled = NutritionCalculator.scalePer100(food.nutrientsPer100, gramsOrMl)
                mealLogRepository.logMeal(
                    MealLogEntry(
                        epochDay = selectedDayStore.selectedEpochDay.value,
                        mealSlot = mealSlot,
                        foodName = food.name,
                        foodId = food.id.takeIf { it > 0L },
                        gramsOrMl = gramsOrMl,
                        unit = food.per100Unit,
                        nutrients = scaled
                    )
                )
                _loggedMessage.value = "Logged ${food.name} (${gramsOrMl.toInt()} ${food.per100Unit})"
                resumeScanning()
            }
        }
    }

    fun logCustomMix(
        food: FoodItem,
        totalVolumeMl: Double,
        ratioPercent: Double,
        addedSaltGrams: Double,
        mealSlot: MealSlot
    ) {
        if (totalVolumeMl <= 0.0) return
        val key = "barcode_mix_${food.barcode ?: food.name}_${totalVolumeMl.toInt()}_${mealSlot.name}"
        viewModelScope.launch {
            idempotencyGuard.runIdempotent(key, dedupeWindowMs = 1_500L) {
                val calc = NutritionCalculator.calculateCustomMix(food, totalVolumeMl, ratioPercent, addedSaltGrams)
                mealLogRepository.logMeal(
                    MealLogEntry(
                        epochDay = selectedDayStore.selectedEpochDay.value,
                        mealSlot = mealSlot,
                        foodName = "${food.name} Mix",
                        foodId = food.id.takeIf { it > 0L },
                        gramsOrMl = calc.totalVolumeMl,
                        unit = "ml",
                        mixSummary = calc.summaryLabel,
                        nutrients = calc.nutrients
                    )
                )
                _loggedMessage.value = "Logged ${calc.summaryLabel}"
                resumeScanning()
            }
        }
    }

    fun saveCustomFoodForBarcode(food: FoodItem) {
        viewModelScope.launch {
            val saved = barcodeRepository.cacheCustomBarcodeFood(food)
            _uiState.value = BarcodeScanUiState.ProductFound(saved, fromCache = true)
        }
    }

    fun consumeLoggedMessage() {
        _loggedMessage.value = null
    }

    class Factory(
        private val barcodeRepository: BarcodeRepository,
        private val foodRepository: FoodRepository,
        private val mealLogRepository: MealLogRepository,
        private val selectedDayStore: SelectedDayStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            BarcodeScannerViewModel(
                barcodeRepository,
                foodRepository,
                mealLogRepository,
                selectedDayStore
            ) as T
    }
}
