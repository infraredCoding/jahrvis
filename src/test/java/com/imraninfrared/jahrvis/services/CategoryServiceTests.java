package com.imraninfrared.jahrvis.services;

import com.imraninfrared.jahrvis.models.studies.Category;
import com.imraninfrared.jahrvis.repositories.CategoriesRepository;
import com.imraninfrared.jahrvis.repositories.SubjectsRepository;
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
class CategoryServiceTests {
    @Mock
    private CategoriesRepository categoriesRepository;

    @Mock
    private SubjectsRepository subjectsRepository;

    @InjectMocks
    private CategoryServiceImpl service;

    @Test
    void deleteIsBlockedWhenCategoryHasSubjects() {
        Category category = new Category();
        category.setId(1L);
        category.setName("Computer science");

        when(categoriesRepository.findById(1L)).thenReturn(Optional.of(category));
        when(subjectsRepository.existsByCategoryId(1L)).thenReturn(true);

        assertThrows(ResponseStatusException.class, () -> service.deleteCategory(1L));
        verify(categoriesRepository, never()).deleteById(anyLong());
    }
}
