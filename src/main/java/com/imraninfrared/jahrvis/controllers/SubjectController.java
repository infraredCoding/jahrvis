package com.imraninfrared.jahrvis.controllers;

import com.imraninfrared.jahrvis.dtos.studies.SubjectDto;
import com.imraninfrared.jahrvis.services.SubjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/subjects")
@RequiredArgsConstructor
public class SubjectController {
    private final SubjectService _subjectService;

    @GetMapping
    public ResponseEntity<List<SubjectDto>> getSubjects() {
        return new ResponseEntity<>(_subjectService.getSubjects(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SubjectDto> getSubject(@PathVariable Long id) {
        return ResponseEntity.ok(_subjectService.getSubject(id));
    }

    @PostMapping
    public ResponseEntity<SubjectDto> addSubject(@Valid @RequestBody SubjectDto subject) {
        return new ResponseEntity<>(_subjectService.addSubject(subject), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SubjectDto> updateSubject(@PathVariable Long id, @Valid @RequestBody SubjectDto subject) {
        return ResponseEntity.ok(_subjectService.updateSubject(id, subject));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSubject(@PathVariable Long id) {
        _subjectService.deleteSubject(id);
        return ResponseEntity.noContent().build();
    }
}
