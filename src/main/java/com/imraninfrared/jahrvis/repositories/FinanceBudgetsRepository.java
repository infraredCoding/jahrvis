package com.imraninfrared.jahrvis.repositories;

import com.imraninfrared.jahrvis.models.finance.FinanceBudget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FinanceBudgetsRepository extends JpaRepository<FinanceBudget, Long> {
}
