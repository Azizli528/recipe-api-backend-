package com.recipeapp.recipe_api.service;

import com.recipeapp.recipe_api.dto.response.RecipeResponse;
import com.recipeapp.recipe_api.entity.Favorite;
import com.recipeapp.recipe_api.entity.Recipe;
import com.recipeapp.recipe_api.entity.User;
import com.recipeapp.recipe_api.enums.RecipeStatus;
import com.recipeapp.recipe_api.exception.BadRequestException;
import com.recipeapp.recipe_api.exception.NotFoundException;
import com.recipeapp.recipe_api.repository.FavoriteRepository;
import com.recipeapp.recipe_api.repository.RecipeRepository;
import com.recipeapp.recipe_api.util.SecurityUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final RecipeRepository recipeRepository;
    private final RecipeService recipeService;

    public FavoriteService(FavoriteRepository favoriteRepository,
                           RecipeRepository recipeRepository,
                           RecipeService recipeService) {
        this.favoriteRepository = favoriteRepository;
        this.recipeRepository = recipeRepository;
        this.recipeService = recipeService;
    }

    @Transactional(readOnly = true)
    public List<RecipeResponse> getMine() {
        User user = SecurityUtil.getCurrentUser();
        return favoriteRepository.findByUserId(user.getId()).stream()
                .map(Favorite::getRecipe)
                .filter(r -> r.getStatus() == RecipeStatus.PUBLISHED)
                .map(recipeService::toResponsePublic)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Long> getMyIds() {
        User user = SecurityUtil.getCurrentUser();
        return favoriteRepository.findByUserId(user.getId()).stream()
                .map(f -> f.getRecipe().getId())
                .toList();
    }

    @Transactional
    public void add(Long recipeId) {
        User user = SecurityUtil.getCurrentUser();
        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new NotFoundException("Resept tapılmadı: " + recipeId));
        if (recipe.getStatus() != RecipeStatus.PUBLISHED) {
            throw new BadRequestException("Yalnız dərc olunmuş resepti sevimlilərə əlavə etmək olar");
        }
        if (favoriteRepository.existsByUserIdAndRecipeId(user.getId(), recipeId)) {
            return;
        }
        Favorite f = new Favorite();
        f.setUser(user);
        f.setRecipe(recipe);
        favoriteRepository.save(f);
    }

    @Transactional
    public void remove(Long recipeId) {
        User user = SecurityUtil.getCurrentUser();
        favoriteRepository.findByUserIdAndRecipeId(user.getId(), recipeId)
                .ifPresent(favoriteRepository::delete);
    }
}