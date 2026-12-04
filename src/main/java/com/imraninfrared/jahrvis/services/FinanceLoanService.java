package com.imraninfrared.jahrvis.services;

import com.imraninfrared.jahrvis.dtos.finance.FinanceLoanDto;
import com.imraninfrared.jahrvis.dtos.finance.FinanceLoanPaymentDto;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public interface FinanceLoanService {
    List<FinanceLoanDto> getLoans();

    FinanceLoanDto getLoan(Long id);

    FinanceLoanDto addLoan(FinanceLoanDto loan);

    FinanceLoanDto updateLoan(Long id, FinanceLoanDto loan);

    void deleteLoan(Long id);

    List<FinanceLoanPaymentDto> getPayments(Long loanId);

    FinanceLoanPaymentDto addPayment(Long loanId, FinanceLoanPaymentDto payment);

    void deletePayment(Long loanId, Long paymentId);
}
