package com.tasklist.api

import com.tasklist.domain.Task
import com.tasklist.domain.TaskRepository
import io.javalin.http.Context
import io.javalin.http.HttpStatus
import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
data class CreateTaskRequest(val title: String, val description: String? = null)

@Serializable
data class UpdateTaskRequest(val title: String? = null, val description: String? = null, val completed: Boolean? = null)

class TaskController(private val repo: TaskRepository) {

    fun getAll(ctx: Context) {
        val tasks = repo.findAll()
        ctx.json(tasks)
    }

    fun getById(ctx: Context) {
        val id = ctx.pathParam("id")
        val task = repo.findById(id)
        if (task != null) ctx.json(task) else ctx.status(HttpStatus.NOT_FOUND)
    }

    fun create(ctx: Context) {
        val req = ctx.bodyAsClass(CreateTaskRequest::class.java)
        if (req.title.isBlank()) {
            ctx.status(HttpStatus.BAD_REQUEST).result("title is required")
            return
        }
        val task = Task(title = req.title, description = req.description)
        val created = repo.save(task)
        ctx.status(HttpStatus.CREATED).json(created)
    }

    fun update(ctx: Context) {
        val id = ctx.pathParam("id")
        val req = ctx.bodyAsClass(UpdateTaskRequest::class.java)
        val existing = repo.findById(id) ?: run {
            ctx.status(HttpStatus.NOT_FOUND)
            return
        }
        val updated = existing.copy(
            title = req.title ?: existing.title,
            description = req.description ?: existing.description,
            completed = req.completed ?: existing.completed,
            updatedAt = Instant.now().toString(),
        )
        repo.update(id, updated)
        ctx.json(updated)
    }

    fun delete(ctx: Context) {
        val id = ctx.pathParam("id")
        if (repo.delete(id)) ctx.status(HttpStatus.NO_CONTENT)
        else ctx.status(HttpStatus.NOT_FOUND)
    }
}
