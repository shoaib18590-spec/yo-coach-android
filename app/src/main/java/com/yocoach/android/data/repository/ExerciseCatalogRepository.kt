package com.yocoach.android.data.repository

import com.yocoach.android.data.local.dao.ExerciseCatalogDao
import com.yocoach.android.data.local.entity.ExerciseEntity
import kotlinx.coroutines.flow.Flow

class ExerciseCatalogRepository(private val dao: ExerciseCatalogDao) {
    fun observePublished(): Flow<List<ExerciseEntity>> = dao.observePublished()

    fun search(query: String): Flow<List<ExerciseEntity>> =
        dao.searchPublished(query.trim())

    fun byMuscleGroup(muscleGroup: String): Flow<List<ExerciseEntity>> =
        dao.observeByMuscleGroup(muscleGroup)

    fun byEquipment(equipment: String): Flow<List<ExerciseEntity>> =
        dao.observeByEquipment(equipment)

    suspend fun publishReviewedEntries(entries: List<ExerciseEntity>) {
        require(entries.all { it.id.isNotBlank() && it.name.isNotBlank() }) {
            "Every catalogue entry needs a stable ID and name."
        }
        require(entries.all { it.primaryMuscleGroup.isNotBlank() && it.equipment.isNotBlank() }) {
            "Every catalogue entry needs a muscle group and equipment classification."
        }
        require(entries.all { it.isPublished }) {
            "Only reviewed and approved catalogue entries can be published."
        }
        dao.insertAll(entries)
    }

    suspend fun publishedCount(): Int = dao.publishedCount()
}
