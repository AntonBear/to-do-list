package com.anton.to_do_list.data.repository

import com.anton.to_do_list.data.local.dao.TaskDao
import com.anton.to_do_list.data.local.dao.OfflineOperationDao
import com.anton.to_do_list.data.local.entity.TaskEntity
import com.anton.to_do_list.data.local.entity.OfflineOperationEntity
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
    private val gson: Gson // provide in DI
) {
    fun getAllTasks(): Flow<List<TaskEntity>> = taskDao.getAll()

    suspend fun addTask(task: TaskEntity) {
        taskDao.insert(task)
        val dto = taskEntityToDto(task)
        try {
            val response = taskApi.addTask(dto)
            if (!response.isSuccessful) {
                saveOfflineOperation("add", dto)
            }
        } catch (e: Exception) {
            saveOfflineOperation("add", dto)
        }
    }
    suspend fun updateTask(task: TaskEntity) {
        taskDao.update(task)
        val dto = taskEntityToDto(task)
        try {
            val response = taskApi.updateTask(dto)
            if (!response.isSuccessful) {
                saveOfflineOperation("update", dto)
            }
        } catch (e: Exception) {
            saveOfflineOperation("update", dto)
        }
    }
    suspend fun deleteTask(task: TaskEntity) = taskDao.delete(task)
    suspend fun getTaskById(taskId: Int): TaskEntity? = taskDao.getTaskById(taskId)

    private suspend fun saveOfflineOperation(type: String, dto: TaskDto) {
        val json = gson.toJson(dto)
        offlineOperationDao.insert(OfflineOperationEntity(type = type, data = json))
    }

    // Пример преобразования TaskEntity -> TaskDto
    private fun taskEntityToDto(task: TaskEntity): TaskDto {
        return TaskDto(
            id = task.id.toString(),
            name = task.title,
            completed = false, // setup your mapping as needed
            photoBase64 = null // or handle mapping
        )
    }
}
