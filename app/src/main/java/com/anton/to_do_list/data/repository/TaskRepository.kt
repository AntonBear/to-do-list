package com.anton.to_do_list.data.repository

import com.anton.to_do_list.data.local.dao.TaskDao
import com.anton.to_do_list.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepository @Inject constructor(
    private val dao: TaskDao
) {
    fun getAllTasks(): Flow<List<TaskEntity>> = dao.getAll()
    suspend fun addTask(task: TaskEntity) = dao.insert(task)
    suspend fun updateTask(task: TaskEntity) = dao.update(task)
    suspend fun deleteTask(task: TaskEntity) = dao.delete(task)
    suspend fun getTaskById(taskId: Int): TaskEntity? = dao.getTaskById(taskId)
}
