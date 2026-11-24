package com.imraninfrared.jahrvis.repositories;

import com.imraninfrared.jahrvis.models.studies.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SubjectsRepository extends JpaRepository<Subject, Long> {
    boolean existsByCategoryId(Long categoryId);
}
