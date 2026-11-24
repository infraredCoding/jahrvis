package com.imraninfrared.jahrvis.services;

import com.imraninfrared.jahrvis.dtos.studies.CategoryDto;
import com.imraninfrared.jahrvis.models.studies.Category;
import com.imraninfrared.jahrvis.repositories.CategoriesRepository;
import com.imraninfrared.jahrvis.repositories.SubjectsRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {
    private final CategoriesRepository _categoriesRepository;
    private final SubjectsRepository _subjectsRepository;

    @Override
    public List<CategoryDto> getCategories() {
        return _categoriesRepository.findAll().stream().map(this::toDto).toList();
    }

    @Override
    public CategoryDto getCategory(Long id) {
        return toDto(findCategory(id));
    }

    @Override
    public CategoryDto addCategory(CategoryDto category) {
        Category entity = new Category();
        entity.setName(category.name().trim());
        return toDto(_categoriesRepository.save(entity));
    }

    @Override
    public CategoryDto updateCategory(Long id, CategoryDto category) {
        Category entity = findCategory(id);
        entity.setName(category.name().trim());
        return toDto(_categoriesRepository.save(entity));
    }

    @Override
    public void deleteCategory(Long id) {
        findCategory(id);
        if (_subjectsRepository.existsByCategoryId(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Purge blocked — clear the subjects in this category first."
            );
        }
        _categoriesRepository.deleteById(id);
    }

    private Category findCategory(Long id) {
        return _categoriesRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category record not found."));
    }

    private CategoryDto toDto(Category entity) {
        return new CategoryDto(entity.getId(), entity.getName());
    }
}
