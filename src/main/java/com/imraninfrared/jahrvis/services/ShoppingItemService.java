package com.imraninfrared.jahrvis.services;

import com.imraninfrared.jahrvis.dtos.shopping.ShoppingItemDto;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public interface ShoppingItemService {
    List<ShoppingItemDto> getItems();

    ShoppingItemDto getItem(Long id);

    ShoppingItemDto addItem(ShoppingItemDto item);

    ShoppingItemDto updateItem(Long id, ShoppingItemDto item);

    void deleteItem(Long id);
}
