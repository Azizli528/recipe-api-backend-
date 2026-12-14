package com.recipeapp.recipe_api.controller;

import com.recipeapp.recipe_api.dto.response.PageResponse;
import com.recipeapp.recipe_api.dto.response.RecipeResponse;
import com.recipeapp.recipe_api.service.RecipeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/my/recipes")
public class MyRecipeController {

    private final RecipeService recipeService;

    public MyRecipeController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    @GetMapping
    public PageResponse<RecipeResponse> getMine(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return recipeService.getMine(page, size);
    }
}