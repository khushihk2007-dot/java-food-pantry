package com.smartpantry.backend.model;

import java.util.List;

/**
 * Holds the match result for a recipe compared against current pantry items.
 */
public class RecipeSuggestion {

    private Recipe recipe;
    private List<String> availableIngredients;
    private List<String> missingIngredients;
    private int matchingPercentage;

    public RecipeSuggestion() {
    }

    public RecipeSuggestion(Recipe recipe, List<String> availableIngredients,
                            List<String> missingIngredients, int matchingPercentage) {
        this.recipe = recipe;
        this.availableIngredients = availableIngredients;
        this.missingIngredients = missingIngredients;
        this.matchingPercentage = matchingPercentage;
    }

    public Recipe getRecipe() {
        return recipe;
    }

    public void setRecipe(Recipe recipe) {
        this.recipe = recipe;
    }

    public List<String> getAvailableIngredients() {
        return availableIngredients;
    }

    public void setAvailableIngredients(List<String> availableIngredients) {
        this.availableIngredients = availableIngredients;
    }

    public List<String> getMissingIngredients() {
        return missingIngredients;
    }

    public void setMissingIngredients(List<String> missingIngredients) {
        this.missingIngredients = missingIngredients;
    }

    public int getMatchingPercentage() {
        return matchingPercentage;
    }

    public void setMatchingPercentage(int matchingPercentage) {
        this.matchingPercentage = matchingPercentage;
    }
}
