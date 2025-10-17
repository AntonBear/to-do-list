package com.anton.to_do_list.data.repository

import android.util.Log
import com.anton.to_do_list.data.local.dao.TaskDao
import com.anton.to_do_list.data.local.entity.TaskEntity
import com.anton.to_do_list.data.local.entity.SyncStatus
import com.anton.to_do_list.data.network.TaskApi
import com.anton.to_do_list.data.network.TaskDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepository @Inject constructor(
    private val taskDao: TaskDao,
    private val taskApi: TaskApi,
) {

    fun getAllTasks() = taskDao.getAll()

    suspend fun getTaskById(taskId: Int): TaskEntity? = taskDao.getTaskById(taskId)

    suspend fun addTask(task: TaskEntity) {
        val localTask = task.copy(syncStatus = SyncStatus.PENDING_CREATE)
        taskDao.insert(localTask)
        syncTask(localTask)
    }

    suspend fun updateTask(task: TaskEntity) {
        val localTask = task.copy(syncStatus = SyncStatus.PENDING_UPDATE)
        taskDao.update(localTask)
        syncTask(localTask)
    }

    suspend fun deleteTask(task: TaskEntity) {
        taskDao.delete(task)
    }

    private suspend fun syncTask(task: TaskEntity) {
        withContext(Dispatchers.IO) {
            try {
                val dto = TaskDto(
                    id = task.remoteId,
                    name = task.title,
                    completed = task.isCompleted,
                    photoBase64 = task.photoBase64
                )

                val response = when (task.syncStatus) {
                    SyncStatus.PENDING_CREATE -> taskApi.addTask(dto)
                    SyncStatus.PENDING_UPDATE -> taskApi.updateTask(dto)
                    else -> null
                }

                if (response != null && response.isSuccessful) {
                    val serverTask = response.body()?.values?.firstOrNull()
                    if (serverTask != null) {
                        val updatedTask = task.copy(
                            remoteId = serverTask.id,
                            syncStatus = SyncStatus.SYNCED,
                            dueDate = parseDate(serverTask.date),
                            photoBase64 = serverTask.photoBase64
                        )
                        taskDao.update(updatedTask)
                        Log.d("TaskRepository", "Task synced: ${updatedTask.title}")
                    }
                } else {
                    Log.d("TaskRepository", "Sync failed for task: ${task.title}")
                }
            } catch (e: Exception) {
                Log.e("TaskRepository", "Exception during syncTask", e)
            }
        }
    }

    suspend fun syncPendingTasks() = withContext(Dispatchers.IO) {
        val pendingTasks: List<TaskEntity> = taskDao.getAllNow().filter { task ->
            task.syncStatus == SyncStatus.PENDING_CREATE || task.syncStatus == SyncStatus.PENDING_UPDATE
        }

        pendingTasks.forEach { task ->
            syncTask(task)
        }
    }

    private fun parseDate(dateStr: String): Long {
        return try {
            val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            format.parse(dateStr)?.time ?: System.currentTimeMillis()
        } catch (_: Exception) {
            System.currentTimeMillis()
        }
    }
}
