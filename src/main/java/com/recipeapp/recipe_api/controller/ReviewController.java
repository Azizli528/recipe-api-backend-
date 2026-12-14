package com.recipeapp.recipe_api.controller;

import com.recipeapp.recipe_api.dto.request.ReviewRequest;
import com.recipeapp.recipe_api.dto.response.ReviewResponse;
import com.recipeapp.recipe_api.dto.response.ReviewSummaryResponse;
import com.recipeapp.recipe_api.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/recipes/{recipeId}/reviews")
    public ReviewSummaryResponse getForRecipe(@PathVariable Long recipeId) {
        return reviewService.getForRecipe(recipeId);
    }

    @PostMapping("/recipes/{recipeId}/reviews")
    public ResponseEntity<ReviewResponse> add(@PathVariable Long recipeId,
                                              @Valid @RequestBody ReviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.addOrUpdate(recipeId, request));
    }

    @DeleteMapping("/reviews/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        reviewService.delete(id);
        return ResponseEntity.noContent().build();
    }
}