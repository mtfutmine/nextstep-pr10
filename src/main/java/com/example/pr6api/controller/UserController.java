package com.example.pr6api.controller;

import com.example.pr6api.dto.UserAdminRequest;
import com.example.pr6api.dto.UserResponse;
import com.example.pr6api.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Users", description = "Просмотр пользователей")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) { this.userService = userService; }

    @GetMapping
    @Operation(summary = "Список всех пользователей")
    public List<UserResponse> getAll() { return userService.getAll(); }

    @GetMapping("/{id}")
    @Operation(summary = "Пользователь по ID")
    public UserResponse getById(@PathVariable Long id) { return userService.getById(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создать пользователя")
    public void create(@Valid @RequestBody UserAdminRequest request) { userService.saveAdmin(null, request); }

    @PutMapping("/{id}")
    @Operation(summary = "Изменить пользователя")
    public void update(@PathVariable Long id, @Valid @RequestBody UserAdminRequest request) { userService.saveAdmin(id, request); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить пользователя")
    public void delete(@PathVariable Long id) { userService.delete(id); }
}
