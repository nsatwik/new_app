package com.example.taskapi;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskServiceTest {
    private final TaskService taskService = new TaskService();

    @Test
    void createsCompletesAndDeletesTask() {
        Task created = taskService.create("  Ship the container  ");

        assertEquals("Ship the container", created.title());
        assertFalse(created.completed());

        Task completed = taskService.complete(created.id());
        assertTrue(completed.completed());
        assertEquals(created.createdAt(), completed.createdAt());

        taskService.delete(created.id());
        assertTrue(taskService.findAll().isEmpty());
    }

    @Test
    void missingTaskReturnsNotFound() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> taskService.findById(42)
        );

        assertEquals(404, exception.getStatusCode().value());
    }
}
