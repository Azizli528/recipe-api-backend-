package com.recipeapp.recipe_api.controller;

import com.recipeapp.recipe_api.dto.request.MealPlanItemRequest;
import com.recipeapp.recipe_api.dto.request.MealPlanRequest;
import com.recipeapp.recipe_api.dto.response.MealPlanResponse;
import com.recipeapp.recipe_api.dto.response.ShoppingListItemResponse;
import com.recipeapp.recipe_api.service.MealPlanService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/meal-plans")
public class MealPlanController {

    private final MealPlanService mealPlanService;

    public MealPlanController(MealPlanService mealPlanService) {
        this.mealPlanService = mealPlanService;
    }

    @GetMapping
    public List<MealPlanResponse> getMine() {
        return mealPlanService.getMine();
    }

    @GetMapping("/{id}")
    public MealPlanResponse getById(@PathVariable Long id) {
        return mealPlanService.getById(id);
    }

    @PostMapping
    public ResponseEntity<MealPlanResponse> create(@Valid @RequestBody MealPlanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mealPlanService.create(request));
    }

    @PutMapping("/{id}")
    public MealPlanResponse update(@PathVariable Long id,
                                   @Valid @RequestBody MealPlanRequest request) {
        return mealPlanService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        mealPlanService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/items")
    public ResponseEntity<MealPlanResponse> addItem(@PathVariable Long id,
                                                    @Valid @RequestBody MealPlanItemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mealPlanService.addItem(id, request));
    }

    @DeleteMapping("/{id}/items/{itemId}")
    public MealPlanResponse removeItem(@PathVariable Long id, @PathVariable Long itemId) {
        return mealPlanService.removeItem(id, itemId);
    }

    @GetMapping("/{id}/shopping-list")
    public List<ShoppingListItemResponse> getShoppingList(@PathVariable Long id) {
        return mealPlanService.getShoppingList(id);
    }
}