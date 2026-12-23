package com.example.zadachi;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/tasks")
public class TaskController {
    public record Task(Integer id, String title) {}

    private final List<Task> tasks = new ArrayList<>();
    private int nextId = 1;

    @GetMapping
    public synchronized List<Task> getTasks() {
        return new ArrayList<>(tasks);
    }

    @PostMapping
    public synchronized ResponseEntity<Task> addTask(@RequestBody Task task) {
        if (task.title() == null || task.title().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        Task newTask = new Task(nextId++, task.title().trim());
        tasks.add(newTask);
        return ResponseEntity.status(201).body(newTask);
    }

    @DeleteMapping("/{id}")
    public synchronized ResponseEntity<Void> deleteTask(@PathVariable int id) {
        if (tasks.removeIf(task -> task.id() == id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
