package com.recipeapp.recipe_api.dto.response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class RecipeResponse {

    private Long id;
    private String title;
    private String description;
    private String instructions;
    private Integer prepTimeMinutes;
    private Integer cookTimeMinutes;
    private Integer servings;
    private String difficulty;
    private String imageUrl;
    private String status;
    private Long authorId;
    private String authorName;
    private Long categoryId;
    private String categoryName;
    private LocalDateTime createdAt;
    private List<IngredientResponse> ingredients;

}
