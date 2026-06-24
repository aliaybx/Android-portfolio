package com.tasklist

import com.tasklist.domain.InMemoryTaskRepository
import com.tasklist.domain.Task
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class InMemoryTaskRepositoryTest {

    private val repo = InMemoryTaskRepository()

    @Test
    fun `findAll returns empty initially`() {
        assertTrue(repo.findAll().isEmpty())
    }

    @Test
    fun `save and findById`() {
        val task = Task(title = "Test")
        repo.save(task)
        assertEquals(task, repo.findById(task.id))
    }

    @Test
    fun `findById returns null for missing id`() {
        assertNull(repo.findById("nonexistent"))
    }

    @Test
    fun `update existing task`() {
        val task = repo.save(Task(title = "Original"))
        val updated = repo.update(task.id, task.copy(title = "Updated"))
        assertNotNull(updated)
        assertEquals("Updated", updated.title)
    }

    @Test
    fun `update returns null for missing id`() {
        val task = Task(title = "X")
        assertNull(repo.update("nonexistent", task))
    }

    @Test
    fun `delete existing task`() {
        val task = repo.save(Task(title = "Delete me"))
        assertTrue(repo.delete(task.id))
        assertNull(repo.findById(task.id))
    }

    @Test
    fun `delete returns false for missing id`() {
        assertTrue(!repo.delete("nonexistent"))
    }

    @Test
    fun `findAll returns all saved tasks`() {
        repo.save(Task(title = "A"))
        repo.save(Task(title = "B"))
        assertEquals(2, repo.findAll().size)
    }
}
