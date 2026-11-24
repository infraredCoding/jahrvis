package com.imraninfrared.jahrvis.models.shopping;

import com.imraninfrared.jahrvis.enums.shopping.Priority;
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
@Table(name = "shopping_items")
@AllArgsConstructor
@NoArgsConstructor
public class ShoppingItem {
    @Id
    @GeneratedValue
    private Long id;

    @Column(length = 2048)
    private String imageUrl;

    private String title;

    @Enumerated(EnumType.STRING)
    private Priority priority = Priority.MEDIUM;

    @Column(precision = 12, scale = 2)
    private BigDecimal cost;

    @Column(precision = 12, scale = 2)
    private BigDecimal eligibility;

    @Column(precision = 12, scale = 2)
    private BigDecimal savedAmount = BigDecimal.ZERO;

    private boolean bought;
}
