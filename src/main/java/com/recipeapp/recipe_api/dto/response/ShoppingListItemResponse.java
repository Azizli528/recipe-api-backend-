package com.recipeapp.recipe_api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ShoppingListItemResponse {

    private String name;
    private Double quantity;
    private String unit;

}
