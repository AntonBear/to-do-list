package com.anton.to_do_list.data.repository

import com.anton.to_do_list.data.local.dao.TaskDao
import com.anton.to_do_list.data.local.dao.OfflineOperationDao
import com.anton.to_do_list.data.local.entity.TaskEntity
import com.anton.to_do_list.data.local.entity.OfflineOperationEntity
import com.anton.to_do_list.data.local.entity.SyncStatus
import com.anton.to_do_list.data.network.TaskApi
import com.anton.to_do_list.data.network.TaskDto
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton
import com.google.gson.Gson

@Singleton
class TaskRepository @Inject constructor(
    private val taskDao: TaskDao,
    private val offlineOperationDao: OfflineOperationDao,
    private val taskApi: TaskApi,
    private val gson: Gson
) {
    fun getAllTasks(): Flow<List<TaskEntity>> = taskDao.getAll()

    suspend fun getTaskById(taskId: Int): TaskEntity? = taskDao.getTaskById(taskId)

    suspend fun addTask(task: TaskEntity) {
        val local = task.copy(syncStatus = SyncStatus.PENDING_CREATE)
        taskDao.insert(local)
        sendOrSave("add", local)
    }

    suspend fun updateTask(task: TaskEntity) {
        val local = task.copy(syncStatus = SyncStatus.PENDING_UPDATE)
        taskDao.update(local)
        sendOrSave("update", local)
    }

    suspend fun deleteTask(task: TaskEntity) = taskDao.delete(task)

    private suspend fun sendOrSave(type: String, task: TaskEntity) {
        val dto = taskEntityToDto(task)
        try {
            val response = when (type) {
                "add" -> taskApi.addTask(dto)
                "update" -> taskApi.updateTask(dto)
                else -> null
            }
            if (response?.isSuccessful != true) saveOfflineOperation(type, dto)
        } catch (_: Exception) {
            saveOfflineOperation(type, dto)
        }
    }

    private suspend fun saveOfflineOperation(type: String, dto: TaskDto) {
        val json = gson.toJson(dto)
        offlineOperationDao.insert(OfflineOperationEntity(type = type, data = json))
    }

    private fun taskEntityToDto(task: TaskEntity): TaskDto = TaskDto(
        id = task.id.toString(),
        name = task.title,
        completed = task.isCompleted,
        photoBase64 = task.photoBase64
    )
}
