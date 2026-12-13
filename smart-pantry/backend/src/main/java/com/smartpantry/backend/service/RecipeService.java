package com.smartpantry.backend.service;

import com.smartpantry.backend.model.FoodItem;
import com.smartpantry.backend.model.Recipe;
import com.smartpantry.backend.model.RecipeSuggestion;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Provides predefined recipes and calculates how well each recipe matches
 * the food items currently stored in the pantry.
 */
@Service
public class RecipeService {

    private final PantryService pantryService;
    private final List<Recipe> recipes = new ArrayList<>();

    public RecipeService(PantryService pantryService) {
        this.pantryService = pantryService;
        loadPredefinedRecipes();
    }

    private void loadPredefinedRecipes() {
        recipes.add(new Recipe(
            1L,
            "Vegetable Fried Rice",
            "Quick stir-fried rice packed with fresh vegetables and aromatic garlic.",
            List.of("Rice", "Spinach", "Tomatoes", "Garlic"),
            List.of(
                "Cook the rice and let it cool slightly.",
                "Heat oil in a pan and sauté chopped garlic.",
                "Add chopped spinach and tomatoes until soft.",
                "Toss in the rice, stir-fry for 4–5 minutes, and serve warm."
            )
        ));

        recipes.add(new Recipe(
            2L,
            "Banana Smoothie",
            "Creamy, refreshing fruit smoothie made in minutes.",
            List.of("Banana", "Milk", "Yogurt", "Honey"),
            List.of(
                "Peel and slice bananas into a blender.",
                "Add chilled milk and yogurt.",
                "Add honey to taste and blend until smooth.",
                "Pour into a glass and serve immediately."
            )
        ));

        recipes.add(new Recipe(
            3L,
            "Potato Curry",
            "Comforting homestyle potato curry simmered in a spiced tomato gravy.",
            List.of("Potato", "Tomatoes", "Onion", "Garlic"),
            List.of(
                "Peel and cube potatoes into bite-sized pieces.",
                "Sauté chopped onions and garlic until golden.",
                "Add tomatoes and spices, then stir in potatoes and water.",
                "Cover and simmer for 15 minutes until potatoes are tender."
            )
        ));

        recipes.add(new Recipe(
            4L,
            "Vegetable Sandwich",
            "Fresh and crispy layered sandwich great for breakfast or lunch.",
            List.of("Bread", "Tomatoes", "Spinach", "Butter"),
            List.of(
                "Spread butter lightly on bread slices.",
                "Layer spinach leaves and sliced tomatoes.",
                "Sprinkle salt and pepper and close the sandwich.",
                "Toast lightly if desired and serve."
            )
        ));

        recipes.add(new Recipe(
            5L,
            "Dal Rice",
            "Wholesome comfort meal pairing spiced lentils with steamed rice.",
            List.of("Lentils", "Rice", "Tomatoes", "Garlic"),
            List.of(
                "Rinse lentils and rice in clean water.",
                "Boil lentils with chopped tomatoes until soft.",
                "Cook rice separately until fluffy.",
                "Temper lentils with sautéed garlic and serve over warm rice."
            )
        ));

        recipes.add(new Recipe(
            6L,
            "Fruit Salad",
            "Fresh bowl of chopped seasonal fruits with a light yogurt drizzle.",
            List.of("Apples", "Banana", "Yogurt", "Honey"),
            List.of(
                "Wash and chop apples and bananas.",
                "Place the fruit in a mixing bowl.",
                "Top with yogurt and drizzle with honey.",
                "Toss gently and serve chilled."
            )
        ));
    }

    public List<Recipe> getAllRecipes() {
        return new ArrayList<>(recipes);
    }

    // Compares all recipes against available pantry items and sorts best match first
    public List<RecipeSuggestion> getRecipeSuggestions() {
        List<FoodItem> pantryItems = pantryService.getAllFoodItems();
        List<RecipeSuggestion> suggestions = new ArrayList<>();

        for (Recipe recipe : recipes) {
            suggestions.add(evaluateRecipe(recipe, pantryItems));
        }

        // Sort highest matching percentage first
        suggestions.sort((a, b) -> Integer.compare(b.getMatchingPercentage(), a.getMatchingPercentage()));
        return suggestions;
    }

    public RecipeSuggestion getRecipeSuggestionById(Long recipeId) {
        List<FoodItem> pantryItems = pantryService.getAllFoodItems();
        for (Recipe recipe : recipes) {
            if (recipe.getId().equals(recipeId)) {
                return evaluateRecipe(recipe, pantryItems);
            }
        }
        return null;
    }

    // Helper method that checks which ingredients are available vs missing
    private RecipeSuggestion evaluateRecipe(Recipe recipe, List<FoodItem> pantryItems) {
        List<String> available = new ArrayList<>();
        List<String> missing = new ArrayList<>();

        for (String required : recipe.getRequiredIngredients()) {
            if (isIngredientInPantry(required, pantryItems)) {
                available.add(required);
            } else {
                missing.add(required);
            }
        }

        int totalRequired = recipe.getRequiredIngredients().size();
        int matchingPercentage = 0;
        if (totalRequired > 0) {
            matchingPercentage = (int) Math.round((available.size() * 100.0) / totalRequired);
        }

        return new RecipeSuggestion(recipe, available, missing, matchingPercentage);
    }

    private boolean isIngredientInPantry(String requiredIngredient, List<FoodItem> pantryItems) {
        String reqLower = requiredIngredient.toLowerCase();
        for (FoodItem item : pantryItems) {
            if (item.getName() != null) {
                String pantryLower = item.getName().toLowerCase();
                if (pantryLower.contains(reqLower) || reqLower.contains(pantryLower)) {
                    return true;
                }
            }
        }
        return false;
    }
}
