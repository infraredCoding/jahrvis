package com.imraninfrared.jahrvis.services;

import com.imraninfrared.jahrvis.models.studies.Subject;
import com.imraninfrared.jahrvis.repositories.CategoriesRepository;
import com.imraninfrared.jahrvis.repositories.SubjectsRepository;
import com.imraninfrared.jahrvis.repositories.TasksRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubjectServiceTests {
    @Mock
    private SubjectsRepository subjectsRepository;

    @Mock
    private CategoriesRepository categoriesRepository;

    @Mock
    private TasksRepository tasksRepository;

    @InjectMocks
    private SubjectServiceImpl service;

    @Test
    void deleteIsBlockedWhenSubjectHasTasks() {
        Subject subject = new Subject();
        subject.setId(2L);

        when(subjectsRepository.findById(2L)).thenReturn(Optional.of(subject));
        when(tasksRepository.existsBySubjectId(2L)).thenReturn(true);

        assertThrows(ResponseStatusException.class, () -> service.deleteSubject(2L));
        verify(subjectsRepository, never()).deleteById(anyLong());
    }
}
