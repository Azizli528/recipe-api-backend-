package com.recipeapp.recipe_api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class MealPlanItemResponse {

    private Long id;
    private String dayOfWeek;
    private String mealType;
    private Long recipeId;
    private String recipeTitle;
    private String recipeImageUrl;

}

