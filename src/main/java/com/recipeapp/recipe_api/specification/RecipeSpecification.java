package com.recipeapp.recipe_api.specification;

import com.recipeapp.recipe_api.entity.Recipe;
import com.recipeapp.recipe_api.enums.Difficulty;
import com.recipeapp.recipe_api.enums.RecipeStatus;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class RecipeSpecification {

    private RecipeSpecification() {
    }

    public static Specification<Recipe> publicFilter(String q, Long categoryId,
                                                     Difficulty difficulty, Integer maxTime) {
        List<Specification<Recipe>> specs = new ArrayList<>();

        specs.add((root, query, cb) -> cb.equal(root.get("status"), RecipeStatus.PUBLISHED));

        if (q != null && !q.isBlank()) {
            String pattern = "%" + q.trim().toLowerCase() + "%";
            specs.add((root, query, cb) -> cb.like(cb.lower(root.get("title")), pattern));
        }
        if (categoryId != null) {
            specs.add((root, query, cb) -> cb.equal(root.get("category").get("id"), categoryId));
        }
        if (difficulty != null) {
            specs.add((root, query, cb) -> cb.equal(root.get("difficulty"), difficulty));
        }
        if (maxTime != null) {
            specs.add((root, query, cb) -> cb.lessThanOrEqualTo(
                    cb.sum(cb.coalesce(root.<Integer>get("prepTimeMinutes"), 0),
                            cb.coalesce(root.<Integer>get("cookTimeMinutes"), 0)),
                    maxTime));
        }
        return Specification.allOf(specs);
    }
}