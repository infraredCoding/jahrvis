package com.imraninfrared.jahrvis.services;

import com.imraninfrared.jahrvis.dtos.finance.FinanceTransactionDto;
import com.imraninfrared.jahrvis.enums.finance.FinanceCategoryKind;
import com.imraninfrared.jahrvis.enums.finance.TransactionType;
import com.imraninfrared.jahrvis.models.finance.FinanceAccount;
import com.imraninfrared.jahrvis.models.finance.FinanceCategory;
import com.imraninfrared.jahrvis.models.finance.FinanceTransaction;
import com.imraninfrared.jahrvis.repositories.FinanceAccountsRepository;
import com.imraninfrared.jahrvis.repositories.FinanceCategoriesRepository;
import com.imraninfrared.jahrvis.repositories.FinanceTransactionsRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class FinanceTransactionServiceImpl implements FinanceTransactionService {
    private final FinanceTransactionsRepository transactionsRepository;
    private final FinanceAccountsRepository accountsRepository;
    private final FinanceCategoriesRepository categoriesRepository;

    @Override
    public List<FinanceTransactionDto> getTransactions(Long accountId, TransactionType type, Long categoryId, LocalDate from, LocalDate to) {
        return transactionsRepository.findAll().stream()
                .filter(tx -> accountId == null || accountId.equals(tx.getAccount() == null ? null : tx.getAccount().getId())
                        || accountId.equals(tx.getToAccount() == null ? null : tx.getToAccount().getId()))
                .filter(tx -> type == null || tx.getType() == type)
                .filter(tx -> categoryId == null || categoryId.equals(tx.getCategory() == null ? null : tx.getCategory().getId()))
                .filter(tx -> from == null || (tx.getDate() != null && !tx.getDate().isBefore(from)))
                .filter(tx -> to == null || (tx.getDate() != null && !tx.getDate().isAfter(to)))
                .sorted((a, b) -> {
                    int dateCmp = b.getDate().compareTo(a.getDate());
                    if (dateCmp != 0) return dateCmp;
                    return Long.compare(b.getId() == null ? 0 : b.getId(), a.getId() == null ? 0 : a.getId());
                })
                .map(this::toDto)
                .toList();
    }

    @Override
    public FinanceTransactionDto getTransaction(Long id) {
        return toDto(findTransaction(id));
    }

    @Override
    public FinanceTransactionDto addTransaction(FinanceTransactionDto dto) {
        FinanceTransaction entity = new FinanceTransaction();
        apply(entity, dto);
        applyEffect(entity, 1);
        return toDto(transactionsRepository.save(entity));
    }

    @Override
    public FinanceTransactionDto updateTransaction(Long id, FinanceTransactionDto dto) {
        FinanceTransaction entity = findTransaction(id);
        applyEffect(entity, -1);
        apply(entity, dto);
        applyEffect(entity, 1);
        return toDto(transactionsRepository.save(entity));
    }

    @Override
    public void deleteTransaction(Long id) {
        FinanceTransaction entity = findTransaction(id);
        applyEffect(entity, -1);
        transactionsRepository.delete(entity);
    }

    private FinanceTransaction findTransaction(Long id) {
        return transactionsRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Finance transaction not found."));
    }

    private void apply(FinanceTransaction entity, FinanceTransactionDto dto) {
        if (dto.date() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A transaction date is required.");
        }
        if (dto.type() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A transaction type is required.");
        }
        if (dto.amount() == null || dto.amount().compareTo(BigDecimal.valueOf(0.01)) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Amount must be greater than zero.");
        }
        if (dto.accountId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "An account is required.");
        }

        FinanceAccount account = accountsRepository.findById(dto.accountId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found."));
        FinanceAccount toAccount = null;
        FinanceCategory category = null;

        if (dto.type() == TransactionType.TRANSFER) {
            if (dto.toAccountId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A destination account is required for transfers.");
            }
            if (dto.toAccountId().equals(dto.accountId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Transfer source and destination accounts must be different.");
            }
            if (dto.categoryId() != null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Transfers cannot have a category.");
            }
            toAccount = accountsRepository.findById(dto.toAccountId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Destination account not found."));
            if (account.isArchived() || toAccount.isArchived()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Archived accounts cannot be used in new transactions.");
            }
        } else {
            if (dto.toAccountId() != null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only transfers can have a destination account.");
            }
            if (dto.categoryId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A category is required for income and expense transactions.");
            }
            category = categoriesRepository.findById(dto.categoryId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found."));
            if (account.isArchived()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Archived accounts cannot be used in new transactions.");
            }
            if (category.isArchived()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Archived categories cannot be used in new transactions.");
            }
            validateCategoryKind(dto.type(), category.getKind());
        }

        entity.setDate(dto.date());
        entity.setType(dto.type());
        entity.setAmount(dto.amount());
        entity.setAccount(account);
        entity.setToAccount(toAccount);
        entity.setCategory(category);
        entity.setNote(trimToNull(dto.note()));
    }

    private void validateCategoryKind(TransactionType type, FinanceCategoryKind kind) {
        boolean ok = (type == TransactionType.INCOME && (kind == FinanceCategoryKind.INCOME || kind == FinanceCategoryKind.BOTH))
                || (type == TransactionType.EXPENSE && (kind == FinanceCategoryKind.EXPENSE || kind == FinanceCategoryKind.BOTH));
        if (!ok) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category kind is not compatible with transaction type.");
        }
    }

    private void applyEffect(FinanceTransaction tx, int sign) {
        BigDecimal amount = tx.getAmount() == null ? BigDecimal.ZERO : tx.getAmount();
        BigDecimal delta = amount.multiply(BigDecimal.valueOf(sign));
        FinanceAccount account = tx.getAccount();
        FinanceAccount toAccount = tx.getToAccount();

        if (tx.getType() == TransactionType.INCOME) {
            account.setCurrentBalance(nz(account.getCurrentBalance()).add(delta));
        } else if (tx.getType() == TransactionType.EXPENSE) {
            account.setCurrentBalance(nz(account.getCurrentBalance()).subtract(delta));
        } else if (tx.getType() == TransactionType.TRANSFER) {
            account.setCurrentBalance(nz(account.getCurrentBalance()).subtract(delta));
            toAccount.setCurrentBalance(nz(toAccount.getCurrentBalance()).add(delta));
            accountsRepository.save(toAccount);
        }
        accountsRepository.save(account);
    }

    private BigDecimal nz(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private FinanceTransactionDto toDto(FinanceTransaction tx) {
        FinanceAccount account = tx.getAccount();
        FinanceAccount toAccount = tx.getToAccount();
        FinanceCategory category = tx.getCategory();
        return new FinanceTransactionDto(
                tx.getId(),
                tx.getDate(),
                tx.getType(),
                tx.getAmount(),
                account == null ? null : account.getId(),
                account == null ? null : account.getName(),
                toAccount == null ? null : toAccount.getId(),
                toAccount == null ? null : toAccount.getName(),
                category == null ? null : category.getId(),
                category == null ? null : category.getName(),
                tx.getNote()
        );
    }
}
