package com.imraninfrared.jahrvis.repositories;

import com.imraninfrared.jahrvis.models.finance.FinanceBudgetAdjustment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface FinanceBudgetAdjustmentsRepository extends JpaRepository<FinanceBudgetAdjustment, Long> {
    void deleteByBudgetId(Long budgetId);

    Optional<FinanceBudgetAdjustment> findByBudgetIdAndSourcePeriodStart(Long budgetId, LocalDate sourcePeriodStart);

    Optional<FinanceBudgetAdjustment> findByBudgetIdAndTargetPeriodStart(Long budgetId, LocalDate targetPeriodStart);
}
