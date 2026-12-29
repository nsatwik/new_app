package com.example.taskapi;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TaskService {
    private final AtomicLong nextId = new AtomicLong(1);
    private final ConcurrentHashMap<Long, Task> tasks = new ConcurrentHashMap<>();

    public List<Task> findAll() {
        return tasks.values().stream()
                .sorted(Comparator.comparingLong(Task::id))
                .toList();
    }

    public Task findById(long id) {
        Task task = tasks.get(id);
        if (task == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found");
        }
        return task;
    }

    public Task create(String title) {
        Task task = new Task(nextId.getAndIncrement(), title.trim(), false, Instant.now());
        tasks.put(task.id(), task);
        return task;
    }

    public Task complete(long id) {
        return tasks.compute(id, (taskId, task) -> {
            if (task == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found");
            }
            return new Task(task.id(), task.title(), true, task.createdAt());
        });
    }

    public void delete(long id) {
        if (tasks.remove(id) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found");
        }
    }
}
