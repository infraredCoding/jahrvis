package com.imraninfrared.jahrvis.repositories;

import com.imraninfrared.jahrvis.models.studies.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoriesRepository extends JpaRepository<Category, Long> {
}
