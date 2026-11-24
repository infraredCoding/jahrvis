package com.imraninfrared.jahrvis.services;

import com.imraninfrared.jahrvis.dtos.shopping.ShoppingItemDto;
import com.imraninfrared.jahrvis.enums.shopping.Priority;
import com.imraninfrared.jahrvis.repositories.ShoppingItemsRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShoppingItemServiceTests {
    @Mock
    private ShoppingItemsRepository shoppingItemsRepository;

    @InjectMocks
    private ShoppingItemServiceImpl service;

    @Test
    void newItemDefaultsToMediumPriorityZeroSavedAndNotBought() {
        when(shoppingItemsRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        ShoppingItemDto result = service.addItem(item(
                null, null, "Mac Mini", null,
                new BigDecimal("899.00"), new BigDecimal("1500.00"), null, null
        ));

        assertEquals(Priority.MEDIUM, result.priority());
        assertEquals(0, BigDecimal.ZERO.compareTo(result.savedAmount()));
        assertFalse(result.bought());
        assertNull(result.imageUrl());
        assertEquals("Mac Mini", result.title());
    }

    @Test
    void blankImageUrlIsStoredAsNull() {
        when(shoppingItemsRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        ShoppingItemDto result = service.addItem(item(
                null, "   ", "GPU", Priority.HIGH,
                new BigDecimal("1200.00"), new BigDecimal("2000.00"),
                new BigDecimal("500.00"), true
        ));

        assertNull(result.imageUrl());
        assertEquals("GPU", result.title());
        assertEquals(Priority.HIGH, result.priority());
        assertEquals(0, new BigDecimal("2000.00").compareTo(result.eligibility()));
    }

    @Test
    void eligibilityBelowCostIsRejected() {
        assertThrows(ResponseStatusException.class, () -> service.addItem(item(
                null, null, "Cheap find", Priority.LOW,
                new BigDecimal("500.00"), new BigDecimal("400.00"), null, null
        )));
    }

    @Test
    void negativeSavedAmountIsRejected() {
        assertThrows(ResponseStatusException.class, () -> service.addItem(item(
                null, null, "GPU", Priority.HIGH,
                new BigDecimal("500.00"), new BigDecimal("1000.00"),
                new BigDecimal("-1.00"), null
        )));
    }

    @Test
    void updateMissingItemThrows() {
        when(shoppingItemsRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> service.updateItem(99L, item(
                99L, null, "GPU", Priority.HIGH,
                new BigDecimal("500.00"), new BigDecimal("1000.00"), null, null
        )));
    }

    @Test
    void deleteMissingItemThrows() {
        when(shoppingItemsRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> service.deleteItem(99L));
    }

    private ShoppingItemDto item(Long id, String imageUrl, String title, Priority priority,
                                 BigDecimal cost, BigDecimal eligibility, BigDecimal saved, Boolean bought) {
        return new ShoppingItemDto(id, imageUrl, title, priority, cost, eligibility, saved, bought);
    }
}
