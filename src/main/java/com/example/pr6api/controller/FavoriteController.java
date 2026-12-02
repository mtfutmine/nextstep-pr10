package com.example.pr6api.controller;

import com.example.pr6api.dto.FavoriteRequest;
import com.example.pr6api.dto.FavoriteResponse;
import com.example.pr6api.service.FavoriteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/favorites")
@PreAuthorize("hasAnyRole('APPLICANT', 'ADMIN')")
@Tag(name = "Favorites", description = "Избранные стажировки")
public class FavoriteController {
    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) { this.favoriteService = favoriteService; }

    @GetMapping
    @Operation(summary = "Все записи из избранного")
    public List<FavoriteResponse> getAll() { return favoriteService.getAll(); }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Избранное конкретного пользователя")
    public List<FavoriteResponse> getByUser(@PathVariable Long userId) { return favoriteService.getByUser(userId); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Добавить стажировку в избранное")
    public FavoriteResponse add(@Valid @RequestBody FavoriteRequest request) { return favoriteService.add(request); }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Изменить запись избранного")
    public void update(@PathVariable Long id, @Valid @RequestBody FavoriteRequest request) {
        favoriteService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить из избранного")
    public void remove(@PathVariable Long id) { favoriteService.remove(id); }
}
