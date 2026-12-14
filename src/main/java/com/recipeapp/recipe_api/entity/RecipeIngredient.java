package com.recipeapp.recipe_api.entity;

import  jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
@Entity
@Table(name = "recipe_ingredients")

public class RecipeIngredient extends BaseEntity{

    @Column(nullable = false)
    private String name;

    private Double quantity;

    private String unit;

    @ManyToOne(fetch = FetchType.LAZY , optional = false)
    private Recipe recipe;
}
