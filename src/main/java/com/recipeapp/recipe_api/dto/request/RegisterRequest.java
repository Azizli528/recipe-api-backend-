package com.recipeapp.recipe_api.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class RegisterRequest {
    @NotBlank(message = "Ad bos ola bilmez !")
    private String fullName;

    @NotBlank(message = "email bos ola bilmez !")
    @Email(message = "Email formati yanlisdir !")
    private String email;

    @NotBlank(message = "password bos ola bilmez !")
    @Size(min = 6, message = "Parol ən azı 6 simvol olmalıdır")
    private String password;

}
