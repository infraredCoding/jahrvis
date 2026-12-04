package com.imraninfrared.jahrvis.models.finance;

import com.imraninfrared.jahrvis.enums.finance.LoanDirection;
import com.imraninfrared.jahrvis.enums.finance.LoanStatus;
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
import java.time.LocalDate;

@Data
@Entity
@Table(name = "finance_loans")
@AllArgsConstructor
@NoArgsConstructor
public class FinanceLoan {
    @Id
    @GeneratedValue
    private Long id;

    @Enumerated(EnumType.STRING)
    private LoanDirection direction = LoanDirection.I_OWE;

    private String counterparty;

    @Column(precision = 12, scale = 2)
    private BigDecimal principal = BigDecimal.ZERO;

    @Column(precision = 12, scale = 2)
    private BigDecimal remainingAmount = BigDecimal.ZERO;

    private LocalDate startDate;

    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    private LoanStatus status = LoanStatus.ACTIVE;

    @Column(length = 2000)
    private String notes;
}
