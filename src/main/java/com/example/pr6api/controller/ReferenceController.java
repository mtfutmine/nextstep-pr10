package com.example.pr6api.controller;

import com.example.pr6api.dto.CompanyRequest;
import com.example.pr6api.dto.NamedEntityRequest;
import com.example.pr6api.entity.City;
import com.example.pr6api.entity.Company;
import com.example.pr6api.entity.Direction;
import com.example.pr6api.entity.Role;
import com.example.pr6api.service.ReferenceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reference")
@PreAuthorize("hasAnyRole('APPLICANT', 'EMPLOYER', 'ADMIN')")
@Tag(name = "Reference data", description = "Справочники (города, направления, компании)")
public class ReferenceController {
    private final ReferenceService referenceService;

    public ReferenceController(ReferenceService referenceService) { this.referenceService = referenceService; }

    @GetMapping("/cities")
    @Operation(summary = "Список городов")
    public List<City> getCities() { return referenceService.getCities(); }

    @GetMapping("/directions")
    @Operation(summary = "Список направлений")
    public List<Direction> getDirections() { return referenceService.getDirections(); }

    @GetMapping("/companies")
    @Operation(summary = "Список компаний")
    public List<Company> getCompanies() { return referenceService.getCompanies(); }

    @GetMapping("/roles")
    @Operation(summary = "Список ролей")
    public List<Role> getRoles() { return referenceService.getRoles(); }

    @PostMapping("/cities") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.CREATED)
    public void createCity(@Valid @RequestBody NamedEntityRequest request) { referenceService.saveCity(null, request); }
    @PutMapping("/cities/{id}") @PreAuthorize("hasRole('ADMIN')")
    public void updateCity(@PathVariable Long id, @Valid @RequestBody NamedEntityRequest request) { referenceService.saveCity(id, request); }
    @DeleteMapping("/cities/{id}") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCity(@PathVariable Long id) { referenceService.deleteCity(id); }

    @PostMapping("/directions") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.CREATED)
    public void createDirection(@Valid @RequestBody NamedEntityRequest request) { referenceService.saveDirection(null, request); }
    @PutMapping("/directions/{id}") @PreAuthorize("hasRole('ADMIN')")
    public void updateDirection(@PathVariable Long id, @Valid @RequestBody NamedEntityRequest request) { referenceService.saveDirection(id, request); }
    @DeleteMapping("/directions/{id}") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDirection(@PathVariable Long id) { referenceService.deleteDirection(id); }

    @PostMapping("/companies") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.CREATED)
    public void createCompany(@Valid @RequestBody CompanyRequest request) { referenceService.saveCompany(null, request); }
    @PutMapping("/companies/{id}") @PreAuthorize("hasRole('ADMIN')")
    public void updateCompany(@PathVariable Long id, @Valid @RequestBody CompanyRequest request) { referenceService.saveCompany(id, request); }
    @DeleteMapping("/companies/{id}") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCompany(@PathVariable Long id) { referenceService.deleteCompany(id); }

    @PostMapping("/roles") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.CREATED)
    public void createRole(@Valid @RequestBody NamedEntityRequest request) { referenceService.saveRole(null, request); }
    @PutMapping("/roles/{id}") @PreAuthorize("hasRole('ADMIN')")
    public void updateRole(@PathVariable Long id, @Valid @RequestBody NamedEntityRequest request) { referenceService.saveRole(id, request); }
    @DeleteMapping("/roles/{id}") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRole(@PathVariable Long id) { referenceService.deleteRole(id); }
}
