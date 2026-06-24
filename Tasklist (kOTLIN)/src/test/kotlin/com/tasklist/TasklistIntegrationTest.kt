package com.tasklist

import com.tasklist.api.KotlinxJsonMapper
import com.tasklist.api.TaskController
import com.tasklist.domain.InMemoryTaskRepository
import com.tasklist.domain.Task
import io.javalin.Javalin
import io.javalin.testtools.JavalinTest
import kotlinx.serialization.json.Json
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class TasklistIntegrationTest {

    private val json = Json { ignoreUnknownKeys = true }

    private fun createApp(): Javalin {
        val repo = InMemoryTaskRepository()
        val controller = TaskController(repo)
        return Javalin.create { config ->
            config.jsonMapper(KotlinxJsonMapper())
            config.routes.get("/api/tasks", controller::getAll)
            config.routes.post("/api/tasks", controller::create)
            config.routes.get("/api/tasks/{id}", controller::getById)
            config.routes.put("/api/tasks/{id}", controller::update)
            config.routes.delete("/api/tasks/{id}", controller::delete)
        }
    }

    @Test
    fun `GET api tasks returns empty list`() = JavalinTest.test(createApp()) { app, http ->
        val response = http.get("/api/tasks")
        assertEquals(200, response.code)
        val body = response.body?.string() ?: ""
        assertTrue(body.contains("[]") || body == "[]")
    }

    @Test
    fun `POST api tasks creates task and returns 201`() = JavalinTest.test(createApp()) { app, http ->
        val response = http.post("/api/tasks", """{"title":"Buy milk","description":"2%"}""")
        assertEquals(201, response.code)
        val body = response.body?.string() ?: ""
        val task = json.decodeFromString<Task>(body)
        assertEquals("Buy milk", task.title)
        assertEquals("2%", task.description)
        assertNotNull(task.id)
    }

    @Test
    fun `POST api tasks with blank title returns 400`() = JavalinTest.test(createApp()) { app, http ->
        val response = http.post("/api/tasks", """{"title":"  "}""")
        assertEquals(400, response.code)
    }

    @Test
    fun `GET api tasks by id returns task`() = JavalinTest.test(createApp()) { app, http ->
        val created = http.post("/api/tasks", """{"title":"Find me"}""")
        val task = json.decodeFromString<Task>(created.body?.string() ?: "")

        val response = http.get("/api/tasks/${task.id}")
        assertEquals(200, response.code)
        val found = json.decodeFromString<Task>(response.body?.string() ?: "")
        assertEquals(task.id, found.id)
    }

    @Test
    fun `GET api tasks by missing id returns 404`() = JavalinTest.test(createApp()) { app, http ->
        val response = http.get("/api/tasks/nonexistent")
        assertEquals(404, response.code)
    }

    @Test
    fun `PUT api tasks updates task`() = JavalinTest.test(createApp()) { app, http ->
        val created = http.post("/api/tasks", """{"title":"Before"}""")
        val task = json.decodeFromString<Task>(created.body?.string() ?: "")

        val response = http.put("/api/tasks/${task.id}", """{"title":"After","completed":true}""")
        assertEquals(200, response.code)
        val updated = json.decodeFromString<Task>(response.body?.string() ?: "")
        assertEquals("After", updated.title)
        assertEquals(true, updated.completed)
    }

    @Test
    fun `PUT api tasks missing id returns 404`() = JavalinTest.test(createApp()) { app, http ->
        val response = http.put("/api/tasks/nonexistent", """{"title":"Nope"}""")
        assertEquals(404, response.code)
    }

    @Test
    fun `DELETE api tasks removes task`() = JavalinTest.test(createApp()) { app, http ->
        val created = http.post("/api/tasks", """{"title":"Delete me"}""")
        val task = json.decodeFromString<Task>(created.body?.string() ?: "")

        val response = http.delete("/api/tasks/${task.id}")
        assertEquals(204, response.code)
    }

    @Test
    fun `DELETE api tasks missing id returns 404`() = JavalinTest.test(createApp()) { app, http ->
        val response = http.delete("/api/tasks/nonexistent")
        assertEquals(404, response.code)
    }
}
