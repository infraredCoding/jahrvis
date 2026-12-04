package com.imraninfrared.jahrvis.controllers;

import com.imraninfrared.jahrvis.dtos.finance.FinanceCategoryDto;
import com.imraninfrared.jahrvis.services.FinanceCategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/finance/categories")
@RequiredArgsConstructor
public class FinanceCategoryController {
    private final FinanceCategoryService financeCategoryService;

    @GetMapping
    public ResponseEntity<List<FinanceCategoryDto>> getCategories() {
        return ResponseEntity.ok(financeCategoryService.getCategories());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FinanceCategoryDto> getCategory(@PathVariable Long id) {
        return ResponseEntity.ok(financeCategoryService.getCategory(id));
    }

    @PostMapping
    public ResponseEntity<FinanceCategoryDto> addCategory(@Valid @RequestBody FinanceCategoryDto category) {
        return new ResponseEntity<>(financeCategoryService.addCategory(category), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FinanceCategoryDto> updateCategory(@PathVariable Long id, @Valid @RequestBody FinanceCategoryDto category) {
        return ResponseEntity.ok(financeCategoryService.updateCategory(id, category));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        financeCategoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}
