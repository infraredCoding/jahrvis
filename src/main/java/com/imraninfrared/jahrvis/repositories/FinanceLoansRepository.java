package com.imraninfrared.jahrvis.repositories;

import com.imraninfrared.jahrvis.models.finance.FinanceLoan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FinanceLoansRepository extends JpaRepository<FinanceLoan, Long> {
}
