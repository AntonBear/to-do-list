package com.anton.to_do_list.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val dueDate: Long,
    val isCompleted: Boolean = false,
    val photoBase64: String? = null,
    val dateTimestamp: Long = System.currentTimeMillis(), // Date as Unix timestamp,
    val localUpdatedAt: Long = System.currentTimeMillis(), // Last local update timestamp
    val syncStatus: SyncStatus = SyncStatus.PENDING_CREATE,
)

enum class SyncStatus {
    SYNCED,
    PENDING_CREATE,
    PENDING_UPDATE,
    PENDING_DELETE,
    CONFLICT,
}

class Converters {
    @TypeConverters
    fun fromSyncStatus(status: SyncStatus): String = status.name

    @TypeConverters
    fun toSyncStatus(value: String): SyncStatus = SyncStatus.valueOf(value)

}
