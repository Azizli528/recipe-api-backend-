package com.recipeapp.recipe_api.repository;

import com.recipeapp.recipe_api.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByRecipeIdOrderByCreatedDateDesc(Long recipeId);

    Optional<Review> findByUserIdAndRecipeId(Long userId, Long recipeId);

    @Query("select avg(r.rating) from Review r where r.recipe.id = :recipeId")
    Double findAverageRating(Long recipeId);

    long countByRecipeId(Long recipeId);
}