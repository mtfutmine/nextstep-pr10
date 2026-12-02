package com.example.pr6api.controller;

import com.example.pr6api.dto.InternshipRequest;
import com.example.pr6api.dto.InternshipResponse;
import com.example.pr6api.service.InternshipService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/internships")
@Tag(name = "Internships", description = "Управление стажировками")
public class InternshipController {
    private final InternshipService internshipService;

    public InternshipController(InternshipService internshipService) { this.internshipService = internshipService; }

    @GetMapping
    @PreAuthorize("hasAnyRole('APPLICANT', 'EMPLOYER', 'ADMIN')")
    @Operation(summary = "Получить список всех стажировок")
    public List<InternshipResponse> getAll() { return internshipService.getAll(); }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('APPLICANT', 'EMPLOYER', 'ADMIN')")
    @Operation(summary = "Получить стажировку по ID")
    public InternshipResponse getById(@PathVariable Long id) { return internshipService.getById(id); }

    @PostMapping
    @PreAuthorize("hasAnyRole('EMPLOYER', 'ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создать новую стажировку")
    public InternshipResponse create(@Valid @RequestBody InternshipRequest request) {
        return internshipService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('EMPLOYER', 'ADMIN')")
    @Operation(summary = "Обновить стажировку")
    public InternshipResponse update(@PathVariable Long id, @Valid @RequestBody InternshipRequest request) {
        return internshipService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('EMPLOYER', 'ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить стажировку")
    public void delete(@PathVariable Long id) { internshipService.delete(id); }
}
