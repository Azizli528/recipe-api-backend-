package com.recipeapp.recipe_api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AdminStatsResponse {

    private long totalUsers;
    private long totalAdmins;
    private long totalRecipes;
    private long pendingRecipes;
    private long publishedRecipes;
    private long rejectedRecipes;
    private long totalCategories;

}
