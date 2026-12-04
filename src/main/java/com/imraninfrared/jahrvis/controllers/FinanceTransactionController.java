package com.imraninfrared.jahrvis.controllers;

import com.imraninfrared.jahrvis.dtos.finance.FinanceTransactionDto;
import com.imraninfrared.jahrvis.enums.finance.TransactionType;
import com.imraninfrared.jahrvis.services.FinanceTransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("api/v1/finance/transactions")
@RequiredArgsConstructor
public class FinanceTransactionController {
    private final FinanceTransactionService financeTransactionService;

    @GetMapping
    public ResponseEntity<List<FinanceTransactionDto>> getTransactions(
            @RequestParam(required = false) Long accountId,
            @RequestParam(required = false) TransactionType type,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return ResponseEntity.ok(financeTransactionService.getTransactions(accountId, type, categoryId, from, to));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FinanceTransactionDto> getTransaction(@PathVariable Long id) {
        return ResponseEntity.ok(financeTransactionService.getTransaction(id));
    }

    @PostMapping
    public ResponseEntity<FinanceTransactionDto> addTransaction(@Valid @RequestBody FinanceTransactionDto transaction) {
        return new ResponseEntity<>(financeTransactionService.addTransaction(transaction), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FinanceTransactionDto> updateTransaction(@PathVariable Long id, @Valid @RequestBody FinanceTransactionDto transaction) {
        return ResponseEntity.ok(financeTransactionService.updateTransaction(id, transaction));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaction(@PathVariable Long id) {
        financeTransactionService.deleteTransaction(id);
        return ResponseEntity.noContent().build();
    }
}
