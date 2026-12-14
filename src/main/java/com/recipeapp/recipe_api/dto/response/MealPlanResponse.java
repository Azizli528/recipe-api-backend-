package com.recipeapp.recipe_api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;
import java.util.List;

@Getter
@AllArgsConstructor
public class MealPlanResponse {

    private Long id;
    private String name;
    private LocalDate startDate;
    private LocalDate endDate;
    private List<MealPlanItemResponse> items;

}
