package com.recipeapp.recipe_api.dto.request;

import com.recipeapp.recipe_api.enums.RecipeStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RecipeStatusRequest {

    @NotNull(message = "Status seçilməlidir")
    private RecipeStatus status;

}