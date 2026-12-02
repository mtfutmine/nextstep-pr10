package com.example.pr6api.service;

import com.example.pr6api.dto.ApplicationRequest;
import com.example.pr6api.dto.ApplicationResponse;
import com.example.pr6api.dto.ApplicationAdminRequest;
import com.example.pr6api.entity.Application;
import com.example.pr6api.entity.Internship;
import com.example.pr6api.entity.User;
import com.example.pr6api.exception.ResourceNotFoundException;
import com.example.pr6api.repository.ApplicationRepository;
import com.example.pr6api.repository.InternshipRepository;
import com.example.pr6api.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
public class ApplicationService {

    private static final Set<String> ALLOWED_STATUSES = Set.of("pending", "approved", "rejected");

    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final InternshipRepository internshipRepository;

    public ApplicationService(ApplicationRepository applicationRepository, UserRepository userRepository,
                              InternshipRepository internshipRepository) {
        this.applicationRepository = applicationRepository;
        this.userRepository = userRepository;
        this.internshipRepository = internshipRepository;
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getAll() {
        return applicationRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return applicationRepository.findByUser(user).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ApplicationResponse getById(Long id) {
        return toResponse(findApplication(id));
    }

    @Transactional
    public ApplicationResponse create(ApplicationRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Internship internship = internshipRepository.findById(request.getInternshipId())
                .orElseThrow(() -> new ResourceNotFoundException("Internship not found"));
        Application application = new Application();
        application.setUser(user);
        application.setInternship(internship);
        application.setStatus("pending");
        return toResponse(applicationRepository.save(application));
    }

    @Transactional
    public ApplicationResponse createForUser(String username, Long internshipId) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return create(new ApplicationRequest(user.getId(), internshipId));
    }

    @Transactional
    public ApplicationResponse updateStatus(Long id, String status) {
        String normalizedStatus = status.toLowerCase();
        if (!ALLOWED_STATUSES.contains(normalizedStatus)) {
            throw new IllegalArgumentException("Status must be pending, approved or rejected");
        }
        Application application = findApplication(id);
        application.setStatus(normalizedStatus);
        return toResponse(applicationRepository.save(application));
    }

    @Transactional(readOnly = true)
    public ApplicationAdminRequest getAdminRequest(Long id) {
        Application application = findApplication(id);
        ApplicationAdminRequest request = new ApplicationAdminRequest();
        request.setUserId(application.getUser().getId());
        request.setInternshipId(application.getInternship().getId());
        request.setStatus(application.getStatus());
        return request;
    }

    @Transactional
    public void saveAdmin(Long id, ApplicationAdminRequest request) {
        String status = request.getStatus() == null ? "pending" : request.getStatus().toLowerCase();
        if (!ALLOWED_STATUSES.contains(status)) throw new IllegalArgumentException("Недопустимый статус");
        Application application = id == null ? new Application() : findApplication(id);
        application.setUser(userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found")));
        application.setInternship(internshipRepository.findById(request.getInternshipId())
                .orElseThrow(() -> new ResourceNotFoundException("Internship not found")));
        application.setStatus(status);
        applicationRepository.save(application);
    }

    @Transactional
    public void delete(Long id) {
        applicationRepository.delete(findApplication(id));
    }

    @Transactional
    public void deleteOwned(Long id, String username, boolean administrator) {
        Application application = findApplication(id);
        if (!administrator && !application.getUser().getUsername().equals(username)) {
            throw new org.springframework.security.access.AccessDeniedException("Нельзя удалить чужой отклик");
        }
        applicationRepository.delete(application);
    }

    private Application findApplication(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
    }

    private ApplicationResponse toResponse(Application application) {
        return new ApplicationResponse(application.getId(), application.getUser().getUsername(),
                application.getInternship().getTitle(), application.getStatus(), application.getApplicationDate());
    }
}
