package com.imraninfrared.jahrvis.services;

import com.imraninfrared.jahrvis.dtos.shopping.ShoppingItemDto;
import com.imraninfrared.jahrvis.enums.shopping.Priority;
import com.imraninfrared.jahrvis.models.shopping.ShoppingItem;
import com.imraninfrared.jahrvis.repositories.ShoppingItemsRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class ShoppingItemServiceImpl implements ShoppingItemService {
    private final ShoppingItemsRepository _shoppingItemsRepository;

    @Override
    public List<ShoppingItemDto> getItems() {
        return _shoppingItemsRepository.findAll().stream().map(this::toDto).toList();
    }

    @Override
    public ShoppingItemDto getItem(Long id) {
        return toDto(findItem(id));
    }

    @Override
    public ShoppingItemDto addItem(ShoppingItemDto item) {
        ShoppingItem entity = new ShoppingItem();
        apply(entity, item);
        return toDto(_shoppingItemsRepository.save(entity));
    }

    @Override
    public ShoppingItemDto updateItem(Long id, ShoppingItemDto item) {
        ShoppingItem entity = findItem(id);
        apply(entity, item);
        return toDto(_shoppingItemsRepository.save(entity));
    }

    @Override
    public void deleteItem(Long id) {
        findItem(id);
        _shoppingItemsRepository.deleteById(id);
    }

    private ShoppingItem findItem(Long id) {
        return _shoppingItemsRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shopping item record not found."));
    }

    private void apply(ShoppingItem entity, ShoppingItemDto dto) {
        String title = dto.title() == null ? "" : dto.title().trim();
        if (title.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "An item title is required.");
        }
        if (dto.cost() == null || dto.cost().signum() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cost must be greater than zero.");
        }
        if (dto.eligibility() == null || dto.eligibility().signum() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Eligibility must be greater than zero.");
        }
        if (dto.eligibility().compareTo(dto.cost()) < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Eligibility must be at least the item cost."
            );
        }

        BigDecimal saved = dto.savedAmount() == null ? BigDecimal.ZERO : dto.savedAmount();
        if (saved.signum() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Saved amount cannot be negative.");
        }

        entity.setTitle(title);
        entity.setImageUrl(dto.imageUrl() == null || dto.imageUrl().isBlank() ? null : dto.imageUrl().trim());
        entity.setPriority(dto.priority() == null ? Priority.MEDIUM : dto.priority());
        entity.setCost(dto.cost());
        entity.setEligibility(dto.eligibility());
        entity.setSavedAmount(saved);
        entity.setBought(Boolean.TRUE.equals(dto.bought()));
    }

    private ShoppingItemDto toDto(ShoppingItem entity) {
        return new ShoppingItemDto(
                entity.getId(),
                entity.getImageUrl(),
                entity.getTitle(),
                entity.getPriority(),
                entity.getCost(),
                entity.getEligibility(),
                entity.getSavedAmount(),
                entity.isBought()
        );
    }
}
