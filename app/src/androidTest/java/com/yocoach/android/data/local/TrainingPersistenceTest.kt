package com.yocoach.android.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yocoach.android.data.local.entity.ProgrammeExerciseEntity
import com.yocoach.android.data.repository.ProgrammeRepository
import com.yocoach.android.data.repository.WorkoutExerciseRepository
import com.yocoach.android.data.repository.WorkoutSessionRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/** Exercises programme editing and independent same-day workout records against real Room. */
@RunWith(AndroidJUnit4::class)
class TrainingPersistenceTest {

    @Test
    fun youthProgrammeAndWorkoutRepositoriesRejectUnapprovedExercises() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, YoCoachDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val catalogueDao = database.exerciseCatalogDao()
            ExerciseCatalogSeeder.seedCatalog(catalogueDao)
            val programmeRepository = ProgrammeRepository(database.programmeDao(), catalogueDao)
            val workoutRepository = WorkoutExerciseRepository(catalogueDao, database.trainingSessionDao())
            val now = System.currentTimeMillis()
            val unsafePrescription = ProgrammeExerciseEntity(
                id = "",
                programmeId = "",
                exerciseId = "chest_machine_press",
                sortOrder = 0,
                dayLabel = "Day 1",
                targetSets = 2,
                minReps = 8,
                maxReps = 12,
                restSeconds = 90
            )

            val emptyYouthProgramme = runCatching {
                programmeRepository.create(
                    name = "Youth empty programme",
                    description = null,
                    origin = "USER_CREATED",
                    trainingLocation = "GYM",
                    goal = "GENERAL_FITNESS",
                    prescriptions = emptyList(),
                    nowEpochMillis = now,
                    under18 = true
                )
            }
            assertTrue("Youth programme creation must remain closed until the allowlist is approved",
                emptyYouthProgramme.isFailure)

            val unapprovedYouthProgramme = runCatching {
                programmeRepository.create(
                    name = "Youth unapproved programme",
                    description = null,
                    origin = "USER_CREATED",
                    trainingLocation = "GYM",
                    goal = "GENERAL_FITNESS",
                    prescriptions = listOf(unsafePrescription),
                    nowEpochMillis = now,
                    under18 = true
                )
            }
            assertTrue("Unapproved catalogue exercises must be rejected by the programme repository",
                unapprovedYouthProgramme.isFailure)

            val adultProgrammeId = programmeRepository.create(
                name = "Adult programme for youth-edit test",
                description = null,
                origin = "USER_CREATED",
                trainingLocation = "GYM",
                goal = "GENERAL_FITNESS",
                prescriptions = listOf(unsafePrescription),
                nowEpochMillis = now
            )
            val youthEdit = runCatching {
                programmeRepository.update(
                    programmeId = adultProgrammeId,
                    name = "Youth edit attempt",
                    description = null,
                    trainingLocation = "GYM",
                    goal = "GENERAL_FITNESS",
                    prescriptions = programmeRepository.getExercises(adultProgrammeId),
                    nowEpochMillis = now + 1L,
                    under18 = true
                )
            }
            assertTrue("Existing adult prescriptions must not bypass the youth allowlist when edited",
                youthEdit.isFailure)

            val sessionId = WorkoutSessionRepository(database.workoutSessionDao()).start(
                programmeId = null,
                programmeName = null,
                sessionName = "Youth direct repository test",
                startedAtEpochMillis = now,
                localDate = LocalDate.now().toString()
            )
            val directWorkoutAdd = runCatching {
                workoutRepository.addExercise(
                    sessionId = sessionId,
                    exerciseId = unsafePrescription.exerciseId,
                    targetSets = 2,
                    minReps = 8,
                    maxReps = 12,
                    restSeconds = 90,
                    under18 = true
                )
            }
            assertTrue("Direct workout repository calls must enforce the youth allowlist",
                directWorkoutAdd.isFailure)
            assertTrue("Rejected youth exercise must not be persisted",
                workoutRepository.observeExercises(sessionId).first().isEmpty())

            val adultExerciseSessionId = workoutRepository.addExercise(
                sessionId = sessionId,
                exerciseId = unsafePrescription.exerciseId,
                targetSets = 1,
                minReps = 8,
                maxReps = 12,
                restSeconds = 90,
                under18 = false
            )
            val adultSet = workoutRepository.observeSets(adultExerciseSessionId).first().single()
            val youthSetLogging = runCatching {
                workoutRepository.recordSet(
                    setId = adultSet.id,
                    completedReps = 8,
                    weightKilograms = null,
                    perceivedEffort = null,
                    completedAtEpochMillis = now + 1_000L,
                    under18 = true,
                    qualifiedSupervisionConfirmed = true
                )
            }
            assertTrue("Youth set logging must reject an existing exercise that is not on the professional allowlist",
                youthSetLogging.isFailure)
            assertTrue("Rejected youth set logging must not save a completed set",
                workoutRepository.observeSets(adultExerciseSessionId).first().single().isCompleted.not())
        } finally {
            database.close()
        }
    }

    @Test
    fun editedProgrammeKeepsStablePrescriptionAndSameDaySessionsRemainIndependent() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, YoCoachDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val catalogueDao = database.exerciseCatalogDao()
            catalogueDao.insertAll(listOf(
                com.yocoach.android.data.local.entity.ExerciseEntity(
                    id = "chest_machine_press",
                    name = "Machine Chest Press",
                    description = "Old catalogue description",
                    primaryMuscleGroup = "CHEST",
                    secondaryMuscleGroupsJson = "[]",
                    equipment = "MACHINE",
                    movementPattern = "HORIZONTAL_PUSH",
                    difficulty = "BEGINNER",
                    isPublished = true
                )
            ))
            ExerciseCatalogSeeder.seedCatalog(catalogueDao)
            ExerciseMediaCatalogSeeder.seed(database.exerciseMediaAssetDao())
            val seededCount = catalogueDao.publishedCount()
            assertEquals("The curated exercise catalogue contains 66 entries", 66, seededCount)
            val allExercises = catalogueDao.searchPublished("").first()
            assertTrue("Every catalogue entry must include written instructions",
                allExercises.all { it.instructions.isNotBlank() })
            assertTrue("Every catalogue entry must define muscle, equipment, movement and difficulty metadata",
                allExercises.all {
                    it.primaryMuscleGroup.isNotBlank() && it.equipment.isNotBlank() &&
                        it.movementPattern.isNotBlank() && it.difficulty.isNotBlank()
                })
            val illustratedExercises = allExercises.filter { it.demonstrationMediaAssetId != null }
            assertTrue("The reviewed catalogue should include illustrated exercises", illustratedExercises.isNotEmpty())
            illustratedExercises.forEach { exercise ->
                val media = database.exerciseMediaAssetDao().getById(exercise.demonstrationMediaAssetId!!)
                assertTrue(
                    "Exercise ${exercise.id} must resolve to approved active media",
                    media?.let { it.isApproved && it.isActive } == true
                )
            }
            val machinePress = requireNotNull(catalogueDao.getPublishedById("chest_machine_press"))
            assertTrue("Machine press should include ordered instructions", machinePress.instructions.lines().size >= 4)
            assertNotEquals("Old catalogue description", machinePress.description)
            assertTrue("Compound press should include secondary muscle targets",
                machinePress.secondaryMuscleGroupsJson.contains("Triceps"))
            assertEquals("media_machine_chest_press", machinePress.demonstrationMediaAssetId)
            val pressMedia = requireNotNull(database.exerciseMediaAssetDao().getById("media_machine_chest_press"))
            assertTrue(pressMedia.isApproved)
            assertEquals("CC0 1.0 Universal", pressMedia.licenseName)
            assertTrue(pressMedia.startAssetPath.endsWith("_start.webp"))
            assertTrue(pressMedia.endAssetPath?.endsWith("_end.webp") == true)
            val approvedMedia = database.exerciseMediaAssetDao().observeApproved().first()
            assertTrue("The approved exercise media catalogue should not be empty", approvedMedia.isNotEmpty())
            approvedMedia.forEach { media ->
                val startFrame = context.assets.open(media.startAssetPath).use {
                    android.graphics.BitmapFactory.decodeStream(it)
                }
                assertTrue("Starting illustration must decode: ${media.assetId}", startFrame != null && startFrame.width > 0)
                media.endAssetPath?.let { path ->
                    val endFrame = context.assets.open(path).use {
                        android.graphics.BitmapFactory.decodeStream(it)
                    }
                    assertTrue("Finishing illustration must decode: ${media.assetId}", endFrame != null && endFrame.width > 0)
                }
            }
            assertEquals("media_leg_press", catalogueDao.getPublishedById("legs_leg_press")?.demonstrationMediaAssetId)
            assertEquals("media_pallof_press", catalogueDao.getPublishedById("core_pallof_press")?.demonstrationMediaAssetId)
            ExerciseCatalogSeeder.seedCatalog(catalogueDao)
            assertEquals("Seeding twice must not duplicate catalogue rows", seededCount, catalogueDao.publishedCount())
            assertEquals("media_machine_chest_press", catalogueDao.getPublishedById("chest_machine_press")?.demonstrationMediaAssetId)
            val exercise = machinePress

            val programmeRepository = ProgrammeRepository(database.programmeDao(), catalogueDao)
            val sessionRepository = WorkoutSessionRepository(database.workoutSessionDao())
            val exerciseRepository = WorkoutExerciseRepository(catalogueDao, database.trainingSessionDao())
            val date = LocalDate.now().toString()
            val start = System.currentTimeMillis()

            // Reject impossible and non-canonical dates before any session reaches Room.
            listOf("2026-02-30", "2026-2-05", "not-a-date").forEach { invalidDate ->
                val rejected = runCatching {
                    sessionRepository.start(
                        programmeId = null,
                        programmeName = null,
                        sessionName = "Invalid date test",
                        startedAtEpochMillis = start,
                        localDate = invalidDate
                    )
                }
                assertTrue("Invalid session date must be rejected: $invalidDate", rejected.isFailure)
            }
            assertTrue("Rejected session dates must not create records", sessionRepository.observeAll().first().isEmpty())
            val oversizedSessionName = runCatching {
                sessionRepository.start(null, null, "S".repeat(101), start, date)
            }
            assertTrue("Workout names beyond 100 characters must be rejected", oversizedSessionName.isFailure)

            val invalidPrescription = ProgrammeExerciseEntity(
                id = "",
                programmeId = "",
                exerciseId = "chest_machine_press",
                sortOrder = 0,
                dayLabel = "Day 1",
                targetSets = 21,
                minReps = 8,
                maxReps = 12,
                restSeconds = 90
            )
            val invalidProgramme = runCatching {
                programmeRepository.create(
                    name = "Invalid prescription",
                    description = null,
                    origin = "USER_CREATED",
                    trainingLocation = "GYM",
                    goal = "MUSCLE_BUILDING",
                    prescriptions = listOf(invalidPrescription),
                    nowEpochMillis = start
                )
            }
            assertTrue("Programme must reject prescriptions beyond workout set limits", invalidProgramme.isFailure)
            assertTrue("Invalid programme must not be persisted", programmeRepository.observeAll().first().isEmpty())

            val oversizedProgrammeName = runCatching {
                programmeRepository.create(
                    name = "P".repeat(81),
                    description = null,
                    origin = "USER_CREATED",
                    trainingLocation = "GYM",
                    goal = "MUSCLE_BUILDING",
                    prescriptions = emptyList(),
                    nowEpochMillis = start
                )
            }
            assertTrue("Programme names beyond 80 characters must be rejected", oversizedProgrammeName.isFailure)

            val oversizedPrescriptionNotes = runCatching {
                programmeRepository.create(
                    name = "Oversized notes",
                    description = null,
                    origin = "USER_CREATED",
                    trainingLocation = "GYM",
                    goal = "MUSCLE_BUILDING",
                    prescriptions = listOf(invalidPrescription.copy(
                        targetSets = 2,
                        notes = "N".repeat(501)
                    )),
                    nowEpochMillis = start
                )
            }
            assertTrue("Prescription notes beyond 500 characters must be rejected", oversizedPrescriptionNotes.isFailure)
            assertTrue("Rejected programme text must not create records", programmeRepository.observeAll().first().isEmpty())

            val programmeId = programmeRepository.create(
                name = "Gym strength",
                description = null,
                origin = "USER_CREATED",
                trainingLocation = "GYM",
                goal = "MUSCLE_BUILDING",
                prescriptions = listOf(
                    ProgrammeExerciseEntity(
                        id = "",
                        programmeId = "",
                        exerciseId = exercise.id,
                        sortOrder = 0,
                        dayLabel = "Day 1",
                        targetSets = 2,
                        minReps = 8,
                        maxReps = 12,
                        restSeconds = 90
                    )
                ),
                nowEpochMillis = start
            )
            val originalPrescription = programmeRepository.getExercises(programmeId).single()
            val invalidHomeProgramme = runCatching {
                programmeRepository.create(
                    name = "Invalid home strength",
                    description = null,
                    origin = "USER_CREATED",
                    trainingLocation = "HOME",
                    goal = "GENERAL_FITNESS",
                    prescriptions = listOf(originalPrescription),
                    nowEpochMillis = start + 400L
                )
            }
            assertTrue("Home programmes must reject exercises that require equipment", invalidHomeProgramme.isFailure)

            val secondProgrammeId = programmeRepository.create(
                name = "Second gym strength",
                description = null,
                origin = "USER_CREATED",
                trainingLocation = "GYM",
                goal = "GENERAL_FITNESS",
                prescriptions = listOf(
                    ProgrammeExerciseEntity(
                        id = "",
                        programmeId = "",
                        exerciseId = exercise.id,
                        sortOrder = 0,
                        dayLabel = "Day 1",
                        targetSets = 2,
                        minReps = 8,
                        maxReps = 12,
                        restSeconds = 90
                    )
                ),
                nowEpochMillis = start + 500L
            )
            assertEquals(2, programmeRepository.observeActive().first().size)
            val secondProgrammePrescription = programmeRepository.getExercises(secondProgrammeId).single()
            assertNotEquals(originalPrescription.id, secondProgrammePrescription.id)

            val firstSessionId = sessionRepository.start(
                programmeId, "Gym strength", "Gym strength", start, date
            )
            val secondSessionId = sessionRepository.start(
                programmeId, "Gym strength", "Gym strength", start + 1_000L, date
            )
            assertNotEquals(firstSessionId, secondSessionId)
            val secondProgrammeSessionId = sessionRepository.start(
                secondProgrammeId, "Second gym strength", "Second gym strength", start + 1_500L, date
            )
            assertNotEquals(firstSessionId, secondProgrammeSessionId)

            val firstExerciseId = exerciseRepository.addProgrammePrescription(firstSessionId, originalPrescription)
            val secondExerciseId = exerciseRepository.addProgrammePrescription(secondSessionId, originalPrescription)
            val secondProgrammeExerciseId = exerciseRepository.addProgrammePrescription(secondProgrammeSessionId, secondProgrammePrescription)
            assertNotEquals(firstExerciseId, secondExerciseId)
            assertNotEquals(firstExerciseId, secondProgrammeExerciseId)
            assertNotEquals(secondExerciseId, secondProgrammeExerciseId)

            val firstSet = database.trainingSessionDao().observeSets(firstExerciseId).first().first()
            val invalidDirectSetSave = runCatching {
                database.trainingSessionDao().saveSetForActiveSession(
                    firstSet.copy(
                        completedReps = 10,
                        weightKilograms = Double.NaN,
                        isCompleted = true,
                        completedAtEpochMillis = start + 2_000L
                    )
                )
            }
            assertTrue("The persistence boundary must reject non-finite workout loads", invalidDirectSetSave.isFailure)
            val movedSetSave = runCatching {
                database.trainingSessionDao().saveSetForActiveSession(
                    firstSet.copy(
                        sessionExerciseId = secondExerciseId,
                        completedReps = 10,
                        weightKilograms = 25.0,
                        isCompleted = true,
                        completedAtEpochMillis = start + 2_000L
                    )
                )
            }
            assertTrue("A saved set cannot be reassigned to another exercise", movedSetSave.isFailure)
            assertEquals(false, database.trainingSessionDao().getSetById(firstSet.id)?.isCompleted)

            val prematureSetResult = runCatching {
                exerciseRepository.recordSet(
                    setId = firstSet.id,
                    completedReps = 10,
                    weightKilograms = 25.0,
                    perceivedEffort = 7,
                    completedAtEpochMillis = start - 1L
                )
            }
            assertTrue("A set cannot predate its workout session", prematureSetResult.isFailure)
            assertEquals(false, database.trainingSessionDao().getSetById(firstSet.id)?.isCompleted)
            exerciseRepository.recordSet(
                setId = firstSet.id,
                completedReps = 10,
                weightKilograms = 25.0,
                perceivedEffort = 7,
                completedAtEpochMillis = start + 2_000L
            )
            val secondSet = database.trainingSessionDao().observeSets(secondExerciseId).first().first()
            exerciseRepository.recordSet(
                setId = secondSet.id,
                completedReps = 11,
                weightKilograms = 27.5,
                perceivedEffort = 8,
                completedAtEpochMillis = start + 2_500L
            )
            val secondProgrammeSet = database.trainingSessionDao().observeSets(secondProgrammeExerciseId).first().first()
            exerciseRepository.recordSet(
                setId = secondProgrammeSet.id,
                completedReps = 9,
                weightKilograms = 20.0,
                perceivedEffort = 7,
                completedAtEpochMillis = start + 2_750L
            )

            assertEquals(
                0,
                database.workoutSessionDao().completeIfInProgress(firstSessionId, start - 1L)
            )
            assertTrue(sessionRepository.finish(firstSessionId, start + 3_000L))
            val secondSessionSetsAfterFirstCompletion =
                database.trainingSessionDao().observeSets(secondExerciseId).first()
            assertTrue(
                "Finishing the first workout must not auto-complete the second workout's remaining set",
                !secondSessionSetsAfterFirstCompletion.single { it.setNumber == 2 }.isCompleted
            )
            assertTrue(sessionRepository.finish(secondSessionId, start + 4_000L))
            assertTrue(sessionRepository.finish(secondProgrammeSessionId, start + 4_500L))
            assertTrue(!sessionRepository.finish(firstSessionId, start + 5_000L))

            database.trainingAdjustmentProposalDao().insert(
                com.yocoach.android.data.local.entity.TrainingAdjustmentProposalEntity(
                    id = "pending-load-change",
                    programmeExerciseId = originalPrescription.id,
                    exerciseNameSnapshot = "Machine Chest Press",
                    currentWeightKilograms = null,
                    proposedWeightKilograms = 27.5,
                    reason = "Recent sessions completed the prescribed rep targets.",
                    status = "PROPOSED",
                    createdAtEpochMillis = start + 5_500L
                )
            )

            val duplicateProposal = runCatching {
                database.trainingAdjustmentProposalDao().insertIfNoPending(
                    com.yocoach.android.data.local.entity.TrainingAdjustmentProposalEntity(
                        id = "duplicate-pending-load-change",
                        programmeExerciseId = originalPrescription.id,
                        exerciseNameSnapshot = "Machine Chest Press",
                        currentWeightKilograms = null,
                        proposedWeightKilograms = 30.0,
                        reason = "A second proposal should be blocked.",
                        status = "PROPOSED",
                        createdAtEpochMillis = start + 5_750L
                    )
                )
            }
            assertTrue("Only one pending load proposal may exist per exercise", duplicateProposal.isFailure)
            val updatedPrescription = originalPrescription.copy(
                targetSets = 3,
                minReps = 6,
                maxReps = 10,
                restSeconds = 120,
                dayLabel = "Day 2"
            )
            programmeRepository.update(
                programmeId = programmeId,
                name = "Gym strength updated",
                description = null,
                trainingLocation = "GYM",
                goal = "MUSCLE_BUILDING",
                prescriptions = listOf(updatedPrescription),
                nowEpochMillis = start + 6_000L
            )
            val savedPrescription = programmeRepository.getExercises(programmeId).single()
            assertEquals(originalPrescription.id, savedPrescription.id)
            assertEquals(3, savedPrescription.targetSets)
            assertEquals(6, savedPrescription.minReps)
            assertEquals(10, savedPrescription.maxReps)
            assertEquals(120, savedPrescription.restSeconds)
            assertEquals("Day 2", savedPrescription.dayLabel)
            assertTrue("Editing an unchanged prescription must preserve its pending coaching proposal",
                database.trainingAdjustmentProposalDao().getById("pending-load-change") != null)

            val sessionsForDate = sessionRepository.observeForDate(date).first()
            assertEquals(3, sessionsForDate.size)
            assertEquals(3, sessionsForDate.map { it.id }.distinct().size)
            assertTrue(sessionsForDate.all { it.status == "COMPLETED" })

            val history = sessionRepository.observeAll().first()
            assertEquals(3, history.size)
            assertEquals(3, history.map { it.id }.distinct().size)
            assertTrue(history.any { it.programmeId == programmeId })
            assertTrue(history.any { it.programmeId == secondProgrammeId })

            val strengthHistory = database.trainingSessionDao().observeStrengthHistory().first()
            assertEquals("Each completed performance must remain a separate history row", 3, strengthHistory.size)
            assertEquals(3, strengthHistory.map { it.sessionId }.distinct().size)
            assertEquals(setOf(firstSessionId, secondSessionId, secondProgrammeSessionId), strengthHistory.map { it.sessionId }.toSet())
            assertTrue(strengthHistory.all { it.exerciseName == "Machine Chest Press" })
            assertTrue(strengthHistory.all { it.completedSets == 1 && it.plannedSets == 2 })
            assertEquals(10, strengthHistory.single { it.sessionId == firstSessionId }.minimumCompletedReps)
            assertEquals(25.0, strengthHistory.single { it.sessionId == firstSessionId }.minimumLoadKilograms!!, 0.001)
            assertEquals(11, strengthHistory.single { it.sessionId == secondSessionId }.maximumCompletedReps)
            assertEquals(27.5, strengthHistory.single { it.sessionId == secondSessionId }.maximumLoadKilograms!!, 0.001)

            val exerciseTrends = database.trainingSessionDao().observeExerciseStrengthTrends().first()
            assertEquals(3, exerciseTrends.size)
            assertEquals(3, exerciseTrends.map { it.sessionId }.distinct().size)
            assertTrue(exerciseTrends.all { it.exerciseId == exercise.id })
            assertEquals(25.0, exerciseTrends.single { it.sessionId == firstSessionId }.maximumLoadKilograms!!, 0.001)
            assertEquals(27.5, exerciseTrends.single { it.sessionId == secondSessionId }.maximumLoadKilograms!!, 0.001)
            assertEquals(20.0, exerciseTrends.single { it.sessionId == secondProgrammeSessionId }.maximumLoadKilograms!!, 0.001)

            assertEquals(9, strengthHistory.single { it.sessionId == secondProgrammeSessionId }.minimumCompletedReps)
            assertEquals(20.0, strengthHistory.single { it.sessionId == secondProgrammeSessionId }.minimumLoadKilograms!!, 0.001)

            val dailyVolume = database.trainingSessionDao().observeDailyWorkoutVolume().first().single()
            assertEquals(date, dailyVolume.localDate)
            assertEquals(732.5, dailyVolume.weightedVolumeKilograms, 0.001)
            assertEquals(3, dailyVolume.completedSets)
            assertEquals(3, dailyVolume.completedSessions)

            val muscleWorkload = database.trainingSessionDao().observeMuscleGroupWorkloadSince(0L).first()
            assertEquals(1, muscleWorkload.size)
            assertEquals("CHEST", muscleWorkload.single().muscleGroup)
            assertEquals(3, muscleWorkload.single().completedSets)

            val historicalSets = database.trainingSessionDao().observeSets(firstExerciseId).first()
            assertEquals(2, historicalSets.size)
            assertTrue(historicalSets.first { it.setNumber == 1 }.isCompleted)
            assertTrue(!historicalSets.first { it.setNumber == 2 }.isCompleted)
            val secondSessionSets = database.trainingSessionDao().observeSets(secondExerciseId).first()
            assertEquals(2, secondSessionSets.size)
            assertTrue(
                "The second session's manually recorded first set must remain completed",
                secondSessionSets.single { it.setNumber == 1 }.isCompleted
            )
            assertTrue(
                "Completing one session must not auto-complete another session's remaining sets",
                !secondSessionSets.single { it.setNumber == 2 }.isCompleted
            )

            val emptySessionId = sessionRepository.start(
                programmeId = null,
                programmeName = null,
                sessionName = "Empty workout",
                startedAtEpochMillis = start + 6_000L,
                localDate = date
            )
            val emptyFinish = runCatching {
                sessionRepository.finish(emptySessionId, start + 7_000L)
            }
            assertTrue("An empty session cannot be marked as a completed workout", emptyFinish.isFailure)
            assertTrue("An empty session can be safely cancelled", sessionRepository.cancel(emptySessionId))
            assertEquals(
                "Empty sessions must not count toward workout achievement milestones",
                3,
                database.trainingSessionDao().completedWorkoutCountWithSets()
            )
        } finally {
            database.close()
        }
    }

    @Test
    fun exerciseMediaRequiresApprovalAndCanBeReplacedOrDeactivated() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, YoCoachDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = database.exerciseMediaAssetDao()
            val draft = com.yocoach.android.data.local.entity.ExerciseMediaAssetEntity(
                assetId = "machine-press-demo",
                startAssetPath = "exercise_media/machine_press_start.webp",
                endAssetPath = "exercise_media/machine_press_end.webp",
                mimeType = "image/webp",
                sourceName = "Example Exercise Media Source",
                sourceUrl = "https://example.org/exercise-demo",
                attributionText = "Creator attribution recorded",
                licenseName = "CC BY 4.0",
                licenseUrl = "https://creativecommons.org/licenses/by/4.0/",
                reviewedAtEpochMillis = 1_000L,
                isApproved = false
            )
            dao.save(draft)
            assertEquals(null, dao.observeApprovedById(draft.assetId).first())

            val reviewed = draft.copy(isApproved = true)
            dao.save(reviewed)
            assertEquals(
                "exercise_media/machine_press_start.webp",
                dao.observeApprovedById(draft.assetId).first()?.startAssetPath
            )
            assertEquals("CC BY 4.0", dao.getById(draft.assetId)?.licenseName)

            val replacement = reviewed.copy(
                startAssetPath = "exercise_media/machine_press_v2_start.webp",
                sourceName = "Replacement source"
            )
            dao.save(replacement)
            assertEquals(
                "exercise_media/machine_press_v2_start.webp",
                dao.observeApprovedById(draft.assetId).first()?.startAssetPath
            )
            assertEquals(1, dao.deactivate(draft.assetId))
            assertEquals(null, dao.observeApprovedById(draft.assetId).first())
            assertEquals("Replacement source", dao.getById(draft.assetId)?.sourceName)
        } finally {
            database.close()
        }
    }

    @Test
    fun progressEntriesRemainIndependentlyStoredAndOrdered() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, YoCoachDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = database.progressDao()
            dao.insertWeight(
                com.yocoach.android.data.local.entity.BodyWeightEntryEntity(
                    id = "weight-old", weightKilograms = 90.0, loggedAtEpochMillis = 1_000L,
                    localDate = "2026-12-01", note = "Morning"
                )
            )
            dao.insertWeight(
                com.yocoach.android.data.local.entity.BodyWeightEntryEntity(
                    id = "weight-new", weightKilograms = 88.5, loggedAtEpochMillis = 2_000L,
                    localDate = "2026-12-02", note = null
                )
            )
            dao.insertMeasurement(
                com.yocoach.android.data.local.entity.BodyMeasurementEntity(
                    id = "waist-1", measurementType = "WAIST", valueCentimetres = 95.0,
                    loggedAtEpochMillis = 1_500L, localDate = "2026-12-01", note = null
                )
            )
            dao.insertMeasurement(
                com.yocoach.android.data.local.entity.BodyMeasurementEntity(
                    id = "chest-1", measurementType = "CHEST", valueCentimetres = 105.0,
                    loggedAtEpochMillis = 2_500L, localDate = "2026-12-02", note = null
                )
            )

            val weights = dao.observeWeights().first()
            assertEquals(listOf("weight-new", "weight-old"), weights.map { it.id })
            assertEquals(88.5, weights.first().weightKilograms, 0.001)
            val measurements = dao.observeMeasurements().first()
            assertEquals(2, measurements.size)
            assertEquals("chest-1", measurements.first().id)
            assertEquals(1, dao.observeMeasurementsOfType("WAIST").first().size)

            dao.deleteWeight("weight-old")
            dao.deleteMeasurement("waist-1")
            assertEquals(listOf("weight-new"), dao.observeWeights().first().map { it.id })
            assertEquals(listOf("chest-1"), dao.observeMeasurements().first().map { it.id })
        } finally {
            database.close()
        }
    }
}
