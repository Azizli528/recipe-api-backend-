package com.recipeapp.recipe_api.repository;

import com.recipeapp.recipe_api.entity.Recipe;
import com.recipeapp.recipe_api.enums.RecipeStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RecipeRepository extends JpaRepository<Recipe, Long>, JpaSpecificationExecutor<Recipe> {

    Page<Recipe> findByAuthorId(Long authorId, Pageable pageable);

    Page<Recipe> findByStatus(RecipeStatus status, Pageable pageable);

    long countByStatus(RecipeStatus status);

    boolean existsByCategoryId(Long categoryId);

    boolean existsByAuthorId(Long authorId);
}