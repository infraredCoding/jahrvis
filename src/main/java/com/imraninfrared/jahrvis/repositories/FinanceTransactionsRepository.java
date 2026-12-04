package com.imraninfrared.jahrvis.repositories;

import com.imraninfrared.jahrvis.enums.finance.TransactionType;
import com.imraninfrared.jahrvis.models.finance.FinanceTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;

@Repository
public interface FinanceTransactionsRepository extends JpaRepository<FinanceTransaction, Long> {
    boolean existsByAccountIdOrToAccountId(Long accountId, Long toAccountId);

    boolean existsByCategoryId(Long categoryId);

    @Query("""
            select coalesce(sum(t.amount), 0)
            from FinanceTransaction t
            where t.type = :type
              and t.date >= :start
              and t.date < :end
            """)
    BigDecimal sumAmountByTypeAndDateRange(
            @Param("type") TransactionType type,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end
    );

    @Query("""
            select coalesce(sum(case
                when t.type = com.imraninfrared.jahrvis.enums.finance.TransactionType.INCOME then t.amount
                when t.type = com.imraninfrared.jahrvis.enums.finance.TransactionType.EXPENSE then -t.amount
                when t.type = com.imraninfrared.jahrvis.enums.finance.TransactionType.TRANSFER and t.account.id = :accountId then -t.amount
                when t.type = com.imraninfrared.jahrvis.enums.finance.TransactionType.TRANSFER and t.toAccount.id = :accountId then t.amount
                else 0
            end), 0)
            from FinanceTransaction t
            where t.account.id = :accountId or t.toAccount.id = :accountId
            """)
    BigDecimal netEffectForAccount(@Param("accountId") Long accountId);
}
