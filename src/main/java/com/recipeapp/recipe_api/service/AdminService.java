package com.recipeapp.recipe_api.service;

import com.recipeapp.recipe_api.dto.response.AdminStatsResponse;
import com.recipeapp.recipe_api.dto.response.PageResponse;
import com.recipeapp.recipe_api.dto.response.RecipeResponse;
import com.recipeapp.recipe_api.dto.response.UserResponse;
import com.recipeapp.recipe_api.entity.Recipe;
import com.recipeapp.recipe_api.entity.User;
import com.recipeapp.recipe_api.enums.RecipeStatus;
import com.recipeapp.recipe_api.enums.Role;
import com.recipeapp.recipe_api.exception.BadRequestException;
import com.recipeapp.recipe_api.exception.NotFoundException;
import com.recipeapp.recipe_api.repository.CategoryRepository;
import com.recipeapp.recipe_api.repository.RecipeRepository;
import com.recipeapp.recipe_api.repository.UserRepository;
import com.recipeapp.recipe_api.util.SecurityUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final RecipeRepository recipeRepository;
    private final CategoryRepository categoryRepository;
    private final RecipeService recipeService;

    public AdminService(UserRepository userRepository,
                        RecipeRepository recipeRepository,
                        CategoryRepository categoryRepository,
                        RecipeService recipeService) {
        this.userRepository = userRepository;
        this.recipeRepository = recipeRepository;
        this.categoryRepository = categoryRepository;
        this.recipeService = recipeService;
    }

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getUsers(String q, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdDate"));
        Page<User> result = (q == null || q.isBlank())
                ? userRepository.findAll(pageable)
                : userRepository.findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(q, q, pageable);
        return PageResponse.of(result.map(this::toUserResponse));
    }

    @Transactional
    public UserResponse updateRole(Long id, Role role) {
        User user = findUser(id);
        User current = SecurityUtil.getCurrentUser();
        if (user.getId().equals(current.getId())) {
            throw new BadRequestException("Öz rolunuzu dəyişə bilməzsiniz");
        }
        user.setRole(role);
        return toUserResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse updateBlocked(Long id, boolean blocked) {
        User user = findUser(id);
        User current = SecurityUtil.getCurrentUser();
        if (user.getId().equals(current.getId())) {
            throw new BadRequestException("Özünüzü blokla bilməzsiniz");
        }
        user.setBlocked(blocked);
        return toUserResponse(userRepository.save(user));
    }

    @Transactional
    public void deleteUser(Long id) {
        User user = findUser(id);
        User current = SecurityUtil.getCurrentUser();
        if (user.getId().equals(current.getId())) {
            throw new BadRequestException("Özünüzü silə bilməzsiniz");
        }
        if (recipeRepository.existsByAuthorId(id)) {
            throw new BadRequestException(
                    "İstifadəçinin reseptləri var. Əvvəl reseptləri silin və ya istifadəçini bloklayın");
        }
        userRepository.delete(user);
    }

    @Transactional(readOnly = true)
    public PageResponse<RecipeResponse> getRecipes(RecipeStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdDate"));
        Page<Recipe> result = status == null
                ? recipeRepository.findAll(pageable)
                : recipeRepository.findByStatus(status, pageable);
        return PageResponse.of(result.map(recipeService::toResponsePublic));
    }

    @Transactional
    public RecipeResponse updateRecipeStatus(Long id, RecipeStatus status) {
        Recipe recipe = recipeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Resept tapılmadı: " + id));
        recipe.setStatus(status);
        return recipeService.toResponsePublic(recipeRepository.save(recipe));
    }

    @Transactional
    public void deleteRecipe(Long id) {
        Recipe recipe = recipeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Resept tapılmadı: " + id));
        recipeRepository.delete(recipe);
    }

    @Transactional(readOnly = true)
    public AdminStatsResponse getStats() {
        return new AdminStatsResponse(
                userRepository.count(),
                userRepository.countByRole(Role.ADMIN),
                recipeRepository.count(),
                recipeRepository.countByStatus(RecipeStatus.PENDING),
                recipeRepository.countByStatus(RecipeStatus.PUBLISHED),
                recipeRepository.countByStatus(RecipeStatus.REJECTED),
                categoryRepository.count());
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("İstifadəçi tapılmadı: " + id));
    }

    private UserResponse toUserResponse(User u) {
        return new UserResponse(u.getId(), u.getFullName(), u.getEmail(),
                u.getRole().name(), u.isBlocked(), u.getCreatedDate());
    }
}