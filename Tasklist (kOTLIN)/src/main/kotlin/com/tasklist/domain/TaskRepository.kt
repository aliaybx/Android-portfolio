package com.tasklist.domain

interface TaskRepository {
    fun findAll(): List<Task>
    fun findById(id: String): Task?
    fun save(task: Task): Task
    fun update(id: String, task: Task): Task?
    fun delete(id: String): Boolean
}
