package com.imraninfrared.jahrvis.services;

import com.imraninfrared.jahrvis.dtos.finance.FinanceLoanDto;
import com.imraninfrared.jahrvis.dtos.finance.FinanceLoanPaymentDto;
import com.imraninfrared.jahrvis.enums.finance.LoanDirection;
import com.imraninfrared.jahrvis.enums.finance.LoanStatus;
import com.imraninfrared.jahrvis.models.finance.FinanceLoan;
import com.imraninfrared.jahrvis.models.finance.FinanceLoanPayment;
import com.imraninfrared.jahrvis.repositories.FinanceLoanPaymentsRepository;
import com.imraninfrared.jahrvis.repositories.FinanceLoansRepository;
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
public class FinanceLoanServiceImpl implements FinanceLoanService {
    private final FinanceLoansRepository loansRepository;
    private final FinanceLoanPaymentsRepository paymentsRepository;

    @Override
    public List<FinanceLoanDto> getLoans() {
        return loansRepository.findAll().stream().map(this::toDto).toList();
    }

    @Override
    public FinanceLoanDto getLoan(Long id) {
        return toDto(findLoan(id));
    }

    @Override
    public FinanceLoanDto addLoan(FinanceLoanDto dto) {
        FinanceLoan entity = new FinanceLoan();
        apply(entity, dto, true);
        return toDto(loansRepository.save(entity));
    }

    @Override
    public FinanceLoanDto updateLoan(Long id, FinanceLoanDto dto) {
        FinanceLoan entity = findLoan(id);
        boolean hasPayments = !paymentsRepository.findByLoanIdOrderByDateDescIdDesc(id).isEmpty();
        apply(entity, dto, !hasPayments && entity.getRemainingAmount().compareTo(entity.getPrincipal()) == 0 ? true : false);
        if (hasPayments) {
            // Keep remaining balance payment-driven when history exists.
            entity.setPrincipal(entity.getPrincipal()); // no-op clarity
            if (dto.principal() != null && dto.principal().compareTo(entity.getPrincipal()) != 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Principal cannot be changed when payments exist.");
            }
        }
        return toDto(loansRepository.save(entity));
    }

    @Override
    public void deleteLoan(Long id) {
        FinanceLoan loan = findLoan(id);
        List<FinanceLoanPayment> payments = paymentsRepository.findByLoanIdOrderByDateDescIdDesc(id);
        paymentsRepository.deleteAll(payments);
        loansRepository.delete(loan);
    }

    @Override
    public List<FinanceLoanPaymentDto> getPayments(Long loanId) {
        findLoan(loanId);
        return paymentsRepository.findByLoanIdOrderByDateDescIdDesc(loanId).stream().map(this::toDto).toList();
    }

    @Override
    public FinanceLoanPaymentDto addPayment(Long loanId, FinanceLoanPaymentDto dto) {
        FinanceLoan loan = findLoan(loanId);
        if (dto.date() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A payment date is required.");
        }
        if (dto.amount() == null || dto.amount().compareTo(BigDecimal.valueOf(0.01)) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Payment amount must be greater than zero.");
        }
        BigDecimal remaining = nz(loan.getRemainingAmount());
        if (dto.amount().compareTo(remaining) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Payment amount cannot exceed remaining amount.");
        }

        FinanceLoanPayment payment = new FinanceLoanPayment();
        payment.setLoan(loan);
        payment.setDate(dto.date());
        payment.setAmount(dto.amount());
        payment.setNote(trimToNull(dto.note()));
        payment = paymentsRepository.save(payment);

        remaining = remaining.subtract(dto.amount());
        loan.setRemainingAmount(remaining);
        if (remaining.compareTo(BigDecimal.ZERO) == 0) {
            loan.setStatus(LoanStatus.PAID);
        } else if (loan.getStatus() == LoanStatus.PAID) {
            loan.setStatus(LoanStatus.ACTIVE);
        }
        loansRepository.save(loan);
        return toDto(payment);
    }

    @Override
    public void deletePayment(Long loanId, Long paymentId) {
        FinanceLoan loan = findLoan(loanId);
        FinanceLoanPayment payment = paymentsRepository.findById(paymentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Loan payment not found."));
        if (payment.getLoan() == null || !loanId.equals(payment.getLoan().getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Loan payment not found.");
        }
        loan.setRemainingAmount(nz(loan.getRemainingAmount()).add(nz(payment.getAmount())));
        if (loan.getStatus() == LoanStatus.PAID) {
            loan.setStatus(LoanStatus.ACTIVE);
        }
        paymentsRepository.delete(payment);
        loansRepository.save(loan);
    }

    private FinanceLoan findLoan(Long id) {
        return loansRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Finance loan not found."));
    }

    private void apply(FinanceLoan entity, FinanceLoanDto dto, boolean initializing) {
        String counterparty = dto.counterparty() == null ? "" : dto.counterparty().trim();
        if (counterparty.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A counterparty is required.");
        }
        if (dto.direction() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A loan direction is required.");
        }
        if (dto.principal() == null || dto.principal().compareTo(BigDecimal.valueOf(0.01)) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Principal must be greater than zero.");
        }

        BigDecimal remaining = dto.remainingAmount() == null ? dto.principal() : dto.remainingAmount();
        if (remaining.signum() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Remaining amount cannot be negative.");
        }
        if (remaining.compareTo(dto.principal()) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Remaining amount cannot exceed principal.");
        }

        entity.setDirection(dto.direction() == null ? LoanDirection.I_OWE : dto.direction());
        entity.setCounterparty(counterparty);
        entity.setPrincipal(dto.principal());
        entity.setStartDate(dto.startDate());
        entity.setDueDate(dto.dueDate());
        entity.setNotes(trimToNull(dto.notes()));

        if (initializing) {
            entity.setRemainingAmount(remaining);
            if (dto.status() != null) {
                entity.setStatus(dto.status());
            } else if (remaining.compareTo(BigDecimal.ZERO) == 0) {
                entity.setStatus(LoanStatus.PAID);
            } else {
                entity.setStatus(LoanStatus.ACTIVE);
            }
        } else {
            entity.setStatus(dto.status() == null ? entity.getStatus() : dto.status());
            if (entity.getRemainingAmount() == null) entity.setRemainingAmount(remaining);
            if (entity.getRemainingAmount().compareTo(BigDecimal.ZERO) == 0 && entity.getStatus() == LoanStatus.ACTIVE) {
                entity.setStatus(LoanStatus.PAID);
            }
        }
    }

    private BigDecimal nz(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private FinanceLoanDto toDto(FinanceLoan loan) {
        return new FinanceLoanDto(
                loan.getId(),
                loan.getDirection(),
                loan.getCounterparty(),
                loan.getPrincipal(),
                loan.getRemainingAmount(),
                loan.getStartDate(),
                loan.getDueDate(),
                loan.getStatus(),
                loan.getNotes()
        );
    }

    private FinanceLoanPaymentDto toDto(FinanceLoanPayment payment) {
        return new FinanceLoanPaymentDto(
                payment.getId(),
                payment.getLoan() == null ? null : payment.getLoan().getId(),
                payment.getDate(),
                payment.getAmount(),
                payment.getNote()
        );
    }
}
