package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "school_tasks")
data class SchoolTask(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String, // عنوان التكليف (مناوبة فسحة، تصحيح دفاتر، اجتماع قسم...)
    val description: String = "",
    val category: String = "تكليف مدرسي", // مناوبة، تصحيح، اجتماع، نشاط، تكليف إداري
    val dueDate: String = "", // "YYYY-MM-DD" or Arabic formatted date
    val dayOfWeek: Int? = null, // if attached to recurring day
    val priority: String = "MEDIUM", // HIGH, MEDIUM, LOW
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
