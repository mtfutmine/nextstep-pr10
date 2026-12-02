package com.example.pr6api.service;

import com.example.pr6api.dto.InternshipRequest;
import com.example.pr6api.dto.InternshipResponse;
import com.example.pr6api.entity.City;
import com.example.pr6api.entity.Company;
import com.example.pr6api.entity.Direction;
import com.example.pr6api.entity.Internship;
import com.example.pr6api.exception.ResourceNotFoundException;
import com.example.pr6api.repository.CityRepository;
import com.example.pr6api.repository.CompanyRepository;
import com.example.pr6api.repository.DirectionRepository;
import com.example.pr6api.repository.InternshipRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InternshipService {

    private final InternshipRepository internshipRepository;
    private final CompanyRepository companyRepository;
    private final CityRepository cityRepository;
    private final DirectionRepository directionRepository;

    public InternshipService(InternshipRepository internshipRepository, CompanyRepository companyRepository,
                             CityRepository cityRepository, DirectionRepository directionRepository) {
        this.internshipRepository = internshipRepository;
        this.companyRepository = companyRepository;
        this.cityRepository = cityRepository;
        this.directionRepository = directionRepository;
    }

    @Transactional(readOnly = true)
    public List<InternshipResponse> getAll() {
        return internshipRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public InternshipResponse getById(Long id) {
        return toResponse(findInternship(id));
    }

    @Transactional(readOnly = true)
    public InternshipRequest getRequestById(Long id) {
        Internship internship = findInternship(id);
        return new InternshipRequest(internship.getTitle(), internship.getCompany().getId(),
                internship.getCity().getId(), internship.getDirection().getId(),
                internship.getSalary(), internship.getDescription());
    }

    @Transactional
    public InternshipResponse create(InternshipRequest request) {
        Internship internship = new Internship();
        applyRequest(internship, request);
        return toResponse(internshipRepository.save(internship));
    }

    @Transactional
    public InternshipResponse update(Long id, InternshipRequest request) {
        Internship internship = findInternship(id);
        applyRequest(internship, request);
        return toResponse(internshipRepository.save(internship));
    }

    @Transactional
    public void delete(Long id) {
        internshipRepository.delete(findInternship(id));
    }

    private void applyRequest(Internship internship, InternshipRequest request) {
        Company company = companyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));
        City city = cityRepository.findById(request.getCityId())
                .orElseThrow(() -> new ResourceNotFoundException("City not found"));
        Direction direction = directionRepository.findById(request.getDirectionId())
                .orElseThrow(() -> new ResourceNotFoundException("Direction not found"));
        internship.setTitle(request.getTitle());
        internship.setCompany(company);
        internship.setCity(city);
        internship.setDirection(direction);
        internship.setSalary(request.getSalary());
        internship.setDescription(request.getDescription());
    }

    private Internship findInternship(Long id) {
        return internshipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Internship not found"));
    }

    private InternshipResponse toResponse(Internship internship) {
        return new InternshipResponse(internship.getId(), internship.getTitle(),
                internship.getCompany().getName(), internship.getCity().getName(),
                internship.getDirection().getName(), internship.getSalary(), internship.getDescription());
    }
}
