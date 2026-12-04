package com.imraninfrared.jahrvis.services;

import com.imraninfrared.jahrvis.dtos.finance.FinanceAccountDto;
import com.imraninfrared.jahrvis.enums.finance.AccountType;
import com.imraninfrared.jahrvis.models.finance.FinanceAccount;
import com.imraninfrared.jahrvis.repositories.FinanceAccountsRepository;
import com.imraninfrared.jahrvis.repositories.FinanceTransactionsRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class FinanceAccountServiceImpl implements FinanceAccountService {
    private final FinanceAccountsRepository accountsRepository;
    private final FinanceTransactionsRepository transactionsRepository;

    @Override
    public List<FinanceAccountDto> getAccounts() {
        return accountsRepository.findAll().stream().map(this::toDto).toList();
    }

    @Override
    public FinanceAccountDto getAccount(Long id) {
        return toDto(findAccount(id));
    }

    @Override
    public FinanceAccountDto addAccount(FinanceAccountDto dto) {
        FinanceAccount entity = new FinanceAccount();
        apply(entity, dto, true);
        return toDto(accountsRepository.save(entity));
    }

    @Override
    public FinanceAccountDto updateAccount(Long id, FinanceAccountDto dto) {
        FinanceAccount entity = findAccount(id);
        apply(entity, dto, false);
        return toDto(accountsRepository.save(entity));
    }

    @Override
    public void deleteAccount(Long id) {
        findAccount(id);
        if (transactionsRepository.existsByAccountIdOrToAccountId(id, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Account has transactions and cannot be deleted. Archive it instead.");
        }
        accountsRepository.deleteById(id);
    }

    private FinanceAccount findAccount(Long id) {
        return accountsRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Finance account not found."));
    }

    private void apply(FinanceAccount entity, FinanceAccountDto dto, boolean creating) {
        String name = dto.name() == null ? "" : dto.name().trim();
        if (name.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "An account name is required.");
        }
        BigDecimal startingBalance = dto.startingBalance() == null ? BigDecimal.ZERO : dto.startingBalance();
        if (startingBalance.signum() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Starting balance cannot be negative.");
        }

        entity.setName(name);
        entity.setType(dto.type() == null ? AccountType.BANK : dto.type());
        entity.setInstitution(trimToNull(dto.institution()));
        entity.setAccountNumber(trimToNull(dto.accountNumber()));
        entity.setNotes(trimToNull(dto.notes()));
        entity.setArchived(Boolean.TRUE.equals(dto.archived()));
        entity.setStartingBalance(startingBalance);

        if (creating) {
            entity.setCurrentBalance(startingBalance);
        } else {
            BigDecimal netEffect = transactionsRepository.netEffectForAccount(entity.getId());
            entity.setCurrentBalance(startingBalance.add(netEffect == null ? BigDecimal.ZERO : netEffect));
        }
    }

    private String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private FinanceAccountDto toDto(FinanceAccount entity) {
        return new FinanceAccountDto(
                entity.getId(),
                entity.getName(),
                entity.getType(),
                entity.getInstitution(),
                entity.getAccountNumber(),
                entity.getStartingBalance(),
                entity.getCurrentBalance(),
                entity.getNotes(),
                entity.isArchived()
        );
    }
}
