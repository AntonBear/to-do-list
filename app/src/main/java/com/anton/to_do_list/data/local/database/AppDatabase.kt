package com.anton.to_do_list.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.anton.to_do_list.data.local.entity.TaskEntity
import com.anton.to_do_list.data.local.dao.TaskDao
import com.anton.to_do_list.data.local.entity.OfflineOperationEntity
import com.anton.to_do_list.data.local.dao.OfflineOperationDao

@Database(
    entities = [TaskEntity::class, OfflineOperationEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun offlineOperationDao(): OfflineOperationDao
}
