package com.imraninfrared.jahrvis.controllers;

import com.imraninfrared.jahrvis.dtos.finance.FinanceLoanDto;
import com.imraninfrared.jahrvis.dtos.finance.FinanceLoanPaymentDto;
import com.imraninfrared.jahrvis.services.FinanceLoanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/finance/loans")
@RequiredArgsConstructor
public class FinanceLoanController {
    private final FinanceLoanService financeLoanService;

    @GetMapping
    public ResponseEntity<List<FinanceLoanDto>> getLoans() {
        return ResponseEntity.ok(financeLoanService.getLoans());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FinanceLoanDto> getLoan(@PathVariable Long id) {
        return ResponseEntity.ok(financeLoanService.getLoan(id));
    }

    @PostMapping
    public ResponseEntity<FinanceLoanDto> addLoan(@Valid @RequestBody FinanceLoanDto loan) {
        return new ResponseEntity<>(financeLoanService.addLoan(loan), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FinanceLoanDto> updateLoan(@PathVariable Long id, @Valid @RequestBody FinanceLoanDto loan) {
        return ResponseEntity.ok(financeLoanService.updateLoan(id, loan));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLoan(@PathVariable Long id) {
        financeLoanService.deleteLoan(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{loanId}/payments")
    public ResponseEntity<List<FinanceLoanPaymentDto>> getPayments(@PathVariable Long loanId) {
        return ResponseEntity.ok(financeLoanService.getPayments(loanId));
    }

    @PostMapping("/{loanId}/payments")
    public ResponseEntity<FinanceLoanPaymentDto> addPayment(@PathVariable Long loanId, @Valid @RequestBody FinanceLoanPaymentDto payment) {
        return new ResponseEntity<>(financeLoanService.addPayment(loanId, payment), HttpStatus.CREATED);
    }

    @DeleteMapping("/{loanId}/payments/{paymentId}")
    public ResponseEntity<Void> deletePayment(@PathVariable Long loanId, @PathVariable Long paymentId) {
        financeLoanService.deletePayment(loanId, paymentId);
        return ResponseEntity.noContent().build();
    }
}
