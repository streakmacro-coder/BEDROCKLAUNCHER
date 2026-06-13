package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface LauncherDao {
    @Query("SELECT * FROM launcher_files ORDER BY timestamp DESC")
    fun getAllFiles(): Flow<List<LauncherFile>>

    @Query("SELECT * FROM launcher_files WHERE fileType = :type ORDER BY timestamp DESC")
    fun getFilesByType(type: LauncherFileType): Flow<List<LauncherFile>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFile(file: LauncherFile)

    @Delete
    suspend fun deleteFile(file: LauncherFile)

    @Query("DELETE FROM launcher_files WHERE id = :id")
    suspend fun deleteFileById(id: Int)

    @Update
    suspend fun updateFile(file: LauncherFile)

    @Query("UPDATE launcher_files SET isEnabled = :enabled WHERE id = :id")
    suspend fun updateFileEnabledState(id: Int, enabled: Boolean)
}
