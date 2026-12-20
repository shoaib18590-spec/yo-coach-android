package com.yocoach.android.ui.features

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yocoach.android.data.local.DatabaseProvider
import com.yocoach.android.data.repository.ProgrammeRepository
import com.yocoach.android.data.settings.ProfilePreferences
import com.yocoach.android.domain.eligibility.AgeEligibility
import com.yocoach.android.domain.training.YouthExerciseSafetyPolicy
import com.yocoach.android.ui.training.ExerciseMediaPreview

@Composable
internal fun ProgrammeDetailsScreen(
    programmeId: String,
    onBackToTrain: () -> Unit,
    onStartProgramme: (String, String?) -> Unit = { _, _ -> },
    onOpenExercise: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val database = DatabaseProvider.get(context)
    val repository = remember(database) { ProgrammeRepository(database.programmeDao(), database.exerciseCatalogDao()) }
    val programmes by repository.observeAll().collectAsStateWithLifecycle(initialValue = null)
    val prescriptions by repository.observeExercises(programmeId).collectAsStateWithLifecycle(initialValue = null)
    val catalogue by database.exerciseCatalogDao().observePublished().collectAsStateWithLifecycle(initialValue = null)
    val programme = programmes?.firstOrNull { it.id == programmeId }
    val exercisesById = catalogue.orEmpty().associateBy { it.id }
    val under18 = AgeEligibility.isUnder18(ProfilePreferences.read(context, "age"))
    val approvedYouthExerciseIds = YouthExerciseSafetyPolicy.filterApproved(catalogue.orEmpty()).map { it.id }.toSet()
    val youthProgrammeApproved = !under18 || (
        prescriptions != null && prescriptions.orEmpty().all { it.exerciseId in approvedYouthExerciseIds }
    )

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Programme details", style = MaterialTheme.typography.headlineSmall)
        if (programmes == null) {
            Text("Loading programme…", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else if (programme == null) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Programme unavailable", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "This programme may have been deleted or is no longer available on this device.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(programme.name, style = MaterialTheme.typography.titleLarge)
                    Text(
                        "${programme.goal.replace('_', ' ')} · ${programme.trainingLocation.lowercase()} · " +
                            when {
                                programme.completedAtEpochMillis != null -> "Completed"
                                programme.isActive -> "Active"
                                else -> "Available"
                            },
                        color = MaterialTheme.colorScheme.primary
                    )
                    programme.description?.takeIf { it.isNotBlank() }?.let { Text(it) }
                    Text(
                        if (programme.origin == "AI_GENERATED") "Created with AI assistance. You remain in control of every programme change."
                        else "Created by you and stored on this device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (prescriptions == null) {
                Text("Loading saved exercises…", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else if (prescriptions.isNullOrEmpty()) {
                Text(
                    "No exercises have been added to this programme yet. Return to Train to edit it.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                prescriptions.orEmpty().sortedBy { it.sortOrder }
                    .groupBy { it.dayLabel }
                    .forEach { (day, exercises) ->
                        Text(day, style = MaterialTheme.typography.titleMedium)
                        exercises.forEach { exercise ->
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { onOpenExercise(exercise.exerciseId) },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                            ) {
                                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                                    val catalogueExercise = exercisesById[exercise.exerciseId]
                                    val exerciseName = catalogueExercise?.name ?: "Saved exercise"
                                    ExerciseMediaPreview(
                                        exerciseName = exerciseName,
                                        assetId = catalogueExercise?.demonstrationMediaAssetId,
                                        compact = true
                                    )
                                    Text(exerciseName, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${exercise.targetSets} sets · ${exercise.minReps}–${exercise.maxReps} reps · ${exercise.restSeconds}s rest",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (!under18) {
                                        exercise.targetWeightKilograms?.let { kilograms ->
                                            val display = ProfilePreferences.displayWeight(context, kilograms)
                                            Text(
                                                "Starting load: ${"%.1f".format(display)} ${ProfilePreferences.weightLabel(context)}",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }
                                    exercise.notes?.takeIf { it.isNotBlank() }?.let {
                                        Text(it, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Text(
                                        "View exercise guide",
                                        color = MaterialTheme.colorScheme.primary,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
            }
        }
        Spacer(Modifier.height(4.dp))
        if (programme != null && programme.completedAtEpochMillis == null && !prescriptions.isNullOrEmpty()) {
            if (youthProgrammeApproved) {
                Button(
                    onClick = {
                        val firstDay = prescriptions.orEmpty().sortedBy { it.sortOrder }.firstOrNull()?.dayLabel
                        onStartProgramme(programmeId, firstDay)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Start this programme") }
            } else {
                FeatureCard(
                    "Youth exercise safeguards",
                    "This programme contains exercises that have not been professionally approved for under-18 use. It cannot be started in youth mode."
                )
            }
        }
        Button(onClick = onBackToTrain, modifier = Modifier.fillMaxWidth()) {
            Text("Return to Train")
        }
        OutlinedButton(onClick = onBackToTrain, modifier = Modifier.fillMaxWidth()) {
            Text("Edit or start this programme in Train")
        }
    }
}
