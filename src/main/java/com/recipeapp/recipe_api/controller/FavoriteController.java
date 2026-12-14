package com.recipeapp.recipe_api.controller;

import com.recipeapp.recipe_api.dto.response.RecipeResponse;
import com.recipeapp.recipe_api.service.FavoriteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @GetMapping
    public List<RecipeResponse> getMine() {
        return favoriteService.getMine();
    }

    @GetMapping("/ids")
    public List<Long> getMyIds() {
        return favoriteService.getMyIds();
    }

    @PostMapping("/{recipeId}")
    public ResponseEntity<Void> add(@PathVariable Long recipeId) {
        favoriteService.add(recipeId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{recipeId}")
    public ResponseEntity<Void> remove(@PathVariable Long recipeId) {
        favoriteService.remove(recipeId);
        return ResponseEntity.noContent().build();
    }
}