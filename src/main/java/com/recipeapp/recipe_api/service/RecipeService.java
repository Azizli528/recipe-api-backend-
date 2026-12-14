package com.recipeapp.recipe_api.service;

import com.recipeapp.recipe_api.dto.request.IngredientRequest;
import com.recipeapp.recipe_api.dto.request.RecipeRequest;
import com.recipeapp.recipe_api.dto.response.IngredientResponse;
import com.recipeapp.recipe_api.dto.response.PageResponse;
import com.recipeapp.recipe_api.dto.response.RecipeResponse;
import com.recipeapp.recipe_api.entity.Category;
import com.recipeapp.recipe_api.entity.Recipe;
import com.recipeapp.recipe_api.entity.RecipeIngredient;
import com.recipeapp.recipe_api.entity.User;
import com.recipeapp.recipe_api.enums.Difficulty;
import com.recipeapp.recipe_api.enums.RecipeStatus;
import com.recipeapp.recipe_api.exception.ForbiddenException;
import com.recipeapp.recipe_api.exception.NotFoundException;
import com.recipeapp.recipe_api.repository.CategoryRepository;
import com.recipeapp.recipe_api.repository.RecipeRepository;
import com.recipeapp.recipe_api.specification.RecipeSpecification;
import com.recipeapp.recipe_api.util.SecurityUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecipeService {

    private final RecipeRepository recipeRepository;
    private final CategoryRepository categoryRepository;

    public RecipeService(RecipeRepository recipeRepository,
                         CategoryRepository categoryRepository) {
        this.recipeRepository = recipeRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<RecipeResponse> search(String q, Long categoryId, Difficulty difficulty,
                                               Integer maxTime, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdDate"));
        Page<Recipe> result = recipeRepository.findAll(
                RecipeSpecification.publicFilter(q, categoryId, difficulty, maxTime), pageable);
        return PageResponse.of(result.map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public RecipeResponse getById(Long id) {
        Recipe recipe = findOrThrow(id);
        if (recipe.getStatus() != RecipeStatus.PUBLISHED) {
            User current = SecurityUtil.getCurrentUserOrNull();
            boolean allowed = current != null
                    && (SecurityUtil.isAdmin(current)
                    || recipe.getAuthor().getId().equals(current.getId()));
            if (!allowed) {
                throw new NotFoundException("Resept tapılmadı: " + id);
            }
        }
        return toResponse(recipe);
    }

    @Transactional(readOnly = true)
    public PageResponse<RecipeResponse> getMine(int page, int size) {
        User user = SecurityUtil.getCurrentUser();
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdDate"));
        return PageResponse.of(recipeRepository.findByAuthorId(user.getId(), pageable)
                .map(this::toResponse));
    }

    @Transactional
    public RecipeResponse create(RecipeRequest request) {
        User user = SecurityUtil.getCurrentUser();
        Recipe recipe = new Recipe();
        recipe.setAuthor(user);
        recipe.setStatus(SecurityUtil.isAdmin(user) ? RecipeStatus.PUBLISHED : RecipeStatus.PENDING);
        apply(recipe, request);
        return toResponse(recipeRepository.save(recipe));
    }

    @Transactional
    public RecipeResponse update(Long id, RecipeRequest request) {
        User user = SecurityUtil.getCurrentUser();
        Recipe recipe = findOrThrow(id);
        checkOwnerOrAdmin(recipe, user);
        apply(recipe, request);
        if (!SecurityUtil.isAdmin(user)) {
            recipe.setStatus(RecipeStatus.PENDING);
        }
        return toResponse(recipeRepository.save(recipe));
    }

    @Transactional
    public void delete(Long id) {
        User user = SecurityUtil.getCurrentUser();
        Recipe recipe = findOrThrow(id);
        checkOwnerOrAdmin(recipe, user);
        recipeRepository.delete(recipe);
    }

    private void checkOwnerOrAdmin(Recipe recipe, User user) {
        if (!SecurityUtil.isAdmin(user) && !recipe.getAuthor().getId().equals(user.getId())) {
            throw new ForbiddenException("Bu reseptə icazəniz yoxdur");
        }
    }

    private Recipe findOrThrow(Long id) {
        return recipeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Resept tapılmadı: " + id));
    }

    private void apply(Recipe recipe, RecipeRequest r) {
        recipe.setTitle(r.getTitle());
        recipe.setDescription(r.getDescription());
        recipe.setInstructions(r.getInstructions());
        recipe.setPrepTimeMinutes(r.getPrepTimeMinutes());
        recipe.setCookTimeMinutes(r.getCookTimeMinutes());
        recipe.setServings(r.getServings());
        recipe.setDifficulty(r.getDifficulty() != null ? r.getDifficulty() : Difficulty.EASY);
        recipe.setImageUrl(r.getImageUrl());

        Category category = null;
        if (r.getCategoryId() != null) {
            category = categoryRepository.findById(r.getCategoryId())
                    .orElseThrow(() -> new NotFoundException("Kateqoriya tapılmadı: " + r.getCategoryId()));
        }
        recipe.setCategory(category);

        recipe.getIngredients().clear();
        for (IngredientRequest ir : r.getIngredients()) {
            RecipeIngredient ing = new RecipeIngredient();
            ing.setName(ir.getName());
            ing.setQuantity(ir.getQuantity());
            ing.setUnit(ir.getUnit());
            ing.setRecipe(recipe);
            recipe.getIngredients().add(ing);
        }
    }

    private RecipeResponse toResponse(Recipe r) {
        return RecipeResponse.builder()
                .id(r.getId())
                .title(r.getTitle())
                .description(r.getDescription())
                .instructions(r.getInstructions())
                .prepTimeMinutes(r.getPrepTimeMinutes())
                .cookTimeMinutes(r.getCookTimeMinutes())
                .servings(r.getServings())
                .difficulty(r.getDifficulty() != null ? r.getDifficulty().name() : null)
                .imageUrl(r.getImageUrl())
                .status(r.getStatus().name())
                .authorId(r.getAuthor().getId())
                .authorName(r.getAuthor().getFullName())
                .categoryId(r.getCategory() != null ? r.getCategory().getId() : null)
                .categoryName(r.getCategory() != null ? r.getCategory().getName() : null)
                .createdAt(r.getCreatedDate())
                .ingredients(r.getIngredients().stream()
                        .map(i -> new IngredientResponse(i.getId(), i.getName(),
                                i.getQuantity(), i.getUnit()))
                        .toList())
                .build();
    }

    public RecipeResponse toResponsePublic(Recipe r) {
        return toResponse(r);
    }
}