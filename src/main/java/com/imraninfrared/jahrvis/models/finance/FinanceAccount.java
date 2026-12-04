package com.imraninfrared.jahrvis.models.finance;

import com.imraninfrared.jahrvis.enums.finance.AccountType;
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
@Table(name = "finance_accounts")
@AllArgsConstructor
@NoArgsConstructor
public class FinanceAccount {
    @Id
    @GeneratedValue
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private AccountType type = AccountType.BANK;

    private String institution;

    @Column(length = 64)
    private String accountNumber;

    @Column(precision = 12, scale = 2)
    private BigDecimal startingBalance = BigDecimal.ZERO;

    @Column(precision = 12, scale = 2)
    private BigDecimal currentBalance = BigDecimal.ZERO;

    @Column(length = 2000)
    private String notes;

    private boolean archived;
}
