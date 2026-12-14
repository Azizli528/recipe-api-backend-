package com.recipeapp.recipe_api.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
@Entity
@Table(name="categories")
public class Category extends BaseEntity{

    @Column(nullable = false, unique = true)
    private String name;

    private String Description;
}
