package com.anton.to_do_list.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.anton.to_do_list.data.local.entity.TaskEntity
import com.anton.to_do_list.data.local.dao.TaskDao

@Database(
    entities = [TaskEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
}
