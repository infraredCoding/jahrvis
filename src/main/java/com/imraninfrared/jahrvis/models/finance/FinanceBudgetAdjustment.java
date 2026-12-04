package com.imraninfrared.jahrvis.models.finance;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@Table(
        name = "finance_budget_adjustments",
        uniqueConstraints = @UniqueConstraint(columnNames = {"budget_id", "source_period_start"})
)
@AllArgsConstructor
@NoArgsConstructor
public class FinanceBudgetAdjustment {
    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "budget_id")
    private FinanceBudget budget;

    private LocalDate sourcePeriodStart;

    private LocalDate targetPeriodStart;

    @Column(precision = 12, scale = 2)
    private BigDecimal amount = BigDecimal.ZERO;
}
