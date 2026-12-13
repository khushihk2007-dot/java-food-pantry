package com.smartpantry.backend.controller;

import com.smartpantry.backend.model.Recipe;
import com.smartpantry.backend.model.RecipeSuggestion;
import com.smartpantry.backend.service.RecipeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Exposes HTTP endpoints for predefined recipes and pantry-based recipe suggestions.
 */
@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

    private final RecipeService recipeService;

    public RecipeController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    // GET /api/recipes -> returns all predefined recipes
    @GetMapping
    public List<Recipe> getAllRecipes() {
        return recipeService.getAllRecipes();
    }

    // GET /api/recipes/suggestions -> returns recipes matched against current pantry items
    @GetMapping("/suggestions")
    public List<RecipeSuggestion> getRecipeSuggestions() {
        return recipeService.getRecipeSuggestions();
    }
}
