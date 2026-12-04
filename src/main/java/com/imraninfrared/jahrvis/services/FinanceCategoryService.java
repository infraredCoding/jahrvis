package com.imraninfrared.jahrvis.services;

import com.imraninfrared.jahrvis.dtos.finance.FinanceCategoryDto;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public interface FinanceCategoryService {
    List<FinanceCategoryDto> getCategories();

    FinanceCategoryDto getCategory(Long id);

    FinanceCategoryDto addCategory(FinanceCategoryDto category);

    FinanceCategoryDto updateCategory(Long id, FinanceCategoryDto category);

    void deleteCategory(Long id);
}
