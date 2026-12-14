package com.recipeapp.recipe_api.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReviewRequest {

    @NotNull(message = "Reytinq seçilməlidir")
    @Min(value = 1, message = "Reytinq ən azı 1 olmalıdır")
    @Max(value = 5, message = "Reytinq ən çoxu 5 ola bilər")
    private Integer rating;

    private String comment;
}