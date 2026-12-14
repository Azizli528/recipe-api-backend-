package com.recipeapp.recipe_api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@AllArgsConstructor
public class IngredientResponse {

    private Long id;
    private String name;
    private Double quantity;
    private String unit;
}
