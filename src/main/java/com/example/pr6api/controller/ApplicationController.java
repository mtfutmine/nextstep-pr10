package com.example.pr6api.controller;

import com.example.pr6api.dto.ApplicationRequest;
import com.example.pr6api.dto.ApplicationResponse;
import com.example.pr6api.dto.ApplicationAdminRequest;
import com.example.pr6api.service.ApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
@Tag(name = "Applications", description = "Управление заявками на стажировки")
public class ApplicationController {
    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) { this.applicationService = applicationService; }

    @GetMapping
    @PreAuthorize("hasAnyRole('EMPLOYER', 'ADMIN')")
    @Operation(summary = "Получить все заявки")
    public List<ApplicationResponse> getAll() { return applicationService.getAll(); }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('EMPLOYER', 'ADMIN')")
    @Operation(summary = "Получить заявку по ID")
    public ApplicationResponse getById(@PathVariable Long id) { return applicationService.getById(id); }

    @PostMapping
    @PreAuthorize("hasAnyRole('APPLICANT', 'ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Подать новую заявку")
    public ApplicationResponse create(@Valid @RequestBody ApplicationRequest request) {
        return applicationService.create(request);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('EMPLOYER', 'ADMIN')")
    @Operation(summary = "Изменить статус заявки")
    public ApplicationResponse updateStatus(@PathVariable Long id, @RequestParam String status) {
        return applicationService.updateStatus(id, status);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Полностью изменить заявку")
    public void update(@PathVariable Long id, @Valid @RequestBody ApplicationAdminRequest request) {
        applicationService.saveAdmin(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('APPLICANT', 'ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Отменить заявку (удалить)")
    public void delete(@PathVariable Long id) { applicationService.delete(id); }
}
