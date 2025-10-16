package com.anton.to_do_list.data.repository

import com.anton.to_do_list.data.local.dao.OfflineOperationDao
import com.anton.to_do_list.data.local.dao.TaskDao
import com.anton.to_do_list.data.local.entity.OfflineOperationEntity
import com.anton.to_do_list.data.local.entity.SyncStatus
import com.anton.to_do_list.data.local.entity.TaskEntity
import com.anton.to_do_list.data.network.TaskApi
import com.anton.to_do_list.data.network.TaskDto
import com.google.gson.Gson
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfflineSyncManager @Inject constructor(
    private val offlineOperationDao: OfflineOperationDao,
    private val taskApi: TaskApi,
    private val gson: Gson,
    private val taskDao: TaskDao
) {
    suspend fun syncIfNetworkAvailable() {
        val operations = offlineOperationDao.getAll()
        for (operation in operations) {
            try {
                val dto = gson.fromJson(operation.data, TaskDto::class.java)
                val response = when (operation.type) {
                    "add" -> taskApi.addTask(dto)
                    "update" -> taskApi.updateTask(dto)
                    else -> null
                }
                if (response != null && response.isSuccessful) {
                    offlineOperationDao.delete(operation)
                    taskDao.update(
                        taskDao.getTaskById(dto.id?.toInt() ?: 0)!!.copy(syncStatus = SyncStatus.SYNCED)
                    )
                }
            } catch (e: Exception) {
                // log error, do nothing (operation remains)
            }
        }
    }
}

