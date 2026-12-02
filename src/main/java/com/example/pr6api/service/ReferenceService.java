package com.example.pr6api.service;

import com.example.pr6api.dto.CompanyRequest;
import com.example.pr6api.dto.NamedEntityRequest;
import com.example.pr6api.entity.City;
import com.example.pr6api.entity.Company;
import com.example.pr6api.entity.Direction;
import com.example.pr6api.entity.Role;
import com.example.pr6api.repository.CityRepository;
import com.example.pr6api.repository.CompanyRepository;
import com.example.pr6api.repository.DirectionRepository;
import com.example.pr6api.repository.RoleRepository;
import com.example.pr6api.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReferenceService {

    private final CityRepository cityRepository;
    private final DirectionRepository directionRepository;
    private final CompanyRepository companyRepository;
    private final RoleRepository roleRepository;

    public ReferenceService(CityRepository cityRepository, DirectionRepository directionRepository,
                            CompanyRepository companyRepository, RoleRepository roleRepository) {
        this.cityRepository = cityRepository;
        this.directionRepository = directionRepository;
        this.companyRepository = companyRepository;
        this.roleRepository = roleRepository;
    }

    @Transactional(readOnly = true)
    public List<City> getCities() { return cityRepository.findAll(); }

    @Transactional(readOnly = true)
    public List<Direction> getDirections() { return directionRepository.findAll(); }

    @Transactional(readOnly = true)
    public List<Company> getCompanies() { return companyRepository.findAll(); }

    @Transactional(readOnly = true)
    public List<Role> getRoles() { return roleRepository.findAll(); }

    @Transactional(readOnly = true)
    public NamedEntityRequest getCityRequest(Long id) { return new NamedEntityRequest(findCity(id).getName()); }

    @Transactional
    public void saveCity(Long id, NamedEntityRequest request) {
        City city = id == null ? new City() : findCity(id);
        city.setName(request.getName().trim());
        cityRepository.save(city);
    }

    @Transactional
    public void deleteCity(Long id) { cityRepository.delete(findCity(id)); }

    @Transactional(readOnly = true)
    public NamedEntityRequest getDirectionRequest(Long id) { return new NamedEntityRequest(findDirection(id).getName()); }

    @Transactional
    public void saveDirection(Long id, NamedEntityRequest request) {
        Direction direction = id == null ? new Direction() : findDirection(id);
        direction.setName(request.getName().trim());
        directionRepository.save(direction);
    }

    @Transactional
    public void deleteDirection(Long id) { directionRepository.delete(findDirection(id)); }

    @Transactional(readOnly = true)
    public CompanyRequest getCompanyRequest(Long id) {
        Company company = findCompany(id);
        return new CompanyRequest(company.getName(), company.getCity() == null ? null : company.getCity().getId());
    }

    @Transactional
    public void saveCompany(Long id, CompanyRequest request) {
        Company company = id == null ? new Company() : findCompany(id);
        company.setName(request.getName().trim());
        company.setCity(findCity(request.getCityId()));
        companyRepository.save(company);
    }

    @Transactional
    public void deleteCompany(Long id) { companyRepository.delete(findCompany(id)); }

    @Transactional(readOnly = true)
    public NamedEntityRequest getRoleRequest(Long id) { return new NamedEntityRequest(findRole(id).getName()); }

    @Transactional
    public void saveRole(Long id, NamedEntityRequest request) {
        Role role = id == null ? new Role() : findRole(id);
        role.setName(request.getName().trim().toLowerCase());
        roleRepository.save(role);
    }

    @Transactional
    public void deleteRole(Long id) { roleRepository.delete(findRole(id)); }

    private City findCity(Long id) {
        return cityRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("City not found"));
    }

    private Direction findDirection(Long id) {
        return directionRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Direction not found"));
    }

    private Company findCompany(Long id) {
        return companyRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Company not found"));
    }

    private Role findRole(Long id) {
        return roleRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Role not found"));
    }
}
