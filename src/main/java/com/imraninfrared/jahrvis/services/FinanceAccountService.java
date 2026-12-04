package com.imraninfrared.jahrvis.services;

import com.imraninfrared.jahrvis.dtos.finance.FinanceAccountDto;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public interface FinanceAccountService {
    List<FinanceAccountDto> getAccounts();

    FinanceAccountDto getAccount(Long id);

    FinanceAccountDto addAccount(FinanceAccountDto account);

    FinanceAccountDto updateAccount(Long id, FinanceAccountDto account);

    void deleteAccount(Long id);
}
