package com.recipeapp.recipe_api.service;

import com.recipeapp.recipe_api.dto.request.CategoryRequest;
import com.recipeapp.recipe_api.dto.response.CategoryResponse;
import com.recipeapp.recipe_api.entity.Category;
import com.recipeapp.recipe_api.exception.BadRequestException;
import com.recipeapp.recipe_api.exception.NotFoundException;
import com.recipeapp.recipe_api.repository.CategoryRepository;
import com.recipeapp.recipe_api.repository.RecipeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final RecipeRepository recipeRepository;

    public CategoryService(CategoryRepository categoryRepository,
                           RecipeRepository recipeRepository) {
        this.categoryRepository = categoryRepository;
        this.recipeRepository = recipeRepository;
    }

    public List<CategoryResponse> getAll() {
        return categoryRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public CategoryResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    public CategoryResponse create(CategoryRequest request) {
        if (categoryRepository.existsByName(request.getName())) {
            throw new BadRequestException("Bu adlı kateqoriya artıq mövcuddur");
        }
        Category category = new Category();
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        return toResponse(categoryRepository.save(category));
    }

    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = findOrThrow(id);
        if (!category.getName().equals(request.getName())
                && categoryRepository.existsByName(request.getName())) {
            throw new BadRequestException("Bu adlı kateqoriya artıq mövcuddur");
        }
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        return toResponse(categoryRepository.save(category));
    }

    public void delete(Long id) {
        Category category = findOrThrow(id);
        if (recipeRepository.existsByCategoryId(id)) {
            throw new BadRequestException("Bu kateqoriyada reseptlər var, silmək olmaz");
        }
        categoryRepository.delete(category);
    }

    private Category findOrThrow(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Kateqoriya tapılmadı: " + id));
    }

    private CategoryResponse toResponse(Category c) {
        return new CategoryResponse(c.getId(), c.getName(), c.getDescription());
    }
}