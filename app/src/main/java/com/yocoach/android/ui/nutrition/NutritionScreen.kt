package com.yocoach.android.ui.nutrition

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.yocoach.android.data.local.DatabaseProvider
import com.yocoach.android.data.local.FoodPhotoStorage
import com.yocoach.android.data.local.entity.HydrationEntryEntity
import com.yocoach.android.data.repository.FoodLogRepository
import com.yocoach.android.domain.nutrition.FoodLogDraft
import com.yocoach.android.domain.nutrition.NutritionWeeklySummaryCalculator
import com.yocoach.android.domain.nutrition.NutritionTargets
import com.yocoach.android.domain.nutrition.NutritionProgressCalculator
import com.yocoach.android.domain.daily.DailyNutritionCalculator
import com.yocoach.android.data.settings.ProfilePreferences
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.time.LocalDate
import android.graphics.Bitmap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import java.util.UUID

@Composable
fun NutritionScreen() {
    val context = LocalContext.current
    val database = remember { DatabaseProvider.get(context) }
    val dao = remember { database.foodLogDao() }
    val foodRepository = remember { FoodLogRepository(dao) }
    val hydrationDao = remember { database.hydrationEntryDao() }
    val today = remember { LocalDate.now().toString() }
    val weekStart = remember { LocalDate.now().minusDays(6).toString() }
    val entries by dao.observeForDate(today).collectAsState(initial = emptyList())
    val allFoodEntries by dao.observeAll().collectAsState(initial = emptyList())
    val weeklyEntries by dao.observeBetweenDates(weekStart, today).collectAsState(initial = emptyList())
    val weeklySummary = remember(weeklyEntries) {
        NutritionWeeklySummaryCalculator.calculate(weeklyEntries)
    }
    val nutritionTargets = remember(context) {
        NutritionTargets(
            energyKcal = ProfilePreferences.read(context, "target_calories_kcal").toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 },
            proteinGrams = ProfilePreferences.read(context, "target_protein_grams").toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 },
            carbohydrateGrams = ProfilePreferences.read(context, "target_carbs_grams").toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 },
            fatGrams = ProfilePreferences.read(context, "target_fat_grams").toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }
        )
    }
    val dailyProgress = remember(entries, nutritionTargets) {
        NutritionProgressCalculator.calculate(DailyNutritionCalculator.calculate(entries), nutritionTargets)
    }
    val hydrationEntries by hydrationDao.observeForDate(today).collectAsState(initial = emptyList())
    val waterMillilitres by hydrationDao.observeWaterMillilitres(today).collectAsState(initial = 0)
    val scope = rememberCoroutineScope()

    var description by remember { mutableStateOf("") }
    var portionDescription by remember { mutableStateOf("") }
    var foodNotes by remember { mutableStateOf("") }
    var foodSearch by remember { mutableStateOf("") }
    var selectedPhotoPath by remember { mutableStateOf<String?>(null) }
    var selectedPhoto by remember { mutableStateOf<Bitmap?>(null) }
    var calories by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }
    var drinkVolume by remember { mutableStateOf("250") }
    var drinkType by remember { mutableStateOf("WATER") }
    var hydrationError by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    // Recover from process death by removing old files that no diary entry references.
    LaunchedEffect(dao) {
        val referencedPhotos = dao.observeAll().first().mapNotNull { it.photoPath }.toSet()
        withContext(Dispatchers.IO) {
            FoodPhotoStorage.cleanupOrphans(context, referencedPhotos)
        }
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

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) {
            runCatching { FoodPhotoStorage.save(context, bitmap) }
                .onSuccess { path -> selectedPhotoPath = path; selectedPhoto = bitmap; error = null }
                .onFailure { error = "Couldn't save that photo on this device." }
        }
    }
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            runCatching { FoodPhotoStorage.importFromUri(context, uri) }
                .onSuccess { (path, bitmap) ->
                    selectedPhotoPath = path
                    selectedPhoto = bitmap
                    error = null
                }
                .onFailure { error = "Couldn't import that photo. Try another image." }
        }
    }

    val totalCalories = entries.sumOf { it.energyKcal }
    val totalProtein = entries.sumOf { it.proteinGrams }
    val totalCarbs = entries.sumOf { it.carbohydrateGrams }
    val totalFat = entries.sumOf { it.fatGrams }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Nutrition", style = MaterialTheme.typography.headlineMedium)
        Text("Your food diary", style = MaterialTheme.typography.titleMedium)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("${totalCalories.toInt()} kcal", style = MaterialTheme.typography.headlineSmall)
                Text("Protein ${totalProtein.toInt()} g  ·  Carbs ${totalCarbs.toInt()} g  ·  Fat ${totalFat.toInt()} g",
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${entries.size} entries today", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Text("Daily targets", style = MaterialTheme.typography.titleLarge)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val hasTargets = listOf(
                    dailyProgress.energy.target, dailyProgress.protein.target,
                    dailyProgress.carbohydrate.target, dailyProgress.fat.target
                ).any { it != null }
                if (!hasTargets) {
                    Text("No daily nutrition targets set. You can add optional calorie and macro targets in your profile.")
                } else {
                    dailyProgress.energy.target?.let {
                        Text("Calories: ${dailyProgress.energy.consumed.toInt()} / ${it.toInt()} kcal (${dailyProgress.energy.percentage?.toInt()}%)")
                    }
                    dailyProgress.protein.target?.let {
                        Text("Protein: ${dailyProgress.protein.consumed.toInt()} / ${it.toInt()} g (${dailyProgress.protein.percentage?.toInt()}%)")
                    }
                    dailyProgress.carbohydrate.target?.let {
                        Text("Carbs: ${dailyProgress.carbohydrate.consumed.toInt()} / ${it.toInt()} g (${dailyProgress.carbohydrate.percentage?.toInt()}%)")
                    }
                    dailyProgress.fat.target?.let {
                        Text("Fat: ${dailyProgress.fat.consumed.toInt()} / ${it.toInt()} g (${dailyProgress.fat.percentage?.toInt()}%)")
                    }
                    Text("These are your own targets. Going over is shown as information, not a judgement.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Text("Last 7 days", style = MaterialTheme.typography.titleLarge)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "${weeklySummary.averageEnergyPerDayKcal.toInt()} kcal average per day",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    "${weeklySummary.averageProteinPerDayGrams.toInt()} g protein average per day",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    "${weeklySummary.daysWithEntries} of 7 days logged · ${weeklySummary.entryCount} food entries",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Weekly totals: ${weeklySummary.totalEnergyKcal.toInt()} kcal · " +
                        "${weeklySummary.totalProteinGrams.toInt()} g protein · " +
                        "${weeklySummary.totalCarbohydrateGrams.toInt()} g carbs · " +
                        "${weeklySummary.totalFatGrams.toInt()} g fat",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Days without entries count as zero in the daily average. This is a diary average, not an estimate of unlogged food.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Text("Add food or drink", style = MaterialTheme.typography.titleLarge)
        Text("Log it whenever you like. You don't need to choose a meal category.",
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (allFoodEntries.isNotEmpty()) {
            Text("Find a food you've logged before", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = foodSearch,
                onValueChange = { foodSearch = it },
                label = { Text("Search your food history") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            val previousFoods = allFoodEntries.asReversed()
                .filter { foodSearch.isBlank() || it.description.contains(foodSearch, ignoreCase = true) }
                .distinctBy { it.description.trim().lowercase() }
                .take(6)
            previousFoods.forEach { previous ->
                TextButton(onClick = {
                    description = previous.description
                    portionDescription = previous.portionDescription.orEmpty()
                    foodNotes = previous.notes.orEmpty()
                    calories = previous.energyKcal.toString()
                    protein = previous.proteinGrams.toString()
                    carbs = previous.carbohydrateGrams.toString()
                    fat = previous.fatGrams.toString()
                    selectedPhotoPath = previous.photoPath
                    selectedPhoto = previous.photoPath?.let { FoodPhotoStorage.loadPreview(it) }
                    error = null
                }) {
                    Text("${previous.description} · ${previous.energyKcal.toInt()} kcal")
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = { cameraLauncher.launch(null) }) { Text("Take food photo") }
            TextButton(onClick = { galleryLauncher.launch("image/*") }) { Text("Choose photo") }
            if (selectedPhotoPath != null) {
                TextButton(onClick = { selectedPhotoPath = null; selectedPhoto = null }) { Text("Remove") }
            }
        }
        selectedPhoto?.let { bitmap ->
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Selected food photograph",
                modifier = Modifier.fillMaxWidth().height(180.dp)
            )
            Text("Photo saved privately on this device. AI calorie estimation is being added; enter or check the nutrition values before saving.")
        }
        OutlinedTextField(description, { description = it; error = null }, label = { Text("What did you have?") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(
            value = portionDescription,
            onValueChange = { portionDescription = it.take(120); error = null },
            label = { Text("Portion / serving (optional)") },
            supportingText = { Text("For example: 150 g, one bowl, or half a packet.") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        OutlinedTextField(calories, { calories = it; error = null }, label = { Text("Calories (kcal)") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(protein, { protein = it; error = null }, label = { Text("Protein (g)") }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
            OutlinedTextField(carbs, { carbs = it; error = null }, label = { Text("Carbs (g)") }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
            OutlinedTextField(fat, { fat = it; error = null }, label = { Text("Fat (g)") }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
        }
        OutlinedTextField(
            value = foodNotes,
            onValueChange = { foodNotes = it.take(1000) },
            label = { Text("Notes (optional)") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2
        )
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = {
                val kcalValue = calories.toDoubleOrNull()
                val proteinValue = protein.toDoubleOrNull()
                val carbsValue = carbs.toDoubleOrNull()
                val fatValue = fat.toDoubleOrNull()
                if (description.isBlank()) {
                    error = "Add a food or drink description."
                } else if (kcalValue == null || proteinValue == null || carbsValue == null || fatValue == null) {
                    error = "Enter a valid number for each nutrition value."
                } else if (listOf(kcalValue, proteinValue, carbsValue, fatValue).any { !it.isFinite() || it < 0.0 }) {
                    error = "Nutrition values must be zero or higher."
                } else {
                    scope.launch {
                        val result = foodRepository.add(
                            FoodLogDraft(
                                description = description.trim(),
                                loggedAtEpochMillis = System.currentTimeMillis(),
                                localDate = today,
                                energyKcal = kcalValue,
                                proteinGrams = proteinValue,
                                carbohydrateGrams = carbsValue,
                                fatGrams = fatValue,
                                portionDescription = portionDescription.trim().ifBlank { null },
                                notes = foodNotes.trim().ifBlank { null },
                                photoPath = selectedPhotoPath,
                                source = if (selectedPhotoPath != null) "PHOTO_REVIEWED_MANUAL" else "MANUAL",
                            )
                        )
                        result.onSuccess {
                            description = ""
                            portionDescription = ""
                            foodNotes = ""
                            foodSearch = ""
                            selectedPhotoPath = null
                            selectedPhoto = null
                            calories = ""
                            protein = ""
                            carbs = ""
                            fat = ""
                            error = null
                        }.onFailure {
                            error = it.message ?: "Couldn't save this entry."
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Save entry") }

        Text("Hydration", style = MaterialTheme.typography.titleLarge)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${waterMillilitres} ml water today", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = drinkVolume,
                    onValueChange = { drinkVolume = it.filter(Char::isDigit).take(5); hydrationError = null },
                    label = { Text("Drink volume (ml)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("WATER", "MILK", "JUICE", "OTHER").forEach { type ->
                        FilterChip(
                            selected = drinkType == type,
                            onClick = { drinkType = type },
                            label = { Text(type.lowercase().replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }
                hydrationError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Button(onClick = {
                    val volume = drinkVolume.toIntOrNull()
                    if (volume == null || volume !in 1..5000) {
                        hydrationError = "Enter a drink volume between 1 and 5,000 ml."
                    } else {
                        scope.launch {
                            hydrationDao.upsert(
                                HydrationEntryEntity(
                                    id = UUID.randomUUID().toString(),
                                    loggedAtEpochMillis = System.currentTimeMillis(),
                                    localDate = today,
                                    volumeMillilitres = volume,
                                    drinkType = drinkType
                                )
                            )
                            hydrationError = null
                            drinkVolume = "250"
                        }
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text("Log drink") }
            }
        }
        if (hydrationEntries.isNotEmpty()) {
            hydrationEntries.asReversed().forEach { drink ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${drink.volumeMillilitres} ml · ${drink.drinkType.lowercase().replaceFirstChar { it.uppercase() }}")
                    TextButton(onClick = { scope.launch { hydrationDao.delete(drink.id) } }) { Text("Delete") }
                }
            }
        }

        Text("Today's entries", style = MaterialTheme.typography.titleLarge)
        if (entries.isEmpty()) {
            Text("Nothing logged yet. Your entries will appear here.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            entries.asReversed().forEach { entry ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(entry.description, style = MaterialTheme.typography.titleMedium)
                            entry.photoPath?.let { path ->
                                val image = remember(path) { FoodPhotoStorage.loadPreview(path, 720) }
                                image?.let { Image(bitmap = it.asImageBitmap(), contentDescription = "Food diary photo", modifier = Modifier.fillMaxWidth().height(120.dp)) }
                            }
                            entry.portionDescription?.takeIf { it.isNotBlank() }?.let {
                                Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            entry.notes?.takeIf { it.isNotBlank() }?.let {
                                Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("${entry.proteinGrams.toInt()} g protein · ${entry.carbohydrateGrams.toInt()} g carbs · ${entry.fatGrams.toInt()} g fat",
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Column {
                            Text("${entry.energyKcal.toInt()} kcal")
                            TextButton(onClick = {
                                scope.launch {
                                    dao.delete(entry.id)
                                    entry.photoPath?.let { path ->
                                        if (dao.countByPhotoPath(path) == 0) FoodPhotoStorage.delete(context, path)
                                    }
                                }
                            }) { Text("Delete") }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}
