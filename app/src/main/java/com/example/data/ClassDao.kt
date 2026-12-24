package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.model.ClassSession
import kotlinx.coroutines.flow.Flow

@Dao
interface ClassDao {
    @Query("SELECT * FROM class_sessions ORDER BY dayOfWeek ASC, startTime ASC")
    fun getAllClasses(): Flow<List<ClassSession>>

    @Query("SELECT * FROM class_sessions WHERE dayOfWeek = :dayOfWeek ORDER BY startTime ASC")
    fun getClassesForDay(dayOfWeek: Int): Flow<List<ClassSession>>

    @Query("SELECT * FROM class_sessions WHERE dayOfWeek = :dayOfWeek ORDER BY startTime ASC")
    suspend fun getClassesForDaySync(dayOfWeek: Int): List<ClassSession>

    @Query("SELECT * FROM class_sessions WHERE id = :id")
    suspend fun getClassById(id: Long): ClassSession?

    @Query("SELECT COUNT(*) FROM class_sessions WHERE dayOfWeek = :dayOfWeek")
    fun getClassCountForDay(dayOfWeek: Int): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClass(session: ClassSession): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClasses(sessions: List<ClassSession>)

    @Update
    suspend fun updateClass(session: ClassSession)

    @Delete
    suspend fun deleteClass(session: ClassSession)

    @Query("DELETE FROM class_sessions WHERE id = :id")
    suspend fun deleteClassById(id: Long)

    @Query("DELETE FROM class_sessions")
    suspend fun deleteAllClasses()
}
