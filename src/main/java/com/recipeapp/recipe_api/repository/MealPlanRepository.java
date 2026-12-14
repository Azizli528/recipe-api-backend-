package com.recipeapp.recipe_api.repository;

import com.recipeapp.recipe_api.entity.MealPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import  java.util.List ;

public interface MealPlanRepository extends JpaRepository<MealPlan,Long> {

    List<MealPlan> findByUserIdOrderByStartDateDesc(Long userId);
}
