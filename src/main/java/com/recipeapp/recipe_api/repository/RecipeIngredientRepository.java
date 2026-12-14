package com.recipeapp.recipe_api.repository;

import com.recipeapp.recipe_api.entity.Category;
import com.recipeapp.recipe_api.entity.Recipe;
import com.recipeapp.recipe_api.entity.RecipeIngredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

public interface RecipeIngredientRepository extends JpaRepository<RecipeIngredient, Long> {

    List<RecipeIngredient> findByRecipeId(Long recipeId);
}
