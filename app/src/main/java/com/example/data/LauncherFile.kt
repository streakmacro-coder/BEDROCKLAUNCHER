package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class LauncherFileType {
    MOD, // For .mcpack and .mcaddon
    DLL  // For .dll and scripts
}

@Entity(tableName = "launcher_files")
data class LauncherFile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fileName: String,
    val filePath: String,
    val fileType: LauncherFileType,
    val isEnabled: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)
