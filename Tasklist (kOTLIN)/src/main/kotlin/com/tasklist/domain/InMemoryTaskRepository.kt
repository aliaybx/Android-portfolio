package com.tasklist.domain

import java.util.concurrent.ConcurrentHashMap

class InMemoryTaskRepository : TaskRepository {
    private val store = ConcurrentHashMap<String, Task>()

    override fun findAll(): List<Task> = store.values.toList()

    override fun findById(id: String): Task? = store[id]

    override fun save(task: Task): Task {
        store[task.id] = task
        return task
    }

    override fun update(id: String, task: Task): Task? {
        val existing = store[id] ?: return null
        val updated = task.copy(id = existing.id, createdAt = existing.createdAt)
        store[id] = updated
        return updated
    }

    override fun delete(id: String): Boolean = store.remove(id) != null
}
