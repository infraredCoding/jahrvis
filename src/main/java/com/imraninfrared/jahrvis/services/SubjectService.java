package com.imraninfrared.jahrvis.services;

import com.imraninfrared.jahrvis.dtos.studies.SubjectDto;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public interface SubjectService {
    List<SubjectDto> getSubjects();

    SubjectDto getSubject(Long id);

    SubjectDto addSubject(SubjectDto subject);

    SubjectDto updateSubject(Long id, SubjectDto subject);

    void deleteSubject(Long id);
}
