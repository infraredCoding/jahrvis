package com.imraninfrared.jahrvis.services;

import com.imraninfrared.jahrvis.dtos.studies.TaskDto;
import com.imraninfrared.jahrvis.enums.studies.Priority;
import com.imraninfrared.jahrvis.enums.studies.TaskType;
import com.imraninfrared.jahrvis.models.studies.Subject;
import com.imraninfrared.jahrvis.models.studies.Task;
import com.imraninfrared.jahrvis.repositories.SubjectsRepository;
import com.imraninfrared.jahrvis.repositories.TasksRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {
    private final TasksRepository _tasksRepository;
    private final SubjectsRepository _subjectsRepository;

    @Override
    public List<TaskDto> getTasks() {
        return _tasksRepository.findAll().stream().map(this::toDto).toList();
    }

    @Override
    public TaskDto getTask(Long id) {
        return toDto(findTask(id));
    }

    @Override
    public TaskDto addTask(TaskDto task) {
        Task entity = new Task();
        apply(entity, task);
        return toDto(_tasksRepository.save(entity));
    }

    @Override
    public TaskDto updateTask(Long id, TaskDto task) {
        Task entity = findTask(id);
        apply(entity, task);
        return toDto(_tasksRepository.save(entity));
    }

    @Override
    public void deleteTask(Long id) {
        findTask(id);
        _tasksRepository.deleteById(id);
    }

    private Task findTask(Long id) {
        return _tasksRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task record not found."));
    }

    private void apply(Task entity, TaskDto dto) {
        Subject subject = _subjectsRepository.findById(dto.subjectId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Subject record not found."));

        entity.setSubject(subject);
        entity.setTitle(dto.title().trim());
        entity.setNotes(dto.notes() == null ? null : dto.notes().trim());
        entity.setPriority(dto.priority() == null ? Priority.MEDIUM : dto.priority());

        TaskType type = dto.type() == null ? TaskType.ONE_OFF : dto.type();
        entity.setType(type);

        if (type == TaskType.ONE_OFF) {
            entity.setDone(Boolean.TRUE.equals(dto.done()));
            entity.setTotalUnits(null);
            entity.setCompletedUnits(0);
            return;
        }

        Integer total = dto.totalUnits();
        if (total == null || total < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Total units must be at least 1.");
        }

        int completed = dto.completedUnits() == null ? 0 : dto.completedUnits();
        entity.setDone(false);
        entity.setTotalUnits(total);
        entity.setCompletedUnits(Math.max(0, Math.min(completed, total)));
    }

    private TaskDto toDto(Task entity) {
        boolean complete = entity.getType() == TaskType.ONE_OFF
                ? entity.isDone()
                : entity.getTotalUnits() != null
                        && entity.getTotalUnits() >= 1
                        && entity.getCompletedUnits() != null
                        && entity.getCompletedUnits() >= entity.getTotalUnits();

        return new TaskDto(
                entity.getId(),
                entity.getSubject() == null ? null : entity.getSubject().getId(),
                entity.getTitle(),
                entity.getNotes(),
                entity.getPriority(),
                entity.getType(),
                entity.isDone(),
                entity.getTotalUnits(),
                entity.getCompletedUnits(),
                complete
        );
    }
}
