package com.imraninfrared.jahrvis.controllers;

import com.imraninfrared.jahrvis.dtos.finance.FinanceAccountDto;
import com.imraninfrared.jahrvis.services.FinanceAccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/finance/accounts")
@RequiredArgsConstructor
public class FinanceAccountController {
    private final FinanceAccountService financeAccountService;

    @GetMapping
    public ResponseEntity<List<FinanceAccountDto>> getAccounts() {
        return ResponseEntity.ok(financeAccountService.getAccounts());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FinanceAccountDto> getAccount(@PathVariable Long id) {
        return ResponseEntity.ok(financeAccountService.getAccount(id));
    }

    @PostMapping
    public ResponseEntity<FinanceAccountDto> addAccount(@Valid @RequestBody FinanceAccountDto account) {
        return new ResponseEntity<>(financeAccountService.addAccount(account), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FinanceAccountDto> updateAccount(@PathVariable Long id, @Valid @RequestBody FinanceAccountDto account) {
        return ResponseEntity.ok(financeAccountService.updateAccount(id, account));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccount(@PathVariable Long id) {
        financeAccountService.deleteAccount(id);
        return ResponseEntity.noContent().build();
    }
}
