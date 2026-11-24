package com.imraninfrared.jahrvis.controllers;

import com.imraninfrared.jahrvis.dtos.studies.TaskDto;
import com.imraninfrared.jahrvis.services.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/tasks")
@RequiredArgsConstructor
public class TaskController {
    private final TaskService _taskService;

    @GetMapping
    public ResponseEntity<List<TaskDto>> getTasks() {
        return new ResponseEntity<>(_taskService.getTasks(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskDto> getTask(@PathVariable Long id) {
        return ResponseEntity.ok(_taskService.getTask(id));
    }

    @PostMapping
    public ResponseEntity<TaskDto> addTask(@Valid @RequestBody TaskDto task) {
        return new ResponseEntity<>(_taskService.addTask(task), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskDto> updateTask(@PathVariable Long id, @Valid @RequestBody TaskDto task) {
        return ResponseEntity.ok(_taskService.updateTask(id, task));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        _taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }
}
