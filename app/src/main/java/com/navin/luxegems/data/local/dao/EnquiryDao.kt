package com.navin.luxegems.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.navin.luxegems.data.local.entity.EnquiryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EnquiryDao {

    @Query("SELECT * FROM enquiries ORDER BY created_at DESC")
    fun getEnquiryHistory(): Flow<List<EnquiryEntity>>

    @Query("SELECT * FROM enquiries WHERE id = :id LIMIT 1")
    suspend fun getEnquiryById(id: String): EnquiryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEnquiry(entity: EnquiryEntity)
}
