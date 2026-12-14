package com.recipeapp.recipe_api.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class IngredientRequest {

    @NotBlank(message = "İnqrediyent adı boş ola bilməz")
    private  String name;

    private Double quantity;

    private String unit;
}
