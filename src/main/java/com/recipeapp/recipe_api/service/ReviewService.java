package com.recipeapp.recipe_api.service;

import com.recipeapp.recipe_api.dto.request.ReviewRequest;
import com.recipeapp.recipe_api.dto.response.ReviewResponse;
import com.recipeapp.recipe_api.dto.response.ReviewSummaryResponse;
import com.recipeapp.recipe_api.entity.Recipe;
import com.recipeapp.recipe_api.entity.Review;
import com.recipeapp.recipe_api.entity.User;
import com.recipeapp.recipe_api.enums.RecipeStatus;
import com.recipeapp.recipe_api.exception.BadRequestException;
import com.recipeapp.recipe_api.exception.ForbiddenException;
import com.recipeapp.recipe_api.exception.NotFoundException;
import com.recipeapp.recipe_api.repository.RecipeRepository;
import com.recipeapp.recipe_api.repository.ReviewRepository;
import com.recipeapp.recipe_api.util.SecurityUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final RecipeRepository recipeRepository;

    public ReviewService(ReviewRepository reviewRepository,
                         RecipeRepository recipeRepository) {
        this.reviewRepository = reviewRepository;
        this.recipeRepository = recipeRepository;
    }

    @Transactional(readOnly = true)
    public ReviewSummaryResponse getForRecipe(Long recipeId) {
        List<ReviewResponse> reviews = reviewRepository
                .findByRecipeIdOrderByCreatedDateDesc(recipeId).stream()
                .map(this::toResponse)
                .toList();
        Double avg = reviewRepository.findAverageRating(recipeId);
        double rounded = avg == null ? 0 : Math.round(avg * 10.0) / 10.0;
        return new ReviewSummaryResponse(rounded, reviews.size(), reviews);
    }

    @Transactional
    public ReviewResponse addOrUpdate(Long recipeId, ReviewRequest request) {
        User user = SecurityUtil.getCurrentUser();
        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new NotFoundException("Resept tapılmadı: " + recipeId));

        if (recipe.getStatus() != RecipeStatus.PUBLISHED) {
            throw new BadRequestException("Yalnız dərc olunmuş reseptə rəy yazmaq olar");
        }
        if (recipe.getAuthor().getId().equals(user.getId())) {
            throw new BadRequestException("Öz reseptinizə rəy yaza bilməzsiniz");
        }

        Review review = reviewRepository.findByUserIdAndRecipeId(user.getId(), recipeId)
                .orElseGet(() -> {
                    Review r = new Review();
                    r.setUser(user);
                    r.setRecipe(recipe);
                    return r;
                });
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        return toResponse(reviewRepository.save(review));
    }

    @Transactional
    public void delete(Long reviewId) {
        User user = SecurityUtil.getCurrentUser();
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new NotFoundException("Rəy tapılmadı: " + reviewId));
        if (!SecurityUtil.isAdmin(user) && !review.getUser().getId().equals(user.getId())) {
            throw new ForbiddenException("Bu rəyi silmək icazəniz yoxdur");
        }
        reviewRepository.delete(review);
    }

    private ReviewResponse toResponse(Review r) {
        return new ReviewResponse(r.getId(), r.getRating(), r.getComment(),
                r.getUser().getId(), r.getUser().getFullName(), r.getCreatedDate());
    }
}