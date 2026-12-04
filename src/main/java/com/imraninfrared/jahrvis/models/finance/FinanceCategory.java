package com.imraninfrared.jahrvis.models.finance;

import com.imraninfrared.jahrvis.enums.finance.FinanceCategoryKind;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Table(name = "finance_categories")
@AllArgsConstructor
@NoArgsConstructor
public class FinanceCategory {
    @Id
    @GeneratedValue
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private FinanceCategoryKind kind = FinanceCategoryKind.EXPENSE;

    private boolean archived;
}
