package com.recipeapp.recipe_api.service;

import com.recipeapp.recipe_api.dto.request.MealPlanItemRequest;
import com.recipeapp.recipe_api.dto.request.MealPlanRequest;
import com.recipeapp.recipe_api.dto.response.MealPlanItemResponse;
import com.recipeapp.recipe_api.dto.response.MealPlanResponse;
import com.recipeapp.recipe_api.dto.response.ShoppingListItemResponse;
import com.recipeapp.recipe_api.entity.MealPlan;
import com.recipeapp.recipe_api.entity.MealPlanItem;
import com.recipeapp.recipe_api.entity.Recipe;
import com.recipeapp.recipe_api.entity.RecipeIngredient;
import com.recipeapp.recipe_api.entity.User;
import com.recipeapp.recipe_api.enums.RecipeStatus;
import com.recipeapp.recipe_api.exception.BadRequestException;
import com.recipeapp.recipe_api.exception.ForbiddenException;
import com.recipeapp.recipe_api.exception.NotFoundException;
import com.recipeapp.recipe_api.repository.MealPlanRepository;
import com.recipeapp.recipe_api.repository.RecipeRepository;
import com.recipeapp.recipe_api.util.SecurityUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class MealPlanService {

    private final MealPlanRepository mealPlanRepository;
    private final RecipeRepository recipeRepository;

    public MealPlanService(MealPlanRepository mealPlanRepository,
                           RecipeRepository recipeRepository) {
        this.mealPlanRepository = mealPlanRepository;
        this.recipeRepository = recipeRepository;
    }

    @Transactional(readOnly = true)
    public List<MealPlanResponse> getMine() {
        User user = SecurityUtil.getCurrentUser();
        return mealPlanRepository.findByUserIdOrderByStartDateDesc(user.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MealPlanResponse getById(Long id) {
        return toResponse(findOwned(id));
    }

    @Transactional
    public MealPlanResponse create(MealPlanRequest request) {
        User user = SecurityUtil.getCurrentUser();
        MealPlan plan = new MealPlan();
        plan.setUser(user);
        plan.setName(request.getName());
        plan.setStartDate(request.getStartDate());
        plan.setEndDate(request.getEndDate());
        return toResponse(mealPlanRepository.save(plan));
    }

    @Transactional
    public MealPlanResponse update(Long id, MealPlanRequest request) {
        MealPlan plan = findOwned(id);
        plan.setName(request.getName());
        plan.setStartDate(request.getStartDate());
        plan.setEndDate(request.getEndDate());
        return toResponse(mealPlanRepository.save(plan));
    }

    @Transactional
    public void delete(Long id) {
        MealPlan plan = findOwned(id);
        mealPlanRepository.delete(plan);
    }

    @Transactional
    public MealPlanResponse addItem(Long planId, MealPlanItemRequest request) {
        User user = SecurityUtil.getCurrentUser();
        MealPlan plan = findOwned(planId);

        Recipe recipe = recipeRepository.findById(request.getRecipeId())
                .orElseThrow(() -> new NotFoundException("Resept tapılmadı: " + request.getRecipeId()));

        boolean usable = recipe.getStatus() == RecipeStatus.PUBLISHED
                || recipe.getAuthor().getId().equals(user.getId());
        if (!usable) {
            throw new BadRequestException("Bu resepti menyuya əlavə etmək olmaz");
        }

        MealPlanItem item = new MealPlanItem();
        item.setMealPlan(plan);
        item.setRecipe(recipe);
        item.setDayOfWeek(request.getDayOfWeek());
        item.setMealType(request.getMealType());
        plan.getItems().add(item);

        return toResponse(mealPlanRepository.save(plan));
    }

    @Transactional
    public MealPlanResponse removeItem(Long planId, Long itemId) {
        MealPlan plan = findOwned(planId);
        boolean removed = plan.getItems().removeIf(i -> i.getId().equals(itemId));
        if (!removed) {
            throw new NotFoundException("Menyu elementi tapılmadı: " + itemId);
        }
        return toResponse(mealPlanRepository.save(plan));
    }

    @Transactional(readOnly = true)
    public List<ShoppingListItemResponse> getShoppingList(Long planId) {
        MealPlan plan = findOwned(planId);

        Map<String, ShoppingListItemResponse> merged = new LinkedHashMap<>();
        for (MealPlanItem item : plan.getItems()) {
            for (RecipeIngredient ing : item.getRecipe().getIngredients()) {
                String unit = ing.getUnit() == null ? "" : ing.getUnit();
                String key = ing.getName().trim().toLowerCase() + "|" + unit;
                double qty = ing.getQuantity() == null ? 0 : ing.getQuantity();

                ShoppingListItemResponse existing = merged.get(key);
                if (existing == null) {
                    merged.put(key, new ShoppingListItemResponse(
                            ing.getName().trim(), qty, ing.getUnit()));
                } else {
                    merged.put(key, new ShoppingListItemResponse(
                            existing.getName(), existing.getQuantity() + qty, existing.getUnit()));
                }
            }
        }
        return List.copyOf(merged.values());
    }

    private MealPlan findOwned(Long id) {
        User user = SecurityUtil.getCurrentUser();
        MealPlan plan = mealPlanRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Menyu planı tapılmadı: " + id));
        if (!plan.getUser().getId().equals(user.getId())) {
            throw new ForbiddenException("Bu menyu planı sizə aid deyil");
        }
        return plan;
    }

    private MealPlanResponse toResponse(MealPlan plan) {
        List<MealPlanItemResponse> items = plan.getItems().stream()
                .map(i -> new MealPlanItemResponse(
                        i.getId(),
                        i.getDayOfWeek().name(),
                        i.getMealType().name(),
                        i.getRecipe().getId(),
                        i.getRecipe().getTitle(),
                        i.getRecipe().getImageUrl()))
                .toList();
        return new MealPlanResponse(plan.getId(), plan.getName(),
                plan.getStartDate(), plan.getEndDate(), items);
    }
}