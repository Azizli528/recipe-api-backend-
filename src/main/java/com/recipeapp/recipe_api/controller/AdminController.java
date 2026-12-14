package com.recipeapp.recipe_api.controller;

import com.recipeapp.recipe_api.dto.request.RecipeStatusRequest;
import com.recipeapp.recipe_api.dto.request.UpdateRoleRequest;
import com.recipeapp.recipe_api.dto.request.UpdateStatusRequest;
import com.recipeapp.recipe_api.dto.response.AdminStatsResponse;
import com.recipeapp.recipe_api.dto.response.PageResponse;
import com.recipeapp.recipe_api.dto.response.RecipeResponse;
import com.recipeapp.recipe_api.dto.response.UserResponse;
import com.recipeapp.recipe_api.enums.RecipeStatus;
import com.recipeapp.recipe_api.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/stats")
    public AdminStatsResponse stats() {
        return adminService.getStats();
    }

    @GetMapping("/users")
    public PageResponse<UserResponse> users(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return adminService.getUsers(q, page, size);
    }

    @PutMapping("/users/{id}/role")
    public UserResponse updateRole(@PathVariable Long id,
                                   @Valid @RequestBody UpdateRoleRequest request) {
        return adminService.updateRole(id, request.getRole());
    }

    @PutMapping("/users/{id}/status")
    public UserResponse updateStatus(@PathVariable Long id,
                                     @Valid @RequestBody UpdateStatusRequest request) {
        return adminService.updateBlocked(id, request.getBlocked());
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        adminService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/recipes")
    public PageResponse<RecipeResponse> recipes(
            @RequestParam(required = false) RecipeStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return adminService.getRecipes(status, page, size);
    }

    @PutMapping("/recipes/{id}/status")
    public RecipeResponse updateRecipeStatus(@PathVariable Long id,
                                             @Valid @RequestBody RecipeStatusRequest request) {
        return adminService.updateRecipeStatus(id, request.getStatus());
    }

    @DeleteMapping("/recipes/{id}")
    public ResponseEntity<Void> deleteRecipe(@PathVariable Long id) {
        adminService.deleteRecipe(id);
        return ResponseEntity.noContent().build();
    }
}