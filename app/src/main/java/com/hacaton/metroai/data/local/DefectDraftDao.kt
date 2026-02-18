package com.hacaton.metroai.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DefectDraftDao {

    @Query("SELECT * FROM defect_drafts ORDER BY createdAt DESC")
    fun getAllDrafts(): Flow<List<DefectDraftEntity>>

    @Query("SELECT * FROM defect_drafts ORDER BY createdAt ASC")
    suspend fun getAllDraftsOnce(): List<DefectDraftEntity>

    @Query("SELECT * FROM defect_drafts WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): DefectDraftEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: DefectDraftEntity)

    @Delete
    suspend fun delete(entity: DefectDraftEntity)

    @Query("DELETE FROM defect_drafts WHERE id = :id")
    suspend fun deleteById(id: String)
}
