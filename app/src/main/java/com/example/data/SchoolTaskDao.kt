package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.model.SchoolTask
import kotlinx.coroutines.flow.Flow

@Dao
interface SchoolTaskDao {
    @Query("SELECT * FROM school_tasks ORDER BY isCompleted ASC, id DESC")
    fun getAllTasks(): Flow<List<SchoolTask>>

    @Query("SELECT * FROM school_tasks WHERE isCompleted = 0 ORDER BY id DESC")
    fun getPendingTasks(): Flow<List<SchoolTask>>

    @Query("SELECT * FROM school_tasks WHERE isCompleted = 0 ORDER BY id DESC")
    suspend fun getPendingTasksSync(): List<SchoolTask>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: SchoolTask): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<SchoolTask>)

    @Update
    suspend fun updateTask(task: SchoolTask)

    @Query("UPDATE school_tasks SET isCompleted = :completed WHERE id = :id")
    suspend fun setTaskCompleted(id: Long, completed: Boolean)

    @Delete
    suspend fun deleteTask(task: SchoolTask)

    @Query("DELETE FROM school_tasks WHERE id = :id")
    suspend fun deleteTaskById(id: Long)

    @Query("DELETE FROM school_tasks")
    suspend fun deleteAllTasks()
}
