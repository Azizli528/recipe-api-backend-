package com.recipeapp.recipe_api.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class MealPlanRequest {

    @NotBlank(message = "Plan adı boş ola bilməz")
    private String name;

    private LocalDate startDate;
    private LocalDate endDate;
}
