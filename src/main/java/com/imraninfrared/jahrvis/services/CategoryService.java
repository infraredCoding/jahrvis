package com.imraninfrared.jahrvis.services;

import com.imraninfrared.jahrvis.dtos.studies.CategoryDto;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public interface CategoryService {
    List<CategoryDto> getCategories();

    CategoryDto getCategory(Long id);

    CategoryDto addCategory(CategoryDto category);

    CategoryDto updateCategory(Long id, CategoryDto category);

    void deleteCategory(Long id);
}
