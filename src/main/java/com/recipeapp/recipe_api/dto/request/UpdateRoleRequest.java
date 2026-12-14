package com.recipeapp.recipe_api.dto.request;

import com.recipeapp.recipe_api.enums.Role;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateRoleRequest {

    @NotNull(message = "Rol seçilməlidir")
    private Role role;

}