package com.imraninfrared.jahrvis.controllers;

import com.imraninfrared.jahrvis.dtos.shopping.ShoppingItemDto;
import com.imraninfrared.jahrvis.services.ShoppingItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/shopping-items")
@RequiredArgsConstructor
public class ShoppingItemController {
    private final ShoppingItemService _shoppingItemService;

    @GetMapping
    public ResponseEntity<List<ShoppingItemDto>> getItems() {
        return new ResponseEntity<>(_shoppingItemService.getItems(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ShoppingItemDto> getItem(@PathVariable Long id) {
        return ResponseEntity.ok(_shoppingItemService.getItem(id));
    }

    @PostMapping
    public ResponseEntity<ShoppingItemDto> addItem(@Valid @RequestBody ShoppingItemDto item) {
        return new ResponseEntity<>(_shoppingItemService.addItem(item), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ShoppingItemDto> updateItem(@PathVariable Long id, @Valid @RequestBody ShoppingItemDto item) {
        return ResponseEntity.ok(_shoppingItemService.updateItem(id, item));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long id) {
        _shoppingItemService.deleteItem(id);
        return ResponseEntity.noContent().build();
    }
}
