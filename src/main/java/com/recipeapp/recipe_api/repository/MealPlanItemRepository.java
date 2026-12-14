package com.recipeapp.recipe_api.repository;

import com.recipeapp.recipe_api.entity.MealPlanItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MealPlanItemRepository extends JpaRepository<MealPlanItem, Long> {

    List<MealPlanItem> findByMealPlanId(Long mealPlanId);
}
