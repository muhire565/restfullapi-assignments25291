package com.example.question5_Task_Management_api.controller.task;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.question5_Task_Management_api.model.task.Task;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private List<Task> tasks = new ArrayList<>();

    public TaskController() {
        tasks.add(new Task(1L, "Prepare Umuganura celebration", "Coordinate activities for Umuganura day in Kigali", false, "HIGH", "2026-08-01"));
        tasks.add(new Task(2L, "Update eGovernment portal", "Review and update content for Irembo services", false, "MEDIUM", "2026-03-15"));
        tasks.add(new Task(3L, "Organize tech meetup", "Plan monthly developer meetup at Norrsken Kigali", true, "LOW", "2026-02-01"));
        tasks.add(new Task(4L, "Community Umuganda", "Mobilize neighbors for Umuganda in Kicukiro", false, "HIGH", "2026-02-29"));
    }

    @GetMapping
    public ResponseEntity<List<Task>> getAllTasks() {
        return new ResponseEntity<>(tasks, HttpStatus.OK);
    }

    @GetMapping("/{taskId}")
    public ResponseEntity<Task> getTaskById(@PathVariable Long taskId) {
        return tasks.stream()
                .filter(task -> task.getTaskId().equals(taskId))
                .findFirst()
                .map(task -> new ResponseEntity<>(task, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/status")
    public ResponseEntity<List<Task>> getTasksByStatus(@RequestParam("completed") boolean completed) {
        List<Task> result = tasks.stream()
                .filter(task -> task.isCompleted() == completed)
                .toList();
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @GetMapping("/priority/{priority}")
    public ResponseEntity<List<Task>> getTasksByPriority(@PathVariable String priority) {
        List<Task> result = tasks.stream()
                .filter(task -> task.getPriority().equalsIgnoreCase(priority))
                .toList();
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<Task> createTask(@RequestBody Task task) {
        tasks.add(task);
        return new ResponseEntity<>(task, HttpStatus.CREATED);
    }

    @PutMapping("/{taskId}")
    public ResponseEntity<Task> updateTask(@PathVariable Long taskId, @RequestBody Task updatedTask) {
        for (int i = 0; i < tasks.size(); i++) {
            Task existing = tasks.get(i);
            if (existing.getTaskId().equals(taskId)) {
                existing.setTitle(updatedTask.getTitle());
                existing.setDescription(updatedTask.getDescription());
                existing.setCompleted(updatedTask.isCompleted());
                existing.setPriority(updatedTask.getPriority());
                existing.setDueDate(updatedTask.getDueDate());
                return new ResponseEntity<>(existing, HttpStatus.OK);
            }
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @PatchMapping("/{taskId}/complete")
    public ResponseEntity<Task> markTaskAsCompleted(@PathVariable Long taskId) {
        for (int i = 0; i < tasks.size(); i++) {
            Task existing = tasks.get(i);
            if (existing.getTaskId().equals(taskId)) {
                existing.setCompleted(true);
                return new ResponseEntity<>(existing, HttpStatus.OK);
            }
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long taskId) {
        boolean removed = tasks.removeIf(task -> task.getTaskId().equals(taskId));
        if (removed) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
}
