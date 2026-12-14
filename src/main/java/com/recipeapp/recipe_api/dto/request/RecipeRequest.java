package com.recipeapp.recipe_api.dto.request;

import com.recipeapp.recipe_api.enums.Difficulty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class RecipeRequest {

    @NotBlank(message = "Başlıq boş ola bilməz")
    private String title;

    private String description;

    @NotBlank(message = "Hazırlanma qaydası boş ola bilməz")
    private String instructions;

    private Integer prepTimeMinutes;
    private Integer cookTimeMinutes;
    private Integer servings;
    private Difficulty difficulty;
    private String imageUrl;
    private Long categoryId;

    @Valid
    @NotEmpty(message = "Ən azı bir inqrediyent olmalıdır")
    private List<IngredientRequest> ingredients;
}