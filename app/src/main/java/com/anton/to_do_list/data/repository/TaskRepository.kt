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

    private fun taskEntityToDto(task: TaskEntity): TaskDto {
        return TaskDto(
            id = task.remoteId,
            name = task.title,
            completed = task.isCompleted,
            photoBase64 = task.photoBase64
        )
    }

    suspend fun syncPendingTasks() {
        val unsynced = taskDao.getPendingTasks()

        for (task in unsynced) {
            try {
                when (task.syncStatus) {
                    SyncStatus.PENDING_CREATE -> {
                        val dto = taskEntityToDto(task)
                        val response = taskApi.addTask(dto)
                        if (response.isSuccessful) {
                            val created = response.body()?.values?.lastOrNull()
                            if (created != null) {
                                val updatedTask = task.copy(
                                    remoteId = created.id,
                                    syncStatus = SyncStatus.SYNCED
                                )
                                taskDao.update(updatedTask)
                            }
                        }
                    }

                    SyncStatus.PENDING_UPDATE -> {
                        val dto = taskEntityToDto(task)
                        val response = taskApi.updateTask(dto)
                        if (response.isSuccessful)
                            taskDao.update(task.copy(syncStatus = SyncStatus.SYNCED))
                    }

                    SyncStatus.PENDING_DELETE -> {
                    }

                    else -> Unit
                }
            } catch (e: Exception) {
                return
            }
        }
    }




    suspend fun getTasks(): List<TaskEntity> {
        return try {
            val response = taskApi.getTasks()
            if (response.isSuccessful) {
                val body = response.body()
                body?.values?.map { dto ->
                    TaskEntity(
                        remoteId = dto.id,
                        title = dto.name,
                        description = "",
                        dueDate = parseDate(dto.date),
                        isCompleted = dto.completed,
                        photoBase64 = dto.photoBase64,
                        syncStatus = SyncStatus.SYNCED,
                    )
                } ?: emptyList()
            } else {
                emptyList()
            }
        }
        catch (e: Exception) {
            emptyList()
        }
    }

    fun getAllTasks() = taskDao.getAll()

    suspend fun getTaskById(taskId: Int): TaskEntity? = taskDao.getTaskById(taskId)

    suspend fun addTask(task: TaskEntity) {
        // 1. Вставляем задачу и получаем присвоенный ID
        val localId = taskDao.insert(task).toInt()
        Log.d("repository", "Inserted localId = $localId")

        // 2. Пробуем отправить на сервер
        try {
            val dto = TaskDto(
                name = task.title,
                completed = task.isCompleted,
                photoBase64 = task.photoBase64
            )

            val response = taskApi.addTask(dto)
            if (response.isSuccessful) {
                val createdTask = response.body()?.values?.lastOrNull()
                if (createdTask != null) {
                    taskDao.updateRemoteId(localId, createdTask.id)
                }
            } else {
                taskDao.update(
                    task.copy(id = localId, syncStatus = SyncStatus.PENDING_CREATE)
                )
            }
        } catch (e: Exception) {
            // оффлайн
            taskDao.update(
                task.copy(id = localId, syncStatus = SyncStatus.PENDING_CREATE)
            )
        }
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

    private fun parseDate(dateStr: String): Long {
        return try {
            val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            format.parse(dateStr)?.time ?: System.currentTimeMillis()
        } catch (_: Exception) {
            System.currentTimeMillis()
        }
    }
}
