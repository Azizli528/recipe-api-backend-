package com.recipeapp.recipe_api.entity;

import com.recipeapp.recipe_api.enums.MealType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.DayOfWeek;

@Getter
@Setter
@Entity
@Table(name="meal_plan_items")
public class MealPlanItem extends BaseEntity{

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DayOfWeek dayOfWeek;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MealType mealType;

    @ManyToOne(fetch = FetchType.LAZY , optional = false)
    private MealPlan mealPlan;

    @ManyToOne(fetch = FetchType.LAZY , optional = false)
    private Recipe recipe;
}
