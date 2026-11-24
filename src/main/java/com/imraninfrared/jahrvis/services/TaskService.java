package com.imraninfrared.jahrvis.services;

import com.imraninfrared.jahrvis.dtos.studies.TaskDto;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public interface TaskService {
    List<TaskDto> getTasks();

    TaskDto getTask(Long id);

    TaskDto addTask(TaskDto task);

    TaskDto updateTask(Long id, TaskDto task);

    void deleteTask(Long id);
}
