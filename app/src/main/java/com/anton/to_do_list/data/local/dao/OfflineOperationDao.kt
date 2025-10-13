package com.anton.to_do_list.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Delete
import androidx.room.Query
import com.anton.to_do_list.data.local.entity.OfflineOperationEntity

@Dao
interface OfflineOperationDao {
    @Insert
    suspend fun insert(operation: OfflineOperationEntity)
    @Delete
    suspend fun delete(operation: OfflineOperationEntity)
    @Query("SELECT * FROM offline_operations")
    suspend fun getAll(): List<OfflineOperationEntity>
}
