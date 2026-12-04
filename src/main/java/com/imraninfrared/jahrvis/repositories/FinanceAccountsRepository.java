package com.imraninfrared.jahrvis.repositories;

import com.imraninfrared.jahrvis.models.finance.FinanceAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FinanceAccountsRepository extends JpaRepository<FinanceAccount, Long> {
}
