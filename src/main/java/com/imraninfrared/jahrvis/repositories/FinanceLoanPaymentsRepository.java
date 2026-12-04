package com.imraninfrared.jahrvis.repositories;

import com.imraninfrared.jahrvis.models.finance.FinanceLoanPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FinanceLoanPaymentsRepository extends JpaRepository<FinanceLoanPayment, Long> {
    List<FinanceLoanPayment> findByLoanIdOrderByDateDescIdDesc(Long loanId);
}
