package com.example.data

import kotlinx.coroutines.flow.Flow

class LauncherRepository(private val launcherDao: LauncherDao) {
    val allFiles: Flow<List<LauncherFile>> = launcherDao.getAllFiles()
    
    fun getFilesByType(type: LauncherFileType): Flow<List<LauncherFile>> {
        return launcherDao.getFilesByType(type)
    }

    suspend fun insertFile(file: LauncherFile) {
        launcherDao.insertFile(file)
    }

    suspend fun deleteFile(file: LauncherFile) {
        launcherDao.deleteFile(file)
    }

    suspend fun deleteFileById(id: Int) {
        launcherDao.deleteFileById(id)
    }

    suspend fun updateFileEnabledState(id: Int, enabled: Boolean) {
        launcherDao.updateFileEnabledState(id, enabled)
    }
}
