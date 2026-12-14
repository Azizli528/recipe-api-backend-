package com.recipeapp.recipe_api.dto.request;

import com.recipeapp.recipe_api.enums.MealType;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.DayOfWeek;

@Getter
@Setter
public class MealPlanItemRequest {

    @NotNull(message = "Resept seçilməlidir")
    private Long recipeId;

    @NotNull(message = "Gün seçilməlidir")
    private DayOfWeek dayOfWeek;

    @NotNull(message = "Yemək növü seçilməlidir")
    private MealType mealType;

}
