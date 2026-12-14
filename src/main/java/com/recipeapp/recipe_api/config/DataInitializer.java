package com.recipeapp.recipe_api.config;

import com.recipeapp.recipe_api.entity.Category;
import com.recipeapp.recipe_api.entity.User;
import com.recipeapp.recipe_api.enums.Role;
import com.recipeapp.recipe_api.repository.CategoryRepository;
import com.recipeapp.recipe_api.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    public DataInitializer(UserRepository userRepository,
                           CategoryRepository categoryRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail(adminEmail)) {
            User admin = new User();
            admin.setFullName("Admin");
            admin.setEmail(adminEmail);
            admin.setPasswordHash(passwordEncoder.encode(adminPassword));
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
        }

        if (categoryRepository.count() == 0) {
            List.of("Səhər yeməyi", "Şorbalar", "Əsas yeməklər", "Salatlar", "Desertlər", "İçkilər")
                    .forEach(name -> {
                        Category c = new Category();
                        c.setName(name);
                        categoryRepository.save(c);
                    });
        }
    }
}