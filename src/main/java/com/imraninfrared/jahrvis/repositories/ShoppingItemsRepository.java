package com.imraninfrared.jahrvis.repositories;

import com.imraninfrared.jahrvis.models.shopping.ShoppingItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ShoppingItemsRepository extends JpaRepository<ShoppingItem, Long> {
}
