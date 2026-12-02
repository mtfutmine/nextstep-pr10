package com.example.pr6api.service;

import com.example.pr6api.dto.FavoriteRequest;
import com.example.pr6api.dto.FavoriteResponse;
import com.example.pr6api.entity.Favorite;
import com.example.pr6api.entity.Internship;
import com.example.pr6api.entity.User;
import com.example.pr6api.exception.ResourceNotFoundException;
import com.example.pr6api.repository.FavoriteRepository;
import com.example.pr6api.repository.InternshipRepository;
import com.example.pr6api.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final UserRepository userRepository;
    private final InternshipRepository internshipRepository;

    public FavoriteService(FavoriteRepository favoriteRepository, UserRepository userRepository,
                           InternshipRepository internshipRepository) {
        this.favoriteRepository = favoriteRepository;
        this.userRepository = userRepository;
        this.internshipRepository = internshipRepository;
    }

    @Transactional(readOnly = true)
    public List<FavoriteResponse> getAll() {
        return favoriteRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<FavoriteResponse> getByUser(Long userId) {
        User user = findUser(userId);
        return favoriteRepository.findByUser(user).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<FavoriteResponse> getByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return favoriteRepository.findByUser(user).stream().map(this::toResponse).toList();
    }

    @Transactional
    public FavoriteResponse add(FavoriteRequest request) {
        User user = findUser(request.getUserId());
        Internship internship = internshipRepository.findById(request.getInternshipId())
                .orElseThrow(() -> new ResourceNotFoundException("Internship not found"));
        Favorite favorite = new Favorite();
        favorite.setUser(user);
        favorite.setInternship(internship);
        return toResponse(favoriteRepository.save(favorite));
    }

    @Transactional
    public FavoriteResponse addForUser(String username, Long internshipId) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return add(new FavoriteRequest(user.getId(), internshipId));
    }

    @Transactional
    public void remove(Long id) {
        Favorite favorite = favoriteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Favorite record not found"));
        favoriteRepository.delete(favorite);
    }

    @Transactional
    public void removeOwned(Long id, String username, boolean administrator) {
        Favorite favorite = favoriteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Favorite record not found"));
        if (!administrator && !favorite.getUser().getUsername().equals(username)) {
            throw new org.springframework.security.access.AccessDeniedException("Нельзя удалить чужую запись");
        }
        favoriteRepository.delete(favorite);
    }

    @Transactional(readOnly = true)
    public FavoriteRequest getRequest(Long id) {
        Favorite favorite = findFavorite(id);
        return new FavoriteRequest(favorite.getUser().getId(), favorite.getInternship().getId());
    }

    @Transactional
    public void update(Long id, FavoriteRequest request) {
        Favorite favorite = findFavorite(id);
        favorite.setUser(findUser(request.getUserId()));
        favorite.setInternship(internshipRepository.findById(request.getInternshipId())
                .orElseThrow(() -> new ResourceNotFoundException("Internship not found")));
        favoriteRepository.save(favorite);
    }

    private Favorite findFavorite(Long id) {
        return favoriteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Favorite record not found"));
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private FavoriteResponse toResponse(Favorite favorite) {
        return new FavoriteResponse(favorite.getId(), favorite.getUser().getUsername(),
                favorite.getInternship().getTitle());
    }
}
