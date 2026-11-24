package com.imraninfrared.jahrvis.services;

import com.imraninfrared.jahrvis.dtos.studies.ResourceDto;
import com.imraninfrared.jahrvis.dtos.studies.SubjectDto;
import com.imraninfrared.jahrvis.enums.studies.StudyStatus;
import com.imraninfrared.jahrvis.models.studies.Category;
import com.imraninfrared.jahrvis.models.studies.Resource;
import com.imraninfrared.jahrvis.models.studies.Subject;
import com.imraninfrared.jahrvis.repositories.CategoriesRepository;
import com.imraninfrared.jahrvis.repositories.SubjectsRepository;
import com.imraninfrared.jahrvis.repositories.TasksRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class SubjectServiceImpl implements SubjectService {
    private final SubjectsRepository _subjectsRepository;
    private final CategoriesRepository _categoriesRepository;
    private final TasksRepository _tasksRepository;

    @Override
    public List<SubjectDto> getSubjects() {
        return _subjectsRepository.findAll().stream().map(this::toDto).toList();
    }

    @Override
    public SubjectDto getSubject(Long id) {
        return toDto(findSubject(id));
    }

    @Override
    public SubjectDto addSubject(SubjectDto subject) {
        Subject entity = new Subject();
        apply(entity, subject);
        return toDto(_subjectsRepository.save(entity));
    }

    @Override
    public SubjectDto updateSubject(Long id, SubjectDto subject) {
        Subject entity = findSubject(id);
        apply(entity, subject);
        return toDto(_subjectsRepository.save(entity));
    }

    @Override
    public void deleteSubject(Long id) {
        findSubject(id);
        if (_tasksRepository.existsBySubjectId(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Purge blocked — clear the tasks in this subject first."
            );
        }
        _subjectsRepository.deleteById(id);
    }

    private Subject findSubject(Long id) {
        return _subjectsRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Subject record not found."));
    }

    private void apply(Subject entity, SubjectDto dto) {
        Category category = _categoriesRepository.findById(dto.categoryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category record not found."));

        entity.setCategory(category);
        entity.setTitle(dto.title().trim());
        entity.setDescription(dto.description() == null ? null : dto.description().trim());
        entity.setStatus(dto.status() == null ? StudyStatus.PLANNING : dto.status());
        entity.setResources(normalizeResources(dto.resources()));
    }

    private List<Resource> normalizeResources(List<ResourceDto> resources) {
        List<Resource> normalized = new ArrayList<>();
        if (resources == null) return normalized;

        for (ResourceDto resource : resources) {
            if (resource == null || resource.url() == null || resource.url().isBlank()) continue;
            String label = resource.label() == null ? null : resource.label().trim();
            normalized.add(new Resource(label == null || label.isEmpty() ? null : label, resource.url().trim()));
        }
        return normalized;
    }

    private SubjectDto toDto(Subject entity) {
        List<ResourceDto> resources = entity.getResources() == null
                ? List.of()
                : entity.getResources().stream()
                        .map(resource -> new ResourceDto(resource.getLabel(), resource.getUrl()))
                        .toList();

        return new SubjectDto(
                entity.getId(),
                entity.getCategory() == null ? null : entity.getCategory().getId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getStatus(),
                resources
        );
    }
}
