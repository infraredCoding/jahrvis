package com.imraninfrared.jahrvis.services;

import com.imraninfrared.jahrvis.dtos.studies.TaskDto;
import com.imraninfrared.jahrvis.enums.studies.Priority;
import com.imraninfrared.jahrvis.enums.studies.TaskType;
import com.imraninfrared.jahrvis.models.studies.Subject;
import com.imraninfrared.jahrvis.repositories.SubjectsRepository;
import com.imraninfrared.jahrvis.repositories.TasksRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTests {
    @Mock
    private TasksRepository tasksRepository;

    @Mock
    private SubjectsRepository subjectsRepository;

    @InjectMocks
    private TaskServiceImpl service;

    @Test
    void oneOffTaskClearsUnitsAndIsComplete() {
        stubSubject();

        TaskDto result = service.addTask(new TaskDto(
                null, 1L, "Read chapter one", null, Priority.LOW,
                TaskType.ONE_OFF, true, 12, 8, null
        ));

        assertEquals(true, result.complete());
        assertNull(result.totalUnits());
        assertEquals(0, result.completedUnits());
    }

    @Test
    void progressTaskClampsCompletedUnitsAndDerivesCompletion() {
        stubSubject();

        TaskDto result = service.addTask(new TaskDto(
                null, 1L, "Complete the MIT Course", "Labs 1-4", Priority.HIGH,
                TaskType.PROGRESS, false, 12, 40, null
        ));

        assertEquals(12, result.totalUnits());
        assertEquals(12, result.completedUnits());
        assertEquals(true, result.complete());
        assertEquals(false, result.done());
    }

    @Test
    void progressTaskRequiresTotalUnits() {
        Subject subject = new Subject();
        subject.setId(1L);
        when(subjectsRepository.findById(1L)).thenReturn(Optional.of(subject));

        assertThrows(ResponseStatusException.class, () -> service.addTask(new TaskDto(
                null, 1L, "Watch lectures", null, Priority.MEDIUM,
                TaskType.PROGRESS, false, null, 3, null
        )));
    }

    private void stubSubject() {
        Subject subject = new Subject();
        subject.setId(1L);
        when(subjectsRepository.findById(1L)).thenReturn(Optional.of(subject));
        when(tasksRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }
}
