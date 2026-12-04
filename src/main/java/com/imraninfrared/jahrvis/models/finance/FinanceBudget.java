package com.imraninfrared.jahrvis.models.finance;

import com.imraninfrared.jahrvis.enums.finance.BudgetPeriodType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Entity
@Table(name = "finance_budgets")
@AllArgsConstructor
@NoArgsConstructor
public class FinanceBudget {
    @Id
    @GeneratedValue
    private Long id;

    @Column(length = 120)
    private String name;

    @Enumerated(EnumType.STRING)
    private BudgetPeriodType periodType = BudgetPeriodType.MONTHLY;

    @Column(precision = 12, scale = 2)
    private BigDecimal limitAmount = BigDecimal.ZERO;

    private boolean carryForwardEnabled;

    @Column(length = 2000)
    private String notes;

    // Legacy column retained for databases created by the old per-period budget model.
    // Hibernate's ddl-auto=update does not remove it, and it is still NOT NULL.
    @Column(name = "carry_forward_applied", nullable = false)
    private boolean legacyCarryForwardApplied;
}
