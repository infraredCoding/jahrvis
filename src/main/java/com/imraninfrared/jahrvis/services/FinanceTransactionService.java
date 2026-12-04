package com.imraninfrared.jahrvis.services;

import com.imraninfrared.jahrvis.dtos.finance.FinanceTransactionDto;
import com.imraninfrared.jahrvis.enums.finance.TransactionType;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public interface FinanceTransactionService {
    List<FinanceTransactionDto> getTransactions(Long accountId, TransactionType type, Long categoryId, LocalDate from, LocalDate to);

    FinanceTransactionDto getTransaction(Long id);

    FinanceTransactionDto addTransaction(FinanceTransactionDto transaction);

    FinanceTransactionDto updateTransaction(Long id, FinanceTransactionDto transaction);

    void deleteTransaction(Long id);
}
