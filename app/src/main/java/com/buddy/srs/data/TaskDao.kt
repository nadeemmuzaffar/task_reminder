package com.buddy.srs.data

import androidx.room.*

@Dao
interface TaskDao {
    @Insert
    fun insertTask(task: Task)
    @Delete
    fun deleteTask(task: Task)
    @Update
    fun updateTask(task: Task)
    @Query("SELECT * FROM tasks ORDER BY createdAt DESC")
    fun getAllTasks(): List<Task>
    @Query("SELECT * FROM tasks WHERE id = :taskId")
    fun getTaskById(taskId: Int): Task?

}
