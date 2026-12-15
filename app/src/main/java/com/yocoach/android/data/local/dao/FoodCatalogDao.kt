package com.yocoach.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Transaction
import com.yocoach.android.data.local.entity.FoodCatalogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodCatalogDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(foods: List<FoodCatalogEntity>)

    @Update
    suspend fun updateAll(foods: List<FoodCatalogEntity>)

    @Transaction
    suspend fun refresh(foods: List<FoodCatalogEntity>) {
        insertAll(foods)
        updateAll(foods)
    }

    @Query("""
        SELECT * FROM food_catalog
        WHERE :query = '' OR name LIKE '%' || :query || '%' OR sourceDescription LIKE '%' || :query || '%'
        ORDER BY name COLLATE NOCASE ASC
        LIMIT 30
    """)
    fun searchFoods(query: String): Flow<List<FoodCatalogEntity>>

    @Query("SELECT COUNT(*) FROM food_catalog")
    suspend fun count(): Int

    @Query("SELECT * FROM food_catalog WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): FoodCatalogEntity?
}
