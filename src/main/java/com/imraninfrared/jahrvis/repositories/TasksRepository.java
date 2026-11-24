package com.imraninfrared.jahrvis.repositories;

import com.imraninfrared.jahrvis.models.studies.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TasksRepository extends JpaRepository<Task, Long> {
    boolean existsBySubjectId(Long subjectId);
}
