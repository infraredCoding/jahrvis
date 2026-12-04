package com.imraninfrared.jahrvis.services;

import com.imraninfrared.jahrvis.dtos.finance.FinanceCategoryDto;
import com.imraninfrared.jahrvis.enums.finance.FinanceCategoryKind;
import com.imraninfrared.jahrvis.models.finance.FinanceCategory;
import com.imraninfrared.jahrvis.repositories.FinanceCategoriesRepository;
import com.imraninfrared.jahrvis.repositories.FinanceTransactionsRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class FinanceCategoryServiceImpl implements FinanceCategoryService {
    private final FinanceCategoriesRepository categoriesRepository;
    private final FinanceTransactionsRepository transactionsRepository;

    @Override
    public List<FinanceCategoryDto> getCategories() {
        return categoriesRepository.findAll().stream().map(this::toDto).toList();
    }

    @Override
    public FinanceCategoryDto getCategory(Long id) {
        return toDto(findCategory(id));
    }

    @Override
    public FinanceCategoryDto addCategory(FinanceCategoryDto dto) {
        FinanceCategory entity = new FinanceCategory();
        apply(entity, dto);
        return toDto(categoriesRepository.save(entity));
    }

    @Override
    public FinanceCategoryDto updateCategory(Long id, FinanceCategoryDto dto) {
        FinanceCategory entity = findCategory(id);
        apply(entity, dto);
        return toDto(categoriesRepository.save(entity));
    }

    @Override
    public void deleteCategory(Long id) {
        findCategory(id);
        if (transactionsRepository.existsByCategoryId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Category is in use and cannot be deleted. Archive it instead.");
        }
        categoriesRepository.deleteById(id);
    }

    private FinanceCategory findCategory(Long id) {
        return categoriesRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Finance category not found."));
    }

    private void apply(FinanceCategory entity, FinanceCategoryDto dto) {
        String name = dto.name() == null ? "" : dto.name().trim();
        if (name.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A category name is required.");
        }
        entity.setName(name);
        entity.setKind(dto.kind() == null ? FinanceCategoryKind.EXPENSE : dto.kind());
        entity.setArchived(Boolean.TRUE.equals(dto.archived()));
    }

    private FinanceCategoryDto toDto(FinanceCategory entity) {
        return new FinanceCategoryDto(entity.getId(), entity.getName(), entity.getKind(), entity.isArchived());
    }
}
