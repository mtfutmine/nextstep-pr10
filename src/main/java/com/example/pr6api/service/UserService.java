package com.example.pr6api.service;

import com.example.pr6api.dto.RegistrationRequest;
import com.example.pr6api.dto.UserResponse;
import com.example.pr6api.dto.UserAdminRequest;
import com.example.pr6api.entity.Company;
import com.example.pr6api.entity.Role;
import com.example.pr6api.entity.User;
import com.example.pr6api.exception.ResourceNotFoundException;
import com.example.pr6api.repository.RoleRepository;
import com.example.pr6api.repository.UserRepository;
import com.example.pr6api.repository.CompanyRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final CompanyRepository companyRepository;

    public UserService(UserRepository userRepository, RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder, CompanyRepository companyRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.companyRepository = companyRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));
        if (user.getRole() == null) {
            throw new UsernameNotFoundException("Пользователю не назначена роль");
        }
        String authority = "ROLE_" + user.getRole().getName().toUpperCase();
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword())
                .authorities(new SimpleGrantedAuthority(authority))
                .build();
    }

    @Transactional
    public void register(RegistrationRequest request) {
        String username = request.getUsername().trim();
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Пользователь с таким логином уже существует");
        }

        String requestedRole = request.getRole() == null ? "applicant" : request.getRole().toLowerCase();
        if (!requestedRole.equals("applicant") && !requestedRole.equals("employer")) {
            throw new IllegalArgumentException("Самостоятельно можно выбрать только роль соискателя или работодателя");
        }

        Role role = roleRepository.findByNameIgnoreCase(requestedRole)
                .orElseThrow(() -> new IllegalStateException("Роль " + requestedRole + " не настроена"));
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(role);
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAll() {
        return userRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public UserResponse getById(Long id) {
        return toResponse(userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found")));
    }

    @Transactional(readOnly = true)
    public UserResponse getByUsername(String username) {
        return toResponse(findByUsername(username));
    }

    @Transactional(readOnly = true)
    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Transactional(readOnly = true)
    public UserAdminRequest getAdminRequest(Long id) {
        User user = findUser(id);
        UserAdminRequest request = new UserAdminRequest();
        request.setUsername(user.getUsername());
        request.setRoleId(user.getRole() == null ? null : user.getRole().getId());
        request.setCompanyId(user.getCompany() == null ? null : user.getCompany().getId());
        request.setResumeLink(user.getResumeLink());
        return request;
    }

    @Transactional
    public void saveAdmin(Long id, UserAdminRequest request) {
        User user = id == null ? new User() : findUser(id);
        String username = request.getUsername().trim();
        userRepository.findByUsername(username)
                .filter(existing -> id == null || !existing.getId().equals(id))
                .ifPresent(existing -> { throw new IllegalArgumentException("Пользователь с таким логином уже существует"); });
        if (id == null && (request.getPassword() == null || request.getPassword().isBlank())) {
            throw new IllegalArgumentException("Для нового пользователя нужен пароль");
        }
        user.setUsername(username);
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        user.setRole(roleRepository.findById(request.getRoleId())
                .orElseThrow(() -> new ResourceNotFoundException("Role not found")));
        Company company = request.getCompanyId() == null ? null : companyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));
        user.setCompany(company);
        user.setResumeLink(request.getResumeLink());
        userRepository.save(user);
    }

    @Transactional
    public void delete(Long id) { userRepository.delete(findUser(id)); }

    private User findUser(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private UserResponse toResponse(User user) {
        String roleName = user.getRole() != null ? user.getRole().getName() : null;
        String companyName = user.getCompany() != null ? user.getCompany().getName() : null;
        return new UserResponse(user.getId(), user.getUsername(), roleName, companyName, user.getResumeLink());
    }
}
