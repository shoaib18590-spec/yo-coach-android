package com.yocoach.android.ui.nutrition

import androidx.activity.compose.BackHandler
import com.yocoach.android.ui.features.UnsavedWorkExitDialog

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.yocoach.android.data.local.DatabaseProvider
import com.yocoach.android.ui.features.ConfirmDeleteDialog
import com.yocoach.android.data.nutrition.BarcodeFoodProduct
import com.yocoach.android.data.nutrition.OpenFoodFactsRepository
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.yocoach.android.data.local.FoodPhotoStorage
import com.yocoach.android.data.local.FoodCatalogSeeder
import com.yocoach.android.data.local.entity.FoodCatalogEntity
import com.yocoach.android.data.local.entity.HydrationEntryEntity
import com.yocoach.android.data.repository.FoodLogRepository
import com.yocoach.android.domain.routine.RoutineActivityType
import com.yocoach.android.domain.routine.RoutineObservation
import com.yocoach.android.domain.routine.RoutinePatternFeedback
import com.yocoach.android.domain.routine.RoutinePatternRecognizer
import com.yocoach.android.domain.nutrition.AiyFoodClassifier
import com.yocoach.android.domain.nutrition.FoodPhotoPrediction
import com.yocoach.android.domain.nutrition.FoodLogDraft
import com.yocoach.android.domain.nutrition.FoodNutritionCalculator
import com.yocoach.android.domain.nutrition.MealSuggestion
import com.yocoach.android.domain.nutrition.MealSuggestionCatalog
import com.yocoach.android.domain.nutrition.MealPhotoMatchResolver
import com.yocoach.android.domain.nutrition.MealEstimateConfirmationRules
import com.yocoach.android.domain.nutrition.MealEstimateNutritionCalculator
import com.yocoach.android.domain.nutrition.HalalFoodRules
import com.yocoach.android.domain.nutrition.HydrationEntryRules
import com.yocoach.android.domain.nutrition.NutritionWeeklySummaryCalculator
import com.yocoach.android.domain.nutrition.NutritionTargets
import com.yocoach.android.domain.nutrition.NutritionProgressCalculator
import com.yocoach.android.domain.daily.DailyNutritionCalculator
import com.yocoach.android.domain.eligibility.AgeEligibility
import com.yocoach.android.data.settings.ProfilePreferences
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import java.util.UUID

private fun formatNutritionValue(value: Double): String =
    "%.1f".format(java.util.Locale.US, value)

private fun foodLogSourceLabel(source: String): String = when (source) {
    "USDA_FOOD_DATABASE" -> "USDA reference values (editable)"
    "BARCODE_PRODUCT_LOOKUP" -> "Open Food Facts community product record (check package label)"
    "MEAL_SUGGESTION_ESTIMATE" -> "Estimated one-serving recipe values"
    "PHOTO_RECOGNITION_CONFIRMED" -> "Dish name confirmed from photo; nutrition entered separately"
    "PHOTO_REVIEWED_MANUAL" -> "Photo reviewed; nutrition entered manually"
    else -> "Manually entered nutrition values"
}

private object MealSuggestionPhotoCache {
    private val cache = object : LruCache<String, Bitmap>(8 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount / 1024
    }

    fun load(context: android.content.Context, assetName: String): Bitmap? = synchronized(cache) {
        cache.get(assetName) ?: runCatching {
            val options = BitmapFactory.Options().apply { inSampleSize = 2 }
            context.assets.open(assetName).use { BitmapFactory.decodeStream(it, null, options) }
        }.getOrNull()?.also { cache.put(assetName, it) }
    }
}

@Composable
private fun MealSuggestionPhoto(
    assetName: String,
    mealName: String,
    testTag: String,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val bitmapState = remember(assetName) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(assetName) {
        bitmapState.value = withContext(Dispatchers.IO) {
            MealSuggestionPhotoCache.load(context, assetName)
        }
    }
    val bitmap = bitmapState.value
    Box(
        modifier = Modifier.fillMaxWidth().height(150.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = "Tap to show ingredients and details for $mealName" }
            .testTag(testTag),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Text(
                "Food photograph loading or unavailable",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
    Text(
        "Illustrative photo. Tap to reveal ingredients. Your recipe and portion may look different.",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun FoodLogPhotoPreview(path: String) {
    val context = LocalContext.current
    val bitmapState = remember(path) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(path) {
        bitmapState.value = withContext(Dispatchers.IO) {
            FoodPhotoStorage.loadPreview(context, path, 720)
        }
    }
    val bitmap = bitmapState.value
    DisposableEffect(bitmap) {
        val bitmapToRelease = bitmap
        onDispose { bitmapToRelease?.recycle() }
    }
    bitmap?.let {
        Image(
            bitmap = it.asImageBitmap(),
            contentDescription = "Food diary photo",
            modifier = Modifier.fillMaxWidth().height(120.dp)
        )
    }
}

@Composable
fun NutritionScreen(initialFoodName: String? = null, initialQuickAction: String? = null, onExit: () -> Unit = {}, onDirtyStateChanged: (Boolean) -> Unit = {}) {
    val context = LocalContext.current
    val database = remember { DatabaseProvider.get(context) }
    val dao = remember { database.foodLogDao() }
    val foodCatalogDao = remember { database.foodCatalogDao() }
    val foodRepository = remember { FoodLogRepository(dao) }
    val hydrationDao = remember { database.hydrationEntryDao() }
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    var today by remember { mutableStateOf(LocalDate.now().toString()) }
    var summaryRange by rememberSaveable { mutableStateOf("Today") }
    var weekStart by remember { mutableStateOf(LocalDate.now().minusDays(6).toString()) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val currentDate = LocalDate.now()
                today = currentDate.toString()
                weekStart = currentDate.minusDays(6).toString()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val entries by dao.observeForDate(today).collectAsStateWithLifecycle(initialValue = emptyList())
    val allFoodEntriesFlow = if (under18) flowOf(emptyList()) else dao.observeAll()
    val allFoodEntries by allFoodEntriesFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val weeklyEntries by dao.observeBetweenDates(weekStart, today).collectAsStateWithLifecycle(initialValue = emptyList())
    val weeklySummary = remember(weeklyEntries, under18) {
        NutritionWeeklySummaryCalculator.calculate(if (under18) emptyList() else weeklyEntries)
    }
    val nutritionTargets = remember(context, under18) {
        NutritionTargets(
            energyKcal = if (under18) null else ProfilePreferences.read(context, "target_calories_kcal").toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 },
            proteinGrams = if (under18) null else ProfilePreferences.read(context, "target_protein_grams").toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 },
            carbohydrateGrams = if (under18) null else ProfilePreferences.read(context, "target_carbs_grams").toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 },
            fatGrams = if (under18) null else ProfilePreferences.read(context, "target_fat_grams").toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }
        )
    }
    val dailyProgress = remember(entries, nutritionTargets, under18) {
        val totals = DailyNutritionCalculator.calculate(if (under18) emptyList() else entries)
        NutritionProgressCalculator.calculate(totals, nutritionTargets)
    }
    val hydrationEntries by hydrationDao.observeForDate(today).collectAsStateWithLifecycle(initialValue = emptyList())
    val allHydrationEntriesFlow = if (under18) flowOf(emptyList()) else hydrationDao.observeAll()
    val allHydrationEntries by allHydrationEntriesFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val waterMillilitres by hydrationDao.observeWaterMillilitres(today).collectAsStateWithLifecycle(initialValue = 0L)
    val scope = rememberCoroutineScope()
    var routineFeedbackRevision by remember { mutableStateOf(0) }
    val routineObservations = remember(allFoodEntries, allHydrationEntries, under18) {
        if (under18) emptyList() else buildList {
            allFoodEntries.forEach { add(RoutineObservation(RoutineActivityType.FOOD_LOG, it.loggedAtEpochMillis)) }
            allHydrationEntries.forEach { add(RoutineObservation(RoutineActivityType.HYDRATION, it.loggedAtEpochMillis)) }
        }
    }
    val routineCandidates = remember(routineObservations, today) {
        RoutinePatternRecognizer.recognize(routineObservations, LocalDate.parse(today))
    }
    val routineFeedback = remember(routineCandidates, routineFeedbackRevision) {
        routineCandidates.associate { pattern ->
            val saved = ProfilePreferences.read(context, "routine_feedback_${pattern.id}")
            pattern.id to when (saved) {
                "CONFIRMED" -> RoutinePatternFeedback.CONFIRMED
                "DISMISSED" -> RoutinePatternFeedback.DISMISSED
                else -> RoutinePatternFeedback.UNREVIEWED
            }
        }
    }
    val routinePatterns = remember(routineObservations, routineFeedback, today) {
        RoutinePatternRecognizer.recognize(routineObservations, LocalDate.parse(today), feedbackByPatternId = routineFeedback)
    }
    var catalogSearch by rememberSaveable { mutableStateOf("") }
    var selectedMealSuggestion by remember { mutableStateOf<MealSuggestion?>(null) }
    var mealEstimateConfirmed by rememberSaveable { mutableStateOf(false) }
    var mealEstimateServings by rememberSaveable { mutableStateOf("1") }
    var editingFoodEntryId by rememberSaveable { mutableStateOf<String?>(null) }
    var editingFoodEntrySource by rememberSaveable { mutableStateOf<String?>(null) }
    var showAllMealSuggestions by rememberSaveable { mutableStateOf(false) }
    var expandedMealSuggestionId by rememberSaveable { mutableStateOf<String?>(null) }
    val catalogResults by remember(catalogSearch) { foodCatalogDao.searchFoods(catalogSearch.trim()) }
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val halalCompatibleCatalogResults = catalogResults.filter {
        HalalFoodRules.isCatalogueItemCompatible(it.name, it.category, it.sourceDescription)
    }

    var description by rememberSaveable { mutableStateOf("") }
    var portionDescription by rememberSaveable { mutableStateOf("") }
    var mealCategory by rememberSaveable { mutableStateOf("DINNER") }
    var foodNotes by rememberSaveable { mutableStateOf("") }
    var foodSearch by rememberSaveable { mutableStateOf("") }
    var selectedPhotoPath by remember { mutableStateOf<String?>(null) }
    var selectedPhoto by remember { mutableStateOf<Bitmap?>(null) }
    var foodPredictions by remember { mutableStateOf<List<FoodPhotoPrediction>>(emptyList()) }
    var recognizingPhoto by remember { mutableStateOf(false) }
    var recognitionMessage by remember { mutableStateOf<String?>(null) }
    var confirmedPhotoLabel by remember { mutableStateOf<String?>(null) }
    var selectedCatalogFood by remember { mutableStateOf<FoodCatalogEntity?>(null) }
    var foodPortionGrams by rememberSaveable { mutableStateOf("100") }
    var calories by rememberSaveable { mutableStateOf("") }
    var protein by rememberSaveable { mutableStateOf("") }
    var carbs by rememberSaveable { mutableStateOf("") }
    var fat by rememberSaveable { mutableStateOf("") }
    var drinkVolume by rememberSaveable { mutableStateOf("250") }
    var drinkType by rememberSaveable { mutableStateOf("WATER") }
    var hydrationError by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var pendingDeleteEntryId by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingDeleteDrinkId by rememberSaveable { mutableStateOf<String?>(null) }
    var showQuickMealDialog by rememberSaveable { mutableStateOf(false) }
    var showQuickMealExitDialog by rememberSaveable { mutableStateOf(false) }
    var showHydrationExitDialog by rememberSaveable { mutableStateOf(false) }
    var showUnsavedFoodExitDialog by rememberSaveable { mutableStateOf(false) }
    var quickMealName by rememberSaveable { mutableStateOf("") }
    var quickMealPortion by rememberSaveable { mutableStateOf("") }
    var quickMealCalories by rememberSaveable { mutableStateOf("") }
    var quickMealProtein by rememberSaveable { mutableStateOf("") }
    var quickMealCarbs by rememberSaveable { mutableStateOf("") }
    var quickMealFat by rememberSaveable { mutableStateOf("") }
    var quickMealError by rememberSaveable { mutableStateOf<String?>(null) }
    var savingQuickMeal by rememberSaveable { mutableStateOf(false) }
    var showHydrationDialog by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(initialFoodName, initialQuickAction) {
        initialFoodName?.takeIf { it.isNotBlank() }?.let { plannedName ->
            description = plannedName
            foodSearch = plannedName
            catalogSearch = plannedName
            portionDescription = ""
            calories = ""
            protein = ""
            carbs = ""
            fat = ""
            selectedCatalogFood = null
            selectedMealSuggestion = null
            error = null
        }
        when (initialQuickAction) {
            "FOOD" -> { showQuickMealDialog = true; quickMealError = null }
            "WATER" -> { showHydrationDialog = true; hydrationError = null }
        }
    }
    var catalogError by remember { mutableStateOf<String?>(null) }
    var savingFoodEntry by remember { mutableStateOf(false) }
    var savingHydrationEntry by remember { mutableStateOf(false) }
    var barcodeInput by rememberSaveable { mutableStateOf("") }
    var barcodeLookupInProgress by remember { mutableStateOf(false) }
    var barcodeLookupMessage by remember { mutableStateOf<String?>(null) }
    var barcodeCandidate by remember { mutableStateOf<BarcodeFoodProduct?>(null) }
    var selectedBarcodeProduct by remember { mutableStateOf<BarcodeFoodProduct?>(null) }
    val barcodeRepository = remember { OpenFoodFactsRepository() }
    val barcodeScanner = remember(context) {
        GmsBarcodeScanning.getClient(
            context,
            GmsBarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_EAN_13, Barcode.FORMAT_EAN_8, Barcode.FORMAT_UPC_A, Barcode.FORMAT_UPC_E)
                .enableAutoZoom()
                .build()
        )
    }

    fun clearFoodForm() {
        editingFoodEntryId = null
        editingFoodEntrySource = null
        description = ""
        portionDescription = ""
        mealCategory = "DINNER"
        foodNotes = ""
        foodSearch = ""
        selectedPhotoPath = null
        selectedPhoto = null
        foodPredictions = emptyList()
        recognizingPhoto = false
        recognitionMessage = null
        confirmedPhotoLabel = null
        selectedCatalogFood = null
        selectedMealSuggestion = null
        barcodeCandidate = null
        selectedBarcodeProduct = null
        barcodeLookupMessage = null
        barcodeInput = ""
        mealEstimateConfirmed = false
        mealEstimateServings = "1"
        foodPortionGrams = "100"
        catalogSearch = ""
        calories = ""
        protein = ""
        carbs = ""
        fat = ""
        error = null
    }

    fun saveFoodEntry(exitAfterSave: Boolean = false) {
                val kcalValue = if (under18) 0.0 else calories.toDoubleOrNull()
                val proteinValue = if (under18) 0.0 else protein.toDoubleOrNull()
                val carbsValue = if (under18) 0.0 else carbs.toDoubleOrNull()
                val fatValue = if (under18) 0.0 else fat.toDoubleOrNull()
                if (description.isBlank()) {
                    error = "Add a food or drink description."
                } else if (selectedPhotoPath?.let { !File(it).isFile } == true) {
                    error = "The selected photo is no longer available. Remove it or choose another photo."
                } else if (!under18 && (selectedCatalogFood != null || selectedBarcodeProduct != null) && FoodNutritionCalculator.parsePortionGrams(foodPortionGrams) == null) {
                    error = "Enter a portion greater than 0 g and no more than 5,000 g."
                } else if (!under18 && selectedMealSuggestion != null && MealEstimateConfirmationRules.parseServings(mealEstimateServings) == null) {
                    error = "Enter between 0.1 and 10 servings for this recipe estimate."
                } else if (!MealEstimateConfirmationRules.canSave(!under18 && selectedMealSuggestion != null, mealEstimateConfirmed)) {
                    error = "Confirm that the recipe and serving match what you ate before saving this estimate."
                } else if (!under18 && (kcalValue == null || proteinValue == null || carbsValue == null || fatValue == null)) {
                    error = "Enter a valid number for each nutrition value."
                } else if (!under18 && listOf(kcalValue, proteinValue, carbsValue, fatValue).any { it == null || !it.isFinite() || it < 0.0 }) {
                    error = "Nutrition values must be zero or higher."
                } else if (savingFoodEntry) {
                    Unit
                } else {
                    savingFoodEntry = true
                    scope.launch {
                        try {
                            val existingEntry = editingFoodEntryId?.let { id -> entries.firstOrNull { it.id == id } }
                            val draft = FoodLogDraft(
                                description = description.trim(),
                                loggedAtEpochMillis = existingEntry?.loggedAtEpochMillis ?: System.currentTimeMillis(),
                                localDate = existingEntry?.localDate ?: today,
                                energyKcal = kcalValue ?: 0.0,
                                proteinGrams = proteinValue ?: 0.0,
                                carbohydrateGrams = carbsValue ?: 0.0,
                                fatGrams = fatValue ?: 0.0,
                                mealCategory = mealCategory,
                                portionDescription = portionDescription.trim().ifBlank { null },
                                notes = foodNotes.trim().ifBlank { null },
                                photoPath = selectedPhotoPath,
                                mealEstimateConfirmed = mealEstimateConfirmed,
                                source = when {
                                    selectedCatalogFood != null -> "USDA_FOOD_DATABASE"
                                    selectedBarcodeProduct != null -> "BARCODE_PRODUCT_LOOKUP"
                                    selectedMealSuggestion != null -> "MEAL_SUGGESTION_ESTIMATE"
                                    confirmedPhotoLabel != null -> "PHOTO_RECOGNITION_CONFIRMED"
                                    editingFoodEntrySource != null -> editingFoodEntrySource ?: "MANUAL"
                                    selectedPhotoPath != null -> "PHOTO_REVIEWED_MANUAL"
                                    else -> "MANUAL"
                                },
                            )
                            val oldPhotoPath = existingEntry?.photoPath
                            val result = editingFoodEntryId?.let { foodRepository.update(it, draft) }
                                ?: foodRepository.add(draft)
                            result.onSuccess {
                                if (oldPhotoPath != null && oldPhotoPath != selectedPhotoPath &&
                                    dao.countByPhotoPath(oldPhotoPath) == 0
                                ) {
                                    FoodPhotoStorage.delete(context, oldPhotoPath)
                                }
                                clearFoodForm()
                                if (exitAfterSave) onExit()
                            }.onFailure {
                                error = it.message ?: "Couldn't save this entry."
                            }
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (failure: Exception) {
                            error = failure.message ?: "Couldn't save this entry."
                        } finally {
                            savingFoodEntry = false
                        }
                    }
                }

    }

    fun clearQuickMealDraft() {
        quickMealName = ""
        quickMealPortion = ""
        quickMealCalories = ""
        quickMealProtein = ""
        quickMealCarbs = ""
        quickMealFat = ""
        quickMealError = null
    }

    fun saveQuickMeal() {
        if (quickMealName.isBlank()) {
            quickMealError = "Add a meal or food name."
            showQuickMealExitDialog = false
            showQuickMealDialog = true
            return
        }
        val parsedValues = listOf(quickMealCalories, quickMealProtein, quickMealCarbs, quickMealFat)
            .map { raw -> if (raw.isBlank()) 0.0 else raw.toDoubleOrNull() }
        if (parsedValues.any { it == null || !it.isFinite() || it < 0.0 }) {
            quickMealError = "Enter valid non-negative nutrition values, or leave a field blank."
            showQuickMealExitDialog = false
            showQuickMealDialog = true
            return
        }
        if (savingQuickMeal) return
        val values = parsedValues.filterNotNull()
        savingQuickMeal = true
        scope.launch {
            val result = try {
                foodRepository.add(FoodLogDraft(
                    description = quickMealName.trim(),
                    loggedAtEpochMillis = System.currentTimeMillis(),
                    localDate = today,
                    energyKcal = if (under18) 0.0 else values[0],
                    proteinGrams = if (under18) 0.0 else values[1],
                    carbohydrateGrams = if (under18) 0.0 else values[2],
                    fatGrams = if (under18) 0.0 else values[3],
                    mealCategory = mealCategory,
                    portionDescription = quickMealPortion.trim().ifBlank { null },
                    source = "MANUAL"
                ))
            } catch (cancelled: CancellationException) {
                savingQuickMeal = false
                throw cancelled
            } catch (failure: Exception) {
                savingQuickMeal = false
                quickMealError = failure.message ?: "The meal could not be saved."
                showQuickMealExitDialog = false
                showQuickMealDialog = true
                return@launch
            }
            savingQuickMeal = false
            result.onSuccess {
                showQuickMealDialog = false
                showQuickMealExitDialog = false
                clearQuickMealDraft()
            }.onFailure {
                quickMealError = it.message ?: "The meal could not be saved."
                if (showQuickMealExitDialog) {
                    showQuickMealExitDialog = false
                    showQuickMealDialog = true
                }
            }
        }
    }

    fun resetHydrationDraft() {
        drinkVolume = "250"
        drinkType = "WATER"
        hydrationError = null
    }

    fun saveHydrationEntry() {
        val volume = HydrationEntryRules.parseVolumeMillilitres(drinkVolume)
        if (volume == null || HydrationEntryRules.normalizeDrinkType(drinkType) == null) {
            hydrationError = "Enter a drink volume between 1 and 5,000 ml."
            showHydrationExitDialog = false
            showHydrationDialog = true
            return
        }
        if (savingHydrationEntry) return
        savingHydrationEntry = true
        scope.launch {
            try {
                hydrationDao.upsert(HydrationEntryEntity(
                    id = UUID.randomUUID().toString(),
                    loggedAtEpochMillis = System.currentTimeMillis(),
                    localDate = today,
                    volumeMillilitres = volume,
                    drinkType = drinkType
                ))
                resetHydrationDraft()
                showHydrationDialog = false
                showHydrationExitDialog = false
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                hydrationError = "Couldn't save this drink. Please try again."
                showHydrationExitDialog = false
                showHydrationDialog = true
            } finally {
                savingHydrationEntry = false
            }
        }
    }

    fun lookupBarcode(value: String) {
        if (under18) {
            barcodeLookupMessage = "Barcode nutrition lookup is unavailable in under-18 meal-journal mode."
            return
        }
        val normalized = value.filter(Char::isDigit)
        if (!normalized.matches(Regex("\\d{8,14}"))) {
            barcodeLookupMessage = "Enter a valid 8–14 digit barcode."
            return
        }
        barcodeInput = normalized
        barcodeLookupInProgress = true
        barcodeLookupMessage = null
        barcodeCandidate = null
        selectedBarcodeProduct = null
        scope.launch {
            try {
                barcodeCandidate = barcodeRepository.lookup(normalized)
                barcodeLookupMessage = null
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                barcodeLookupMessage = failure.message
                    ?: "Product lookup failed. You can still enter the package values manually."
            } finally {
                barcodeLookupInProgress = false
            }
        }
    }

    LaunchedEffect(foodCatalogDao) {
        try {
            withContext(Dispatchers.IO) { FoodCatalogSeeder.seed(context, foodCatalogDao) }
            catalogError = null
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            catalogError = "The offline food catalogue couldn't load. You can still enter food and nutrition manually."
        }
    }

    // Recover from process death by removing old files that no diary entry references.
    LaunchedEffect(dao) {
        val referencedPhotos = dao.observeAll().first().mapNotNull { it.photoPath }.toSet()
        withContext(Dispatchers.IO) {
            FoodPhotoStorage.cleanupOrphans(context, referencedPhotos)
        }
    }

    // Release decoded previews when a new photo replaces them or the screen leaves.
    DisposableEffect(selectedPhoto) {
        val bitmapToRelease = selectedPhoto
        onDispose { bitmapToRelease?.recycle() }
    }

    // Unsaved selections are reclaimed when replaced, removed, or the screen leaves.
    DisposableEffect(selectedPhotoPath) {
        val pathToCheck = selectedPhotoPath
        onDispose {
            if (pathToCheck != null) {
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    if (dao.countByPhotoPath(pathToCheck) == 0) {
                        FoodPhotoStorage.delete(context, pathToCheck)
                    }
                }
            }
        }
    }


    fun analyseFoodPhoto(path: String) {
        foodPredictions = emptyList()
        recognitionMessage = null
        confirmedPhotoLabel = null
        recognizingPhoto = true
        scope.launch {
            try {
                val predictions = AiyFoodClassifier.classify(context, path)
                if (selectedPhotoPath == path) {
                    foodPredictions = predictions
                    recognitionMessage = if (predictions.isEmpty()) {
                        "No useful dish suggestions were found. You can search or enter the food manually."
                    } else {
                        "These are possible matches, not confirmed facts. Choose the correct dish or keep editing manually."
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                if (selectedPhotoPath == path) {
                    recognitionMessage = "Photo recognition couldn't run. Your photo is still saved, and manual food search is available."
                }
            } finally {
                if (selectedPhotoPath == path) recognizingPhoto = false
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) {
            scope.launch {
                try {
                    val path = withContext(Dispatchers.IO) { FoodPhotoStorage.save(context, bitmap) }
                    editingFoodEntrySource = null
                    selectedBarcodeProduct = null
                    barcodeCandidate = null
                    selectedPhotoPath = path
                    selectedPhoto = bitmap
                    error = null
                    analyseFoodPhoto(path)
                } catch (cancelled: CancellationException) {
                    bitmap.recycle()
                    throw cancelled
                } catch (_: Exception) {
                    bitmap.recycle()
                    error = "Couldn't save that photo on this device."
                }
            }
        }
    }
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val (path, bitmap) = withContext(Dispatchers.IO) {
                        FoodPhotoStorage.importFromUri(context, uri)
                    }
                    editingFoodEntrySource = null
                    selectedBarcodeProduct = null
                    barcodeCandidate = null
                    selectedPhotoPath = path
                    selectedPhoto = bitmap
                    error = null
                    analyseFoodPhoto(path)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    error = "Couldn't import that photo. Try another image."
                }
            }
        }
    }

    val totalCalories = if (under18) 0.0 else entries.sumOf { it.energyKcal }
    val totalProtein = if (under18) 0.0 else entries.sumOf { it.proteinGrams }
    val totalCarbs = if (under18) 0.0 else entries.sumOf { it.carbohydrateGrams }
    val totalFat = if (under18) 0.0 else entries.sumOf { it.fatGrams }

    val hasUnsavedFoodDraft = editingFoodEntryId != null ||
        description.isNotBlank() || portionDescription.isNotBlank() || foodNotes.isNotBlank() ||
        selectedPhotoPath != null || selectedCatalogFood != null || selectedMealSuggestion != null ||
        selectedBarcodeProduct != null || barcodeInput.isNotBlank() ||
        calories.isNotBlank() || protein.isNotBlank() || carbs.isNotBlank() || fat.isNotBlank() || mealCategory != "DINNER"
    val hasUnsavedNutritionChanges = hasUnsavedFoodDraft || showQuickMealDialog ||
        showQuickMealExitDialog || showHydrationDialog || showHydrationExitDialog || showUnsavedFoodExitDialog
    LaunchedEffect(hasUnsavedNutritionChanges) { onDirtyStateChanged(hasUnsavedNutritionChanges) }

    BackHandler(
        enabled = hasUnsavedFoodDraft && !showUnsavedFoodExitDialog &&
            !showQuickMealDialog && !showHydrationDialog && !showQuickMealExitDialog && !showHydrationExitDialog && !savingFoodEntry && !savingHydrationEntry
    ) { showUnsavedFoodExitDialog = true }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Nutrition", style = MaterialTheme.typography.headlineMedium, color = com.yocoach.android.ui.theme.YoCoachCategoryColors.nutrition)
        if (showUnsavedFoodExitDialog) {
            UnsavedWorkExitDialog(
                saving = savingFoodEntry,
                onSave = {
                    showUnsavedFoodExitDialog = false
                    saveFoodEntry(exitAfterSave = true)
                },
                onDiscard = {
                    clearFoodForm()
                    showUnsavedFoodExitDialog = false
                    onExit()
                },
                onCancel = { showUnsavedFoodExitDialog = false }
            )
        }
        Text("Your food diary", style = MaterialTheme.typography.titleMedium)
        Button(onClick = { showQuickMealDialog = true; quickMealError = null }, modifier = Modifier.fillMaxWidth()) { Text("Quick add meal") }
        if (showQuickMealDialog) {
            AlertDialog(
                onDismissRequest = {
                    if (!savingQuickMeal) {
                        val hasDraft = quickMealName.isNotBlank() || quickMealPortion.isNotBlank() ||
                            quickMealCalories.isNotBlank() || quickMealProtein.isNotBlank() ||
                            quickMealCarbs.isNotBlank() || quickMealFat.isNotBlank()
                        if (hasDraft) {
                            showQuickMealDialog = false
                            showQuickMealExitDialog = true
                        } else {
                            showQuickMealDialog = false
                        }
                    }
                },
                title = { Text("Add meal to diary") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(quickMealName, { quickMealName = it.take(160); quickMealError = null }, Modifier.fillMaxWidth(), label = { Text("Meal or food name") }, singleLine = true)
                        OutlinedTextField(quickMealPortion, { quickMealPortion = it.take(120) }, Modifier.fillMaxWidth(), label = { Text("Portion (optional)") }, singleLine = true)
                        if (!under18) {
                            OutlinedTextField(quickMealCalories, { quickMealCalories = it.filter { ch -> ch.isDigit() || ch == '.' } }, Modifier.fillMaxWidth(), label = { Text("Estimated calories (kcal)") }, singleLine = true)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedTextField(quickMealProtein, { quickMealProtein = it.filter { ch -> ch.isDigit() || ch == '.' } }, Modifier.weight(1f), label = { Text("Protein g") }, singleLine = true)
                                OutlinedTextField(quickMealCarbs, { quickMealCarbs = it.filter { ch -> ch.isDigit() || ch == '.' } }, Modifier.weight(1f), label = { Text("Carbs g") }, singleLine = true)
                                OutlinedTextField(quickMealFat, { quickMealFat = it.filter { ch -> ch.isDigit() || ch == '.' } }, Modifier.weight(1f), label = { Text("Fat g") }, singleLine = true)
                            }
                        } else {
                            Text("Under-18 meal-journal mode records the meal name and portion without calorie or macro totals.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        quickMealError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    }
                },
                confirmButton = {
                    Button(enabled = quickMealName.isNotBlank() && !savingQuickMeal, onClick = { saveQuickMeal() }) {
                        Text(if (savingQuickMeal) "Saving…" else "Save meal")
                    }
                },
                dismissButton = {
                    TextButton(enabled = !savingQuickMeal, onClick = {
                        val hasDraft = quickMealName.isNotBlank() || quickMealPortion.isNotBlank() ||
                            quickMealCalories.isNotBlank() || quickMealProtein.isNotBlank() ||
                            quickMealCarbs.isNotBlank() || quickMealFat.isNotBlank()
                        if (hasDraft) {
                            showQuickMealDialog = false
                            showQuickMealExitDialog = true
                        } else {
                            showQuickMealDialog = false
                        }
                    }) { Text("Cancel") }
                }
            )
        }
        if (showQuickMealExitDialog) {
            UnsavedWorkExitDialog(
                saving = savingQuickMeal,
                onSave = { saveQuickMeal() },
                onDiscard = {
                    clearQuickMealDraft()
                    showQuickMealExitDialog = false
                },
                onCancel = {
                    showQuickMealExitDialog = false
                    showQuickMealDialog = true
                }
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Today", "Week").forEach { range ->
                FilterChip(
                    selected = summaryRange == range,
                    onClick = { summaryRange = range },
                    label = { Text(range) }
                )
            }
        }
        if (summaryRange == "Today") {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (under18) {
                        Text("${entries.size} food entries today", style = MaterialTheme.typography.headlineSmall)
                        Text("This diary is in meal-journal mode. Calorie and macro totals are not collected or displayed for under-18 accounts.")
                    } else {
                        Text("${formatNutritionValue(totalCalories)} kcal", style = MaterialTheme.typography.headlineSmall)
                        Text("Protein ${formatNutritionValue(totalProtein)} g  ·  Carbs ${formatNutritionValue(totalCarbs)} g  ·  Fat ${formatNutritionValue(totalFat)} g",
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${entries.size} entries today", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Text("Daily targets", style = MaterialTheme.typography.titleLarge)
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val hasTargets = listOf(
                        dailyProgress.energy.target, dailyProgress.protein.target,
                        dailyProgress.carbohydrate.target, dailyProgress.fat.target
                    ).any { it != null }
                    if (under18) {
                        Text("Personal calorie and macro targets are not shown for users under 18. Focus on regular meals, variety and enjoyable activity. For individual nutrition advice, speak with a parent or guardian and a qualified health professional.")
                    } else if (!hasTargets) {
                        Text("No daily nutrition targets set. You can add optional calorie and macro targets in your profile.")
                    } else {
                        dailyProgress.energy.target?.let {
                            Text("Calories: ${formatNutritionValue(dailyProgress.energy.consumed)} / ${it.toInt()} kcal (${dailyProgress.energy.percentage?.toInt()}%)")
                        }
                        dailyProgress.protein.target?.let {
                            Text("Protein: ${formatNutritionValue(dailyProgress.protein.consumed)} / ${it.toInt()} g (${dailyProgress.protein.percentage?.toInt()}%)")
                        }
                        dailyProgress.carbohydrate.target?.let {
                            Text("Carbs: ${formatNutritionValue(dailyProgress.carbohydrate.consumed)} / ${it.toInt()} g (${dailyProgress.carbohydrate.percentage?.toInt()}%)")
                        }
                        dailyProgress.fat.target?.let {
                            Text("Fat: ${formatNutritionValue(dailyProgress.fat.consumed)} / ${it.toInt()} g (${dailyProgress.fat.percentage?.toInt()}%)")
                        }
                        Text("These are your own targets. Going over is shown as information, not a judgement.",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            Text("Last 7 days", style = MaterialTheme.typography.titleLarge)
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (under18) {
                        Text("${weeklySummary.daysWithEntries} of 7 days logged · ${weeklySummary.entryCount} food entries",
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("This summary tracks meal-journal consistency only, not calories or macros.")
                    } else {
                        Text(
                            "${formatNutritionValue(weeklySummary.averageEnergyPerDayKcal)} kcal average per day",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            "${formatNutritionValue(weeklySummary.averageProteinPerDayGrams)} g protein average per day",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            "${weeklySummary.daysWithEntries} of 7 days logged · ${weeklySummary.entryCount} food entries",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Weekly totals: ${formatNutritionValue(weeklySummary.totalEnergyKcal)} kcal · " +
                                "${formatNutritionValue(weeklySummary.totalProteinGrams)} g protein · " +
                                "${formatNutritionValue(weeklySummary.totalCarbohydrateGrams)} g carbs · " +
                                "${formatNutritionValue(weeklySummary.totalFatGrams)} g fat",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Days without entries count as zero in the daily average. This is a diary average, not an estimate of unlogged food.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (routinePatterns.isNotEmpty()) {
            Text("Your nutrition routines", style = MaterialTheme.typography.titleLarge)
            routinePatterns.forEach { pattern ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(pattern.summary(), style = MaterialTheme.typography.titleMedium)
                        Text("Seen ${pattern.occurrenceCount} times across ${pattern.distinctWeeks} separate weeks in the last four weeks. This is a pattern, not a target or rule.",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        when (pattern.feedback) {
                            RoutinePatternFeedback.CONFIRMED -> Text("You confirmed this routine.", color = MaterialTheme.colorScheme.primary)
                            RoutinePatternFeedback.DISMISSED -> Text("You marked this as not a routine.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            RoutinePatternFeedback.UNREVIEWED -> Text("Emerging pattern. Yo! Coach will not treat it as a fixed commitment.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = {
                                ProfilePreferences.save(context, mapOf("routine_feedback_${pattern.id}" to "CONFIRMED"), emptyMap())
                                routineFeedbackRevision++
                            }) { Text("That's right") }
                            TextButton(onClick = {
                                ProfilePreferences.save(context, mapOf("routine_feedback_${pattern.id}" to "DISMISSED"), emptyMap())
                                routineFeedbackRevision++
                            }) { Text("Not a routine") }
                            if (pattern.feedback != RoutinePatternFeedback.UNREVIEWED) {
                                TextButton(onClick = {
                                    ProfilePreferences.save(context, mapOf("routine_feedback_${pattern.id}" to ""), emptyMap())
                                    routineFeedbackRevision++
                                }) { Text("Undo") }
                            }
                        }
                    }
                }
            }
        }

        Text("Meal ideas", style = MaterialTheme.typography.titleLarge)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Keeping kebab night in the plan", style = MaterialTheme.typography.titleSmall)
                Text("Choose grilled chicken or lean meat, add plenty of salad, go lighter on creamy sauce, and consider a wholemeal wrap. You can still enjoy the kebab; these are optional swaps, not rules.", style = MaterialTheme.typography.bodySmall)
            }
        }
        Text(if (under18) "Meal ideas are here for inspiration. Nutrition estimates are hidden in meal-journal mode. Use halal-certified meat and check sauces, stocks, seasonings and cheese rennet." else "Quick halal-friendly ideas with estimated nutrition. Use halal-certified meat and check sauces, stocks, seasonings and cheese rennet. Adjust the portion and values to match how you cook.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        MealSuggestionCatalog.meals.take(if (showAllMealSuggestions) MealSuggestionCatalog.meals.size else 4).forEach { meal ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    meal.photoAssetName?.let { asset ->
                        MealSuggestionPhoto(
                            assetName = asset,
                            mealName = meal.name,
                            testTag = "nutrition-meal-photo-${meal.id}",
                            onClick = {
                                expandedMealSuggestionId =
                                    if (expandedMealSuggestionId == meal.id) null else meal.id
                            }
                        )
                    }
                    Text(meal.name, style = MaterialTheme.typography.titleMedium)
                    Text(meal.description, style = MaterialTheme.typography.bodySmall)
                    if (!under18) {
                        Text("${meal.energyKcal.toInt()} kcal · ${meal.proteinGrams.toInt()} g protein · ${meal.carbohydrateGrams.toInt()} g carbs · ${meal.fatGrams.toInt()} g fat",
                            style = MaterialTheme.typography.bodySmall)
                    }
                    Text("${meal.preparationMinutes} min · ${meal.portionDescription}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (expandedMealSuggestionId == meal.id) {
                        Text(
                            "Ingredients: ${meal.ingredients.joinToString()}",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.testTag("nutrition-meal-ingredients-${meal.id}")
                        )
                    } else {
                        Text(
                            "Tap the photo to see ingredients.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(onClick = {
                        editingFoodEntryId = null
                        editingFoodEntrySource = null
                        selectedMealSuggestion = if (under18) null else meal
                        selectedBarcodeProduct = null
                        barcodeCandidate = null
                        mealEstimateConfirmed = false
                        mealEstimateServings = "1"
                        selectedCatalogFood = null
                        confirmedPhotoLabel = null
                        description = meal.name
                        portionDescription = meal.portionDescription
                        foodPortionGrams = "100"
                        calories = meal.energyKcal.toInt().toString()
                        protein = meal.proteinGrams.toInt().toString()
                        carbs = meal.carbohydrateGrams.toInt().toString()
                        fat = meal.fatGrams.toInt().toString()
                        foodNotes = if (under18) "Meal idea selected. Adjust ingredients and portion to match what you ate." else "Generic one-serving recipe estimate, scaled by the servings count above. Adjust to match the recipe and portion you ate."
                        error = null
                    }, modifier = Modifier.testTag("nutrition-use-meal-${meal.id}")) { Text("Use this meal") }
                }
            }
        }
        TextButton(onClick = { showAllMealSuggestions = !showAllMealSuggestions }) {
            Text(if (showAllMealSuggestions) "Show fewer ideas" else "Show all 30 meal ideas")
        }

        Text("Add food or drink", style = MaterialTheme.typography.titleLarge)
        Text("Log it whenever you like. You don't need to choose a meal category.",
            color = MaterialTheme.colorScheme.onSurfaceVariant)

        Text("Scan a packaged product", style = MaterialTheme.typography.titleMedium)
        Text(
            "Scan a product barcode or enter it manually. Product details come from Open Food Facts community records, not a guaranteed verified label. Always compare the result with the package.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(
            value = barcodeInput,
            onValueChange = {
                barcodeInput = it.filter(Char::isDigit).take(14)
                barcodeLookupMessage = null
                barcodeCandidate = null
                selectedBarcodeProduct = null
            },
            label = { Text("EAN / UPC barcode") },
            modifier = Modifier.fillMaxWidth().testTag("nutrition-barcode-input"),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                enabled = !under18 && !barcodeLookupInProgress,
                onClick = {
                    barcodeCandidate = null
                    selectedBarcodeProduct = null
                    barcodeLookupMessage = null
                    barcodeScanner.startScan()
                        .addOnSuccessListener { result ->
                            result.rawValue?.let { lookupBarcode(it) }
                                ?: run { barcodeLookupMessage = "The scanner did not return a barcode. Try again or enter it manually." }
                        }
                        .addOnCanceledListener { }
                        .addOnFailureListener {
                            barcodeLookupMessage = "Barcode scanning is unavailable on this device right now. Enter the barcode manually."
                        }
                }
            ) { Text("Scan barcode") }
            Button(
                enabled = !under18 && !barcodeLookupInProgress && barcodeInput.isNotBlank(),
                onClick = { lookupBarcode(barcodeInput) },
                modifier = Modifier.weight(1f).testTag("nutrition-barcode-lookup")
            ) { Text(if (barcodeLookupInProgress) "Looking up…" else "Look up product") }
        }
        barcodeLookupMessage?.let {
            Text(it, color = if (barcodeCandidate == null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
        }
        barcodeCandidate?.let { product ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(product.name, style = MaterialTheme.typography.titleMedium)
                    product.brand?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                    product.packageQuantity?.let { Text("Pack: $it", style = MaterialTheme.typography.bodySmall) }
                    Text("Barcode: ${product.barcode}", style = MaterialTheme.typography.bodySmall)
                    Text(
                        "Per 100 g: ${formatNutritionValue(product.energyKcalPer100g)} kcal · " +
                            "${formatNutritionValue(product.proteinGramsPer100g)} g protein · " +
                            "${formatNutritionValue(product.carbohydrateGramsPer100g)} g carbs · " +
                            "${formatNutritionValue(product.fatGramsPer100g)} g fat",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "Community-sourced record. Check every value against the product label. Values remain editable and are not halal certification.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            selectedBarcodeProduct = product
                            selectedCatalogFood = null
                            selectedMealSuggestion = null
                            editingFoodEntrySource = null
                            description = product.name
                            foodPortionGrams = "100"
                            portionDescription = "100 g"
                            calories = formatNutritionValue(product.energyKcalPer100g)
                            protein = formatNutritionValue(product.proteinGramsPer100g)
                            carbs = formatNutritionValue(product.carbohydrateGramsPer100g)
                            fat = formatNutritionValue(product.fatGramsPer100g)
                            foodNotes = "Barcode ${product.barcode}. Open Food Facts community product record. Compare with the package label; values can be corrected."
                            error = null
                        },
                        modifier = Modifier.fillMaxWidth().testTag("nutrition-barcode-use-product")
                    ) { Text("Use product record and review values") }
                }
            }
        }

        Text("Search food database", style = MaterialTheme.typography.titleMedium)
        catalogError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        OutlinedTextField(
            value = catalogSearch,
            onValueChange = { catalogSearch = it },
            label = { Text("Search halal-friendly reference foods") },
            supportingText = { Text("Pork, alcohol and obvious non-halal ingredients are filtered. Meat entries are generic nutrition references, not halal certification.") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        if (catalogSearch.trim().length >= 2 && catalogResults.isNotEmpty() && halalCompatibleCatalogResults.isEmpty()) {
            Text("No halal-friendly catalogue matches this search. You can still enter your own verified food details.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (catalogSearch.trim().length >= 2) {
            halalCompatibleCatalogResults.take(8).forEach { food ->
                TextButton(
                    onClick = {
                        editingFoodEntryId = null
                        editingFoodEntrySource = null
                        selectedCatalogFood = food
                        selectedBarcodeProduct = null
                        barcodeCandidate = null
                        selectedMealSuggestion = null
                        mealEstimateConfirmed = false
                        confirmedPhotoLabel = null
                        description = food.name
                        val grams = food.defaultPortionGrams ?: 100.0
                        foodPortionGrams = if (grams % 1.0 == 0.0) grams.toInt().toString() else "%.1f".format(java.util.Locale.US, grams)
                        portionDescription = food.defaultPortionLabel ?: "${grams} g"
                        val scaled = FoodNutritionCalculator.scale(food, grams)
                        calories = "%.1f".format(java.util.Locale.US, scaled.energyKcal)
                        protein = "%.1f".format(java.util.Locale.US, scaled.proteinGrams)
                        carbs = "%.1f".format(java.util.Locale.US, scaled.carbohydrateGrams)
                        fat = "%.1f".format(java.util.Locale.US, scaled.fatGrams)
                        foodNotes = ""
                        error = null
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.fillMaxWidth()) {
                        Text(food.name, style = MaterialTheme.typography.bodyLarge)
                        if (!under18) {
                            Text(
                                "${food.energyKcalPer100g.toInt()} kcal · ${food.proteinGramsPer100g.toInt()} g protein per 100 g",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            if (catalogResults.isEmpty()) {
                Text("No matching reference foods. You can still enter a food manually.")
            }
        }
        Text(
            "Reference values are generic USDA FoodData Central data. Brand labels, recipes and cooking methods can differ, so check and edit the values.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (!under18 && (selectedCatalogFood != null || selectedBarcodeProduct != null)) {
            OutlinedTextField(
                value = foodPortionGrams,
                onValueChange = { value ->
                    foodPortionGrams = value.take(8)
                    val grams = FoodNutritionCalculator.parsePortionGrams(foodPortionGrams)
                    if (grams != null) {
                        selectedCatalogFood?.let { selected ->
                            val scaled = FoodNutritionCalculator.scale(selected, grams)
                            calories = "%.1f".format(java.util.Locale.US, scaled.energyKcal)
                            protein = "%.1f".format(java.util.Locale.US, scaled.proteinGrams)
                            carbs = "%.1f".format(java.util.Locale.US, scaled.carbohydrateGrams)
                            fat = "%.1f".format(java.util.Locale.US, scaled.fatGrams)
                        }
                        selectedBarcodeProduct?.let { product ->
                            val factor = grams / 100.0
                            calories = formatNutritionValue(product.energyKcalPer100g * factor)
                            protein = formatNutritionValue(product.proteinGramsPer100g * factor)
                            carbs = formatNutritionValue(product.carbohydrateGramsPer100g * factor)
                            fat = formatNutritionValue(product.fatGramsPer100g * factor)
                        }
                        portionDescription = "${grams} g"
                    }
                    error = null
                },
                label = { Text("Amount (g)") },
                supportingText = {
                    Text(
                        if (FoodNutritionCalculator.parsePortionGrams(foodPortionGrams) == null) {
                            "Enter a valid amount greater than 0 g and no more than 5,000 g."
                        } else {
                            "Nutrition values recalculate from the selected per-100 g product record."
                        }
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
        }
        if (!under18 && allFoodEntries.isNotEmpty()) {
            Text("Find a food you've logged before", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = foodSearch,
                onValueChange = { foodSearch = it },
                label = { Text("Search your food history") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            val previousFoods = allFoodEntries
                .filter { foodSearch.isBlank() || it.description.contains(foodSearch, ignoreCase = true) }
                .distinctBy { it.description.trim().lowercase() }
                .take(6)
            previousFoods.forEach { previous ->
                TextButton(onClick = {
                    editingFoodEntryId = null
                    selectedCatalogFood = null
                    selectedBarcodeProduct = null
                    barcodeCandidate = null
                    selectedMealSuggestion = null
                    description = previous.description
                    portionDescription = previous.portionDescription.orEmpty()
                    foodNotes = previous.notes.orEmpty()
                    calories = previous.energyKcal.toString()
                    protein = previous.proteinGrams.toString()
                    carbs = previous.carbohydrateGrams.toString()
                    fat = previous.fatGrams.toString()
                    editingFoodEntrySource = previous.source
                    selectedPhotoPath = previous.photoPath
                    selectedPhoto = null
                    previous.photoPath?.let { path ->
                        scope.launch {
                            val preview = withContext(Dispatchers.IO) { FoodPhotoStorage.loadPreview(context, path) }
                            if (selectedPhotoPath == path) selectedPhoto = preview else preview?.recycle()
                        }
                    }
                    foodPredictions = emptyList()
                    recognizingPhoto = false
                    recognitionMessage = null
                    confirmedPhotoLabel = null
                    error = null
                }) {
                    Text(if (under18) previous.description else "${previous.description} · ${previous.energyKcal.toInt()} kcal")
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = { cameraLauncher.launch(null) }) { Text("Take food photo") }
            TextButton(onClick = { galleryLauncher.launch("image/*") }) { Text("Choose photo") }
            if (selectedPhotoPath != null) {
                TextButton(onClick = {
                    selectedPhotoPath = null
                    selectedPhoto = null
                    foodPredictions = emptyList()
                    recognizingPhoto = false
                    recognitionMessage = null
                    confirmedPhotoLabel = null
                    if (editingFoodEntrySource == "PHOTO_REVIEWED_MANUAL" || editingFoodEntrySource == "PHOTO_RECOGNITION_CONFIRMED") {
                        editingFoodEntrySource = "MANUAL"
                    }
                }) { Text("Remove") }
            }
        }
        selectedPhoto?.let { bitmap ->
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Selected food photograph",
                modifier = Modifier.fillMaxWidth().height(180.dp)
            )
            Text("Photo saved privately on this device. Dish suggestions run on your device and may be less reliable for regional dishes or mixed meals. They do not identify ingredients, allergens, portions or nutrition.")
            if (recognizingPhoto) {
                Text("Checking possible dish matches on this device…", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            recognitionMessage?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (foodPredictions.isNotEmpty()) {
                Text("Possible dish matches", style = MaterialTheme.typography.titleMedium)
                Text("These are ranked dish suggestions, not confidence percentages. Confirm the food before logging it.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                foodPredictions.forEach { prediction ->
                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        TextButton(onClick = {
                            editingFoodEntryId = null
                            editingFoodEntrySource = null
                            confirmedPhotoLabel = prediction.label
                            description = prediction.label
                            catalogSearch = prediction.label
                            selectedCatalogFood = null
                            selectedBarcodeProduct = null
                            barcodeCandidate = null
                            selectedMealSuggestion = null
                            portionDescription = ""
                            foodPortionGrams = "100"
                            calories = ""
                            protein = ""
                            carbs = ""
                            fat = ""
                            foodNotes = "Dish name suggested by the on-device photo classifier and confirmed by you. The photo model does not estimate portion or nutrition. Search the food catalogue or enter verified values before saving."
                        }, modifier = Modifier.fillMaxWidth()) {
                            Text(prediction.label)
                        }
                        val mealMatch = MealPhotoMatchResolver.resolve(prediction.label)
                        if (mealMatch != null && !under18) {
                            TextButton(onClick = {
                                editingFoodEntryId = null
                                editingFoodEntrySource = null
                                confirmedPhotoLabel = prediction.label
                                selectedBarcodeProduct = null
                                barcodeCandidate = null
                                selectedMealSuggestion = mealMatch
                                mealEstimateConfirmed = false
                                mealEstimateServings = "1"
                                selectedCatalogFood = null
                                description = mealMatch.name
                                portionDescription = mealMatch.portionDescription
                                foodPortionGrams = "100"
                                calories = mealMatch.energyKcal.toInt().toString()
                                protein = mealMatch.proteinGrams.toInt().toString()
                                carbs = mealMatch.carbohydrateGrams.toInt().toString()
                                fat = mealMatch.fatGrams.toInt().toString()
                                foodNotes = "Photo-suggested dish matched to a generic one-serving recipe estimate, scaled by the servings count above. Confirm the recipe and portion; all values are editable."
                            }) { Text("Use one-serving recipe estimate") }
                        } else if (mealMatch != null && under18) {
                            Text(
                                "Recipe nutrition estimates are unavailable in under-18 meal-journal mode. You can still log the dish name.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Text(
                                "No exact meal estimate matches this label. Search the food catalogue or enter the nutrition values yourself; no similar recipe will be substituted.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            TextButton(onClick = { analyseFoodPhoto(selectedPhotoPath!!) }, enabled = !recognizingPhoto) {
                Text(if (foodPredictions.isEmpty()) "Analyse photo again" else "Run recognition again")
            }
        }
        OutlinedTextField(
            value = description,
            onValueChange = { value ->
                if (value != description) {
                    // A changed food name invalidates any previous food's macros, portion and photo.
                    portionDescription = ""
                    calories = ""
                    protein = ""
                    carbs = ""
                    fat = ""
                    foodNotes = ""
                    selectedPhotoPath = null
                    selectedPhoto = null
                    foodPredictions = emptyList()
                    recognizingPhoto = false
                    recognitionMessage = null
                    confirmedPhotoLabel = null
                    selectedCatalogFood = null
                    selectedBarcodeProduct = null
                    selectedMealSuggestion = null
                    mealEstimateServings = "1"
                    mealEstimateConfirmed = false
                    if (editingFoodEntryId != null || editingFoodEntrySource != null) editingFoodEntrySource = "MANUAL"
                }
                description = value
                error = null
            },
            label = { Text("What did you have?") },
            modifier = Modifier.fillMaxWidth().testTag("nutrition-food-description"),
            singleLine = true
        )
        Text("Meal category", style = MaterialTheme.typography.labelLarge)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("BREAKFAST" to "Breakfast", "LUNCH" to "Lunch", "DINNER" to "Dinner", "SNACK" to "Snack").forEach { (value, label) ->
                FilterChip(selected = mealCategory == value, onClick = { mealCategory = value }, label = { Text(label) })
            }
        }
        OutlinedTextField(
            value = portionDescription,
            onValueChange = { portionDescription = it.take(120); if (selectedMealSuggestion != null) mealEstimateConfirmed = false; error = null },
            label = { Text("Portion / serving (optional)") },
            supportingText = {
                Text(
                    when {
                        under18 -> "For example: one bowl, one wrap, or half a packet."
                        selectedCatalogFood != null -> "The gram amount above controls the nutrition calculation."
                        else -> "For example: 150 g, one bowl, or half a packet."
                    }
                )
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = selectedCatalogFood == null || under18
        )
        if (selectedMealSuggestion != null && !under18) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Estimated one-serving recipe", style = MaterialTheme.typography.titleSmall)
                    Text("These are generic recipe estimates, not verified food-database values. Set how many servings you ate, then check the recipe and portion before saving.", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = mealEstimateServings,
                        onValueChange = { input ->
                            mealEstimateServings = input.take(5)
                            mealEstimateConfirmed = false
                            val servings = MealEstimateConfirmationRules.parseServings(mealEstimateServings)
                            val meal = selectedMealSuggestion
                            if (servings != null && meal != null) {
                                val scaled = MealEstimateNutritionCalculator.scale(meal, servings)
                                calories = formatNutritionValue(scaled.energyKcal)
                                protein = formatNutritionValue(scaled.proteinGrams)
                                carbs = formatNutritionValue(scaled.carbohydrateGrams)
                                fat = formatNutritionValue(scaled.fatGrams)
                                val servingLabel = if (servings % 1.0 == 0.0) {
                                    servings.toInt().toString()
                                } else {
                                    formatNutritionValue(servings)
                                }
                                portionDescription = if (servings == 1.0) {
                                    meal.portionDescription
                                } else {
                                    "${meal.portionDescription} × ${servingLabel} servings"
                                }
                            }
                        },
                        label = { Text("Servings eaten") },
                        supportingText = {
                            Text(
                                if (MealEstimateConfirmationRules.parseServings(mealEstimateServings) == null) {
                                    "Enter between 0.1 and 10 servings."
                                } else {
                                    "Nutrition values scale from the one-serving recipe estimate."
                                }
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Checkbox(checked = mealEstimateConfirmed, onCheckedChange = { mealEstimateConfirmed = it }, modifier = Modifier.testTag("nutrition-meal-estimate-confirm"))
                        Text("I've checked the recipe and portion against what I ate.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        if (!under18) {
            OutlinedTextField(calories, { calories = it; error = null }, label = { Text("Calories (kcal)") }, modifier = Modifier.fillMaxWidth().testTag("nutrition-calories"), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(protein, { protein = it; error = null }, label = { Text("Protein (g)") }, modifier = Modifier.weight(1f).testTag("nutrition-protein"), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(carbs, { carbs = it; error = null }, label = { Text("Carbs (g)") }, modifier = Modifier.weight(1f).testTag("nutrition-carbs"), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(fat, { fat = it; error = null }, label = { Text("Fat (g)") }, modifier = Modifier.weight(1f).testTag("nutrition-fat"), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
            }
        }
        OutlinedTextField(
            value = foodNotes,
            onValueChange = { foodNotes = it.take(1000) },
            label = { Text("Notes (optional)") },
            modifier = Modifier.fillMaxWidth().testTag("nutrition-notes"),
            minLines = 2
        )
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = { saveFoodEntry() },
            enabled = !savingFoodEntry,
            modifier = Modifier.fillMaxWidth().testTag("nutrition-save-entry")
        ) { Text(if (savingFoodEntry) "Saving…" else if (editingFoodEntryId == null) "Save entry" else "Update entry") }
        if (editingFoodEntryId != null) {
            TextButton(onClick = { clearFoodForm() }) { Text("Cancel editing") }
        }

        Text("Hydration", style = MaterialTheme.typography.titleLarge)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${waterMillilitres} ml water today", style = MaterialTheme.typography.titleMedium)
                Text(
                    if (under18) "Drink volume is tracked separately. You can add other drinks to your meal journal by name if you wish."
                    else "Drink volume is tracked separately from calories. Log milk, juice and other caloric drinks in your food diary too if you want their nutrition included.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(onClick = { showHydrationDialog = true }, modifier = Modifier.fillMaxWidth()) { Text("Log a drink") }
            }
        }
        if (showHydrationDialog) {
            AlertDialog(
                onDismissRequest = {
                    if (!savingHydrationEntry) {
                        if (drinkVolume != "250" || drinkType != "WATER") {
                            showHydrationDialog = false
                            showHydrationExitDialog = true
                        } else {
                            showHydrationDialog = false
                        }
                    }
                },
                title = { Text("Add water or drink") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = drinkVolume,
                            onValueChange = { drinkVolume = it.filter(Char::isDigit).take(5); hydrationError = null },
                            label = { Text("Drink volume (ml)") },
                            modifier = Modifier.fillMaxWidth().testTag("nutrition-hydration-volume"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("WATER", "MILK", "JUICE", "OTHER").forEach { type ->
                                FilterChip(selected = drinkType == type, onClick = { drinkType = type }, label = { Text(type.lowercase().replaceFirstChar { it.uppercase() }) })
                            }
                        }
                        hydrationError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    }
                },
                confirmButton = {
                    Button(enabled = !savingHydrationEntry, onClick = { saveHydrationEntry() }) {
                        Text(if (savingHydrationEntry) "Saving…" else "Save drink")
                    }
                },
                dismissButton = {
                    TextButton(enabled = !savingHydrationEntry, onClick = {
                        if (drinkVolume != "250" || drinkType != "WATER") {
                            showHydrationDialog = false
                            showHydrationExitDialog = true
                        } else {
                            showHydrationDialog = false
                        }
                    }) { Text("Cancel") }
                }
            )
        }
        if (showHydrationExitDialog) {
            UnsavedWorkExitDialog(
                saving = savingHydrationEntry,
                onSave = { saveHydrationEntry() },
                onDiscard = {
                    resetHydrationDraft()
                    showHydrationExitDialog = false
                },
                onCancel = {
                    showHydrationExitDialog = false
                    showHydrationDialog = true
                }
            )
        }
        if (hydrationEntries.isNotEmpty()) {
            hydrationEntries.asReversed().forEach { drink ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${drink.volumeMillilitres} ml · ${drink.drinkType.lowercase().replaceFirstChar { it.uppercase() }}")
                    TextButton(onClick = { pendingDeleteDrinkId = drink.id }, modifier = Modifier.testTag("nutrition-delete-drink-${drink.id}")) { Text("Delete") }
                }
            }
        }

        Text("Today's entries", style = MaterialTheme.typography.titleLarge)
        if (entries.isEmpty()) {
            Text("Nothing logged yet. Your entries will appear here.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            entries.asReversed().forEach { entry ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(entry.description, style = MaterialTheme.typography.titleMedium)
                            entry.mealCategory?.let { category ->
                                Text(category.lowercase().replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            entry.photoPath?.let { path -> FoodLogPhotoPreview(path) }
                            entry.portionDescription?.takeIf { it.isNotBlank() }?.let {
                                Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(foodLogSourceLabel(entry.source), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            entry.notes?.takeIf { it.isNotBlank() }?.let {
                                Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (!under18) {
                                Text("${formatNutritionValue(entry.proteinGrams)} g protein · ${formatNutritionValue(entry.carbohydrateGrams)} g carbs · ${formatNutritionValue(entry.fatGrams)} g fat",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Column {
                            if (!under18) Text("${formatNutritionValue(entry.energyKcal)} kcal")
                            TextButton(onClick = {
                                editingFoodEntryId = entry.id
                                editingFoodEntrySource = entry.source
                                selectedCatalogFood = null
                                selectedBarcodeProduct = null
                                barcodeCandidate = null
                                selectedMealSuggestion = null
                                mealEstimateConfirmed = entry.source == "MEAL_SUGGESTION_ESTIMATE"
                                description = entry.description
                                mealCategory = entry.mealCategory ?: "DINNER"
                                portionDescription = entry.portionDescription.orEmpty()
                                foodNotes = entry.notes.orEmpty()
                                calories = entry.energyKcal.toString()
                                protein = entry.proteinGrams.toString()
                                carbs = entry.carbohydrateGrams.toString()
                                fat = entry.fatGrams.toString()
                                selectedPhotoPath = entry.photoPath
                                selectedPhoto = null
                                entry.photoPath?.let { path ->
                                    scope.launch {
                                        val preview = withContext(Dispatchers.IO) { FoodPhotoStorage.loadPreview(context, path) }
                                        if (selectedPhotoPath == path) selectedPhoto = preview else preview?.recycle()
                                    }
                                }
                                foodPredictions = emptyList()
                                recognizingPhoto = false
                                recognitionMessage = null
                                confirmedPhotoLabel = null
                                error = null
                            }, modifier = Modifier.testTag("nutrition-edit-${entry.id}")) { Text("Edit") }
                            TextButton(onClick = { pendingDeleteEntryId = entry.id }, modifier = Modifier.testTag("nutrition-delete-${entry.id}")) { Text("Delete") }
                        }
                    }
                }
            }
        }
        pendingDeleteEntryId?.let { id ->
            val selectedEntry = entries.firstOrNull { it.id == id }
            if (selectedEntry != null) {
                ConfirmDeleteDialog(
                    itemName = selectedEntry.description,
                    onCancel = { pendingDeleteEntryId = null },
                    onDelete = {
                        scope.launch {
                            val result = runCatching {
                                val wasEditingThisEntry = editingFoodEntryId == selectedEntry.id
                                dao.delete(selectedEntry.id)
                                if (wasEditingThisEntry) clearFoodForm()
                                selectedEntry.photoPath?.let { path ->
                                    if (dao.countByPhotoPath(path) == 0 && selectedPhotoPath != path) {
                                        FoodPhotoStorage.delete(context, path)
                                    }
                                }
                            }
                            error = result.exceptionOrNull()?.message
                            pendingDeleteEntryId = null
                        }
                    }
                )
            } else pendingDeleteEntryId = null
        }
        pendingDeleteDrinkId?.let { id ->
            val selectedDrink = hydrationEntries.firstOrNull { it.id == id }
            if (selectedDrink != null) {
                ConfirmDeleteDialog(
                    itemName = "hydration entry",
                    onCancel = { pendingDeleteDrinkId = null },
                    onDelete = {
                        scope.launch {
                            val result = runCatching { hydrationDao.delete(id) }
                            hydrationError = result.exceptionOrNull()?.message
                            pendingDeleteDrinkId = null
                        }
                    }
                )
            } else pendingDeleteDrinkId = null
        }
        Spacer(Modifier.height(12.dp))
    }
}
