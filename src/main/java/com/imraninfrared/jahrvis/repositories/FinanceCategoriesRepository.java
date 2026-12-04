package com.imraninfrared.jahrvis.repositories;

import com.imraninfrared.jahrvis.models.finance.FinanceCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FinanceCategoriesRepository extends JpaRepository<FinanceCategory, Long> {
}
