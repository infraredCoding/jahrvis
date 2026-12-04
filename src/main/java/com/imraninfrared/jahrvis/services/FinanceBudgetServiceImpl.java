package com.imraninfrared.jahrvis.services;

import com.imraninfrared.jahrvis.dtos.finance.FinanceBudgetDto;
import com.imraninfrared.jahrvis.enums.finance.BudgetPeriodType;
import com.imraninfrared.jahrvis.enums.finance.TransactionType;
import com.imraninfrared.jahrvis.models.finance.FinanceBudget;
import com.imraninfrared.jahrvis.models.finance.FinanceBudgetAdjustment;
import com.imraninfrared.jahrvis.repositories.FinanceBudgetAdjustmentsRepository;
import com.imraninfrared.jahrvis.repositories.FinanceBudgetsRepository;
import com.imraninfrared.jahrvis.repositories.FinanceTransactionsRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class FinanceBudgetServiceImpl implements FinanceBudgetService {
    private final FinanceBudgetsRepository budgetsRepository;
    private final FinanceBudgetAdjustmentsRepository adjustmentsRepository;
    private final FinanceTransactionsRepository transactionsRepository;

    @Override
    public List<FinanceBudgetDto> getBudgets(BudgetPeriodType periodType, LocalDate date) {
        List<FinanceBudget> budgets = budgetsRepository.findAll();
        budgets.forEach(this::normalizeLegacyBudget);

        return budgets.stream()
                .filter(b -> periodType == null || b.getPeriodType() == periodType)
                .sorted(Comparator
                        .comparing(FinanceBudget::getName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                        .thenComparing(b -> b.getId(), Comparator.nullsLast(Long::compareTo)))
                .map(b -> toDto(b, date))
                .toList();
    }

    @Override
    public FinanceBudgetDto getBudget(Long id, LocalDate date) {
        FinanceBudget budget = findBudget(id);
        normalizeLegacyBudget(budget);
        return toDto(budget, date);
    }

    @Override
    public FinanceBudgetDto addBudget(FinanceBudgetDto dto) {
        FinanceBudget entity = new FinanceBudget();
        apply(entity, dto);
        return toDto(budgetsRepository.save(entity), null);
    }

    @Override
    public FinanceBudgetDto updateBudget(Long id, FinanceBudgetDto dto) {
        FinanceBudget entity = findBudget(id);
        apply(entity, dto);
        return toDto(budgetsRepository.save(entity), null);
    }

    @Override
    public void deleteBudget(Long id) {
        findBudget(id);
        adjustmentsRepository.deleteByBudgetId(id);
        budgetsRepository.deleteById(id);
    }

    @Override
    public FinanceBudgetDto carryForward(Long id, LocalDate periodStart) {
        FinanceBudget budget = findBudget(id);
        normalizeLegacyBudget(budget);

        if (budget.getPeriodType() != BudgetPeriodType.MONTHLY) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Carry-forward is only available for monthly budgets.");
        }
        if (!budget.isCarryForwardEnabled()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Carry-forward is not enabled for this budget.");
        }

        LocalDate sourcePeriodStart = normalize(BudgetPeriodType.MONTHLY, periodStart);
        if (adjustmentsRepository.findByBudgetIdAndSourcePeriodStart(id, sourcePeriodStart).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Carry-forward has already been applied for this month.");
        }

        BigDecimal overspent = calculate(budget, sourcePeriodStart).overspent();
        if (overspent.signum() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Budget is not overspent for this month.");
        }

        FinanceBudgetAdjustment adjustment = new FinanceBudgetAdjustment();
        adjustment.setBudget(budget);
        adjustment.setSourcePeriodStart(sourcePeriodStart);
        adjustment.setTargetPeriodStart(sourcePeriodStart.plusMonths(1));
        adjustment.setAmount(overspent.negate());
        adjustmentsRepository.save(adjustment);

        return toDto(budget, sourcePeriodStart);
    }

    private FinanceBudget findBudget(Long id) {
        return budgetsRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Finance budget not found."));
    }

    private void apply(FinanceBudget entity, FinanceBudgetDto dto) {
        String name = trimToNull(dto.name());
        if (name == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A budget name is required.");
        }
        if (dto.periodType() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A budget period type is required.");
        }
        if (dto.limitAmount() == null || dto.limitAmount().signum() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Limit amount cannot be negative.");
        }

        boolean carryForwardEnabled = Boolean.TRUE.equals(dto.carryForwardEnabled());
        if (dto.periodType() == BudgetPeriodType.WEEKLY && carryForwardEnabled) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Carry-forward is only available for monthly budgets.");
        }

        entity.setName(name);
        entity.setPeriodType(dto.periodType());
        entity.setLimitAmount(dto.limitAmount());
        entity.setCarryForwardEnabled(carryForwardEnabled);
        entity.setNotes(trimToNull(dto.notes()));
    }

    private void normalizeLegacyBudget(FinanceBudget budget) {
        boolean changed = false;

        if (budget.getPeriodType() == null) {
            budget.setPeriodType(BudgetPeriodType.MONTHLY);
            changed = true;
        }
        if (budget.getLimitAmount() == null) {
            budget.setLimitAmount(BigDecimal.ZERO);
            changed = true;
        }

        String name = trimToNull(budget.getName());
        if (name == null) {
            budget.setName(defaultName(budget.getPeriodType()));
            changed = true;
        } else if (!name.equals(budget.getName())) {
            budget.setName(name);
            changed = true;
        }

        if (budget.getPeriodType() == BudgetPeriodType.WEEKLY && budget.isCarryForwardEnabled()) {
            budget.setCarryForwardEnabled(false);
            changed = true;
        }

        if (changed) {
            budgetsRepository.save(budget);
        }
    }

    private String defaultName(BudgetPeriodType periodType) {
        return periodType == BudgetPeriodType.WEEKLY ? "Weekly Budget" : "Monthly Budget";
    }

    private LocalDate normalize(BudgetPeriodType periodType, LocalDate date) {
        LocalDate effective = date == null ? LocalDate.now() : date;
        if (periodType == BudgetPeriodType.WEEKLY) {
            return effective.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        }
        return effective.withDayOfMonth(1);
    }

    private BigDecimal spentFor(FinanceBudget budget, LocalDate periodStart) {
        LocalDate end = budget.getPeriodType() == BudgetPeriodType.MONTHLY
                ? periodStart.plusMonths(1)
                : periodStart.plusWeeks(1);
        return nz(transactionsRepository.sumAmountByTypeAndDateRange(TransactionType.EXPENSE, periodStart, end));
    }

    private BigDecimal carryIn(FinanceBudget budget, LocalDate periodStart) {
        if (budget.getId() == null || budget.getPeriodType() != BudgetPeriodType.MONTHLY) {
            return BigDecimal.ZERO;
        }
        return adjustmentsRepository.findByBudgetIdAndTargetPeriodStart(budget.getId(), periodStart)
                .map(a -> nz(a.getAmount()))
                .orElse(BigDecimal.ZERO);
    }

    private BudgetCalculation calculate(FinanceBudget budget, LocalDate periodStart) {
        BigDecimal spent = spentFor(budget, periodStart);
        BigDecimal carriedOverAdjustment = carryIn(budget, periodStart);
        BigDecimal effectiveLimit = nz(budget.getLimitAmount()).add(carriedOverAdjustment);
        BigDecimal overspent = spent.subtract(effectiveLimit);
        if (overspent.signum() < 0) {
            overspent = BigDecimal.ZERO;
        }
        return new BudgetCalculation(spent, carriedOverAdjustment, effectiveLimit, overspent);
    }

    private FinanceBudgetDto toDto(FinanceBudget budget, LocalDate date) {
        LocalDate periodStart = normalize(budget.getPeriodType(), date);
        BudgetCalculation calculation = calculate(budget, periodStart);

        boolean canCarryForward = budget.getPeriodType() == BudgetPeriodType.MONTHLY
                && budget.isCarryForwardEnabled()
                && calculation.overspent().signum() > 0
                && budget.getId() != null
                && adjustmentsRepository.findByBudgetIdAndSourcePeriodStart(budget.getId(), periodStart).isEmpty();

        return new FinanceBudgetDto(
                budget.getId(),
                budget.getName(),
                budget.getPeriodType(),
                budget.getLimitAmount(),
                budget.isCarryForwardEnabled(),
                budget.getNotes(),
                periodStart,
                calculation.carriedOverAdjustment(),
                calculation.spent(),
                calculation.effectiveLimit(),
                calculation.effectiveLimit().subtract(calculation.spent()),
                calculation.overspent(),
                canCarryForward
        );
    }

    private BigDecimal nz(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private record BudgetCalculation(
            BigDecimal spent,
            BigDecimal carriedOverAdjustment,
            BigDecimal effectiveLimit,
            BigDecimal overspent
    ) {
    }
}
