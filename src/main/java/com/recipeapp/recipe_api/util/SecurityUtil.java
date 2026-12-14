package com.recipeapp.recipe_api.util;

import com.recipeapp.recipe_api.entity.User;
import com.recipeapp.recipe_api.enums.Role;
import com.recipeapp.recipe_api.exception.ForbiddenException;
import com.recipeapp.recipe_api.security.CustomUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class SecurityUtil {

    private SecurityUtil() {
    }

    public static User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof CustomUserDetails details)) {
            throw new ForbiddenException("Giriş tələb olunur");
        }
        return details.getUser();
    }

    public static boolean isAdmin(User user) {
        return user.getRole() == Role.ADMIN;
    }

    public static User getCurrentUserOrNull() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof CustomUserDetails details)) {
            return null;
        }
        return details.getUser();
    }
}