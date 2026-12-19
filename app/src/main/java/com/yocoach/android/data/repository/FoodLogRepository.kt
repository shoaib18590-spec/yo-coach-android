package com.yocoach.android.data.repository

import com.yocoach.android.data.local.dao.FoodLogDao
import com.yocoach.android.data.local.entity.FoodLogEntity
import com.yocoach.android.domain.nutrition.FoodLogDraft
import com.yocoach.android.domain.nutrition.FoodLogValidation
import com.yocoach.android.domain.nutrition.FoodLogValidator
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class FoodLogRepository(private val dao: FoodLogDao) {
    fun observeForDate(localDate: String): Flow<List<FoodLogEntity>> =
        dao.observeForDate(localDate)

    fun observeAll(): Flow<List<FoodLogEntity>> = dao.observeAll()

    suspend fun add(draft: FoodLogDraft): Result<String> {
        when (val validation = FoodLogValidator.validate(draft)) {
            FoodLogValidation.Valid -> Unit
            is FoodLogValidation.Invalid -> return Result.failure(IllegalArgumentException(validation.reason))
        }
        val id = UUID.randomUUID().toString()
        dao.upsert(
            FoodLogEntity(
                id = id,
                description = draft.description.trim(),
                loggedAtEpochMillis = draft.loggedAtEpochMillis,
                localDate = draft.localDate,
                energyKcal = draft.energyKcal,
                proteinGrams = draft.proteinGrams,
                carbohydrateGrams = draft.carbohydrateGrams,
                fatGrams = draft.fatGrams,
                mealCategory = draft.mealCategory,
                portionDescription = draft.portionDescription,
                notes = draft.notes,
                source = draft.source,
                photoPath = draft.photoPath
            )
        )
        return Result.success(id)
    }

    suspend fun update(id: String, draft: FoodLogDraft): Result<String> {
        when (val validation = FoodLogValidator.validate(draft)) {
            FoodLogValidation.Valid -> Unit
            is FoodLogValidation.Invalid -> return Result.failure(IllegalArgumentException(validation.reason))
        }
        val updatedRows = dao.update(
            FoodLogEntity(
                id = id,
                description = draft.description.trim(),
                loggedAtEpochMillis = draft.loggedAtEpochMillis,
                localDate = draft.localDate,
                energyKcal = draft.energyKcal,
                proteinGrams = draft.proteinGrams,
                carbohydrateGrams = draft.carbohydrateGrams,
                fatGrams = draft.fatGrams,
                mealCategory = draft.mealCategory,
                portionDescription = draft.portionDescription,
                notes = draft.notes,
                source = draft.source,
                photoPath = draft.photoPath
            )
        )
        if (updatedRows != 1) {
            return Result.failure(NoSuchElementException("This food diary entry no longer exists. Refresh your diary and try again."))
        }
        return Result.success(id)
    }

    suspend fun delete(id: String) = dao.delete(id)
}
